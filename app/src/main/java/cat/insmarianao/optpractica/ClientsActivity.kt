package cat.insmarianao.optpractica

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cat.insmarianao.optpractica.adapters.IngredientesAdapter
import cat.insmarianao.optpractica.models.Ingrediente
import cat.insmarianao.optpractica.repositories.AuthRepository
import cat.insmarianao.optpractica.repositories.IngredientesRepository
import cat.insmarianao.optpractica.utils.DatePickerHelper
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.initialize
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import cat.insmarianao.optpractica.services.Gemini
import kotlinx.coroutines.launch

class ClientsActivity : AppCompatActivity() {

    private lateinit var usuarioActivo: String
    private lateinit var repository: IngredientesRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var recyclerView: RecyclerView
    private lateinit var ingredientesAdapter: IngredientesAdapter
    private var ingredientes: List<Ingrediente> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_clients)
        //!! para indicar que no será nulo, ya que el login se encarga de esto
        usuarioActivo = intent.getStringExtra("email")!!

        // Configuramos la Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val nomIng = findViewById<EditText>(R.id.nombreIngrediente)
        val fechaCad = findViewById<EditText>(R.id.fechaCaducidad)
        val cantidad = findViewById<EditText>(R.id.ingredientesCantidad)
        val spinnerUnidades = findViewById<Spinner>(R.id.spinnerUnidades)
        val spinnerCategorias = findViewById<Spinner>(R.id.spinnerCategoria)
        recyclerView = findViewById<RecyclerView>(R.id.recyclerView6)
        val botonAddIngredient = findViewById<Button>(R.id.addIngredients)
        val botonLimpiar = findViewById<Button>(R.id.limpiarForm)

        //var con la clase de la conex a Firestore
        repository = IngredientesRepository()
        authRepository = AuthRepository()

        recyclerView.layoutManager = LinearLayoutManager(this)
        ingredientesAdapter = IngredientesAdapter(emptyList()) { ingrediente ->
            repository.eliminarIngrediente(
                usuarioActivo,
                ingrediente,
                onSuccess = {
                    Log.d("FIRESTORE", getString(R.string.texto_ingrediente_eliminado_ok))
                    Toast.makeText(
                        this,
                        getString(R.string.texto_ingrediente_eliminado_ok),
                        Toast.LENGTH_SHORT
                    ).show()
                    actualizarIngredientes()
                },
                onFailure = { error ->
                    Log.e("FIRESTORE", getString(R.string.texto_ingrediente_eliminado_ko), error)
                    Toast.makeText(
                        this,
                        getString(R.string.texto_ingrediente_eliminado_ko),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
        recyclerView.adapter = ingredientesAdapter
        //pedimos la lista a firestore
        actualizarIngredientes()

        //validaciones formulario ingredientes
        fun ingredienteCorrecto(): Boolean {
            if (nomIng.text.trim().isEmpty()) {
                nomIng.error = getString(R.string.texto_nombre_ingrediente_oblg)
                return false
            } else if ((cantidad.text.toString().trim().toLongOrNull() ?: 0L) <= 0L) {
                cantidad.error = getString(R.string.texto_cantidad_ingrediente_oblg)
                return false
            }
            return true
        }

        // AÑADIMOS INGREDIENTE A LA BD FIRESTORE
        fun addIngredienteBD() {
            if (ingredienteCorrecto()) {
                val formato = DateTimeFormatter.ofPattern("d/M/yyyy")

                val fechaCaducidad = if (fechaCad.text.isNotBlank()) {
                    val fechaC = LocalDate.parse(fechaCad.text.toString(), formato)
                    Timestamp(fechaC.atStartOfDay(ZoneId.systemDefault()).toEpochSecond(), 0)
                } else null


                val ingrediente = Ingrediente(
                    name = nomIng.text.toString(),
                    cantidad = cantidad.text.toString().toLong(),
                    unidad = spinnerUnidades.selectedItem.toString(),
                    categoria = spinnerCategorias.selectedItem.toString(),
                    expiration = fechaCaducidad
                )

                repository.agregarIngrediente(
                    usuarioActivo,
                    ingrediente,
                    onSuccess = {
                        Log.d("FIRESTORE", getString(R.string.texto_ingrediente_añadido_ok))
                        Toast.makeText(
                            this,
                            getString(R.string.texto_ingrediente_añadido_ok),
                            Toast.LENGTH_SHORT
                        ).show()
                        botonLimpiar.performClick()
                        //pintamos de nuevo la lista al añadir nuevo ingrediente
                        actualizarIngredientes()
                    },
                    onFailure = { error ->
                        Log.e("FIRESTORE", getString(R.string.texto_ingrediente_añadido_ko), error)
                        Toast.makeText(
                            this,
                            getString(R.string.texto_ingrediente_añadido_ko),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }

        // Unidades y categorías:
        val unidades = resources.getStringArray(R.array.unidades_datos)
        val categoria = resources.getStringArray(R.array.categorias_datos)

        // ADAPTER 1
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, unidades)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerUnidades.adapter = adapter

        // ADAPTER 2
        val adapter2 = ArrayAdapter(this, android.R.layout.simple_spinner_item, categoria)
        adapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategorias.adapter = adapter2

        // ACCIONES DE BOTONES
        botonLimpiar.setOnClickListener {
            nomIng.setText("")
            cantidad.setText("")
            fechaCad.setText("")
            spinnerUnidades.setSelection(0)
            spinnerCategorias.setSelection(0)
            nomIng.requestFocus()
        }

        botonAddIngredient.setOnClickListener {
            addIngredienteBD()
        }

        fechaCad.setOnClickListener {
            val datePicker = DatePickerHelper(this) { _, year, month, day ->
                val fecha = LocalDate.of(year, month + 1, day)
                fechaCad.setText(
                    fecha.format(DateTimeFormatter.ofPattern("d/M/yyyy"))
                )
            }
            datePicker.mostrarCalendario()
        }

    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_clients, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_cerrar_sesion -> {
                authRepository.cerrarSesion()

                Toast.makeText(
                    this,
                    getString(R.string.texto_sesion_cerrada),
                    Toast.LENGTH_SHORT
                ).show()

                //val intent = Intent(this, MainActivity::class.java).apply {
                //    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                //}
                //startActivity(intent)
                finish()
                true
            }

            R.id.menu_recetas -> {
                val dialog = AlertDialog.Builder(this)
                    .setTitle(getString(R.string.texto_trabajando))
                    .setMessage(getString(R.string.texto_esperando_receta))
                    .setCancelable(false)
                    .create()

                dialog.show()

                lifecycleScope.launch {
                    try {
                        val respuesta = Gemini.generarReceta(this@ClientsActivity, ingredientes)
                        dialog.dismiss()

                        val intent = Intent(this@ClientsActivity, Gemini::class.java)
                        intent.putExtra("respuesta", respuesta)
                        startActivity(intent)

                    } catch (e: Exception) {
                        dialog.dismiss()
                        Toast.makeText(
                            this@ClientsActivity,
                            getString(R.string.texto_error_receta),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun pintarRecicleView(lista: List<Ingrediente>) {
        ingredientes = lista
        Log.d("FIRESTORE", "${getString(R.string.texto_listaIng_actualizada_ok)} $lista")
        ingredientesAdapter.actualizarLista(lista)
    }

    private fun actualizarIngredientes() {
        repository.obtenerIngredientes(
            usuarioActivo,
            onSuccess = { lista ->
                pintarRecicleView(lista)
            },
            onFailure = { error ->
                Log.e("FIRESTORE", getString(R.string.texto_listaIng_actualizada_ko), error)
                Toast.makeText(
                    this,
                    getString(R.string.texto_listaIng_actualizada_ko),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}
