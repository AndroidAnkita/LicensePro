package com.example.licensebridge.adapter;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.licensebridge.R;
import com.example.licensebridge.model.LicenseHistory;
import com.example.licensebridge.model.LicenseRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;


public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {
    Context context;
    ArrayList<String>userId;
    ArrayList<LicenseRequest>requestArrayList;
    DatabaseReference reference;

    public RequestAdapter(Context context,ArrayList<String>userId,ArrayList<LicenseRequest>requestArrayList,DatabaseReference reference){
        this.context=context;
        this.userId=userId;
        this.requestArrayList=requestArrayList;
        this.reference=reference;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.item_request,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestAdapter.ViewHolder holder, int position) {
        String userIds = userId.get(position);
        LicenseRequest request = requestArrayList.get(position);
        holder.txtName.setText(request.name);
        holder.txtMobile.setText(request.mobile);
        //holder.itemView.setOnClickListener(v -> showDialog(userIds));
      //  holder.txtDays.setText("Days: " + request.response_days);
        if ("pending".equals(request.status)) {
            holder.txtStatusDays.setText("Request - Pending");
            holder.txtStatusDays.setTextColor(Color.parseColor("#D32F2F"));
            holder.itemView.setOnClickListener(v -> openDetailPage(userIds, request));
        } else {
           holder.txtStatusDays.setText("Approved (" + request.response_days + " Days)");
            holder.txtStatusDays.setTextColor(Color.parseColor("#2E7D32"));
            holder.itemView.setOnClickListener(v -> openDetailPage(userIds, request));
        }
    }

    private void showDialog(String userId) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_renewal);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        Button btn1 = dialog.findViewById(R.id.btn1);
        Button btn30 = dialog.findViewById(R.id.btn30);
        Button btn60 = dialog.findViewById(R.id.btn60);
        Button btn90 = dialog.findViewById(R.id.btn90);
        Button btn120 = dialog.findViewById(R.id.btn120);

        View dialogView = dialog.findViewById(android.R.id.content);
        Animation animation = AnimationUtils.loadAnimation(context, R.anim.dialog_scal);
        dialogView.startAnimation(animation);

        View.OnClickListener listener = v -> {
            int days = 0;
            if (v.getId() == R.id.btn1) days = 1;
            if (v.getId() == R.id.btn30) days = 30;
            if (v.getId() == R.id.btn60) days = 60;
            if (v.getId() == R.id.btn90) days = 90;
            if (v.getId() == R.id.btn120) days = 120;
            String expiryDate=getExpiryDate(days);
            HashMap<String, Object> map = new HashMap<>();
            map.put("status", "approved");
            map.put("response_days", days);
            map.put("expiry_date",expiryDate);
            reference.child(userId).updateChildren(map);
            //Push history
            String currentDate=new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
            HashMap<String,Object>historyMap=new HashMap<>();
            historyMap.put("days",(long)days);
            historyMap.put("date",currentDate);
            FirebaseDatabase.getInstance().getReference("license_history")
                            .child(userId)
                                    .push()
                                            .setValue(historyMap);
            dialog.dismiss();
        };

        btn30.setOnClickListener(listener);
        btn1.setOnClickListener(listener);
        btn60.setOnClickListener(listener);
        btn90.setOnClickListener(listener);
        btn120.setOnClickListener(listener);

        dialog.show();
    }

    private void openDetailPage(String userId, LicenseRequest request) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_detail);
        if(dialog.getWindow() !=null){
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        TextView txtName = dialog.findViewById(R.id.txtName);
        TextView txtMobile = dialog.findViewById(R.id.txtMobile);
        TextView txtexpirydate = dialog.findViewById(R.id.txtexpirydate);
        Button btnApprove = dialog.findViewById(R.id.btnApprove);
        Button btnDecline = dialog.findViewById(R.id.btnDecline);
        LinearLayout lnbutton = dialog.findViewById(R.id.lnbutton);
        RecyclerView historyRecycler = dialog.findViewById(R.id.historyRecycler);
        ArrayList<LicenseHistory> historyList = new ArrayList<>();
        HistoryAdapter historyAdapter = new HistoryAdapter(context, historyList);
        historyRecycler.setLayoutManager(new LinearLayoutManager(context));
        historyRecycler.setAdapter(historyAdapter);
        txtName.setText(request.name);
        txtMobile.setText(request.mobile);
        if("approved".equals(request.status))
        {
            lnbutton.setVisibility(View.GONE);
            String expiryDate=getExpiryDate(request.response_days);
            txtexpirydate.setText("Expiry Date:- "+expiryDate);
        }else {
            lnbutton.setVisibility(View.VISIBLE);
        }
        btnApprove.setOnClickListener(v -> {
            dialog.dismiss();
            showDialog(userId); // days popup
        });
        btnDecline.setOnClickListener(v -> {
            dialog.dismiss();
        });
        DatabaseReference historyRef = FirebaseDatabase
                .getInstance()
                .getReference("license_history")
                .child(userId);
        historyRef.addListenerForSingleValueEvent(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        historyList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            LicenseHistory history =
                                    data.getValue(LicenseHistory.class);
                            if (history != null) {
                                historyList.add(history);
                            }
                            Log.d("HISTORY_ITEM", "Days: " + history.days + " Date: " + history.date);
                        }
                        Collections.reverse(historyList); // latest first
                        Log.d("HISTORY_SIZE", "Total history: " + historyList.size());
                        historyAdapter.notifyDataSetChanged();
                    }
                    @Override
                    public void onCancelled(DatabaseError error) {}
                });
        dialog.show();
        dialog.getWindow().getAttributes().windowAnimations=android.R.style.Animation_Dialog;
    }

    @Override
    public int getItemCount() {
        return requestArrayList.size();
    }

    public static class  ViewHolder extends RecyclerView.ViewHolder{
        TextView txtName, txtMobile,txtStatusDays;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtMobile = itemView.findViewById(R.id.txtMobile);
            txtStatusDays = itemView.findViewById(R.id.txtStatusDays);

        }
        }

        private String getExpiryDate(int days){

            Calendar calendar=Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_YEAR,days);

            SimpleDateFormat sdf =new SimpleDateFormat("dd-MM-yyyy",Locale.getDefault());
            return sdf.format(calendar.getTime());
        }
}
