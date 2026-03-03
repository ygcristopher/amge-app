package com.example.amgeapp

data class ItemEstoque(
    val id: Int = 0,
    var nome: String = "",
    var quantidade: Int = 0,
    var precoUnitario: Double = 0.0
) {
    fun calcularValorTotal(): Double {
        return quantidade * precoUnitario
    }

    fun isValido(): Boolean {
        return nome.isNotBlank() && quantidade > 0 && precoUnitario > 0.0
    }

    override fun toString(): String {
        return "$nome - Qtd: $quantidade - Preço: R$ $precoUnitario - Total: R$ ${calcularValorTotal()}"
    }
}