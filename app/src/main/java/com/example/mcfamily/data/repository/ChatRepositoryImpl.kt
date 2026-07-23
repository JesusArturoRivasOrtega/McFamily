package com.example.mcfamily.data.repository

import com.example.mcfamily.domain.model.ChatMessage
import com.example.mcfamily.domain.repository.ChatRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private enum class ChatIntent {
    EMOTIONAL_SUPPORT,
    INFORMATION,
    RELAXATION,
    HUMAN_SUPPORT,
    URGENT_HELP,
    TREATMENT,
    HOUSE,
    SERVICES,
    RESOURCES,
    APPOINTMENTS,
    GRATITUDE,
    UNKNOWN
}

private enum class ConversationStage {
    WELCOME,
    EXPLORING_NEED,
    EMOTIONAL_FLOW,
    INFORMATION_FLOW,
    SERVICE_FLOW,
    URGENT_FLOW
}

@Singleton
class ChatRepositoryImpl @Inject constructor() : ChatRepository {

    private val messagesFlow = MutableStateFlow<List<ChatMessage>>(emptyList())
    private var currentStage: ConversationStage = ConversationStage.WELCOME

    override fun getMessages(familyId: String): Flow<List<ChatMessage>> = messagesFlow

    override suspend fun sendMessage(
        familyId: String,
        message: String
    ): Result<ChatMessage> {
        return try {
            val trimmed = message.trim()
            if (trimmed.isBlank()) {
                return Result.failure(IllegalArgumentException("El mensaje no puede estar vacío"))
            }

            val userMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                content = trimmed,
                isFromUser = true
            )

            val current = messagesFlow.value.toMutableList()
            current.add(userMsg)
            messagesFlow.value = current.toList()

            delay(700)

            val botResponse = generateBotResponse(trimmed)
            current.add(botResponse)
            messagesFlow.value = current.toList()

            Result.success(botResponse)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getInitialGreeting(): ChatMessage {
        val greeting = ChatMessage(
            id = UUID.randomUUID().toString(),
            content = "Hola, soy tu asistente de apoyo de McCare Family. Estoy aquí para escucharte, orientarte y acompañarte. ¿Qué necesitas hoy?",
            isFromUser = false,
            quickReplies = listOf(
                "Me siento abrumada",
                "Tengo una duda",
                "Quiero ver servicios",
                "Necesito ayuda urgente"
            )
        )
        currentStage = ConversationStage.EXPLORING_NEED
        messagesFlow.value = listOf(greeting)
        return greeting
    }

    override suspend fun resetConversation() {
        messagesFlow.value = emptyList()
        currentStage = ConversationStage.WELCOME
        getInitialGreeting()
    }

    private fun generateBotResponse(userMessage: String): ChatMessage {
        val normalized = normalize(userMessage)
        val intent = detectIntent(normalized)

        val (response, replies, nextStage) = when (intent) {
            ChatIntent.URGENT_HELP -> {
                Triple(
                    "Siento mucho que estés pasando por este momento. No tienes que manejarlo sola. Si sientes que necesitas ayuda inmediata, te recomiendo contactar a una persona de apoyo o usar la línea de atención 24/7 ahora mismo.",
                    listOf("Llamar ahora", "Hablar con trabajo social", "Seguir aquí conmigo"),
                    ConversationStage.URGENT_FLOW
                )
            }

            ChatIntent.EMOTIONAL_SUPPORT -> {
                Triple(
                    "Gracias por decirme cómo te sientes. Lo que estás viviendo es importante. Puedo ayudarte a calmarte con una técnica breve, escucharte un poco más o ayudarte a contactar apoyo humano.",
                    listOf("Quiero calmarme", "Quiero desahogarme", "Hablar con alguien"),
                    ConversationStage.EMOTIONAL_FLOW
                )
            }

            ChatIntent.RELAXATION -> {
                Triple(
                    "Vamos paso a paso.\n\nPrueba esto ahora:\n1. Inhala por 4 segundos.\n2. Sostén 4 segundos.\n3. Exhala lentamente por 6 segundos.\n\nRepite 3 veces.\n\nDespués puedes probar:\n• Relajar hombros y mandíbula\n• Tomar un vaso de agua\n• Escribir lo que sientes en una frase corta",
                    listOf("Me siento un poco mejor", "Quiero otra técnica", "Hablar con alguien"),
                    ConversationStage.EMOTIONAL_FLOW
                )
            }

            ChatIntent.HUMAN_SUPPORT -> {
                Triple(
                    "Buscar apoyo humano puede ayudarte mucho. Puedes contactar al equipo de Trabajo Social o usar la línea de apoyo 24/7 si necesitas atención más inmediata.",
                    listOf("Llamar ahora", "Otra pregunta", "Técnicas de relajación"),
                    ConversationStage.SERVICE_FLOW
                )
            }

            ChatIntent.INFORMATION -> {
                Triple(
                    "Claro, estoy aquí para ayudarte. ¿Sobre qué tema necesitas información?",
                    listOf("Sobre el tratamiento", "Sobre la casa", "Sobre los servicios", "Sobre mis citas"),
                    ConversationStage.INFORMATION_FLOW
                )
            }

            ChatIntent.TREATMENT -> {
                Triple(
                    "Puedo orientarte con información general del tratamiento y ayudarte a encontrar recursos claros. También es importante confirmar detalles médicos directamente con el equipo de salud que atiende a tu hijo.",
                    listOf("Ver recursos", "Preparar preguntas para el médico", "Otra duda"),
                    ConversationStage.INFORMATION_FLOW
                )
            }

            ChatIntent.HOUSE -> {
                Triple(
                    "Puedo ayudarte con información sobre la casa, hospedaje, convivencia y apoyos disponibles. Dime qué necesitas revisar y te oriento paso a paso.",
                    listOf("Reglas de la casa", "Hospedaje", "Servicios disponibles", "Otra duda"),
                    ConversationStage.SERVICE_FLOW
                )
            }

            ChatIntent.SERVICES -> {
                Triple(
                    "Estos son algunos temas en los que puedo orientarte dentro de los servicios disponibles:",
                    listOf("Trabajo social", "Apoyo emocional", "Recursos informativos", "Hospedaje y casa"),
                    ConversationStage.SERVICE_FLOW
                )
            }

            ChatIntent.RESOURCES -> {
                Triple(
                    "Tenemos recursos útiles en lenguaje claro sobre tratamiento, bienestar emocional, apoyo financiero y orientación para cuidadores. Puedes revisarlos según lo que más necesites ahora.",
                    listOf("Ver recursos", "Apoyo financiero", "Bienestar emocional", "Tratamiento"),
                    ConversationStage.INFORMATION_FLOW
                )
            }

            ChatIntent.APPOINTMENTS -> {
                Triple(
                    "También puedo ayudarte con tus citas médicas. Puedes revisar recordatorios, dudas sobre organización o preparar lo que necesitas llevar a la consulta.",
                    listOf("Ver mis citas", "Qué llevar a la cita", "Tengo otra duda"),
                    ConversationStage.INFORMATION_FLOW
                )
            }

            ChatIntent.GRATITUDE -> {
                Triple(
                    "Con gusto. Estoy aquí para acompañarte. ¿Quieres que sigamos con otra duda o prefieres que te muestre opciones útiles?",
                    listOf("Tengo otra duda", "Técnicas de relajación", "Ver servicios"),
                    currentStage
                )
            }

            ChatIntent.UNKNOWN -> {
                val fallback = when (currentStage) {
                    ConversationStage.EMOTIONAL_FLOW -> Triple(
                        "Sigo aquí contigo. ¿Quieres contarme un poco más o prefieres que hagamos algo práctico para ayudarte a sentirte un poco mejor?",
                        listOf("Quiero desahogarme", "Quiero otra técnica", "Hablar con alguien"),
                        ConversationStage.EMOTIONAL_FLOW
                    )

                    ConversationStage.INFORMATION_FLOW -> Triple(
                        "Puedo ayudarte mejor si eliges el tema de tu duda.",
                        listOf("Tratamiento", "Casa", "Servicios", "Citas"),
                        ConversationStage.INFORMATION_FLOW
                    )

                    ConversationStage.SERVICE_FLOW -> Triple(
                        "Puedo orientarte sobre los apoyos y servicios disponibles para tu familia.",
                        listOf("Trabajo social", "Apoyo emocional", "Hospedaje", "Recursos"),
                        ConversationStage.SERVICE_FLOW
                    )

                    ConversationStage.URGENT_FLOW -> Triple(
                        "Estoy aquí contigo. Si sientes que necesitas ayuda inmediata, prioriza llamar ahora a una persona de confianza o a la línea de apoyo.",
                        listOf("Llamar ahora", "Seguir aquí conmigo", "Hablar con alguien"),
                        ConversationStage.URGENT_FLOW
                    )

                    else -> Triple(
                        "Gracias por compartir. Estoy aquí para ayudarte con apoyo emocional, dudas, servicios, recursos o citas médicas.",
                        listOf("Me siento abrumada", "Tengo una duda", "Ver servicios", "Mis citas"),
                        ConversationStage.EXPLORING_NEED
                    )
                }
                fallback
            }
        }

        currentStage = nextStage

        return ChatMessage(
            id = UUID.randomUUID().toString(),
            content = response,
            isFromUser = false,
            quickReplies = replies
        )
    }

    private fun detectIntent(text: String): ChatIntent {
        return when {
            hasAny(text, "ayuda urgente", "urgente", "crisis", "emergencia", "no puedo mas", "no puedo más") ->
                ChatIntent.URGENT_HELP

            hasAny(text, "abrumada", "abrumado", "triste", "mal", "ansiosa", "ansioso", "estresada", "estresado", "cansada", "cansado", "me siento mal") ->
                ChatIntent.EMOTIONAL_SUPPORT

            hasAny(text, "relajacion", "relajación", "tecnica", "técnica", "respirar", "calmarme", "calmar") ->
                ChatIntent.RELAXATION

            hasAny(text, "hablar con alguien", "hablar con una persona", "persona", "humano", "trabajo social", "psicologo", "psicóloga", "psicologo", "psicóloga") ->
                ChatIntent.HUMAN_SUPPORT

            hasAny(text, "duda", "pregunta", "informacion", "información") ->
                ChatIntent.INFORMATION

            hasAny(text, "tratamiento", "hospital", "oncologia", "oncología", "quimio", "consulta", "diagnostico", "diagnóstico") ->
                ChatIntent.TREATMENT

            hasAny(text, "casa", "habitacion", "habitación", "hospedaje", "alojamiento", "reglas") ->
                ChatIntent.HOUSE

            hasAny(text, "servicios", "apoyos", "apoyo", "servicio") ->
                ChatIntent.SERVICES

            hasAny(text, "recurso", "recursos", "guia", "guía") ->
                ChatIntent.RESOURCES

            hasAny(text, "cita", "citas", "agenda", "recordatorio", "doctor") ->
                ChatIntent.APPOINTMENTS

            hasAny(text, "gracias", "ok gracias", "muchas gracias") ->
                ChatIntent.GRATITUDE

            else -> ChatIntent.UNKNOWN
        }
    }

    private fun hasAny(text: String, vararg values: String): Boolean {
        return values.any { text.contains(it) }
    }

    private fun normalize(text: String): String {
        return text
            .trim()
            .lowercase()
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u")
    }
}