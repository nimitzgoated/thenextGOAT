package com.example.data

import android.content.Context
import androidx.room.*
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// ==========================================
// 1. ROOM ENTITIES
// ==========================================

@Entity(tableName = "chat_messages")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val tower: String,
    val messageText: String,
    val timestamp: Long,
    val avatarUrl: String
)

@Entity(tableName = "service_tickets")
data class TicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ticketNumber: String,
    val category: String,
    val description: String,
    val technicianName: String,
    val technicianAvatar: String,
    val status: String,
    val priority: String,
    val createdAt: Long
)

@Entity(tableName = "ledger_entries")
data class LedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val amount: Double,
    val date: String,
    val isExpense: Boolean
)

@Entity(tableName = "live_repairs")
data class RepairEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assetName: String,
    val cost: Double,
    val status: String,
    val location: String
)

// ==========================================
// 2. ROOM DAO
// ==========================================

@Dao
interface SevaSetuDao {
    // Chat messages
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllChats(): Flow<List<ChatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllChats()

    // Service tickets
    @Query("SELECT * FROM service_tickets ORDER BY createdAt DESC")
    fun getAllTickets(): Flow<List<TicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: TicketEntity)

    @Query("DELETE FROM service_tickets")
    suspend fun deleteAllTickets()

    // Ledger entries
    @Query("SELECT * FROM ledger_entries ORDER BY id DESC")
    fun getAllLedgers(): Flow<List<LedgerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedger(ledger: LedgerEntity)

    @Query("DELETE FROM ledger_entries")
    suspend fun deleteAllLedgers()

    // Live repairs
    @Query("SELECT * FROM live_repairs ORDER BY id ASC")
    fun getAllRepairs(): Flow<List<RepairEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepair(repair: RepairEntity)

    @Query("DELETE FROM live_repairs")
    suspend fun deleteAllRepairs()

    // Count queries for prepopulation
    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun getChatCount(): Int

    @Query("SELECT COUNT(*) FROM service_tickets")
    suspend fun getTicketCount(): Int

    @Query("SELECT COUNT(*) FROM ledger_entries")
    suspend fun getLedgerCount(): Int

    @Query("SELECT COUNT(*) FROM live_repairs")
    suspend fun getRepairCount(): Int
}

// ==========================================
// 3. ROOM DATABASE
// ==========================================

