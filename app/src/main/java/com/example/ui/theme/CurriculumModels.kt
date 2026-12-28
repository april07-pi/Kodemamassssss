package com.example.ui.theme

data class StepLocaleText(
    val title: String,
    val desc: String,
    val task: String
)

data class QuizLocaleText(
    val question: String,
    val explanation: String,
    val options: List<String>? = null
)

object CurriculumLocalization {

    private val allStepTranslations: Map<String, Map<String, StepLocaleText>> by lazy {
        buildMap {
            putAll(curriculumWebSteps)
            putAll(curriculumPythonMobileSteps)
            putAll(curriculumAiDesignSteps)
            putAll(curriculumGithubWebSteps)
            putAll(curriculumGithubAppAiSteps)
            putAll(curriculumProductiveSteps)
            putAll(curriculumProductiveMoreSteps)
        }
    }

    private val allQuizTranslations: Map<String, Map<String, QuizLocaleText>> by lazy {
        buildMap {
            putAll(curriculumWebQuizzes)
            putAll(curriculumPythonMobileQuizzes)
            putAll(curriculumAiDesignQuizzes)
            putAll(curriculumGithubQuizzes)
            putAll(curriculumProductiveQuizzes)
        }
    }

    fun getStepTitle(stepId: String, lang: String, defaultTitle: String): String {
        if (lang == "en") return defaultTitle
        return allStepTranslations[stepId]?.get(lang)?.title ?: defaultTitle
    }

    fun getStepDescription(
        stepId: String,
        lang: String,
        englishDesc: String,
        zuluFallback: String = ""
    ): String {
        if (lang == "en") return englishDesc
        val localized = allStepTranslations[stepId]?.get(lang)?.desc
        if (!localized.isNullOrBlank()) return localized
        if (lang == "zu" && zuluFallback.isNotBlank()) return zuluFallback
        return englishDesc
    }

    fun getStepTask(stepId: String, lang: String, defaultTask: String): String {
        if (lang == "en") return defaultTask
        return allStepTranslations[stepId]?.get(lang)?.task ?: defaultTask
    }

    fun getQuizQuestion(
        quizId: String,
        lang: String,
        englishQ: String,
        zuluFallback: String = ""
    ): String {
        if (lang == "en") return englishQ
        val localized = allQuizTranslations[quizId]?.get(lang)?.question
        if (!localized.isNullOrBlank()) return localized
        if (lang == "zu" && zuluFallback.isNotBlank()) return zuluFallback
        return englishQ
    }

    fun getQuizOption(
        quizId: String,
        optionIndex: Int,
        lang: String,
        defaultOption: String
    ): String {
        if (lang == "en") return defaultOption
        return allQuizTranslations[quizId]?.get(lang)?.options?.getOrNull(optionIndex)
            ?: defaultOption
    }

    fun getQuizExplanation(quizId: String, lang: String, defaultExp: String): String {
        if (lang == "en") return defaultExp
        return allQuizTranslations[quizId]?.get(lang)?.explanation ?: defaultExp
    }
}
