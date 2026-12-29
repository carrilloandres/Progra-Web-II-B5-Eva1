package cl.iplacex.restaurant

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import cl.iplacex.restaurant.modelo.CuentaMesa
import cl.iplacex.restaurant.modelo.ItemMenu
import cl.iplacex.restaurant.modelo.ItemMesa
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // Aquí declaré los platillos fijos del restaurante con sus valores en pesos chilenos
    private val pastelDeChoclo = ItemMenu("Pastel de Choclo", "12000")
    private val cazuela = ItemMenu("Cazuela", "10000")

    // Creé la cuenta de la única mesa del local
    private val cuentaMesa = CuentaMesa(mesa = 1)

    // Configuré el objeto NumberFormat para formatear los montos como pesos chilenos (ej: $36.000)
    private val formatoPesos: NumberFormat =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).apply {
            maximumFractionDigits = 0
        }

    // Declaré las vistas que voy a conectar con el archivo activity_main.xml
    private lateinit var etCantidadPastel: EditText
    private lateinit var etCantidadCazuela: EditText
    private lateinit var tvSubtotalPastel: TextView
    private lateinit var tvSubtotalCazuela: TextView
    private lateinit var switchPropina: Switch
    private lateinit var tvMontoComida: TextView
    private lateinit var tvMontoPropina: TextView
    private lateinit var tvMontoTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Lo primero que hice fue enlazar cada vista de la pantalla por su ID
        etCantidadPastel = findViewById(R.id.etCantidadPastel)
        etCantidadCazuela = findViewById(R.id.etCantidadCazuela)
        tvSubtotalPastel = findViewById(R.id.tvSubtotalPastel)
        tvSubtotalCazuela = findViewById(R.id.tvSubtotalCazuela)
        switchPropina = findViewById(R.id.switchPropina)
        tvMontoComida = findViewById(R.id.tvMontoComida)
        tvMontoPropina = findViewById(R.id.tvMontoPropina)
        tvMontoTotal = findViewById(R.id.tvMontoTotal)

        // Dejé la propina desactivada al inicio para que sea opcional según lo que decida el cliente
        switchPropina.isChecked = false
        cuentaMesa.aceptaPropina = false

        // Configuré los eventos para recalcular todo al instante y mostrar los montos iniciales en $0
        configurarEventos()
        actualizarTotales()
    }

    // En esta función conecté los eventos TextChanged y CheckedChange que pide el taller
    private fun configurarEventos() {
        val observadorCantidad = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Cada vez que cambia un número en pantalla, vuelvo a calcular todos los montos
                actualizarTotales()
            }

            override fun afterTextChanged(s: Editable?) {}
        }

        // Asigné el evento TextChanged a las dos cajas de texto de cantidad
        etCantidadPastel.addTextChangedListener(observadorCantidad)
        etCantidadCazuela.addTextChangedListener(observadorCantidad)

        // Aquí escucho el evento CheckedChange del Switch de propina
        switchPropina.setOnCheckedChangeListener { _, estaActivado ->
            cuentaMesa.aceptaPropina = estaActivado
            actualizarTotales()
        }
    }

    // Con esta función valido que en los campos de cantidad solo haya números enteros sin espacios
    private fun obtenerCantidadValida(campoTexto: EditText): Int {
        val textoIngresado = campoTexto.text.toString()

        // Si el campo está vacío lo tomo como 0 y limpio cualquier aviso previo
        if (textoIngresado.isEmpty()) {
            campoTexto.error = null
            return 0
        }

        // Si por alguna razón pegaron espacios, letras o símbolos, muestro error y limpio el texto
        if (textoIngresado.any { !it.isDigit() }) {
            campoTexto.error = "Solo se permiten números enteros sin espacios"
            val soloNumeros = textoIngresado.filter { it.isDigit() }
            campoTexto.setText(soloNumeros)
            campoTexto.setSelection(soloNumeros.length)
            return soloNumeros.toIntOrNull() ?: 0
        }

        // Convierto el texto válido a número entero y reviso que sea un valor positivo razonable
        val cantidad = textoIngresado.toIntOrNull() ?: 0
        if (cantidad > 999) {
            campoTexto.error = "La cantidad máxima permitida es 999"
            return 999
        }

        campoTexto.error = null
        return cantidad
    }

    // Aquí actualizo los subtotales de cada platillo y los totales generales de la mesa
    private fun actualizarTotales() {
        val cantidadPastel = obtenerCantidadValida(etCantidadPastel)
        val cantidadCazuela = obtenerCantidadValida(etCantidadCazuela)

        // Creo los ítems de la mesa para calcular el subtotal de cada especialidad
        val itemPastel = ItemMesa(pastelDeChoclo, cantidadPastel)
        val itemCazuela = ItemMesa(cazuela, cantidadCazuela)

        // Agrego o actualizo ambos platillos dentro de la cuenta de la mesa
        cuentaMesa.agregarItem(itemPastel)
        cuentaMesa.agregarItem(itemCazuela)

        // Actualizo todos los textos en pantalla usando NumberFormat en pesos chilenos
        tvSubtotalPastel.text = formatearPesos(itemPastel.calcularSubtotal())
        tvSubtotalCazuela.text = formatearPesos(itemCazuela.calcularSubtotal())
        tvMontoComida.text = formatearPesos(cuentaMesa.calcularTotalSinPropina())
        tvMontoPropina.text = formatearPesos(cuentaMesa.calcularPropina())
        tvMontoTotal.text = formatearPesos(cuentaMesa.calcularTotalConPropina())
    }

    // Esta función auxiliar formatea un entero a pesos chilenos (ej: $46.000)
    private fun formatearPesos(monto: Int): String {
        return formatoPesos.format(monto)
    }
}
