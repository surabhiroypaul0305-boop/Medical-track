package com.airtribe.meditrack.entity;

public abstract class MedicalEntity {
    private final int id;
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((MedicalEntity) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    protected MedicalEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
    public  abstract void displayDetails();

}
