package br.edu.unoesc.eduagenda

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.edu.unoesc.eduagenda.model.AvaliacaoDTO
import br.edu.unoesc.eduagenda.model.AvaliacaoItem
import br.edu.unoesc.eduagenda.utils.IcsExporter
import com.google.android.material.button.MaterialButton

class RevisaoActivity : AppCompatActivity() {

    private lateinit var adapter: AvaliacaoAdapter

    companion object {
        private const val EXTRA_LIST = "EXTRA_LIST"
        fun newIntent(ctx: Context, lista: ArrayList<AvaliacaoDTO>) =
            Intent(ctx, RevisaoActivity::class.java).apply { putExtra(EXTRA_LIST, lista) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_revisao)

        val recebidos = intent.getSerializableExtra(EXTRA_LIST) as? ArrayList<AvaliacaoDTO>
        if (recebidos.isNullOrEmpty()) {
            Toast.makeText(this, "Nenhuma avaliação para revisar.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val items = recebidos.map { AvaliacaoItem(it) }.toMutableList()

        val rv = findViewById<RecyclerView>(R.id.recycler)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = AvaliacaoAdapter(items)
        rv.adapter = adapter

        val chkAll = findViewById<CheckBox>(R.id.chkAll)
        chkAll.isChecked = true
        adapter.setAllSelected(true)

        chkAll.setOnCheckedChangeListener { _, checked ->
            adapter.setAllSelected(checked)
        }
        adapter.onSelectionChanged = { allSelected ->
            chkAll.setOnCheckedChangeListener(null)
            chkAll.isChecked = allSelected
            chkAll.setOnCheckedChangeListener { _, b -> adapter.setAllSelected(b) }
        }

        findViewById<MaterialButton>(R.id.btnImportar).setOnClickListener {
            val sel = adapter.selecionados()
            if (sel.isEmpty()) {
                Toast.makeText(this, "Selecione pelo menos uma avaliação", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val listaDto = sel.map { it.dto }

            IcsExporter.exportAndShare(this, listaDto)

            Toast.makeText(this, "Importando ${sel.size} avaliações…", Toast.LENGTH_SHORT).show()
        }
    }
}

