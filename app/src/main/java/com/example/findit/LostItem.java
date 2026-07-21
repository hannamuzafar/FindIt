package com.example.findit;

public class LostItem {

    private String itemId;
    private String itemName;
    private String category;
    private String location;
    private String dateLost;
    private String description;
    private String contactNumber;
    private String imagePath;
    private double latitude;
    private double longitude;
    private String status;
    private String finderName;
    private String finderPhone;
    private String returned;
    private String userId;

    // Empty Constructor (Required by Firebase)
    public LostItem() {
    }

    // Constructor
    public LostItem(String itemId, String itemName, String category,
                    String location, String dateLost,
                    String description, String contactNumber, String imagePath, String userId,
                    double latitude,
                    double longitude) {

        this.itemId = itemId;
        this.itemName = itemName;
        this.category = category;
        this.location = location;
        this.dateLost = dateLost;
        this.description = description;
        this.contactNumber = contactNumber;
        this.imagePath = imagePath;
        this.latitude = latitude;
        this.longitude = longitude;
        this.userId = userId;
    }

    // Getters
    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getCategory() {
        return category;
    }

    public String getLocation() {
        return location;
    }

    public String getDateLost() {
        return dateLost;
    }

    public String getDescription() {
        return description;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getImagePath() {
        return imagePath;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFinderName() {
        return finderName;
    }

    public void setFinderName(String finderName) {
        this.finderName = finderName;
    }

    public String getFinderPhone() {
        return finderPhone;
    }

    public void setFinderPhone(String finderPhone) {
        this.finderPhone = finderPhone;
    }

    public String getReturned() {
        return returned;
    }

    public void setReturned(String returned) {
        this.returned = returned;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}