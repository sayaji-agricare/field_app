package com.fieldapp.training;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SurveyPageFragment extends Fragment {

    private static final String ARG_PAGE = "page";

    private PageModel page;

    public static SurveyPageFragment newInstance(int index, PageModel page) {
        SurveyPageFragment f = new SurveyPageFragment();
        Bundle b = new Bundle();
        b.putSerializable(ARG_PAGE, page);
        f.setArguments(b);
        return f;
    }

    @Override
    public void onCreate(Bundle saved) {
        super.onCreate(saved);
        page = (PageModel) getArguments().getSerializable(ARG_PAGE);
    }

    @Override
    public View onCreateView(LayoutInflater inf, ViewGroup parent, Bundle saved) {

        ScrollView sv = new ScrollView(getContext());
        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(44, 44, 44, 44);
        sv.addView(root);

        TextView title = new TextView(getContext());
        title.setText(page.title);
        title.setTextSize(20);
        title.setPadding(0, 44, 0, 44);
        root.addView(title);

        for (QuestionModel q : page.questions) {

            TextView tv = new TextView(getContext());
            tv.setText(q.label);
            tv.setTextSize(16);
            root.addView(tv);

            switch (q.type) {

                case "text":
                case "integer":
                    EditText et = new EditText(getContext());
                    if (q.type.equals("integer"))
                        et.setInputType(InputType.TYPE_CLASS_NUMBER);
                    et.setTag(q.name);
                    root.addView(et);
                    break;

                case "select_one":
                    RadioGroup rg = new RadioGroup(getContext());
                    rg.setTag(q.name);
                    for (String opt : q.options) {
                        RadioButton rb = new RadioButton(getContext());
                        rb.setText(opt);
                        rb.setTag(opt);
                        rg.addView(rb);
                    }
                    root.addView(rg);
                    break;

                case "select_multiple":
                    LinearLayout group = new LinearLayout(getContext());
                    group.setOrientation(LinearLayout.VERTICAL);
                    group.setTag(q.name);

                    for (String opt : q.options) {
                        CheckBox cb = new CheckBox(getContext());
                        cb.setText(opt);
                        cb.setTag(opt);
                        group.addView(cb);
                    }
                    root.addView(group);
                    break;
            }
        }

        return sv;
    }

    public Map<String, Object> collectAnswers() {
        Map<String, Object> out = new HashMap<>();
        collectRec((ViewGroup) getView(), out);
        return out;
    }

    private void collectRec(ViewGroup vg, Map<String, Object> out) {
        for (int i = 0; i < vg.getChildCount(); i++) {
            View v = vg.getChildAt(i);
            Object tag = v.getTag();

            if (tag instanceof String) {
                String key = (String) tag;

                if (v instanceof EditText) {
                    out.put(key, ((EditText) v).getText().toString());
                }

                if (v instanceof RadioGroup) {
                    RadioGroup rg = (RadioGroup) v;
                    int id = rg.getCheckedRadioButtonId();
                    if (id != -1) {
                        RadioButton rb = rg.findViewById(id);
                        out.put(key, rb.getTag());
                    }
                }

                if (v instanceof LinearLayout) {
                    List<String> sel = new ArrayList<>();
                    LinearLayout ll = (LinearLayout) v;
                    for (int j = 0; j < ll.getChildCount(); j++) {
                        View c = ll.getChildAt(j);
                        if (c instanceof CheckBox && ((CheckBox) c).isChecked()) {
                            sel.add((String) c.getTag());
                        }
                    }
                    out.put(key, sel);
                }
            }

            if (v instanceof ViewGroup)
                collectRec((ViewGroup) v, out);
        }
    }
}
