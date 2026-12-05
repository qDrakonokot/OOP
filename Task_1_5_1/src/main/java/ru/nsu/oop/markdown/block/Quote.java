package ru.nsu.oop.markdown.block;

import java.util.Objects;
import ru.nsu.oop.markdown.Element;

/**
 * Цитата, оборачивающая произвольный элемент. Каждая строка вложенного Markdown, включая пустые
 * строки, получает маркер цитаты. Переносы приводятся к LF.
 */
public final class Quote extends Element {

    private final Element content;

    /**
     * Создаёт элемент с указанным содержимым.
     *
     * @param content цитируемый элемент
     * @throws IllegalArgumentException если содержимое равно {@code null}
     */
    public Quote(Element content) {
        if (content == null) {
            throw new IllegalArgumentException("Передан невалидный аргумент в конструктор цитаты.");
        }

        this.content = content;
    }

    @Override
    public String toMarkdown() {
        return "> " + renderMultiline(content.toMarkdown());
    }

    private String renderMultiline(String text) {
        String res = text.replace("\r\n", "\n");

        res = res.replace("\r", "\n");
        res = res.replace("\n", "\n> ");

        return res;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Quote quote = (Quote) o;
        return Objects.equals(content, quote.content);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(content);
    }

}
