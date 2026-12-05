package ru.nsu.oop.markdown.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.oop.markdown.inline.Text;

class HeadingTest {

    @Test
    void rendersHeadingWithFormattedContent() {
        var heading = new Heading(2, new Text.Bold("Итоги"));

        assertEquals("## **Итоги**", heading.toMarkdown());
    }

    @Test
    void rejectsHeadingLevelOutsideOneToSix() {
        var title = new Text("Итоги");

        assertThrows(IllegalArgumentException.class, () -> new Heading(0, title));
        assertThrows(IllegalArgumentException.class, () -> new Heading(7, title));
    }

    @Test
    void equalHeadingsHaveEqualHashCodes() {
        var first = new Heading(2, new Text.Bold("Итоги"));
        var second = new Heading(2, new Text.Bold("Итоги"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void headingEqualityDependsOnLevelAndContent() {
        var title = new Text("Итоги");
        var heading = new Heading(1, title);

        assertNotEquals(heading, new Heading(2, title));
        assertNotEquals(heading, new Heading(1, new Text("Планы")));
        assertNotEquals(heading, new Heading(1, new Text.Bold("Итоги")));
    }
}
