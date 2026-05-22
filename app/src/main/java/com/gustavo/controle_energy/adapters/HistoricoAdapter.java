package com.gustavo.controle_energy.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gustavo.controle_energy.R;
import com.gustavo.controle_energy.models.Historico;

import java.util.List;

public class HistoricoAdapter extends RecyclerView.Adapter<HistoricoAdapter.ViewHolder> {

    private List<Historico> lista;

    public HistoricoAdapter(List<Historico> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_historico, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Historico historico = lista.get(position);

        holder.txtMes.setText(historico.getMes());

        holder.txtValor.setText("R$ " + historico.getValor());
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtMes, txtValor;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtMes = itemView.findViewById(R.id.txtMes);
            txtValor = itemView.findViewById(R.id.txtValor);
        }
    }
}