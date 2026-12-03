package com.fieldapp.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.fieldapp.R;
import com.fieldapp.database.FarmerEntity;
import com.fieldapp.ui.AddFarmerActivity;

import java.util.List;

public class FarmerAdapter extends RecyclerView.Adapter<FarmerAdapter.ViewHolder> {
    private List<FarmerEntity> farmerList;

    public FarmerAdapter(List<FarmerEntity> farmerList) {
        this.farmerList = farmerList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView farmer_name, farmer_farm, tvNo, tvDate;
        ImageView ivStatus;

        public ViewHolder(View view) {
            super(view);
            tvNo = view.findViewById(R.id.tvNo);
            tvDate = view.findViewById(R.id.tvDate);
            farmer_name = view.findViewById(R.id.farmer_name);
            farmer_farm = view.findViewById(R.id.farmer_farm);
            ivStatus = view.findViewById(R.id.ivStatus);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.farmer_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        FarmerEntity farmer = farmerList.get(position);

        holder.tvDate.setText("" + farmer.created);
        holder.tvNo.setText("" + (position + 1) + ". ");
        holder.farmer_name.setText(farmer.farmerName);
        holder.farmer_farm.setText(" (" + farmer.phoneNumber + ") ");

        if (farmer.isSync.equalsIgnoreCase("1")) {
            holder.ivStatus.setImageResource(R.mipmap.greentick);
        } else {
            holder.ivStatus.setImageResource(R.mipmap.clock_01);
            if (farmer.status.equals("0")) {
                holder.ivStatus.setImageResource(R.mipmap.edit);
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(holder.itemView.getContext(), AddFarmerActivity.class);
                        intent.putExtra("fphone", farmer.farmer_phone_number);
                        intent.putExtra("phone", farmer.phoneNumber);
                        intent.putExtra("name", farmer.farmerName);
                        intent.putExtra("field_id", farmer.field_id);
                        holder.itemView.getContext().startActivity(intent);
                    }
                });
            }
        }

    }

    @Override
    public int getItemCount() {
        return farmerList.size();
    }
}
