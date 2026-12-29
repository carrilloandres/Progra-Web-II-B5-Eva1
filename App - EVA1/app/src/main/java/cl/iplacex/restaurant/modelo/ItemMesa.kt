package cl.iplacex.restaurant.modelo

// En este paso creé la clase ItemMesa para guardar un platillo pedido junto con su cantidad
class ItemMesa(val itemMenu: ItemMenu, cant: Int) {

    // Dejé la cantidad como variable mutable (var) para poder actualizarla si el mesero la cambia
    var cantidad: Int = if (cant < 0) 0 else cant

    // Con esta función calculo el subtotal multiplicando el valor del plato por la cantidad pedida
    fun calcularSubtotal(): Int {
        // Como el precio en ItemMenu es String, lo paso a número entero de forma segura
        val precioUnitario = itemMenu.precio.toIntOrNull() ?: 0
        val cantidadValida = if (cantidad < 0) 0 else cantidad
        return precioUnitario * cantidadValida
    }
}
