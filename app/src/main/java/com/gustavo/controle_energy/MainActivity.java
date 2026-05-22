package com.gustavo.controle_energy;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import androidx.appcompat.app.AppCompatActivity;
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

import com.github.mikephil.charting.utils.ColorTemplate;

import com.google.firebase.firestore.FirebaseFirestore;

import com.gustavo.controle_energy.adapters.DeviceAdapter;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;
import com.gustavo.controle_energy.utils.EnergyCalculator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    FirebaseAuth firebaseAuth;
    EditText edtNome;
    EditText edtPotencia;
    EditText edtHoras;
    EditText edtDias;
    EditText edtTarifa;

    Button btnCalcular;
    Button btnSalvar;

    TextView txtResultado;
    TextView txtTotal;

    RecyclerView recyclerDevices;

    BarChart barChart;
    PieChart pieChart;

    DeviceAdapter adapter;

    List<Device> deviceList;

    AppDatabase database;

    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        firebaseAuth = FirebaseAuth.getInstance();
        database = AppDatabase.getDatabase(this);

        firestore = FirebaseFirestore.getInstance();

        edtNome = findViewById(R.id.edtNome);
        edtPotencia = findViewById(R.id.edtPotencia);
        edtHoras = findViewById(R.id.edtHoras);
        edtDias = findViewById(R.id.edtDias);
        edtTarifa = findViewById(R.id.edtTarifa);

        btnCalcular = findViewById(R.id.btnCalcular);
        btnSalvar = findViewById(R.id.btnSalvar);

        txtResultado = findViewById(R.id.txtResultado);
        txtTotal = findViewById(R.id.txtTotal);

        recyclerDevices = findViewById(R.id.recyclerDevices);

        barChart = findViewById(R.id.barChart);
        pieChart = findViewById(R.id.pieChart);

        recyclerDevices.setLayoutManager(
                new LinearLayoutManager(this));

        carregarAparelhos();

        btnCalcular.setOnClickListener(v -> calcularConsumo());

        btnSalvar.setOnClickListener(v -> salvarAparelho());
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.menu_logout) {

            firebaseAuth.signOut();

            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();

            return true;
        }

        if (item.getItemId() == R.id.menu_account) {

            Toast.makeText(this, "Conta Google conectada", Toast.LENGTH_SHORT).show();

            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    private void calcularConsumo() {

        if (edtNome.getText().toString().isEmpty() ||
                edtPotencia.getText().toString().isEmpty() ||
                edtHoras.getText().toString().isEmpty() ||
                edtDias.getText().toString().isEmpty() ||
                edtTarifa.getText().toString().isEmpty()) {

            Toast.makeText(
                    this,
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String nome = edtNome.getText().toString();

        double potencia = Double.parseDouble(
                edtPotencia.getText().toString());

        double horas = Double.parseDouble(
                edtHoras.getText().toString());

        int dias = Integer.parseInt(
                edtDias.getText().toString());

        double tarifa = Double.parseDouble(
                edtTarifa.getText().toString());

        double consumo =
                EnergyCalculator.calcularConsumo(
                        potencia,
                        horas,
                        dias);

        double valor =
                EnergyCalculator.calcularValor(
                        consumo,
                        tarifa);

        txtResultado.setText(
                "Aparelho: " + nome +
                        "\nConsumo: " +
                        String.format("%.2f", consumo) +
                        " kWh" +
                        "\nValor estimado: R$ " +
                        String.format("%.2f", valor)
        );
    }

    private void salvarAparelho() {

        if (edtNome.getText().toString().isEmpty() ||
                edtPotencia.getText().toString().isEmpty() ||
                edtHoras.getText().toString().isEmpty() ||
                edtDias.getText().toString().isEmpty()) {

            Toast.makeText(
                    this,
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Device device = new Device();

        device.nome = edtNome.getText().toString();

        device.potencia = Double.parseDouble(
                edtPotencia.getText().toString());

        device.horasUso = Double.parseDouble(
                edtHoras.getText().toString());

        device.diasMes = Integer.parseInt(
                edtDias.getText().toString());

        // Salvar Room
        database.deviceDao().insert(device);

        // Salvar Firebase
        Map<String, Object> aparelho =
                new HashMap<>();

        aparelho.put("nome", device.nome);
        aparelho.put("potencia", device.potencia);
        aparelho.put("horasUso", device.horasUso);
        aparelho.put("diasMes", device.diasMes);

        firestore.collection("aparelhos")
                .add(aparelho);

        Toast.makeText(
                this,
                "Aparelho salvo com sucesso!",
                Toast.LENGTH_SHORT
        ).show();

        carregarAparelhos();

        limparCampos();
    }

    private void limparCampos() {

        edtNome.setText("");
        edtPotencia.setText("");
        edtHoras.setText("");
        edtDias.setText("");
        edtTarifa.setText("");
    }

    private void carregarAparelhos() {

        deviceList = database
                .deviceDao()
                .getAll();

        adapter = new DeviceAdapter(
                deviceList,
                database);

        recyclerDevices.setAdapter(adapter);

        double totalConsumo = 0;

        for (Device device : deviceList) {

            totalConsumo +=
                    EnergyCalculator.calcularConsumo(
                            device.potencia,
                            device.horasUso,
                            device.diasMes);
        }

        double tarifaMedia = 0.92;

        double valorTotal =
                totalConsumo * tarifaMedia;

        double previsao =
                valorTotal + (valorTotal * 0.08);

        txtTotal.setText(
                "Consumo Total: " +
                        String.format("%.2f", totalConsumo) +
                        " kWh" +

                        "\nValor Atual: R$ " +
                        String.format("%.2f", valorTotal) +

                        "\nPrevisão Próximo Mês: R$ " +
                        String.format("%.2f", previsao)
        );

        carregarGraficos();
    }

    private void carregarGraficos() {

        ArrayList<BarEntry> barEntries =
                new ArrayList<>();

        ArrayList<PieEntry> pieEntries =
                new ArrayList<>();

        int index = 0;

        for (Device device : deviceList) {

            double consumo =
                    EnergyCalculator.calcularConsumo(
                            device.potencia,
                            device.horasUso,
                            device.diasMes);

            barEntries.add(
                    new BarEntry(
                            index,
                            (float) consumo));

            pieEntries.add(
                    new PieEntry(
                            (float) consumo,
                            device.nome));

            index++;
        }

        // BAR CHART

        BarDataSet barDataSet =
                new BarDataSet(
                        barEntries,
                        "Consumo Mensal");

        barDataSet.setColors(
                ColorTemplate.MATERIAL_COLORS);

        BarData barData =
                new BarData(barDataSet);

        barChart.setData(barData);

        barChart.animateY(1500);

        barChart.invalidate();

        // PIE CHART

        PieDataSet pieDataSet =
                new PieDataSet(
                        pieEntries,
                        "Consumo");

        pieDataSet.setColors(
                ColorTemplate.COLORFUL_COLORS);

        PieData pieData =
                new PieData(pieDataSet);

        pieChart.setData(pieData);

        pieChart.animateY(1500);

        pieChart.invalidate();
    }
}