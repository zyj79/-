package com.zyj79.tiku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Question {
    public enum Type { SINGLE, MULTIPLE, TRUE_FALSE }

    private final long id;
    private final String type;
    private final String subject;
    private final String prompt;
    private final List<String> options;
    private final List<Integer> correctOptionIndexes;
    private final String explanation;

    public Question(long id, String type, String subject, String prompt, List<String> options,
                    List<Integer> correctOptionIndexes, String explanation) {
        this.id = id;
        this.type = type;
        this.subject = subject == null || subject.trim().isEmpty() ? "未分类" : subject;
        this.prompt = prompt;
        this.options = Collections.unmodifiableList(new ArrayList<>(options));
        this.correctOptionIndexes = Collections.unmodifiableList(new ArrayList<>(correctOptionIndexes));
        this.explanation = explanation;
    }

    public Question(long id, String type, String prompt, List<String> options,
                    List<Integer> correctOptionIndexes, String explanation) {
        this(id, type, "未分类", prompt, options, correctOptionIndexes, explanation);
    }

    public long getId() { return id; }
    public String getType() { return type; }
    public String getSubject() { return subject; }
    public String getPrompt() { return prompt; }
    public List<String> getOptions() { return options; }
    public List<Integer> getCorrectOptionIndexes() { return correctOptionIndexes; }
    public String getExplanation() { return explanation; }
}
