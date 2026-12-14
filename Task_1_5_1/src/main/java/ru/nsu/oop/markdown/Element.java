package ru.nsu.oop.markdown;

/**
 * Базовый класс элементов документа Markdown.
 */
public abstract class Element {

    /**
     * Сериализует элемент с учётом правил его оформления.
     *
     * @return представление элемента в Markdown
     */
    public abstract String toMarkdown();

    /**
     * Возвращает результат {@link #toMarkdown()}.
     *
     * @return представление элемента в Markdown
     */
    @Override
    public String toString() {
        return toMarkdown();
    }
}
