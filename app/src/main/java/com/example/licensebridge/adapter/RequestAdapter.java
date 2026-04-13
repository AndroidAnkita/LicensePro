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
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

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
        String  userIds = userId.get(position);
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

      /*  holder.imgdelete.setOnClickListener( v -> {
             userIds=userId.get(position);

            DatabaseReference databaseReference=FirebaseDatabase.getInstance().getReference();
            databaseReference.child("license_requests")
                    .child(userIds).removeValue();
            requestArrayList.remove(position);
            userId.remove(position);
            notifyItemRemoved(position);
        });*/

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
            dialog.dismiss();
            showFirmwareDialog(userId,days);

//            String expiryDate=getExpiryDate(days);
//            HashMap<String, Object> map = new HashMap<>();
//            map.put("status", "approved");
//            map.put("response_days", days);
//            map.put("expiry_date",expiryDate);
//            reference.child(userId).updateChildren(map);
//            //Push history
//            String currentDate=new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
//            HashMap<String,Object>historyMap=new HashMap<>();
//            historyMap.put("days",(long)days);
//            historyMap.put("date",currentDate);
//            FirebaseDatabase.getInstance().getReference("license_history")
//                    .child(userId)
//                    .push()
//                    .setValue(historyMap);
//            dialog.dismiss();
        };

        btn30.setOnClickListener(listener);
        btn1.setOnClickListener(listener);
        btn60.setOnClickListener(listener);
        btn90.setOnClickListener(listener);
        btn120.setOnClickListener(listener);

        dialog.show();
    }

    private void showFirmwareDialog(String userId, int days) {
        Dialog dialog=new Dialog(context);
        dialog.setContentView(R.layout.dialog_firmware);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        CheckBox cb1=dialog.findViewById(R.id.f1);
        CheckBox cb2=dialog.findViewById(R.id.f2);
        CheckBox cb3=dialog.findViewById(R.id.f3);
        CheckBox cb4=dialog.findViewById(R.id.f4);
        CheckBox cb5=dialog.findViewById(R.id.f5);
        CheckBox cb6=dialog.findViewById(R.id.f6);
        CheckBox cb7=dialog.findViewById(R.id.f7);
        Button btnconfirm=dialog.findViewById(R.id.btnConfirm);

        btnconfirm.setOnClickListener( v -> {
            ArrayList<String>selectedfirmware=new ArrayList<>();

            if(cb1.isChecked())
                selectedfirmware.add("CB_Apogee_4");
            if(cb2.isChecked())
                selectedfirmware.add("LC_Receiver_V2.1");
            if(cb3.isChecked())
                selectedfirmware.add("LC_Controlbox_V2.1");
            if(cb4.isChecked())
                selectedfirmware.add("Controlbox_V2.4");
            if(cb5.isChecked())
                selectedfirmware.add("Receiver_3.4");
            if(cb6.isChecked())
                selectedfirmware.add("TSI_FW");
            if(cb7.isChecked())
                selectedfirmware.add("AIPL_5");

            if(selectedfirmware.isEmpty()){
                Toast.makeText(context, "Please select firmware", Toast.LENGTH_SHORT).show();
                return;
            }

            String expiryDate=getExpiryDate(days);
            HashMap<String, Object> map = new HashMap<>();
            map.put("status","approved");
            map.put("response_days",days);
            map.put("expiry_date",expiryDate);
            map.put("firmware",selectedfirmware);
            reference.child(userId).updateChildren(map);
            //Push history
            String currentDate=new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
            HashMap<String,Object>historyMap=new HashMap<>();
            historyMap.put("days",(long)days);
            historyMap.put("date",currentDate);
            historyMap.put("firmware",selectedfirmware);
            FirebaseDatabase.getInstance().getReference("license_history")
                    .child(userId)
                    .push()
                    .setValue(historyMap);
            dialog.dismiss();
        });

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
        HistoryAdapter historyAdapter = new HistoryAdapter(context, historyList,userId);
        historyRecycler.setLayoutManager(new LinearLayoutManager(context));
        historyRecycler.setAdapter(historyAdapter);
        txtName.setText(request.name);
        txtMobile.setText(request.mobile);
        if("approved".equals(request.status))
        {
            lnbutton.setVisibility(View.GONE);
            txtexpirydate.setText("Expiry Date:- "+request.expiry_date);
            try{
                SimpleDateFormat sdf =new SimpleDateFormat("dd-MM-yyyy",Locale.getDefault());
                Date expiryDate=sdf.parse(request.expiry_date);
                Date currentdate = new Date();
                if(expiryDate.getTime() <=currentdate.getTime()){
                    txtexpirydate.setTextColor(Color.RED);
                }else {
                    txtexpirydate.setTextColor(Color.parseColor("#2E7D32"));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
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
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        historyList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            LicenseHistory history =
                                    data.getValue(LicenseHistory.class);
                            if (history != null) {
                                history.key=data.getKey();
                                historyList.add(history);
                            }
                            Log.d("HISTORY_ITEM", "Days: " + history.days + " Date: " + history.date);
                        }
                        Collections.reverse(historyList); // latest first
                        Log.d("HISTORY_SIZE", "Total history: " + historyList.size());
                        historyAdapter.notifyDataSetChanged();
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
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
        ImageView imgdelete;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtMobile = itemView.findViewById(R.id.txtMobile);
            txtStatusDays = itemView.findViewById(R.id.txtStatusDays);
            imgdelete = itemView.findViewById(R.id.imgdelete);

             }
        }

        private String getExpiryDate(int days){
            Calendar calendar=Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_YEAR,days);

            SimpleDateFormat sdf =new SimpleDateFormat("dd-MM-yyyy",Locale.getDefault());
            return sdf.format(calendar.getTime());
        }
}
