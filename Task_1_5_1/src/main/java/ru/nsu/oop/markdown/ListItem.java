package ru.nsu.oop.markdown;

/**
 * Содержимое пункта списка. Внешний маркер и порядковый номер добавляет {@link MarkdownList}.
 */
public interface ListItem {

    /**
     * Формирует содержимое пункта, включая отметку выполнения, если она предусмотрена.
     *
     * @return содержимое пункта без маркера списка
     */
    String toMarkdown();
}
