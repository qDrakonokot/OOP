package ru.nsu.oop.markdown;

import java.util.Objects;
import java.util.regex.Pattern;

public final class Text extends InlineElement {

    private final String value;

    public Text(String value) {
        if (!isSingleLine(value)) {
            throw new IllegalArgumentException("Текст должен быть строкой без переносов.");
        }

        this.value = value;
    }

    @Override
    public String toMarkdown() {
        return MarkdownPunctuation.escapeBrackets(value);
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
                    + "элемента.");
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


    public static final class Code extends InlineElement {

        private static final Pattern BACKTICK_RUN = Pattern.compile("`+");

        private final String code;

        public Code(String code) {
            if (!isSingleLine(code) || code.isEmpty()) {
                throw new IllegalArgumentException("Код должен быть непустой строкой без переносов.");
            }

            this.code = code;
        }

        @Override
        public String toMarkdown() {
            String delimiter = getDelimiter();
            String space = getSpace();

            return delimiter + space + code + space + delimiter;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            Code code1 = (Code) o;
            return Objects.equals(code, code1.code);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(code);
        }


        private String getSpace() {
            if ((code.startsWith("`") || code.endsWith("`"))
                || (code.startsWith(" ") && code.endsWith(" ")
                    && !code.replace(" ", "").isEmpty())) {
                return " ";
            }

            return "";
        }

        private String getDelimiter() {
            var matcher = BACKTICK_RUN.matcher(code);
            int maxLength = 0;

            while (matcher.find()) {
                int length = matcher.end() - matcher.start();
                maxLength = Math.max(maxLength, length);
            }

            return "`".repeat(maxLength + 1);
        }
    }

}
