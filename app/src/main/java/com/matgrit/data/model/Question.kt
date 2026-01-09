package com.matgrit.data.model

sealed class Question {
    abstract val score: Int
    abstract val correctAnswer: Int
    abstract fun toDisplayString(): String

    data class Arithmetic(
        val operand1: Int,
        val operand2: Int,
        val operation: OperationType,
        override val score: Int,
        override val correctAnswer: Int
    ) : Question() {
        override fun toDisplayString(): String =
            "$operand1 ${operation.toSymbol()} $operand2"
    }

    data class Matrix(
        val matrix1: List<List<Int>>,
        val matrix2: List<List<Int>>,
        val resultRow: Int,
        val resultCol: Int,
        override val score: Int,
        override val correctAnswer: Int
    ) : Question() {
        override fun toDisplayString(): String {
            val m1Str = matrix1.joinToString("; ") { row -> row.joinToString(" ") }
            val m2Str = matrix2.joinToString("; ") { row -> row.joinToString(" ") }
            return "[$m1Str] × [$m2Str]\nElement [$resultRow, $resultCol]"
        }
    }
}
