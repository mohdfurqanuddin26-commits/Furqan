package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC")
    fun observeSessions(): Flow<List<ChatSessionEntity>>

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY createdAt ASC")
    fun observeMessages(sessionId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(session: ChatSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("UPDATE chat_sessions SET title = :title, lastMessagePreview = :preview, updatedAt = :updatedAt, isRtl = :isRtl WHERE id = :sessionId")
    suspend fun updateSessionMeta(
        sessionId: String,
        title: String,
        preview: String,
        updatedAt: Long,
        isRtl: Boolean
    )

    @Query("UPDATE chat_sessions SET lastMessagePreview = :preview, updatedAt = :updatedAt WHERE id = :sessionId")
    suspend fun updateSessionPreview(
        sessionId: String,
        preview: String,
        updatedAt: Long
    )

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("DELETE FROM chat_sessions")
    suspend fun deleteAllSessions()
}
