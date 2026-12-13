package id.vicky.fuelmatetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEditFuelActivity extends AppCompatActivity {

    private final String[] JENIS_BBM = {"Pertalite", "Pertamax", "Pertamax Turbo", "Shell Super", "Shell V-Power", "Dexlite", "Solar"};
    private int editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_fuel);

        TextView tvTitle = findViewById(R.id.tvFormTitle);
        TextView tvInfoOdo = findViewById(R.id.tvInfoOdoTerakhir);
        Spinner spJenis = findViewById(R.id.spDialogJenisBbm);
        EditText etOdo = findViewById(R.id.etDialogOdometer);
        EditText etTotalBayar = findViewById(R.id.etDialogTotalBayar);
        EditText etHargaLiter = findViewById(R.id.etDialogHargaPerLiter);
        TextView tvPreview = findViewById(R.id.tvPreviewKalkulasi);
        EditText etTanggal = findViewById(R.id.etDialogTanggal);
        EditText etCatatan = findViewById(R.id.etDialogCatatan);
        Button btnSimpan = findViewById(R.id.btnSimpanBbm);
        Button btnBatal = findViewById(R.id.btnBatalBbm);

        FuelDatabaseHelper dbHelper = new FuelDatabaseHelper(this);
        spJenis.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, JENIS_BBM));

        double lastOdo = dbHelper.getLastOdometer();
        tvInfoOdo.setText(String.format(new Locale("in", "ID"), "Odometer terakhir tercatat: %,.0f km", lastOdo));
        etHargaLiter.setText("10000");
        etTanggal.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));

        if (getIntent().hasExtra("EDIT_ID")) {
            editId = getIntent().getIntExtra("EDIT_ID", -1);
            tvTitle.setText("Edit Catatan Pengisian BBM");
            String jenis = getIntent().getStringExtra("EDIT_JENIS");
            for (int i = 0; i < JENIS_BBM.length; i++) {
                if (JENIS_BBM[i].equals(jenis)) spJenis.setSelection(i);
            }
            etOdo.setText(String.valueOf((long) getIntent().getDoubleExtra("EDIT_ODO", 0)));
            etTotalBayar.setText(String.valueOf((long) getIntent().getDoubleExtra("EDIT_BAYAR", 0)));
            etHargaLiter.setText(String.valueOf((long) getIntent().getDoubleExtra("EDIT_HARGA", 10000)));
            etTanggal.setText(getIntent().getStringExtra("EDIT_TANGGAL"));
            etCatatan.setText(getIntent().getStringExtra("EDIT_CATATAN"));
        }

        etTanggal.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (dp, y, m, d) ->
                    etTanggal.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    double bayar = etTotalBayar.getText().toString().isEmpty() ? 0 : Double.parseDouble(etTotalBayar.getText().toString());
                    double harga = etHargaLiter.getText().toString().isEmpty() ? 0 : Double.parseDouble(etHargaLiter.getText().toString());
                    double odo = etOdo.getText().toString().isEmpty() ? 0 : Double.parseDouble(etOdo.getText().toString());
                    double liter = (harga > 0) ? (bayar / harga) : 0;
                    double jarak = (lastOdo > 0 && odo > lastOdo) ? (odo - lastOdo) : 0;
                    tvPreview.setText(String.format(new Locale("in", "ID"),
                            "Estimasi Volume: %.2f Liter | Selisih Jarak: %,.0f km", liter, jarak));
                } catch (NumberFormatException ignored) {}
            }
            @Override public void afterTextChanged(Editable s) {}
        };
        etTotalBayar.addTextChangedListener(watcher);
        etHargaLiter.addTextChangedListener(watcher);
        etOdo.addTextChangedListener(watcher);

        btnSimpan.setOnClickListener(v -> {
            String odoStr = etOdo.getText().toString().trim();
            String bayarStr = etTotalBayar.getText().toString().trim();
            String hargaStr = etHargaLiter.getText().toString().trim();

            if (odoStr.isEmpty() || bayarStr.isEmpty() || hargaStr.isEmpty()) {
                Toast.makeText(this, "Odometer, Total Bayar, dan Harga/Liter wajib diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            double odo = Double.parseDouble(odoStr);
            double totalBayar = Double.parseDouble(bayarStr);
            double hargaLiter = Double.parseDouble(hargaStr);

            if (hargaLiter <= 0 || totalBayar <= 0) {
                Toast.makeText(this, "Nominal harus lebih dari 0!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (editId == -1 && odo <= lastOdo && lastOdo > 0) {
                Toast.makeText(this, "Odometer baru harus lebih besar dari " + (long) lastOdo + " km!", Toast.LENGTH_LONG).show();
                return;
            }

            double liter = totalBayar / hargaLiter;
            String jenis = spJenis.getSelectedItem().toString();
            String tanggal = etTanggal.getText().toString().trim();
            String catatan = etCatatan.getText().toString().trim();

            if (editId == -1) {
                dbHelper.tambahLog(tanggal, jenis, odo, liter, hargaLiter, totalBayar, catatan);
                Toast.makeText(this, "Pengisian BBM tersimpan!", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.updateLog(editId, tanggal, jenis, odo, liter, hargaLiter, totalBayar, catatan);
                Toast.makeText(this, "Catatan BBM diperbarui!", Toast.LENGTH_SHORT).show();
            }
            finish();
        });

        btnBatal.setOnClickListener(v -> finish());
    }
}