package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.OriginCalculatedBg
import com.example.ui.theme.OriginCalculatedColor
import com.example.ui.theme.OriginEstimatedBg
import com.example.ui.theme.OriginEstimatedColor
import com.example.ui.theme.OriginMeasuredBg
import com.example.ui.theme.OriginMeasuredColor
import com.example.ui.theme.ZoneArideColor
import com.example.ui.theme.ZoneHumideColor
import com.example.ui.theme.ZoneSemiArideColor
import com.example.ui.theme.ZoneSubhumideColor

enum class BioclimaticZone(
    val labelFr: String,
    val rainfallRange: String,
    val representativeWilayas: String,
    val mainConstraint: String,
    val typicalSoil: String,
    val color: Color,
    val defaultLat: Double,
    val defaultLon: Double,
    val recommendedLegumes: List<String>,
    val recommendedCereals: List<String>,
) {
    HUMIDE(
        labelFr = "Humide",
        rainfallRange = "> 800 mm/an",
        representativeWilayas = "Jijel, Skikda, Bejaïa, El Tarf, Tizi Ouzou",
        mainConstraint = "Lessivage de l'azote, pression fongique et hydromorphie hivernale",
        typicalSoil = "Argilo-limoneux à brun forestier, pH 5,8–7,2",
        color = ZoneHumideColor,
        defaultLat = 36.82,
        defaultLon = 5.77,
        recommendedLegumes = listOf("Féverole", "Pois fourrager", "Vesce"),
        recommendedCereals = listOf("Blé tendre", "Blé dur", "Orge")
    ),
    SUBHUMIDE(
        labelFr = "Subhumide",
        rainfallRange = "600 – 800 mm/an",
        representativeWilayas = "Guelma, Constantine, Alger (Mitidja), Médéa, Souk Ahras",
        mainConstraint = "Compaction des sols, épuisement de la matière organique, mauvaises herbes",
        typicalSoil = "Vertisols et sols calcimagnésiques profonds, pH 7,0–8,0",
        color = ZoneSubhumideColor,
        defaultLat = 36.46,
        defaultLon = 7.43,
        recommendedLegumes = listOf("Féverole", "Pois chiche", "Lentille", "Vesce"),
        recommendedCereals = listOf("Blé dur", "Blé tendre")
    ),
    SEMI_ARIDE(
        labelFr = "Semi-aride",
        rainfallRange = "300 – 600 mm/an",
        representativeWilayas = "Sétif, Bordj Bou Arréridj, Tiaret, Batna, Sidi Bel Abbès",
        mainConstraint = "Stress hydrique printanier, gelées tardives, faible MO (<1,5 %)",
        typicalSoil = "Calcaires à croûte calcaire, limono-argileux, pH 7,8–8,4",
        color = ZoneSemiArideColor,
        defaultLat = 36.19,
        defaultLon = 5.41,
        recommendedLegumes = listOf("Pois chiche", "Lentille", "Vesce", "Pois fourrager"),
        recommendedCereals = listOf("Blé dur", "Orge")
    ),
    ARIDE(
        labelFr = "Aride",
        rainfallRange = "< 300 mm/an",
        representativeWilayas = "Biskra, Djelfa, M'Sila, Laghouat, El Bayadh",
        mainConstraint = "Sécheresse sévère, salinisation secondaire, érosion éolienne",
        typicalSoil = "Sableux à limono-sableux gypso-calcaires, pH 8,0–8,8",
        color = ZoneArideColor,
        defaultLat = 34.85,
        defaultLon = 5.73,
        recommendedLegumes = listOf("Vesce", "Pois fourrager", "Lentille (irrigué)"),
        recommendedCereals = listOf("Orge", "Blé dur (irrigué)")
    );

    companion object {
        fun fromRaw(raw: String?): BioclimaticZone =
            entries.firstOrNull { it.name == raw } ?: SEMI_ARIDE
    }
}

