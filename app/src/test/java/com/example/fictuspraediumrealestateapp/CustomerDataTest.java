package com.example.fictuspraediumrealestateapp;

import com.example.fictuspraediumrealestateapp.models.CustomerData;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.*;

public class CustomerDataTest {

    @Test
    public void testCustomerIsAdultWhenAge18OrOlder() {
        CustomerData customerData = new CustomerData();

        // 20 years ago
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -20);
        customerData.setDob(cal.getTime());

        assertTrue(customerData.isAdult());
        assertEquals(20, customerData.getAge());
    }

    @Test
    public void testCustomerIsNotAdultWhenUnder18() {
        CustomerData customerData = new CustomerData();

        // 17 years ago
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -17);
        customerData.setDob(cal.getTime());

        assertFalse(customerData.isAdult());
        assertEquals(17, customerData.getAge());
    }

    @Test
    public void testCustomerExactly18YearsOldTodayIsAdult() {
        CustomerData customerData = new CustomerData();

        // Exactly 18 years ago today
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -18);
        customerData.setDob(cal.getTime());

        assertTrue(customerData.isAdult());
        assertEquals(18, customerData.getAge());
    }

    @Test
    public void testCustomer18thBirthdayTomorrowIsNotAdultYet() {
        CustomerData customerData = new CustomerData();

        // 18 years ago tomorrow
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -18);
        cal.add(Calendar.DAY_OF_MONTH, 1);
        customerData.setDob(cal.getTime());

        assertFalse(customerData.isAdult());
        assertEquals(17, customerData.getAge());
    }

    @Test
    public void testIsValidRequiresAdultDoB() {
        CustomerData customerData = new CustomerData();
        customerData.setName("John Doe");
        customerData.setEmail("john@example.com");
        customerData.setPhone("0412345678");

        // Set DoB to minor (15 years old)
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -15);
        customerData.setDob(cal.getTime());

        assertFalse(customerData.isValid());

        // Update DoB to adult (25 years old)
        cal.add(Calendar.YEAR, -10);
        customerData.setDob(cal.getTime());

        assertTrue(customerData.isValid());
    }
}
