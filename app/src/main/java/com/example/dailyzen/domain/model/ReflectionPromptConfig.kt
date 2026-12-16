package com.example.dailyzen.domain.model

/**
 * Configurable prompt lists for Morning preparation and Evening reflection flows.
 */
data class ReflectionPromptConfig(
    val morningPrompts: List<String> = DEFAULT_MORNING_PROMPTS,
    val eveningPrompts: List<String> = DEFAULT_EVENING_PROMPTS
) {
    companion object {
        val DEFAULT_MORNING_PROMPTS: List<String> = listOf(
            "What is the most important thing today?",
            "What do I want to accomplish?",
            "What am I grateful for?",
            "How am I feeling right now?",
            "What might distract me today?"
        )

        val DEFAULT_EVENING_PROMPTS: List<String> = listOf(
            "What went well today?",
            "What could have gone better?",
            "What did I learn?",
            "Did I achieve my priorities?",
            "How am I feeling now?"
        )
    }
}
