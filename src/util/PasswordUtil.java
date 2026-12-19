package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash password memakai PBKDF2-HMAC-SHA256 dengan salt acak.
 * Format tersimpan: pbkdf2$iterasi$salt$hash (Base64).
 */
public final class PasswordUtil {

    private static final int ITERASI = 65_536;
    private static final int PANJANG_KUNCI = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String KARAKTER = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private PasswordUtil() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password.toCharArray(), salt, ITERASI);
        Base64.Encoder b64 = Base64.getEncoder();
        return "pbkdf2$" + ITERASI + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(hash);
    }

    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        String[] bagian = stored.split("\\$");
        if (bagian.length != 4 || !bagian[0].equals("pbkdf2")) {
            return false;
        }
        int iterasi = Integer.parseInt(bagian[1]);
        byte[] salt = Base64.getDecoder().decode(bagian[2]);
        byte[] expected = Base64.getDecoder().decode(bagian[3]);
        byte[] actual = pbkdf2(password.toCharArray(), salt, iterasi);
        return MessageDigest.isEqual(expected, actual);
    }

    /** Membuat password acak, dipakai saat admin melakukan reset password. */
    public static String generate(int panjang) {
        StringBuilder sb = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            sb.append(KARAKTER.charAt(RANDOM.nextInt(KARAKTER.length())));
        }
        return sb.toString();
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterasi) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterasi, PANJANG_KUNCI);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Algoritma hash tidak tersedia", e);
        }
    }

    /** Utilitas kecil untuk membuat hash saat menyiapkan data awal (seed). */
    public static void main(String[] args) {
        for (String p : args) {
            System.out.println(p + " -> " + hash(p));
        }
    }
}
