package com.example.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "doubt_sessions")
data class DoubtSessionEntity(
    @PrimaryKey val sessionId: String,
    val title: String,
    val subject: String,
    val board: String,
    val lastMessagePreview: String,
    val updatedAt: Long
)

@Entity(tableName = "doubt_messages")
data class DoubtMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: String,
    val role: String, // "user" or "tutor"
    val subject: String,
    val tutorMode: String,
    val text: String,
    val hasImageAttachment: Boolean = false,
    val isBookmarked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "practice_attempts")
data class PracticeAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val chapter: String,
    val formatLabel: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface TenAceDao {
    @Query("SELECT * FROM doubt_sessions ORDER BY updatedAt DESC")
    fun observeSessions(): Flow<List<DoubtSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: DoubtSessionEntity)

    @Query("DELETE FROM doubt_sessions WHERE sessionId = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("SELECT * FROM doubt_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC, id ASC")
    fun observeMessagesForSession(sessionId: String): Flow<List<DoubtMessageEntity>>

    @Query("SELECT * FROM doubt_messages WHERE isBookmarked = 1 ORDER BY timestamp DESC")
    fun observeBookmarkedMessages(): Flow<List<DoubtMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: DoubtMessageEntity): Long

    @Query("UPDATE doubt_messages SET isBookmarked = :bookmarked WHERE id = :messageId")
    suspend fun updateBookmark(messageId: Long, bookmarked: Boolean)

    @Query("DELETE FROM doubt_messages WHERE sessionId = :sessionId")
    suspend fun deleteMessagesForSession(sessionId: String)

    @Query("SELECT COUNT(*) FROM doubt_messages WHERE role = 'tutor'")
    fun observeSolvedDoubtsCount(): Flow<Int>

    @Query("SELECT * FROM practice_attempts ORDER BY timestamp DESC")
    fun observePracticeAttempts(): Flow<List<PracticeAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPracticeAttempt(attempt: PracticeAttemptEntity)
}
