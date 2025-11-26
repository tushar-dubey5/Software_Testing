package org.hospital.domain;

import org.hospital.files.Files;
import org.hospital.utils.DateHelper;
import java.io.Serializable;
import java.util.Date;

public class Medicine implements Serializable {
    private static int staticID = 1;
    
    private final int ID;
    private final String name;
    private int stockQuantity;
    private final double pricePerUnit;
    private final Date expiryDate;

    public Medicine(String name, int stockQuantity, double pricePerUnit, Date expiryDate) {
        this.ID = staticID;
        staticID++;
        this.name = name;
        this.stockQuantity = stockQuantity;
        this.pricePerUnit = pricePerUnit;
        this.expiryDate = expiryDate;
    }

    public int getID() {
        return ID;
    }

    public String getName() {
        return name;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int quantity) {
        this.stockQuantity = quantity;
    }

    public boolean reduceStock(int quantity) {
        if (this.stockQuantity >= quantity) {
            this.stockQuantity -= quantity;
            return true;
        }
        return false;
    }

    public void addStock(int quantity) {
        this.stockQuantity += quantity;
    }

    public double getPricePerUnit() {
        return pricePerUnit;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public boolean isExpired() {
        Date today = DateHelper.today();
        return DateHelper.isAfter(today, expiryDate);
    }

    public boolean isLowStock(int threshold) {
        return this.stockQuantity < threshold;
    }

    public static int getStaticID() {
        return staticID;
    }

    public static void setStaticID(int staticID) {
        Medicine.staticID = staticID;
    }

    public String save() {
        return Files.save(this);
    }

    public String remove() {
        if (this.ID == staticID - 1) staticID--;
        return Files.remove(this);
    }

    @Override
    public String toString() {
        String expiredStatus = isExpired() ? " [EXPIRED]" : "";
        return String.format("%d. %s - Stock: %d, Price: $%.2f, Expiry: %s%s",
                           ID, name, stockQuantity, pricePerUnit, 
                           DateHelper.formatDate(expiryDate), expiredStatus);
    }
}


