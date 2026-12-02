package com.example.fictuspraediumrealestateapp.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.fictuspraediumrealestateapp.R;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        CheckBox cbPrivacy = findViewById(R.id.cbPrivacy);
        Button btnGetStarted = findViewById(R.id.btnGetStarted);

        // Set initial dimmed state if checkbox is unchecked, keeping button visible
        updateButtonState(btnGetStarted, cbPrivacy.isChecked());

        // Toggle button dimness when checkbox state changes
        cbPrivacy.setOnCheckedChangeListener((buttonView, isChecked) -> updateButtonState(btnGetStarted, isChecked));

        // Start ProfileCreateActivity when clicked if checked, otherwise show notice Toast
        btnGetStarted.setOnClickListener(v -> {
            if (!cbPrivacy.isChecked()) {
                Toast.makeText(this, "Please agree to the Privacy statement to continue", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(WelcomeActivity.this, ProfileCreateActivity.class);
            startActivity(intent);
        });
    }

    private void updateButtonState(Button button, boolean isChecked) {
        button.setAlpha(isChecked ? 1.0f : 0.5f);
    }
}
