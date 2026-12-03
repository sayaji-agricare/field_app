package com.fieldapp.market;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class APMCMain {

    @SerializedName("success")
    private boolean success;

    @SerializedName("total")
    private int total;

    @SerializedName("count")
    private int count;

    @SerializedName("limit")
    private int limit;

    @SerializedName("offset")
    private int offset;

    @SerializedName("records")
    private List<Record> records;

    public boolean isSuccess() {
        return success;
    }

    public int getTotal() {
        return total;
    }

    public int getCount() {
        return count;
    }

    public int getLimit() {
        return limit;
    }

    public int getOffset() {
        return offset;
    }

    public List<Record> getRecords() {
        return records;
    }

    public static class Record {
        @SerializedName("state")
        private String state;

        @SerializedName("district")
        private String district;

        @SerializedName("market")
        private String market;

        @SerializedName("commodity")
        private String commodity;

        @SerializedName("variety")
        private String variety;

        @SerializedName("arrival_date")
        private String arrivalDate;

        @SerializedName("min_price")
        private String minPrice;

        @SerializedName("max_price")
        private String maxPrice;

        @SerializedName("modal_price")
        private String modalPrice;

        public String getState() {
            return state;
        }

        public String getDistrict() {
            return district;
        }

        public String getMarket() {
            return market;
        }

        public String getCommodity() {
            return commodity;
        }

        public String getVariety() {
            return variety;
        }

        public String getArrivalDate() {
            return arrivalDate;
        }

        public String getMinPrice() {
            return minPrice;
        }

        public String getMaxPrice() {
            return maxPrice;
        }

        public String getModalPrice() {
            return modalPrice;
        }
    }
}
