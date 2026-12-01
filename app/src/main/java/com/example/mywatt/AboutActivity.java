package com.example.mywatt;

import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    // Add the actual GitHub repository URL later
    private static final String GITHUB_URL = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.aboutRoot),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        ImageButton btnBack =
                findViewById(R.id.btnBack);

        Button btnGithub =
                findViewById(R.id.btnGithub);

        TextView tvGithubUrl =
                findViewById(R.id.tvGithubUrl);

        btnBack.setOnClickListener(v -> finish());

        if (GITHUB_URL.isEmpty()) {
            tvGithubUrl.setText("Repository URL pending");
        } else {
            tvGithubUrl.setText(GITHUB_URL);
        }

        btnGithub.setOnClickListener(v ->
                openGithub());

        tvGithubUrl.setOnClickListener(v ->
                openGithub());
    }

    private void openGithub() {

        if (GITHUB_URL.isEmpty()) {

            Toast.makeText(
                    this,
                    "GitHub repository has not been added yet.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse(GITHUB_URL)
        );

        try {

            startActivity(intent);

        } catch (ActivityNotFoundException e) {

            Toast.makeText(
                    this,
                    "No browser available.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