enum class DataOrigin(
    val labelFr: String,
    val badgeShort: String,
    val color: Color,
    val bgColor: Color,
    val description: String,
) {
    MEASURED(
        labelFr = "Mesuré",
        badgeShort = "MES",
        color = OriginMeasuredColor,
        bgColor = OriginMeasuredBg,
        description = "Observation de terrain ou analyse de laboratoire réelle"
    ),
    CALCULATED(
        labelFr = "Calculé",
        badgeShort = "CAL",
        color = OriginCalculatedColor,
        bgColor = OriginCalculatedBg,
        description = "Indicateur dérivé par formule agronomique traçable"
    ),
    ESTIMATED(
        labelFr = "Estimé / Indicatif",
        badgeShort = "EST",
        color = OriginEstimatedColor,
        bgColor = OriginEstimatedBg,
        description = "Valeur de référence, simulation pédagogique ou estimation non validée"
    );

    companion object {
        fun fromRaw(raw: String?): DataOrigin =
            entries.firstOrNull { it.name == raw } ?: ESTIMATED
    }
}

enum class SystemType(val labelFr: String, val shortLabel: String) {
    MONOCULTURE("Monoculture céréalière", "Monoculture"),
    CEREALE_LEGUMINEUSE("Rotation céréale–légumineuse", "Céréale–Lég."),
    DIVERSIFIEE("Rotation diversifiée", "Diversifiée");

    companion object {
        fun fromRaw(raw: String?): SystemType =
            entries.firstOrNull { it.name == raw } ?: CEREALE_LEGUMINEUSE
    }
}

enum class ValidationStatus(val labelFr: String) {
    EN_ATTENTE("En attente"),
    A_VALIDER("À valider"),
    VALIDE("Validé");

    companion object {
        fun fromRaw(raw: String?): ValidationStatus =
            entries.firstOrNull { it.name == raw } ?: EN_ATTENTE
    }
}

enum class WorkshopStatus(val labelFr: String) {
    PLANIFIE("Planifié"),
    EN_COURS("En cours"),
    REALISE("Réalisé");

    companion object {
        fun fromRaw(raw: String?): WorkshopStatus =
            entries.firstOrNull { it.name == raw } ?: PLANIFIE
    }
}

enum class ParticipantRole(val labelFr: String) {
    AGRICULTEUR("Agriculteur"),
    TECHNICIEN("Technicien"),
    CHERCHEUR("Chercheur"),
    PARTENAIRE("Partenaire");

    companion object {
        fun fromRaw(raw: String?): ParticipantRole =
            entries.firstOrNull { it.name == raw } ?: AGRICULTEUR
    }
}

enum class OiacStatus(val labelFr: String) {
    PLANIFIE("Planifié"),
    EN_COURS("En cours"),
    VALIDE("Validé");

    companion object {
        fun fromRaw(raw: String?): OiacStatus =
            entries.firstOrNull { it.name == raw } ?: PLANIFIE
    }
}

enum class DeliverableStatus(val labelFr: String) {
    NON_DEMARRE("Non démarré"),
    EN_COURS("En cours"),
    EN_VALIDATION("En validation"),
    ATTEINT("Atteint");

    companion object {
        fun fromRaw(raw: String?): DeliverableStatus =
            entries.firstOrNull { it.name == raw } ?: EN_COURS
    }
}

object CropCatalog {
    val cereals = listOf("Blé dur", "Blé tendre", "Orge")
    val legumes = listOf("Pois chiche", "Lentille", "Féverole", "Pois fourrager", "Vesce")
    val allCrops = cereals + legumes
    val campaigns = listOf("2025/2026", "2026/2027", "2027/2028", "2028/2029")

    fun isLegume(crop: String): Boolean = legumes.any { it.equals(crop, ignoreCase = true) }
    fun isCereal(crop: String): Boolean = cereals.any { it.equals(crop, ignoreCase = true) }
}
