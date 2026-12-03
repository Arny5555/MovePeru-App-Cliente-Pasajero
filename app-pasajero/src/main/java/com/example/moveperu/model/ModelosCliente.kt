package com.example.moveperu.model

data class CategoriaVehiculo(
    val id: String,
    val nombre: String,
    val descripcion: String,
    val tarifaBase: Double,
    val costoPorKm: Double,
    val costoPorMinuto: Double,
    val capacidadPasajeros: Int
)

data class DestinoFrecuente(
    val id: String,
    val nombre: String,
    val direccion: String,
    val distrito: String,
    val tiempoPromedioMin: Int,
    val lat: Double = -12.0651,
    val lng: Double = -75.2049
)

object CatalogoMovePeru {
    val categoriasVehiculo = listOf(
        CategoriaVehiculo(
            id = "CAT-ECO",
            nombre = "Económico",
            descripcion = "Sedán compacto ideal para traslados urbanos en Huancayo",
            tarifaBase = 4.50,
            costoPorKm = 1.40,
            costoPorMinuto = 0.20,
            capacidadPasajeros = 4
        ),
        CategoriaVehiculo(
            id = "CAT-CONF",
            nombre = "Confort",
            descripcion = "Vehículo amplio con aire acondicionado y maletera grande",
            tarifaBase = 6.00,
            costoPorKm = 1.80,
            costoPorMinuto = 0.25,
            capacidadPasajeros = 4
        ),
        CategoriaVehiculo(
            id = "CAT-XL",
            nombre = "XL Familiar",
            descripcion = "SUV / Camioneta para grupos o equipaje hacia Jauja",
            tarifaBase = 8.50,
            costoPorKm = 2.30,
            costoPorMinuto = 0.35,
            capacidadPasajeros = 6
        )
    )

    val destinosFrecuentes = listOf(
        DestinoFrecuente(
            id = "DEST-01",
            nombre = "Plaza Constitución - Centro",
            direccion = "Av. Real con Calle Real",
            distrito = "Huancayo",
            tiempoPromedioMin = 12,
            lat = -12.0681,
            lng = -75.2106
        ),
        DestinoFrecuente(
            id = "DEST-02",
            nombre = "El Tambo - UNCP",
            direccion = "Av. Mariscal Castilla 3909",
            distrito = "El Tambo",
            tiempoPromedioMin = 14,
            lat = -12.0548,
            lng = -75.2110
        ),
        DestinoFrecuente(
            id = "DEST-03",
            nombre = "Real Plaza Huancayo",
            direccion = "Av. Ferrocarril 1035",
            distrito = "Huancayo",
            tiempoPromedioMin = 10,
            lat = -12.0695,
            lng = -75.2040
        ),
        DestinoFrecuente(
            id = "DEST-04",
            nombre = "Terminal Terrestre Los Andes",
            direccion = "Vía Evitamiento Norte",
            distrito = "El Tambo",
            tiempoPromedioMin = 18,
            lat = -12.0490,
            lng = -75.2210
        )
    )
}
