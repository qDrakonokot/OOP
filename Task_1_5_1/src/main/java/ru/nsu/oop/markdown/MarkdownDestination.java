package ru.nsu.oop.markdown;

final class MarkdownDestination {

    static String render(String destination) {
        String res = destination;

        res = res.replace("\\", "\\\\");
        res = res.replace("<", "\\<");
        res = res.replace(">", "\\>");
        if (res.contains("\t") || res.contains(" ") || res.contains(")") || res.contains("(")) {
            res = "<" + res + ">";
        }

        return res;
    }
}
