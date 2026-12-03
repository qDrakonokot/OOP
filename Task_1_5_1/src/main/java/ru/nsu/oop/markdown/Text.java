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


    private abstract static class FormattedText extends InlineElement {

        private final InlineElement content;

        protected FormattedText(InlineElement content) {
            if (content == null) {
                throw new IllegalArgumentException("Передан null вместо корректного строчного "
                    + "элемента");
            }

            this.content = content;
        }

        protected abstract String marker();

        @Override
        public String toMarkdown() {
            return marker() + content.toMarkdown() + marker();
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            FormattedText that = (FormattedText) o;
            return Objects.equals(content, that.content);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(content);
        }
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


    public static final class Italic extends FormattedText {

        public Italic(String value) {
            this(new Text(value));
        }

        public Italic(InlineElement content) {
            super(content);
        }

        @Override
        protected String marker() {
            return "_";
        }
    }


    public static final class Strikethrough extends FormattedText {

        public Strikethrough(String value) {
            this(new Text(value));
        }

        public Strikethrough(InlineElement content) {
            super(content);
        }

        @Override
        protected String marker() {
            return "~~";
        }
    }


    public static final class Code extends FormattedText {
        public Code(String value) {
            this(new Text(value));
        }

        public Code(InlineElement content) {
            super(content);
        }

        @Override
        protected String marker() {
            return "`";
        }
    }

}
