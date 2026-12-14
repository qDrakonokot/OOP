package ru.nsu.oop.markdown.inline;

/**
 * Экранирует обратную косую черту и квадратные скобки в пользовательском тексте.
 */
final class MarkdownPunctuation {


    private MarkdownPunctuation() {

    }

    /**
     * Экранирует обратную косую черту и квадратные скобки в пользовательском тексте.
     *
     * @param text исходный текст
     * @return текст с экранированными обратными косыми чертами и квадратными скобками
     */
    static String escapeBrackets(String text) {
        String res = text.replace("\\", "\\\\");

        res = res.replace("[", "\\[");
        res = res.replace("]", "\\]");

        return res;
    }

}
