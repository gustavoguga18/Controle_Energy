package com.gustavo.controle_energy;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import com.gustavo.controle_energy.adapters.DeviceAdapter;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    EditText edtNome, edtPotencia, edtHoras, edtDias, edtTarifa;

    Button btnCalcular, btnSalvar;

    TextView txtResultado, txtTotal;

    BarChart barChart;
    PieChart pieChart;
    LineChart lineChart;

    RecyclerView recyclerHistorico;

    AppDatabase database;

    List<Device> lista;

    DeviceAdapter adapter;

    double valorMensal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        database = AppDatabase.getDatabase(this);

        edtNome = findViewById(R.id.edtNome);
        edtPotencia = findViewById(R.id.edtPotencia);
        edtHoras = findViewById(R.id.edtHoras);
        edtDias = findViewById(R.id.edtDias);
        edtTarifa = findViewById(R.id.edtTarifa);

        btnCalcular = findViewById(R.id.btnCalcular);
        btnSalvar = findViewById(R.id.btnSalvar);

        txtResultado = findViewById(R.id.txtResultado);
        txtTotal = findViewById(R.id.txtTotal);

        barChart = findViewById(R.id.barChart);
        pieChart = findViewById(R.id.pieChart);
        lineChart = findViewById(R.id.lineChart);

        recyclerHistorico =
                findViewById(R.id.recyclerHistorico);

        recyclerHistorico.setLayoutManager(
                new LinearLayoutManager(this)
        );

        carregarHistorico();

        btnCalcular.setOnClickListener(v -> {

            String nome =
                    edtNome.getText().toString();

            double potencia =
                    Double.parseDouble(
                            edtPotencia.getText().toString()
                    );

            double horas =
                    Double.parseDouble(
                            edtHoras.getText().toString()
                    );

            double dias =
                    Double.parseDouble(
                            edtDias.getText().toString()
                    );

            double tarifa =
                    Double.parseDouble(
                            edtTarifa.getText().toString()
                    );

            double consumo =
                    (potencia * horas * dias) / 1000;

            valorMensal = consumo * tarifa;

            txtResultado.setText(
                    nome + " consome "
                            + String.format("%.2f", consumo)
                            + " kWh/mês"
            );

            txtTotal.setText(
                    "Valor mensal: R$ "
                            + String.format("%.2f",
                            valorMensal)
            );

            criarGraficos(nome, valorMensal);
        });

        btnSalvar.setOnClickListener(v -> {

            String nome =
                    edtNome.getText().toString();

            double potencia =
                    Double.parseDouble(
                            edtPotencia.getText().toString()
                    );

            double horas =
                    Double.parseDouble(
                            edtHoras.getText().toString()
                    );

            double dias =
                    Double.parseDouble(
                            edtDias.getText().toString()
                    );

            double tarifa =
                    Double.parseDouble(
                            edtTarifa.getText().toString()
                    );

            Device device = new Device();

            device.setNome(nome);
            device.setPotencia(potencia);
            device.setHoras(horas);
            device.setDias(dias);
            device.setTarifa(tarifa);
            device.setValorMensal(valorMensal);

            database.deviceDao().insert(device);

            Toast.makeText(
                    this,
                    "Aparelho salvo!",
                    Toast.LENGTH_SHORT
            ).show();

            carregarHistorico();
        });
    }

    private void criarGraficos(
            String nome,
            double valor
    ) {

        ArrayList<BarEntry> barEntries =
                new ArrayList<>();

        barEntries.add(
                new BarEntry(1,
                        (float) valor)
        );

        BarDataSet barDataSet =
                new BarDataSet(
                        barEntries,
                        "Consumo"
                );

        BarData barData =
                new BarData(barDataSet);

        barChart.setData(barData);

        barChart.invalidate();

        ArrayList<PieEntry> pieEntries =
                new ArrayList<>();

        pieEntries.add(
                new PieEntry(
                        (float) valor,
                        nome
                )
        );

        PieDataSet pieDataSet =
                new PieDataSet(
                        pieEntries,
                        "Equipamentos"
                );

        PieData pieData =
                new PieData(pieDataSet);

        pieChart.setData(pieData);

        pieChart.invalidate();
    }

    private void carregarHistorico() {

        lista = database.deviceDao().listar();

        adapter = new DeviceAdapter(lista);

        recyclerHistorico.setAdapter(adapter);

        ArrayList<Entry> entries =
                new ArrayList<>();

        ArrayList<String> labels =
                new ArrayList<>();

        for (int i = 0; i < lista.size(); i++) {

            Device d = lista.get(i);

            entries.add(
                    new Entry(
                            i,
                            (float) d.getValorMensal()
                    )
            );

            labels.add(d.getNome());
        }

        LineDataSet dataSet =
                new LineDataSet(
                        entries,
                        "Histórico Mensal"
                );

        dataSet.setLineWidth(3f);

        dataSet.setCircleRadius(5f);

        LineData lineData =
                new LineData(dataSet);

        lineChart.setData(lineData);

        lineChart.getDescription()
                .setEnabled(false);

        XAxis xAxis =
                lineChart.getXAxis();

        xAxis.setPosition(
                XAxis.XAxisPosition.BOTTOM
        );

        xAxis.setGranularity(1f);

        xAxis.setValueFormatter(
                new IndexAxisValueFormatter(labels)
        );

        lineChart.invalidate();
    }
}