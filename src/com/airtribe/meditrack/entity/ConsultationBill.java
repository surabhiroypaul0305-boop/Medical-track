package com.airtribe.meditrack.entity;

public class ConsultationBill extends Bill{
    public ConsultationBill(String patientName, double billAmount) {
        super(patientName, billAmount);
    }

    @Override
    public BillSummary generateBill() {
        double fee = getBillAmount();
        return new BillSummary("Consultation",getPatientName(), fee, 0.0, calculateTax(fee));
    }
}
