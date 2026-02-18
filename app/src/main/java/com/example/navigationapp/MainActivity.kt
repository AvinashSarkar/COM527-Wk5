package com.example.navigationapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.navigationapp.ui.theme.NavigationAppTheme
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.Style
import org.ramani.compose.CameraPosition
import org.ramani.compose.MapLibre

class MainActivity : ComponentActivity() {


    private val styleBuilder = Style.Builder()
        .fromUri("https://tiles.openfreemap.org/styles/bright")

    private val shoppingVm: ShoppingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val navController = rememberNavController()


            var mapLat by rememberSaveable { mutableStateOf("50.902614") }
            var mapLon by rememberSaveable { mutableStateOf("-1.404464") }
            var mapZoom by rememberSaveable { mutableStateOf("14.0") }

            NavigationAppTheme {
                Surface(Modifier.fillMaxSize()) {
                    AppNavHost(
                        navController = navController,
                        styleBuilder = styleBuilder,
                        mapLat = mapLat,
                        mapLon = mapLon,
                        mapZoom = mapZoom,
                        onSaveMapSettings = { newLat, newLon, newZoom ->
                            mapLat = newLat
                            mapLon = newLon
                            mapZoom = newZoom
                        },
                        shoppingVm = shoppingVm
                    )
                }
            }
        }
    }
}

private object Routes {
    const val Home = "home"
    const val Map = "map"
    const val MapSettings = "mapSettings"
    const val ShoppingList = "shoppingList"
    const val AddItem = "addItem"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    styleBuilder: Style.Builder,
    mapLat: String,
    mapLon: String,
    mapZoom: String,
    onSaveMapSettings: (String, String, String) -> Unit,
    shoppingVm: ShoppingViewModel
) {
    NavHost(navController = navController, startDestination = Routes.Home) {

        composable(Routes.Home) {
            HomeScreen(
                goToMap = { navController.navigate(Routes.Map) },
                goToShopping = { navController.navigate(Routes.ShoppingList) }
            )
        }

        composable(Routes.Map) {
            MapScreen(
                styleBuilder = styleBuilder,
                latText = mapLat,
                lonText = mapLon,
                zoomText = mapZoom,
                goToSettings = { navController.navigate(Routes.MapSettings) },
                goBackHome = { navController.popBackStack() }
            )
        }

        composable(Routes.MapSettings) {
            MapSettingsScreen(
                initialLat = mapLat,
                initialLon = mapLon,
                initialZoom = mapZoom,
                onSaveAndBack = { newLat, newLon, newZoom ->
                    onSaveMapSettings(newLat, newLon, newZoom)
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.ShoppingList) {
            ShoppingListScreen(
                vm = shoppingVm,
                goToAdd = { navController.navigate(Routes.AddItem) },
                goBackHome = { navController.popBackStack() }
            )
        }

        composable(Routes.AddItem) {
            AddItemScreen(
                vm = shoppingVm,
                onDone = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun HomeScreen(goToMap: () -> Unit, goToShopping: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Navigation Exercises", style = MaterialTheme.typography.titleLarge)
        Button(onClick = goToMap, modifier = Modifier.fillMaxWidth()) {
            Text("Map + Settings")
        }
        Button(onClick = goToShopping, modifier = Modifier.fillMaxWidth()) {
            Text("Shopping List")
        }
    }
}

@Composable
fun MapScreen(
    styleBuilder: Style.Builder,
    latText: String,
    lonText: String,
    zoomText: String,
    goToSettings: () -> Unit,
    goBackHome: () -> Unit
) {

    val cameraLat by remember(latText) { mutableDoubleStateOf(latText.toDoubleOrNull() ?: 50.902614) }
    val cameraLon by remember(lonText) { mutableDoubleStateOf(lonText.toDoubleOrNull() ?: -1.404464) }
    val cameraZoom by remember(zoomText) { mutableDoubleStateOf(zoomText.toDoubleOrNull() ?: 14.0) }


    val cameraPosition = remember(cameraLat, cameraLon, cameraZoom) {
        CameraPosition(
            target = LatLng(cameraLat, cameraLon),
            zoom = cameraZoom
        )
    }

    Box(Modifier.fillMaxSize()) {
        MapLibre(
            modifier = Modifier.fillMaxSize(),
            styleBuilder = styleBuilder,
            cameraPosition = cameraPosition
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = goBackHome, modifier = Modifier.weight(1f)) { Text("Back") }
            Button(onClick = goToSettings, modifier = Modifier.weight(1f)) { Text("Settings") }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp),
            tonalElevation = 2.dp
        ) {
            Text(
                text = "Lat: $latText   Lon: $lonText   Zoom: $zoomText",
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
fun MapSettingsScreen(
    initialLat: String,
    initialLon: String,
    initialZoom: String,
    onSaveAndBack: (String, String, String) -> Unit
) {

    var lat by rememberSaveable { mutableStateOf(initialLat) }
    var lon by rememberSaveable { mutableStateOf(initialLon) }
    var zoom by rememberSaveable { mutableStateOf(initialZoom) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Map Settings", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = lat,
            onValueChange = { lat = it },
            label = { Text("Latitude") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lon,
            onValueChange = { lon = it },
            label = { Text("Longitude") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = zoom,
            onValueChange = { zoom = it },
            label = { Text("Zoom") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { onSaveAndBack(lat, lon, zoom) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save & Return")
        }
    }
}

class ShoppingViewModel : ViewModel() {
    private val items = mutableListOf<String>()
    val liveItems = MutableLiveData<List<String>>(items)

    fun addItem(item: String) {
        items.add(item)
        liveItems.value = items.toList()
    }
}

@Composable
fun ShoppingListScreen(
    vm: ShoppingViewModel,
    goToAdd: () -> Unit,
    goBackHome: () -> Unit
) {
    val items: List<String> by vm.liveItems.observeAsState(emptyList())

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Shopping List", style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items) { item ->
                Surface(tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Text(item, modifier = Modifier.padding(12.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = goBackHome, modifier = Modifier.weight(1f)) { Text("Back") }
            Button(onClick = goToAdd, modifier = Modifier.weight(1f)) { Text("Add Item") }
        }
    }
}

@Composable
fun AddItemScreen(vm: ShoppingViewModel, onDone: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Add Item", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Item name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val trimmed = text.trim()
                if (trimmed.isNotEmpty()) {
                    vm.addItem(trimmed)
                    onDone()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add & Return")
        }
    }
}


