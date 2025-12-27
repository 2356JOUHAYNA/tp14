package ma.projet.soapclient.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import ma.projet.soapclient.R
import ma.projet.soapclient.beans.Compte
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class CompteAdapter : RecyclerView.Adapter<CompteAdapter.CompteViewHolder>() {

    private val comptes = mutableListOf<Compte>()

    var onEditClick: ((Compte) -> Unit)? = null
    var onDeleteClick: ((Compte) -> Unit)? = null
    var onItemClick: ((Compte) -> Unit)? = null

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val currencyFormat = NumberFormat.getNumberInstance(Locale("fr", "MA"))

    fun updateComptes(newComptes: List<Compte>) {
        comptes.clear()
        comptes.addAll(newComptes)
        notifyDataSetChanged()
    }

    fun removeCompte(compte: Compte) {
        val index = comptes.indexOfFirst { it.id == compte.id }
        if (index != -1) {
            comptes.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item, parent, false)
        return CompteViewHolder(view)
    }

    override fun onBindViewHolder(holder: CompteViewHolder, position: Int) {
        holder.bind(comptes[position])
    }

    override fun getItemCount(): Int = comptes.size

    override fun getItemId(position: Int): Long =
        comptes[position].id?.toLong() ?: position.toLong()

    inner class CompteViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val id: TextView = view.findViewById(R.id.textId)
        private val solde: TextView = view.findViewById(R.id.textSolde)
        private val type: Chip = view.findViewById(R.id.textType)
        private val crDate: TextView = view.findViewById(R.id.textDate)
        private val btnDelete: MaterialButton = view.findViewById(R.id.btnDelete)
        private val btnEdit: MaterialButton = view.findViewById(R.id.btnEdit)

        fun bind(compte: Compte) {

            // 🔹 Titre compte
            id.text = "Compte N° ${compte.id ?: "-"}"

            // 🔹 Format solde
            val formattedSolde = currencyFormat.format(compte.solde ?: 0.0)
            solde.text = "$formattedSolde DH"

            // 🔹 Type coloré
            type.text = compte.type.name
            when (compte.type.name.uppercase()) {
                "COURANT" -> type.setChipBackgroundColorResource(R.color.teal_200)
                "EPARGNE" -> type.setChipBackgroundColorResource(R.color.purple_200)
                else -> type.setChipBackgroundColorResource(R.color.gray)
            }

            // 🔹 Date formatée
            compte.dateCreation?.let {
                crDate.text = dateFormat.format(it)
            } ?: run {
                crDate.text = "--/--/----"
            }

            // 🔹 Listeners
            btnDelete.setOnClickListener { onDeleteClick?.invoke(compte) }
            btnEdit.setOnClickListener { onEditClick?.invoke(compte) }
            itemView.setOnClickListener { onItemClick?.invoke(compte) }
        }
    }

    init {
        setHasStableIds(true)
    }
}
