package com.ares.shop.util;

import java.text.Normalizer;

public final class TextNormalizer {
    private TextNormalizer() {}

    public static String norm(String value) {
        if (value == null) return "";
        return Normalizer.normalize(value.toLowerCase(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .replace('đ', 'd')
            .replaceAll("[^a-z0-9:/ ]", " ")
            .replaceAll("\\s+", " ")
            .trim();
    }
}
