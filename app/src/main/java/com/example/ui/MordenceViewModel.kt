package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ChatRepository
import com.example.data.FreeWindowState
import com.example.data.UsageWindowCalculator
import com.example.data.ai.AiConversationTurn
import com.example.data.ai.AiRepository
import com.example.data.ai.RtlDetector
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.local.LayoutDirectionPreference
import com.example.data.local.PreferencesRepository
import com.example.data.local.TextSizePreference
import com.example.data.local.UserPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppRoute {
    WELCOME,
    SIGN_IN,
    CHAT,
    HISTORY,
    SUBSCRIPTION,
    SETTINGS,
    PRIVACY_POLICY,
    TERMS_OF_SERVICE
}

data class ChatUiState(
    val activeSessionId: String? = null,
    val messages: List<ChatMessageEntity> = emptyList(),
    val isGenerating: Boolean = false,
    val streamingReply: String = "",
    val streamingIsRtl: Boolean = false,
    val errorMessage: String? = null,
    val failedPrompt: String? = null,
    val draftText: String = "",
    val simulateNextError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class MordenceViewModel(
    private val chatRepository: ChatRepository,
    private val preferencesRepository: PreferencesRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    val isLiveAiEnabled: Boolean = aiRepository.isLiveAiEnabled

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences

    private val _currentRoute = MutableStateFlow(
        if (preferencesRepository.preferences.value.isInLocalPreview &&
            preferencesRepository.preferences.value.isAge18Confirmed
        ) {
            AppRoute.CHAT
        } else {
            AppRoute.WELCOME
        }
    )
    val currentRoute: StateFlow<AppRoute> = _currentRoute.asStateFlow()

    private var previousRouteBeforeLegal: AppRoute = AppRoute.WELCOME

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    private val _streamingReply = MutableStateFlow("")
    private val _streamingIsRtl = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _failedPrompt = MutableStateFlow<String?>(null)
    private val _draftText = MutableStateFlow("")
    private val _simulateNextError = MutableStateFlow(false)

    private var generationJob: Job? = null

    val allSessions: StateFlow<List<ChatSessionEntity>> = chatRepository.observeSessions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val filteredSessions: StateFlow<List<ChatSessionEntity>> = combine(
        allSessions,
        _searchQuery
    ) { sessions, query ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) sessions
        else sessions.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.lastMessagePreview.contains(trimmed, ignoreCase = true)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    private val activeMessages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else chatRepository.observeMessages(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val tickerMillis: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = System.currentTimeMillis()
    )

    val freeWindowState: StateFlow<FreeWindowState> = combine(
        preferences,
        tickerMillis
    ) { prefs, now ->
        UsageWindowCalculator.calculateState(prefs.freeWindowStartMillis, now)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UsageWindowCalculator.calculateState(
            preferencesRepository.preferences.value.freeWindowStartMillis,
            System.currentTimeMillis()
        )
    )

    private val chatFlags = combine(
        _isGenerating,
        _streamingReply,
        _streamingIsRtl,
        _errorMessage,
        _failedPrompt
    ) { generating, streaming, streamingRtl, error, failed ->
        ChatFlags(generating, streaming, streamingRtl, error, failed)
    }

    private val chatInputState = combine(
        _draftText,
        _simulateNextError
    ) { draft, simulateErr -> draft to simulateErr }

    val chatUiState: StateFlow<ChatUiState> = combine(
        _activeSessionId,
        activeMessages,
        chatFlags,
        chatInputState
    ) { sessionId, messages, flags, input ->
        ChatUiState(
            activeSessionId = sessionId,
            messages = messages,
            isGenerating = flags.isGenerating,
            streamingReply = flags.streamingReply,
            streamingIsRtl = flags.streamingIsRtl,
            errorMessage = flags.errorMessage,
            failedPrompt = flags.failedPrompt,
            draftText = input.first,
            simulateNextError = input.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ChatUiState()
    )

    private data class ChatFlags(
        val isGenerating: Boolean,
        val streamingReply: String,
        val streamingIsRtl: Boolean,
        val errorMessage: String?,
        val failedPrompt: String?
    )

    fun navigateTo(route: AppRoute) {
        if (route == AppRoute.PRIVACY_POLICY || route == AppRoute.TERMS_OF_SERVICE) {
            if (_currentRoute.value != AppRoute.PRIVACY_POLICY &&
                _currentRoute.value != AppRoute.TERMS_OF_SERVICE
            ) {
                previousRouteBeforeLegal = _currentRoute.value
            }
        }
        _currentRoute.value = route
    }

    fun navigateBackFromLegal() {
        _currentRoute.value = previousRouteBeforeLegal
    }

    fun confirmAgeAndEnterPreview() {
        preferencesRepository.confirmAgeAndEnterPreview()
        _currentRoute.value = AppRoute.CHAT
    }

    fun leavePreview() {
        cancelGeneration()
        preferencesRepository.leavePreviewToWelcome()
        _currentRoute.value = AppRoute.WELCOME
    }

    fun updateDraftText(value: String) {
        _draftText.value = value
        if (_errorMessage.value != null && value.isNotBlank()) {
            _errorMessage.value = null
        }
    }

    fun updateSearchQuery(value: String) {
        _searchQuery.value = value
    }

    fun clearError() {
        _errorMessage.value = null
        _failedPrompt.value = null
    }

    fun startNewChat() {
        cancelGeneration()
        _activeSessionId.value = null
        _errorMessage.value = null
        _failedPrompt.value = null
        _draftText.value = ""
        _currentRoute.value = AppRoute.CHAT
    }

    fun openSession(sessionId: String) {
        cancelGeneration()
        _activeSessionId.value = sessionId
        _errorMessage.value = null
        _failedPrompt.value = null
        _currentRoute.value = AppRoute.CHAT
    }

    fun sendMessage(rawPrompt: String = _draftText.value) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty()) {
            _errorMessage.value = "Please type a message before sending."
            return
        }

        val now = System.currentTimeMillis()
        val windowState = UsageWindowCalculator.calculateState(
            preferences.value.freeWindowStartMillis,
            now
        )
        if (windowState is FreeWindowState.Cooldown) {
            _errorMessage.value = "Your daily 4-hour Free window has ended. It resets in ${
                UsageWindowCalculator.formatDuration(windowState.resetsInMs)
            }."
            return
        }

        if (_isGenerating.value) return

        val isRtl = RtlDetector.isMostlyRtl(prompt)
        val shouldSimulateError = _simulateNextError.value
        if (shouldSimulateError) {
            _simulateNextError.value = false
        }

        _draftText.value = ""
        _errorMessage.value = null
        _failedPrompt.value = null
        _isGenerating.value = true
        _streamingReply.value = ""
        _streamingIsRtl.value = isRtl

        generationJob = viewModelScope.launch {
            try {
                // Start the 4-hour Free window on the user's first message in a 24h cycle
                preferencesRepository.recordFirstMessageWindowStart(now)

                val sessionId = chatRepository.ensureSession(
                    sessionId = _activeSessionId.value,
                    firstMessage = prompt,
                    isRtl = isRtl,
                    nowMillis = now
                )
                _activeSessionId.value = sessionId

                chatRepository.addMessage(
                    sessionId = sessionId,
                    isFromUser = true,
                    content = prompt,
                    isSampleResponse = false,
                    isRtl = isRtl,
                    nowMillis = now
                )

                val historyTurns = activeMessages.value.map {
                    AiConversationTurn(isFromUser = it.isFromUser, content = it.content)
                }

                var finalReply = ""
                aiRepository.generateReplyStream(
                    prompt = prompt,
                    history = historyTurns,
                    simulateError = shouldSimulateError
                ).collect { partial ->
                    finalReply = partial
                    _streamingReply.value = partial
                }

                if (finalReply.isBlank()) {
                    _errorMessage.value = "The AI returned an empty reply. Please try again."
                    _failedPrompt.value = prompt
                } else {
                    val replyTime = System.currentTimeMillis()
                    chatRepository.addMessage(
                        sessionId = sessionId,
                        isFromUser = false,
                        content = finalReply,
                        isSampleResponse = !aiRepository.isLiveAiEnabled,
                        isRtl = RtlDetector.isMostlyRtl(finalReply),
                        nowMillis = replyTime
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage
                    ?: "Something went wrong while preparing a reply. Please try again."
                _failedPrompt.value = prompt
            } finally {
                _isGenerating.value = false
                _streamingReply.value = ""
            }
        }
    }

    fun retryFailedPrompt() {
        val retryText = _failedPrompt.value ?: return
        sendMessage(retryText)
    }

    fun triggerErrorTest() {
        _simulateNextError.value = true
        _currentRoute.value = AppRoute.CHAT
        sendMessage("Testing error handling and recovery.")
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            if (_activeSessionId.value == sessionId) {
                cancelGeneration()
                _activeSessionId.value = null
            }
            chatRepository.deleteSession(sessionId)
        }
    }

    fun deleteAllSessions() {
        viewModelScope.launch {
            cancelGeneration()
            _activeSessionId.value = null
            chatRepository.deleteAllSessions()
        }
    }

    fun deleteAccountAndAllData() {
        viewModelScope.launch {
            cancelGeneration()
            _activeSessionId.value = null
            _draftText.value = ""
            _searchQuery.value = ""
            _errorMessage.value = null
            _failedPrompt.value = null
            chatRepository.deleteAllSessions()
            preferencesRepository.clearAll()
            _currentRoute.value = AppRoute.WELCOME
        }
    }

    fun setTextSize(preference: TextSizePreference) {
        preferencesRepository.setTextSize(preference)
    }

    fun setLayoutDirection(preference: LayoutDirectionPreference) {
        preferencesRepository.setLayoutDirection(preference)
    }

    fun resetPreviewTimer() {
        preferencesRepository.resetPreviewTimer()
        _errorMessage.value = null
    }

    private fun cancelGeneration() {
        generationJob?.cancel()
        generationJob = null
        _isGenerating.value = false
        _streamingReply.value = ""
    }

    class Factory(
        private val chatRepository: ChatRepository,
        private val preferencesRepository: PreferencesRepository,
        private val aiRepository: AiRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MordenceViewModel::class.java)) {
                return MordenceViewModel(
                    chatRepository = chatRepository,
                    preferencesRepository = preferencesRepository,
                    aiRepository = aiRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
