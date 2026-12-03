package com.fieldapp.training;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class JsonLoader {

    public static String loadJSONFromAsset(Context ctx, String fileName) throws IOException {
        InputStream is = ctx.getAssets().open(fileName);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int nRead;

        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        buffer.flush();
        return buffer.toString("UTF-8");
    }


    public static SurveyModel loadSurvey(Context ctx, String assetFile) throws IOException, JSONException {

        // ✅ Read JSON using Android-safe code
        String json = loadJSONFromAsset(ctx, assetFile);

        JSONObject root = new JSONObject(json);

        SurveyModel survey = new SurveyModel();
        JSONArray pagesArr = root.getJSONArray("pages");

        for (int i = 0; i < pagesArr.length(); i++) {
            JSONObject pObj = pagesArr.getJSONObject(i);

            PageModel page = new PageModel();
            page.title = pObj.optString("title");

            JSONArray qArr = pObj.getJSONArray("questions");
            for (int j = 0; j < qArr.length(); j++) {
                JSONObject qObj = qArr.getJSONObject(j);
                QuestionModel q = new QuestionModel();

                q.type = qObj.getString("type");
                q.name = qObj.getString("name");
                q.label = qObj.getString("label");

                if (qObj.has("options")) {
                    JSONArray optArr = qObj.getJSONArray("options");
                    for (int k = 0; k < optArr.length(); k++) {
                        q.options.add(optArr.getString(k));
                    }
                }

                page.questions.add(q);
            }

            survey.pages.add(page);
        }

        return survey;
    }

}
