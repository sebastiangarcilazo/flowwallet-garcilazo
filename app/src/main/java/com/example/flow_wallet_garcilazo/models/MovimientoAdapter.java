package com.example.flow_wallet_garcilazo.models;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.flow_wallet_garcilazo.R;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class MovimientoAdapter extends RecyclerView.Adapter<MovimientoAdapter.MovViewHolder> {

    private final List<Movimiento> lista;
    private final SimpleDateFormat sdf =
            new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("es", "AR"));

    public MovimientoAdapter(List<Movimiento> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public MovViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movimiento, parent, false);
        return new MovViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovViewHolder holder, int position) {
        Movimiento mov = lista.get(position);

        holder.tvTipo.setText(mov.getTipo());

        holder.tvDescripcion.setText(mov.getDescripcion());

        Timestamp ts = mov.getFecha();
        if (ts != null) {
            String fechaStr = sdf.format(ts.toDate());
            holder.tvFecha.setText(fechaStr);
        } else {
            holder.tvFecha.setText("");
        }

        double monto = mov.getMonto();
        String textoMonto;

        if ("CARGA".equalsIgnoreCase(mov.getTipo()) || "INICIAL".equalsIgnoreCase(mov.getTipo())) {
            textoMonto = "+ $ " + String.format(Locale.getDefault(), "%.2f", monto);
            holder.tvMonto.setTextColor(Color.parseColor("#4CAF50")); // verde
            holder.vColorTipo.setBackgroundColor(Color.parseColor("#4CAF50"));
        } else {
            textoMonto = "- $ " + String.format(Locale.getDefault(), "%.2f", monto);
            holder.tvMonto.setTextColor(Color.parseColor("#F44336")); // rojo
            holder.vColorTipo.setBackgroundColor(Color.parseColor("#F44336"));
        }

        holder.tvMonto.setText(textoMonto);
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class MovViewHolder extends RecyclerView.ViewHolder {

        View vColorTipo;
        TextView tvTipo, tvDescripcion, tvFecha, tvMonto;

        public MovViewHolder(@NonNull View itemView) {
            super(itemView);
            vColorTipo    = itemView.findViewById(R.id.v_color_tipo);
            tvTipo        = itemView.findViewById(R.id.tv_tipo_mov);
            tvDescripcion = itemView.findViewById(R.id.tv_descripcion_mov);
            tvFecha       = itemView.findViewById(R.id.tv_fecha_mov);
            tvMonto       = itemView.findViewById(R.id.tv_monto_mov);
        }
    }
}
