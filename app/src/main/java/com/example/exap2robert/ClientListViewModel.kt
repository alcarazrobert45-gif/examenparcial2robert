package com.example.exap2robert

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.exap2robert.db.AppDatabase
import com.example.exap2robert.db.Cliente

class ClientListViewModel(application: Application) : AndroidViewModel(application) {
    private val clienteDao = AppDatabase.getDatabase(application).clienteDao()

    // El Flow de Room se convierte en LiveData para que la UI lo observe
    val allClients: LiveData<List<Cliente>> = clienteDao.getAll().asLiveData()
}
    