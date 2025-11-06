package com.example.exap2robert

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.exap2robert.db.Cliente

class ClientAdapter(private var clientes: List<Cliente>) : RecyclerView.Adapter<ClientAdapter.ClientViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClientViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_client, parent, false)
        return ClientViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClientViewHolder, position: Int) {
        holder.bind(clientes[position])
    }

    override fun getItemCount() = clientes.size

    fun updateData(newClientes: List<Cliente>) {
        this.clientes = newClientes
        notifyDataSetChanged()
    }

    class ClientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.tvClientName)
        private val ciTextView: TextView = itemView.findViewById(R.id.tvClientCI)
        private val detailsTextView: TextView = itemView.findViewById(R.id.tvClientDetails)

        fun bind(cliente: Cliente) {
            nameTextView.text = cliente.nombreCompleto
            ciTextView.text = "CI: ${cliente.ci}"
            detailsTextView.text = "Dirección: ${cliente.direccion} | Tel: ${cliente.telefono}"
        }
    }
}
    