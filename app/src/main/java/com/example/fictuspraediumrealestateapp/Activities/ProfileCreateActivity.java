package com.example.fictuspraediumrealestateapp.Activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.fictuspraediumrealestateapp.R;
import com.example.fictuspraediumrealestateapp.models.CustomerData;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ProfileCreateActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPhone, tilDob;
    private TextInputEditText etName, etEmail, etPhone, etAddress, etLicenceNumber, etDob, etAge;
    private AutoCompleteTextView etState;

    private Date selectedDob = null;
    private CustomerData customerData = new CustomerData();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile_create);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int paddingPx = (int) (24 * getResources().getDisplayMetrics().density);
            v.setPadding(
                    systemBars.left + paddingPx,
                    systemBars.top + paddingPx,
                    systemBars.right + paddingPx,
                    systemBars.bottom + paddingPx
            );
            return insets;
        });

        initViews();
        checkAndPopulateExistingData();
        setupDatePicker();
        setupListeners();
        setupEmailFab();
    }

    private void setupEmailFab() {
        android.view.View fabEmail = findViewById(R.id.fabEmail);
        if (fabEmail != null) {
            fabEmail.setOnClickListener(v -> {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:privacy@fictuspraedium.example"));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject_default));
                try {
                    startActivity(emailIntent);
                } catch (android.content.ActivityNotFoundException e) {
                    Toast.makeText(this, R.string.toast_no_email_app, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void checkAndPopulateExistingData() {
        Bundle extras = getIntent() != null ? getIntent().getExtras() : null;
        if (extras != null && extras.containsKey("customer_data")) {
            CustomerData existingData;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                existingData = extras.getSerializable("customer_data", CustomerData.class);
            } else {
                existingData = (CustomerData) extras.getSerializable("customer_data");
            }
            if (existingData != null) {
                this.customerData = existingData;
                if (customerData.getName() != null) etName.setText(customerData.getName());
                if (customerData.getEmail() != null) etEmail.setText(customerData.getEmail());
                if (customerData.getPhone() != null) etPhone.setText(customerData.getPhone());
                if (customerData.getAddress() != null) etAddress.setText(customerData.getAddress());
                if (customerData.getState() != null) etState.setText(customerData.getState(), false);
                if (customerData.getLicenceNumber() != null) etLicenceNumber.setText(String.valueOf(customerData.getLicenceNumber()));
                if (customerData.getDob() != null) {
                    selectedDob = customerData.getDob();
                    etDob.setText(dateFormat.format(selectedDob));
                    etAge.setText(String.valueOf(customerData.getAge()));
                    if (!customerData.isAdult()) {
                        tilDob.setError(getString(R.string.error_dob_min_age));
                    }
                }
            }
        }
    }

    private void initViews() {
        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPhone = findViewById(R.id.tilPhone);
        tilDob = findViewById(R.id.tilDob);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        etState = findViewById(R.id.etState);
        etLicenceNumber = findViewById(R.id.etLicenceNumber);
        etDob = findViewById(R.id.etDob);
        etAge = findViewById(R.id.etAge);

        ArrayAdapter<CharSequence> stateAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.australian_states,
                android.R.layout.simple_dropdown_item_1line
        );
        etState.setAdapter(stateAdapter);

        TextView tvLabelName = findViewById(R.id.tvLabelName);
        TextView tvLabelEmail = findViewById(R.id.tvLabelEmail);
        TextView tvLabelPhone = findViewById(R.id.tvLabelPhone);
        TextView tvLabelDob = findViewById(R.id.tvLabelDob);

        if (tvLabelName != null) tvLabelName.setText(getText(R.string.label_name));
        if (tvLabelEmail != null) tvLabelEmail.setText(getText(R.string.label_email));
        if (tvLabelPhone != null) tvLabelPhone.setText(getText(R.string.label_phone));
        if (tvLabelDob != null) tvLabelDob.setText(getText(R.string.label_dob));
    }

    private void setupDatePicker() {
        etDob.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            if (selectedDob != null) {
                calendar.setTime(selectedDob);
            }

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    ProfileCreateActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar chosenCalendar = Calendar.getInstance();
                        chosenCalendar.set(year, month, dayOfMonth);
                        selectedDob = chosenCalendar.getTime();

                        etDob.setText(dateFormat.format(selectedDob));
                        customerData.setDob(selectedDob);
                        etAge.setText(String.valueOf(customerData.getAge()));

                        if (!customerData.isAdult()) {
                            tilDob.setError(getString(R.string.error_dob_min_age));
                        } else {
                            tilDob.setError(null);
                        }
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void setupListeners() {
        Button btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnSaveProfile.setOnClickListener(v -> {
            if (validateForm()) {
                saveCustomerData();
                Toast.makeText(this, "Profile Saved Successfully!", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(ProfileCreateActivity.this, CategoryActivity.class);
                intent.putExtra("customer_data", customerData);
                startActivity(intent);
            }
        });
    }

    private boolean validateForm() {
        String name = getTrimmedText(etName);
        String email = getTrimmedText(etEmail);
        String phone = getTrimmedText(etPhone);

        boolean isNameValid = !name.isEmpty();
        if (!isNameValid) {
            tilName.setError("Full Name is required");
        } else {
            tilName.setError(null);
        }

        boolean isEmailValid = !email.isEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
        } else if (!isEmailValid) {
            tilEmail.setError("Enter a valid email address");
        } else {
            tilEmail.setError(null);
        }

        boolean isPhoneValid = !phone.isEmpty();
        if (!isPhoneValid) {
            tilPhone.setError("Phone number is required");
        } else {
            tilPhone.setError(null);
        }

        boolean isDobValid;
        if (selectedDob == null) {
            tilDob.setError(getString(R.string.error_dob_required));
            isDobValid = false;
        } else if (!customerData.isAdult()) {
            tilDob.setError(getString(R.string.error_dob_min_age));
            isDobValid = false;
        } else {
            tilDob.setError(null);
            isDobValid = true;
        }

        return isNameValid && isEmailValid && isPhoneValid && isDobValid;
    }

    private void saveCustomerData() {
        customerData.setName(getTrimmedText(etName));
        customerData.setEmail(getTrimmedText(etEmail));
        customerData.setPhone(getTrimmedText(etPhone));
        customerData.setAddress(getTrimmedText(etAddress));
        customerData.setState(getTrimmedText(etState));

        String licenceStr = getTrimmedText(etLicenceNumber);
        if (!licenceStr.isEmpty()) {
            try {
                customerData.setLicenceNumber(Integer.parseInt(licenceStr));
            } catch (NumberFormatException e) {
                customerData.setLicenceNumber(null);
            }
        } else {
            customerData.setLicenceNumber(null);
        }

        customerData.setDob(selectedDob);
    }

    private String getTrimmedText(TextView textView) {
        return (textView != null && textView.getText() != null) ? textView.getText().toString().trim() : "";
    }
}


