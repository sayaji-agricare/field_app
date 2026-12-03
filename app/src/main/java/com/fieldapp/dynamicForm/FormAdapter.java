package com.fieldapp.dynamicForm;

import android.content.Context;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FormAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_SECTION = 0, TYPE_TEXT = 1, TYPE_NUMBER = 2, TYPE_DROPDOWN = 3,
            TYPE_MULTI = 4, TYPE_REPEAT = 5, TYPE_LOCATION = 6;
    private final Context ctx;
    private final List<Object> items;
    private final RecyclerView rv;
    public final Map<String, Object> answers = new LinkedHashMap<>();
    private final Map<String, List<Map<String, Object>>> repeatAnswers = new HashMap<>();

    public interface LocationPickListener {
        void onPick(String questionId);
    }

    private LocationPickListener locationPickListener;

    public void setLocationPickListener(LocationPickListener l) {
        this.locationPickListener = l;
    }

    public FormAdapter(Context ctx, List<Object> items, RecyclerView rv) {
        this.ctx = ctx;
        this.items = items;
        this.rv = rv;
    }

    @Override
    public int getItemViewType(int pos) {
        Object o = items.get(pos);
        if (o instanceof String) return TYPE_SECTION;
        SurveyResponse.Question q = (SurveyResponse.Question) o;
        String t = q.normalizedType();
        if (t.startsWith("text")) return TYPE_TEXT;
        if (t.startsWith("number")) return TYPE_NUMBER;
        if (t.startsWith("dropdown")) return TYPE_DROPDOWN;
        if (t.startsWith("select") || t.startsWith("select_multiple") || t.startsWith("multiselect"))
            return TYPE_MULTI;
        if (t.startsWith("repeat")) return TYPE_REPEAT;
        if (t.startsWith("location") || t.startsWith("map")) return TYPE_LOCATION;
        return TYPE_TEXT;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(ctx);
        if (viewType == TYPE_SECTION)
            return new SectionVH(inf.inflate(R.layout.item_section, parent, false));
        if (viewType == TYPE_TEXT)
            return new TextVH(inf.inflate(R.layout.item_question_text, parent, false));
        if (viewType == TYPE_NUMBER)
            return new NumberVH(inf.inflate(R.layout.item_question_number, parent, false));
        if (viewType == TYPE_DROPDOWN)
            return new DropdownVH(inf.inflate(R.layout.item_question_dropdown, parent, false));
        if (viewType == TYPE_MULTI)
            return new MultiVH(inf.inflate(R.layout.item_question_multiselect, parent, false));
        if (viewType == TYPE_LOCATION)
            return new LocationVH(inf.inflate(R.layout.item_question_location, parent, false));

        return new RepeatVH(inf.inflate(R.layout.item_question_repeat, parent, false));
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder vh, int position) {
        Object o = items.get(position);
        if (vh instanceof SectionVH) {
            ((SectionVH) vh).tv.setText((String) o);
            return;
        }
        SurveyResponse.Question q = (SurveyResponse.Question) o;
        boolean visible = shouldBeVisible(q);
        vh.itemView.setVisibility(visible ? View.VISIBLE : View.GONE);

        if (vh instanceof TextVH) {
            TextVH h = (TextVH) vh;
            h.tv.setText(q.questionText);
            h.hint.setText(q.hintText == null ? "" : q.hintText);
            // remove old watcher
            if (h.et.getTag() instanceof TextWatcher)
                h.et.removeTextChangedListener((TextWatcher) h.et.getTag());
            Object prev = answers.get(q.questionId);
            h.et.setText(prev == null ? "" : String.valueOf(prev));
            TextWatcher tw = new SimpleWatcher(s -> {
                answers.put(q.questionId, s);
                notifyVisibility();
            });
            h.et.addTextChangedListener(tw);
            h.et.setTag(tw);
            return;
        }

        if (vh instanceof NumberVH) {
            NumberVH h = (NumberVH) vh;
            h.tv.setText(q.questionText);
            h.hint.setText(q.hintText == null ? "" : q.hintText);
            if (h.et.getTag() instanceof TextWatcher)
                h.et.removeTextChangedListener((TextWatcher) h.et.getTag());
            Object prev = answers.get(q.questionId);
            h.et.setText(prev == null ? "" : String.valueOf(prev));
            TextWatcher tw = new SimpleWatcher(s -> {
                if (s.trim().isEmpty()) answers.put(q.questionId, null);
                else {
                    try {
                        answers.put(q.questionId, Double.parseDouble(s));
                    } catch (Exception ex) {
                        answers.put(q.questionId, s);
                    }
                }
                notifyVisibility();
            });
            h.et.addTextChangedListener(tw);
            h.et.setTag(tw);
            return;
        }

        if (vh instanceof DropdownVH) {
            DropdownVH h = (DropdownVH) vh;
            h.tv.setText(q.questionText);
            h.hint.setText(q.hintText == null ? "" : q.hintText);
            List<String> opts = q.options == null ? Collections.emptyList() : q.options;
            List<String> data = new ArrayList<>();
            data.add("-- Select --");
            data.addAll(opts);
            ArrayAdapter<String> aa = new ArrayAdapter<>(ctx, R.layout.spinner_item, data);
            aa.setDropDownViewResource(R.layout.spinner_dropdown_item);
            h.spinner.setAdapter(aa);
            h.spinner.setOnItemSelectedListener(null);

            Object prev = answers.get(q.questionId);
            if (prev != null) {
                int p = data.indexOf(String.valueOf(prev));
                h.spinner.setSelection(p >= 0 ? p : 0, false);
            } else h.spinner.setSelection(0, false);
            h.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                    if (pos == 0) answers.put(q.questionId, null);
                    else answers.put(q.questionId, data.get(pos));
                    notifyVisibility();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
            return;
        }

        if (vh instanceof MultiVH) {
            MultiVH h = (MultiVH) vh;
            h.tv.setText(q.questionText);
            h.hint.setText(q.hintText == null ? "" : q.hintText);
            h.container.removeAllViews();
            List<String> opts = q.options == null ? Collections.emptyList() : q.options;
            Set<String> prevSet = new HashSet<>();
            Object pv = answers.get(q.questionId);
            if (pv instanceof List) for (Object it : (List) pv) prevSet.add(String.valueOf(it));
            for (String opt : opts) {
                CheckBox cb = new CheckBox(ctx);
                cb.setText(opt);
                cb.setChecked(prevSet.contains(opt));
                cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    List<String> list = (List<String>) answers.computeIfAbsent(q.questionId, k -> new ArrayList<>());
                    if (isChecked) {
                        if (!list.contains(opt)) list.add(opt);
                    } else list.remove(opt);
                    notifyVisibility();
                });
                h.container.addView(cb);
            }
            return;
        }

        if (vh instanceof RepeatVH) {
            RepeatVH h = (RepeatVH) vh;
            h.tv.setText(q.questionText);
            h.instances.removeAllViews();
            repeatAnswers.putIfAbsent(q.questionId, new ArrayList<>());
            List<Map<String, Object>> insts = repeatAnswers.get(q.questionId);
            if (insts.size() == 0) insts.add(new LinkedHashMap<>());
            for (int i = 0; i < insts.size(); i++) {
                Map<String, Object> inst = insts.get(i);
                LinearLayout v = new LinearLayout(ctx);
                v.setOrientation(LinearLayout.VERTICAL);
                TextView lab = new TextView(ctx);
                lab.setText("Instance " + (i + 1));
                v.addView(lab);
                if (q.subQuestions != null) {
                    for (SurveyResponse.Question sub : q.subQuestions) {
                        TextView l = new TextView(ctx);
                        l.setText(sub.questionText);
                        v.addView(l);
                        EditText et = new EditText(ctx);
                        Object prev = inst.get(sub.questionId);
                        et.setText(prev == null ? "" : String.valueOf(prev));
                        // attach watcher
                        TextWatcher tw = new SimpleWatcher(s -> inst.put(sub.questionId, s));
                        et.addTextChangedListener(tw);
                        v.addView(et);
                    }
                }
                h.instances.addView(v);
            }

            h.btnAdd.setOnClickListener(x -> {
                repeatAnswers.get(q.questionId).add(new LinkedHashMap<>());
                notifyItemChanged(items.indexOf(q));
            });

            h.btnRemove.setOnClickListener(x -> {
                List<Map<String, Object>> L = repeatAnswers.get(q.questionId);
                if (L != null && L.size() > 0) {
                    L.remove(L.size() - 1);
                    notifyItemChanged(items.indexOf(q));
                }
            });
            return;
        }

        if (vh instanceof LocationVH) {
            LocationVH h = (LocationVH) vh;
            h.tv.setText(q.questionText);

            Object prev = answers.get(q.questionId);
            if (prev instanceof Map) {
                Map<String, Object> m = (Map<String, Object>) prev;
                Double lat = (Double) m.get("lat");
                Double lng = (Double) m.get("lng");
                if (lat != null && lng != null)
                    h.latLng.setText("Lat: " + lat + ", Lng: " + lng);
                else
                    h.latLng.setText("Lat: -- , Lng: --");
            } else {
                h.latLng.setText("Lat: -- , Lng: --");
            }

            h.btnPick.setOnClickListener(v -> {
                if (locationPickListener != null)
                    locationPickListener.onPick(q.questionId);
            });

            return;
        }
    }

    private void notifyVisibility() {
        rv.post(this::notifyDataSetChanged);
    }

    private boolean shouldBeVisible(SurveyResponse.Question q) {
        SurveyResponse.VisibilityLogic v = q.visibilityLogic;
        if (v == null || !v.enabled) return true;
        Object val = answers.get(v.targetQuestion);
        if (val == null) return false;
        if (v.condition == null || v.condition.equalsIgnoreCase("equals"))
            return String.valueOf(val).equalsIgnoreCase(v.value);
        return true;
    }

    public boolean validateAll(List<String> outErrors) {
        outErrors.clear();
        for (Object o : items) {
            if (!(o instanceof SurveyResponse.Question)) continue;
            SurveyResponse.Question q = (SurveyResponse.Question) o;
            if (!shouldBeVisible(q)) continue;
            if (q.normalizedType().startsWith("repeat")) {
                List<Map<String, Object>> inst = repeatAnswers.get(q.questionId);
                if (inst == null) continue;
                for (Map<String, Object> m : inst) {
                    if (q.subQuestions != null) for (SurveyResponse.Question sub : q.subQuestions) {
                        if (sub.required() && (m.get(sub.questionId) == null || String.valueOf(m.get(sub.questionId)).trim().isEmpty()))
                            outErrors.add(sub.questionText + " required");
                    }
                }
                continue;
            }
            if (q.required() && (answers.get(q.questionId) == null || String.valueOf(answers.get(q.questionId)).trim().isEmpty()))
                outErrors.add(q.questionText + " required");
            if (q.validationRules != null && q.validationRules.get("type") != null) {
                String t = String.valueOf(q.validationRules.get("type"));
                if ("range".equalsIgnoreCase(t) && answers.get(q.questionId) != null) {
                    try {
                        double val = Double.parseDouble(String.valueOf(answers.get(q.questionId)));
                        double min = q.validationRules.get("min") == null ? Double.NEGATIVE_INFINITY : Double.parseDouble(String.valueOf(q.validationRules.get("min")));
                        double max = q.validationRules.get("max") == null ? Double.POSITIVE_INFINITY : Double.parseDouble(String.valueOf(q.validationRules.get("max")));
                        if (val < min || val > max)
                            outErrors.add(q.questionText + " must be between " + min + " and " + max);
                    } catch (Exception ex) {
                        outErrors.add(q.questionText + " invalid number");
                    }
                }
            }
        }
        return outErrors.isEmpty();
    }

    public Map<String, Object> collectAnswers() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.putAll(answers);
        for (Map.Entry<String, List<Map<String, Object>>> e : repeatAnswers.entrySet())
            out.put(e.getKey(), e.getValue());
        return out;
    }

    // ViewHolders
    static class SectionVH extends RecyclerView.ViewHolder {
        TextView tv;

        SectionVH(View v) {
            super(v);
            tv = v.findViewById(R.id.tvSectionTitle);
        }
    }

    static class TextVH extends RecyclerView.ViewHolder {
        TextView tv, hint;
        EditText et;

        TextVH(View v) {
            super(v);
            tv = v.findViewById(R.id.tvQuestion);
            et = v.findViewById(R.id.etAnswer);
            hint = v.findViewById(R.id.tvHint);
        }
    }

    static class NumberVH extends RecyclerView.ViewHolder {
        TextView tv, hint;
        EditText et;

        NumberVH(View v) {
            super(v);
            tv = v.findViewById(R.id.tvQuestion);
            et = v.findViewById(R.id.etNumber);
            hint = v.findViewById(R.id.tvHint);
        }
    }

    static class DropdownVH extends RecyclerView.ViewHolder {
        TextView tv, hint;
        Spinner spinner;

        DropdownVH(View v) {
            super(v);
            tv = v.findViewById(R.id.tvQuestion);
            spinner = v.findViewById(R.id.spinner);
            hint = v.findViewById(R.id.tvHint);
        }
    }

    static class MultiVH extends RecyclerView.ViewHolder {
        TextView tv, hint;
        LinearLayout container;

        MultiVH(View v) {
            super(v);
            tv = v.findViewById(R.id.tvQuestion);
            container = v.findViewById(R.id.checkboxContainer);
            hint = v.findViewById(R.id.tvHint);
        }
    }

    static class RepeatVH extends RecyclerView.ViewHolder {
        TextView tv;
        LinearLayout instances;
        Button btnAdd, btnRemove;

        RepeatVH(View v) {
            super(v);
            tv = v.findViewById(R.id.tvQuestion);
            instances = v.findViewById(R.id.repeatInstances);
            btnAdd = v.findViewById(R.id.btnAddInstance);
            btnRemove = v.findViewById(R.id.btnRemoveInstance);
        }
    }

    static class LocationVH extends RecyclerView.ViewHolder {
        TextView tv, latLng;
        Button btnPick;

        LocationVH(View v) {
            super(v);
            tv = v.findViewById(R.id.tvQuestion);
            latLng = v.findViewById(R.id.tvLatLng);
            btnPick = v.findViewById(R.id.btnPickLocation);
        }
    }


    static class SimpleWatcher implements TextWatcher {
        private final java.util.function.Consumer<String> cb;

        SimpleWatcher(java.util.function.Consumer<String> cb) {
            this.cb = cb;
        }

        public void beforeTextChanged(CharSequence s, int a, int b, int c) {
        }

        public void onTextChanged(CharSequence s, int a, int b, int c) {
        }

        public void afterTextChanged(Editable s) {
            cb.accept(s.toString());
        }
    }
}
