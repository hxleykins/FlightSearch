package com.example.flightsearch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flightsearch.data.Airport
import com.example.flightsearch.data.Favorite
import com.example.flightsearch.data.FlightSearchDao
import com.example.flightsearch.data.FlightSearchDatabase
import com.example.flightsearch.data.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class FlightSearchViewModel(
    private val dao: FlightSearchDao,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val searchText: Flow<String> = preferencesRepository.searchText

    fun searchAirports(query: String): Flow<List<Airport>> {
        return dao.searchAirports(query)
    }

    fun getDestinations(departureCode: String): Flow<List<Airport>> {
        return dao.getDestinations(departureCode)
    }

    fun getFavorites(): Flow<List<Favorite>> {
        return dao.getFavorites()
    }

    fun saveSearchText(text: String) {
        viewModelScope.launch {
            preferencesRepository.saveSearchText(text)
        }
    }

    fun addFavorite(departureCode: String, destinationCode: String) {
        viewModelScope.launch {
            dao.insertFavorite(
                Favorite(
                    departureCode = departureCode,
                    destinationCode = destinationCode
                )
            )
        }
    }

    fun removeFavorite(favorite: Favorite) {
        viewModelScope.launch {
            dao.deleteFavorite(favorite)
        }
    }

    companion object {
        val factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application =
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!

                val database = FlightSearchDatabase.getDatabase(application)
                val preferencesRepository = UserPreferencesRepository(application)

                FlightSearchViewModel(
                    dao = database.flightSearchDao(),
                    preferencesRepository = preferencesRepository
                )
            }
        }
    }
}