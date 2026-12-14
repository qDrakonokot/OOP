package ru.nsu.oop.markdown.inline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ImageTest {

    @Test
    void rendersImageWithEmptyAltText() {
        var image = new Image("", "images/icon.png");

        assertEquals("![](images/icon.png)", image.toMarkdown());
    }

    @Test
    void usesImageAsLinkLabel() {
        var logo = new Image("Логотип НГУ", "images/nsu logo.png");
        var link = new Link(logo, "index.md");

        assertEquals("[![Логотип НГУ](<images/nsu logo.png>)](index.md)",
            link.toMarkdown());
    }

    @Test
    void escapesBracketsInImageDescription() {
        var image = new Image("Схема [A] справа", "pic.png");

        assertEquals("![Схема \\[A\\] справа](pic.png)", image.toMarkdown());
    }

    @Test
    void preservesFormattingAroundTextWithBracket() {
        var link = new Link(new Text.Bold("См. ] справа"), "help.md");

        assertEquals("[**См. \\] справа**](help.md)", link.toMarkdown());
    }

    @Test
    void comparesImagesByAltTextAndDestination() {
        var image = new Image("Логотип", "logo.png");
        var copy = new Image("Логотип", "logo.png");

        assertEquals(image, copy);
        assertEquals(image.hashCode(), copy.hashCode());

        assertNotEquals(image, new Image("Герб", "logo.png"));
        assertNotEquals(image, new Image("Логотип", "other.png"));
        assertNotEquals(image, new Text("Логотип"));
        assertNotEquals(image, null);
    }

    @Test
    void rejectsInvalidImageDestination() {
        assertThrows(IllegalArgumentException.class,
            () -> new Image("Логотип", null));
        assertThrows(IllegalArgumentException.class,
            () -> new Image("Логотип", "images/\nlogo.png"));
    }

    @Test
    void rejectsInvalidImageDescription() {
        assertThrows(IllegalArgumentException.class,
            () -> new Image(null, "logo.png"));
        assertThrows(IllegalArgumentException.class,
            () -> new Image("Первая\rВторая", "logo.png"));
    }
}
