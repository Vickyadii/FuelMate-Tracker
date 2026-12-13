package id.vicky.fuelmatetracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class FuelComparisonActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fuel_comparison);

        EditText etHargaA = findViewById(R.id.etCompHargaA);
        EditText etKmlA = findViewById(R.id.etCompKmlA);
        EditText etHargaB = findViewById(R.id.etCompHargaB);
        EditText etKmlB = findViewById(R.id.etCompKmlB);
        EditText etJarakRutin = findViewById(R.id.etCompJarakBulanan);
        TextView tvHasil = findViewById(R.id.tvCompHasil);
        Button btnBandingkan = findViewById(R.id.btnBandingkanBbm);
        Button btnBack = findViewById(R.id.btnBackComp);

        FuelDatabaseHelper db = new FuelDatabaseHelper(this);
        double avgPertalite = db.getAverageKmlByJenis("Pertalite");
        double avgPertamax = db.getAverageKmlByJenis("Pertamax");

        etHargaA.setText("10000");
        etKmlA.setText(avgPertalite > 0 ? String.format(Locale.US, "%.1f", avgPertalite) : "44.0");
        etHargaB.setText("12950");
        etKmlB.setText(avgPertamax > 0 ? String.format(Locale.US, "%.1f", avgPertamax) : "48.0");
        etJarakRutin.setText("600");

        btnBandingkan.setOnClickListener(v -> {
            try {
                double hA = Double.parseDouble(etHargaA.getText().toString());
                double kA = Double.parseDouble(etKmlA.getText().toString());
                double hB = Double.parseDouble(etHargaB.getText().toString());
                double kB = Double.parseDouble(etKmlB.getText().toString());
                double jarak = Double.parseDouble(etJarakRutin.getText().toString());

                if (kA <= 0 || kB <= 0) return;

                double biayaPerKmA = hA / kA;
                double biayaPerKmB = hB / kB;
                double totalBulanA = biayaPerKmA * jarak;
                double totalBulanB = biayaPerKmB * jarak;
                double selisih = Math.abs(totalBulanA - totalBulanB);

                String pemenang = (biayaPerKmA < biayaPerKmB)
                        ? "BBM A (Pertalite) LEBIH HEMAT!"
                        : "BBM B (Pertamax) LEBIH HEMAT!";

                tvHasil.setText(String.format(new Locale("in", "ID"),
                        "%s\n\n" +
                                "• BBM A: %s/km (Total: %s/bln)\n" +
                                "• BBM B: %s/km (Total: %s/bln)\n\n" +
                                "Selisih Penghematan: %s per bulan (%s / tahun)",
                        pemenang,
                        FuelAdapter.formatRupiah(biayaPerKmA), FuelAdapter.formatRupiah(totalBulanA),
                        FuelAdapter.formatRupiah(biayaPerKmB), FuelAdapter.formatRupiah(totalBulanB),
                        FuelAdapter.formatRupiah(selisih), FuelAdapter.formatRupiah(selisih * 12)));
            } catch (Exception e) {
                Toast.makeText(this, "Lengkapi semua angka perbandingan!", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}