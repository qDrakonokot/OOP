package ru.nsu.oop.markdown;

import java.util.Objects;

public final class CodeBlock extends Element {

    private final String code;

    public CodeBlock(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Переданы невалидные параметры в конструктор блока кода.");
        }

        this.code = code;
    }

    @Override
    public String toMarkdown() {
        String delimiter = getDelimiter();
        String renderedCode = ensureTrailingNewline();

        return delimiter + "\n" + renderedCode + delimiter;
    }

    private String ensureTrailingNewline() {
        return code.isBlank() || code.endsWith("\n") ? code : code + "\n";
    }

    private String getDelimiter() {
        return "`".repeat(Math.max(3, MarkdownBacktick.longestRun(code) + 1));
    }

    @Override
    public boolean equals(Object o) {

        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CodeBlock codeBlock = (CodeBlock) o;
        return Objects.equals(code, codeBlock.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }
}
