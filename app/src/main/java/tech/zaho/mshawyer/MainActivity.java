package tech.zaho.mshawyer;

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

public class MainActivity extends AppCompatActivity {

    private EditText editTextPlanned, editTextActual;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPlanned = findViewById(R.id.editTextPlanned);
        editTextActual = findViewById(R.id.editTextActual);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDrift();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDrift() {
        String plannedStr = editTextPlanned.getText().toString().trim();
        String actualStr = editTextActual.getText().toString().trim();

        if (plannedStr.isEmpty() || actualStr.isEmpty()) {
            Toast.makeText(this, "Enter both planned and actual start times.", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
        Date plannedTime, actualTime;
        try {
            plannedTime = sdf.parse(plannedStr);
            actualTime = sdf.parse(actualStr);
            if (plannedTime == null || actualTime == null) throw new ParseException("Invalid",0);
        } catch (ParseException e) {
            Toast.makeText(this, "Use HH:mm format (e.g. 09:30)", Toast.LENGTH_SHORT).show();
            resultText = "Invalid time format. Use HH:mm";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        long driftMs = actualTime.getTime() - plannedTime.getTime();
        if (driftMs < -12 * 60 * 60 * 1000) driftMs += 24 * 60 * 60 * 1000; // If wrapped past midnight
        if (driftMs > 12 * 60 * 60 * 1000) driftMs -= 24 * 60 * 60 * 1000;

        int driftMin = (int) Math.round(driftMs / (60.0 * 1000.0));
        String dir = driftMin == 0 ? "Perfect on time!" : (driftMin > 0 ? "Late" : "Early");
        resultText = "Drift: " + Math.abs(driftMin) + " min (" + dir + ")";
        textResult.setText(resultText);

        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TimeDriftLite Result", resultText);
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
        editTextPlanned.setText("");
        editTextActual.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}