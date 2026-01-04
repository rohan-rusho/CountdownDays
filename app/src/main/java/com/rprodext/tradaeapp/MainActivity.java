package com.rprodext.tradaeapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTargetDate;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textCountdownResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTargetDate = findViewById(R.id.editTextTargetDate);
        btnCalculate = findViewById(R.id.btnCalculateCountdown);
        btnCopy = findViewById(R.id.btnCopyCountdown);
        btnShare = findViewById(R.id.btnShareCountdown);
        btnReset = findViewById(R.id.btnResetCountdown);
        resultCard = findViewById(R.id.resultCardCountdownDays);
        textCountdownResult = findViewById(R.id.textCountdownResult);

        resultCard.setVisibility(View.VISIBLE);
        textCountdownResult.setText("Days remaining will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateCountdown();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateCountdown() {
        String targetDateStr = editTextTargetDate.getText().toString().trim();

        if (targetDateStr.isEmpty()) {
            Toast.makeText(this, "Enter the target date.", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        try {
            Date now = new Date();
            Date targetDate = sdf.parse(targetDateStr);
            if (targetDate == null) throw new ParseException(targetDateStr, 0);

            long diffMillis = targetDate.getTime() - now.getTime();
            long days = TimeUnit.MILLISECONDS.toDays(diffMillis);

            if (days < 0) {
                resultText = "The target date has already passed.";
            } else {
                resultText = "Days remaining: " + days;
            }
            textCountdownResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (ParseException e) {
            Toast.makeText(this, "Enter date as YYYY-MM-DD.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("CountdownDays Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextTargetDate.setText("");
        resultText = "";
        textCountdownResult.setText("Days remaining will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}