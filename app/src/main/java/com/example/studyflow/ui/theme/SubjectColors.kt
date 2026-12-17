package com.example.studyflow.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

data class TagColors(val container: Color, val content: Color)

private val lightTags = mapOf(
    "green" to TagColors(Color(0xFFE4EEE6), Color(0xFF2F5D3A)),
    "amber" to TagColors(Color(0xFFF3E7D8), Color(0xFF7A4B12)),
    "violet" to TagColors(Color(0xFFE6E3F3), Color(0xFF4A3F87)),
    "blue" to TagColors(Color(0xFFE1ECF4), Color(0xFF2B5878)),
    "rose" to TagColors(Color(0xFFF2E1E1), Color(0xFF8A3434)),
    "teal" to TagColors(Color(0xFFDDEFEC), Color(0xFF22605A)),
    "slate" to TagColors(Color(0xFFE5E7EB), Color(0xFF3F4652)),
    "neutral" to TagColors(Color(0xFFECEAE4), Color(0xFF4A4852))
)

private val darkTags = mapOf(
    "green" to TagColors(Color(0xFF23362A), Color(0xFFA9D3B3)),
    "amber" to TagColors(Color(0xFF3B2E1C), Color(0xFFE8C48E)),
    "violet" to TagColors(Color(0xFF2E2A45), Color(0xFFC5BDF2)),
    "blue" to TagColors(Color(0xFF1F3142), Color(0xFFA6C8E6)),
    "rose" to TagColors(Color(0xFF3D2424), Color(0xFFEBB3B3)),
    "teal" to TagColors(Color(0xFF1C3633), Color(0xFF9FD9D0)),
    "slate" to TagColors(Color(0xFF2A2E35), Color(0xFFC3C8D2)),
    "neutral" to TagColors(Color(0xFF2E2E34), Color(0xFFC9C6D0))
)

private fun tagKey(subject: String): String = when (subject) {
    "Android" -> "green"
    "Math" -> "amber"
    "AI" -> "violet"
    "Programming" -> "blue"
    "University" -> "rose"
    "Languages" -> "teal"
    "Cybersecurity" -> "slate"
    else -> "neutral"
}

@Composable
@ReadOnlyComposable
fun subjectTagColors(subject: String): TagColors {
    val palette = if (LocalDarkTheme.current) darkTags else lightTags
    return palette.getValue(tagKey(subject))
}
