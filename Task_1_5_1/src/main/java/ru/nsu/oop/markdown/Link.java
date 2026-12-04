package ru.nsu.oop.markdown;

import java.util.Objects;

public class Link extends InlineElement {

    private final InlineElement label;
    private final String destination;

    public Link(InlineElement label, String destination) {
        if (!isSingleLine(destination) || label == null) {
            throw new IllegalArgumentException("Некорректные аргументы в конструкторе ссылки.");
        }

        this.destination = destination;
        this.label = label;
    }

    @Override
    public String toMarkdown() {
        return "[" + label.toMarkdown() + "]" + "(" + renderDestination() + ")";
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

    private String renderDestination() {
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
