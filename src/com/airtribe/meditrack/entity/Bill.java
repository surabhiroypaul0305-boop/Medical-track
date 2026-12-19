package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.interfaces.Payable;

public abstract class Bill implements Payable {

    private final String patientName;
    private final double billAmount;

    public Bill(String patientName, double billAmount) {
        this.patientName = patientName;
        this.billAmount = billAmount;
    }
    @Override
    public double getamount() {
        return billAmount;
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
