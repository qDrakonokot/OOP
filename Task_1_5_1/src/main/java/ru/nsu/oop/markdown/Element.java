package ru.nsu.oop.markdown;

public abstract class Element {

    abstract String toMarkdown();

    @Override
    public String toString() {
        return toMarkdown();
    }
}
