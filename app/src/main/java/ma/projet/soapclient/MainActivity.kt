package ma.projet.soapclient

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ma.projet.soapclient.adapter.CompteAdapter
import ma.projet.soapclient.beans.TypeCompte
import ma.projet.soapclient.ws.Service

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnAdd: Button
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var loader: ProgressBar

    private val adapter = CompteAdapter()
    private val service = Service()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        setupListeners()
        loadComptes()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        btnAdd = findViewById(R.id.fabAdd)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        loader = findViewById(R.id.progressBar)
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // 🔴 suppression
        adapter.onDeleteClick = { compte ->
            MaterialAlertDialogBuilder(this)
                .setTitle("Supprimer le compte")
                .setMessage("Voulez-vous vraiment supprimer ce compte ?")
                .setPositiveButton("Supprimer") { _, _ ->
                    deleteCompte(compte.id!!)
                }
                .setNegativeButton("Annuler", null)
                .show()
        }
    }

    private fun setupListeners() {

        // ➕ Ajout
        btnAdd.setOnClickListener { showAddCompteDialog() }

        // 🔄 Pull-to-refresh
        swipeRefresh.setOnRefreshListener {
            loadComptes()
        }
    }

    /**
     * 📌 Suppression d’un compte
     */
    private fun deleteCompte(id: Long) {
        lifecycleScope.launch(Dispatchers.IO) {
            val success = service.deleteCompte(id)
            withContext(Dispatchers.Main) {
                if (success) {
                    Toast.makeText(this@MainActivity, "Compte supprimé", Toast.LENGTH_SHORT).show()
                    loadComptes()
                } else {
                    Toast.makeText(this@MainActivity, "Suppression échouée", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * ➕ Popup Ajouter compte
     */
    private fun showAddCompteDialog() {

        val dialogView = layoutInflater.inflate(R.layout.popup, null)

        val etSolde = dialogView.findViewById<TextInputEditText>(R.id.etSolde)
        val radioCourant = dialogView.findViewById<RadioButton>(R.id.radioCourant)

        MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setTitle("Nouveau compte")
            .setPositiveButton("Ajouter") { _, _ ->

                val soldeText = etSolde.text?.toString()

                // 🔹 validation
                if (soldeText.isNullOrEmpty()) {
                    Toast.makeText(this, "Veuillez saisir un solde", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val solde = soldeText.toDouble()
                val type = if (radioCourant.isChecked) TypeCompte.COURANT else TypeCompte.EPARGNE

                lifecycleScope.launch(Dispatchers.IO) {
                    val success = service.createCompte(solde, type)

                    withContext(Dispatchers.Main) {
                        if (success) {
                            Toast.makeText(this@MainActivity, "Compte ajouté", Toast.LENGTH_SHORT).show()
                            loadComptes()
                        } else {
                            Toast.makeText(this@MainActivity, "Erreur d'ajout", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    /**
     * 🔄 Chargement des comptes
     */
    private fun loadComptes() {

        loader.visibility = View.VISIBLE

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val comptes = service.getComptes()

                withContext(Dispatchers.Main) {
                    loader.visibility = View.GONE
                    swipeRefresh.isRefreshing = false

                    if (comptes.isEmpty()) {
                        Toast.makeText(this@MainActivity, "Aucun compte trouvé", Toast.LENGTH_SHORT).show()
                    }

                    adapter.updateComptes(comptes)
                }

            } catch (e: Exception) {

                withContext(Dispatchers.Main) {
                    loader.visibility = View.GONE
                    swipeRefresh.isRefreshing = false
                    Toast.makeText(this@MainActivity, "Erreur réseau", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
