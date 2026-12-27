package com.example.csvimport.data.util

import com.example.csvimport.data.db.AddressEntity
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVRecord
import org.koin.core.annotation.Singleton
import java.io.InputStream
import java.io.OutputStream
import java.io.OutputStreamWriter


@Singleton
class AddressCsvParser {

    companion object {
        private const val MAX_RECORDS = 100_000

        private val HEADERS = arrayOf(
            "AddressID",
            "AddressLine1",
            "AddressLine2",
            "City",
            "StateProvince",
            "CountryRegion",
            "PostalCode",
            "Rowguid",
            "ModifiedDate"
        )

        private val REQUIRED_HEADERS = HEADERS.toSet()

        private val INPUT_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setTrim(true)
            .get()

        private val OUTPUT_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader(*HEADERS)
            .get()
    }

    // 1. Parsear CSV con validaciones
    fun parse(input: InputStream): List<AddressEntity> {
        return input.bufferedReader(Charsets.UTF_8).use { reader ->
            INPUT_FORMAT.parse(reader).use { records ->

                validateHeaders(records.headerNames.toSet())

                val addresses = records.map { record ->
                    validateRecord(record)
                    record.toAddressEntity()
                }

                require(addresses.size <= MAX_RECORDS) {
                    "El CSV supera el máximo de $MAX_RECORDS registros"
                }

                addresses
            }
        }
    }

    // 2. Exportar direcciones a CSV
    fun write(addresses: List<AddressEntity>, output: OutputStream) {
        OutputStreamWriter(output, Charsets.UTF_8).use { writer ->
            OUTPUT_FORMAT.print(writer).use { printer ->
                addresses.forEach { entity ->
                    printer.printRecord(entity.toCsvRow())
                }
            }
        }
    }

    // 3. Actualizar una dirección
    fun updateAddress(
        addresses: List<AddressEntity>,
        targetAddressId: Int,
        update: (AddressEntity) -> AddressEntity
    ): List<AddressEntity> {
        require(addresses.any { it.addressId == targetAddressId }) {
            "No existe la dirección $targetAddressId"
        }

        return addresses.map { entity ->
            if (entity.addressId == targetAddressId) {
                update(entity).also {
                    require(it.addressId == targetAddressId) {
                        "No se puede modificar el AddressID"
                    }
                }
            } else {
                entity
            }
        }
    }

    // 4. Buscar por ID
    fun findById(
        addresses: List<AddressEntity>,
        addressId: Int
    ): AddressEntity? {
        return addresses.find { it.addressId == addressId }
    }

    // 5. Buscar por ciudad
    fun findByCity(
        addresses: List<AddressEntity>,
        city: String
    ): List<AddressEntity> {
        require(city.isNotBlank()) {
            "La ciudad no puede estar vacía"
        }

        return addresses.filter {
            it.city.equals(city.trim(), ignoreCase = true)
        }
    }

    // 6. Filtrar por país
    fun filterByCountry(
        addresses: List<AddressEntity>,
        country: String
    ): List<AddressEntity> {
        require(country.isNotBlank()) {
            "El país no puede estar vacío"
        }

        return addresses.filter {
            it.countryRegion.equals(country.trim(), ignoreCase = true)
        }
    }

    // 7. Eliminar una dirección
    fun removeAddress(
        addresses: List<AddressEntity>,
        addressId: Int
    ): List<AddressEntity> {
        return addresses.filterNot {
            it.addressId == addressId
        }
    }

    // 8. Obtener direcciones únicas
    fun distinctAddresses(
        addresses: List<AddressEntity>
    ): List<AddressEntity> {
        return addresses.distinctBy {
            it.addressId
        }
    }

    // 9. Ordenar direcciones por ciudad
    fun sortByCity(
        addresses: List<AddressEntity>
    ): List<AddressEntity> {
        return addresses.sortedBy {
            it.city.lowercase()
        }
    }

    // 10. Agrupar direcciones por país
    fun groupByCountry(
        addresses: List<AddressEntity>
    ): Map<String, List<AddressEntity>> {
        return addresses.groupBy {
            it.countryRegion
        }
    }

    // Validaciones privadas

    private fun validateHeaders(headers: Set<String>) {
        val missing = REQUIRED_HEADERS - headers

        require(missing.isEmpty()) {
            "Faltan columnas en el CSV: $missing"
        }
    }

    private fun validateRecord(record: CSVRecord) {
        require(record.isConsistent) {
            "Cantidad de columnas incorrecta en fila ${record.recordNumber}"
        }

        require(record.get("AddressID").toIntOrNull() != null) {
            "AddressID inválido en fila ${record.recordNumber}"
        }

        require(record.get("AddressLine1").isNotBlank()) {
            "AddressLine1 vacío en fila ${record.recordNumber}"
        }

        require(record.get("City").isNotBlank()) {
            "City vacío en fila ${record.recordNumber}"
        }

        require(record.get("CountryRegion").isNotBlank()) {
            "CountryRegion vacío en fila ${record.recordNumber}"
        }
    }

    private fun CSVRecord.toAddressEntity(): AddressEntity {
        return AddressEntity(
            addressId = get("AddressID").toInt(),
            addressLine1 = get("AddressLine1"),
            addressLine2 = get("AddressLine2")
                .takeIf { it.isNotBlank() },
            city = get("City"),
            stateProvince = get("StateProvince"),
            countryRegion = get("CountryRegion"),
            postalCode = get("PostalCode"),
            rowguid = get("Rowguid"),
            modifiedDate = get("ModifiedDate")
        )
    }

    private fun AddressEntity.toCsvRow(): List<Any?> {
        return listOf(
            addressId,
            addressLine1,
            addressLine2.orEmpty(),
            city,
            stateProvince,
            countryRegion,
            postalCode,
            rowguid,
            modifiedDate
        )
    }
}
