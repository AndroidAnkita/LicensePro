package com.example.licensebridge.adapter;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    Context context;
    ArrayList<LicenseHistory> historyList;
    String userId;
    Dialog dialog;
    int expendedPosition = -1;
    public HistoryAdapter(Context context, ArrayList<LicenseHistory> historyList,String userId,Dialog dialog) {
        this.context = context;
        this.historyList = historyList;
        this.userId = userId;
        this.dialog=dialog;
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

        if("cancelled".equals(history.status)){
            holder.firmwareContainer.setVisibility(position == expendedPosition ? View.VISIBLE : View.GONE);
        }
        else if(history.isExpired()){
            holder.firmwareContainer.setVisibility(position == expendedPosition ? View.VISIBLE : View.GONE);
        }else {
            //Active - default open
            if(expendedPosition == -1)
            {
                expendedPosition = position;
            }
            holder.firmwareContainer.setVisibility(position==expendedPosition ? View.VISIBLE : View.GONE);
        }

        if(position == expendedPosition){
            holder.firmwareContainer.setVisibility(View.VISIBLE);
            holder.txtFirmwareToggle.setText("Firmware ▲");
        }else {
            holder.firmwareContainer.setVisibility(View.GONE);
            holder.txtFirmwareToggle.setText("Firmware ▼");
        }

        Log.d("USERID==",userId);
        holder.firmwareContainer.removeAllViews();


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
                if(expendedPosition == position){
                    expendedPosition = -1;
                }else {
                    expendedPosition = position;
                }
                notifyDataSetChanged();
            });

        } else {
            holder.txtFirmwareToggle.setVisibility(View.GONE);
        }


        if("cancelled".equals(history.status)){
            holder.txtStatus.setText("Cancelled");
            holder.txtStatus.setBackgroundResource(R.drawable.bg_status_closed);
            holder.txtDays.setTextColor(Color.parseColor("#D32F2F"));

        }
        else if(history.isExpired()){
            holder.txtStatus.setText("Closed");
            holder.txtStatus.setBackgroundResource(R.drawable.bg_status_closed);
            holder.txtDays.setTextColor(Color.parseColor("#D32F2F"));
        }else {
            holder.txtStatus.setText("Active");
            holder.txtStatus.setBackgroundResource(R.drawable.bg_status_active);
            holder.txtDays.setTextColor(Color.parseColor("#4CAF50"));
        }

        if(position == 0 && !"cancelled".equals(history.status)){
            holder.imgdeleteHistory.setVisibility(View.VISIBLE);
        }else {
            holder.imgdeleteHistory.setVisibility(View.INVISIBLE );
        }


//        holder.imgdeleteHistory.setOnClickListener(v -> {
//            int pos =holder.getAdapterPosition();
//            if(pos==RecyclerView.NO_POSITION)return;
//            LicenseHistory licenseHistory= historyList.get(pos);
//            if(licenseHistory.key == null){
//                Toast.makeText(context, "Key is null", Toast.LENGTH_SHORT).show();
//                return;
//            }
//            DatabaseReference ref=FirebaseDatabase.getInstance().getReference();
//            //select history delete
//            ref.child("license_history")
//                    .child(userId)
//                    .child(licenseHistory.key)
//                    .removeValue()
//                    .addOnSuccessListener(unused -> {
//                        historyList.remove(pos);
//                        notifyItemRemoved(pos);
//                        if(dialog!=null && dialog.isShowing()){
//                            dialog.dismiss();
//                        }
//                        //check remaining history
//                        ref.child("license_history")
//                                .child(userId)
//                                .addListenerForSingleValueEvent(new ValueEventListener() {
//                                    @Override
//                                    public void onDataChange(@NonNull DataSnapshot snapshot) {
//                                        if(!snapshot.exists()){
//                                            ref.child("license_requests")
//                                                    .child(userId)
//                                                    .removeValue();
//                                            Log.d("DELETE","All history deleted");
//                                        }else {
//
//                                        }
//                                    }
//                                    @Override
//                                    public void onCancelled(@NonNull DatabaseError error) {
//                                        Toast.makeText(context, "History Deleted", Toast.LENGTH_SHORT).show();
//
//                                    }
//                                });
//                    });
//        });

        holder.imgdeleteHistory.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            LicenseHistory licenseHistory = historyList.get(pos);
            showCancelDialog(licenseHistory, pos);
        });


    }
    private void showCancelDialog(LicenseHistory history, int position) {

        Dialog dialogBox = new Dialog(context);
        dialogBox.setContentView(R.layout.dialog_delete_confirm);

        if (dialogBox.getWindow() != null) {
            dialogBox.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialogBox.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        CheckBox checkConfirm = dialogBox.findViewById(R.id.checkConfirm);
        TextView btnYes = dialogBox.findViewById(R.id.btnYes);
        TextView btnNo = dialogBox.findViewById(R.id.btnNo);

        btnYes.setVisibility(View.GONE);

        checkConfirm.setOnCheckedChangeListener((buttonView, isChecked) -> {
            btnYes.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        btnNo.setOnClickListener(v -> dialogBox.dismiss());
        btnYes.setOnClickListener(v -> {
            String todayDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference();

            // Update history cancel mark
            ref.child("license_history")
                    .child(userId)
                    .child(history.key)
                    .child("status")
                    .setValue("cancelled");

            //  Update main request
            HashMap<String, Object> map = new HashMap<>();
            map.put("status", "cancelled");
            map.put("expiry_date", todayDate);
            ref.child("license_requests")
                    .child(userId)
                    .updateChildren(map);
            history.status = "cancelled";
            expendedPosition = -1;
            Toast.makeText(context, "License Cancelled", Toast.LENGTH_SHORT).show();
            dialogBox.dismiss();
            notifyItemChanged(position);
        });

        dialogBox.show();
    }
    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtDays, txtDate,txtFirmwareToggle,txtStatus;
        FlexboxLayout firmwareContainer;
        ImageView imgdeleteHistory;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtDays = itemView.findViewById(R.id.txtDays);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtFirmwareToggle = itemView.findViewById(R.id.txtFirmwareToggle);
            firmwareContainer = itemView.findViewById(R.id.firmwareContainer);
            imgdeleteHistory = itemView.findViewById(R.id.imgdeleteHistory);
        }
    }
}