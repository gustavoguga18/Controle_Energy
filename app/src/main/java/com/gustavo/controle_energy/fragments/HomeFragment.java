package com.gustavo.controle_energy.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.gustavo.controle_energy.R;
import com.gustavo.controle_energy.database.AppDatabase;
import com.gustavo.controle_energy.models.Device;
import com.gustavo.controle_energy.services.GeminiService;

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
    private TextView txtIA;

    private AppDatabase db;

    private double valorMensal = 0;
    private double consumoMensal = 0;

    public HomeFragment() {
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

        // TEXTOS
        txtResultado = view.findViewById(R.id.txtResultado);
        txtIA = view.findViewById(R.id.txtIA);

        // CALCULAR
        btnCalcular.setOnClickListener(v -> calcular());

        // SALVAR
        btnSalvar.setOnClickListener(v -> salvar());

        // INFO
        btnInfo.setOnClickListener(v -> mostrarInfo());

        return view;
    }

    // =========================
    // CALCULAR
    // =========================
    private void calcular() {

        String nome =
                edtNome.getText().toString().trim();

        String potenciaStr =
                edtPotencia.getText().toString().trim();

        String horasStr =
                edtHoras.getText().toString().trim();

        String diasStr =
                edtDias.getText().toString().trim();

        String tarifaStr =
                edtTarifa.getText().toString().trim();

        if (
                TextUtils.isEmpty(nome) ||
                        TextUtils.isEmpty(potenciaStr) ||
                        TextUtils.isEmpty(horasStr) ||
                        TextUtils.isEmpty(diasStr) ||
                        TextUtils.isEmpty(tarifaStr)
        ) {

            Toast.makeText(
                    requireContext(),
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            double potencia =
                    Double.parseDouble(potenciaStr);

            double horas =
                    Double.parseDouble(horasStr);

            double dias =
                    Double.parseDouble(diasStr);

            double tarifa =
                    Double.parseDouble(tarifaStr);

            // CONSUMO
            consumoMensal =
                    (potencia * horas * dias) / 1000;

            // VALOR
            valorMensal =
                    consumoMensal * tarifa;

            txtResultado.setText(
                    String.format(
                            Locale.getDefault(),
                            "Consumo mensal: %.2f kWh\nCusto mensal: R$ %.2f",
                            consumoMensal,
                            valorMensal
                    )
            );

            // IA
            analisarIAReal(
                    nome,
                    potencia,
                    horas,
                    consumoMensal,
                    valorMensal
            );

        } catch (Exception e) {

            Toast.makeText(
                    requireContext(),
                    "Valores inválidos",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // =========================
    // IA GEMINI
    // =========================
    private void analisarIAReal(
            String nome,
            double potencia,
            double horas,
            double consumo,
            double valor
    ) {

        txtIA.setText("🤖 IA analisando consumo...");

        String prompt =
                "Você é um especialista em consumo de energia elétrica. "
                        + "Analise os seguintes dados e responda de forma curta, moderna e útil.\n\n"

                        + "Equipamento: " + nome + "\n"
                        + "Potência: " + potencia + "W\n"
                        + "Horas por dia: " + horas + "\n"
                        + "Consumo mensal: " + consumo + " kWh\n"
                        + "Custo mensal: R$ " + valor + "\n\n"

                        + "Dê dicas de economia e diga se o consumo está alto.";

        GeminiService geminiService =
                new GeminiService();

        geminiService.analisarConsumo(

                prompt,

                new GeminiService.GeminiCallback() {

                    @Override
                    public void onResponse(String resposta) {

                        if (getActivity() == null) return;

                        requireActivity().runOnUiThread(() ->
                                txtIA.setText(resposta)
                        );
                    }

                    @Override
                    public void onError(String erro) {

                        if (getActivity() == null) return;

                        requireActivity().runOnUiThread(() ->
                                txtIA.setText(
                                        "Erro IA: " + erro
                                )
                        );
                    }
                }
        );
    }

    // =========================
    // SALVAR
    // =========================
    private void salvar() {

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

            Device device = new Device();

            device.nome = nome;
            device.potencia = potencia;
            device.horasDia = horas;
            device.diasMes = dias;
            device.tarifa = tarifa;
            device.valorMensal = valorMensal;

            // ROOM DATABASE
            db.deviceDao().insert(device);

            Toast.makeText(
                    requireContext(),
                    "Equipamento salvo",
                    Toast.LENGTH_SHORT
            ).show();

            limparCampos();

        } catch (Exception e) {

            Toast.makeText(
                    requireContext(),
                    "Erro ao salvar",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // =========================
    // INFO
    // =========================
    private void mostrarInfo() {

        new AlertDialog.Builder(requireContext())

                .setTitle("⚡ Como funciona")

                .setMessage(
                        "O app calcula consumo elétrico baseado em:\n\n"

                                + "Consumo = "
                                + "(Potência × Horas × Dias) ÷ 1000\n\n"

                                + "Valor = Consumo × Tarifa\n\n"

                                + "A IA analisa o consumo e gera "
                                + "dicas inteligentes de economia."
                )

                .setPositiveButton(
                        "OK",
                        null
                )

                .show();
    }

    // =========================
    // LIMPAR
    // =========================
    private void limparCampos() {

        edtNome.setText("");
        edtPotencia.setText("");
        edtHoras.setText("");
        edtDias.setText("");
        edtTarifa.setText("");

        txtResultado.setText("");
    }
}