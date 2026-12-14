package ru.nsu.oop.markdown.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import ru.nsu.oop.markdown.Element;
import ru.nsu.oop.markdown.inline.Text;

class QuoteTest {

    @Test
    void quotesHeading() {
        var quote = new Quote(new Heading(2, new Text("Итоги")));

        assertEquals("> ## Итоги", quote.toMarkdown());
    }

    @Test
    void quotesAnotherQuote() {
        var quote = new Quote(new Quote(new Text("Итоги")));

        assertEquals("> > Итоги", quote.toMarkdown());
    }

    @Test
    void quotesEveryLineAndPreservesBlankLines() {
        Element block = new Element() {
            @Override
            public String toMarkdown() {
                return "один\r\n\r\nдва\rтри\nчетыре";
            }
        };

        assertEquals("> один\n> \n> два\n> три\n> четыре",
            new Quote(block).toMarkdown());
    }

    @Test
    void comparesQuotesByNestedContent() {
        var quote = new Quote(new Text.Bold("Важно"));
        var copy = new Quote(new Text.Bold("Важно"));

        assertEquals(quote, copy);
        assertEquals(quote.hashCode(), copy.hashCode());
        assertNotEquals(quote, new Quote(new Text("Важно")));
        assertNotEquals(quote, new Text.Bold("Важно"));
        assertNotEquals(quote, null);
    }

    @Test
    void rejectsMissingQuoteContent() {
        assertThrows(IllegalArgumentException.class, () -> new Quote(null));
    }
}
