package com.example.csvimport.presentation.viewmodel

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.csvimport.data.db.AddressEntity
import com.example.csvimport.data.repository.RoomRepository
import com.example.csvimport.data.util.AddressCsvParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class AddressViewModel(
    private val repository: RoomRepository,
    private val addressCsvParser: AddressCsvParser
): ViewModel() {
    val _uiMessage = MutableStateFlow<String>("")
    val uiMessage: StateFlow<String> = _uiMessage.asStateFlow()

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    val addresses: StateFlow<List<AddressEntity>> =
        combine(
            repository.observeAddresses(),
            _searchText
        ) { addresses, query ->

            if (query.isBlank()) {
                addresses
            } else {
                val search = query.trim().lowercase()

                addresses.filter { address ->
                    address.addressLine1.lowercase().contains(search) ||
                            address.addressLine2?.lowercase()?.contains(search) == true ||
                            address.city.lowercase().contains(search) ||
                            address.stateProvince.lowercase().contains(search) ||
                            address.countryRegion.lowercase().contains(search) ||
                            address.postalCode.lowercase().contains(search) ||
                            address.addressId.toString().contains(search)
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    private val _selectedAddress = MutableStateFlow<AddressEntity?>(null)
    val selectedAddress = _selectedAddress.asStateFlow()

    private val _editAddress = MutableStateFlow<AddressEntity?>(null)
    val editAddress: StateFlow<AddressEntity?> = _editAddress.asStateFlow()

    private val _editCity = MutableStateFlow("")
    val editCity: StateFlow<String> = _editCity.asStateFlow()

    private val _editState = MutableStateFlow("")
    val editState: StateFlow<String> = _editState.asStateFlow()

    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }

    fun onEditAddress(address: AddressEntity) {
        _selectedAddress.value = address
    }

    fun onDismissEditDialog() {
        _selectedAddress.value = null
    }

    fun saveCityState(id: Int, city: String, state: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Buscamos la dirección actual
                val currentAddress = repository.getAddressById(id)

                if (currentAddress != null) {
                    val updatedAddress = currentAddress.copy(
                        city = city,
                        stateProvince = state,
                        modifiedDate = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                    )

                    repository.updateAddress(updatedAddress)

                    _uiMessage.value = "Dirección actualizada correctamente"
                }
            } catch (e: Exception) {
                _uiMessage.value = "Error al actualizar: ${e.message}"
                e.printStackTrace()
            } finally {
                _selectedAddress.value = null
            }
        }
    }

    fun exportCsv(contentResolver: ContentResolver, destinationUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Obtener la lista actual de direcciones
                val currentAddresses = addresses.value

                // Abrir OutputStream en la ubicación elegida por el usuario
                contentResolver.openOutputStream(destinationUri)?.use { outputStream ->
                    addressCsvParser.write(currentAddresses, outputStream)
                }

                _uiMessage.value = "CSV guardado exitosamente"
            } catch (e: Exception) {
                _uiMessage.value = "Error al exportar CSV: ${e.message}"
                e.printStackTrace()
            }
        }
    }

    fun updateAndExportCsv(
        contentResolver: ContentResolver,
        destinationUri: Uri,
        targetAddressId: Int,
        newCity: String,
        newState: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentAddresses = addresses.value


                val updatedList = addressCsvParser.updateAddress(currentAddresses, targetAddressId) { entity ->
                    entity.copy(
                        city = newCity,
                        stateProvince = newState,
                        modifiedDate = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                    )
                }


                contentResolver.openOutputStream(destinationUri)?.use { outputStream ->
                    addressCsvParser.write(updatedList, outputStream)
                }


                repository.replaceAddresses(updatedList)

                _uiMessage.value = "CSV actualizado y guardado correctamente"
            } catch (e: Exception) {
                _uiMessage.value = "Error al actualizar y guardar: ${e.message}"
                e.printStackTrace()
            }
        }
    }

    fun importCsv(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try{
                val items = contentResolver.openInputStream(uri)?.use {
                    addressCsvParser.parse(it)
                } ?: emptyList()

                repository.replaceAddresses(items)
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }


}