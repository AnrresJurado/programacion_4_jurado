package com.ute.components.models

data class Libro(
    val id:         Int,
    val titulo:     String,
    val autor:      String,
    val isbn:       String,
    val disponible: Boolean = true
)

// Lista de muestra — la usamos en todos los pasos
val librosDeMuestra = listOf(
    Libro(1, "Clean Code",                    "Robert C. Martin",       "978-0132350884", disponible = true),
    Libro(2, "Designing Data-Intensive Apps", "Martin Kleppmann",       "978-1449373320", disponible = false),
    Libro(3, "Kotlin in Action",              "Dmitry Jemerov",         "978-1617293290", disponible = true),
    Libro(4, "Database Internals",            "Alex Petrov",            "978-1492040347", disponible = true),
    Libro(5, "Refactoring",                   "Martin Fowler",          "978-0134757599", disponible = false),
    Libro(6, "The Pragmatic Programmer",      "Andrew Hunt",            "978-0135957059", disponible = true),
    Libro(7, "Operating Systems: Three Easy Pieces", "Remzi H. Arpaci-Dusseau", "978-1985086593", disponible = true),
    Libro(8, "Patterns of Enterprise Application Architecture", "Martin Fowler", "978-0321127426", disponible = false),
    Libro(9, "Introduction to Algorithms",    "Thomas H. Cormen",       "978-0262033848", disponible = true)
)