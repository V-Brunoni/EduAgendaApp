package br.edu.unoesc.eduagenda.ui

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.edu.unoesc.eduagenda.R
import br.edu.unoesc.eduagenda.RevisaoActivity
import br.edu.unoesc.eduagenda.data.ExtractRepository
import br.edu.unoesc.eduagenda.network.ApiClient
import br.edu.unoesc.eduagenda.network.ExtractService
import br.edu.unoesc.eduagenda.utils.FileUtils
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import kotlin.math.round

class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("eduagenda_prefs", Context.MODE_PRIVATE) }

    private lateinit var btnSelecionarPdf: Button
    private lateinit var txtHint: TextView

    private val pickPdf = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            enviarParaBackend(uri)
        } else {
            Toast.makeText(this, "Nenhum arquivo selecionado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnSelecionarPdf = findViewById(R.id.btnSelecionarPdf)
        txtHint = findViewById(R.id.txtHint)

        btnSelecionarPdf.setOnClickListener {
            pickPdf.launch("application/pdf")
        }
    }

    private fun enviarParaBackend(uri: Uri) {
        val part = FileUtils.uriToMultipart(
            context = this,
            uri = uri,
            fieldName = "arquivo"
        ) ?: run {
            Toast.makeText(this, "Não foi possível ler o PDF.", Toast.LENGTH_LONG).show()
            return
        }

        val service = ApiClient.retrofit.create(ExtractService::class.java)
        val repo = ExtractRepository(service)

        setLoading(true)
        lifecycleScope.launch {
            try {
                val result = repo.extractFromPdf(part)
                result
                    .onSuccess { rawList ->
                        if (rawList.isNullOrEmpty()) {
                            showSnack("Nenhuma avaliação encontrada no PDF.")
                            setLoading(false)
                            return@onSuccess
                        }

                        val listaDto = rawList.map { raw ->
                            val pesoInt = round(raw.peso).toInt()
                            val dataEscolhida = raw.dataFim ?: raw.dataInicio ?: ""
                            br.edu.unoesc.eduagenda.model.AvaliacaoDTO(
                                componente = raw.componente,
                                tipo = raw.tipo,
                                nome = raw.nome,
                                peso = pesoInt,
                                data = dataEscolhida,
                                descricao = raw.descritivo
                            )
                        }

                        startActivity(
                            RevisaoActivity.newIntent(
                                this@MainActivity,
                                ArrayList(listaDto)
                            )
                        )
                        setLoading(false)
                    }
                    .onFailure { e ->
                        showSnack("Falha ao extrair: ${e.message ?: "erro desconhecido"}")
                        setLoading(false)
                    }
            } catch (e: Exception) {
                showSnack("Erro ao enviar PDF: ${e.message}")
                setLoading(false)
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        btnSelecionarPdf.isEnabled = !isLoading
        txtHint.text = if (isLoading) {
            "Processando plano de ensino…"
        } else {
            "Selecione o arquivo PDF do plano de ensino para extrair automaticamente as avaliações."
        }
    }

    private fun showSnack(msg: String) {
        val root: View = findViewById(android.R.id.content)
        Snackbar.make(root, msg, Snackbar.LENGTH_LONG).show()
    }
}
