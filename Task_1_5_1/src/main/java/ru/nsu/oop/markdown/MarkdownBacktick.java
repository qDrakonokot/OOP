package ru.nsu.oop.markdown;

import java.util.regex.Pattern;

final class MarkdownBacktick {

    private static final Pattern BACKTICK_RUN = Pattern.compile("`+");

    private MarkdownBacktick() {

    }

    static int longestRun(String text) {
        var matcher = BACKTICK_RUN.matcher(text);
        int maxLength = 0;

        while (matcher.find()) {
            int length = matcher.end() - matcher.start();
            maxLength = Math.max(maxLength, length);
        }

        return maxLength;
    }
}
