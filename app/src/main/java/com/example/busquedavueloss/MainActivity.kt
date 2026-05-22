package com.example.busquedavueloss

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.busquedavueloss.data.AirportEntity
import com.example.busquedavueloss.data.FavoriteEntity
import com.example.busquedavueloss.data.FlightSearchDatabase
import com.example.busquedavueloss.ui.theme.BusquedaVuelossTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BusquedaVuelossTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AirportSearchScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AirportSearchScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val database = remember { FlightSearchDatabase.getInstance(context) }
    val scope = rememberCoroutineScope()

    var searchText by remember { mutableStateOf("") }
    var selectedAirport by remember { mutableStateOf<AirportEntity?>(null) }
    val allAirports = remember { mutableStateListOf<AirportEntity>() }
    val suggestions = remember { mutableStateListOf<AirportEntity>() }
    val favorites = remember { mutableStateListOf<FavoriteEntity>() }

    LaunchedEffect(Unit) {
        allAirports.clear()
        allAirports.addAll(database.airportDao().searchAirports(""))
        favorites.clear()
        favorites.addAll(database.favoriteDao().getAllFavorites())
    }

    LaunchedEffect(searchText, selectedAirport) {
        if (searchText.isBlank() && selectedAirport == null) {
            suggestions.clear()
            favorites.clear()
            favorites.addAll(database.favoriteDao().getAllFavorites())
        } else if (selectedAirport == null) {
            suggestions.clear()
            suggestions.addAll(database.airportDao().searchAirports(searchText).take(8))
        } else {
            suggestions.clear()
        }
    }

    val destinations = if (selectedAirport == null) {
        emptyList()
    } else {
        allAirports.filterNot { it.iata_code == selectedAirport!!.iata_code }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Búsqueda de vuelos",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
                selectedAirport = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Aeropuerto o IATA") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        when {
            searchText.isBlank() && selectedAirport == null -> {
                Text(
                    text = "Tus rutas favoritas",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (favorites.isEmpty()) {
                    Text(text = "Aún no has guardado rutas favoritas")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(favorites) { favorite ->
                            val departure = allAirports.firstOrNull { it.iata_code == favorite.departure_code }
                            val destination = allAirports.firstOrNull { it.iata_code == favorite.destination_code }

                            FavoriteRouteCard(
                                departureCode = favorite.departure_code,
                                departureName = departure?.name,
                                destinationCode = favorite.destination_code,
                                destinationName = destination?.name
                            )
                        }
                    }
                }
            }

            selectedAirport != null -> {
                Text(
                    text = "Vuelos desde ${selectedAirport!!.iata_code}",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Toca un destino para guardarlo en favoritos")
                Spacer(modifier = Modifier.height(8.dp))

                if (destinations.isEmpty()) {
                    Text(text = "No hay destinos disponibles")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(destinations) { airport ->
                            DestinationCard(
                                airport = airport,
                                onClick = {
                                    scope.launch {
                                        val originCode = selectedAirport!!.iata_code
                                        val destinationCode = airport.iata_code
                                        val existing = database.favoriteDao().getFavorite(originCode, destinationCode)
                                        if (existing == null) {
                                            database.favoriteDao().insertFavorite(
                                                FavoriteEntity(
                                                    departure_code = originCode,
                                                    destination_code = destinationCode
                                                )
                                            )
                                        }
                                        favorites.clear()
                                        favorites.addAll(database.favoriteDao().getAllFavorites())
                                    }
                                }
                            )
                        }
                    }
                }
            }

            else -> {
                Text(
                    text = "Sugerencias",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (searchText.isBlank()) {
                    Text(text = "Escribe para buscar aeropuertos")
                } else if (suggestions.isEmpty()) {
                    Text(text = "No hay resultados")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(suggestions) { airport ->
                            SuggestionCard(
                                airport = airport,
                                onClick = {
                                    selectedAirport = airport
                                    searchText = "${airport.name} (${airport.iata_code})"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    airport: AirportEntity,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = airport.iata_code, style = MaterialTheme.typography.titleMedium)
            Text(text = airport.name)
        }
    }
}

@Composable
private fun DestinationCard(
    airport: AirportEntity,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = airport.iata_code, style = MaterialTheme.typography.titleMedium)
            Text(text = airport.name)
            Text(text = "Toca para guardar como favorito")
        }
    }
}

@Composable
private fun FavoriteRouteCard(
    departureCode: String,
    departureName: String?,
    destinationCode: String,
    destinationName: String?,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "$departureCode → $destinationCode",
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = departureName ?: "Salida")
            Text(text = destinationName ?: "Destino")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AirportSearchPreview() {
    BusquedaVuelossTheme {
        Text(text = "Vista previa")
    }
}
