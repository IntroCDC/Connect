package br.com.introcdc.connect;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class StringObfuscator {

    private static final byte[] K = {0x4C, 0x1A, 0x7E, 0x33, 0x5F, 0x28, 0x6D, 0x11};

    public static String d(String encoded) {
        byte[] data = Base64.getDecoder().decode(encoded);
        byte[] result = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = (byte) (data[i] ^ K[i % K.length]);
        }
        return new String(result, StandardCharsets.UTF_8);
    }

    public static String e(String plain) {
        byte[] data = plain.getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = (byte) (data[i] ^ K[i % K.length]);
        }
        return Base64.getEncoder().encodeToString(result);
    }

}
