package cl.duoc.tutorvirtual.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface CrossrefService {

    @GET("works/{doi}")
    suspend fun buscarPorDoi(@Path(value = "doi", encoded = true) doi: String): CrossrefRespuesta
}
