
package com.example.minhalistadecompras

data class ItemCompra(
    val id: Long,
    val listaId: Long,
    val nome: String,
    val quantidade: Int,
    val valorEsperado: Long?,
    val valorReal: Long?
)
