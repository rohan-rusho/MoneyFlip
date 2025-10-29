package com.riareload;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText inputAmount;
    private Spinner spinnerFromCurrency, spinnerToCurrency;
    private AppCompatButton btnConvertMoney, btnCopyMoney, btnShareMoney, btnResetMoneyFlip;
    private CardView resultCardMoneyFlip;
    private TextView textMoneyResult;
    private String moneyResultText = "";

    // Example currency list
    private String[] currencies = {"USD", "EUR", "GBP", "IDR", "JPY", "INR", "AUD", "CAD"};

    // Hardcoded rates to USD (for demo, update as needed)
    private final Map<String, Double> ratesToUSD = new HashMap<String, Double>() {{
        put("USD", 1.0);
        put("EUR", 1.08);   // 1 EUR = 1.08 USD
        put("GBP", 1.22);   // 1 GBP = 1.22 USD
        put("IDR", 0.000063); // 1 IDR = 0.000063 USD
        put("JPY", 0.0066); // 1 JPY = 0.0066 USD
        put("INR", 0.012);  // 1 INR = 0.012 USD
        put("AUD", 0.63);   // 1 AUD = 0.63 USD
        put("CAD", 0.73);   // 1 CAD = 0.73 USD
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputAmount = findViewById(R.id.inputAmount);
        spinnerFromCurrency = findViewById(R.id.spinnerFromCurrency);
        spinnerToCurrency = findViewById(R.id.spinnerToCurrency);
        btnConvertMoney = findViewById(R.id.btnConvertMoney);
        btnCopyMoney = findViewById(R.id.btnCopyMoney);
        btnShareMoney = findViewById(R.id.btnShareMoney);
        btnResetMoneyFlip = findViewById(R.id.btnResetMoneyFlip);
        resultCardMoneyFlip = findViewById(R.id.resultCardMoneyFlip);
        textMoneyResult = findViewById(R.id.textMoneyResult);

        ArrayAdapter<String> currencyAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, currencies);
        spinnerFromCurrency.setAdapter(currencyAdapter);
        spinnerToCurrency.setAdapter(currencyAdapter);

        btnConvertMoney.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertMoney();
            }
        });

        btnCopyMoney.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyMoneyResult();
            }
        });

        btnShareMoney.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareMoneyResult();
            }
        });

        btnResetMoneyFlip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });
    }

    private void convertMoney() {
        String amountStr = inputAmount.getText().toString().trim();
        String fromCurrency = spinnerFromCurrency.getSelectedItem().toString();
        String toCurrency = spinnerToCurrency.getSelectedItem().toString();

        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            double rate = getManualRate(fromCurrency, toCurrency);
            double result = amount * rate;

            moneyResultText = String.format(Locale.US, "%.2f %s = %.2f %s\n(Rate: %.4f)",
                    amount, fromCurrency, result, toCurrency, rate);
            textMoneyResult.setText(moneyResultText);
            resultCardMoneyFlip.setVisibility(View.VISIBLE);
            btnCopyMoney.setVisibility(View.VISIBLE);
            btnShareMoney.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount. Please enter a valid number.", Toast.LENGTH_SHORT).show();
        }
    }

    // Manual rate conversion: fromCurrency -> USD -> toCurrency
    private double getManualRate(String from, String to) {
        double rateFromUSD = ratesToUSD.getOrDefault(from, 1.0);
        double rateToUSD = ratesToUSD.getOrDefault(to, 1.0);

        // Convert fromCurrency to USD, then USD to toCurrency
        double rate = rateToUSD / rateFromUSD;
        return rate;
    }

    private void copyMoneyResult() {
        if (!TextUtils.isEmpty(moneyResultText)) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Money Result", moneyResultText);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Result copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareMoneyResult() {
        if (!TextUtils.isEmpty(moneyResultText)) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, moneyResultText);
            startActivity(Intent.createChooser(shareIntent, "Share Converted Value"));
        }
    }

    private void resetAll() {
        inputAmount.setText("");
        resultCardMoneyFlip.setVisibility(View.GONE);
        btnCopyMoney.setVisibility(View.GONE);
        btnShareMoney.setVisibility(View.GONE);
        moneyResultText = "";
    }
}