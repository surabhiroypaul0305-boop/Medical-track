package com.airtribe.meditrack.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class BillSummary {
    private final String billType;
    private final String patientName;
    private final double amount;
    private final double insuranceCovered;
    private final double tax;
    private final double total;
    private final List<String> lineItems;

    public BillSummary(String billType, String patientName, double amount,
                       double insuranceCovered, double tax,List<String> lineItems) {
        this.billType = billType;
        this.patientName = patientName;
        this.amount = amount;
        this.insuranceCovered = insuranceCovered;
        this.tax = tax;
        this.total = amount - insuranceCovered + tax;
        this.lineItems = Collections.unmodifiableList(new ArrayList<>(lineItems));
    }
    public String getBillType() { return billType; }
    public String getPatientName() { return patientName; }
    public double getAmount() { return amount; }
    public double getInsuranceCovered() { return insuranceCovered; }
    public double getTax() { return tax; }
    public double getTotal() { return total; }
    public List<String> getLineItems() { return lineItems; }

    @Override
    public String toString() {
        return String.format("%s bill for %s | amount %.2f | insurance covered %.2f | tax %.2f | total %.2f",
                billType, patientName, amount, insuranceCovered, tax, total);
    }
}
