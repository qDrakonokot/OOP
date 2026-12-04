package ru.nsu.oop.markdown;

import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

public final class MarkdownList extends Element {

    private final Kind kind;
    private final List<ListItem> elements;

    public enum Kind {
        ORDERED,
        UNORDERED
    }

    public MarkdownList(Kind kind, List<? extends InlineElement> elements) {
        if (kind == null || elements == null) {
            throw new IllegalArgumentException("Переданы невалидные аргументы в конструктор списка");
        }

        this.kind = kind;
        this.elements = elements.stream()
            .<ListItem>map(PlainItem::new)
            .toList();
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

    private interface ListItem {
        String toMarkdown();
    }

    private record PlainItem(InlineElement content) implements ListItem {
        private PlainItem {
            if (content == null) {
                throw new IllegalArgumentException("Содержимое пункта не может быть null");
            }
        }

        @Override
        public String toMarkdown() {
            return content.toMarkdown();
        }
    }

    private record TaskItem(InlineElement content, boolean completed) implements ListItem {
        private TaskItem {
            if (content == null) {
                throw new IllegalArgumentException("Содержимое задачи не может быть null");
            }
        }

        @Override
        public String toMarkdown() {
            return (completed ? "[x] " : "[ ] ") + content.toMarkdown();
        }
    }
}
