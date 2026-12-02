package com.example.fictuspraediumrealestateapp.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Model class to store information about a customer.
 */
public class CustomerData implements Serializable {

    private int id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private Integer licenceNumber; // Optional field
    private String state;
    private Date dob;
    private int age;
    private Date registrationDate;
    private String selectedCategory; // Buy, Sell, Rent
    private List<PropertyData> properties = new ArrayList<>();

    /**
     * Default constructor.
     */
    public CustomerData() {
        this.registrationDate = new Date();
    }

    /**
     * Constructor without optional licence number.
     */
    public CustomerData(String name, String email, String phone, String address,
                        String state, Date dob) {
        this(name, email, phone, address, null, state, dob);
    }

    /**
     * Constructor initializing essential fields including optional licence number.
     */
    public CustomerData(String name, String email, String phone, String address,
                        Integer licenceNumber, String state, Date dob) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.licenceNumber = licenceNumber;
        this.state = state;
        setDob(dob);
        this.registrationDate = new Date();
    }

    /**
     * Full constructor.
     */
    public CustomerData(int id, String name, String email, String phone, String address,
                        Integer licenceNumber, String state, Date dob, int age, Date registrationDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.licenceNumber = licenceNumber;
        this.state = state;
        this.dob = dob;
        this.age = age;
        this.registrationDate = registrationDate;
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getLicenceNumber() {
        return licenceNumber;
    }

    public void setLicenceNumber(Integer licenceNumber) {
        this.licenceNumber = licenceNumber;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
        this.age = calculateAge(dob);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Date getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(Date registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getSelectedCategory() {
        return selectedCategory;
    }

    public void setSelectedCategory(String selectedCategory) {
        this.selectedCategory = selectedCategory;
    }

    public List<PropertyData> getProperties() {
        if (properties == null) {
            properties = new ArrayList<>();
        }
        return properties;
    }

    public void setProperties(List<PropertyData> properties) {
        this.properties = properties != null ? properties : new ArrayList<>();
    }

    public void addProperty(PropertyData property) {
        if (properties == null) {
            properties = new ArrayList<>();
        }
        if (property != null) {
            properties.add(property);
        }
    }

    public void removeProperty(PropertyData property) {
        if (properties != null) {
            properties.remove(property);
        }
    }

    public static final int MIN_ADULT_AGE = 18;

    // Helper Methods

    /**
     * Calculates the age based on the provided date of birth.
     *
     * @param dob Date of birth
     * @return Age in years, or 0 if dob is null
     */
    public int calculateAge(Date dob) {
        if (dob == null) {
            return 0;
        }
        Calendar dobCalendar = Calendar.getInstance();
        dobCalendar.setTime(dob);

        Calendar today = Calendar.getInstance();

        int diffYears = today.get(Calendar.YEAR) - dobCalendar.get(Calendar.YEAR);
        boolean hasnottHadBirthdayThisYear = today.get(Calendar.MONTH) < dobCalendar.get(Calendar.MONTH) ||
                (today.get(Calendar.MONTH) == dobCalendar.get(Calendar.MONTH) &&
                        today.get(Calendar.DAY_OF_MONTH) < dobCalendar.get(Calendar.DAY_OF_MONTH));
        int calculatedAge = hasnottHadBirthdayThisYear ? diffYears - 1 : diffYears;

        return Math.max(0, calculatedAge);
    }

    /**
     * Checks if the customer is an adult (at least 18 years old).
     *
     * @return true if age is 18 or older, false otherwise
     */
    public boolean isAdult() {
        return getAge() >= MIN_ADULT_AGE;
    }

    /**
     * Recalculates and updates the age property using current date of birth.
     */
    public void updateAge() {
        this.age = calculateAge(this.dob);
    }

    /**
     * Basic validation to check if customer details are complete and user is an adult.
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               email != null && !email.trim().isEmpty() &&
               phone != null && !phone.trim().isEmpty() &&
               dob != null && isAdult();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomerData that = (CustomerData) o;
        return id == that.id &&
                age == that.age &&
                Objects.equals(licenceNumber, that.licenceNumber) &&
                Objects.equals(name, that.name) &&
                Objects.equals(email, that.email) &&
                Objects.equals(phone, that.phone) &&
                Objects.equals(address, that.address) &&
                Objects.equals(state, that.state) &&
                Objects.equals(dob, that.dob) &&
                Objects.equals(registrationDate, that.registrationDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, email, phone, address, licenceNumber, state, dob, age, registrationDate);
    }

    @androidx.annotation.NonNull
    @Override
    public String toString() {
        return "CustomerData{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", licenceNumber=" + licenceNumber +
                ", state='" + state + '\'' +
                ", dob=" + dob +
                ", age=" + age +
                ", registrationDate=" + registrationDate +
                '}';
    }
}


