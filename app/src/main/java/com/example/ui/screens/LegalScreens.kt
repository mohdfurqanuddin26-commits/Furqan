package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

private data class LegalSection(val heading: String, val body: String)

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    LegalDocumentScreen(
        title = stringResource(R.string.privacy_title),
        sections = listOf(
            LegalSection(
                "1. Local Preview vs. Cloud Mode",
                "In this local preview build, your chats, settings, and 18+ age confirmation stay on your device only. When Firebase Authentication and Firestore are enabled, account profiles and chats are synced privately per user ID so only you can view or delete your own conversations."
            ),
            LegalSection(
                "2. Information We Handle",
                "• Account basics (when Google Sign-In is connected): display name, email, and unique account ID.\n• Conversations: prompts you submit and replies generated for you.\n• Preferences: text size, layout direction, and age confirmation status.\n• Usage window timestamps: stored on the server in production to enforce Free and Pro plan rules."
            ),
            LegalSection(
                "3. AI Processing & Safety",
                "Do not enter passwords, payment card numbers, government IDs, or sensitive medical/legal secrets into chat. Once live Gemini AI is enabled via Firebase AI Logic, prompts are sent securely over HTTPS to generate replies without embedding private API keys in the app."
            ),
            LegalSection(
                "4. Payments & Secret Keys",
                "Mordence AI never stores raw credit card numbers in the app. When monthly Pro billing is enabled, payments run through Stripe Checkout (starting in test mode) on a trusted server that keeps secret keys hidden and sends cancellation controls through Stripe's customer portal."
            ),
            LegalSection(
                "5. Deleting Your Data",
                "You can delete individual chats, delete all chats, or choose Delete account & all data from Settings at any time. In production, account deletion removes both your local device cache and your cloud profile and chat records."
            ),
            LegalSection(
                "6. Adults 18+ Only",
                "Mordence AI is intended strictly for adults aged 18 and older worldwide. We do not knowingly collect data from anyone under 18."
            )
        ),
        onBack = onBack
    )
}

@Composable
fun TermsOfServiceScreen(onBack: () -> Unit) {
    LegalDocumentScreen(
        title = stringResource(R.string.terms_title),
        sections = listOf(
            LegalSection(
                "1. Eligibility (18+ Only)",
                "By using Mordence AI, you confirm that you are at least 18 years old and legally able to enter into these terms in your country or region."
            ),
            LegalSection(
                "2. AI Can Make Mistakes",
                "Mordence AI is a helpful companion for questions, explanations, learning, and video scripting—not a licensed doctor, lawyer, or financial advisor. AI responses can be incomplete or inaccurate, so always verify important information independently."
            ),
            LegalSection(
                "3. Free & Pro Plan Rules",
                "• Free plan: One 4-hour chat window every 24 hours, starting at your first message.\n• Pro plan: No daily time limit, with fair-use protection against automated bots, scraping, and extreme abuse.\n• Server verification: In production, limits and subscription status are checked on the server to keep access fair for everyone."
            ),
            LegalSection(
                "4. Subscriptions & Easy Cancelling",
                "Pro is a monthly recurring subscription handled through Stripe Checkout (initially in test mode). You can cancel easily at any time without penalty; access continues until the end of your current billing period."
            ),
            LegalSection(
                "5. Acceptable Use",
                "You agree not to use Mordence AI for illegal activity, harassment, fraud, malware, automated bot attacks, or attempts to bypass usage limits or access another user's chats."
            ),
            LegalSection(
                "6. Draft Notice",
                "These draft terms are a starting template for Mordence AI. Have a qualified legal advisor tailor them to your business entity, jurisdiction (e.g., GDPR/CCPA), and refund policies before public release."
            )
        ),
        onBack = onBack
    )
}

@Composable
private fun LegalDocumentScreen(
    title: String,
    sections: List<LegalSection>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("legal_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.legal_draft_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                sections.forEach { section ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = section.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
