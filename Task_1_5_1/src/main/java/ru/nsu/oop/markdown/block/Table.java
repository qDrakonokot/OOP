package ru.nsu.oop.markdown.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import ru.nsu.oop.markdown.Element;
import ru.nsu.oop.markdown.inline.InlineElement;
import ru.nsu.oop.markdown.inline.Text;

/**
 * Прямоугольная таблица Markdown. Первая строка служит заголовком. Выравнивание столбцов задаётся
 * строкой-разделителем. При сравнении учитываются строки и выравнивания.
 */
public final class Table extends Element {

    private final List<List<InlineElement>> rows;
    private final List<Alignment> alignments;

    private Table(Builder builder) {
        rows = List.copyOf(builder.rows);
        alignments = builder.alignments.isEmpty()
            ? Collections.nCopies(rows.get(0).size(), Alignment.DEFAULT)
            : List.copyOf(builder.alignments);
    }

    private static String renderCell(InlineElement cell) {
        return cell.toMarkdown().replace("|", "\\|");
    }

    @Override
    public String toMarkdown() {
        var header = rows.get(0);
        var rowsJoiner = new StringJoiner("\n");

        rowsJoiner.add(renderRow(header));
        rowsJoiner.add(renderSeparatorRow());

        for (int i = 1; i < rows.size(); i++) {
            rowsJoiner.add(renderRow(rows.get(i)));
        }

        return rowsJoiner.toString();
    }

    private String renderRow(List<InlineElement> row) {
        var cellsJoiner = new StringJoiner(" | ", "| ", " |");

        for (InlineElement cell : row) {
            cellsJoiner.add(renderCell(cell));
        }

        return cellsJoiner.toString();
    }

    private String renderSeparatorRow() {
        StringJoiner joiner = new StringJoiner(" | ", "| ", " |");

        for (Alignment alignment : alignments) {
            joiner.add(alignment.marker());
        }

        return joiner.toString();
    }

    /**
     * Копирует строки и выравнивания в новый строитель без ограничения числа строк.
     *
     * @return строитель для независимого редактирования
     */
    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.rows.addAll(rows);
        builder.alignments = alignments;
        return builder;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Table table = (Table) o;
        return Objects.equals(rows, table.rows) && Objects.equals(alignments,
            table.alignments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, alignments);
    }

    /**
     * Выравнивание содержимого столбца.
     */
    public enum Alignment {
        /**
         * Выравнивание по умолчанию.
         */
        DEFAULT("---"),
        /**
         * Выравнивание по левому краю.
         */
        LEFT(":---"),
        /**
         * Выравнивание по центру.
         */
        CENTER(":---:"),
        /**
         * Выравнивание по правому краю.
         */
        RIGHT("---:");

        private final String marker;

        Alignment(String marker) {
            this.marker = marker;
        }

        String marker() {
            return marker;
        }
    }

    /**
     * Собирает строки таблицы и настройки столбцов. Первая принятая строка определяет ширину.
     * Построенная таблица сохраняет снимок состояния строителя.
     */
    public static final class Builder {

        private static final int NO_ROW_LIMIT = -1;

        private final List<List<InlineElement>> rows;
        private List<Alignment> alignments;
        private int rowLimit;

        /**
         * Создаёт пустой строитель без ограничения числа строк.
         */
        public Builder() {
            this.rows = new ArrayList<>();
            this.alignments = new ArrayList<>();
            this.rowLimit = NO_ROW_LIMIT;
        }

        /**
         * Добавляет строку. Числа и строки преобразуются в {@link Text}, готовые строчные элементы
         * сохраняют оформление.
         *
         * @param row непустая последовательность ячеек
         * @return этот строитель
         * @throws IllegalArgumentException если строка отсутствует, пуста, имеет неверную ширину
         *                                  или содержит недопустимое значение
         * @throws IllegalStateException    если достигнут лимит строк
         */
        public Builder addRow(List<?> row) {
            if (row == null || row.isEmpty()) {
                throw new IllegalArgumentException("Передан невалидный список билдеру таблицы");
            }
            if (!rows.isEmpty() && rows.get(0).size() != row.size()) {
                throw new IllegalArgumentException("Передана строка размера: " + row.size()
                    + " Ожидалась: " + rows.get(0).size());
            }
            if (!alignments.isEmpty() && row.size() != alignments.size()) {
                throw new IllegalArgumentException("Количество выравниваний не соответствует "
                    + "количеству столбцов. Ожидалось: " + alignments.size()
                    + " Передано: " + row.size());
            }
            if (rows.size() == rowLimit) {
                throw new IllegalStateException("Нельзя добавить больше строк, чем лимит на них");
            }

            List<InlineElement> elements = row.stream().map(this::toCell).toList();
            rows.add(elements);
            return this;
        }

        /**
         * Удаляет строку. При удалении заголовка следующая строка занимает его место.
         *
         * @param index индекс строки с нуля, включая заголовок
         * @return этот строитель
         * @throws IllegalArgumentException если индекс вне таблицы
         */
        public Builder removeRow(int index) {
            if (index < 0 || index >= rows.size()) {
                throw new IllegalArgumentException(
                    "Индекс строки за пределами таблицы: " + index
                );
            }

            rows.remove(index);
            return this;
        }

        /**
         * Задаёт выравнивания в порядке следования столбцов. Допускает вызов до первой строки.
         *
         * @param alignments непустой список выравниваний без {@code null}
         * @return этот строитель
         * @throws IllegalArgumentException если список отсутствует, пуст или его размер отличается
         *                                  от ширины таблицы
         */
        public Builder withAlignments(List<Alignment> alignments) {
            if (alignments == null || alignments.isEmpty()) {
                throw new IllegalArgumentException("Невалидный список выравниваний");
            }
            if (!rows.isEmpty() && rows.get(0).size() != alignments.size()) {
                throw new IllegalArgumentException("Количество выравниваний не соответствует "
                    + "количеству столбцов. Ожидалось: " + rows.get(0).size()
                    + " Передано: " + alignments.size());
            }

            this.alignments = List.copyOf(alignments);
            return this;
        }

        /**
         * Ограничивает число строк, включая заголовок. Строка-разделитель в лимит не входит.
         *
         * @param limit положительный предел числа строк
         * @return этот строитель
         * @throws IllegalArgumentException если предел неположителен или меньше числа уже
         *                                  добавленных строк
         */
        public Builder withRowLimit(int limit) {
            if (limit <= 0 || limit < rows.size()) {
                throw new IllegalArgumentException("Некорректный лимит на строки таблицы");
            }

            this.rowLimit = limit;
            return this;
        }

        /**
         * Создаёт таблицу с текущими строками и выравниваниями.
         *
         * @return готовая таблица
         * @throws IllegalStateException если заголовок ещё не добавлен
         */
        public Table build() {
            if (rows.isEmpty()) {
                throw new IllegalStateException("Невозможно построить пустую таблицу");
            }

            return new Table(this);
        }

        private InlineElement toCell(Object value) {
            return switch (value) {
                case InlineElement inlineElement -> inlineElement;
                case String text -> new Text(text);
                case Number number -> new Text(number.toString());
                case null -> throw new IllegalArgumentException("null вместо элемента таблицы");
                default ->
                    throw new IllegalArgumentException("Неподдерживаемый тип элемента таблицы");
            };
        }
    }
}
