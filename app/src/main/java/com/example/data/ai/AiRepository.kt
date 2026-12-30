package com.example.data.ai

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class AiConversationTurn(
    val isFromUser: Boolean,
    val content: String
)

/**
 * Single abstraction boundary for all AI generation calls in Mordence AI.
 *
 * When Firebase AI Logic is enabled in AI Studio, swap [PlaceholderAiRepository]
 * for a `FirebaseAiRepository` implementation using `Firebase.ai.generativeModel(...)`
 * without changing ViewModel or UI code.
 */
interface AiRepository {
    val isLiveAiEnabled: Boolean

    fun generateReplyStream(
        prompt: String,
        history: List<AiConversationTurn>,
        simulateError: Boolean = false
    ): Flow<String>
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = false

    override fun generateReplyStream(
        prompt: String,
        history: List<AiConversationTurn>,
        simulateError: Boolean
    ): Flow<String> = flow {
        delay(320L)
        if (simulateError) {
            throw IllegalStateException(
                "Could not reach the AI service right now. Check your connection and tap Try again."
            )
        }

        val fullReply = buildSampleReply(prompt)
        val tokens = fullReply.split(" ")
        val buffer = StringBuilder()
        tokens.forEachIndexed { index, word ->
            if (index > 0) buffer.append(' ')
            buffer.append(word)
            emit(buffer.toString())
            if (index % 3 == 0) {
                delay(28L)
            }
        }
    }

    private fun buildSampleReply(prompt: String): String {
        val trimmed = prompt.trim()
        val lower = trimmed.lowercase()

        if (RtlDetector.isMostlyRtl(trimmed)) {
            val isHebrew = trimmed.any { it in '\u0590'..'\u05FF' }
            return if (isHebrew) {
                """
                [תגובה לדוגמה — נדרשת הגדרת Firebase להפעלת Gemini בזמן אמת]

                קיבלתי את ההודעה שלך: "$trimmed"

                כדי להפיק תשובות אמיתיות בזמן אמת בעברית, צריך להפעיל את Firebase AI Logic ב-AI Studio. בינתיים אפשר לבדוק את כיוון הטקסט (RTL), העתקת תשובה, היסטוריית שיחות והגדרות.
                """.trimIndent()
            } else {
                """
                [رد تجريبي — يتطلب تفعيل Firebase لتشغيل Gemini المباشر]

                إليك 3 أفكار سريعة للفيديو بناءً على طلبك:

                1. فكرة "قاعدة الـ 20 دقيقة": كيف تقسّم تعلم أي مهارة جديدة إلى خطوات يومية بسيطة.
                2. "أشهر 3 أخطاء للمبتدئين": ابدأ بسؤال جذاب، ثم قدّم الحل في أقل من 45 ثانية.
                3. "تحدي 7 أيام": شارك تقدمك الحقيقي من اليوم الأول حتى النتيجة النهائية.

                ملاحظة: هذه إجابة نموذجية فقط لاختبار اللغة العربية واتجاه الكتابة من اليمين إلى اليسار (RTL). عند تفعيل Firebase، ستحصل على ردود حقيقية مباشرة من Gemini.
                """.trimIndent()
            }
        }

        return when {
            "video" in lower || "script" in lower || "youtube" in lower || "tiktok" in lower || "short" in lower -> {
                """
                [Sample reply — Enable Firebase for live Gemini AI]

                Here is a simple 60-second short video script structure for your topic:

                • Hook (0–5s): "Most people try to fix this the hard way—try these 3 small shifts instead."
                • Point 1 (5–20s): Pick one concrete action viewers can do in under two minutes today.
                • Point 2 (20–38s): Share a quick before-and-after example so it feels real and practical.
                • Point 3 (38–52s): Give them one simple way to stay consistent for the next 7 days.
                • Close (52–60s): "Save this for tomorrow morning, and tell me which habit you will test first."

                Tip: Swap in your own story in Point 2 to make it stand out. Once Firebase is enabled, Mordence AI will generate tailored scripts with Gemini.
                """.trimIndent()
            }
            "learn" in lower || "study" in lower || "plan" in lower || "spanish" in lower || "course" in lower -> {
                """
                [Sample reply — Enable Firebase for live Gemini AI]

                Here is a clear 5-day beginner study plan you can adjust to your pace:

                • Day 1 — Essentials (20 min): Learn the 15 most useful words and practice saying them aloud.
                • Day 2 — Short Phrases (20 min): Build 5 everyday sentences you would actually use.
                • Day 3 — Listening (20 min): Watch a short slow-paced clip and note 3 new phrases.
                • Day 4 — Quick Practice (25 min): Speak or write a 4-line mini dialogue about your day.
                • Day 5 — Review (15 min): Re-read everything once, quiz yourself, and pick next week's goal.

                Keep sessions light and repeatable. Connect Firebase anytime to get personalized, live Gemini tutoring.
                """.trimIndent()
            }
            "explain" in lower || "compound" in lower || "how" in lower || "why" in lower || "what is" in lower -> {
                """
                [Sample reply — Enable Firebase for live Gemini AI]

                Here is a plain-language breakdown:

                1. The big idea: Start with one simple rule instead of memorizing jargon. For compound interest, your money earns interest—and then that new interest starts earning interest too.
                2. A quick example: Putting aside a modest amount every month early on often beats saving twice as much later, because time multiplies every deposit.
                3. Why it matters: Consistency beats perfection. Even small, boring steps add up faster than people expect.

                Ask a follow-up question anytime to zoom into one step. Live Gemini answers turn on once Firebase is enabled.
                """.trimIndent()
            }
            else -> {
                """
                [Sample reply — Enable Firebase for live Gemini AI]

                Thanks for asking about "$trimmed".

                Here is how I can help once live Gemini AI is connected:
                • Give a clear, direct answer in your own language (including RTL languages).
                • Break tricky concepts into plain steps with everyday examples.
                • Build custom learning plans, practice quizzes, or short video ideas and scripts.

                Right now Mordence AI is running in local preview mode with sample responses so you can explore every screen safely.
                """.trimIndent()
            }
        }
    }
}

object RtlDetector {
    private val rtlRanges = listOf(
        '\u0590'..'\u05FF', // Hebrew
        '\u0600'..'\u06FF', // Arabic
        '\u0750'..'\u077F', // Arabic Supplement
        '\u08A0'..'\u08FF', // Arabic Extended-A
        '\uFB50'..'\uFDFF', // Arabic Presentation Forms-A
        '\uFE70'..'\uFEFF'  // Arabic Presentation Forms-B
    )

    fun isMostlyRtl(text: String): Boolean {
        var rtlCount = 0
        var ltrCount = 0
        for (ch in text) {
            when {
                rtlRanges.any { ch in it } -> rtlCount++
                ch in 'A'..'Z' || ch in 'a'..'z' -> ltrCount++
            }
        }
        return rtlCount > 0 && rtlCount >= ltrCount
    }
}
