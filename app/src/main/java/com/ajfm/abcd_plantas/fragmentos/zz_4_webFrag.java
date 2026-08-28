package com.ajfm.abcd_plantas.fragmentos;

import static com.ajfm.abcd_plantas.SplashActivity.nombGeneroGlobal;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ajfm.abcd_plantas.ModeloVision;
import com.ajfm.abcd_plantas.R;
import com.ajfm.abcd_plantas.modelos.planta;

import java.net.URLEncoder;

public class zz_4_webFrag extends Fragment {

    private TextView tV4, tWeb;
    private LinearLayoutCompat ll04;
    private WebView webView;
    private ModeloVision viewModel;

    public zz_4_webFrag() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_zz_4_web, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ll04 = view.findViewById(R.id.ll04);
        ll04.setVisibility(View.VISIBLE);
        tV4 = view.findViewById(R.id.tV4);
        tWeb = view.findViewById(R.id.tWeb);
        webView = view.findViewById(R.id.web);

        webView.setBackgroundColor(Color.WHITE);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }
        });

        // OBSERVADORES: Se activan en cuanto el dato cambia en el ViewModel
        
        // 1. Si cambia la planta objeto (desde Fichas)
        viewModel.getPlantaSeleccionada().observe(getViewLifecycleOwner(), p -> {
            if (p != null) {
                Log.d("fin", "zz_4: Observer Planta -> " + p.getmNombreCientifico());
                abrirWeb(p.getmNombreCientifico());
            }
        });

        // 2. Si cambia el Género o Especie (desde Clasificación o Inicio)
        viewModel.getmuttextSelectG().observe(getViewLifecycleOwner(), s -> dispararCargaDesdeVM());
        viewModel.getmuttextSelectE().observe(getViewLifecycleOwner(), s -> dispararCargaDesdeVM());
    }

    private void dispararCargaDesdeVM() {
        // Solo disparamos si no hay una planta objeto seleccionada (que tiene prioridad)
        if (viewModel.getPlantaSeleccionada().getValue() == null) {
            String nombre = construirNombreDesdeVM();
            if (!nombre.isEmpty() && !nombre.contains("vacio") && !nombre.equals("<->")) {
                Log.d("fin", "zz_4: Observer Texto -> " + nombre);
                abrirWeb(nombre);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d("fin", "zz_4: onResume disparado");
        
        // Carga inicial al entrar si no hay nada cargado
        String nombreActual = (viewModel.getPlantaSeleccionada().getValue() != null) 
                ? viewModel.getPlantaSeleccionada().getValue().getmNombreCientifico() 
                : construirNombreDesdeVM();

        if (!nombreActual.isEmpty() && !nombreActual.contains("vacio")) {
            abrirWeb(nombreActual);
        }
    }

    private String construirNombreDesdeVM() {
        String gRaw = viewModel.getmuttextSelectG().getValue();
        String eRaw = viewModel.getmuttextSelectE().getValue();
        String sRaw = viewModel.getmuttextSelectS().getValue();

        String genero = "";
        if (gRaw != null && gRaw.contains(".")) {
            String trasPunto = gRaw.substring(gRaw.indexOf(".") + 1).trim();
            String[] partes = trasPunto.split("\\s+");
            if (partes.length > 0) genero = partes[0];
        } else if (gRaw != null && !gRaw.isEmpty()) {
            genero = gRaw;
        }

        String especie = "";
        if (eRaw != null && eRaw.contains(".")) {
            String trasPunto = eRaw.substring(eRaw.indexOf(".") + 1).trim();
            String[] partes = trasPunto.split("\\s+");
            if (partes.length >= 2 && partes[0].endsWith(".")) especie = partes[1];
            else if (partes.length > 0) especie = partes[0];
        } else if (eRaw != null && !eRaw.isEmpty()) {
            especie = eRaw;
        }

       /* String sub = "";
        if (sRaw != null && sRaw.contains(".")) {
            String trasPunto = sRaw.substring(sRaw.indexOf(".") + 1).trim();
            String[] partes = trasPunto.split("\\s+");
            if (partes.length > 0) sub = partes[partes.length - 1];
        }*/

        StringBuilder sb = new StringBuilder();
        if (!genero.isEmpty()) sb.append(genero);
        if (!especie.isEmpty()) sb.append(" ").append(especie);
        //if (!sub.isEmpty()) sb.append(" ").append(sub);

        return sb.toString().trim();
    }

    private void abrirWeb(String nombre) {
        Log.d("fin", "zz_4: abrirWeb() entrando para: " + nombre);
        if (getActivity() == null) return;
        
        getActivity().runOnUiThread(() -> tWeb.setText(nombre));

        new Thread(() -> {
            Log.d("fin", "zz_4: Hilo de red INICIADO para " + nombre);
            try {
                String nombreEncoded = URLEncoder.encode(nombre.trim(), "UTF-8");
                String urlAPI = "https://api.gbif.org/v1/species/match?name=" + nombreEncoded;
                
                java.net.URL url = new java.net.URL(urlAPI);
                java.util.Scanner sc = new java.util.Scanner(url.openStream());
                StringBuilder sb = new StringBuilder();
                while(sc.hasNext()) sb.append(sc.next());
                String response = sb.toString();

                java.util.regex.Pattern pAcc = java.util.regex.Pattern.compile("\"acceptedUsageKey\":(\\d+)");
                java.util.regex.Matcher mAcc = pAcc.matcher(response);
                
                String id = null;
                if (mAcc.find()) id = mAcc.group(1);
                else {
                    java.util.regex.Pattern pUsg = java.util.regex.Pattern.compile("\"usageKey\":(\\d+)");
                    java.util.regex.Matcher mUsg = pUsg.matcher(response);
                    if (mUsg.find()) id = mUsg.group(1);
                }

                final String finalUrl = (id != null) ? "https://www.gbif.org/species/" + id : "https://es.wikipedia.org/wiki/" + nombre.trim().replace(" ", "_");
                
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Log.d("fin", "zz_4: Cargando URL final: " + finalUrl);
                        webView.loadUrl(finalUrl);
                    });
                }
            } catch (Exception e) {
                Log.e("fin", "zz_4: Error en hilo: " + e.getMessage());
                String wiki = "https://es.wikipedia.org/wiki/" + nombre.trim().replace(" ", "_");
                if (isAdded() && getActivity() != null) getActivity().runOnUiThread(() -> webView.loadUrl(wiki));
            }
        }).start();
    }
}
