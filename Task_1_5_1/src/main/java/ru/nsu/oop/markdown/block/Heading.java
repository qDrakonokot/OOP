package ru.nsu.oop.markdown.block;

import java.util.Objects;
import ru.nsu.oop.markdown.Element;
import ru.nsu.oop.markdown.inline.InlineElement;

/**
 * Заголовок Markdown заданного уровня.
 */
public final class Heading extends Element {

    private static final int MIN_HEADING = 1;
    private static final int MAX_HEADING = 6;
    private final int headingLevel;
    private final InlineElement content;

    /**
     * Создаёт элемент с указанным содержимым.
     *
     * @param headingLevel уровень от 1 до 6 включительно
     * @param content      строчное содержимое
     * @throws IllegalArgumentException если уровень вне диапазона или содержимое отсутствует
     */
    public Heading(int headingLevel, InlineElement content) {
        if (headingLevel < MIN_HEADING || headingLevel > MAX_HEADING || content == null) {
            throw new IllegalArgumentException(
                "Переданы невалидные аргументы в конструктор заголовка.");
        }

        this.content = content;
        this.headingLevel = headingLevel;
    }

    @Override
    public String toMarkdown() {
        return "#".repeat(headingLevel) + " " + content.toMarkdown();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Heading heading = (Heading) o;
        return headingLevel == heading.headingLevel && Objects.equals(content,
            heading.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(headingLevel, content);
    }
}
