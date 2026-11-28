package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BoardType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "tenace_prefs")

data class UserProfilePrefs(
    val studentName: String = "Scholar",
    val board: BoardType = BoardType.CBSE
)

class UserPrefsRepository(private val context: Context) {
    private object Keys {
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val BOARD_TYPE = stringPreferencesKey("board_type")
    }

    val profileFlow: Flow<UserProfilePrefs> = context.userPrefsDataStore.data.map { prefs ->
        val name = prefs[Keys.STUDENT_NAME]?.takeIf { it.isNotBlank() } ?: "Scholar"
        val boardName = prefs[Keys.BOARD_TYPE]
        val board = BoardType.entries.firstOrNull { it.name == boardName } ?: BoardType.CBSE
        UserProfilePrefs(studentName = name, board = board)
    }

    suspend fun updateProfile(studentName: String, board: BoardType) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.STUDENT_NAME] = studentName.trim().ifBlank { "Scholar" }
            prefs[Keys.BOARD_TYPE] = board.name
        }
    }

    suspend fun updateBoard(board: BoardType) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.BOARD_TYPE] = board.name
        }
    }
}
