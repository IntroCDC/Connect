package br.com.introcdc.connect;
/*
 * Written by IntroCDC, Bruno Coêlho at 01/12/2026 - 00:00
 */

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

public class CryptoUtil {

    private static final String SHARED_SECRET = StringObfuscator.d("DyoQXWxLGTweLioeDBsOZD4rCkpyY15oYShOAWk=");
    private static final String SALT = StringObfuscator.d("D3UQXTpLGUMNTlNgPkQZMA==");
    private static final String _P = StringObfuscator.d("CVQ9CQ==");
    private static final String _C = StringObfuscator.d("DV8tHBxqLj4cUT1gangMdShzEFQ=");
    private static final String _K = StringObfuscator.d("HFg1dxkaOng4cjZePks+WQ0oSwU=");
    private static final String _A = StringObfuscator.d("DV8t");
    private static SecretKey cachedKey = null;
    public static boolean ENCRYPTION_ENABLED = true;

    private static SecretKey getKey() throws Exception {
        if (cachedKey != null) return cachedKey;
        KeySpec spec = new PBEKeySpec(SHARED_SECRET.toCharArray(),
                SALT.getBytes(StandardCharsets.UTF_8), 10000, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(_K);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        cachedKey = new SecretKeySpec(keyBytes, _A);
        return cachedKey;
    }

    public static String encrypt(String plaintext) {
        if (!ENCRYPTION_ENABLED || plaintext == null || plaintext.isEmpty()) return plaintext;
        try {
            SecureRandom sr = new SecureRandom();
            byte[] iv = new byte[16];
            sr.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(_C);
            cipher.init(Cipher.ENCRYPT_MODE, getKey(), new IvParameterSpec(iv));
            byte[] encrypted = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);
            return _P + Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            return plaintext;
        }
    }

    public static String decrypt(String ciphertext) {
        if (!ENCRYPTION_ENABLED || ciphertext == null || !ciphertext.startsWith(_P)) return ciphertext;
        try {
            byte[] combined = Base64.getDecoder().decode(ciphertext.substring(_P.length()));
            byte[] iv = new byte[16];
            byte[] encrypted = new byte[combined.length - 16];
            System.arraycopy(combined, 0, iv, 0, 16);
            System.arraycopy(combined, 16, encrypted, 0, encrypted.length);
            Cipher cipher = Cipher.getInstance(_C);
            cipher.init(Cipher.DECRYPT_MODE, getKey(), new IvParameterSpec(iv));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return ciphertext;
        }
    }
}
