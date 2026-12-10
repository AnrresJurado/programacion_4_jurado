package com.ute.catalogo.model

// Libro local — usado en los pasos 1 al 4
data class LibroCatalogo(
    val id: Int,
    val titulo: String,
    val autor: String,
    val seccion: String,
    val ejemplares: Int,
    val disponible: Boolean = true
)

// Libro de la API — mapea el JSON de los pasos 5 y 6
data class LibroApi(
    val id: Int,
    val title: String,
    val slug: String,
    val author_name: String,
    val copies: Int,
    val is_available: Boolean,
    val cover_url: String,
    val section_name: String
)

data class PaginatedResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<LibroApi>
)

// Datos locales de muestra para los primeros pasos
val librosCatalogoDeMuestra = listOf(
    LibroCatalogo(1, "Clean Code", "Robert C. Martin", "Ingeniería de Software", 15),
    LibroCatalogo(2, "Designing Data-Intensive Apps", "Martin Kleppmann", "Sistemas Distribuidos", 8),
    LibroCatalogo(3, "Kotlin in Action", "Dmitry Jemerov", "Desarrollo Móvil", 42, disponible = false),
    LibroCatalogo(4, "Database Internals", "Alex Petrov", "Bases de Datos", 23),
    LibroCatalogo(5, "Refactoring", "Martin Fowler", "Ingeniería de Software", 11),
    LibroCatalogo(6, "The Pragmatic Programmer", "Andrew Hunt", "Ingeniería de Software", 30),
    LibroCatalogo(7, "Operating Systems: Three Easy Pieces", "Remzi H. Arpaci-Dusseau", "Sistemas Operativos", 19),
    LibroCatalogo(8, "Introduction to Algorithms", "Thomas H. Cormen", "Algoritmos", 55)
)