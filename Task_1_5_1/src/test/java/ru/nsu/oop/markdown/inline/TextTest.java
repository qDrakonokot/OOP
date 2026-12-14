package ru.nsu.oop.markdown.inline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.oop.markdown.Element;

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
        Text second = new Text("Привет");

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

    @Test
    void choosesDelimiterLongerThanAnyBacktickRun() {
        assertEquals("`abc`", new Text.Code("abc").toMarkdown());
        assertEquals("``a`b`c``", new Text.Code("a`b`c").toMarkdown());
        assertEquals("```a``b```", new Text.Code("a``b").toMarkdown());
    }

    @Test
    void separatesBoundaryBackticksFromDelimiters() {
        assertEquals("`` a` ``", new Text.Code("a`").toMarkdown());
        assertEquals("`` `a ``", new Text.Code("`a").toMarkdown());
        assertEquals("`` ` ``", new Text.Code("`").toMarkdown());
    }

    @Test
    void preservesOriginalSpaces() {
        assertEquals("`  x  `", new Text.Code(" x ").toMarkdown());
        assertEquals("`   `", new Text.Code("   ").toMarkdown());
    }

    @Test
    void preservesSpacesAtCodeBoundaries() {
        assertEquals("`  x  `", new Text.Code(" x ").toMarkdown());
        assertEquals("`x   `", new Text.Code("x   ").toMarkdown());
        assertEquals("`   `", new Text.Code("   ").toMarkdown());
        assertEquals("`  \t  `", new Text.Code(" \t ").toMarkdown());
    }

    @Test
    void rejectsEmptyCode() {
        assertThrows(IllegalArgumentException.class, () -> new Text.Code(""));
    }

    @Test
    void rejectsLineEndingsInInlineCode() {
        assertThrows(IllegalArgumentException.class, () -> new Text.Code("a\nb"));
        assertThrows(IllegalArgumentException.class, () -> new Text.Code("a\rb"));
        assertThrows(IllegalArgumentException.class, () -> new Text.Code("a\r\nb"));
    }

    @Test
    void rejectsMarkdownLineEndings() {
        assertThrows(IllegalArgumentException.class, () -> new Text("а\nб"));
        assertThrows(IllegalArgumentException.class, () -> new Text("а\rб"));
        assertThrows(IllegalArgumentException.class, () -> new Text("а\r\nб"));
    }

    @Test
    void preservesValidSingleLineText() {
        assertEquals("", new Text("").toMarkdown());
        assertEquals("а\tб", new Text("а\tб").toMarkdown());
    }

    @Test
    void comparesInlineCodeBySource() {
        var code = new Text.Code("x + 1");
        var copy = new Text.Code("x + 1");

        assertEquals(code, copy);
        assertEquals(code.hashCode(), copy.hashCode());
        assertNotEquals(code, new Text.Code("x + 2"));
        assertNotEquals(code, new Text("x + 1"));
        assertNotEquals(code, null);
    }

    @Test
    void strikethroughStringConstructorWrapsPlainText() {
        var fromString = new Text.Strikethrough("готово");
        var fromElement = new Text.Strikethrough(new Text("готово"));

        assertEquals("~~готово~~", fromString.toMarkdown());
        assertEquals(fromString, fromElement);
        assertEquals(fromString.hashCode(), fromElement.hashCode());
    }
}