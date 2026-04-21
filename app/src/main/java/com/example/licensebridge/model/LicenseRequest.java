package com.example.licensebridge.model;

import java.util.ArrayList;

public class LicenseRequest {

    public String name;
    public String mobile;
    public String status;
    public int response_days;
    public String request_time;
    public String expiry_date;
    public ArrayList<String> firmware;
    public boolean firmware_requested;
    public LicenseRequest(){

    }
}
