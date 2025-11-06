package com.example.exap2robert

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.RecyclerView

class ClientListActivity : AppCompatActivity() {

    private val clientListViewModel: ClientListViewModel by viewModels()
    private lateinit var clientAdapter: ClientAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_client_list)

        val recyclerView: RecyclerView = findViewById(R.id.rvClients)
        clientAdapter = ClientAdapter(emptyList())
        recyclerView.adapter = clientAdapter

        // Añade una línea divisoria entre items
        recyclerView.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))

        // Observa los cambios en la base de datos y actualiza la UI
        clientListViewModel.allClients.observe(this) { clients ->
            clients?.let { clientAdapter.updateData(it) }
        }
    }
}
    