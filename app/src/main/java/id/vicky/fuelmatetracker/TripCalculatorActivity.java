package id.vicky.fuelmatetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class TripCalculatorActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_calculator);

        EditText etJarak = findViewById(R.id.etTripJarak);
        EditText etKml = findViewById(R.id.etTripKml);
        EditText etHarga = findViewById(R.id.etTripHarga);
        EditText etPenumpang = findViewById(R.id.etTripPenumpang);
        TextView tvHasil = findViewById(R.id.tvTripHasil);
        Button btnHitung = findViewById(R.id.btnHitungTrip);
        Button btnKembali = findViewById(R.id.btnBackTrip);

        SharedPreferences prefs = getSharedPreferences("KendaraanPref", Context.MODE_PRIVATE);
        etKml.setText(String.valueOf(prefs.getFloat("TARGET_IRIT", 45.0f)));
        etHarga.setText("10000");
        etPenumpang.setText("1");

        btnHitung.setOnClickListener(v -> {
            String jStr = etJarak.getText().toString().trim();
            String kStr = etKml.getText().toString().trim();
            String hStr = etHarga.getText().toString().trim();
            String pStr = etPenumpang.getText().toString().trim();

            if (jStr.isEmpty() || kStr.isEmpty() || hStr.isEmpty()) {
                Toast.makeText(this, "Isi jarak, konsumsi km/L, dan harga bensin!", Toast.LENGTH_SHORT).show();
                return;
            }

            double jarak = Double.parseDouble(jStr);
            double kml = Double.parseDouble(kStr);
            double harga = Double.parseDouble(hStr);
            int orang = pStr.isEmpty() ? 1 : Math.max(1, Integer.parseInt(pStr));

            if (kml <= 0) return;

            double butuhLiter = jarak / kml;
            double totalBiaya = butuhLiter * harga;
            double patungan = totalBiaya / orang;

            tvHasil.setText(String.format(new Locale("in", "ID"),
                    "Estimasi BBM Dibutuhkan: %.2f Liter\n" +
                            "Total Biaya Perjalanan: %s\n" +
                            "Patungan per Orang (%d org): %s",
                    butuhLiter, FuelAdapter.formatRupiah(totalBiaya), orang, FuelAdapter.formatRupiah(patungan)));
        });

        btnKembali.setOnClickListener(v -> finish());
    }
}