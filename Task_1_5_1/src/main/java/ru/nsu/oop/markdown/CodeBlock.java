package ru.nsu.oop.markdown;

import java.util.Objects;

public final class CodeBlock extends Element {

    private final String code;
    private final String language;

    public CodeBlock(String code) {
        this(code, "");
    }

    public CodeBlock(String code, String language) {
        if (code == null || language == null
            || language.contains("\n") || language.contains("\r") || language.contains("`")) {
            throw new IllegalArgumentException("Переданы невалидные аргументы в "
                + "конструктор блока кода.");
        }

        this.code = code;
        this.language = language;
    }

    @Override
    public String toMarkdown() {
        String delimiter = getDelimiter();
        String renderedCode = ensureTrailingNewline();

        return delimiter + language + "\n" + renderedCode + delimiter;
    }

    private String ensureTrailingNewline() {
        return code.isEmpty() || code.endsWith("\n") || code.endsWith("\r") ? code : code + "\n";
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
        return Objects.equals(code, codeBlock.code) && Objects.equals(language,
            codeBlock.language);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, language);
    }
}
