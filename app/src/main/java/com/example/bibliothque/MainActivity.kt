package com.example.bibliothque

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private val TAG = "MainActivity"

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AdapterLivres
    private lateinit var editTitre: TextInputEditText
    private lateinit var editPrix: TextInputEditText
    private lateinit var editImageUrl: TextInputEditText
    private lateinit var checkboxDisponible: CheckBox
    private lateinit var btnAjouter: Button
    private lateinit var switchModeSombre: SwitchCompat

    private val listeLivres = mutableListOf<Livre>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate démarré")

        try {
            setContentView(R.layout.activity_main)
            Log.d(TAG, "Layout chargé")

            initialiserVues()
            Log.d(TAG, "Vues initialisées")

            // Charger l'état du mode sombre
            chargerEtatModeSombre()

            initialiserRecyclerView()
            Log.d(TAG, "RecyclerView initialisé")

            ajouterLivresExemples()
            Log.d(TAG, "Livres exemples ajoutés")

            configurerBoutonAjouter()
            Log.d(TAG, "Bouton ajouter configuré")

            configurerModeSombre()
            Log.d(TAG, "Mode sombre configuré")

            Toast.makeText(this, "App lancée avec succès!", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Log.e(TAG, "ERREUR onCreate: ${e.message}", e)
            Toast.makeText(this, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initialiserVues() {
        try {
            recyclerView = findViewById(R.id.recyclerViewLivres)
            editTitre = findViewById(R.id.editTitre)
            editPrix = findViewById(R.id.editPrix)
            editImageUrl = findViewById(R.id.editImageUrl)
            checkboxDisponible = findViewById(R.id.checkboxDisponibleAjout)
            btnAjouter = findViewById(R.id.btnAjouter)
            switchModeSombre = findViewById(R.id.switchModeSombre)
        } catch (e: Exception) {
            Log.e(TAG, "Erreur initialiserVues: ${e.message}", e)
            throw e
        }
    }

    private fun initialiserRecyclerView() {
        try {
            adapter = AdapterLivres(listeLivres)
            recyclerView.layoutManager = LinearLayoutManager(this)
            recyclerView.adapter = adapter
        } catch (e: Exception) {
            Log.e(TAG, "Erreur initialiserRecyclerView: ${e.message}", e)
            throw e
        }
    }

    private fun ajouterLivresExemples() {
        try {
            listeLivres.addAll(
                listOf(
                    Livre("L'Étranger", 150.0, "https://picsum.photos/200/300", true),
                    Livre("1984", 180.0, "https://picsum.photos/200/301", true),
                    Livre("Le Petit Prince", 120.0, "https://picsum.photos/200/302", false)
                )
            )
            adapter.notifyDataSetChanged()
        } catch (e: Exception) {
            Log.e(TAG, "Erreur ajouterLivresExemples: ${e.message}", e)
        }
    }

    private fun configurerBoutonAjouter() {
        try {
            btnAjouter.setOnClickListener {
                ajouterLivre()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur configurerBoutonAjouter: ${e.message}", e)
        }
    }

    private fun ajouterLivre() {
        try {
            val titre = editTitre.text.toString().trim()
            val prixText = editPrix.text.toString().trim()
            val imageUrl = editImageUrl.text.toString().trim()
            val disponible = checkboxDisponible.isChecked

            // Validation
            if (titre.isEmpty()) {
                editTitre.error = "Le titre ne peut pas être vide"
                return
            }

            if (prixText.isEmpty()) {
                editPrix.error = "Le prix ne peut pas être vide"
                return
            }

            if (imageUrl.isEmpty()) {
                editImageUrl.error = "L'URL ne peut pas être vide"
                return
            }

            if (!Patterns.WEB_URL.matcher(imageUrl).matches()) {
                editImageUrl.error = "URL invalide"
                return
            }

            val prix = prixText.toDoubleOrNull()
            if (prix == null || prix <= 0) {
                editPrix.error = "Prix invalide"
                return
            }

            val nouveauLivre = Livre(titre, prix, imageUrl, disponible)
            adapter.ajouterLivre(nouveauLivre)

            Toast.makeText(this, "Livre ajouté!", Toast.LENGTH_SHORT).show()
            viderFormulaire()
            recyclerView.smoothScrollToPosition(listeLivres.size - 1)

        } catch (e: Exception) {
            Log.e(TAG, "Erreur ajouterLivre: ${e.message}", e)
            Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show()
        }
    }

    private fun viderFormulaire() {
        editTitre.text?.clear()
        editPrix.text?.clear()
        editImageUrl.text?.clear()
        checkboxDisponible.isChecked = true
    }

    private fun chargerEtatModeSombre() {
        val sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE)
        val estModeSombre = sharedPreferences.getBoolean("mode_sombre", false)
        switchModeSombre.isChecked = estModeSombre
    }

    private fun sauvegarderEtatModeSombre(estModeSombre: Boolean) {
        val sharedPreferences = getSharedPreferences("AppSettings", MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("mode_sombre", estModeSombre).apply()
    }

    private fun configurerModeSombre() {
        try {
            switchModeSombre.setOnCheckedChangeListener { _, isChecked ->
                sauvegarderEtatModeSombre(isChecked)

                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur configurerModeSombre: ${e.message}", e)
        }
    }
}