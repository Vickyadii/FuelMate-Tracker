package id.vicky.fuelmatetracker;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class FuelAdapter extends RecyclerView.Adapter<FuelAdapter.ViewHolder> {

    private List<FuelLog> listLog;
    private double targetIritKml;
    private OnLogClickListener listener;

    public interface OnLogClickListener {
        void onLogClick(FuelLog log);
    }

    public FuelAdapter(List<FuelLog> listLog, double targetIritKml, OnLogClickListener listener) {
        this.listLog = listLog;
        this.targetIritKml = targetIritKml;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bbm, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FuelLog log = listLog.get(position);
        Locale idLocale = new Locale("in", "ID");

        String catatanSuffix = (log.getCatatan() != null && !log.getCatatan().isEmpty())
                ? " (" + log.getCatatan() + ")" : "";
        holder.tvJenisBbm.setText(log.getJenisBbm() + " • " + log.getTanggal() + catatanSuffix);

        if (log.getJarakTempuh() > 0) {
            holder.tvOdometer.setText(String.format(idLocale,
                    "Odometer: %,.0f km (+%,.0f km dari sebelumnya)", log.getOdometer(), log.getJarakTempuh()));

            double biayaPerKm = log.getTotalBayar() / log.getJarakTempuh();
            holder.tvDetailLiter.setText(String.format(idLocale,
                    "%.2f Liter • %s/km", log.getLiter(), formatRupiah(biayaPerKm)));

            // Badge Efisiensi Pintar
            double kml = log.getKmPerLiter();
            if (kml >= targetIritKml) {
                holder.tvBadgeEfisiensi.setText(String.format(idLocale, "%.1f km/L • Irit", kml));
                holder.tvBadgeEfisiensi.setBackgroundColor(Color.parseColor("#2E7D32")); // Hijau
            } else if (kml >= targetIritKml * 0.8) {
                holder.tvBadgeEfisiensi.setText(String.format(idLocale, "%.1f km/L • Normal", kml));
                holder.tvBadgeEfisiensi.setBackgroundColor(Color.parseColor("#1565C0")); // Biru
            } else {
                holder.tvBadgeEfisiensi.setText(String.format(idLocale, "%.1f km/L • Boros", kml));
                holder.tvBadgeEfisiensi.setBackgroundColor(Color.parseColor("#C62828")); // Merah
            }
        } else {
            holder.tvOdometer.setText(String.format(idLocale,
                    "Odometer Awal: %,.0f km (Titik acuan pertama)", log.getOdometer()));
            holder.tvDetailLiter.setText(String.format(idLocale,
                    "%.2f Liter • @%s/L", log.getLiter(), formatRupiah(log.getHargaPerLiter())));
            holder.tvBadgeEfisiensi.setText("Odometer Awal");
            holder.tvBadgeEfisiensi.setBackgroundColor(Color.parseColor("#546E7A")); // Abu-abu
        }

        holder.tvTotalHarga.setText(formatRupiah(log.getTotalBayar()));
        holder.itemView.setOnClickListener(v -> listener.onLogClick(log));
    }

    @Override
    public int getItemCount() {
        return listLog.size();
    }

    public static String formatRupiah(double amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvJenisBbm, tvBadgeEfisiensi, tvOdometer, tvDetailLiter, tvTotalHarga;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJenisBbm = itemView.findViewById(R.id.tvItemJenisBbm);
            tvBadgeEfisiensi = itemView.findViewById(R.id.tvItemBadgeEfisiensi);
            tvOdometer = itemView.findViewById(R.id.tvItemOdometer);
            tvDetailLiter = itemView.findViewById(R.id.tvItemDetailLiter);
            tvTotalHarga = itemView.findViewById(R.id.tvItemTotalHarga);
        }
    }
}