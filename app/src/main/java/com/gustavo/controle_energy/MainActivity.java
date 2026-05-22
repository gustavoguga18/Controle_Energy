package com.gustavo.controle_energy;

import android.content.Intent;
import android.graphics.Color;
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
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.auth.FirebaseAuth;

import com.gustavo.controle_energy.adapters.HistoryAdapter;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;
import com.gustavo.controle_energy.models.MonthlyHistory;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText edtNome, edtPotencia, edtHoras, edtDias, edtTarifa;
    private Button btnCalcular, btnSalvar;
    private TextView txtResultado, txtTotal;

    private BarChart barChart;
    private PieChart pieChart;
    private RecyclerView recyclerHistory;

    private AppDatabase database;

    private double valorMensalAtual = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // DATABASE
        database = AppDatabase.getDatabase(this);

        // CAMPOS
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

        recyclerHistory = findViewById(R.id.recyclerHistory);
        recyclerHistory.setLayoutManager(new LinearLayoutManager(this));

        // BOTÃO CALCULAR
        btnCalcular.setOnClickListener(v -> calcularConsumo());

        // BOTÃO SALVAR
        btnSalvar.setOnClickListener(v -> salvarDispositivo());

        carregarHistorico();
    }

    private void calcularConsumo() {

        try {

            String nome = edtNome.getText().toString();

            double potencia =
                    Double.parseDouble(edtPotencia.getText().toString());

            double horas =
                    Double.parseDouble(edtHoras.getText().toString());

            int dias =
                    Integer.parseInt(edtDias.getText().toString());

            double tarifa =
                    Double.parseDouble(edtTarifa.getText().toString());

            double consumoKwh =
                    (potencia * horas * dias) / 1000;

            valorMensalAtual = consumoKwh * tarifa;

            DecimalFormat df = new DecimalFormat("0.00");

            txtResultado.setText(
                    nome + "\nConsumo: "
                            + df.format(consumoKwh)
                            + " kWh\nValor: R$ "
                            + df.format(valorMensalAtual)
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void salvarDispositivo() {

        try {

            String nome = edtNome.getText().toString();

            double potencia =
                    Double.parseDouble(edtPotencia.getText().toString());

            double horas =
                    Double.parseDouble(edtHoras.getText().toString());

            int dias =
                    Integer.parseInt(edtDias.getText().toString());

            double tarifa =
                    Double.parseDouble(edtTarifa.getText().toString());

            double consumoKwh =
                    (potencia * horas * dias) / 1000;

            double valorMensal = consumoKwh * tarifa;

            Device device = new Device();

            device.nome = nome;
            device.potencia = potencia;
            device.horasDia = horas;
            device.diasMes = dias;
            device.tarifa = tarifa;
            device.valorMensal = valorMensal;

            database.deviceDao().insert(device);

            Toast.makeText(
                    this,
                    "Aparelho salvo",
                    Toast.LENGTH_SHORT
            ).show();

            atualizarGraficos();

            carregarHistorico();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Erro ao salvar",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void atualizarGraficos() {

        List<Device> lista =
                database.deviceDao().listar();

        ArrayList<BarEntry> barEntries =
                new ArrayList<>();

        ArrayList<PieEntry> pieEntries =
                new ArrayList<>();

        double total = 0;

        for (int i = 0; i < lista.size(); i++) {

            Device d = lista.get(i);

            barEntries.add(
                    new BarEntry(i, (float) d.valorMensal)
            );

            pieEntries.add(
                    new PieEntry(
                            (float) d.valorMensal,
                            d.nome
                    )
            );

            total += d.valorMensal;
        }

        txtTotal.setText(
                "Total Mensal: R$ "
                        + new DecimalFormat("0.00").format(total)
        );

        // BAR CHART
        BarDataSet barDataSet =
                new BarDataSet(barEntries, "Consumo");

        barDataSet.setColor(Color.parseColor("#00BCD4"));

        BarData barData = new BarData(barDataSet);

        barChart.setData(barData);

        Description desc1 = new Description();
        desc1.setText("Consumo Mensal");

        barChart.setDescription(desc1);
        barChart.invalidate();

        // PIE CHART
        PieDataSet pieDataSet =
                new PieDataSet(pieEntries, "Aparelhos");

        pieDataSet.setColors(
                Color.RED,
                Color.BLUE,
                Color.GREEN,
                Color.CYAN,
                Color.MAGENTA
        );

        PieData pieData = new PieData(pieDataSet);

        pieChart.setData(pieData);

        Description desc2 = new Description();
        desc2.setText("Distribuição");

        pieChart.setDescription(desc2);
        pieChart.invalidate();
    }

    private void carregarHistorico() {

        List<Device> devices =
                database.deviceDao().listar();

        ArrayList<MonthlyHistory> historico =
                new ArrayList<>();

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "MMM/yyyy",
                        new Locale("pt", "BR")
                );

        for (Device d : devices) {

            historico.add(
                    new MonthlyHistory(
                            sdf.format(new Date()),
                            d.nome,
                            d.valorMensal
                    )
            );
        }

        HistoryAdapter adapter =
                new HistoryAdapter(historico);

        recyclerHistory.setAdapter(adapter);

        atualizarGraficos();
    }

    // MENU SUPERIOR
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(
                R.menu.main_menu,
                menu
        );

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(
            @NonNull MenuItem item
    ) {

        if (item.getItemId() == R.id.menu_perfil) {

            Toast.makeText(
                    this,
                    "Conta conectada",
                    Toast.LENGTH_SHORT
            ).show();

            return true;
        }

        if (item.getItemId() == R.id.menu_sair) {

            FirebaseAuth.getInstance().signOut();

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            LoginActivity.class
                    );

            startActivity(intent);

            finish();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}