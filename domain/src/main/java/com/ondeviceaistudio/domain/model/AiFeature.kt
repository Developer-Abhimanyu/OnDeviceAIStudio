package com.ondeviceaistudio.domain.model

enum class AiFeature(
    val displayName: String,
    val description: String
) {
    SUMMARIZATION(
        displayName = "Summarization",
        description = "Generate concise summaries from long text."
    ),

    PROOFREADING(
        displayName = "Proofreading",
        description = "Find and correct grammar and writing mistakes."
    ),

    REWRITING(
        displayName = "Rewriting",
        description = "Rewrite text in different writing styles."
    ),

    IMAGE_DESCRIPTION(
        displayName = "Image Description",
        description = "Generate descriptions of selected images."
    ),

    SPEECH_TO_TEXT(
        displayName = "Speech-to-Text",
        description = "Convert spoken words into written text."
    ),

    TRANSLATION(
        displayName = "Translation",
        description = "Translate text between supported languages."
    )
}