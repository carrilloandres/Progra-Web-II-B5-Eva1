package cl.iplacex.restaurant

import cl.iplacex.restaurant.modelo.CuentaMesa
import cl.iplacex.restaurant.modelo.ItemMenu
import cl.iplacex.restaurant.modelo.ItemMesa
import org.junit.Assert.assertEquals
import org.junit.Test

// Aquí dejé pruebas unitarias para verificar que las clases modelo calculen bien todos los montos
class CuentaMesaTest {

    @Test
    fun calcularCuentaEjemploTallerConPropina() {
        val pastel = ItemMenu("Pastel de Choclo", "12000")
        val cazuela = ItemMenu("Cazuela", "10000")
        val cuenta = CuentaMesa(1)

        cuenta.agregarItem(pastel, 3)
        cuenta.agregarItem(cazuela, 1)
        cuenta.aceptaPropina = true

        assertEquals(46000, cuenta.calcularTotalSinPropina())
        assertEquals(4600, cuenta.calcularPropina())
        assertEquals(50600, cuenta.calcularTotalConPropina())
    }

    @Test
    fun calcularCuentaSinPropinaYCantidadNegativaSegura() {
        val pastel = ItemMenu("Pastel de Choclo", "12000")
        val itemNegativo = ItemMesa(pastel, -5)
        val cuenta = CuentaMesa(1)

        cuenta.agregarItem(itemNegativo)
        cuenta.aceptaPropina = false

        assertEquals(0, itemNegativo.calcularSubtotal())
        assertEquals(0, cuenta.calcularTotalSinPropina())
        assertEquals(0, cuenta.calcularPropina())
        assertEquals(0, cuenta.calcularTotalConPropina())
    }
}
