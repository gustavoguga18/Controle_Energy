package com.gustavo.controle_energy;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.gustavo.controle_energy.adapters.DeviceAdapter;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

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

    private CircleImageView imgPerfil;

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

        // FOTO PERFIL
        imgPerfil = findViewById(R.id.imgPerfil);

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null && user.getPhotoUrl() != null) {

            Glide.with(this)
                    .load(user.getPhotoUrl())
                    .into(imgPerfil);
        }

        // MENU PERFIL
        imgPerfil.setOnClickListener(v -> {

            PopupMenu popupMenu =
                    new PopupMenu(
                            MainActivity.this,
                            imgPerfil
                    );

            popupMenu.getMenu().add("Perfil");
            popupMenu.getMenu().add("Sair");

            popupMenu.setOnMenuItemClickListener(item -> {

                // PERFIL
                if (item.getTitle().equals("Perfil")) {

                    Toast.makeText(
                            this,
                            "Conta conectada",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                // SAIR
                if (item.getTitle().equals("Sair")) {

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
                }

                return true;
            });

            popupMenu.show();
        });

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

        configurarGraficos();

        // RECYCLER
        recyclerHistory = findViewById(R.id.recyclerHistory);

        recyclerHistory.setLayoutManager(
                new LinearLayoutManager(this)
        );

        listaDevices = new ArrayList<>();

        adapter = new DeviceAdapter(
                listaDevices,
                this,
                () -> {

                    atualizarTotal();

                    atualizarGraficos();
                }
        );

        recyclerHistory.setAdapter(adapter);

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

    // CONFIG GRÁFICOS
    private void configurarGraficos() {

        barChart.getDescription().setEnabled(false);
        barChart.animateY(1500);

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

    // HISTÓRICO
    private void carregarHistorico() {

        listaDevices.clear();

        listaDevices.addAll(
                db.deviceDao().listar()
        );

        adapter.notifyDataSetChanged();

        atualizarTotal();

        atualizarGraficos();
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

            barEntries.add(
                    new BarEntry(
                            i,
                            (float) d.valorMensal
                    )
            );

            pieEntries.add(
                    new PieEntry(
                            (float) d.valorMensal,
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

    // LIMPAR
    private void limparCampos() {

        edtNome.setText("");
        edtPotencia.setText("");
        edtHoras.setText("");
        edtDias.setText("");
        edtTarifa.setText("");
    }
}