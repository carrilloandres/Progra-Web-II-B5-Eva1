package cl.iplacex.restaurant.modelo

import kotlin.math.roundToInt

// Lo siguiente que hice fue crear la clase CuentaMesa para controlar los pedidos de la mesa
class CuentaMesa(val mesa: Int) {

    // Aquí declaré la lista privada y mutable donde almaceno los platillos consumidos
    private val _items: MutableList<ItemMesa> = mutableListOf()

    // Dejé aceptaPropina en true por defecto, siguiendo exactamente el diagrama UML
    var aceptaPropina: Boolean = true

    // Con esta función agrego un platillo pasando el ItemMenu y la cantidad deseada
    fun agregarItem(itemMenu: ItemMenu, cantidad: Int) {
        val nuevoItem = ItemMesa(itemMenu, cantidad)
        agregarItem(nuevoItem)
    }

    // Sobrecargué la función para poder agregar un ItemMesa ya creado
    fun agregarItem(itemMesa: ItemMesa) {
        // Primero busco si ese plato ya está en la lista para actualizar su cantidad y no duplicarlo
        val itemExistente = _items.find { it.itemMenu.nombre == itemMesa.itemMenu.nombre }
        if (itemExistente != null) {
            itemExistente.cantidad = if (itemMesa.cantidad < 0) 0 else itemMesa.cantidad
        } else {
            _items.add(itemMesa)
        }
    }

    // Recorro la lista de ítems de la mesa para calcular el total sin propina
    fun calcularTotalSinPropina(): Int {
        var total = 0
        for (item in _items) {
            total += item.calcularSubtotal()
        }
        return total
    }

    // Calculo el 10% de propina solo cuando la opción está activada
    fun calcularPropina(): Int {
        if (!aceptaPropina) {
            return 0
        }
        return (calcularTotalSinPropina() * 0.10).roundToInt()
    }

    // Por último, sumo el total de la comida más el monto de la propina
    fun calcularTotalConPropina(): Int {
        return calcularTotalSinPropina() + calcularPropina()
    }
}
