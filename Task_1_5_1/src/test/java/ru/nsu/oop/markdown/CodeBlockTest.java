package ru.nsu.oop.markdown;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class CodeBlockTest {

    @Test
    void rendersMultilineCodeInsideQuote() {
        var block = new CodeBlock("if (ready) {\n    run();\n}");

        assertEquals("> ```\n> if (ready) {\n>     run();\n> }\n> ```",
            new Quote(block).toMarkdown());
    }

    @Test
    void keepsClosingFenceOnItsOwnLineWithoutAddingBlankLine() {
        var block = new CodeBlock("run();\n");

        assertEquals("```\nrun();\n```", block.toMarkdown());
    }

    @Test
    void usesLongerFenceWhenCodeContainsFenceLine() {
        var block = new CodeBlock("до\n```\nпосле");

        assertEquals("````\nдо\n```\nпосле\n````", block.toMarkdown());
    }

    @Test
    void distinguishesEmptyBlockFromOneBlankLine() {
        assertEquals("```\n```", new CodeBlock("").toMarkdown());
        assertEquals("```\n\n```", new CodeBlock("\n").toMarkdown());
    }

    @Test
    void comparesBlocksByOriginalCode() {
        var block = new CodeBlock("run();");
        var copy = new CodeBlock("run();");

        assertEquals(block, copy);
        assertEquals(block.hashCode(), copy.hashCode());
        assertNotEquals(block, new CodeBlock("run();\n"));
    }

}
