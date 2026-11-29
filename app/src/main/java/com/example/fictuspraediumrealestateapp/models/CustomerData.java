package com.example.fictuspraediumrealestateapp.models;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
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
    private int licenceNumber;
    private String state;
    private Date dob;
    private int age;
    private Date registrationDate;

    /**
     * Default constructor.
     */
    public CustomerData() {
        this.registrationDate = new Date();
    }

    /**
     * Constructor initializing essential fields.
     */
    public CustomerData(String name, String email, String phone, String address,
                        int licenceNumber, String state, Date dob) {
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
                        int licenceNumber, String state, Date dob, int age, Date registrationDate) {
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

    public int getLicenceNumber() {
        return licenceNumber;
    }

    public void setLicenceNumber(int licenceNumber) {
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
        boolean hasnottHadBirthdayThisYear = today.get(Calendar.DAY_OF_YEAR) < dobCalendar.get(Calendar.DAY_OF_YEAR);
        int calculatedAge = hasnottHadBirthdayThisYear ? diffYears - 1 : diffYears;

        return Math.max(0, calculatedAge);
    }

    /**
     * Recalculates and updates the age property using current date of birth.
     */
    public void updateAge() {
        this.age = calculateAge(this.dob);
    }

    /**
     * Basic validation to check if customer details are complete.
     */
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() &&
               email != null && !email.trim().isEmpty() &&
               phone != null && !phone.trim().isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomerData that = (CustomerData) o;
        return id == that.id &&
                licenceNumber == that.licenceNumber &&
                age == that.age &&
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

