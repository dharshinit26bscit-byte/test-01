package com.polliva.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import com.polliva.app.model.AppLanguage

data class PollivaStrings(
    val tabFeed: String,
    val tabExplore: String,
    val tabBoard: String,
    val tabProfile: String,
    val feedSubtitle: String,
    val heroTitle: String,
    val heroLaunchPoll: String,
    val trendingPolls: String,
    val recommendedForYou: String,
    val exploreTitle: String,
    val boardTitle: String,
    val appearanceTitle: String,
    val themeModeLabel: String,
    val fontSizeLabel: String,
    val voiceAssistLabel: String,
    val languageLabel: String
)

val LocalPollivaStrings = staticCompositionLocalOf { stringsFor(AppLanguage.ENGLISH) }

fun stringsFor(language: AppLanguage): PollivaStrings = when (language) {
    AppLanguage.ENGLISH -> PollivaStrings(
        tabFeed = "Feed",
        tabExplore = "Explore",
        tabBoard = "Board",
        tabProfile = "Profile",
        feedSubtitle = "Live community pulse",
        heroTitle = "Ask the community in seconds.",
        heroLaunchPoll = "+ Launch a Poll",
        trendingPolls = "Trending Polls",
        recommendedForYou = "Recommended For You",
        exploreTitle = "Explore",
        boardTitle = "Decision Board",
        appearanceTitle = "Appearance & Accessibility",
        themeModeLabel = "Theme Mode",
        fontSizeLabel = "Font Size",
        voiceAssistLabel = "Voice Assistance (Read Aloud)",
        languageLabel = "Language"
    )

    AppLanguage.SPANISH -> PollivaStrings(
        tabFeed = "Inicio",
        tabExplore = "Explorar",
        tabBoard = "Tablero",
        tabProfile = "Perfil",
        feedSubtitle = "Pulso comunitario en vivo",
        heroTitle = "Pregunta a la comunidad en segundos.",
        heroLaunchPoll = "+ Crear Encuesta",
        trendingPolls = "Tendencias",
        recommendedForYou = "Recomendado para ti",
        exploreTitle = "Explorar",
        boardTitle = "Decisiones",
        appearanceTitle = "Apariencia y Accesibilidad",
        themeModeLabel = "Tema",
        fontSizeLabel = "Tamaño de fuente",
        voiceAssistLabel = "Asistente de voz (Leer)",
        languageLabel = "Idioma"
    )

    AppLanguage.FRENCH -> PollivaStrings(
        tabFeed = "Accueil",
        tabExplore = "Explorer",
        tabBoard = "Conseil",
        tabProfile = "Profil",
        feedSubtitle = "Pouls communautaire en direct",
        heroTitle = "Interrogez la communauté en secondes.",
        heroLaunchPoll = "+ Lancer un sondage",
        trendingPolls = "Tendances",
        recommendedForYou = "Recommandé pour vous",
        exploreTitle = "Explorer",
        boardTitle = "Décisions",
        appearanceTitle = "Apparence & Accessibilité",
        themeModeLabel = "Thème",
        fontSizeLabel = "Taille du texte",
        voiceAssistLabel = "Assistant vocal (Lire)",
        languageLabel = "Langue"
    )

    AppLanguage.HINDI -> PollivaStrings(
        tabFeed = "फ़ीड",
        tabExplore = "खोजें",
        tabBoard = "बोर्ड",
        tabProfile = "प्रोफ़ाइल",
        feedSubtitle = "लाइव कम्युनिटी पल्स",
        heroTitle = "सेकंडों में समुदाय से पूछें।",
        heroLaunchPoll = "+ पोल शुरू करें",
        trendingPolls = "ट्रेंडिंग पोल",
        recommendedForYou = "आपके लिए सुझाव",
        exploreTitle = "खोजें",
        boardTitle = "निर्णय बोर्ड",
        appearanceTitle = "थीम और एक्सेसिबिलिटी",
        themeModeLabel = "थीम मोड",
        fontSizeLabel = "फ़ॉन्ट आकार",
        voiceAssistLabel = "वॉइस असिस्टेंस (सुनें)",
        languageLabel = "भाषा"
    )
}
