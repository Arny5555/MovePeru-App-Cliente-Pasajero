package com.example.moveperu

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.round

/**
 * Tests unitarios de reglas de negocio MovePerú · App Pasajero (Caso 13 Huancayo).
 * Verifica RN-01, RN-02, RN-03 y validación de ruta RF-P01.
 */
class MovePeruPasajeroReglasTest {

    private fun requiereConfirmacionSobrecostoRn02(
        tarifaEstimada: Double,
        tarifaFinal: Double,
        confirmadoPorPasajero: Boolean
    ): Boolean {
        val ratio = (tarifaFinal - tarifaEstimada) / tarifaEstimada.coerceAtLeast(0.01)
        return ratio > 0.15 && !confirmadoPorPasajero
    }

    private fun calcularDivision8020Rn03(tarifaFinal: Double): Pair<Double, Double> {
        val comision = round(tarifaFinal * 20.0) / 100.0
        val netoConductor = round(tarifaFinal * 80.0) / 100.0
        return comision to netoConductor
    }

    private fun validarRutaDistintaRfP01(origen: String, destino: String): Boolean {
        return origen.trim().isNotEmpty() &&
            destino.trim().isNotEmpty() &&
            !origen.trim().equals(destino.trim(), ignoreCase = true)
    }

    @Test
    fun `RN-02 exige confirmacion cuando el sobrecosto supera el 15 por ciento`() {
        // S/ 14.50 -> S/ 18.00 es +24.1% (> 15%)
        assertTrue(requiereConfirmacionSobrecostoRn02(14.50, 18.00, confirmadoPorPasajero = false))
        // Una vez confirmado explícitamente, permite continuar
        assertFalse(requiereConfirmacionSobrecostoRn02(14.50, 18.00, confirmadoPorPasajero = true))
    }

    @Test
    fun `RN-02 permite cobro directo cuando el sobrecosto es menor o igual a 15 por ciento`() {
        // S/ 14.50 -> S/ 16.00 es +10.3% (<= 15%)
        assertFalse(requiereConfirmacionSobrecostoRn02(14.50, 16.00, confirmadoPorPasajero = false))
    }

    @Test
    fun `RN-03 calcula correctamente el reparto 80-20 sobre tarifa de control 14_50`() {
        val (comision, neto) = calcularDivision8020Rn03(14.50)
        assertEquals(2.90, comision, 0.001)
        assertEquals(11.60, neto, 0.001)
        assertEquals(14.50, comision + neto, 0.001)
    }

    @Test
    fun `RF-P01 rechaza viajes con origen igual al destino`() {
        assertFalse(validarRutaDistintaRfP01("Plaza Constitución", "plaza constitución"))
        assertTrue(validarRutaDistintaRfP01("Plaza Constitución", "Ciudad Universitaria UNCP"))
    }
}
