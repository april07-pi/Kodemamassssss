package com.example.data

enum class Language(
    val code: String,
    val displayName: String,
    val nativeName: String = displayName,
    val flag: String = "🇿🇦"
) {
    ENGLISH("en", "English", "English"),
    ZULU("zu", "isiZulu", "isiZulu"),
    XHOSA("xh", "isiXhosa", "isiXhosa"),
    AFRIKAANS("af", "Afrikaans", "Afrikaans"),
    SEPEDI("nso", "Sepedi", "Sesotho sa Leboa"),
    TSWANA("tn", "Setswana", "Setswana"),
    SOTHO("st", "Sesotho", "Sesotho"),
    TSONGA("ts", "Xitsonga", "Xitsonga"),
    SWAZI("ss", "siSwati", "siSwati"),
    VENDA("ve", "Tshivenda", "Tshivenḓa"),
    NDEBELE("nr", "isiNdebele", "isiNdebele"),
    SIGN_LANGUAGE("sasl", "Sign Language", "SASL (Sign Language)");

    val localName: String get() = nativeName

    companion object {
        fun fromCode(code: String): Language {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}
