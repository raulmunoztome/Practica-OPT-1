
package cat.insmarianao.optpractica.services

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import cat.insmarianao.optpractica.R
import cat.insmarianao.optpractica.models.Ingrediente
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend

class Gemini : AppCompatActivity() {

    private lateinit var btnVolver: Button
    private lateinit var recetaGemini: TextView

    companion object {

        suspend fun generarReceta(ingredientes: List<Ingrediente>): String {

            val model = Firebase.ai(
                backend = GenerativeBackend.googleAI()
            ).generativeModel("gemini-3.5-flash-lite")

            val listaIngredientes = ingredientes.joinToString("\n") {
                "- ${it.name}: ${it.cantidad} ${it.unidad} (${it.categoria})"
            }

            val prompt = """
                Genera una receta utilizando estos ingredientes:

                $listaIngredientes
            """.trimIndent()

            val respuesta = model.generateContent(prompt)

            return respuesta.text
                ?: throw Exception("No se ha recibido ninguna receta")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gemini)
        btnVolver = findViewById(R.id.btnVolver)
        recetaGemini = findViewById(R.id.recetaGemini)

        recetaGemini.text = intent.getStringExtra("respuesta")

        btnVolver.setOnClickListener {
            finish()
        }
    }
}
