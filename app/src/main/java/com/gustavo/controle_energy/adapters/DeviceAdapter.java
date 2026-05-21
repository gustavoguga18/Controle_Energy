package com.gustavo.controle_energy.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gustavo.controle_energy.R;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;
import com.gustavo.controle_energy.utils.EnergyCalculator;

import java.util.List;

public class DeviceAdapter
        extends RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder> {

    List<Device> deviceList;

    AppDatabase database;

    public DeviceAdapter(
            List<Device> deviceList,
            AppDatabase database) {

        this.deviceList = deviceList;
        this.database = database;
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_device,
                        parent,
                        false);

        return new DeviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull DeviceViewHolder holder,
            int position) {

        Device device = deviceList.get(position);

        double consumo =
                EnergyCalculator.calcularConsumo(
                        device.potencia,
                        device.horasUso,
                        device.diasMes);

        double valor = consumo * 0.92;

        holder.txtNome.setText(device.nome);

        holder.txtConsumo.setText(
                "Consumo: " +
                        String.format("%.2f", consumo) +
                        " kWh\nValor: R$ " +
                        String.format("%.2f", valor)
        );

        holder.btnExcluir.setOnClickListener(v -> {

            database.deviceDao().delete(device);

            deviceList.remove(position);

            notifyItemRemoved(position);

            notifyItemRangeChanged(
                    position,
                    deviceList.size());
        });
    }

    @Override
    public int getItemCount() {
        return deviceList.size();
    }

    static class DeviceViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtNome;
        TextView txtConsumo;

        Button btnExcluir;

        public DeviceViewHolder(
                @NonNull View itemView) {

            super(itemView);

            txtNome =
                    itemView.findViewById(
                            R.id.txtNomeDevice);

            txtConsumo =
                    itemView.findViewById(
                            R.id.txtConsumoDevice);

            btnExcluir =
                    itemView.findViewById(
                            R.id.btnExcluir);
        }
    }
}