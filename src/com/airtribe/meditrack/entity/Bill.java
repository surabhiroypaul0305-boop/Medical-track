package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;

public abstract class Bill {

    private final String patientName;
    private final double billAmount;

    public Bill(String patientName, double billAmount) {
        this.patientName = patientName;
        this.billAmount = billAmount;
    }

    public String getPatientName() {
        return patientName;
    }

    public double getBillAmount() {
        return billAmount;
    }
    public abstract BillSummary generateBill();

    public double calculateTax(double fee){
        return  fee * (Constants.TAX_RATE);
    }
}
