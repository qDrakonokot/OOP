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
}