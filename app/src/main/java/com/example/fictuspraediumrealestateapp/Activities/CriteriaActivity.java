package com.example.fictuspraediumrealestateapp.Activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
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
import com.example.fictuspraediumrealestateapp.models.PropertyData;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class CriteriaActivity extends AppCompatActivity {

    private TextInputLayout tilPropertyType, tilSuburb, tilPriceRange, tilNotes;
    private AutoCompleteTextView etPropertyType;
    private TextInputEditText etSuburb, etPriceRange, etNotes;
    private ImageView ivPhotoPreview;
    private MaterialButton btnSelectPhoto, btnRemovePhoto, btnAddProperty, btnBackToCategory, btnSaveAndContinue;
    private TextView tvCategoryBadge, tvAddedPropertiesHeader, tvEmptyPropertiesNotice;
    private RecyclerView rvProperties;

    private CustomerData customerData;
    private PropertyAdapter propertyAdapter;
    private Uri selectedPhotoUri = null;

    private ActivityResultLauncher<String> photoPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_criteria);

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

        // Retrieve customer data using getIntent().getExtras()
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

        registerPhotoPicker();
        initViews();
        setupRecyclerView();
        setupListeners();
        updateCategoryBadge();
        updatePropertiesListUI();

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                returnResultAndFinish();
            }
        });
    }

    private void returnResultAndFinish() {
        Intent intent = new Intent();
        intent.putExtra("customer_data", customerData);
        setResult(RESULT_OK, intent);
        finish();
    }

    private void registerPhotoPicker() {
        photoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        } catch (Exception ignored) {
                        }
                        selectedPhotoUri = uri;
                        ivPhotoPreview.setImageURI(uri);
                        btnSelectPhoto.setText(R.string.btn_change_photo);
                        btnRemovePhoto.setVisibility(View.VISIBLE);
                    }
                }
        );
    }

    private void initViews() {
        tilPropertyType = findViewById(R.id.tilPropertyType);
        tilSuburb = findViewById(R.id.tilSuburb);
        tilPriceRange = findViewById(R.id.tilPriceRange);
        tilNotes = findViewById(R.id.tilNotes);

        etPropertyType = findViewById(R.id.etPropertyType);
        etSuburb = findViewById(R.id.etSuburb);
        etPriceRange = findViewById(R.id.etPriceRange);
        etNotes = findViewById(R.id.etNotes);

        ivPhotoPreview = findViewById(R.id.ivPhotoPreview);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);
        btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
        btnAddProperty = findViewById(R.id.btnAddProperty);
        btnBackToCategory = findViewById(R.id.btnBackToCategory);
        btnSaveAndContinue = findViewById(R.id.btnSaveAndContinue);

        tvCategoryBadge = findViewById(R.id.tvCategoryBadge);
        tvAddedPropertiesHeader = findViewById(R.id.tvAddedPropertiesHeader);
        tvEmptyPropertiesNotice = findViewById(R.id.tvEmptyPropertiesNotice);
        rvProperties = findViewById(R.id.rvProperties);
    }

    private void updateCategoryBadge() {
        String category = customerData.getSelectedCategory();
        if (category != null && !category.isEmpty()) {
            if ("Buy".equalsIgnoreCase(category)) {
                tvCategoryBadge.setText("Looking to Buy — Property Criteria");
            } else if ("Sell".equalsIgnoreCase(category)) {
                tvCategoryBadge.setText("Looking to Sell — Property Criteria");
            } else if ("Rent".equalsIgnoreCase(category)) {
                tvCategoryBadge.setText("Looking to Rent — Property Criteria");
            } else {
                tvCategoryBadge.setText("Category: " + category);
            }
        } else {
            tvCategoryBadge.setText("Category: Any — Property Criteria");
        }
    }

    private void setupRecyclerView() {
        rvProperties.setLayoutManager(new LinearLayoutManager(this));
        propertyAdapter = new PropertyAdapter(
                this,
                customerData.getProperties(),
                (property, position) -> {
                    customerData.removeProperty(property);
                    propertyAdapter.notifyItemRemoved(position);
                    propertyAdapter.notifyItemRangeChanged(position, customerData.getProperties().size());
                    updatePropertiesListUI();
                    Toast.makeText(this, R.string.property_removed_success, Toast.LENGTH_SHORT).show();
                }
        );
        rvProperties.setAdapter(propertyAdapter);
    }

    private void setupListeners() {
        btnBackToCategory.setOnClickListener(v -> returnResultAndFinish());

        btnSelectPhoto.setOnClickListener(v -> photoPickerLauncher.launch("image/*"));

        btnRemovePhoto.setOnClickListener(v -> {
            selectedPhotoUri = null;
            ivPhotoPreview.setImageResource(R.drawable.ic_launcher_foreground);
            btnSelectPhoto.setText(R.string.btn_select_photo);
            btnRemovePhoto.setVisibility(View.GONE);
        });

        btnAddProperty.setOnClickListener(v -> {
            if (validateCriteriaForm()) {
                addPropertyFromForm();
            }
        });

        btnSaveAndContinue.setOnClickListener(v -> {
            if (customerData.getProperties().isEmpty()) {
                Toast.makeText(this, R.string.error_no_properties, Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(CriteriaActivity.this, SummaryActivity.class);
                intent.putExtra("customer_data", customerData);
                startActivity(intent);
            }
        });
    }

    private boolean validateCriteriaForm() {
        String propType = getTrimmedText(etPropertyType);
        String suburb = getTrimmedText(etSuburb);
        String price = getTrimmedText(etPriceRange);

        boolean isTypeValid = !propType.isEmpty();
        if (!isTypeValid) {
            tilPropertyType.setError("Please select a property type");
        } else {
            tilPropertyType.setError(null);
        }

        boolean isSuburbValid = !suburb.isEmpty();
        if (!isSuburbValid) {
            tilSuburb.setError("Suburb is required");
        } else {
            tilSuburb.setError(null);
        }

        boolean isPriceValid = !price.isEmpty();
        if (!isPriceValid) {
            tilPriceRange.setError("Price range is required");
        } else {
            tilPriceRange.setError(null);
        }

        return isTypeValid && isSuburbValid && isPriceValid;
    }

    private void addPropertyFromForm() {
        String category = customerData.getSelectedCategory() != null ? customerData.getSelectedCategory() : "General";
        String propType = getTrimmedText(etPropertyType);
        String suburb = getTrimmedText(etSuburb);
        String price = getTrimmedText(etPriceRange);
        String notes = getTrimmedText(etNotes);
        String imageUriStr = selectedPhotoUri != null ? selectedPhotoUri.toString() : null;

        PropertyData property = new PropertyData(category, propType, suburb, price, notes, imageUriStr);
        customerData.addProperty(property);

        propertyAdapter.notifyItemInserted(customerData.getProperties().size() - 1);
        updatePropertiesListUI();

        clearForm();
        Toast.makeText(this, R.string.property_added_success, Toast.LENGTH_SHORT).show();
    }

    private void clearForm() {
        etPropertyType.setText("", false);
        etSuburb.setText("");
        etPriceRange.setText("");
        etNotes.setText("");

        tilPropertyType.setError(null);
        tilSuburb.setError(null);
        tilPriceRange.setError(null);
        tilNotes.setError(null);

        selectedPhotoUri = null;
        ivPhotoPreview.setImageResource(R.drawable.ic_launcher_foreground);
        btnSelectPhoto.setText(R.string.btn_select_photo);
        btnRemovePhoto.setVisibility(View.GONE);
    }

    private void updatePropertiesListUI() {
        int count = customerData.getProperties().size();
        tvAddedPropertiesHeader.setText("Added Properties (" + count + ")");
        if (count == 0) {
            tvEmptyPropertiesNotice.setVisibility(View.VISIBLE);
            rvProperties.setVisibility(View.GONE);
        } else {
            tvEmptyPropertiesNotice.setVisibility(View.GONE);
            rvProperties.setVisibility(View.VISIBLE);
        }
    }

    private String getTrimmedText(TextView textView) {
        return (textView != null && textView.getText() != null) ? textView.getText().toString().trim() : "";
    }
}
