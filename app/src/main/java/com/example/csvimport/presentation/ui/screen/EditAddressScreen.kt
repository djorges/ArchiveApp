package com.example.csvimport.presentation.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.*

@Composable
fun EditAddressScreen(
    addressId: Int,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onValidateLocation: () -> Unit
) {
    var address by rememberSaveable { mutableStateOf("1234 Avenida Siempreviva") }
    var neighborhood by rememberSaveable { mutableStateOf("Centro") }
    var city by rememberSaveable { mutableStateOf("Springfield") }
    var state by rememberSaveable { mutableStateOf("SP") }
    var postalCode by rememberSaveable { mutableStateOf("12345") }
    var country by rememberSaveable { mutableStateOf("México") }
    var references by rememberSaveable { mutableStateOf("") }

    EditAddressContent(
        address = address,
        neighborhood = neighborhood,
        city = city,
        state = state,
        postalCode = postalCode,
        country = country,
        references = references,
        onAddressChange = { address = it },
        onNeighborhoodChange = { neighborhood = it },
        onCityChange = { city = it },
        onStateChange = { state = it },
        onPostalCodeChange = { postalCode = it },
        onCountryChange = { country = it },
        onReferencesChange = { references = it },
        onBack = onBack,
        onDelete = onDelete,
        onValidateLocation = onValidateLocation,
        onSave = { //
            //
        }
    )
}


