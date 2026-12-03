package com.fieldapp.dynamicForm;

import java.util.List;

public class SurveyResponse {
    public List<SurveyWrapper> surveys;

    public static class SurveyWrapper {
        public SurveyData surveyData;
    }

    public static class SurveyData {
        public String title;
        public List<Section> sections;
    }

    public static class Section {
        public String sectionId;
        public String title;
        public String sectionChecklist;
        public String learningOutcome;
        public List<Question> questions;
        // flat-question fields (last survey)
        public String questionId;
        public String questionText;
        public String inputType;
        public List<String> options;
        public List<Question> subQuestions;
        public Boolean isRequired;
        public VisibilityLogic visibilityLogic;
    }

    public static class Question {
        public String questionId;
        public String questionText;
        public String hintText;
        public String questionHintText;
        public String inputType;
        public List<String> options;
        public Boolean isRequired;
        public java.util.Map<String, Object> validationRules;
        public VisibilityLogic visibilityLogic;
        public List<Question> subQuestions;

        public String normalizedType() {
            if (inputType == null) return "text";
            return inputType.trim().toLowerCase();
        }

        public boolean required() {
            return isRequired != null && isRequired;
        }
    }

    public static class VisibilityLogic {
        public boolean enabled;
        public String targetQuestion;
        public String condition;
        public String value;
    }
}
