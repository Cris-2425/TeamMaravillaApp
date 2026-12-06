package com.example.teammaravillaapp.data.sync.mapper

import com.example.teammaravillaapp.data.local.entity.RecipeEntity
import com.example.teammaravillaapp.data.local.entity.RecipeIngredientsCrossRef
import com.example.teammaravillaapp.data.remote.dto.RecipeDto

fun RecipeDto.toEntity(imageRes: Int? = null): RecipeEntity {
    require(id > 0 && title.isNotBlank() && instructions.isNotBlank())
    require(productIds.all { it.isNotBlank() } && productIds.distinct().size == productIds.size)
    return RecipeEntity(id, title, imageRes, instructions, imageUrl)
}
fun RecipeDto.toRefs() = productIds.mapIndexed { index, productId ->
    RecipeIngredientsCrossRef(id, productId, position = index)
}
