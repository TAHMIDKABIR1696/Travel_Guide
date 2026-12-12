package com.example.traveler;

import java.text.Normalizer;
import java.util.Locale;

/** Makes texts comparable: lower case, no accents ("Café" = "cafe"), single spaces. */
public class TextNormalizer {

    public static String normalize(String text) {
        if (text == null) return "";
        String result = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")   // removes accents on Latin letters only
                .replace('\u2019', '\'')                                 // curly apostrophe -> straight
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .trim();
        return result;
    }
}