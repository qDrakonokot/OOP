package ru.nsu.oop.markdown.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void preservesWhitespaceOnlyLine() {
        assertEquals("```\n  \t\n```", new CodeBlock("  \t").toMarkdown());
    }

    @Test
    void preservesTrailingCarriageReturn() {
        assertEquals("```\nx\r```", new CodeBlock("x\r").toMarkdown());
    }

    @Test
    void rendersLanguageOnOpeningFence() {
        var block = new CodeBlock("return 0;", "c++");

        assertEquals("```c++\nreturn 0;\n```", block.toMarkdown());
    }

    @Test
    void comparesBothCodeAndLanguage() {
        var first = new CodeBlock("42", "java");
        var copy = new CodeBlock("42", "java");

        assertEquals(first, copy);
        assertEquals(first.hashCode(), copy.hashCode());
        assertNotEquals(first, new CodeBlock("42", "python"));
        assertEquals(new CodeBlock("42"), new CodeBlock("42", ""));
    }

    @Test
    void rejectsLanguageThatBreaksOpeningFence() {
        assertThrows(IllegalArgumentException.class, () -> new CodeBlock("42", "ja`va"));
        assertThrows(IllegalArgumentException.class, () -> new CodeBlock("42", "java\nx"));
        assertThrows(IllegalArgumentException.class, () -> new CodeBlock("42", "java\rx"));
    }
}
