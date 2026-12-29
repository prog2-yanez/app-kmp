package ar.edu.um.prog2.yanez.turnos.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.time.Instant

// Guarda la sesión cifrada con AES-GCM. La clave vive en el Android Keystore y nunca sale del dispositivo;
// el archivo queda en la carpeta privada de la app, que no entra en las copias de seguridad.
class AlmacenSesionKeystore(context: Context) : AlmacenSesion {

    private val archivo = File(context.filesDir, ARCHIVO)

    override fun cargar(): Sesion? {
        if (!archivo.exists()) return null
        return try {
            val bytes = archivo.readBytes()
            val iv = bytes.copyOfRange(0, LARGO_IV)
            val cifrado = bytes.copyOfRange(LARGO_IV, bytes.size)
            val cipher = Cipher.getInstance(TRANSFORMACION)
            cipher.init(Cipher.DECRYPT_MODE, clave(), GCMParameterSpec(LARGO_TAG_BITS, iv))
            desdeTexto(String(cipher.doFinal(cifrado), Charsets.UTF_8))
        } catch (e: GeneralSecurityException) {
            // La clave cambió o el archivo está dañado: no hay sesión que recuperar
            borrar()
            null
        } catch (e: IllegalArgumentException) {
            borrar()
            null
        }
    }

    override fun guardar(sesion: Sesion) {
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.ENCRYPT_MODE, clave())
        val cifrado = cipher.doFinal(aTexto(sesion).toByteArray(Charsets.UTF_8))
        archivo.writeBytes(cipher.iv + cifrado)
    }

    override fun borrar() {
        archivo.delete()
    }

    private fun clave(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generador.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(LARGO_CLAVE_BITS)
                .build()
        )
        return generador.generateKey()
    }

    // Formato interno: el vencimiento en ISO-8601, un salto de línea y el token
    private fun aTexto(sesion: Sesion): String = "${sesion.venceEn}\n${sesion.token}"

    private fun desdeTexto(texto: String): Sesion {
        val venceEn = Instant.parse(texto.substringBefore('\n'))
        val token = texto.substringAfter('\n')
        require(token.isNotBlank()) { "Sesión guardada sin token" }
        return Sesion(token, venceEn)
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "sesion-turnos"
        const val ARCHIVO = "sesion.bin"
        const val TRANSFORMACION = "AES/GCM/NoPadding"
        const val LARGO_IV = 12
        const val LARGO_TAG_BITS = 128
        const val LARGO_CLAVE_BITS = 256
    }
}
