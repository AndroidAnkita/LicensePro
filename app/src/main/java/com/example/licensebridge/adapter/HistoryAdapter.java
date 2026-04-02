package com.example.licensebridge.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.licensebridge.R;
import com.example.licensebridge.model.LicenseHistory;

import java.util.ArrayList;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    Context context;
    ArrayList<LicenseHistory> historyList;

    public HistoryAdapter(Context context, ArrayList<LicenseHistory> historyList) {
        this.context = context;
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LicenseHistory history = historyList.get(position);
        holder.txtDays.setText(history.days + " Days");
        holder.txtDate.setText(history.date);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtDays, txtDate;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDays = itemView.findViewById(R.id.txtDays);
            txtDate = itemView.findViewById(R.id.txtDate);
        }
    }
}