package ru.nsu.oop.markdown;

import java.util.List;
import java.util.Objects;

public final class MarkdownList extends Element {

    private final Kind kind;
    private final List<? extends InlineElement> elements;

    public enum Kind {
        ORDERED,
        UNORDERED
    }

    public MarkdownList(Kind kind, List<? extends InlineElement> elements) {
        if (kind == null || elements == null) {
            throw new IllegalArgumentException("Переданы невалидные аргументы в конструктор списка");
        }

        this.kind = kind;
        this.elements = List.copyOf(elements);
    }

    @Override
    public String toMarkdown() {
        StringBuilder res = new StringBuilder(elements.size());

        if (kind == Kind.ORDERED) {
            buildOrdered(res);
        } else if (kind == Kind.UNORDERED) {
            buildUnordered(res);
        }

        return res.toString();
    }

    private void buildUnordered(StringBuilder res) {
        for (int i = 0; i < elements.size() - 1; ++i) {
            res.append("- ").append(elements.get(i).toMarkdown()).append("\n");
        }
        res.append("- ").append(elements.get(elements.size() - 1).toMarkdown());
    }

    private void buildOrdered(StringBuilder res) {
        for (int i = 0; i < elements.size() - 1; ++i) {
            res.append(i+1).append(". ").append(elements.get(i).toMarkdown()).append("\n");
        }
        res.append(elements.size()).append(". ").append(elements.get(elements.size() - 1).toMarkdown());
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MarkdownList that = (MarkdownList) o;
        return kind == that.kind && Objects.equals(elements, that.elements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, elements);
    }
}
