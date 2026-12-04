package ru.nsu.oop.markdown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import ru.nsu.oop.markdown.MarkdownList.TaskItem;

class MarkdownListTest {

    @Test
    void numbersItemsInOrderAndPreservesFormatting() {
        var list = new MarkdownList(MarkdownList.Kind.ORDERED,
            List.of(new Text("Собрать"), new Text.Bold("Проверить")));

        assertEquals("1. Собрать\n2. **Проверить**", list.toMarkdown());
    }

    @Test
    void keepsOriginalItemsWhenCallerChangesList() {
        var items = new ArrayList<Text>();
        items.add(new Text("Первый"));
        var list = new MarkdownList(MarkdownList.Kind.UNORDERED, items);

        items.clear();

        assertEquals("- Первый", list.toMarkdown());
    }

    @Test
    void rendersEmptyListAsEmptyString() {
        assertEquals("", new MarkdownList(MarkdownList.Kind.ORDERED, List.of()).toMarkdown());
        assertEquals("", new MarkdownList(MarkdownList.Kind.UNORDERED, List.of()).toMarkdown());
    }

    @Test
    void numbersRepeatedItemsByPosition() {
        var item = new Text.Bold("Шаг");
        var list = new MarkdownList(MarkdownList.Kind.ORDERED, List.of(item, item));

        assertEquals("1. **Шаг**\n2. **Шаг**", list.toMarkdown());
    }

    @Test
    void rejectsNullItem() {
        var items = new ArrayList<InlineElement>();
        items.add(new Text("Шаг"));
        items.add(null);

        assertThrows(IllegalArgumentException.class,
            () -> new MarkdownList(MarkdownList.Kind.ORDERED, items));
    }

    @Test
    void eachBuildCapturesCurrentItems() {
        var builder = new MarkdownList.Builder(MarkdownList.Kind.ORDERED);
        builder.add(new Text("Собрать")).add(new Text("Проверить"));

        var first = builder.build();
        var second = builder.removeAt(0).build();

        assertEquals("1. Собрать\n2. Проверить", first.toMarkdown());
        assertEquals("1. Проверить", second.toMarkdown());
    }

    @Test
    void editingExistingListPreservesOriginalAndRenumbersItems() {
        var original = new MarkdownList(
            MarkdownList.Kind.ORDERED,
            List.of(new Text("Первый"), new Text("Второй"))
        );

        var updated = original.toBuilder()
            .removeAt(0)
            .add(new TaskItem(new Text("Готово"), true))
            .build();

        assertEquals("1. Первый\n2. Второй", original.toMarkdown());
        assertEquals("1. Второй\n2. [x] Готово", updated.toMarkdown());
    }

    @Test
    void rejectsTaskWithoutContentAtConstruction() {
        assertThrows(IllegalArgumentException.class,
            () -> new MarkdownList.TaskItem(null, true));
    }

    @Test
    void rejectsIndexEqualToSizeWithoutRemovingItems() {
        var builder = new MarkdownList.Builder(MarkdownList.Kind.ORDERED)
            .add(new Text("Первый"));

        assertThrows(IllegalArgumentException.class, () -> builder.removeAt(1));
        assertEquals("1. Первый", builder.build().toMarkdown());
    }

    @Test
    void acceptsListItemAndPreservesTasksWhenEditingACopy() {
        ListItem first = new Text("Прочитать");
        var original = new MarkdownList.Builder(MarkdownList.Kind.UNORDERED)
            .add(first)
            .add(new TaskItem(new Text.Bold("Сдать"), true))
            .build();

        var updated = original.toBuilder()
            .removeAt(0)
            .add(new MarkdownList.TaskItem(new Text("Проверить"), false))
            .build();

        assertEquals("- Прочитать\n- [x] **Сдать**", original.toMarkdown());
        assertEquals("- [x] **Сдать**\n- [ ] Проверить", updated.toMarkdown());
    }
}
