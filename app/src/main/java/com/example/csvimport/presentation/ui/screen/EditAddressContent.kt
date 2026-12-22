package com.example.csvimport.presentation.ui.screen

import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.csvimport.presentation.ui.theme.CsvImportTheme

@Composable
fun EditAddressContent(
    address: String,
    neighborhood: String,
    city: String,
    state: String,
    postalCode: String,
    country: String,
    references: String,
    onAddressChange: (String) -> Unit,
    onNeighborhoodChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onStateChange: (String) -> Unit,
    onPostalCodeChange: (String) -> Unit,
    onCountryChange: (String) -> Unit,
    onReferencesChange: (String) -> Unit,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onValidateLocation: () -> Unit,
    onSave: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shape = RoundedCornerShape(8.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {

        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = colorScheme.onSurface
                )
            }

            Text(
                text = "Editar Dirección",
                style = typography.titleMedium,
                color = colorScheme.onSurface
            )

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Eliminar dirección",
                    tint = colorScheme.error
                )
            }
        }

        HorizontalDivider(
            color = colorScheme.outlineVariant.copy(alpha = 0.5f)
        )

        // Scrollable content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // CSV information card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                color = colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Registro CSV",
                            style = typography.labelSmall,
                            color = colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = "ID: A-001",
                            style = typography.titleSmall,
                            color = colorScheme.onSurface
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colorScheme.errorContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 6.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )

                            Text(
                                text = "Verificada",
                                style = typography.labelSmall,
                                color = colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Address form
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                color = colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    // Street
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Calle y Número",
                            style = typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = address,
                            onValueChange = onAddressChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = typography.bodyMedium,
                            shape = shape
                        )
                    }

                    // Neighborhood
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Colonia / Barrio",
                            style = typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = neighborhood,
                            onValueChange = onNeighborhoodChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            textStyle = typography.bodyMedium,
                            shape = shape
                        )
                    }

                    // City and State
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "Ciudad",
                                style = typography.labelMedium,
                                color = colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = city,
                                onValueChange = onCityChange,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                textStyle = typography.bodyMedium,
                                shape = shape
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "Estado",
                                style = typography.labelMedium,
                                color = colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = state,
                                onValueChange = onStateChange,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                textStyle = typography.bodyMedium,
                                shape = shape
                            )
                        }
                    }

                    // Postal code and Country
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "Código Postal",
                                style = typography.labelMedium,
                                color = colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = postalCode,
                                onValueChange = onPostalCodeChange,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                textStyle = typography.bodyMedium,
                                shape = shape
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "País",
                                style = typography.labelMedium,
                                color = colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = country,
                                onValueChange = onCountryChange,
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                textStyle = typography.bodyMedium,
                                shape = shape
                            )
                        }
                    }

                    // References
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Referencias / Notas (Opcional)",
                            style = typography.labelMedium,
                            color = colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = references,
                            onValueChange = onReferencesChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp),
                            placeholder = {
                                Text(
                                    text = "Ej. Portón negro, entre calle Reforma y Juárez...",
                                    style = typography.bodyMedium
                                )
                            },
                            textStyle = typography.bodyMedium,
                            shape = shape,
                            maxLines = 3
                        )
                    }

                    // Validate location button
                    Button(
                        onClick = onValidateLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorScheme.errorContainer,
                            contentColor = colorScheme.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Validar CP y Geolocalización",
                            style = typography.labelLarge
                        )
                    }
                }
            }
        }

        // Bottom actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorScheme.background)
                .padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    colorScheme.outline
                )
            ) {
                Text(
                    text = "Cancelar",
                    style = typography.labelLarge
                )
            }

            Button(
                onClick = onSave,
                modifier = Modifier
                    .weight(1.4f)
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorScheme.primary
                )
            ) {
                Text(
                    text = "Guardar Cambios",
                    style = typography.labelLarge
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Edit Address Screen"
)
@Composable
fun EditAddressPreview() {
    CsvImportTheme {
        EditAddressContent(
            address = "1234 Avenida Siempreviva",
            neighborhood = "Centro",
            city = "Springfield",
            state = "SP",
            postalCode = "12345",
            country = "México",
            references = "",
            onAddressChange = {},
            onNeighborhoodChange = {},
            onCityChange = {},
            onStateChange = {},
            onPostalCodeChange = {},
            onCountryChange = {},
            onReferencesChange = {},
            onBack = {},
            onDelete = {},
            onValidateLocation = {},
            onSave = {}
        )
    }
}