package com.example.teammaravillaapp.data.seed

import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.model.SuggestedList

object SuggestedListData {

    val items: List<SuggestedList> = listOf(
        SuggestedList(
            name = "Compra semanal",
            imageRes = R.drawable.fondo_farmacia,
            productIds = listOf("leche", "pan", "huevo", "tomate")
        ),
        SuggestedList(
            name = "BBQ sábado",
            imageRes = R.drawable.fondo_bbq,
            productIds = listOf("carne_picada", "chorizo", "pan", "coca_cola")
        )
    )
}