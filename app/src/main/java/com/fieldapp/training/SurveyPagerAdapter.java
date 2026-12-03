package com.fieldapp.training;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SurveyPagerAdapter extends FragmentStateAdapter {

    private final List<PageModel> pages;
    private final Map<Integer, SurveyPageFragment> map = new HashMap<>();

    public SurveyPagerAdapter(@NonNull FragmentActivity fa, List<PageModel> pages) {
        super(fa);
        this.pages = pages;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        SurveyPageFragment f = SurveyPageFragment.newInstance(position, pages.get(position));
        map.put(position, f);
        return f;
    }

    @Override
    public int getItemCount() {
        return pages.size();
    }

    public Map<String, Object> collectAllAnswers() {
        Map<String, Object> out = new LinkedHashMap<>();
        for (SurveyPageFragment f : map.values()) {
            if (f != null) out.putAll(f.collectAnswers());
        }
        return out;
    }
}
