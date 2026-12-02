package com.example.fictuspraediumrealestateapp.Activities;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.fictuspraediumrealestateapp.R;
import com.example.fictuspraediumrealestateapp.models.CustomerData;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class CategoryActivity extends AppCompatActivity {

    private MaterialCardView cardBuy, cardSell, cardRent;
    private RadioButton rbBuy, rbSell, rbRent;
    private MaterialButton btnBackToProfile, btnContinueToCriteria;

    private CustomerData customerData;
    private String selectedCategory = null;
    private ActivityResultLauncher<Intent> criteriaLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_category);

        criteriaLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        CustomerData updatedData;
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                            updatedData = result.getData().getSerializableExtra("customer_data", CustomerData.class);
                        } else {
                            updatedData = (CustomerData) result.getData().getSerializableExtra("customer_data");
                        }
                        if (updatedData != null) {
                            customerData = updatedData;
                            if (customerData.getSelectedCategory() != null) {
                                selectCategory(customerData.getSelectedCategory());
                            }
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

        // Retrieve customer data passed from ProfileCreateActivity using getIntent().getExtras()
        Bundle extras = getIntent() != null ? getIntent().getExtras() : null;
        if (extras != null && extras.containsKey("customer_data")) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                customerData = extras.getSerializable("customer_data", CustomerData.class);
            } else {
                customerData = (CustomerData) extras.getSerializable("customer_data");
            }
        }
        if (customerData == null) {
            customerData = new CustomerData();
        }

        initViews();
        setupCategorySelection();
        setupListeners();
        setupEmailFab();

        if (customerData.getSelectedCategory() != null) {
            selectCategory(customerData.getSelectedCategory());
        }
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
        cardBuy = findViewById(R.id.cardBuy);
        cardSell = findViewById(R.id.cardSell);
        cardRent = findViewById(R.id.cardRent);

        rbBuy = findViewById(R.id.rbBuy);
        rbSell = findViewById(R.id.rbSell);
        rbRent = findViewById(R.id.rbRent);

        btnBackToProfile = findViewById(R.id.btnBackToProfile);
        btnContinueToCriteria = findViewById(R.id.btnContinueToCriteria);
    }

    private void setupCategorySelection() {
        cardBuy.setOnClickListener(v -> selectCategory("Buy"));
        cardSell.setOnClickListener(v -> selectCategory("Sell"));
        cardRent.setOnClickListener(v -> selectCategory("Rent"));
    }

    private void selectCategory(String category) {
        selectedCategory = category;
        customerData.setSelectedCategory(category);

        int primaryColor = fetchPrimaryColor();
        int defaultStrokeColor = Color.parseColor("#E0E0E0");

        boolean isBuy = "Buy".equalsIgnoreCase(category);
        boolean isSell = "Sell".equalsIgnoreCase(category);
        boolean isRent = "Rent".equalsIgnoreCase(category);

        rbBuy.setChecked(isBuy);
        rbSell.setChecked(isSell);
        rbRent.setChecked(isRent);

        cardBuy.setStrokeColor(isBuy ? primaryColor : defaultStrokeColor);
        cardSell.setStrokeColor(isSell ? primaryColor : defaultStrokeColor);
        cardRent.setStrokeColor(isRent ? primaryColor : defaultStrokeColor);

        cardBuy.setStrokeWidth(isBuy ? 6 : 2);
        cardSell.setStrokeWidth(isSell ? 6 : 2);
        cardRent.setStrokeWidth(isRent ? 6 : 2);
    }

    private int fetchPrimaryColor() {
        android.util.TypedValue typedValue = new android.util.TypedValue();
        if (getTheme().resolveAttribute(androidx.appcompat.R.attr.colorPrimary, typedValue, true)) {
            return typedValue.data;
        }
        return Color.parseColor("#6200EE");
    }

    private void setupListeners() {
        btnBackToProfile.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        btnContinueToCriteria.setOnClickListener(v -> {
            if (selectedCategory == null) {
                Toast.makeText(this, R.string.error_select_category, Toast.LENGTH_SHORT).show();
                return;
            }

            customerData.setSelectedCategory(selectedCategory);

            Intent intent = new Intent(CategoryActivity.this, CriteriaActivity.class);
            intent.putExtra("customer_data", customerData);
            criteriaLauncher.launch(intent);
        });
    }
}
