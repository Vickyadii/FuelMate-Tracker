package id.vicky.fuelmatetracker;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TaxDocumentReminderActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tax_document_reminder);

        TextView tvStatusStnk = findViewById(R.id.tvStatusStnk);
        TextView tvStatusSim = findViewById(R.id.tvStatusSim);
        EditText etTglStnk = findViewById(R.id.etTglJatuhTempoStnk);
        EditText etBiayaStnk = findViewById(R.id.etEstimasiBiayaStnk);
        EditText etTglSim = findViewById(R.id.etTglMasaBerlakuSim);
        Button btnSimpan = findViewById(R.id.btnSimpanDokumen);
        Button btnBack = findViewById(R.id.btnBackTax);

        SharedPreferences prefs = getSharedPreferences("KendaraanPref", Context.MODE_PRIVATE);

        setupDatePicker(etTglStnk);
        setupDatePicker(etTglSim);

        Runnable refreshCountdown = () -> {
            String tglStnk = prefs.getString("TGL_STNK", "2027-01-15");
            String biayaStnk = prefs.getString("BIAYA_STNK", "265000");
            String tglSim = prefs.getString("TGL_SIM", "2027-06-20");

            etTglStnk.setText(tglStnk);
            etBiayaStnk.setText(biayaStnk);
            etTglSim.setText(tglSim);

            long hariStnk = hitungSelisihHari(tglStnk);
            long hariSim = hitungSelisihHari(tglSim);

            double estBiaya = biayaStnk.isEmpty() ? 0 : Double.parseDouble(biayaStnk);
            tvStatusStnk.setText(String.format(new Locale("in", "ID"),
                    "Pajak STNK: %s (%s)\nEstimasi Biaya: %s",
                    hariStnk >= 0 ? "H-" + hariStnk + " Menuju Jatuh Tempo" : "TERLAMBAT " + Math.abs(hariStnk) + " HARI!",
                    tglStnk, FuelAdapter.formatRupiah(estBiaya)));

            tvStatusSim.setText(String.format(new Locale("in", "ID"),
                    "Masa Berlaku SIM: %s (%s)",
                    hariSim >= 0 ? "H-" + hariSim + " Aktif" : "SUDAH KADALUARSA!",
                    tglSim));
        };

        refreshCountdown.run();

        btnSimpan.setOnClickListener(v -> {
            prefs.edit()
                    .putString("TGL_STNK", etTglStnk.getText().toString().trim())
                    .putString("BIAYA_STNK", etBiayaStnk.getText().toString().trim())
                    .putString("TGL_SIM", etTglSim.getText().toString().trim())
                    .apply();
            Toast.makeText(this, "Jadwal Pajak STNK & SIM diperbarui!", Toast.LENGTH_SHORT).show();
            refreshCountdown.run();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupDatePicker(EditText editText) {
        editText.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (dp, y, m, d) ->
                    editText.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private long hitungSelisihHari(String tanggalTarget) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date target = sdf.parse(tanggalTarget);
            Date today = sdf.parse(sdf.format(new Date()));
            if (target != null && today != null) {
                long diff = target.getTime() - today.getTime();
                return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
            }
        } catch (Exception ignored) {}
        return 0;
    }
}