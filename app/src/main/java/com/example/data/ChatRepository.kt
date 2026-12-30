package com.example.data

import com.example.data.local.ChatDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ChatRepository(private val chatDao: ChatDao) {

    fun observeSessions(): Flow<List<ChatSessionEntity>> = chatDao.observeSessions()

    fun observeMessages(sessionId: String): Flow<List<ChatMessageEntity>> =
        chatDao.observeMessages(sessionId)

    suspend fun ensureSession(
        sessionId: String?,
        firstMessage: String,
        isRtl: Boolean,
        nowMillis: Long
    ): String {
        val resolvedId = sessionId ?: UUID.randomUUID().toString()
        val title = buildTitle(firstMessage)
        val preview = firstMessage.trim().take(90)
        if (sessionId == null) {
            chatDao.upsertSession(
                ChatSessionEntity(
                    id = resolvedId,
                    title = title,
                    lastMessagePreview = preview,
                    createdAt = nowMillis,
                    updatedAt = nowMillis,
                    isRtl = isRtl
                )
            )
        } else {
            chatDao.updateSessionPreview(
                sessionId = resolvedId,
                preview = preview,
                updatedAt = nowMillis
            )
        }
        return resolvedId
    }

    suspend fun addMessage(
        sessionId: String,
        isFromUser: Boolean,
        content: String,
        isSampleResponse: Boolean,
        isRtl: Boolean,
        nowMillis: Long
    ) {
        chatDao.insertMessage(
            ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                sessionId = sessionId,
                isFromUser = isFromUser,
                content = content,
                createdAt = nowMillis,
                isSampleResponse = isSampleResponse,
                isRtl = isRtl
            )
        )
        chatDao.updateSessionPreview(
            sessionId = sessionId,
            preview = content.trim().replace("\n", " ").take(90),
            updatedAt = nowMillis
        )
    }

    suspend fun deleteSession(sessionId: String) {
        chatDao.deleteSession(sessionId)
    }

    suspend fun deleteAllSessions() {
        chatDao.deleteAllSessions()
    }

    private fun buildTitle(prompt: String): String {
        val cleaned = prompt.trim().replace("\n", " ")
        return if (cleaned.length <= 42) cleaned else cleaned.take(42).trimEnd() + "…"
    }
}
