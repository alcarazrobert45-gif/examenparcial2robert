// Archivo: app/src/main/java/com/example/exap2robert/MainActivity.kt
// (Copia y pega este bloque completo)
package com.example.exap2robert

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.exap2robert.databinding.ActivityMainBinding
// ---- NUEVAS IMPORTACIONES PARA LA BASE DE DATOS ----
import com.example.exap2robert.db.AppDatabase
import com.example.exap2robert.db.Cliente
// --------------------------------------------------
import com.example.exap2robert.network.RetrofitClient
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.gson.Gson
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val photoUris = mutableMapOf<Int, Uri>()
    private var currentPhotoImageView: ImageView? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // ---- PROPIEDAD PARA ACCEDER A LA BASE DE DATOS ----
    private val clienteDao by lazy {
        AppDatabase.getDatabase(applicationContext).clienteDao()
    }
    // ---------------------------------------------------

    // (El resto de tus launchers permanecen igual...)
    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                currentPhotoImageView?.let { openCamera(it) }
            } else {
                Toast.makeText(this, "El permiso de cámara es necesario para tomar fotos", Toast.LENGTH_LONG).show()
            }
        }

    private val requestLocationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            when {
                permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) ||
                        permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                    getLastKnownLocation()
                }
                else -> {
                    Toast.makeText(this, "El permiso de ubicación es necesario para esta función.", Toast.LENGTH_LONG).show()
                }
            }
        }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            currentPhotoImageView?.let { imageView ->
                photoUris[imageView.id]?.let { uri ->
                    imageView.setImageURI(uri)
                    Log.d("MainActivity", "Foto capturada y guardada en: $uri")
                }
            }
        } else {
            Log.d("MainActivity", "Captura de foto cancelada.")
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        setupListeners()
    }

    private fun setupListeners() {
        binding.ivFoto1.setOnClickListener { checkPermissionAndOpenCamera(it as ImageView) }
        binding.ivFoto2.setOnClickListener { checkPermissionAndOpenCamera(it as ImageView) }
        binding.ivFoto3.setOnClickListener { checkPermissionAndOpenCamera(it as ImageView) }
        binding.btnEnviar.setOnClickListener { collectAndSendData() }
        binding.btnVerUbicacion.setOnClickListener {
            checkLocationPermissionAndGetLocation()
        }
        binding.btnVerClientes.setOnClickListener {
            val intent = Intent(this, ClientListActivity::class.java)
            startActivity(intent)
        }
    }

    // --- MODIFICACIÓN EN `collectAndSendData` ---
    private fun collectAndSendData() {
        val ci = binding.etCI.text.toString()
        val nombre = binding.etNombre.text.toString()
        val direccion = binding.etDireccion.text.toString()
        val telefono = binding.etTelefono.text.toString()

        if (ci.isBlank() || nombre.isBlank() || photoUris.size < 3) {
            Toast.makeText(this, "Por favor, complete todos los campos y tome las 3 fotos.", Toast.LENGTH_LONG).show()
            return
        }

        // 1. Creamos el objeto Cliente para la base de datos
        val nuevoCliente = Cliente(
            ci = ci,
            nombreCompleto = nombre,
            direccion = direccion,
            telefono = telefono
        )

        // Preparamos los datos para enviar a la red (como antes)
        val clientDataMap = mapOf("ci" to ci, "nombreCompleto" to nombre, "direccion" to direccion, "telefono" to telefono)
        val jsonData = Gson().toJson(clientDataMap)
        val jsonRequestBody = jsonData.toRequestBody("application/json".toMediaTypeOrNull())

        val photoPart1 = createPartFromUri(photoUris[binding.ivFoto1.id]!!, "fotoCasa1")
        val photoPart2 = createPartFromUri(photoUris[binding.ivFoto2.id]!!, "fotoCasa2")
        val photoPart3 = createPartFromUri(photoUris[binding.ivFoto3.id]!!, "fotoCasa3")

        if (photoPart1 == null || photoPart2 == null || photoPart3 == null) {
            Toast.makeText(this, "Error al procesar una de las imágenes", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Usamos una corrutina para realizar ambas operaciones: guardar en BD y enviar a la red
        lifecycleScope.launch {
            try {
                // ----> ¡AQUÍ ESTÁ LA NUEVA LÍNEA! <----
                // Primero, guardamos en la base de datos local
                clienteDao.insert(nuevoCliente)
                Log.d("MainActivity", "Cliente guardado en la base de datos local.")

                // Después, enviamos a la red (como antes)
                Toast.makeText(this@MainActivity, "Guardado localmente. Enviando a la red...", Toast.LENGTH_SHORT).show()
                val response = RetrofitClient.instance.sendClientData(jsonRequestBody, photoPart1, photoPart2, photoPart3)
                if (response.isSuccessful) {
                    Toast.makeText(this@MainActivity, "¡Datos enviados con éxito!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@MainActivity, "Error en el envío: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Fallo en la operación: ${e.message}", Toast.LENGTH_LONG).show()
                Log.e("MainActivity", "Excepción al guardar o enviar datos", e)
            }
        }
    }

    // (El resto de tus funciones permanecen exactamente igual)
    // ... checkPermissionAndOpenCamera, openCamera, createImageFile, createPartFromUri ...
    // ... checkLocationPermissionAndGetLocation, getLastKnownLocation, openMap ...

    private fun checkPermissionAndOpenCamera(imageView: ImageView) {
        currentPhotoImageView = imageView
        requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun openCamera(imageView: ImageView) {
        val photoFile: File? = try {
            createImageFile()
        } catch (ex: Exception) {
            Log.e("MainActivity", "Error creando el archivo de imagen", ex)
            Toast.makeText(this, "Error al preparar la cámara", Toast.LENGTH_SHORT).show()
            null
        }

        photoFile?.also {
            val photoURI: Uri = FileProvider.getUriForFile(
                this,
                "com.example.exap2robert.fileprovider",
                it
            )
            photoUris[imageView.id] = photoURI
            takePictureLauncher.launch(photoURI)
        }
    }

    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = getExternalFilesDir(null)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    private fun createPartFromUri(uri: Uri, partName: String): MultipartBody.Part? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(cacheDir, "temp_$partName.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            MultipartBody.Part.createFormData(partName, file.name, requestFile)
        } catch (e: Exception) {
            Log.e("MainActivity", "Error creando MultipartBody.Part desde URI", e)
            null
        }
    }

    private fun checkLocationPermissionAndGetLocation() {
        requestLocationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    @SuppressLint("MissingPermission")
    private fun getLastKnownLocation() {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    val latitud = location.latitude
                    val longitud = location.longitude
                    Toast.makeText(this, "Ubicación obtenida: $latitud, $longitud", Toast.LENGTH_SHORT).show()
                    openMap(latitud, longitud)
                } else {
                    Toast.makeText(this, "No se pudo obtener la ubicación. Asegúrate de tener el GPS activado.", Toast.LENGTH_LONG).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al obtener la ubicación: ${e.message}", Toast.LENGTH_LONG).show()
                Log.e("MainActivity", "Error en FusedLocationProviderClient", e)
            }
    }

    private fun openMap(latitude: Double, longitude: Double) {
        val gmmIntentUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(Mi Ubicación Actual)")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps")

        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            val genericMapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:$latitude,$longitude"))
            if (genericMapIntent.resolveActivity(packageManager) != null) {
                startActivity(genericMapIntent)
            } else {
                Toast.makeText(this, "No se encontró una aplicación de mapas para abrir.", Toast.LENGTH_LONG).show()
            }
        }
    }
}

