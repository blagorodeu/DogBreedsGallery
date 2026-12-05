package com.example.dogbreedsgallery

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.dogbreedsgallery.screens.BreedDetailScreen
import com.example.dogbreedsgallery.screens.BreedFavoritesListScreen
import com.example.dogbreedsgallery.screens.BreedListScreen

@Composable
fun AppNavDisplay() {
    // Вызываем rememberNavBackStack напрямую
    // Передаём начальный маршрут BreedListRoute, и он создаст NavBackStack
    val backStack = rememberNavBackStack(BreedListRoute)

    // Передаем backStack в NavDisplay
    // Все последующие операции навигации (например, добавление или удаление элементов) выполняются через переменную backStack
    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator() // ключевой декоратор
        ),
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is BreedListRoute -> NavEntry(key) {
                    BreedListScreen(
                        onBreedClick = { id -> backStack.add(BreedDetailRoute(id)) },
                        onFavoritesClick = { backStack.add(BreedFavoritesRoute) }
                    )
                }
                is BreedDetailRoute -> NavEntry(key) {
                    BreedDetailScreen(
                        breedId = key.breedId,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                is BreedFavoritesRoute -> NavEntry(key) {
                    BreedFavoritesListScreen(
                        onBreedClick = { id -> backStack.add(BreedDetailRoute(id)) },
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                else -> NavEntry(key) {
                    // Обработка неизвестного маршрута
                    Text("Неизвестный маршрут")
                }
            }
        }
    )
}