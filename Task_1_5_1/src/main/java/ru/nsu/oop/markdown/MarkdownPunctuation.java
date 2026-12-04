package ru.nsu.oop.markdown;

final class MarkdownPunctuation {

    private MarkdownPunctuation() {

    }

    static String escapeBrackets(String text) {
        String res = text.replace("\\", "\\\\");

        res = res.replace("[", "\\[");
        res = res.replace("]", "\\]");

        return res;
    }

}
