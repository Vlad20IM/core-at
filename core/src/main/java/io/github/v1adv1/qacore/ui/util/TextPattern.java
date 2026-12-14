package io.github.v1adv1.qacore.ui.util;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Формирует регулярные выражения для поиска элементов по тексту.
 * Учитывает регистр и нормализует пробельные символы.
 */
public final class TextPattern {

    private static final String SPECIAL_CHARACTERS =
            "\\^$.*+?()[]{}|";

    private TextPattern() {
    }

    /** Формирует шаблон полного совпадения текста */
    public static Pattern exact(String text) {
        return Pattern.compile(
                "^\\s*" + normalize(text) + "\\s*$"
        );
    }

    /** Формирует шаблон частичного совпадения текста */
    public static Pattern contains(String text) {
        return Pattern.compile(normalize(text));
    }

    /**
     * Нормализует пробелы и экранирует специальные символы.
     */
    private static String normalize(String text) {
        Objects.requireNonNull(text, "Текст поиска не задан");

        String normalized = text
                .replaceAll("[\\s\\p{Z}\\uFEFF]+", " ")
                .strip();

        StringBuilder result = new StringBuilder();

        for (char character : normalized.toCharArray()) {
            if (character == ' ') {
                result.append("\\s+");
            } else {
                if (SPECIAL_CHARACTERS.indexOf(character) >= 0) {
                    result.append('\\');
                }

                result.append(character);
            }
        }

        return result.toString();
    }
}