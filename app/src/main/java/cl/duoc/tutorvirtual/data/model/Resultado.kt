package cl.duoc.tutorvirtual.data.model

/**
 * Respuesta de una operación del repositorio: sale bien con un valor
 * o sale mal con un mensaje listo para mostrar al usuario.
 */
sealed class Resultado<out T> {
    data class Exito<T>(val valor: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}