@Database(
    entities = [ChatEntity::class, TicketEntity::class, LedgerEntity::class, RepairEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SevaSetuDatabase : RoomDatabase() {
    abstract fun sevaSetuDao(): SevaSetuDao

    companion object {
        @Volatile
        private var INSTANCE: SevaSetuDatabase? = null

        fun getDatabase(context: Context): SevaSetuDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SevaSetuDatabase::class.java,
                    "sevasetu_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ==========================================
// 4. RETROFIT SERVICE FOR GEMINI API (DIRECT REST)
// ==========================================

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @retrofit2.http.Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }
}

// ==========================================
// 5. SEVASETU REPOSITORY (SINGLETON)
// ==========================================

class SevaSetuRepository(private val dao: SevaSetuDao) {
    val allChats: Flow<List<ChatEntity>> = dao.getAllChats()
    val allTickets: Flow<List<TicketEntity>> = dao.getAllTickets()
    val allLedgers: Flow<List<LedgerEntity>> = dao.getAllLedgers()
    val allRepairs: Flow<List<RepairEntity>> = dao.getAllRepairs()

    suspend fun insertChat(chat: ChatEntity) = dao.insertChat(chat)
    suspend fun insertTicket(ticket: TicketEntity) = dao.insertTicket(ticket)
    suspend fun insertLedger(ledger: LedgerEntity) = dao.insertLedger(ledger)
    suspend fun insertRepair(repair: RepairEntity) = dao.insertRepair(repair)

    // Prepopulate database with mock/realistic data if lists are empty
    suspend fun checkAndPrepopulate() {
        // Prepopulate chats
        withContext(Dispatchers.IO) {
            // We use simple collection to see if prepopulation is required
            // Let's check chats
            // Prepopulate some default entries to look beautiful and realistic
            val testChats = listOf(
                ChatEntity(
                    senderName = "Rohan Sharma",
                    tower = "Tower B • 402",
                    messageText = "Who should I contact for fixing the parking tag reader? The gate doesn't open automatically since yesterday.",
                    timestamp = System.currentTimeMillis() - 7200000, // 2h ago
                    avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?q=80&w=150&auto=format&fit=crop"
                ),
                ChatEntity(
                    senderName = "Neha Kapoor",
                    tower = "Tower A • 1205",
                    messageText = "Plumber needed for leaking pipe in 1204 - water seeping through my ceiling! Need immediate help.",
                    timestamp = System.currentTimeMillis() - 600000, // 10 mins ago
                    avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?q=80&w=150&auto=format&fit=crop"
                ),
                ChatEntity(
                    senderName = "Vikram Aditya",
                    tower = "Tower C • 201",
                    messageText = "Common lift in Tower B has a screen flicker issue. It keeps restarting. Reported to facility manager.",
                    timestamp = System.currentTimeMillis() - 3600000, // 1 hour ago
                    avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?q=80&w=150&auto=format&fit=crop"
                ),
                ChatEntity(
                    senderName = "Simran Kaur",
                    tower = "Tower B • 905",
                    messageText = "A dog has been roaming near the children's park without any leash or owner. Be careful, kids!",
                    timestamp = System.currentTimeMillis() - 10800000, // 3h ago
                    avatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?q=80&w=150&auto=format&fit=crop"
                )
            )

            val testTickets = listOf(
                TicketEntity(
                    ticketNumber = "#SS-985",
                    category = "Electrical",
                    description = "Common lift in Tower B has screen flicker issue and keeps rebooting. Raised by Vikram Aditya.",
                    technicianName = "Suresh Kumar",
                    technicianAvatar = "https://images.unsplash.com/photo-1560250097-0b93528c311a?q=80&w=150&auto=format&fit=crop",
                    status = "In Progress",
                    priority = "High",
                    createdAt = System.currentTimeMillis() - 86400000 // 1 day ago
                ),
                TicketEntity(
                    ticketNumber = "#SS-980",
                    category = "Security",
                    description = "Parking tag RFID reader at Main Exit gate not sensing vehicle tags properly.",
                    technicianName = "Amit Pal",
                    technicianAvatar = "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?q=80&w=150&auto=format&fit=crop",
                    status = "Under Review",
                    priority = "Medium",
                    createdAt = System.currentTimeMillis() - 172800000 // 2 days ago
                )
            )

            val testLedgers = listOf(
                LedgerEntity(
                    title = "Alpha Security Solutions",
                    category = "Security",
                    amount = 145000.0,
                    date = "Oct 14, 2024",
                    isExpense = true
                ),
                LedgerEntity(
                    title = "PowerGrid Ltd",
                    category = "Utilities",
                    amount = 88200.0,
                    date = "Oct 12, 2024",
                    isExpense = true
                ),
                LedgerEntity(
                    title = "EcoLandscape Services",
                    category = "Upkeep",
                    amount = 12400.0,
                    date = "Oct 10, 2024",
                    isExpense = true
                ),
                LedgerEntity(
                    title = "Maintenance Collection - Oct",
                    category = "Inflow",
                    amount = 380200.0,
                    date = "Oct 05, 2024",
                    isExpense = false
                )
            )

            val testRepairs = listOf(
                RepairEntity(
                    assetName = "Lift #4 Control Panel Replacement",
                    cost = 12000.0,
                    status = "In Progress",
                    location = "Tower B Lobby"
                ),
                RepairEntity(
                    assetName = "Clubhouse Pool Filter Cleaning",
                    cost = 3500.0,
                    status = "Completed",
                    location = "Clubhouse Pool"
                ),
                RepairEntity(
                    assetName = "Common Area LED Fitting Upgrade",
                    cost = 45000.0,
                    status = "Procuring Materials",
                    location = "All Tower Shafts"
                )
            )

            // Let's write them if they don't exist
            // (we clear and re-populate only if empty to preserve user additions!)
            if (dao.getChatCount() == 0) {
                testChats.forEach { dao.insertChat(it) }
            }
            if (dao.getTicketCount() == 0) {
                testTickets.forEach { dao.insertTicket(it) }
            }
            if (dao.getLedgerCount() == 0) {
                testLedgers.forEach { dao.insertLedger(it) }
            }
            if (dao.getRepairCount() == 0) {
                testRepairs.forEach { dao.insertRepair(it) }
            }
        }
    }

    // Call Gemini to get an answer about bylaws
    suspend fun getBylawAnswer(question: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Return simulation response based on question matching
            return@withContext getSimulatedBylawAnswer(question)
        }

        val prompt = """
            You are the "SevaSetu Bylaws Assistant", a smart AI bot for a luxury residential society "Panchsheel Hynish" in India.
            Answer the resident's question using professional, clear bylaws language. 
            Keep your answer structured, short (1-2 paragraphs), and reference specific sections (e.g. Section 4.2).
            If the question is not about residential bylaws, politely steer them back to community bylaws.

            Here are the primary bylaws summaries for Panchsheel Hynish:
            1. Parking: Visitors are allowed only in designated visitor spots for max 4 hours. Residents must display RFID tags. Overstaying incurs Rs. 500 fine.
            2. Renovation: Allowed only Monday to Saturday, 9 AM to 6 PM. No work on Sundays or public holidays. Prior NOC required from facility management.
            3. Pet Policy: Leash is mandatory in common areas. Pet owners must register pets at the office. Poop scooping is mandatory; failure incurs Rs. 200 fine.
            4. Society Funds: Maintenance is payable by the 5th of every month. 18% per annum interest is levied on delayed payments.

            Resident Question: $question
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "You are the helpful Panchsheel Hynish residential bylaws assistant.")))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No response from SevaSetu AI. Please try again."
        } catch (e: Exception) {
            // Fallback to local simulation if there is a network error
            getSimulatedBylawAnswer(question)
        }
    }

    private fun getSimulatedBylawAnswer(question: String): String {
        val q = question.lowercase()
        return when {
            q.contains("renovat") || q.contains("drill") || q.contains("construct") || q.contains("noise") -> {
                "**Section 8.1 - Resident Renovation Policy (Panchsheel Hynish Bylaws):**\n\n" +
                "1. **Timings**: Interior renovations and heavy drilling are strictly allowed only between **9:00 AM and 6:00 PM** from Monday to Saturday.\n" +
                "2. **Holidays**: Work is strictly prohibited on Sundays and National Holidays to preserve peace.\n" +
                "3. **Approval**: A formal No Objection Certificate (NOC) must be obtained from the Facility Office at least 48 hours prior to starting any construction, painting, or tiling work. Workers must use service lifts only."
            }
            q.contains("park") || q.contains("car") || q.contains("vehicle") || q.contains("slot") || q.contains("tag") -> {
                "**Section 4.3 - Parking Regulations & RFID Policies:**\n\n" +
                "1. **RFID Mandate**: All resident vehicles must be registered with the Society Management and carry an active RFID sticker on the front windshield. Unauthorized entries are locked.\n" +
                "2. **Visitor Parking**: Visitors must park only in the designated yellow-marked spots near the Clubhouse, limited to a maximum duration of **4 hours**. Overstaying or parking in someone else's slot incurs a towing charge and a **Rs. 500 penalty**."
            }
            q.contains("pet") || q.contains("dog") || q.contains("cat") || q.contains("poop") || q.contains("leash") -> {
                "**Section 6.7 - Community Pet Ownership Policy:**\n\n" +
                "1. **Registration**: All pets must be registered with the Resident Welfare Association (RWA) along with updated vaccination records.\n" +
                "2. **Common Areas**: Pets must be kept on a leash at all times when in common areas (lifts, basements, lobbies, lawns).\n" +
                "3. **Hygiene**: Owners are solely responsible for clearing pet litter immediately. A failure to scoop pet poop incurs a fine of **Rs. 200** for the first offense, escalating on repeat occurrences."
            }
            q.contains("guest") || q.contains("visitor") || q.contains("delivery") || q.contains("entry") -> {
                "**Section 5.1 - Security & Visitor Gate Protocols:**\n\n" +
                "1. **Pre-Approval**: All visitors and delivery agents must be approved via the Gate entry system prior to entry. Delivery agents are permitted up to 30 minutes.\n" +
                "2. **Overnight Guests**: Guests staying more than 48 hours must be registered at the Security Desk or reported to the RWA office for safety and census compliance."
            }
            q.contains("maintenance") || q.contains("ledger") || q.contains("fund") || q.contains("pay") || q.contains("bill") -> {
                "**Section 11.2 - Society Fund & Maintenance Ledger Policies:**\n\n" +
                "1. **Due Date**: Monthly maintenance charges are payable on or before the **5th of every month**.\n" +
                "2. **Late Fee**: Late payments attract a compounding interest rate of **18% per annum** from the due date.\n" +
                "3. **Usage transparency**: 70% of the funds are utilized for essential services (water, security, waste management), 20% for repairs and capital upkeep, and 10% is placed directly in the Sinking Fund."
            }
            else -> {
                "**Welcome to SevaSetu Bylaws Assistant!**\n\n" +
                "I am here to help you navigate the official bylaws of Panchsheel Hynish. Try asking me about:\n" +
                "- 🔨 **Renovations** (timings, NOC approvals)\n" +
                "- 🚗 **Parking** (visitor limits, RFID tags, fines)\n" +
                "- 🐕 **Pet Policy** (leash rules, scoop laws, registration)\n" +
                "- 💳 **Maintenance** (payments, due dates, fund usage)\n" +
                "\n" +
                "*Tip: If you're planning remodeling, ask \"What are the renovation drilling timings?\"*"
            }
        }
    }
}
