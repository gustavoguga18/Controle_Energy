package com.gustavo.controle_energy;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.auth.FirebaseAuth;

import com.gustavo.controle_energy.adapters.DeviceAdapter;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText edtNome;
    private EditText edtPotencia;
    private EditText edtHoras;
    private EditText edtDias;
    private EditText edtTarifa;

    private Button btnCalcular;
    private Button btnSalvar;

    private TextView txtResultado;
    private TextView txtTotal;

    private BarChart barChart;
    private PieChart pieChart;

    private RecyclerView recyclerHistory;

    private AppDatabase db;

    private List<Device> listaDevices;
    private DeviceAdapter adapter;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // FIREBASE
        mAuth = FirebaseAuth.getInstance();

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // DATABASE
        db = AppDatabase.getDatabase(this);

        // CAMPOS
        edtNome = findViewById(R.id.edtNome);
        edtPotencia = findViewById(R.id.edtPotencia);
        edtHoras = findViewById(R.id.edtHoras);
        edtDias = findViewById(R.id.edtDias);
        edtTarifa = findViewById(R.id.edtTarifa);

        // BOTÕES
        btnCalcular = findViewById(R.id.btnCalcular);
        btnSalvar = findViewById(R.id.btnSalvar);

        // TEXTOS
        txtResultado = findViewById(R.id.txtResultado);
        txtTotal = findViewById(R.id.txtTotal);

        // GRÁFICOS
        barChart = findViewById(R.id.barChart);
        pieChart = findViewById(R.id.pieChart);

        // CONFIG GRÁFICOS
        configurarGraficos();

        // RECYCLER
        recyclerHistory = findViewById(R.id.recyclerHistory);

        recyclerHistory.setLayoutManager(
                new LinearLayoutManager(this)
        );

        listaDevices = new ArrayList<>();

        adapter = new DeviceAdapter(
                listaDevices,
                this
        );

        recyclerHistory.setAdapter(adapter);

        // CARREGAR DADOS
        carregarHistorico();

        // CALCULAR
        btnCalcular.setOnClickListener(v -> {
            calcularConsumo();
        });

        // SALVAR
        btnSalvar.setOnClickListener(v -> {
            salvarDevice();
        });
    }

    // MENU
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(
                R.menu.main_menu,
                menu
        );

        return true;
    }

    // MENU CLIQUE
    @Override
    public boolean onOptionsItemSelected(
            @NonNull MenuItem item
    ) {

        // PERFIL
        if (item.getItemId() == R.id.menu_perfil) {

            Toast.makeText(
                    this,
                    "Conta conectada",
                    Toast.LENGTH_SHORT
            ).show();

            return true;
        }

        // SAIR
        if (item.getItemId() == R.id.menu_sair) {

            mAuth.signOut();

            Toast.makeText(
                    this,
                    "Conta desconectada",
                    Toast.LENGTH_SHORT
            ).show();

            startActivity(
                    new Intent(
                            MainActivity.this,
                            LoginActivity.class
                    )
            );

            finish();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // CONFIG GRÁFICOS
    private void configurarGraficos() {

        // BAR CHART
        barChart.getDescription().setEnabled(false);
        barChart.animateY(1500);

        // PIE CHART
        pieChart.getDescription().setEnabled(false);
        pieChart.setUsePercentValues(true);
        pieChart.animateY(1500);
    }

    // CALCULAR
    private void calcularConsumo() {

        try {

            double potencia = Double.parseDouble(
                    edtPotencia.getText().toString()
            );

            double horas = Double.parseDouble(
                    edtHoras.getText().toString()
            );

            int dias = Integer.parseInt(
                    edtDias.getText().toString()
            );

            double tarifa = Double.parseDouble(
                    edtTarifa.getText().toString()
            );

            double consumo =
                    (potencia * horas * dias) / 1000;

            double valor =
                    consumo * tarifa;

            txtResultado.setText(
                    String.format(
                            Locale.getDefault(),
                            "Consumo: %.2f kWh\nValor: R$ %.2f",
                            consumo,
                            valor
                    )
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // SALVAR
    private void salvarDevice() {

        try {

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

            int dias =
                    Integer.parseInt(
                            edtDias.getText().toString()
                    );

            double tarifa =
                    Double.parseDouble(
                            edtTarifa.getText().toString()
                    );

            double consumo =
                    (potencia * horas * dias) / 1000;

            double valor =
                    consumo * tarifa;

            Device device = new Device();

            device.nome = nome;
            device.potencia = potencia;
            device.horasDia = horas;
            device.diasMes = dias;
            device.tarifa = tarifa;
            device.valorMensal = valor;

            // SALVAR NO ROOM
            db.deviceDao().insert(device);

            Toast.makeText(
                    this,
                    "Aparelho salvo",
                    Toast.LENGTH_SHORT
            ).show();

            limparCampos();

            carregarHistorico();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Erro ao salvar",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // CARREGAR HISTÓRICO
    private void carregarHistorico() {

        listaDevices.clear();

        listaDevices.addAll(
                db.deviceDao().listar()
        );

        adapter.notifyDataSetChanged();

        atualizarGraficos();

        atualizarTotal();
    }

    // TOTAL
    private void atualizarTotal() {

        double total = 0;

        for (Device d : listaDevices) {

            total += d.valorMensal;
        }

        txtTotal.setText(
                String.format(
                        Locale.getDefault(),
                        "Total mensal: R$ %.2f",
                        total
                )
        );
    }

    // GRÁFICOS
    private void atualizarGraficos() {

        List<BarEntry> barEntries =
                new ArrayList<>();

        List<PieEntry> pieEntries =
                new ArrayList<>();

        for (int i = 0; i < listaDevices.size(); i++) {

            Device d = listaDevices.get(i);

            // BARRAS
            barEntries.add(
                    new BarEntry(
                            i,
                            (float) d.valorMensal
                    )
            );

            // PIZZA
            pieEntries.add(
                    new PieEntry(
                            (float) d.valorMensal,
                            d.nome
                    )
            );
        }

        // BAR DATASET
        BarDataSet barDataSet =
                new BarDataSet(
                        barEntries,
                        "Consumo Mensal"
                );

        BarData barData =
                new BarData(barDataSet);

        barChart.setData(barData);
        barChart.invalidate();

        // PIE DATASET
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

    // LIMPAR CAMPOS
    private void limparCampos() {

        edtNome.setText("");
        edtPotencia.setText("");
        edtHoras.setText("");
        edtDias.setText("");
        edtTarifa.setText("");
    }
}