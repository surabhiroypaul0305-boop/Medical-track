package com.airtribe.meditrack.entity;

public class InsuredBill extends Bill{
    private final double coveragePercent;

    public InsuredBill(String patientname, double amount,double coveragePercent) {
        super(patientname,amount);
        this.coveragePercent = coveragePercent;
    }

    @Override
    public BillSummary generateBill() {
        double amount = getBillAmount();
        double covered = amount * coveragePercent / 100.0;
        double patientShare = amount - covered;
        return new BillSummary("Insured", getPatientName(), amount, covered, calculateTax(patientShare));

    }
}
