package com.example.licensebridge.model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class LicenseHistory {

   // public String key;
    public  long days;
    public String date;
 public String key;
    public ArrayList<String> firmware;
 public  String status;
    public LicenseHistory() {

    }

 public boolean isExpired() {
  try {
   SimpleDateFormat sdf=new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
   Date startDate =sdf.parse(date);

   Calendar cal =Calendar.getInstance();
   cal.setTime(startDate);
   cal.add(Calendar.DAY_OF_YEAR,(int) days);

   Date expiryDate=cal.getTime();
   return expiryDate.getTime() <=new Date().getTime();
  } catch (Exception e) {
   e.printStackTrace();
  }
  return false;
 }
}
