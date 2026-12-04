package ru.nsu.oop.markdown;


public abstract class InlineElement extends Element implements ListItem {

    protected static boolean isSingleLine(String value) {
        return value != null && !value.contains("\n") && !value.contains("\r");
    }
}
