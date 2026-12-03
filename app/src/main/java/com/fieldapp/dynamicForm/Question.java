package com.fieldapp.dynamicForm;

import java.util.List;
import java.util.Map;

public class Question {
    public String questionId;
    public String questionText;
    public String hintText;
    public String questionHintText; // some JSON uses different name
    public String inputType; // e.g. Text, Number, Dropdown, Select_Multiple, Repeat
    public List<String> options;
    public boolean isRequired;
    public Map<String, Object> validationRules;
    public VisibilityLogic visibilityLogic;
    public List<Question> subQuestions; // for repeats

    public String normalizedType() {
        if (inputType == null) return "text";
        return inputType.trim().toLowerCase();
    }

    public boolean required() {
        return isRequired;
    }
}
