package ru.nsu.oop.markdown.block;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.nsu.oop.markdown.inline.Text;

class TableTest {

    @Test
    void rejectedFirstRowDoesNotChangeBuilder() {
        var builder = new Table.Builder();

        assertThrows(IllegalArgumentException.class,
            () -> builder.addRow(List.of("Index", new Heading(1, new Text("Ошибка")))));

        var actual = builder.addRow(List.of("Name")).build();
        var expected = new Table.Builder().addRow(List.of("Name")).build();

        assertEquals(expected, actual);
    }

    @Test
    void rejectsRowWithWrongWidthAndAcceptsNextValidRow() {
        var builder = new Table.Builder();
        builder.addRow(List.of("Index", "Random"));

        assertThrows(IllegalArgumentException.class,
            () -> builder.addRow(List.of(1)));

        Assertions.assertDoesNotThrow(
            () -> builder.addRow(List.of(1, new Text.Bold("8"))));
    }

    @Test
    void addingRowToBuilderPreservesPreviouslyBuiltTable() {
        var builder = new Table.Builder().addRow(List.of("Index", "Value"));
        var headerOnly = builder.build();

        var withData = builder.addRow(List.of(1, new Text.Bold("8"))).build();

        String header = "| Index | Value |\n| --- | --- |";
        assertEquals(header, headerOnly.toMarkdown());
        assertEquals(header + "\n| 1 | **8** |", withData.toMarkdown());
    }

    @Test
    void preservesPipeInsideFormattedCell() {
        var table = new Table.Builder()
            .addRow(List.of("Выражение"))
            .addRow(List.of(new Text.Bold("a|b")))
            .build();

        assertEquals("| Выражение |\n| --- |\n| **a\\|b** |", table.toMarkdown());
    }

    @Test
    void escapesTableSeparatorAndPreservesTextEscaping() {
        var table = new Table.Builder()
            .addRow(List.of("Заголовок"))
            .addRow(List.of("[A]|B"))
            .build();

        assertEquals("| Заголовок |\n| --- |\n| \\[A\\]\\|B |", table.toMarkdown());
    }

    @Test
    void rejectedHeaderDoesNotConsumeFirstRow() {
        var builder = new Table.Builder()
            .withAlignments(List.of(Table.Alignment.RIGHT, Table.Alignment.LEFT));

        assertThrows(IllegalArgumentException.class,
            () -> builder.addRow(List.of("Имя")));

        var table = builder.addRow(List.of("Номер", "Имя")).build();

        assertEquals("| Номер | Имя |\n| ---: | :--- |", table.toMarkdown());
    }

    @Test
    void rendersAlignmentMarkerForEachColumn() {
        var table = new Table.Builder()
            .addRow(List.of("A", "B", "C", "D"))
            .withAlignments(List.of(
                Table.Alignment.DEFAULT, Table.Alignment.LEFT,
                Table.Alignment.CENTER, Table.Alignment.RIGHT))
            .addRow(List.of(1, 2, 3, new Text.Bold("4")))
            .build();

        assertEquals(
            "| A | B | C | D |\n"
                + "| --- | :--- | :---: | ---: |\n"
                + "| 1 | 2 | 3 | **4** |",
            table.toMarkdown());
    }

    @Test
    void rowLimitIncludesHeaderAndPreservesAcceptedRows() {
        var builder = new Table.Builder()
            .withRowLimit(2)
            .addRow(List.of("Имя"))
            .addRow(List.of("Анна"));

        assertThrows(IllegalStateException.class,
            () -> builder.addRow(List.of("Иван")));

        assertEquals("| Имя |\n| --- |\n| Анна |", builder.build().toMarkdown());
    }

    @Test
    void rejectedLimitChangePreservesPreviousLimit() {
        var builder = new Table.Builder()
            .withRowLimit(3)
            .addRow(List.of("Имя"))
            .addRow(List.of("Анна"));

        assertThrows(IllegalArgumentException.class, () -> builder.withRowLimit(1));

        builder.addRow(List.of("Иван"));
        assertThrows(IllegalStateException.class, () -> builder.addRow(List.of("Олег")));

        assertEquals("| Имя |\n| --- |\n| Анна |\n| Иван |",
            builder.build().toMarkdown());
    }

