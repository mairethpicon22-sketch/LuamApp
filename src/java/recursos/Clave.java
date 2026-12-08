package recursos;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Convierte contraseñas en un "hash" para no guardarlas tal cual en MySQL.
 *
 * Un hash es como una huella: a partir de la contraseña se calcula siempre
 * la misma huella, pero con la huella NO se puede volver a sacar la contraseña.
 * Para verificar un login se calcula la huella de lo que la persona escribió
 * y se compara con la guardada.
 *
 * Usa PBKDF2, que ya viene incluido en Java (no hay que agregar librerías).
 * Lo que se guarda en la columna contraseña se ve así:
 *   pbkdf2$120000$<sal en Base64>$<hash en Base64>     (unos 85 caracteres)
 */
public class Clave {

    private static final String PREFIJO = "pbkdf2";
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 120000;   // más alto = más lento de adivinar por fuerza bruta
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;

    private static final SecureRandom ALEATORIO = new SecureRandom();

    // Convierte la contraseña escrita en el texto que se guarda en MySQL
    public static String hashear(String clave) {
        // La "sal" es un valor aleatorio distinto para cada usuario. Así, dos personas
        // con la misma contraseña quedan con hashes diferentes.
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = calcular(clave, sal, ITERACIONES);

        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIJO + "$" + ITERACIONES + "$" + b64.encodeToString(sal) + "$" + b64.encodeToString(hash);
    }

    // ¿La contraseña escrita corresponde a lo que está guardado?
    public static boolean verificar(String clave, String guardado) {
        if (clave == null || guardado == null) {
            return false;
        }

        // Usuarios viejos: su contraseña todavía está en texto plano.
        // Se comparan directo (UsuarioDAO la convierte a hash en ese mismo login).
        if (!esHash(guardado)) {
            return MessageDigest.isEqual(
                    clave.getBytes(StandardCharsets.UTF_8),
                    guardado.getBytes(StandardCharsets.UTF_8));
        }

        try {
            String[] partes = guardado.split("\\$");   // [pbkdf2, iteraciones, sal, hash]
            int iteraciones = Integer.parseInt(partes[1]);
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] hashGuardado = Base64.getDecoder().decode(partes[3]);

            byte[] hashEscrito = calcular(clave, sal, iteraciones);
            // isEqual compara siempre en el mismo tiempo (no da pistas a un atacante)
            return MessageDigest.isEqual(hashEscrito, hashGuardado);
        } catch (RuntimeException e) {
            System.out.println("Contraseña guardada con formato inválido: " + e.getMessage());
            return false;
        }
    }

    // ¿Lo guardado ya es un hash, o todavía es una contraseña en texto plano?
    public static boolean esHash(String guardado) {
        return guardado != null && guardado.startsWith(PREFIJO + "$") && guardado.split("\\$").length == 4;
    }

    private static byte[] calcular(String clave, byte[] sal, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, iteraciones, BITS_HASH);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("No se pudo calcular el hash de la contraseña", e);
        } finally {
            spec.clearPassword();
        }
    }
}
