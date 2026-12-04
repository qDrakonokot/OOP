package ru.nsu.oop.markdown;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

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
}
