package com.fieldtrack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

private val Forest = androidx.compose.ui.graphics.Color(0xFF183D2B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FieldtrackApp() }
    }
}

data class Property(val name: String, val county: String, val notes: String = "")
data class DeerSighting(val species: String, val count: String, val antlers: String, val notes: String, val property: String)
data class CameraLog(val name: String, val notes: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldtrackApp() {
    val nav = rememberNavController()
    var properties by remember { mutableStateOf(listOf(Property("Lost Indian Lake", "Walker"))) }
    var sightings by remember { mutableStateOf(emptyList<DeerSighting>()) }
    var cameraLogs by remember { mutableStateOf(emptyList<CameraLog>()) }

    val destinations = listOf(
        Triple("home", "Home", Icons.Default.Home),
        Triple("properties", "Maps", Icons.Default.Map),
        Triple("deer", "Deer", Icons.Default.Pets),
        Triple("cameras", "Cameras", Icons.Default.CameraAlt),
        Triple("laws", "Texas laws", Icons.Default.Gavel)
    )

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest,
            secondary = androidx.compose.ui.graphics.Color(0xFF557A55),
            surface = androidx.compose.ui.graphics.Color(0xFFF8FAF7)
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("FIELDTRACK", fontWeight = FontWeight.Black)
                            Text("MADE FOR THE HUNT", style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Forest,
                        titleContentColor = androidx.compose.ui.graphics.Color.White
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    val current = nav.currentBackStackEntryAsState().value?.destination?.route
                    destinations.forEach { (route, label, icon) ->
                        NavigationBarItem(
                            selected = current == route,
                            onClick = {
                                nav.navigate(route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(padding)) {
                composable("home") {
                    HomeScreen(
                        propertyCount = properties.size,
                        sightingCount = sightings.size,
                        cameraCount = cameraLogs.size,
                        onOpen = { nav.navigate(it) }
                    )
                }
                composable("properties") {
                    PropertiesScreen(properties, onAdd = { properties = properties + it })
                }
                composable("deer") {
                    DeerScreen(properties.firstOrNull()?.name ?: "No property", sightings) {
                        sightings = listOf(it) + sightings
                    }
                }
                composable("cameras") {
                    CameraScreen(cameraLogs) { cameraLogs = listOf(it) + cameraLogs }
                }
                composable("laws") { TexasLawsScreen() }
            }
        }
    }
}

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content
    )
}

@Composable
fun HomeScreen(propertyCount: Int, sightingCount: Int, cameraCount: Int, onOpen: (String) -> Unit) {
    ScreenColumn {
        Text("Welcome to the field.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Your all-in-one Texas hunting companion.")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("Properties", propertyCount.toString(), Modifier.weight(1f))
            MetricCard("Deer records", sightingCount.toString(), Modifier.weight(1f))
            MetricCard("Camera logs", cameraCount.toString(), Modifier.weight(1f))
        }
        Text("Quick access", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        listOf(
            "properties" to "Manage hunting properties",
            "deer" to "Record a deer sighting",
            "cameras" to "Log trail camera activity",
            "laws" to "Texas hunting laws and rules"
        ).forEach { (route, label) ->
            FilledTonalButton(onClick = { onOpen(route) }, modifier = Modifier.fillMaxWidth()) { Text(label) }
        }
        Text(
            "Prototype note: records currently live in app memory and reset when the app process is restarted. Persistent storage, accounts, GPS and cloud sync are planned next.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun PropertiesScreen(properties: List<Property>, onAdd: (Property) -> Unit) {
    var name by remember { mutableStateOf("") }
    var county by remember { mutableStateOf("Jasper") }
    var notes by remember { mutableStateOf("") }
    ScreenColumn {
        Text("Hunting properties", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        properties.forEach { property ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(property.name, fontWeight = FontWeight.Bold)
                    Text("${property.county} County, Texas")
                    if (property.notes.isNotBlank()) Text(property.notes)
                }
            }
        }
        HorizontalDivider()
        Text("Add a property", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(name, { name = it }, label = { Text("Property name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(county, { county = it }, label = { Text("Texas county") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(notes, { notes = it }, label = { Text("Notes / access details") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { onAdd(Property(name.trim(), county.trim(), notes.trim())); name = ""; notes = "" },
            enabled = name.isNotBlank() && county.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save property") }
        Text("GPS boundaries, satellite layers, map pins and offline maps are not connected in this starter build.")
    }
}

@Composable
fun DeerScreen(defaultProperty: String, sightings: List<DeerSighting>, onSave: (DeerSighting) -> Unit) {
    var species by remember { mutableStateOf("Whitetail buck") }
    var count by remember { mutableStateOf("1") }
    var antlers by remember { mutableStateOf("Unknown") }
    var notes by remember { mutableStateOf("") }
    var property by remember { mutableStateOf(defaultProperty) }
    ScreenColumn {
        Text("Deer tracking", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(species, { species = it }, label = { Text("Species / type") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(count, { count = it }, label = { Text("Number observed") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(antlers, { antlers = it }, label = { Text("Antler points / estimate") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(property, { property = it }, label = { Text("Property") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(notes, { notes = it }, label = { Text("Time, location, behavior, wind...") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        Button(
            onClick = { onSave(DeerSighting(species, count, antlers, notes, property)); notes = "" },
            enabled = notes.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save sighting") }
        HorizontalDivider()
        Text("Recent sightings", style = MaterialTheme.typography.titleLarge)
        if (sightings.isEmpty()) Text("No sightings recorded yet.")
        sightings.forEach {
            ListItem(
                headlineContent = { Text("${it.species} · ${it.count}") },
                supportingContent = { Text("${it.property} · Antlers: ${it.antlers}\n${it.notes}") },
                leadingContent = { Icon(Icons.Default.Pets, contentDescription = null) }
            )
        }
    }
}

@Composable
fun CameraScreen(logs: List<CameraLog>, onSave: (CameraLog) -> Unit) {
    var name by remember { mutableStateOf("Camera 1") }
    var notes by remember { mutableStateOf("") }
    ScreenColumn {
        Text("Trail camera manager", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        OutlinedTextField(name, { name = it }, label = { Text("Camera name / location") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(notes, { notes = it }, label = { Text("Observations, date, time, animals...") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        Button(
            onClick = { onSave(CameraLog(name, notes)); notes = "" },
            enabled = notes.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save camera log") }
        HorizontalDivider()
        Text("Camera activity", style = MaterialTheme.typography.titleLarge)
        if (logs.isEmpty()) Text("No camera activity logged yet.")
        logs.forEach {
            ListItem(
                headlineContent = { Text(it.name) },
                supportingContent = { Text(it.notes) },
                leadingContent = { Icon(Icons.Default.CameraAlt, contentDescription = null) }
            )
        }
        Text("Photo uploads, image storage and automatic buck matching are future features.")
    }
}

@Composable
fun TexasLawsScreen() {
    val context = LocalContext.current
    val links = listOf(
        "2026–2027 Texas Outdoor Annual" to "https://tpwd.texas.gov/regulations/outdoor-annual",
        "County-specific hunting regulations" to "https://tpwd.texas.gov/regulations/outdoor-annual/regs/counties",
        "White-tailed deer regulations" to "https://tpwd.texas.gov/regulations/outdoor-annual/regs/animals/white-tailed-deer",
        "Hunting licenses and permits" to "https://tpwd.texas.gov/regulations/outdoor-annual/licenses/hunting-licenses-and-permits/hunting-licenses",
        "Means and methods" to "https://tpwd.texas.gov/regulations/outdoor-annual/hunting/general-regulations/means-and-methods",
        "Hunter education" to "https://tpwd.texas.gov/regulations/outdoor-annual/licenses/hunter-education"
    )
    ScreenColumn {
        Text("Texas hunting laws & rules", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Official Texas Parks & Wildlife Department resources. Check the current county rules before every hunt.")
        links.forEach { (label, url) ->
            Card(onClick = {
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                context.startActivity(intent)
            }, modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text(label) },
                    supportingContent = { Text("Open official TPWD resource") },
                    trailingContent = { Icon(Icons.Default.OpenInNew, contentDescription = null) }
                )
            }
        }
        Text("Regulations can change. FIELDTRACK is an information directory, not a substitute for official law or TPWD guidance.")
    }
}

