package com.example.planner.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.vector.ImageVector

/** Набор иконок категорий (стандартные Material Icons). Ключ хранится в базе данных. */
object CategoryIcons {

    val all: List<Pair<String, ImageVector>> = listOf(
        "book" to Icons.Filled.Book,
        "theater" to Icons.Filled.Theaters,
        "pen" to Icons.Filled.Create,
        "school" to Icons.Filled.School,
        "fitness" to Icons.Filled.FitnessCenter,
        "work" to Icons.Filled.Work,
        "home" to Icons.Filled.Home,
        "cart" to Icons.Filled.ShoppingCart,
        "health" to Icons.Filled.LocalHospital,
        "heart" to Icons.Filled.Favorite,
        "travel" to Icons.Filled.Flight,
        "car" to Icons.Filled.DirectionsCar,
        "food" to Icons.Filled.Restaurant,
        "pets" to Icons.Filled.Pets,
        "music" to Icons.Filled.MusicNote,
        "art" to Icons.Filled.Palette,
        "money" to Icons.Filled.AttachMoney,
        "code" to Icons.Filled.Code,
        "party" to Icons.Filled.Celebration,
        "cake" to Icons.Filled.Cake,
        "friends" to Icons.Filled.Groups,
        "games" to Icons.Filled.SportsEsports,
        "relax" to Icons.Filled.Spa,
        "star" to Icons.Filled.Star
    )

    private val map = all.toMap()

    fun get(key: String?): ImageVector = map[key] ?: Icons.Filled.Star
}
