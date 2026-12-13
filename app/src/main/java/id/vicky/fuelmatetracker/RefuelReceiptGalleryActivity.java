package id.vicky.fuelmatetracker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class RefuelReceiptGalleryActivity extends AppCompatActivity {

    private ImageView ivStruk;
    private int logId;
    private SharedPreferences prefs;

    private final ActivityResultLauncher<String[]> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}
                    prefs.edit().putString("STRUK_URI_" + logId, uri.toString()).apply();
                    ivStruk.setImageURI(uri);
                    Toast.makeText(this, "Foto struk SPBU berhasil dilampirkan!", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_refuel_receipt_gallery);

        TextView tvDetailStruk = findViewById(R.id.tvDetailStrukDigital);
        ivStruk = findViewById(R.id.ivFotoStrukSpbu);
        Button btnPilihFoto = findViewById(R.id.btnLampirkanStruk);
        Button btnBack = findViewById(R.id.btnBackReceipt);

        prefs = getSharedPreferences("KendaraanPref", Context.MODE_PRIVATE);
        logId = getIntent().getIntExtra("LOG_ID", -1);

        String tanggal = getIntent().getStringExtra("LOG_TANGGAL");
        String jenis = getIntent().getStringExtra("LOG_JENIS");
        double odo = getIntent().getDoubleExtra("LOG_ODO", 0);
        double jarak = getIntent().getDoubleExtra("LOG_JARAK", 0);
        double liter = getIntent().getDoubleExtra("LOG_LITER", 0);
        double harga = getIntent().getDoubleExtra("LOG_HARGA", 0);
        double bayar = getIntent().getDoubleExtra("LOG_BAYAR", 0);
        double kml = getIntent().getDoubleExtra("LOG_KML", 0);
        String catatan = getIntent().getStringExtra("LOG_CATATAN");

        tvDetailStruk.setText(String.format(new Locale("in", "ID"),
                "STRUK PENGISIAN BBM DIGITAL\n" +
                        "----------------------------------------\n" +
                        "Tanggal        : %s\n" +
                        "Jenis BBM      : %s\n" +
                        "SPBU / Lokasi  : %s\n" +
                        "Odometer       : %,.0f km (+%,.0f km)\n" +
                        "Volume         : %.2f Liter\n" +
                        "Harga / Liter  : %s\n" +
                        "Efisiensi      : %.1f km/L\n" +
                        "----------------------------------------\n" +
                        "TOTAL BAYAR    : %s",
                tanggal, jenis, (catatan == null || catatan.isEmpty() ? "-" : catatan),
                odo, jarak, liter, FuelAdapter.formatRupiah(harga), kml,
                FuelAdapter.formatRupiah(bayar)));

        String savedUri = prefs.getString("STRUK_URI_" + logId, null);
        if (savedUri != null) {
            try {
                ivStruk.setImageURI(Uri.parse(savedUri));
            } catch (Exception ignored) {}
        }

        btnPilihFoto.setOnClickListener(v -> pickImageLauncher.launch(new String[]{"image/*"}));
        btnBack.setOnClickListener(v -> finish());
    }
}