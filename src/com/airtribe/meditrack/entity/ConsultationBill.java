package com.airtribe.meditrack.entity;

import java.util.List;

public class ConsultationBill extends Bill{
    public ConsultationBill(String patientName, double billAmount) {
        super(patientName, billAmount);
    }

    @Override
    public BillSummary generateBill() {
        double fee = getBillAmount();
        double tax = calculateTax(fee);
        List<String> lines = List.of(
                String.format("Consultation fee: %.2f", fee),
                String.format("Tax: %.2f", tax));
        return new BillSummary("Consultation Bill",getPatientName(), fee, 0.0,
                calculateTax(fee),lines);

    }
}
