
package cat.insmarianao.optpractica.services

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat.getString
import cat.insmarianao.optpractica.R
import cat.insmarianao.optpractica.models.Ingrediente
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import io.noties.markwon.Markwon

class Gemini : AppCompatActivity() {

    private lateinit var btnVolver: Button
    private lateinit var recetaGemini: TextView

    companion object {

        suspend fun generarReceta(contexto: Context, ingredientes: List<Ingrediente>): String {

            val model = Firebase.ai(
                backend = GenerativeBackend.googleAI()
            ).generativeModel("gemini-3.5-flash-lite")

            val listaIngredientes = ingredientes.joinToString("\n") {
                val caducidad = it.expiration?.toDate()?.let {
                    java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(it)
                } ?: contexto.getString(R.string.texto_sin_fecha)

                "- ${it.name}: ${it.cantidad} ${it.unidad} (${it.categoria}) - Caducidad: $caducidad"
            }

            val prompt = "${contexto.getString(R.string.solicitud_gemini)} : $listaIngredientes"

            val respuesta = model.generateContent(prompt)

            return respuesta.text
                ?: throw Exception(contexto.getString(R.string.texto_error_receta))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gemini)
        btnVolver = findViewById(R.id.btnVolver)
        recetaGemini = findViewById(R.id.recetaGemini)

        val respuesta = intent.getStringExtra("respuesta") ?: ""

        val markwon = Markwon.create(this)
        markwon.setMarkdown(recetaGemini, respuesta)

        btnVolver.setOnClickListener {
            finish()
        }
    }
}
