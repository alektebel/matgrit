package com.matgrit.data.model

enum class OperationType {
    ADD,
    SUBTRACT,
    MULTIPLY,
    DIVIDE,
    MATRIX;

    fun toSymbol(): String = when (this) {
        ADD -> "+"
        SUBTRACT -> "−"
        MULTIPLY -> "×"
        DIVIDE -> "÷"
        MATRIX -> "Matrix"
    }
}
