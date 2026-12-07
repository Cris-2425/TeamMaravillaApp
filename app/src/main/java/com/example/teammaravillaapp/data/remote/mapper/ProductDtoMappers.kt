package com.example.teammaravillaapp.data.remote.mapper

import com.example.teammaravillaapp.data.remote.dto.ProductDto
import com.example.teammaravillaapp.model.Product

/**
 * Extensiones de mapeo entre el contrato remoto de **productos** ([ProductDto]) y el modelo de dominio ([Product]).
 *
 * Mantener este mapeo en un único lugar reduce duplicación y evita que la capa de presentación
 * tenga que conocer detalles del contrato API.
 *
 * Estas funciones son **puras** y seguras para uso en cualquier hilo.
 *
 * @see ProductDto
 * @see Product
 * @see ProductCategory
 */
fun ProductDto.toDomain(): Product =
    Product(
        id = id,
        name = name,
        category = category.toProductCategoryOrDefault(),
        imageUrl = imageUrl,
        imageRes = null
    )
