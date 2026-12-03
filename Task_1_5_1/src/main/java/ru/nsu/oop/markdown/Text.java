package ru.nsu.oop.markdown;

import java.util.Objects;

public final class Text extends InlineElement {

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
        if (o == null || getClass() != o.getClass()) return false;
        Text text = (Text) o;
        return Objects.equals(value, text.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    public static final class Bold extends FormattedText {

        public Bold(String value) {
            this(new Text(value));
        }

        public Bold(InlineElement content) {
            super(content);
        }

        @Override
        protected String marker() {
            return "**";
        }
    }

    public static final class Italic extends InlineElement {
        private final InlineElement content;

        public Italic(String value) {
            this(new Text(value));
        }

        public Italic(InlineElement content) {
            if (content == null) {
                throw new IllegalArgumentException("Передан null вместо корректного строчного " +
                        "элемента");
            }

            this.content = content;
        }

        @Override
        public String toMarkdown() {
            return "_" + content.toMarkdown() + "_";
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Italic italic = (Italic) o;
            return Objects.equals(content, italic.content);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(content);
        }
    }

    public static final class Strikethrough extends InlineElement {
        private final InlineElement content;

        public Strikethrough(String value) {
            this(new Text(value));
        }

        public Strikethrough(InlineElement content) {
            if (content == null) {
                throw new IllegalArgumentException("Передан null вместо корректного строчного " +
                        "элемента");
            }

            this.content = content;
        }

        @Override
        public String toMarkdown() {
            return "~~" + content.toMarkdown() + "~~";
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Strikethrough italic = (Strikethrough) o;
            return Objects.equals(content, italic.content);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(content);
        }
    }

    private abstract static class FormattedText extends InlineElement {
        private final InlineElement content;

        public FormattedText(InlineElement content) {
            if (content == null) {
                throw new IllegalArgumentException("Передан null вместо корректного строчного " +
                        "элемента");
            }

            this.content = content;
        }

        protected abstract String marker();

        public String toMarkdown() {
            return marker() + content.toMarkdown() + marker();
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            FormattedText that = (FormattedText) o;
            return Objects.equals(content, that.content);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(content);
        }
    }
}
