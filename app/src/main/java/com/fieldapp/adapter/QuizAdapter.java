package com.fieldapp.adapter;

import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.R;
import com.fieldapp.data.QuizQuestion;

import java.util.List;

public class QuizAdapter extends RecyclerView.Adapter<QuizAdapter.QuizViewHolder> {

    private List<QuizQuestion> questionList;

    public QuizAdapter(List<QuizQuestion> questionList) {
        this.questionList = questionList;
    }

    @NonNull
    @Override
    public QuizViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.quiz_option, parent, false);
        return new QuizViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuizViewHolder holder, int position) {
        QuizQuestion question = questionList.get(position);
        holder.tvQuestion.setText((position + 1) + ". " + question.question);

        holder.radioGroup.removeAllViews();

        for (int i = 0; i < question.options.size(); i++) {
            RadioButton radioButton = new RadioButton(holder.itemView.getContext());
            radioButton.setText(question.options.get(i));
            radioButton.setId(i);
            radioButton.setBackgroundResource(R.drawable.round);
            radioButton.setGravity(Gravity.LEFT);
            radioButton.setPadding(9, 15, 9, 15);
            radioButton.setTextSize(15);

            RadioGroup.LayoutParams params = new RadioGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 9, 0, 9); // optional margin
            radioButton.setLayoutParams(params);

            // Set checked state
            radioButton.setChecked(i == question.selectedAnswerIndex);

            // After submit, highlight correct and incorrect
            if (question.isSubmitted) {
                radioButton.setEnabled(false); // disable all options

                if (i == question.correctAnswerIndex) {
                    // ✅ correct answer
                    radioButton.setTextColor(Color.parseColor("#2E7D32")); // Green
                    radioButton.setBackgroundResource(R.drawable.rounded_green_border_light);
                } else if (i == question.selectedAnswerIndex) {
                    // ❌ wrong selected
                    radioButton.setTextColor(Color.parseColor("#C62828")); // Red
                    radioButton.setBackgroundResource(R.drawable.rounded_view_red);
                } else {
                    radioButton.setTextColor(Color.GRAY);
                }
            }

            holder.radioGroup.addView(radioButton);
        }

        // Set listener only if not submitted
        if (!question.isSubmitted) {
            holder.radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
                question.selectedAnswerIndex = checkedId;
            });
        }
    }

    @Override
    public int getItemCount() {
        return questionList.size();
    }

    static class QuizViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestion;
        RadioGroup radioGroup;

        public QuizViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            radioGroup = itemView.findViewById(R.id.radioGroupOptions);
        }
    }
}

