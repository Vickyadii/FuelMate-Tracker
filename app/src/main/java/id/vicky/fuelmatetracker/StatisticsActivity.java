package id.vicky.fuelmatetracker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        TextView tvRingkasan = findViewById(R.id.tvStatRingkasan);
        TextView tvPerJenis = findViewById(R.id.tvStatPerJenis);
        Button btnKembali = findViewById(R.id.btnBackStat);

        FuelDatabaseHelper db = new FuelDatabaseHelper(this);
        double[] stats = db.getStatistikGlobal();
        double rataKml = stats[1] > 0 ? (stats[0] / stats[1]) : 0;
        double biayaKm = stats[0] > 0 ? (stats[3] / stats[0]) : 0;

        tvRingkasan.setText(String.format(new Locale("in", "ID"),
                "Total Jarak Tercatat: %,.0f km\n" +
                        "Total Konsumsi BBM: %.2f Liter\n" +
                        "Rata-rata Efisiensi: %.1f km/Liter\n" +
                        "Biaya Operasional: %s / km",
                stats[0], stats[2], rataKml, FuelAdapter.formatRupiah(biayaKm)));

        List<String> perJenis = db.getStatistikPerJenisBbm();
        if (perJenis.isEmpty()) {
            tvPerJenis.setText("Belum ada data pengisian BBM.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String item : perJenis) {
                sb.append(item).append("\n\n");
            }
            tvPerJenis.setText(sb.toString().trim());
        }

        btnKembali.setOnClickListener(v -> finish());
    }
}