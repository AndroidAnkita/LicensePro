package com.example.licensebridge.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.licensebridge.R;
import com.example.licensebridge.model.LicenseHistory;
import com.google.android.flexbox.FlexboxLayout;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    Context context;
    ArrayList<LicenseHistory> historyList;
    String userId;

    public HistoryAdapter(Context context, ArrayList<LicenseHistory> historyList,String userId) {
        this.context = context;
        this.historyList = historyList;
        this.userId = userId;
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

        holder.firmwareContainer.removeAllViews();
        holder.firmwareContainer.setVisibility(View.GONE);

        if (history.firmware != null && !history.firmware.isEmpty()) {

            for (String fw : history.firmware) {

                TextView chip = new TextView(context);
                chip.setText(fw.replace("Firmware_ ", "F"));
                chip.setTextSize(12);
                chip.setTextColor(Color.parseColor("#000000"));
                chip.setPadding(24, 10, 24, 10);
                chip.setBackgroundResource(R.drawable.big_chip);
                chip.setTypeface(null, Typeface.BOLD);

                FlexboxLayout.LayoutParams params =
                        new FlexboxLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);

                params.setMargins(8, 6, 8, 6);
                chip.setLayoutParams(params);

                holder.firmwareContainer.addView(chip);
            }

            holder.txtFirmwareToggle.setOnClickListener(v -> {
                if (holder.firmwareContainer.getVisibility() == View.GONE) {
                    holder.firmwareContainer.setVisibility(View.VISIBLE);
                    holder.txtFirmwareToggle.setText("Firmware ▲");
                } else {
                    holder.firmwareContainer.setVisibility(View.GONE);
                    holder.txtFirmwareToggle.setText("Firmware ▼");
                }
            });

        } else {
            holder.txtFirmwareToggle.setVisibility(View.GONE);
        }

//        holder.imgdeleteHistory.setOnClickListener(v -> {
//
//            int pos = holder.getAdapterPosition();
//            if (pos == RecyclerView.NO_POSITION) return;
//            LicenseHistory licenseHistory = historyList.get(pos);
//            DatabaseReference ref = FirebaseDatabase.getInstance()
//                    .getReference("license_history")
//                    .child(userId)
//                    .child(licenseHistory.key);
//
//            ref.removeValue().addOnSuccessListener(unused -> {
//
//                historyList.remove(pos);
//                notifyItemRemoved(pos);
//
//                Toast.makeText(context, "History Deleted", Toast.LENGTH_SHORT).show();
//                Log.d("DELETE_PATH", userId + " / " + licenseHistory.key);
//            });
//        });
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtDays, txtDate,txtFirmwareToggle;
        FlexboxLayout firmwareContainer;
       // ImageView imgdeleteHistory;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDays = itemView.findViewById(R.id.txtDays);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtFirmwareToggle = itemView.findViewById(R.id.txtFirmwareToggle);
            firmwareContainer = itemView.findViewById(R.id.firmwareContainer);
           // imgdeleteHistory = itemView.findViewById(R.id.imgdeleteHistory);
        }
    }
}