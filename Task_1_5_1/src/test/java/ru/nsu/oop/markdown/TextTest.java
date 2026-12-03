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

    @Test
    void boldBuiltFromStringEqualsBoldBuiltFromText() {
        Text.Bold fromString = new Text.Bold("8");
        Text.Bold fromElement = new Text.Bold(new Text("8"));

        assertEquals("**8**", fromElement.toMarkdown());
        assertEquals(fromElement, fromString);
        assertEquals(fromElement.hashCode(), fromString.hashCode());
    }

    @Test
    void boldRejectsNullContent() {
        assertThrows(IllegalArgumentException.class,
                () -> new Text.Bold((InlineElement) null));
    }

    @Test
    void boldPreservesStructureEvenWhenMarkdownMatches() {
        var nested = new Text.Bold(new Text.Bold("8"));
        var literal = new Text.Bold("**8**");

        assertEquals(nested.toMarkdown(), literal.toMarkdown());
        assertNotEquals(nested, literal);
    }

    @Test
    void rendersItalicInsideBold() {
        var element = new Text.Bold(new Text.Italic("слово"));

        assertEquals("**_слово_**", element.toMarkdown());
    }

    @Test
    void formattingOrderMattersForEquality() {
        var boldOutside = new Text.Bold(new Text.Italic("слово"));
        var sameStructure = new Text.Bold(new Text.Italic("слово"));
        var italicOutside = new Text.Italic(new Text.Bold("слово"));

        assertEquals(boldOutside, sameStructure);
        assertEquals(boldOutside.hashCode(), sameStructure.hashCode());
        assertNotEquals(boldOutside, italicOutside);
    }

    @Test
    void rendersStrikethroughAroundItalic() {
        var text = new Text.Strikethrough(new Text.Italic("слово"));

        assertEquals("~~_слово_~~", text.toMarkdown());
    }

    @Test
    void rendersMarkdownSymbolsInsideInlineCode() {
        var code = new Text.Code("**важно**");

        assertEquals("`**важно**`", code.toMarkdown());
    }
}