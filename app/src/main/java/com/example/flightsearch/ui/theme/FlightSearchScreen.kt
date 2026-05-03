package com.example.flightsearch.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.data.Airport
import com.example.flightsearch.data.Favorite

@Composable
fun FlightSearchScreen(
    viewModel: FlightSearchViewModel = viewModel(factory = FlightSearchViewModel.factory)
) {
    val savedSearchText by viewModel.searchText.collectAsState(initial = "")
    var searchText by remember { mutableStateOf(savedSearchText) }
    var selectedAirport by remember { mutableStateOf<Airport?>(null) }

    LaunchedEffect(savedSearchText) {
        searchText = savedSearchText
    }

    val suggestions by if (searchText.isNotBlank() && selectedAirport == null) {
        viewModel.searchAirports(searchText).collectAsState(initial = emptyList())
    } else {
        remember { mutableStateOf(emptyList()) }
    }

    val destinations by selectedAirport?.let {
        viewModel.getDestinations(it.iataCode).collectAsState(initial = emptyList())
    } ?: remember { mutableStateOf(emptyList()) }

    val favorites by viewModel.getFavorites().collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Flight Search",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
                selectedAirport = null
                viewModel.saveSearchText(it)
            },
            label = { Text("Enter airport name or IATA code") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            searchText.isBlank() -> {
                Text("Favorite Routes", style = MaterialTheme.typography.titleLarge)
                FavoriteList(favorites)
            }

            selectedAirport == null -> {
                Text("Suggestions", style = MaterialTheme.typography.titleLarge)
                AirportSuggestions(
                    airports = suggestions,
                    onAirportClick = { airport ->
                        selectedAirport = airport
                        searchText = airport.iataCode
                        viewModel.saveSearchText(airport.iataCode)
                    }
                )
            }

            else -> {
                Text(
                    text = "Flights from ${selectedAirport!!.iataCode}",
                    style = MaterialTheme.typography.titleLarge
                )
                DestinationList(
                    departure = selectedAirport!!,
                    destinations = destinations,
                    onFavoriteClick = { destination ->
                        viewModel.addFavorite(
                            departureCode = selectedAirport!!.iataCode,
                            destinationCode = destination.iataCode
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun AirportSuggestions(
    airports: List<Airport>,
    onAirportClick: (Airport) -> Unit
) {
    LazyColumn {
        items(airports) { airport ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAirportClick(airport) }
                    .padding(12.dp)
            ) {
                Text("${airport.iataCode} - ${airport.name}")
            }
        }
    }
}

@Composable
fun DestinationList(
    departure: Airport,
    destinations: List<Airport>,
    onFavoriteClick: (Airport) -> Unit
) {
    LazyColumn {
        items(destinations) { destination ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Depart: ${departure.iataCode} - ${departure.name}")
                        Text("Arrive: ${destination.iataCode} - ${destination.name}")
                    }

                    IconButton(onClick = { onFavoriteClick(destination) }) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Save favorite"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FavoriteList(favorites: List<Favorite>) {
    if (favorites.isEmpty()) {
        Text("No favorite routes saved yet.")
    } else {
        LazyColumn {
            items(favorites) { favorite ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Text(
                        text = "${favorite.departureCode} → ${favorite.destinationCode}",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}