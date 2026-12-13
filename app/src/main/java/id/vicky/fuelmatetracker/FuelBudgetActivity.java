package id.vicky.fuelmatetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FuelBudgetActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fuel_budget);

        TextView tvPersen = findViewById(R.id.tvBudgetPersen);
        TextView tvDetailNominal = findViewById(R.id.tvBudgetNominal);
        TextView tvStatus = findViewById(R.id.tvBudgetStatus);
        ProgressBar pbBudget = findViewById(R.id.pbFuelBudget);
        EditText etTargetBudget = findViewById(R.id.etTargetBudgetBulanan);
        Button btnSimpan = findViewById(R.id.btnSimpanBudget);
        Button btnBack = findViewById(R.id.btnBackBudget);

        FuelDatabaseHelper db = new FuelDatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("KendaraanPref", Context.MODE_PRIVATE);

        String bulanIni = new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
        double terpakai = db.getBiayaBulanIni(bulanIni);

        Runnable refreshBudget = () -> {
            float batasBudget = prefs.getFloat("MONTHLY_BUDGET", 300000f);
            etTargetBudget.setText(String.valueOf((long) batasBudget));

            int persen = batasBudget > 0 ? (int) Math.min(100, (terpakai / batasBudget) * 100) : 0;
            double sisa = batasBudget - terpakai;
            double sisaLiterPertalite = Math.max(0, sisa / 10000.0);

            pbBudget.setProgress(persen);
            tvPersen.setText(persen + "%");
            tvDetailNominal.setText(String.format(new Locale("in", "ID"),
                    "Terpakai: %s / %s\nSisa Kuota: %s (~%.1f Liter Pertalite)",
                    FuelAdapter.formatRupiah(terpakai),
                    FuelAdapter.formatRupiah(batasBudget),
                    FuelAdapter.formatRupiah(Math.max(0, sisa)),
                    sisaLiterPertalite));

            if (persen >= 90) {
                tvStatus.setText("STATUS: WASPADA OVER-BUDGET! Pengeluaran mendekati batas.");
                tvStatus.setTextColor(Color.parseColor("#C62828"));
            } else if (persen >= 70) {
                tvStatus.setText("STATUS: HATI-HATI • Anggaran sudah terpakai di atas 70%.");
                tvStatus.setTextColor(Color.parseColor("#EF6C00"));
            } else {
                tvStatus.setText("STATUS: AMAN • Pengeluaran bensin masih terkendali.");
                tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            }
        };

        refreshBudget.run();

        btnSimpan.setOnClickListener(v -> {
            String val = etTargetBudget.getText().toString().trim();
            if (!val.isEmpty()) {
                prefs.edit().putFloat("MONTHLY_BUDGET", Float.parseFloat(val)).apply();
                Toast.makeText(this, "Target anggaran bulanan disimpan!", Toast.LENGTH_SHORT).show();
                refreshBudget.run();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}