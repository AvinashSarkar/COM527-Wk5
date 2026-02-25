@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.navigationapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.navigationapp.ui.theme.NavigationAppTheme
import kotlinx.coroutines.launch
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
                AppScaffold(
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

private object Routes {
    const val Home = "home"
    const val Map = "map"
    const val MapSettings = "mapSettings"
    const val ShoppingList = "shoppingList"
    const val AddItem = "addItem"
}

@Composable
fun AppScaffold(
    navController: NavHostController,
    styleBuilder: Style.Builder,
    mapLat: String,
    mapLon: String,
    mapZoom: String,
    onSaveMapSettings: (String, String, String) -> Unit,
    shoppingVm: ShoppingViewModel
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.Home

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Menu",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )

                NavigationDrawerItem(
                    selected = currentRoute == Routes.Map,
                    label = { Text("Map") },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.Map) { launchSingleTop = true }
                    }
                )

                NavigationDrawerItem(
                    selected = currentRoute == Routes.MapSettings,
                    label = { Text("Settings") },
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.MapSettings) { launchSingleTop = true }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            when (currentRoute) {
                                Routes.Map -> "Map"
                                Routes.MapSettings -> "Settings"
                                Routes.ShoppingList -> "Shopping List"
                                Routes.AddItem -> "Add Item"
                                else -> "Home"
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.primary
                    ),
                    actions = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                }
                            }
                        ) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },

            bottomBar = {
                if (currentRoute == Routes.Map || currentRoute == Routes.MapSettings) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentRoute == Routes.Map,
                            onClick = { navController.navigate(Routes.Map) { launchSingleTop = true } },
                            icon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_map),
                                    contentDescription = "Map"
                                )
                            },
                            label = { Text("Map") }
                        )

                        NavigationBarItem(
                            selected = currentRoute == Routes.MapSettings,
                            onClick = { navController.navigate(Routes.MapSettings) { launchSingleTop = true } },
                            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                            label = { Text("Settings") }
                        )
                    }
                }
            },

            floatingActionButton = {
                if (currentRoute == Routes.ShoppingList) {
                    FloatingActionButton(onClick = { navController.navigate(Routes.AddItem) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Add Item")
                    }
                }
            }
        ) { innerPadding ->
            AppNavHost(
                modifier = Modifier.padding(innerPadding),
                navController = navController,
                styleBuilder = styleBuilder,
                mapLat = mapLat,
                mapLon = mapLon,
                mapZoom = mapZoom,
                onSaveMapSettings = onSaveMapSettings,
                shoppingVm = shoppingVm
            )
        }
    }
}

@Composable
fun AppNavHost(
    modifier: Modifier,
    navController: NavHostController,
    styleBuilder: Style.Builder,
    mapLat: String,
    mapLon: String,
    mapZoom: String,
    onSaveMapSettings: (String, String, String) -> Unit,
    shoppingVm: ShoppingViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Home,
        modifier = modifier
    ) {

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
                goBack = { navController.popBackStack() }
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
                goBack = { navController.popBackStack() },
                goToAdd = { navController.navigate(Routes.AddItem) }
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
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Navigation Exercises", style = MaterialTheme.typography.titleLarge)
        Button(onClick = goToMap, modifier = Modifier.fillMaxWidth()) { Text("Map + Settings") }
        Button(onClick = goToShopping, modifier = Modifier.fillMaxWidth()) { Text("Shopping List") }
    }
}

@Composable
fun MapScreen(
    styleBuilder: Style.Builder,
    latText: String,
    lonText: String,
    zoomText: String,
    goToSettings: () -> Unit,
    goBack: () -> Unit
) {
    val cameraLat by remember(latText) { mutableDoubleStateOf(latText.toDoubleOrNull() ?: 50.902614) }
    val cameraLon by remember(lonText) { mutableDoubleStateOf(lonText.toDoubleOrNull() ?: -1.404464) }
    val cameraZoom by remember(zoomText) { mutableDoubleStateOf(zoomText.toDoubleOrNull() ?: 14.0) }

    val cameraPosition = remember(cameraLat, cameraLon, cameraZoom) {
        CameraPosition(target = LatLng(cameraLat, cameraLon), zoom = cameraZoom)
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
            Button(onClick = goBack, modifier = Modifier.weight(1f)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                Spacer(Modifier.width(8.dp))
                Text("Back")
            }

            Button(onClick = goToSettings, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings")
                Spacer(Modifier.width(8.dp))
                Text("Settings")
            }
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
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Map Settings", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = lat, onValueChange = { lat = it },
            label = { Text("Latitude") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lon, onValueChange = { lon = it },
            label = { Text("Longitude") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = zoom, onValueChange = { zoom = it },
            label = { Text("Zoom") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = { onSaveAndBack(lat, lon, zoom) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            Spacer(Modifier.width(8.dp))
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
    goBack: () -> Unit,
    goToAdd: () -> Unit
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
            Button(onClick = goBack, modifier = Modifier.weight(1f)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                Spacer(Modifier.width(8.dp))
                Text("Back")
            }
            Button(onClick = goToAdd, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Add, contentDescription = "Add")
                Spacer(Modifier.width(8.dp))
                Text("Add Item")
            }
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
            Icon(Icons.Filled.Add, contentDescription = "Add")
            Spacer(Modifier.width(8.dp))
            Text("Add & Return")
        }
    }
}


