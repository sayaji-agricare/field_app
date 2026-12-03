package com.fieldapp.training;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PageModel implements Serializable {
    public String title;
    public List<QuestionModel> questions = new ArrayList<>();
}
