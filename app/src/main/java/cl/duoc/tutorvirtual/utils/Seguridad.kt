package cl.duoc.tutorvirtual.utils

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Utilidades para no guardar contraseñas en texto plano.
 *
 * Se guarda una "sal" aleatoria por usuario y el hash SHA-256 de (sal + contraseña).
 * Al iniciar sesión se repite el cálculo y se comparan los hash.
 * Suficiente para un MVP local; en producción se usaría el login del servidor.
 */
object Seguridad {

    private val aleatorio = SecureRandom()

    fun generarSal(): String {
        val bytes = ByteArray(16)
        aleatorio.nextBytes(bytes)
        return bytes.aHexadecimal()
    }

    fun hashContrasena(contrasena: String, sal: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest((sal + contrasena).toByteArray(Charsets.UTF_8)).aHexadecimal()
    }

    fun contrasenaCorrecta(contrasena: String, sal: String, hashGuardado: String): Boolean =
        hashContrasena(contrasena, sal) == hashGuardado

    /** Código para invitar compañeros, por ejemplo ESU-4F7K. Sin letras que se confunden (O/0, I/1). */
    fun generarCodigoInvitacion(): String {
        val alfabeto = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val sufijo = (1..4).map { alfabeto[aleatorio.nextInt(alfabeto.length)] }.joinToString("")
        return "ESU-$sufijo"
    }

    private fun ByteArray.aHexadecimal(): String = joinToString("") { "%02x".format(it) }
}
