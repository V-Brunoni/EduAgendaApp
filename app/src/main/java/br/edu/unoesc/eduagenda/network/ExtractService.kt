package br.edu.unoesc.eduagenda.network

import br.edu.unoesc.eduagenda.model.AvaliacaoRaw
import okhttp3.MultipartBody
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ExtractService {
    @Multipart
    @Headers("Accept: application/json")
    @POST("api/upload")
    suspend fun uploadPlano(
        @Part arquivo: MultipartBody.Part
    ): retrofit2.Response<List<AvaliacaoRaw>>
}
