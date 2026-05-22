package com.gustavo.controle_energy.services;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class GeminiService {

    // SUA API KEY
    private static final String API_KEY =
            "AIzaSyDC7eHImzTdMavXDRuSkCUWvn9XxPASFRY";

    // URL CORRETA
    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key="
                    + API_KEY;

    public interface GeminiCallback {
        void onResponse(String resposta);
        void onError(String erro);
    }

    public static void analisarConsumo(
            String prompt,
            GeminiCallback callback
    ) {

        new Thread(() -> {

            try {

                URL url = new URL(API_URL);

                HttpURLConnection conn =
                        (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");

                conn.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                conn.setDoOutput(true);

                // JSON
                JSONObject body = new JSONObject();

                JSONArray contents = new JSONArray();

                JSONObject item = new JSONObject();

                JSONArray parts = new JSONArray();

                JSONObject text = new JSONObject();

                text.put("text", prompt);

                parts.put(text);

                item.put("parts", parts);

                contents.put(item);

                body.put("contents", contents);

                // ENVIAR
                OutputStream os = conn.getOutputStream();

                os.write(
                        body.toString().getBytes("utf-8")
                );

                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();

                BufferedReader reader;

                if (responseCode == 200) {

                    reader = new BufferedReader(
                            new InputStreamReader(
                                    conn.getInputStream()
                            )
                    );

                } else {

                    reader = new BufferedReader(
                            new InputStreamReader(
                                    conn.getErrorStream()
                            )
                    );
                }

                StringBuilder response =
                        new StringBuilder();

                String line;

                while ((line = reader.readLine()) != null) {

                    response.append(line);
                }

                reader.close();

                if (responseCode != 200) {

                    callback.onError(
                            "HTTP "
                                    + responseCode
                                    + "\n"
                                    + response.toString()
                    );

                    return;
                }

                JSONObject json =
                        new JSONObject(response.toString());

                String respostaIA =
                        json.getJSONArray("candidates")
                                .getJSONObject(0)
                                .getJSONObject("content")
                                .getJSONArray("parts")
                                .getJSONObject(0)
                                .getString("text");

                callback.onResponse(respostaIA);

            } catch (Exception e) {

                callback.onError(
                        e.getMessage()
                );
            }

        }).start();
    }
}