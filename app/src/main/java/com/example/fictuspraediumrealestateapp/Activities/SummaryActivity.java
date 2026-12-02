package com.example.fictuspraediumrealestateapp.Activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fictuspraediumrealestateapp.R;
import com.example.fictuspraediumrealestateapp.adapters.PropertyAdapter;
import com.example.fictuspraediumrealestateapp.models.CustomerData;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class SummaryActivity extends AppCompatActivity {

    private TextView tvSummaryName, tvSummaryEmail, tvSummaryPhone, tvSummaryAddress,
            tvSummaryDobAge, tvSummaryLicence, tvSummaryPropertiesHeader;
    private RecyclerView rvSummaryProperties;
    private MaterialButton btnEditProfile, btnEditCriteria;
    private MaterialButton btnServiceNsw, btnFairTrading, btnAustrac;
    private MaterialButton btnBackToCriteria, btnConfirmFinish;

    private CustomerData customerData;
    private ActivityResultLauncher<Intent> editLauncher;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_summary);

        editLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        CustomerData updatedData;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            updatedData = result.getData().getSerializableExtra("customer_data", CustomerData.class);
                        } else {
                            updatedData = (CustomerData) result.getData().getSerializableExtra("customer_data");
                        }
                        if (updatedData != null) {
                            customerData = updatedData;
                            displayCustomerDetails();
                            setupPropertiesRecyclerView();
                        }
                    }
                }
        );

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

        // Retrieve customer data passed via Intent using getIntent().getExtras()
        Bundle extras = getIntent() != null ? getIntent().getExtras() : null;
        if (extras != null && extras.containsKey("customer_data")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                customerData = extras.getSerializable("customer_data", CustomerData.class);
            } else {
                customerData = (CustomerData) extras.getSerializable("customer_data");
            }
        }
        if (customerData == null) {
            customerData = new CustomerData();
        }

        initViews();
        displayCustomerDetails();
        setupPropertiesRecyclerView();
        setupListeners();
        setupEmailFab();

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent();
                intent.putExtra("customer_data", customerData);
                setResult(RESULT_OK, intent);
                finish();
            }
        });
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

    private void initViews() {
        tvSummaryName = findViewById(R.id.tvSummaryName);
        tvSummaryEmail = findViewById(R.id.tvSummaryEmail);
        tvSummaryPhone = findViewById(R.id.tvSummaryPhone);
        tvSummaryAddress = findViewById(R.id.tvSummaryAddress);
        tvSummaryDobAge = findViewById(R.id.tvSummaryDobAge);
        tvSummaryLicence = findViewById(R.id.tvSummaryLicence);
        tvSummaryPropertiesHeader = findViewById(R.id.tvSummaryPropertiesHeader);

        rvSummaryProperties = findViewById(R.id.rvSummaryProperties);

        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnEditCriteria = findViewById(R.id.btnEditCriteria);

        btnServiceNsw = findViewById(R.id.btnServiceNsw);
        btnFairTrading = findViewById(R.id.btnFairTrading);
        btnAustrac = findViewById(R.id.btnAustrac);

        btnBackToCriteria = findViewById(R.id.btnBackToCriteria);
        btnConfirmFinish = findViewById(R.id.btnConfirmFinish);
    }

    private void displayCustomerDetails() {
        String name = customerData.getName() != null ? customerData.getName() : "N/A";
        String email = customerData.getEmail() != null ? customerData.getEmail() : "N/A";
        String phone = customerData.getPhone() != null ? customerData.getPhone() : "N/A";
        String address = customerData.getAddress() != null ? customerData.getAddress() : "";
        String state = customerData.getState() != null ? customerData.getState() : "";

        String fullAddress = address;
        if (!state.isEmpty()) {
            fullAddress = fullAddress.isEmpty() ? state : fullAddress + ", " + state;
        }
        if (fullAddress.isEmpty()) {
            fullAddress = "N/A";
        }

        String dobStr = customerData.getDob() != null ? dateFormat.format(customerData.getDob()) : "N/A";
        String dobAgeText = dobStr + (customerData.getAge() > 0 ? " (" + customerData.getAge() + " yrs)" : "");

        String licenceStr = customerData.getLicenceNumber() != null ? String.valueOf(customerData.getLicenceNumber()) : "N/A";

        tvSummaryName.setText(name);
        tvSummaryEmail.setText(email);
        tvSummaryPhone.setText(phone);
        tvSummaryAddress.setText(fullAddress);
        tvSummaryDobAge.setText(dobAgeText);
        tvSummaryLicence.setText(licenceStr);
    }

    private void setupPropertiesRecyclerView() {
        int count = customerData.getProperties().size();
        tvSummaryPropertiesHeader.setText("Property Preferences (" + count + ")");

        rvSummaryProperties.setLayoutManager(new LinearLayoutManager(this));
        // Passing null for removeListener makes the PropertyAdapter read-only
        PropertyAdapter propertyAdapter = new PropertyAdapter(this, customerData.getProperties(), null);
        rvSummaryProperties.setAdapter(propertyAdapter);
    }

    private void setupListeners() {
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(SummaryActivity.this, ProfileCreateActivity.class);
            intent.putExtra("customer_data", customerData);
            editLauncher.launch(intent);
        });

        btnEditCriteria.setOnClickListener(v -> {
            Intent intent = new Intent(SummaryActivity.this, CriteriaActivity.class);
            intent.putExtra("customer_data", customerData);
            editLauncher.launch(intent);
        });

        btnServiceNsw.setOnClickListener(v -> openWebUrl("https://www.service.nsw.gov.au/"));
        btnFairTrading.setOnClickListener(v -> openWebUrl("https://www.fairtrading.nsw.gov.au/"));
        btnAustrac.setOnClickListener(v -> openWebUrl("https://www.austrac.gov.au/"));

        btnBackToCriteria.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.putExtra("customer_data", customerData);
            setResult(RESULT_OK, intent);
            finish();
        });

        btnConfirmFinish.setOnClickListener(v -> {
            Toast.makeText(this, R.string.toast_registration_complete, Toast.LENGTH_LONG).show();

            Intent intent = new Intent(SummaryActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void openWebUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open link", Toast.LENGTH_SHORT).show();
        }
    }
}
