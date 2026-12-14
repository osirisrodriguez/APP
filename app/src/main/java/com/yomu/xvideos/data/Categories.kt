package com.yomu.xvideos.data

/** Subcategoría dentro de una categoría principal. */
data class SubCategory(
    val name: String,
    val query: String,
)

/** Categoría principal del menú lateral. */
data class Category(
    val name: String,
    val query: String,
    val subCategories: List<SubCategory>,
)

/** Categorías y subcategorías que se ofrecen en el menú. */
val categories: List<Category> = listOf(
    Category(
        name = "Gay",
        query = "gay",
        subCategories = listOf(
            SubCategory("Todo", "gay"),
            SubCategory("Jóvenes", "gay joven"),
            SubCategory("Maduros", "gay maduro"),
            SubCategory("Latinos", "gay latino"),
            SubCategory("Negros", "gay negro"),
            SubCategory("Asiáticos", "gay asiatico"),
            SubCategory("Bears", "gay bear"),
            SubCategory("Twinks", "gay twink"),
            SubCategory("Español", "gay español"),
            SubCategory("Anal", "gay anal"),
        ),
    ),
    Category(
        name = "Hetero",
        query = "hetero",
        subCategories = listOf(
            SubCategory("Todo", "hetero"),
            SubCategory("Español", "español"),
            SubCategory("Casero", "casero"),
            SubCategory("Maduras", "maduras"),
            SubCategory("Jóvenes", "joven"),
            SubCategory("Latinas", "latinas"),
            SubCategory("Anal", "anal"),
            SubCategory("Mamadas", "mamada"),
            SubCategory("Tríos", "trio"),
            SubCategory("Lesbianas", "lesbianas"),
        ),
    ),
)
