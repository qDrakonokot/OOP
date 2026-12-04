package ru.nsu.oop.markdown;

import java.util.Objects;

public final class Heading extends Element {

    private final int headingLevel;
    private final InlineElement content;

    public Heading(int headingLevel, InlineElement content) {
        if (headingLevel < 1 || headingLevel > 6 || content == null) {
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
