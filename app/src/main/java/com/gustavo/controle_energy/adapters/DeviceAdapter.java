package com.gustavo.controle_energy.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gustavo.controle_energy.R;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;

import java.util.List;
import java.util.Locale;

public class DeviceAdapter
        extends RecyclerView.Adapter<DeviceAdapter.ViewHolder> {

    private List<Device> lista;
    private Context context;
    private OnDeviceDeletedListener listener;

    // INTERFACE
    public interface OnDeviceDeletedListener {
        void onDeviceDeleted();
    }

    // CONSTRUTOR
    public DeviceAdapter(
            List<Device> lista,
            Context context,
            OnDeviceDeletedListener listener
    ) {

        this.lista = lista;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_device,
                        parent,
                        false
                );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        Device device = lista.get(position);

        holder.txtNome.setText(
                device.nome
        );

        holder.txtInfo.setText(
                String.format(
                        Locale.getDefault(),
                        "R$ %.2f/mês",
                        device.valorMensal
                )
        );

        // EXCLUIR
        holder.btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(context)

                    .setTitle("Excluir")

                    .setMessage(
                            "Deseja remover este aparelho?"
                    )

                    .setPositiveButton(
                            "Sim",
                            (dialog, which) -> {

                                AppDatabase
                                        .getDatabase(context)
                                        .deviceDao()
                                        .delete(device);

                                lista.remove(position);

                                notifyItemRemoved(position);

                                notifyItemRangeChanged(
                                        position,
                                        lista.size()
                                );

                                // ATUALIZAR TOTAL
                                listener.onDeviceDeleted();
                            }
                    )

                    .setNegativeButton(
                            "Cancelar",
                            null
                    )

                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    // VIEW HOLDER
    public static class ViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtNome;
        TextView txtInfo;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtNome =
                    itemView.findViewById(
                            R.id.txtNome
                    );

            txtInfo =
                    itemView.findViewById(
                            R.id.txtInfo
                    );

            btnDelete =
                    itemView.findViewById(
                            R.id.btnDelete
                    );
        }
    }
}