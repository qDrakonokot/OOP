package ru.nsu.oop.markdown.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import ru.nsu.oop.markdown.Element;
import ru.nsu.oop.markdown.ListItem;
import ru.nsu.oop.markdown.inline.InlineElement;

/**
 * Нумерованный или маркированный список. Хранит снимок последовательности пунктов. Пустой список
 * сериализуется в пустую строку.
 */
public final class MarkdownList extends Element {

    private final Kind kind;
    private final List<ListItem> elements;

    /**
     * Создаёт список, сохраняя порядок пунктов.
     *
     * @param kind     вид списка
     * @param elements пункты списка
     * @throws IllegalArgumentException если вид, коллекция или один из пунктов равны {@code null}
     */
    public MarkdownList(Kind kind, List<? extends ListItem> elements) {
        if (kind == null || elements == null) {
            throw new IllegalArgumentException(
                "Переданы невалидные аргументы в конструктор списка");
        }
        for (ListItem item : elements) {
            if (item == null) {
                throw new IllegalArgumentException("Пункт списка не может быть null");
            }
        }

        this.kind = kind;
        this.elements = List.copyOf(elements);
    }

    @Override
    public String toMarkdown() {
        StringJoiner res = new StringJoiner("\n");

        for (int i = 0; i < elements.size(); ++i) {
            res.add(marker(i) + elements.get(i).toMarkdown());
        }

        return res.toString();
    }

    private String marker(int index) {
        return switch (kind) {
            case ORDERED -> (index + 1) + ". ";
            case UNORDERED -> "- ";
        };
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MarkdownList that = (MarkdownList) o;
        return kind == that.kind && Objects.equals(elements, that.elements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, elements);
    }

    /**
     * Копирует вид и пункты в новый строитель.
     *
     * @return строитель для независимого редактирования
     */
    public Builder toBuilder() {
        Builder builder = new Builder(kind);
        builder.elements.addAll(elements);
        return builder;
    }

    /**
     * Способ формирования маркеров списка.
     */
    public enum Kind {
        /**
         * Нумерация с единицы в порядке следования пунктов.
         */
        ORDERED,
        /**
         * Маркировка каждого пункта дефисом.
         */
        UNORDERED
    }

    /**
     * Пункт с отметкой выполнения. Номер или дефис добавляет список.
     *
     * @param content   строчное описание задачи
     * @param completed признак выполнения задачи
     */
    public record TaskItem(InlineElement content, boolean completed) implements ListItem {

        /**
         * Создаёт задачу.
         *
         * @param content   описание задачи
         * @param completed признак выполнения
         * @throws IllegalArgumentException если описание отсутствует
         */
        public TaskItem {
            if (content == null) {
                throw new IllegalArgumentException("Содержимое задачи не может быть null");
            }
        }

        @Override
        public String toMarkdown() {
            return (completed ? "[x] " : "[ ] ") + content.toMarkdown();
        }
    }

    /**
     * Накапливает и удаляет пункты. Каждый вызов {@link #build()} фиксирует текущую
     * последовательность в отдельном списке.
     */
    public static final class Builder {

        private final Kind kind;
        private final List<ListItem> elements;

        /**
         * Создаёт пустой строитель.
         *
         * @param kind вид создаваемого списка
         * @throws IllegalArgumentException если вид списка отсутствует
         */
        public Builder(Kind kind) {
            if (kind == null) {
                throw new IllegalArgumentException("Невалидный тип списка");
            }

            this.kind = kind;
            this.elements = new ArrayList<>();
        }

        /**
         * Добавляет пункт в конец.
         *
         * @param content пункт списка
         * @return этот строитель
         * @throws IllegalArgumentException если пункт отсутствует
         */
        public Builder add(ListItem content) {
            if (content == null) {
                throw new IllegalArgumentException("Невалидный элемент в билдере списка");
            }

            elements.add(content);
            return this;
        }

        /**
         * Удаляет пункт по позиции.
         *
         * @param index индекс с нуля
         * @return этот строитель
         * @throws IllegalArgumentException если индекс вне списка
         */
        public Builder removeAt(int index) {
            if (index < 0 || index >= elements.size()) {
                throw new IllegalArgumentException("Индекс выходит за рамки билдера списка");
            }

            elements.remove(index);
            return this;
        }

        /**
         * Фиксирует текущий порядок пунктов.
         *
         * @return готовый список
         */
        public MarkdownList build() {
            return new MarkdownList(kind, elements);
        }

    }
}
