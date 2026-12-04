package ru.nsu.oop.markdown;


import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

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
}
