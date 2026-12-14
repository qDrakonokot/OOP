package ru.nsu.oop.markdown.inline;

/**
 * Подготавливает адрес для сериализации ссылки или изображения.
 */
final class MarkdownDestination {

    private MarkdownDestination() {

    }

    /**
     * Подготавливает адрес для сериализации ссылки или изображения.
     *
     * @param destination однострочный адрес
     * @return адрес с экранированием и угловыми скобками, когда они необходимы
     */
    static String render(String destination) {
        String res = destination.replace("\\", "\\\\");

        res = res.replace("<", "\\<");
        res = res.replace(">", "\\>");
        if (res.contains("\t") || res.contains(" ") || res.contains(")") || res.contains("(")) {
            res = "<" + res + ">";
        }

        return res;
    }
}
