package ru.nsu.oop.markdown;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextTest {

    @Test
    void rendersPlainText() {
        Element text = new Text("Привет");

        assertEquals("Привет", text.toMarkdown());
        assertEquals("Привет", text.toString());
    }

    @Test
    void comparesTextByValue() {
        Text first = new Text("Привет");
        Text second = new Text(new String("Привет"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, new Text("Пока"));
        assertNotEquals(first, "Привет");
    }

    @Test
    void rendersEmptyText() {
        assertEquals("", new Text("").toMarkdown());
    }

    @Test
    void rejectsNullText() {
        assertThrows(IllegalArgumentException.class, () -> new Text(null));
    }

    @Test
    void rendersBoldText() {
        Element bold = new Text.Bold("8");

        assertEquals("**8**", bold.toMarkdown());
        assertEquals("**8**", bold.toString());
    }

    @Test
    void comparesBoldByTypeAndContent() {
        Text.Bold first = new Text.Bold("8");
        Text.Bold second = new Text.Bold("8");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, new Text.Bold("9"));
        assertNotEquals(first, new Text("8"));
    }
}