    @Test
    void rendersAssignmentExample() {
        var table = new Table.Builder()
            .withAlignments(List.of(Table.Alignment.RIGHT, Table.Alignment.LEFT))
            .withRowLimit(8)
            .addRow(List.of("Index", "Random"))
            .addRow(List.of(1, new Text.Bold("8")))
            .addRow(List.of(2, 2))
            .addRow(List.of(3, 3))
            .addRow(List.of(4, new Text.Bold("6")))
            .addRow(List.of(5, 3))
            .build();

        assertEquals("""
            | Index | Random |
            | ---: | :--- |
            | 1 | **8** |
            | 2 | 2 |
            | 3 | 3 |
            | 4 | **6** |
            | 5 | 3 |""", table.toString());
    }

    @Test
    void editingBuiltTablePreservesOriginalAndAlignments() {
        var original = new Table.Builder()
            .withAlignments(List.of(Table.Alignment.RIGHT))
            .withRowLimit(2)
            .addRow(List.of("Номер"))
            .addRow(List.of(1))
            .build();

        var edited = original.toBuilder()
            .removeRow(1)
            .addRow(List.of(2))
            .addRow(List.of(3))
            .build();

        assertEquals("| Номер |\n| ---: |\n| 1 |", original.toMarkdown());
        assertEquals("| Номер |\n| ---: |\n| 2 |\n| 3 |", edited.toMarkdown());
    }

    @Test
    void removingHeaderPromotesNextRowAndBuilderCanBecomeEmpty() {
        var builder = new Table.Builder()
            .addRow(List.of("Первый"))
            .addRow(List.of("Второй"));

        assertEquals("| Второй |\n| --- |", builder.removeRow(0).build().toMarkdown());

        builder.removeRow(0);
        assertThrows(IllegalStateException.class, builder::build);

        var rebuilt = builder.addRow(List.of("Новый")).build();
        assertEquals("| Новый |\n| --- |", rebuilt.toMarkdown());
    }

    @Test
    void rejectsInvalidRowIndexWithoutChangingTable() {
        var builder = new Table.Builder().addRow(List.of("Имя"));
        var before = builder.build();

        assertThrows(IllegalArgumentException.class, () -> builder.removeRow(-1));
        assertThrows(IllegalArgumentException.class, () -> builder.removeRow(1));

        assertEquals(before, builder.build());
    }

    @Test
    void tableEqualityIncludesRowsAndEffectiveAlignments() {
        var table = new Table.Builder()
            .addRow(List.of("Имя"))
            .build();

        var explicitDefault = new Table.Builder()
            .withAlignments(List.of(Table.Alignment.DEFAULT))
            .addRow(List.of(new Text("Имя")))
            .build();

        var rightAligned = new Table.Builder()
            .withAlignments(List.of(Table.Alignment.RIGHT))
            .addRow(List.of("Имя"))
            .build();

        var otherHeader = new Table.Builder()
            .addRow(List.of("Возраст"))
            .build();

        assertEquals(table, explicitDefault);
        assertEquals(table.hashCode(), explicitDefault.hashCode());
        assertNotEquals(table, rightAligned);
        assertNotEquals(table, otherHeader);
        assertNotEquals(table, new Text("Имя"));
        assertNotEquals(table, null);
    }

    @Test
    void rejectedAlignmentChangePreservesPreviousSettings() {
        var builder = new Table.Builder()
            .addRow(List.of("Номер", "Имя"))
            .withAlignments(List.of(Table.Alignment.RIGHT, Table.Alignment.LEFT));

        assertThrows(IllegalArgumentException.class,
            () -> builder.withAlignments(List.of(Table.Alignment.CENTER)));

        assertEquals("| Номер | Имя |\n| ---: | :--- |",
            builder.build().toMarkdown());
    }
}
