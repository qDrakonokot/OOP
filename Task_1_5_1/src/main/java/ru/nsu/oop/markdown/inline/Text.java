package ru.nsu.oop.markdown.inline;

import java.util.Objects;
import ru.nsu.oop.markdown.utils.MarkdownBacktick;

/**
 * Однострочный текст. При сериализации экранирует обратную косую черту и квадратные скобки.
 */
public final class Text extends InlineElement {

    private final String value;

    /**
     * Создаёт текстовый фрагмент.
     *
     * @param value содержимое, допускается пустая строка
     * @throws IllegalArgumentException если строка равна {@code null} или содержит перенос
     */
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

    /**
     * Применяет жирное выделение к вложенному строчному элементу.
     */
    public static final class Bold extends FormattedText {

        /**
         * Создаёт оформление для текста.
         *
         * @param value однострочный текст
         * @throws IllegalArgumentException если текст равен {@code null} или содержит перенос
         */
        public Bold(String value) {
            this(new Text(value));
        }

        /**
         * Создаёт оформление для готового элемента.
         *
         * @param content оформляемый элемент
         * @throws IllegalArgumentException если элемент равен {@code null}
         */
        public Bold(InlineElement content) {
            super(content);
        }

        @Override
        protected String marker() {
            return "**";
        }
    }

    /**
     * Применяет курсив к вложенному строчному элементу.
     */
    public static final class Italic extends FormattedText {

        /**
         * Создаёт оформление для текста.
         *
         * @param value однострочный текст
         * @throws IllegalArgumentException если текст равен {@code null} или содержит перенос
         */
        public Italic(String value) {
            this(new Text(value));
        }

        /**
         * Создаёт оформление для готового элемента.
         *
         * @param content оформляемый элемент
         * @throws IllegalArgumentException если элемент равен {@code null}
         */
        public Italic(InlineElement content) {
            super(content);
        }

        @Override
        protected String marker() {
            return "_";
        }
    }

    /**
     * Применяет зачёркивание к вложенному строчному элементу.
     */
    public static final class Strikethrough extends FormattedText {

        /**
         * Создаёт оформление для текста.
         *
         * @param value однострочный текст
         * @throws IllegalArgumentException если текст равен {@code null} или содержит перенос
         */
        public Strikethrough(String value) {
            this(new Text(value));
        }

        /**
         * Создаёт оформление для готового элемента.
         *
         * @param content оформляемый элемент
         * @throws IllegalArgumentException если элемент равен {@code null}
         */
        public Strikethrough(InlineElement content) {
            super(content);
        }

        @Override
        protected String marker() {
            return "~~";
        }
    }

    /**
     * Базовая обёртка для строчного оформления. Окружает сериализованное содержимое одинаковыми
     * открывающим и закрывающим маркерами.
     */
    private abstract static class FormattedText extends InlineElement {

        private final InlineElement content;

        protected FormattedText(InlineElement content) {
            if (content == null) {
                throw new IllegalArgumentException("Передан null вместо корректного строчного "
                    + "элемента.");
            }

            this.content = content;
        }

        /**
         * Возвращает маркер данного вида оформления.
         *
         * @return строка для обрамления содержимого
         */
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

    /**
     * Однострочный фрагмент исходного кода. Выбирает длину ограничителя с учётом обратных кавычек
     * внутри фрагмента и сохраняет значимые пробелы по краям.
     */
    public static final class Code extends InlineElement {

        private final String code;

        /**
         * Создаёт строчный код.
         *
         * @param code исходный текст
         * @throws IllegalArgumentException если текст отсутствует, пуст или содержит CR либо LF
         */
        public Code(String code) {
            if (!isSingleLine(code) || code.isEmpty()) {
                throw new IllegalArgumentException(
                    "Код должен быть непустой строкой без переносов.");
            }

            this.code = code;
        }

        @Override
        public String toMarkdown() {
            String delimiter = getDelimiter();
            String space = getSpace();

            return delimiter + space + code + space + delimiter;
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
            return "`".repeat(MarkdownBacktick.longestRun(code) + 1);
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

    }

}
