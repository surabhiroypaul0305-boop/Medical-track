package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillType;
import com.airtribe.meditrack.entity.ConsultationBill;
import com.airtribe.meditrack.entity.InsuredBill;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

public class BillFactory {

    private BillFactory() {
    }

    // coveragePercent is only used for INSURED bills
    public static Bill createBill(BillType type, String patientName, double amount, double coveragePercent)
            throws InvalidDataException {
        Validator.requireNonNull(type, "Bill type");
        switch (type) {
            case CONSULTATION:
                return new ConsultationBill(patientName, amount);
            case INSURED:
                Validator.validatePercentage(coveragePercent, "Coverage percent");
                return new InsuredBill(patientName, amount, coveragePercent);
            default:
                throw new InvalidDataException("Bill type", "Unsupported bill type: " + type);
        }
    }
}
