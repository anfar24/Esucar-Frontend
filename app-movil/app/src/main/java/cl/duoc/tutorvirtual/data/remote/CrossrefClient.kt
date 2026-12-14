package cl.duoc.tutorvirtual.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object CrossrefClient {

    private const val URL_BASE = "https://api.crossref.org/"

    val api: CrossrefService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CrossrefService::class.java)
    }
}
