// Archivo: network/ApiService.kt
package com.example.exap2robert.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {

    @Multipart
    @POST(".") // Usamos "." porque la URL base ya incluye el path completo de webhook.site
    suspend fun sendClientData(
        @Part("jsonData") jsonData: RequestBody,
        @Part photo1: MultipartBody.Part,
        @Part photo2: MultipartBody.Part,
        @Part photo3: MultipartBody.Part
    ): Response<Unit> // No esperamos una respuesta con cuerpo, solo el éxito de la petición.
}
