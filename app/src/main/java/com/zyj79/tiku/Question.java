package com.zyj79.tiku;

import java.util.List;

public class Question {
    public enum Type { SINGLE, MULTIPLE, TRUE_FALSE }

    private final String prompt;
    private final List<String> options;
    private final List<Integer> correctOptionIndexes;
    private final String explanation;
    private final Type type;

    public Question(Type type, String prompt, List<String> options,
                    List<Integer> correctOptionIndexes, String explanation) {
        this.type = type;
        this.prompt = prompt;
        this.options = options;
        this.correctOptionIndexes = correctOptionIndexes;
        this.explanation = explanation;
    }

    public Type getType() { return type; }
    public String getPrompt() { return prompt; }
    public List<String> getOptions() { return options; }
    public List<Integer> getCorrectOptionIndexes() { return correctOptionIndexes; }
    public String getExplanation() { return explanation; }
}
