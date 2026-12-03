package com.fieldapp.ui;

import static com.fieldapp.FieldApp.sharedPreferences;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.FieldApp;
import com.fieldapp.R;
import com.fieldapp.adapter.QuizAdapter;
import com.fieldapp.controller.Constants;
import com.fieldapp.controller.Functions;
import com.fieldapp.controller.LocaleManager;
import com.fieldapp.controller.SharedPreferencesUtils;
import com.fieldapp.data.QuizQuestion;
import com.fieldapp.services.RetrofitClient;
import com.fieldapp.utilities.InternetConnection;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizActivity extends AppCompatActivity {

    RecyclerView rcvQuiz;
    QuizAdapter adapter;
    Button btnSubmit, next_btn;
    List<QuizQuestion> quizQuestions;
    boolean allAnswered = true;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Functions.setLocale(QuizActivity.this, FieldApp.getDefaultLanguage());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        findViewById(R.id.imgBack).setOnClickListener(v -> {
            finish();
        });

        rcvQuiz = findViewById(R.id.rcvQuiz);
        btnSubmit = findViewById(R.id.submit_btn);
        next_btn = findViewById(R.id.next_btn);

        String masterData = sharedPreferences.getString(Constants.SharedPreference_Master_DATA, "");
        if (TextUtils.isEmpty(masterData)) {
            getMasterData();
        } else {
            setQuizList();
        }

        btnSubmit.setOnClickListener(v -> {
            for (QuizQuestion q : quizQuestions) {
                if (q.selectedAnswerIndex == -1) {
                    allAnswered = false;
                    break;
                } else {
                    allAnswered = true;
                }
            }

            if (allAnswered) {
                int correctCount = 0;
                for (QuizQuestion q : quizQuestions) {
                    if (q.selectedAnswerIndex == q.correctAnswerIndex) {
                        correctCount++;
                    }
                    q.isSubmitted = true;
                }
                btnSubmit.setVisibility(View.GONE);
                next_btn.setVisibility(View.VISIBLE);
            } else {
                Toast.makeText(QuizActivity.this, R.string.str_please_answer_all_questions_before_submitting, Toast.LENGTH_SHORT).show();
                return;
            }
            adapter.notifyDataSetChanged();
        });

        next_btn.setOnClickListener(v -> {
            startActivity(new Intent(QuizActivity.this, DashboardActivity.class));
            finish();
        });
    }

    void setQuizList() {
        try {
            quizQuestions = new ArrayList<>();
            JSONObject root = new JSONObject(sharedPreferences.getString(Constants.SharedPreference_Master_DATA, ""));
            JSONArray quizArray = root.getJSONArray("tutorial_quiz");
            for (int i = 0; i < quizArray.length(); i++) {
                JSONObject item = quizArray.getJSONObject(i);

                QuizQuestion question = new QuizQuestion();
                question.question = item.getString("question");
                JSONArray optionsArray = item.getJSONArray("options");
                question.options = new ArrayList<>();
                for (int j = 0; j < optionsArray.length(); j++) {
                    question.options.add(optionsArray.getString(j));
                }
                question.correctAnswerIndex = item.getInt("correct_answer");

                quizQuestions.add(question);
            }

//            quizQuestions = getSampleQuestions();
            adapter = new QuizAdapter(quizQuestions);
            rcvQuiz.setLayoutManager(new LinearLayoutManager(this));
            rcvQuiz.setAdapter(adapter);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    void getMasterData() {
        try {
            if (InternetConnection.checkConnection(QuizActivity.this)) {
                RetrofitClient.getInstance().getApi().getMasterData(FieldApp.getDefaultLanguage(), FieldApp.getAppVersion(),
                        Functions.getDeviceid(this), FieldApp.getUserId(), "0").enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        try {
                            if (!TextUtils.isEmpty(response.toString()) && response != null) {
                                String responseStr = response.body().string();
                                if (!TextUtils.isEmpty(responseStr)) {
                                    JSONObject jb = new JSONObject(responseStr);
                                    if (jb != null && jb.length() > 0) {
                                        JSONObject jData = jb.optJSONObject("data");
                                        if (jData != null && jData.length() > 0) {
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Master_Data_Version, "" + jData.optString("master_data_version"));
                                            SharedPreferencesUtils.storeStateOfString(sharedPreferences, Constants.SharedPreference_Master_DATA, "" + jData);
                                            setQuizList();
                                        }
                                    }
                                }
                            }
                        } catch (Exception exception) {
                            exception.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
