package ru.nsu.oop.markdown;

import java.util.Objects;

public class Text extends Element {

    private final String value;

    public Text(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Передан null, вместо валидного текста.");
        }

        this.value = value;
    }

    @Override
    public String toMarkdown() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Text text = (Text) o;
        return Objects.equals(value, text.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    public static class Bold extends Text {

        public Bold(String value) {
            super(value);
        }

        @Override
        public String toMarkdown() {
            return "**" + super.toMarkdown() + "**";
        }

    }
}
