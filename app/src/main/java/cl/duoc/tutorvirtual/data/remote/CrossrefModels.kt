package cl.duoc.tutorvirtual.data.remote

import com.google.gson.annotations.SerializedName

data class CrossrefRespuesta(val message: CrossrefTrabajo)

data class CrossrefTrabajo(
    val title: List<String>?,
    val author: List<CrossrefAutor>?,
    val issued: CrossrefFecha?,
    @SerializedName("container-title") val revista: List<String>?,
    val volume: String?,
    val issue: String?,
    val page: String?,
    @SerializedName("DOI") val doi: String?
)

data class CrossrefAutor(val given: String?, val family: String?)

data class CrossrefFecha(@SerializedName("date-parts") val partes: List<List<Int>>?)
