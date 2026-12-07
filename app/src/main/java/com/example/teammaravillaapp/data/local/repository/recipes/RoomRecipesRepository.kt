package com.example.teammaravillaapp.data.local.repository.recipes

import com.example.teammaravillaapp.data.local.dao.RecipesDao
import com.example.teammaravillaapp.data.local.entity.RecipeEntity
import com.example.teammaravillaapp.data.local.entity.RecipeIngredientsCrossRef
import com.example.teammaravillaapp.data.local.mapper.toDomain
import com.example.teammaravillaapp.data.remote.dto.RecipeDto
import com.example.teammaravillaapp.data.seed.RecipeData
import com.example.teammaravillaapp.data.sync.mapper.toEntity
import com.example.teammaravillaapp.data.sync.mapper.toRefs
import com.example.teammaravillaapp.model.IngredientLine
import com.example.teammaravillaapp.model.RecipeWithIngredients
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class RoomRecipesRepository @Inject constructor(
    private val dao: RecipesDao
) {

    suspend fun saveRemote(dtos: List<RecipeDto>) {
        val existing = dao.getAllRecipeEntities().associateBy { it.id }
        val seed = RecipeData.recipes.associateBy { it.id }
        require(dtos.map { it.id }.distinct().size == dtos.size)
        val entities = dtos.map { dto -> dto.toEntity(seed[dto.id]?.imageRes ?: existing[dto.id]?.imageRes) }
        dao.updateCatalog(entities, dtos.flatMap { it.toRefs() })
    }

    fun observeAll(): Flow<List<RecipeWithIngredients>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeById(id: Int): Flow<RecipeWithIngredients?> =
        dao.observeById(id).map { it?.toDomain() }

    suspend fun getById(id: Int): RecipeWithIngredients? =
        dao.getById(id)?.toDomain()

    fun observeIngredientLines(recipeId: Int): Flow<List<IngredientLine>> =
        dao.observeIngredientLines(recipeId).map { lines -> lines.map { it.toDomain() } }

    suspend fun count(): Int = dao.count()

    suspend fun replaceAll(recipes: List<RecipeEntity>, refs: List<RecipeIngredientsCrossRef>) =
        dao.replaceAll(recipes, refs)

    /** Carga las recetas iniciales únicamente si el catálogo local está vacío. */
    suspend fun seedIfEmpty() {
        if (dao.count() > 0) return

        val entities = RecipeData.recipes.map { r ->
            RecipeEntity(
                id = r.id,
                title = r.title,
                imageRes = r.imageRes,
                instructions = r.instructions
            )
        }

        val refs = RecipeData.recipes.flatMap { r ->
            r.productIds.distinct().mapIndexed { index, pid ->
                RecipeIngredientsCrossRef(
                    recipeId = r.id,
                    productId = pid,
                    quantity = null,
                    unit = null,
                    position = index
                )
            }
        }

        dao.replaceAll(entities, refs)
    }
}