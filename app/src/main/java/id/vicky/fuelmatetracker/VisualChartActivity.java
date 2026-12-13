package id.vicky.fuelmatetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

public class VisualChartActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visual_chart);

        FrameLayout chartContainer = findViewById(R.id.chartContainer);
        TextView tvInsight = findViewById(R.id.tvChartInsight);
        Button btnBack = findViewById(R.id.btnBackChart);

        FuelDatabaseHelper db = new FuelDatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("KendaraanPref", Context.MODE_PRIVATE);
        float targetIrit = prefs.getFloat("TARGET_IRIT", 45.0f);

        List<FuelLog> recentLogs = db.getRecentEfficiencyChartData();
        chartContainer.addView(new EfficiencyBarChartView(this, recentLogs, targetIrit));

        if (recentLogs.isEmpty()) {
            tvInsight.setText("Belum cukup data (minimal 2 kali catat pengisian BBM) untuk menampilkan grafik tren.");
        } else {
            double maxKml = 0;
            String bestDate = "-";
            for (FuelLog l : recentLogs) {
                if (l.getKmPerLiter() > maxKml) {
                    maxKml = l.getKmPerLiter();
                    bestDate = l.getTanggal();
                }
            }
            tvInsight.setText(String.format(new Locale("in", "ID"),
                    "Rekor Paling Irit: %.1f km/L (Tanggal %s)\nStandar Target Kendaraan: %.1f km/L",
                    maxKml, bestDate, targetIrit));
        }

        btnBack.setOnClickListener(v -> finish());
    }

    private static class EfficiencyBarChartView extends View {
        private final List<FuelLog> data;
        private final float targetKml;
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bestBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public EfficiencyBarChartView(Context context, List<FuelLog> data, float targetKml) {
            super(context);
            this.data = data;
            this.targetKml = targetKml;

            barPaint.setColor(Color.parseColor("#1E88E5"));
            bestBarPaint.setColor(Color.parseColor("#2E7D32"));

            textPaint.setColor(Color.parseColor("#263238"));
            textPaint.setTextSize(30f);
            textPaint.setTextAlign(Paint.Align.CENTER);

            linePaint.setColor(Color.parseColor("#2E7D32"));
            linePaint.setStrokeWidth(4f);
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setPathEffect(new DashPathEffect(new float[]{15f, 10f}, 0));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();

            if (data == null || data.isEmpty()) {
                canvas.drawText("Belum ada data grafik efisiensi", width / 2f, height / 2f, textPaint);
                return;
            }

            double maxVal = Math.max(targetKml * 1.25, 60.0);
            for (FuelLog l : data) {
                if (l.getKmPerLiter() > maxVal) maxVal = l.getKmPerLiter() * 1.15;
            }

            int bottomPadding = 80;
            int topPadding = 60;
            float chartHeight = height - bottomPadding - topPadding;

            // Gambar garis putus-putus Target Irit
            float targetY = height - bottomPadding - (float) ((targetKml / maxVal) * chartHeight);
            canvas.drawLine(40, targetY, width - 40, targetY, linePaint);

            int count = data.size();
            float slotWidth = (width - 80f) / count;
            float barWidth = Math.min(slotWidth * 0.55f, 110f);

            for (int i = 0; i < count; i++) {
                FuelLog log = data.get(i);
                float val = (float) log.getKmPerLiter();
                float barHeight = (float) ((val / maxVal) * chartHeight);

                float centerX = 40 + (i * slotWidth) + (slotWidth / 2f);
                float left = centerX - (barWidth / 2f);
                float right = centerX + (barWidth / 2f);
                float top = height - bottomPadding - barHeight;
                float bottom = height - bottomPadding;

                RectF rect = new RectF(left, top, right, bottom);
                canvas.drawRoundRect(rect, 16f, 16f, val >= targetKml ? bestBarPaint : barPaint);

                // Nilai km/L di atas batang
                textPaint.setFakeBoldText(true);
                canvas.drawText(String.format(Locale.US, "%.1f", val), centerX, top - 14f, textPaint);

                // Tanggal singkat (MM-DD) di bawah batang
                textPaint.setFakeBoldText(false);
                String tglPendek = log.getTanggal().length() >= 10 ? log.getTanggal().substring(5) : log.getTanggal();
                canvas.drawText(tglPendek, centerX, height - 30f, textPaint);
            }
        }
    }
}