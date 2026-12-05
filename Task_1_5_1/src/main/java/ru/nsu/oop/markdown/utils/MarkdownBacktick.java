package ru.nsu.oop.markdown.utils;

import java.util.regex.Pattern;

/**
 * Находит серии обратных кавычек для выбора ограничителей кода.
 */
public final class MarkdownBacktick {

    private static final Pattern BACKTICK_RUN = Pattern.compile("`+");

    private MarkdownBacktick() {

    }

    /**
     * Находит серии обратных кавычек для выбора ограничителей кода.
     *
     * @param text исходный текст
     * @return длина максимальной непрерывной серии обратных кавычек или ноль, если их нет
     */
    public static int longestRun(String text) {
        var matcher = BACKTICK_RUN.matcher(text);
        int maxLength = 0;

        while (matcher.find()) {
            int length = matcher.end() - matcher.start();
            maxLength = Math.max(maxLength, length);
        }

        return maxLength;
    }
}
