package com.airtribe.meditrack.entity;

import java.util.List;

public class InsuredBill extends Bill{
    private final double coveragePercent;

    public InsuredBill(String patientname, double amount,double coveragePercent) {
        super(patientname,amount);
        this.coveragePercent = coveragePercent;
    }
    @Override
    public double getamount() {
        double amount = getBillAmount();
        return amount - amount * coveragePercent / 100.0;   // what the patient pays, before tax
    }
    @Override
    public BillSummary generateBill() {

        double amount = getBillAmount();
        double covered = amount * coveragePercent / 100.0;
        double patientShare = amount - covered;
        double tax = calculateTax(patientShare);
        List<String> lines = List.of(
                String.format("Amount: %.2f", amount),
                String.format("Insurance covered (%.0f%%): -%.2f", coveragePercent, covered),
                String.format("Tax on patient share: %.2f", tax));
        return new BillSummary("Insured", getPatientName(), amount, covered, tax, lines);
    }
}
