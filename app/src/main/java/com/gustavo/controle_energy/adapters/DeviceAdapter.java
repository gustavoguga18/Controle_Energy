package com.gustavo.controle_energy.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gustavo.controle_energy.R;
import com.gustavo.controle_energy.models.Device;

import java.util.List;

public class DeviceAdapter
        extends RecyclerView.Adapter<DeviceAdapter.ViewHolder> {

    private List<Device> lista;

    public DeviceAdapter(List<Device> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2,
                        parent,
                        false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        Device device = lista.get(position);

        holder.nome.setText(
                device.getNome()
        );

        holder.info.setText(
                "Potência: "
                        + device.getPotencia()
                        + "W | Horas: "
                        + device.getHoras()
                        + " | Dias: "
                        + device.getDias()
        );
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView nome;
        TextView info;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            nome =
                    itemView.findViewById(android.R.id.text1);

            info =
                    itemView.findViewById(android.R.id.text2);
        }
    }
}