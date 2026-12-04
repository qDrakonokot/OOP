package ru.nsu.oop.markdown;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
