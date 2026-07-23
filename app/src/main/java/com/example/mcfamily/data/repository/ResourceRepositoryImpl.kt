package com.example.mcfamily.data.repository

import com.example.mcfamily.domain.model.Resource
import com.example.mcfamily.domain.model.ResourceCategory
import com.example.mcfamily.domain.repository.ResourceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResourceRepositoryImpl @Inject constructor() : ResourceRepository {

    private val resources = MutableStateFlow(listOf(
        Resource("1", "Entendiendo el tratamiento", "Guía completa sobre tratamientos oncológicos pediátricos, efectos secundarios y cómo apoyar a tu hijo.", ResourceCategory.HEALTH, "health"),
        Resource("2", "Manejo del estrés del cuidador", "Técnicas de relajación, mindfulness y estrategias para cuidar tu salud mental.", ResourceCategory.EMOTIONAL, "heart"),
        Resource("3", "Apoyo financiero disponible", "Programas de ayuda económica, fondos de emergencia y orientación para gastos médicos.", ResourceCategory.FINANCIAL, "money"),
        Resource("4", "Nutrición durante el tratamiento", "Consejos de alimentación para niños en tratamiento y recetas fáciles para la familia.", ResourceCategory.HEALTH, "health"),
        Resource("5", "Comunicación con tu hijo", "Cómo hablar con tu hijo sobre su enfermedad de manera apropiada según su edad.", ResourceCategory.EMOTIONAL, "heart"),
        Resource("6", "Derechos del paciente pediátrico", "Conoce los derechos de tu hijo como paciente y los apoyos legales disponibles.", ResourceCategory.HEALTH, "health")
    ))

    override fun getResources(): Flow<List<Resource>> = resources
    override fun getResourcesByCategory(category: ResourceCategory): Flow<List<Resource>> =
        resources.map { list -> if (category == ResourceCategory.ALL) list else list.filter { it.category == category } }
    override suspend fun searchResources(query: String): List<Resource> {
        val q = query.lowercase()
        return resources.value.filter { it.title.lowercase().contains(q) || it.description.lowercase().contains(q) }
    }
}
