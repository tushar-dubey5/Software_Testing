package org.hospital.domain;

import java.io.Serializable;

public abstract class Person implements Serializable {
    protected final String name;
    protected final String contactNumber;
    protected int ID;

    public Person(String name, String contactNumber) {
        this.name = name;
        this.contactNumber = contactNumber;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public int getID() {
        return ID;
    }

    public abstract String save();

    public abstract String remove();

    @Override
    public String toString() {
        return String.format("%d. %s, Contact: %s", ID, name, contactNumber);
    }
}


