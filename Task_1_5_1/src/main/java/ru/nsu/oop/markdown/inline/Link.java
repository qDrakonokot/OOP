package ru.nsu.oop.markdown.inline;

import java.util.Objects;

/**
 * Строчная ссылка с форматируемой подписью и адресом назначения.
 */
public final class Link extends InlineElement {

    private final InlineElement label;
    private final String destination;

    /**
     * Создаёт элемент с указанным содержимым.
     *
     * @param label       подпись ссылки
     * @param destination однострочный адрес, в том числе относительный
     * @throws IllegalArgumentException если подпись или адрес отсутствуют либо адрес содержит
     *                                  перенос
     */
    public Link(InlineElement label, String destination) {
        if (!isSingleLine(destination) || label == null) {
            throw new IllegalArgumentException("Некорректные аргументы в конструкторе ссылки.");
        }

        this.destination = destination;
        this.label = label;
    }

    @Override
    public String toMarkdown() {
        return "[" + label.toMarkdown() + "]" + "(" + MarkdownDestination.render(destination) + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Link link = (Link) o;
        return Objects.equals(label, link.label) && Objects.equals(destination,
            link.destination);
    }

    @Override
    public int hashCode() {
        return Objects.hash(label, destination);
    }

}
