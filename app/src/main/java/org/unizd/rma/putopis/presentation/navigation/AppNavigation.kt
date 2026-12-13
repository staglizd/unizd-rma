package org.unizd.rma.putopis.presentation.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import org.unizd.rma.putopis.presentation.cities.CitiesRoute
import org.unizd.rma.putopis.presentation.detail.CityDetailRoute
import org.unizd.rma.putopis.presentation.placedetail.PlaceDetailRoute
import org.unizd.rma.putopis.presentation.placeform.PlaceFormRoute
import org.unizd.rma.putopis.presentation.places.PlacesRoute

/** Odredišta (rute) aplikacije: Kotlin objekti koji opisuju ekran i njegove parametre. */
@Serializable
data object CitiesKey : NavKey

@Serializable
data class CityDetailKey(val id: Int) : NavKey

@Serializable
data object PlacesKey : NavKey

@Serializable
data class PlaceDetailKey(val id: Long) : NavKey

/** id == null → novo mjesto, inače uređivanje postojećeg. */
@Serializable
data class PlaceFormKey(val id: Long? = null) : NavKey

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    // back stack je obična lista; vrh liste = ekran koji se prikazuje
    val backStack = rememberNavBackStack(CitiesKey)
    val current = backStack.lastOrNull()
    // donja traka samo na glavnim ekranima, ne na detaljima
    val showBottomBar = current is CitiesKey || current is PlacesKey

    Scaffold(
        modifier = modifier,
        // ekrani imaju svoj Scaffold + TopAppBar: bez ovoga se status bar razmak dodaje dvaput
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = current is CitiesKey,
                        onClick = { backStack.switchTo(CitiesKey) },
                        icon = { Icon(Icons.Default.WbSunny, contentDescription = null) },
                        label = { Text("Vrijeme") },
                    )
                    NavigationBarItem(
                        selected = current is PlacesKey,
                        onClick = { backStack.switchTo(PlacesKey) },
                        icon = { Icon(Icons.Default.Place, contentDescription = null) },
                        label = { Text("Mjesta") },
                    )
                }
            }
        },
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<CitiesKey> {
                    CitiesRoute(onCityClick = { id -> backStack.add(CityDetailKey(id)) })
                }
                entry<CityDetailKey> { key ->
                    CityDetailRoute(id = key.id, onBack = { backStack.removeLastOrNull() })
                }
                entry<PlacesKey> {
                    PlacesRoute(
                        onAdd = { backStack.add(PlaceFormKey()) },
                        onPlaceClick = { id -> backStack.add(PlaceDetailKey(id)) },
                    )
                }
                entry<PlaceDetailKey> { key ->
                    PlaceDetailRoute(
                        id = key.id,
                        onBack = { backStack.removeLastOrNull() },
                        onEdit = { backStack.add(PlaceFormKey(key.id)) },
                    )
                }
                entry<PlaceFormKey> { key ->
                    PlaceFormRoute(id = key.id, onBack = { backStack.removeLastOrNull() })
                }
            },
            // consumeWindowInsets: ekrani unutra ne dodaju razmak koji je traka već zauzela
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        )
    }
}

/** Glavna odredišta se zamjenjuju (jedan back stack); Natrag s korijena zatvara aplikaciju. */
private fun MutableList<NavKey>.switchTo(key: NavKey) {
    if (lastOrNull() == key) return
    clear()
    add(key)
}
