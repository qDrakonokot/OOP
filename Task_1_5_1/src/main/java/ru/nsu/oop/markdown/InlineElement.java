package ru.nsu.oop.markdown;


public abstract class InlineElement extends Element {

    protected static boolean isSingleLine(String value) {
        return value != null && !value.contains("\n") && !value.contains("\r");
    }
}
