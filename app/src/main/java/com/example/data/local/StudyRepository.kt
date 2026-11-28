package com.example.data.local

import kotlinx.coroutines.flow.Flow

class StudyRepository(private val dao: TenAceDao) {
    val sessions: Flow<List<DoubtSessionEntity>> = dao.observeSessions()
    val bookmarkedDoubts: Flow<List<DoubtMessageEntity>> = dao.observeBookmarkedMessages()
    val solvedDoubtsCount: Flow<Int> = dao.observeSolvedDoubtsCount()
    val practiceAttempts: Flow<List<PracticeAttemptEntity>> = dao.observePracticeAttempts()

    fun messagesForSession(sessionId: String): Flow<List<DoubtMessageEntity>> =
        dao.observeMessagesForSession(sessionId)

    suspend fun saveUserAndTutorTurn(
        sessionId: String,
        sessionTitle: String,
        subject: String,
        board: String,
        tutorMode: String,
        userText: String,
        hasImage: Boolean,
        tutorText: String
    ) {
        val now = System.currentTimeMillis()
        dao.upsertSession(
            DoubtSessionEntity(
                sessionId = sessionId,
                title = sessionTitle,
                subject = subject,
                board = board,
                lastMessagePreview = tutorText.take(110).replace("\n", " "),
                updatedAt = now
            )
        )
        dao.insertMessage(
            DoubtMessageEntity(
                sessionId = sessionId,
                role = "user",
                subject = subject,
                tutorMode = tutorMode,
                text = userText,
                hasImageAttachment = hasImage,
                timestamp = now
            )
        )
        dao.insertMessage(
            DoubtMessageEntity(
                sessionId = sessionId,
                role = "tutor",
                subject = subject,
                tutorMode = tutorMode,
                text = tutorText,
                timestamp = now + 1L
            )
        )
    }

    suspend fun toggleBookmark(messageId: Long, currentlyBookmarked: Boolean) {
        dao.updateBookmark(messageId, !currentlyBookmarked)
    }

    suspend fun deleteSession(sessionId: String) {
        dao.deleteMessagesForSession(sessionId)
        dao.deleteSession(sessionId)
    }

    suspend fun recordPracticeAttempt(
        subject: String,
        chapter: String,
        formatLabel: String,
        totalQuestions: Int,
        correctCount: Int
    ) {
        dao.insertPracticeAttempt(
            PracticeAttemptEntity(
                subject = subject,
                chapter = chapter,
                formatLabel = formatLabel,
                totalQuestions = totalQuestions,
                correctCount = correctCount
            )
        )
    }
}
