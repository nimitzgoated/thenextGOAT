package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// ==========================================
// DATA CLASSES FOR VIEW STATE
// ==========================================

data class BylawMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

sealed interface VoiceStatus {
    object Idle : VoiceStatus
    data class Listening(val secondsRemaining: Int) : VoiceStatus
    data class Processing(val transcript: String) : VoiceStatus
    data class TicketGenerated(val ticket: TicketEntity) : VoiceStatus
}

// ==========================================
// VIEWMODEL IMPLEMENTATION
// ==========================================

class SevaSetuViewModel(application: Application) : AndroidViewModel(application) {
    private val database = SevaSetuDatabase.getDatabase(application)
    private val repository = SevaSetuRepository(database.sevaSetuDao())

    // Reactively observe tables from Room
    val chatsState: StateFlow<List<ChatEntity>> = repository.allChats
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val ticketsState: StateFlow<List<TicketEntity>> = repository.allTickets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val ledgersState: StateFlow<List<LedgerEntity>> = repository.allLedgers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val repairsState: StateFlow<List<RepairEntity>> = repository.allRepairs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Bylaw Bot States
    private val _bylawChatHistory = MutableStateFlow<List<BylawMessage>>(
        listOf(
            BylawMessage(
                text = "Hello! I am your **SevaSetu Bylaws Assistant**. How can I assist you with society guidelines today?\n\nYou can click on any of the suggested topics on the side, or type your own question below!",
                isUser = false
            )
        )
    )
    val bylawChatHistory: StateFlow<List<BylawMessage>> = _bylawChatHistory

    private val _bylawBotLoading = MutableStateFlow(false)
    val bylawBotLoading: StateFlow<Boolean> = _bylawBotLoading

    // Voice-to-Ticket States
    private val _voiceState = MutableStateFlow<VoiceStatus>(VoiceStatus.Idle)
    val voiceState: StateFlow<VoiceStatus> = _voiceState

    init {
        // Prepopulate on startup
        viewModelScope.launch {
            repository.checkAndPrepopulate()
        }
    }

    // Actions
    fun sendChatMessage(senderName: String, tower: String, messageText: String) {
        viewModelScope.launch {
            repository.insertChat(
                ChatEntity(
                    senderName = senderName,
                    tower = tower,
                    messageText = messageText,
                    timestamp = System.currentTimeMillis(),
                    avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?q=80&w=150&auto=format&fit=crop" // User avatar
                )
            )
        }
    }

    fun raiseTicket(category: String, description: String, priority: String) {
        viewModelScope.launch {
            val randomNum = (100..999).random()
            val ticketNum = "#SS-$randomNum"
            val (techName, techAvatar) = getTechnicianDetails(category)
            
            repository.insertTicket(
                TicketEntity(
                    ticketNumber = ticketNum,
                    category = category,
                    description = description,
                    technicianName = techName,
                    technicianAvatar = techAvatar,
                    status = "Job Card Created",
                    priority = priority,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun submitLedgerEntry(title: String, category: String, amount: Double, isExpense: Boolean) {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.US)
            val currentDateStr = sdf.format(Date())
            repository.insertLedger(
                LedgerEntity(
                    title = title,
                    category = category,
                    amount = amount,
                    date = currentDateStr,
                    isExpense = isExpense
                )
            )
        }
    }

    // Bylaw Q&A Action
    fun askBylawQuestion(question: String) {
        if (question.isBlank()) return

        // 1. Add user message to history
        val userMsg = BylawMessage(text = question, isUser = true)
        _bylawChatHistory.value = _bylawChatHistory.value + userMsg
        _bylawBotLoading.value = true

        // 2. Fetch answer
        viewModelScope.launch {
            try {
                val answer = repository.getBylawAnswer(question)
                _bylawChatHistory.value = _bylawChatHistory.value + BylawMessage(text = answer, isUser = false)
            } catch (e: Exception) {
                _bylawChatHistory.value = _bylawChatHistory.value + BylawMessage(
                    text = "Sorry, I encountered an issue while contacting the bylaws engine: ${e.message}. Please try again.",
                    isUser = false
                )
            } finally {
                _bylawBotLoading.value = false
            }
        }
    }

    // Voice-to-Ticket Simulation State Machine
    fun startVoiceRecording() {
        _voiceState.value = VoiceStatus.Listening(3)
        viewModelScope.launch {
            // Count down for 3 seconds of simulation
            for (i in 2 downTo 1) {
                delay(1000)
                _voiceState.value = VoiceStatus.Listening(i)
            }
            delay(1000)
            
            // Go to transcribing
            val transcript = "Plumber needed for leaking pipe in 1204 - water is seeping fast!"
            _voiceState.value = VoiceStatus.Processing(transcript)
            delay(2000)

            // Auto-Generate a Ticket Card
            val randomNum = (100..999).random()
            val ticketNum = "#SS-$randomNum"
            val (techName, techAvatar) = getTechnicianDetails("Plumbing")
            
            val generatedTicket = TicketEntity(
                ticketNumber = ticketNum,
                category = "Plumbing",
                description = "Plumber needed for leaking pipe in 1204 (Auto-assigned via Voice Note)",
                technicianName = techName,
                technicianAvatar = techAvatar,
                status = "Job Card Created",
                priority = "High",
                createdAt = System.currentTimeMillis()
            )

            // Insert into local database reactively
            repository.insertTicket(generatedTicket)

            // Update Voice status
            _voiceState.value = VoiceStatus.TicketGenerated(generatedTicket)
        }
    }

    fun resetVoiceState() {
        _voiceState.value = VoiceStatus.Idle
    }

    // Helper functions
    private fun getTechnicianDetails(category: String): Pair<String, String> {
        return when (category.lowercase()) {
            "plumbing" -> "Ramesh technician" to "https://images.unsplash.com/photo-1540569014015-19a7be504e3a?q=80&w=150&auto=format&fit=crop"
            "electrical" -> "Suresh Kumar" to "https://images.unsplash.com/photo-1560250097-0b93528c311a?q=80&w=150&auto=format&fit=crop"
            "security" -> "Amit Pal" to "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?q=80&w=150&auto=format&fit=crop"
            "carpentry" -> "Dinesh Sharma" to "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?q=80&w=150&auto=format&fit=crop"
            else -> "Ram Singh" to "https://images.unsplash.com/photo-1513956589380-bad6acb9b9d4?q=80&w=150&auto=format&fit=crop"
        }
    }
}

// ViewModel Factory
class SevaSetuViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SevaSetuViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SevaSetuViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
