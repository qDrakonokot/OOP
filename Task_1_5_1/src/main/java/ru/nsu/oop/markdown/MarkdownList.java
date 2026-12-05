package ru.nsu.oop.markdown;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

public final class MarkdownList extends Element {

    private final Kind kind;
    private final List<ListItem> elements;

    public MarkdownList(Kind kind, List<? extends ListItem> elements) {
        if (kind == null || elements == null) {
            throw new IllegalArgumentException(
                "Переданы невалидные аргументы в конструктор списка");
        }
        for (ListItem item : elements) {
            if (item == null) {
                throw new IllegalArgumentException("Пункт списка не может быть null");
            }
        }

        this.kind = kind;
        this.elements = List.copyOf(elements);
    }

    @Override
    public String toMarkdown() {
        StringJoiner res = new StringJoiner("\n");

        for (int i = 0; i < elements.size(); ++i) {
            res.add(marker(i) + elements.get(i).toMarkdown());
        }

        return res.toString();
    }

    private String marker(int index) {
        return switch (kind) {
            case ORDERED -> (index + 1) + ". ";
            case UNORDERED -> "- ";
        };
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

    public Builder toBuilder() {
        Builder builder = new Builder(kind);
        builder.elements.addAll(elements);
        return builder;
    }


    public enum Kind {
        ORDERED,
        UNORDERED
    }


    public record TaskItem(InlineElement content, boolean completed) implements ListItem {

        public TaskItem {
            if (content == null) {
                throw new IllegalArgumentException("Содержимое задачи не может быть null");
            }
        }

        @Override
        public String toMarkdown() {
            return (completed ? "[x] " : "[ ] ") + content.toMarkdown();
        }
    }


    public static final class Builder {

        private final Kind kind;
        private final List<ListItem> elements;

        public Builder(Kind kind) {
            if (kind == null) {
                throw new IllegalArgumentException("Невалидный тип списка");
            }

            this.kind = kind;
            this.elements = new ArrayList<>();
        }

        public Builder add(ListItem content) {
            if (content == null) {
                throw new IllegalArgumentException("Невалидный элемент в билдере списка");
            }

            elements.add(content);
            return this;
        }

        public Builder removeAt(int index) {
            if (index < 0 || index >= elements.size()) {
                throw new IllegalArgumentException("Индекс выходит за рамки билдера списка");
            }

            elements.remove(index);
            return this;
        }

        public MarkdownList build() {
            return new MarkdownList(kind, elements);
        }

    }
}
