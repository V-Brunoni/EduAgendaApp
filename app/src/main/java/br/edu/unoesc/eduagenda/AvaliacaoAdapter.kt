package br.edu.unoesc.eduagenda

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import br.edu.unoesc.eduagenda.model.AvaliacaoItem

class AvaliacaoAdapter(
    private val itens: MutableList<AvaliacaoItem>
) : RecyclerView.Adapter<AvaliacaoAdapter.VH>() {

    var onSelectionChanged: ((allSelected: Boolean) -> Unit)? = null

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val chkSelect: CheckBox = view.findViewById(R.id.chkSelect)
        val txtNome: TextView = view.findViewById(R.id.txtNome)
        val txtPeso: TextView = view.findViewById(R.id.txtPeso)
        val txtDesc: TextView = view.findViewById(R.id.txtDesc)
        val txtData: TextView = view.findViewById(R.id.txtData)
    }

    override fun onCreateViewHolder(p: ViewGroup, v: Int): VH {
        val view = LayoutInflater.from(p.context).inflate(R.layout.item_avaliacao, p, false)
        return VH(view)
    }

    override fun getItemCount() = itens.size

    override fun onBindViewHolder(h: VH, i: Int) {
        val it = itens[i]
        val d = it.dto
        h.chkSelect.setOnCheckedChangeListener(null)
        h.chkSelect.isChecked = it.selecionado
        h.txtNome.text = d.nome
        h.txtPeso.text = d.peso.toString()
        h.txtDesc.text = d.descricao ?: "${d.componente} — ${d.tipo}"
        h.txtData.text = d.data.replace("T", " ")

        h.chkSelect.setOnCheckedChangeListener { _, b ->
            it.selecionado = b
            onSelectionChanged?.invoke(itens.all { it.selecionado })
        }
    }

    fun setAllSelected(value: Boolean) {
        itens.forEach { it.selecionado = value }
        notifyDataSetChanged()
        onSelectionChanged?.invoke(itens.all { it.selecionado })
    }

    fun selecionados(): List<AvaliacaoItem> = itens.filter { it.selecionado }
}
