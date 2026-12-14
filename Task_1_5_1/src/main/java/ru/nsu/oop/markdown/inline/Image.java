package ru.nsu.oop.markdown.inline;

import java.util.Objects;

/**
 * Строчное изображение с альтернативным текстом и адресом ресурса.
 */
public final class Image extends InlineElement {

    private final String altText;
    private final String destination;

    /**
     * Создаёт элемент с указанным содержимым.
     *
     * @param altText     однострочное описание, допускается пустая строка
     * @param destination однострочный адрес изображения
     * @throws IllegalArgumentException если аргумент равен {@code null} или содержит перенос
     */
    public Image(String altText, String destination) {
        if (!isSingleLine(destination) || !isSingleLine(altText)) {
            throw new IllegalArgumentException(
                "Переданы невалидные аргументы в конструктор изображения");
        }

        this.altText = altText;
        this.destination = destination;
    }

    @Override
    public String toMarkdown() {
        return "![" + MarkdownPunctuation.escapeBrackets(altText) + "]"
            + "(" + MarkdownDestination.render(destination) + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Image image = (Image) o;
        return Objects.equals(altText, image.altText) && Objects.equals(destination,
            image.destination);
    }

    @Override
    public int hashCode() {
        return Objects.hash(altText, destination);
    }
}
