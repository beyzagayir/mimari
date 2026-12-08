package com.kutuphane.util;

public final class TextUtil {
    private TextUtil() { }

    /** Türkçe karakterlere duyarsız, küçük harfe çevrilmiş metin üretir (arama için). */
    public static String fold(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case 'İ': case 'I': case 'ı': sb.append('i'); break;
                case 'Ç': case 'ç': sb.append('c'); break;
                case 'Ğ': case 'ğ': sb.append('g'); break;
                case 'Ö': case 'ö': sb.append('o'); break;
                case 'Ş': case 'ş': sb.append('s'); break;
                case 'Ü': case 'ü': sb.append('u'); break;
                default: sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
