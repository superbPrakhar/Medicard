package com.example.medicard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

public class EmergencyTipsActivity extends AppCompatActivity {

    private WebView webView;
    private Button btnNext;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_tips);

        initializeViews();
        setupWebView();
        setupButton();
    }

    private void initializeViews() {
        webView = findViewById(R.id.webView);
        btnNext = findViewById(R.id.btnNext);
        progressBar = findViewById(R.id.progressBar);
    }

    // 🔹 WebView Setup (Hybrid Execution Engine)
    private void setupWebView() {

        WebSettings webSettings = webView.getSettings();

        webSettings.setJavaScriptEnabled(true);      // Hybrid JS support
        webSettings.setDomStorageEnabled(true);     // Modern storage support
        webSettings.setUseWideViewPort(true);       // Better scaling
        webSettings.setLoadWithOverviewMode(true);  // Fit to screen
        webSettings.setBuiltInZoomControls(false);
        webSettings.setDisplayZoomControls(false);

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
                webView.setVisibility(View.VISIBLE);
            }
        });

        webView.setVisibility(View.INVISIBLE);
        progressBar.setVisibility(View.VISIBLE);

        webView.loadUrl("file:///android_asset/medical_tips.html");
    }

    // 🔹 Navigation Button
    private void setupButton() {
        btnNext.setOnClickListener(view -> {
            Intent intent = new Intent(
                    EmergencyTipsActivity.this,
                    AboutAppActivity.class
            );
            startActivity(intent);
        });
    }

    // 🔹 Handle Back Navigation
    @Override
    public void onBackPressed() {

        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}