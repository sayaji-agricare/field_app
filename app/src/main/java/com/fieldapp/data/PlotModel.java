package com.fieldapp.data;

import java.util.ArrayList;
import java.util.List;

public class PlotModel {
    public String surveyNo;
    public String plotName;
    public String fieldAcreage;
    public String unit;
    public String remark;
    public List<CropModel> crops = new ArrayList<>();
}
