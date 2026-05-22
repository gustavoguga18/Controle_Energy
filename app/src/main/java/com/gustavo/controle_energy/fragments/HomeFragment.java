package com.gustavo.controle_energy.fragments;

import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.gustavo.controle_energy.R;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;

import java.util.Locale;

public class HomeFragment extends Fragment {

    private EditText edtNome;
    private EditText edtPotencia;
    private EditText edtHoras;
    private EditText edtDias;
    private EditText edtTarifa;

    private Button btnCalcular;
    private Button btnSalvar;
    private Button btnInfo;

    private TextView txtResultado;

    private AppDatabase db;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {

        View view = inflater.inflate(
                R.layout.fragment_home,
                container,
                false
        );

        // DATABASE
        db = AppDatabase.getDatabase(requireContext());

        // CAMPOS
        edtNome = view.findViewById(R.id.edtNome);
        edtPotencia = view.findViewById(R.id.edtPotencia);
        edtHoras = view.findViewById(R.id.edtHoras);
        edtDias = view.findViewById(R.id.edtDias);
        edtTarifa = view.findViewById(R.id.edtTarifa);

        // BOTÕES
        btnCalcular = view.findViewById(R.id.btnCalcular);
        btnSalvar = view.findViewById(R.id.btnSalvar);
        btnInfo = view.findViewById(R.id.btnInfo);

        // RESULTADO
        txtResultado = view.findViewById(R.id.txtResultado);

        // BOTÃO INFO
        btnInfo.setOnClickListener(v -> {

            new AlertDialog.Builder(requireContext())

                    .setTitle("⚡ Como funciona o app")

                    .setMessage(

                            "O Energy Control calcula o consumo " +
                                    "mensal de energia dos seus equipamentos.\n\n" +

                                    "📌 Fórmula usada:\n\n" +

                                    "Consumo (kWh) =\n" +
                                    "(Potência × Horas × Dias) ÷ 1000\n\n" +

                                    "💰 Cálculo do custo:\n\n" +
                                    "Valor = Consumo × Tarifa da energia\n\n" +

                                    "📊 O dashboard mostra:\n" +
                                    "• gasto total\n" +
                                    "• histórico mensal\n" +
                                    "• gráficos de consumo\n\n" +

                                    "💡 Objetivo:\n" +
                                    "ajudar você a economizar energia."
                    )

                    .setPositiveButton("Entendi", null)

                    .show();
        });

        // CALCULAR
        btnCalcular.setOnClickListener(v -> {
            calcularConsumo();
        });

        // SALVAR
        btnSalvar.setOnClickListener(v -> {
            salvarDevice();
        });

        return view;
    }

    // CALCULAR CONSUMO
    private void calcularConsumo(){

        try {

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

            txtResultado.setText(

                    String.format(
                            Locale.getDefault(),
                            "Consumo: %.2f kWh\nValor: R$ %.2f",
                            consumo,
                            valor
                    )
            );

        } catch (Exception e){

            Toast.makeText(
                    requireContext(),
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // SALVAR DEVICE
    private void salvarDevice(){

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
                    requireContext(),
                    "Equipamento salvo com sucesso",
                    Toast.LENGTH_SHORT
            ).show();

            limparCampos();

        } catch (Exception e){

            Toast.makeText(
                    requireContext(),
                    "Erro ao salvar equipamento",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // LIMPAR CAMPOS
    private void limparCampos(){

        edtNome.setText("");
        edtPotencia.setText("");
        edtHoras.setText("");
        edtDias.setText("");
        edtTarifa.setText("");

        txtResultado.setText("Resultado");
    }
}