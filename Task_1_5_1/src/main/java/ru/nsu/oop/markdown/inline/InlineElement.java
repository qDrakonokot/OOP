package ru.nsu.oop.markdown.inline;

import ru.nsu.oop.markdown.Element;
import ru.nsu.oop.markdown.ListItem;

/**
 * Строчный фрагмент Markdown. Его можно использовать в заголовке, подписи ссылки, ячейке таблицы
 * или пункте списка. Сериализация занимает одну физическую строку.
 */
public abstract class InlineElement extends Element implements ListItem {

    /**
     * Проверяет пригодность строки для строчного элемента. Пустая строка допустима.
     *
     * @param value проверяемая строка
     * @return {@code true}, если строка задана и не содержит CR или LF
     */
    protected static boolean isSingleLine(String value) {
        return value != null && !value.contains("\n") && !value.contains("\r");
    }
}
