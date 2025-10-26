package com.example.bibliothque

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

class AdapterLivres(
    private val livres: MutableList<Livre>
) : RecyclerView.Adapter<AdapterLivres.LivreViewHolder>() {

    inner class LivreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageLivre: ImageView = itemView.findViewById(R.id.imageLivre)
        val titreLivre: TextView = itemView.findViewById(R.id.titreLivre)
        val prixLivre: TextView = itemView.findViewById(R.id.prixLivre)
        val checkboxDisponible: CheckBox = itemView.findViewById(R.id.checkboxDisponible)

        fun bind(livre: Livre) {
            titreLivre.text = livre.titre
            prixLivre.text = "${livre.prix} DH"
            checkboxDisponible.isChecked = livre.disponible

            // Charger l'image avec Glide
            Glide.with(itemView.context)
                .load(livre.imageUrl)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .centerCrop()
                .into(imageLivre)

            // Action de clic pour afficher les détails
            itemView.setOnClickListener {
                afficherDetailsLivre(livre)
            }
        }

        private fun afficherDetailsLivre(livre: Livre) {
            val context = itemView.context

            val disponibiliteText = if (livre.disponible) {
                "✓ Disponible"
            } else {
                "✗ Non disponible"
            }

            val disponibiliteCouleur = if (livre.disponible) {
                Color.parseColor("#4CAF50") // Vert
            } else {
                Color.parseColor("#F44336") // Rouge
            }

            val builder = AlertDialog.Builder(context)
            builder.setTitle("Détails du livre")

            val view = LayoutInflater.from(context).inflate(
                android.R.layout.simple_list_item_2, null
            )

            val message = """
                Titre: ${livre.titre}
                
                Prix: ${livre.prix} DH
                
                Disponibilité: $disponibiliteText
            """.trimIndent()

            builder.setMessage(message)
            builder.setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }

            val dialog = builder.create()
            dialog.show()

            // Colorer le texte de disponibilité
            dialog.findViewById<TextView>(android.R.id.message)?.let { textView ->
                val text = textView.text.toString()
                if (livre.disponible) {
                    textView.text = text.replace("✓ Disponible", "✓ Disponible")
                } else {
                    textView.text = text.replace("✗ Non disponible", "✗ Non disponible")
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivreViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.livre_item, parent, false)
        return LivreViewHolder(view)
    }

    override fun onBindViewHolder(holder: LivreViewHolder, position: Int) {
        holder.bind(livres[position])
    }

    override fun getItemCount(): Int = livres.size

    // Méthode pour ajouter un livre
    fun ajouterLivre(livre: Livre) {
        livres.add(livre)
        notifyItemInserted(livres.size - 1)
    }
}