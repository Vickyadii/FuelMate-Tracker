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

public class ServiceReminderActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_reminder);

        TextView tvOdoSaatIni = findViewById(R.id.tvServiceOdoSekarang);
        TextView tvStatusOli = findViewById(R.id.tvStatusGantiOli);
        EditText etOdoServisTerakhir = findViewById(R.id.etOdoServisTerakhir);
        EditText etIntervalServis = findViewById(R.id.etIntervalServis);
        Button btnSimpanServis = findViewById(R.id.btnSimpanServis);
        Button btnResetSekarang = findViewById(R.id.btnResetServisSekarang);
        Button btnKembali = findViewById(R.id.btnBackService);

        FuelDatabaseHelper db = new FuelDatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("KendaraanPref", Context.MODE_PRIVATE);

        double odoSekarang = db.getLastOdometer();
        tvOdoSaatIni.setText(String.format(new Locale("in", "ID"), "Odometer Terkini: %,.0f km", odoSekarang));

        Runnable updateStatus = () -> {
            float lastService = prefs.getFloat("LAST_SERVICE_ODO", 0f);
            float interval = prefs.getFloat("SERVICE_INTERVAL", 2500f);
            etOdoServisTerakhir.setText(String.valueOf((long) lastService));
            etIntervalServis.setText(String.valueOf((long) interval));

            double targetOdo = lastService + interval;
            double sisaKm = targetOdo - odoSekarang;

            if (odoSekarang == 0) {
                tvStatusOli.setText("Status: Catat pengisian BBM dulu untuk membaca odometer.");
            } else if (sisaKm <= 0) {
                tvStatusOli.setText(String.format(new Locale("in", "ID"),
                        "PERINGATAN: Sudah lewat %,.0f km dari jadwal ganti oli (Target: %,.0f km)!", Math.abs(sisaKm), targetOdo));
            } else {
                tvStatusOli.setText(String.format(new Locale("in", "ID"),
                        "AMAN: Sisa jarak %,.0f km lagi menuju servis berikutnya (Target: %,.0f km).", sisaKm, targetOdo));
            }
        };

        updateStatus.run();

        btnSimpanServis.setOnClickListener(v -> {
            String lastStr = etOdoServisTerakhir.getText().toString().trim();
            String intStr = etIntervalServis.getText().toString().trim();
            if (!lastStr.isEmpty() && !intStr.isEmpty()) {
                prefs.edit()
                        .putFloat("LAST_SERVICE_ODO", Float.parseFloat(lastStr))
                        .putFloat("SERVICE_INTERVAL", Float.parseFloat(intStr))
                        .apply();
                Toast.makeText(this, "Jadwal servis disimpan!", Toast.LENGTH_SHORT).show();
                updateStatus.run();
            }
        });

        btnResetSekarang.setOnClickListener(v -> {
            prefs.edit().putFloat("LAST_SERVICE_ODO", (float) odoSekarang).apply();
            Toast.makeText(this, "Odometer servis di-reset ke " + (long) odoSekarang + " km!", Toast.LENGTH_SHORT).show();
            updateStatus.run();
        });

        btnKembali.setOnClickListener(v -> finish());
    }
}