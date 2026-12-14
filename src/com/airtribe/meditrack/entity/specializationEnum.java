package com.airtribe.meditrack.entity;

public enum specializationEnum {
    CARDIOLOGY("Cardiology", 1500),
    DERMATOLOGY("Dermatology", 800),
    ORTHOPEDICS("Orthopedics", 1200),
    PEDIATRICS("Pediatrics", 700),
    GENERAL("General Physician", 500);

    private String specializationDesc;
    private int fees;

    specializationEnum(String specializationDesc, int fees) {
        this.specializationDesc = specializationDesc;
        this.fees = fees;
    }

    public String getSpecializationDesc() {
        return specializationDesc;
    }

    public int getFees() {
        return fees;
    }
}
