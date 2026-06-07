package com.example.individualassignment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    // 1. Change type from TextView to Button
    private Button btnGitHubLink;
    private Button btnBackToCalc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // 2. Map to the new ID assignment target
        btnGitHubLink = findViewById(R.id.btnGitHubLink);
        btnBackToCalc = findViewById(R.id.btnBackToCalc);

        // 3. Keep the browser trigger operational with your actual URL string variable
        btnGitHubLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Swap this text with your absolute real assignment URL address string
                String targetUrl = "https://github.com/yourprofile/individualAssignment2";

                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl));
                startActivity(browserIntent);
            }
        });

        btnBackToCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}