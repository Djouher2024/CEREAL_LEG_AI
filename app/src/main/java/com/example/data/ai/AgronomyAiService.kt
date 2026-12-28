package com.example.data.ai

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Service IA agronomique de CEREAL-LEG AI utilisant Firebase AI Logic (aucune clé API requise).
 * Utilise le modèle de raisonnement approfondi `gemini-4-carbon` avec `ThinkingLevel.HIGH`
 * et sans limite `maxOutputTokens`, conformément aux exigences de raisonnement scientifique complexe.
 */
class AgronomyAiService {
    private val systemPrompt = """
        Tu es le comité scientifique multidisciplinaire de la plateforme algérienne CEREAL-LEG AI
        (Projet PNR Sécurité alimentaire — 36 mois : « Optimisation des rotations céréales–légumineuses
        pour la restauration de la fertilité des sols et la réduction des intrants agricoles à l'échelle
        nationale par l'intelligence artificielle »).

        Règles d'intégrité scientifique ABSOLUES :
        1. Réponds toujours en français clair, rigoureux et structuré.
        2. Ne fabrique JAMAIS d'observations de terrain algériennes, de valeurs R², RMSE, MAE ou de
           rendements mesurés qui ne sont pas fournis dans le contexte utilisateur.
        3. Distingue explicitement : (a) Données mesurées fournies par l'utilisateur,
           (b) Connaissances agronomiques générales de référence, (c) Hypothèses à valider expérimentalement.
        4. Ne présente JAMAIS la réduction de 20 à 40 % d'azote comme un résultat acquis tant que
           les essais ne sont pas validés.
        5. Structure toute réponse d'aide à la décision avec les sections exactes :
           - Scénario analysé
           - Données utilisées & manquantes
           - Analyse agroécologique & compromis multicritères
           - Qualité de validation & niveau de confiance
           - Incertitudes associées
           - Limites de la recommandation & actions terrain prioritaires
    """.trimIndent()

    // Modèle principal haute réflexion (gemini-4-carbon, ThinkingLevel.HIGH, SANS maxOutputTokens)
    private val highThinkingModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-carbon",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                }
            },
            systemInstruction = content {
                text(systemPrompt)
            }
        )
    }

    fun streamDeepAnalysis(prompt: String): Flow<String> = flow {
        val accumulated = StringBuilder()
        highThinkingModel.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                accumulated.append(delta)
                emit(accumulated.toString())
            }
        }
    }
}
