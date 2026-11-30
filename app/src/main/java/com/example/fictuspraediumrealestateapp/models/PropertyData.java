package com.example.fictuspraediumrealestateapp.models;

import java.io.Serializable;
import java.util.Objects;

/**
 * Model class representing property criteria and preferences.
 */
public class PropertyData implements Serializable {

    private String category;     // Buy, Sell, or Rent
    private String propertyType; // House, Apartment, Townhouse, Land, Commercial, etc.
    private String suburb;
    private String priceRange;
    private String notes;
    private String imageUri;     // URI string for selected property photo

    public PropertyData() {
    }

    public PropertyData(String category, String propertyType, String suburb, String priceRange, String notes, String imageUri) {
        this.category = category;
        this.propertyType = propertyType;
        this.suburb = suburb;
        this.priceRange = priceRange;
        this.notes = notes;
        this.imageUri = imageUri;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(String propertyType) {
        this.propertyType = propertyType;
    }

    public String getSuburb() {
        return suburb;
    }

    public void setSuburb(String suburb) {
        this.suburb = suburb;
    }

    public String getPriceRange() {
        return priceRange;
    }

    public void setPriceRange(String priceRange) {
        this.priceRange = priceRange;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public boolean isValid() {
        return propertyType != null && !propertyType.trim().isEmpty() &&
               suburb != null && !suburb.trim().isEmpty() &&
               priceRange != null && !priceRange.trim().isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PropertyData that = (PropertyData) o;
        return Objects.equals(category, that.category) &&
                Objects.equals(propertyType, that.propertyType) &&
                Objects.equals(suburb, that.suburb) &&
                Objects.equals(priceRange, that.priceRange) &&
                Objects.equals(notes, that.notes) &&
                Objects.equals(imageUri, that.imageUri);
    }

    @Override
    public int hashCode() {
        return Objects.hash(category, propertyType, suburb, priceRange, notes, imageUri);
    }

    @androidx.annotation.NonNull
    @Override
    public String toString() {
        return "PropertyData{" +
                "category='" + category + '\'' +
                ", propertyType='" + propertyType + '\'' +
                ", suburb='" + suburb + '\'' +
                ", priceRange='" + priceRange + '\'' +
                ", notes='" + notes + '\'' +
                ", imageUri='" + imageUri + '\'' +
                '}';
    }
}
