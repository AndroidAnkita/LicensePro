package com.example.licensebridge;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;


import com.example.licensebridge.adapter.RequestAdapter;
import com.example.licensebridge.databinding.ActivityMainBinding;
import com.example.licensebridge.model.LicenseRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    RequestAdapter adapter;
    DatabaseReference reference;
    ArrayList<String>userId=new ArrayList<>();
    ArrayList<LicenseRequest>requestArrayList=new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
       // setContentView(R.layout.activity_main);
        binding=ActivityMainBinding.inflate(getLayoutInflater());
        View view=binding.getRoot();
        setContentView(view);
        binding.recyclerview.setLayoutManager(new LinearLayoutManager(this));
        reference= FirebaseDatabase.getInstance().getReference("license_requests");
        adapter=new RequestAdapter(this,userId,requestArrayList,reference);
        binding.recyclerview.setAdapter(adapter);

       // binding.fabGenerate.setOnClickListener(v->generateTestRequest());
        binding.swipeRefresh.setOnRefreshListener(()->{
            if(isInternetAvailable()){
                binding.noInternetLayout.setVisibility(View.GONE);
                loadData();
                binding.swipeRefresh.setRefreshing(false);
            }else {
                binding.noInternetLayout.setVisibility(View.GONE);
                binding.swipeRefresh.setRefreshing(false);
            }
        });
         loadData();
        checkInternet();
    }
//    private void generateTestRequest() {
//        String id="USER_"+System.currentTimeMillis();
//        String currentDate=new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
//        HashMap<String,Object>map=new HashMap<>();
//        map.put("name","Test User");
//        map.put("mobile",9756345764L);
//        map.put("status","pending");
//        map.put("response_days",0L);
//        map.put("request_time",currentDate);
//        FirebaseDatabase.getInstance().getReference("license_requests")
//                .child(id)
//                .setValue(map)
//                .addOnSuccessListener(aVoid ->
//                        Toast.makeText(this, "Test Request Generate", Toast.LENGTH_SHORT).show());
//    }

    private void loadData() {
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                binding.noInternetLayout.setVisibility(View.GONE);
                userId.clear();
                requestArrayList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    LicenseRequest request = data.getValue(LicenseRequest.class);
                    if (request != null) {
                        Log.d("STATUS_CHECK", "Status: " + request.status);
                        if(request.firmware_requested){
                            request.status = "pending";
                        }
                            userId.add(data.getKey());
                            requestArrayList.add(request);
                    }
                }
                adapter.notifyDataSetChanged();
                if(requestArrayList.isEmpty()){
                    binding.txtempty.setVisibility(View.VISIBLE);
                    binding.recyclerview.setVisibility(View.GONE);
                }else {
                    binding.txtempty.setVisibility(View.GONE);
                    binding.recyclerview.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });
    }

    private boolean isInternetAvailable() {
        ConnectivityManager manager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager != null) {
            NetworkCapabilities capabilities = manager.getNetworkCapabilities(manager.getActiveNetwork());
            if (capabilities != null) {
                return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                        || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                        || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
            }
        }
        return false;
    }

    private void checkInternet() {
        if (isInternetAvailable()) {
            binding.noInternetLayout.setVisibility(View.GONE);
            loadData();
        } else {
            binding.noInternetLayout.setVisibility(View.VISIBLE);
        }
        binding.btnRetry.setOnClickListener(v -> checkInternet());
    }
}