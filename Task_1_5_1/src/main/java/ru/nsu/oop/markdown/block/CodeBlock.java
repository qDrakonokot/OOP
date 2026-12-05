package ru.nsu.oop.markdown.block;

import java.util.Objects;
import ru.nsu.oop.markdown.Element;
import ru.nsu.oop.markdown.utils.MarkdownBacktick;

/**
 * Блок исходного кода с необязательным указанием языка. Границы блока содержат минимум три обратные
 * кавычки и длиннее любой их серии в исходном коде.
 */
public final class CodeBlock extends Element {

    private final String code;
    private final String language;

    /**
     * Создаёт блок без указания языка.
     *
     * @param code исходный код с сохранением отступов и переносов
     * @throws IllegalArgumentException если код равен {@code null}
     */
    public CodeBlock(String code) {
        this(code, "");
    }

    /**
     * Создаёт блок с указанием языка.
     *
     * @param code     исходный код
     * @param language язык в открывающей строке блока; пустая строка скрывает обозначение языка
     * @throws IllegalArgumentException если аргумент равен {@code null} либо язык содержит CR, LF
     *                                  или обратную кавычку
     */
    public CodeBlock(String code, String language) {
        if (code == null || language == null
            || language.contains("\n") || language.contains("\r") || language.contains("`")) {
            throw new IllegalArgumentException("Переданы невалидные аргументы в "
                + "конструктор блока кода.");
        }

        this.code = code;
        this.language = language;
    }

    @Override
    public String toMarkdown() {
        String delimiter = getDelimiter();
        String renderedCode = ensureTrailingNewline();

        return delimiter + language + "\n" + renderedCode + delimiter;
    }

    private String ensureTrailingNewline() {
        return code.isEmpty() || code.endsWith("\n") || code.endsWith("\r") ? code : code + "\n";
    }

    private String getDelimiter() {
        return "`".repeat(Math.max(3, MarkdownBacktick.longestRun(code) + 1));
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CodeBlock codeBlock = (CodeBlock) o;
        return Objects.equals(code, codeBlock.code) && Objects.equals(language,
            codeBlock.language);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, language);
    }
}
