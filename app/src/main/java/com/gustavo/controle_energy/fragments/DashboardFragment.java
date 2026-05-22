package com.gustavo.controle_energy.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import com.gustavo.controle_energy.R;
import com.gustavo.controle_energy.adapters.DeviceAdapter;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private RecyclerView recyclerHistory;

    private TextView txtTotal;

    private BarChart barChart;
    private PieChart pieChart;

    private AppDatabase db;

    private List<Device> listaDevices;

    private DeviceAdapter adapter;

    public DashboardFragment() {
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {

        View view = inflater.inflate(
                R.layout.fragment_dashboard,
                container,
                false
        );

        // DATABASE
        db = AppDatabase.getDatabase(requireContext());

        // COMPONENTES
        recyclerHistory =
                view.findViewById(R.id.recyclerHistory);

        txtTotal =
                view.findViewById(R.id.txtTotal);

        barChart =
                view.findViewById(R.id.barChart);

        pieChart =
                view.findViewById(R.id.pieChart);

        // RECYCLER
        recyclerHistory.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        listaDevices = new ArrayList<>();

        adapter = new DeviceAdapter(
                listaDevices,
                requireContext(),
                () -> carregarDados()
        );

        recyclerHistory.setAdapter(adapter);

        // CARREGAR
        carregarDados();

        return view;
    }

    // CARREGAR DADOS
    private void carregarDados(){

        listaDevices.clear();

        listaDevices.addAll(
                db.deviceDao().listar()
        );

        adapter.notifyDataSetChanged();

        atualizarTotal();

        atualizarGraficos();
    }

    // TOTAL
    private void atualizarTotal(){

        double total = 0;

        for(Device d : listaDevices){

            total += d.valorMensal;
        }

        txtTotal.setText(
                String.format(
                        Locale.getDefault(),
                        "R$ %.2f",
                        total
                )
        );
    }

    // GRÁFICOS
    private void atualizarGraficos(){

        List<BarEntry> barEntries =
                new ArrayList<>();

        List<PieEntry> pieEntries =
                new ArrayList<>();

        for(int i = 0; i < listaDevices.size(); i++){

            Device d = listaDevices.get(i);

            barEntries.add(
                    new BarEntry(
                            i,
                            (float)d.valorMensal
                    )
            );

            pieEntries.add(
                    new PieEntry(
                            (float)d.valorMensal,
                            d.nome
                    )
            );
        }

        // BARRAS
        BarDataSet barDataSet =
                new BarDataSet(
                        barEntries,
                        "Consumo"
                );

        BarData barData =
                new BarData(barDataSet);

        barChart.setData(barData);

        barChart.invalidate();

        // PIZZA
        PieDataSet pieDataSet =
                new PieDataSet(
                        pieEntries,
                        "Distribuição"
                );

        PieData pieData =
                new PieData(pieDataSet);

        pieChart.setData(pieData);

        pieChart.invalidate();
    }
}