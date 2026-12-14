package ru.nsu.oop.markdown.inline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.oop.markdown.block.Heading;

class LinkTest {

    @Test
    void rendersLinkWithFormattedLabelInsideHeading() {
        var link = new Link(new Text.Bold("Установка"), "docs/setup.md");

        assertEquals("## [**Установка**](docs/setup.md)",
            new Heading(2, link).toMarkdown());
    }

    @Test
    void comparesBothLabelAndDestination() {
        var link = new Link(new Text("Глава"), "one.md");
        var copy = new Link(new Text("Глава"), "one.md");

        assertEquals(link, copy);
        assertEquals(link.hashCode(), copy.hashCode());
        assertNotEquals(link, new Link(new Text("Глава"), "two.md"));
        assertNotEquals(link, new Link(new Text("Введение"), "one.md"));
    }

    @Test
    void rejectsMissingLabelAndInvalidDestination() {
        var label = new Text("Глава");

        assertThrows(IllegalArgumentException.class, () -> new Link(null, "one.md"));
        assertThrows(IllegalArgumentException.class, () -> new Link(label, null));
        assertThrows(IllegalArgumentException.class, () -> new Link(label, "one\n.md"));
    }

    @Test
    void preservesClosingParenthesisInDestination() {
        var link = new Link(new Text("Глава"), "docs/a).md");

        assertEquals("[Глава](<docs/a).md>)", link.toMarkdown());
    }

    @Test
    void preservesSpaceInDestination() {
        var link = new Link(new Text("План"), "docs/my plan.md");

        assertEquals("[План](<docs/my plan.md>)", link.toMarkdown());
    }

    @Test
    void preservesBackslashBeforeAngleBracket() {
        var link = new Link(new Text("Файл"), "docs/a\\> b.md");

        // Две черты кодируют исходную черту, третья экранирует знак >.
        String escapedPart = "\\".repeat(3) + ">";
        assertEquals("[Файл](<docs/a" + escapedPart + " b.md>)", link.toMarkdown());
    }

    @Test
    void wrapsDestinationContainingTab() {
        var link = new Link(new Text("Файл"), "docs/a\tb.md");

        assertEquals("[Файл](<docs/a\tb.md>)", link.toMarkdown());
    }

    @Test
    void escapesUserBracketOnceInsideLinkedImage() {
        var image = new Image("Схема \\]", "diagram.png");
        var link = new Link(image, "guide.md");

        String escapedAlt = "Схема " + "\\".repeat(3) + "]";
        assertEquals("[![" + escapedAlt + "](diagram.png)](guide.md)",
            link.toMarkdown());
    }
}
