package com.ajfm.abcd_plantas.fragmentos;

import static com.ajfm.abcd_plantas.MainActivity.myViewPager2;
import static com.ajfm.abcd_plantas.SplashActivity.todasPlantas;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ajfm.abcd_plantas.ModeloVision;
import com.ajfm.abcd_plantas.R;
import com.ajfm.abcd_plantas.adaptadores.MiCritGeneral;
import com.ajfm.abcd_plantas.modelos.criterioGeneral;
import com.ajfm.abcd_plantas.modelos.familia_unificada;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class zz_2_clave_clasificar extends Fragment implements MiCritGeneral.OnItemClickListener {

    private TextView tV0, tV1, tV11, tV12, tV21, tV22, tV31, tV32;
    private List<criterioGeneral> allCriterios = new ArrayList<>();
    private List<criterioGeneral> critSelectos2 = new ArrayList<>();
    private List<Integer> fines = new ArrayList<>();
    
    private RecyclerView mRecyclerViewb;
    private MiCritGeneral mAdapterC;
    private Button btnStart, btnBack;

    private int nS = 0;
    private String tD = "", tF = "", tG = "", tE = "", tS = "";
    private ScrollView scr2, scr1;
    private ModeloVision viewModel;
    private int origen;
    private String consuStringIni = "";


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_zz_2_clave_clasificar, container, false);
        tV0 = v.findViewById(R.id.tV0);
        btnStart = v.findViewById(R.id.btnStart);
        btnBack = v.findViewById(R.id.btnBack);
        tV1 = v.findViewById(R.id.tV1);
        tV11 = v.findViewById(R.id.tV11);
        tV12 = v.findViewById(R.id.tV12);
        tV21 = v.findViewById(R.id.tV21);
        tV22 = v.findViewById(R.id.tV22);
        tV31 = v.findViewById(R.id.tV13);
        tV32 = v.findViewById(R.id.tV14);
        scr1 = v.findViewById(R.id.scrollview);
        scr2 = v.findViewById(R.id.scrollview1);
        mRecyclerViewb = v.findViewById(R.id.rV3);
        mRecyclerViewb.setHasFixedSize(true);
        mRecyclerViewb.setItemAnimator(new DefaultItemAnimator());
        return v;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);
        tV31.setVisibility(View.GONE);
        tV32.setVisibility(View.GONE);
        
        tV11.setClickable(true);
        tV11.setFocusable(true);
        tV21.setClickable(true);
        tV21.setFocusable(true);
        tV12.setClickable(true);
        tV12.setFocusable(true);
        tV22.setClickable(true);
        tV22.setFocusable(true);
        tV11.setOnClickListener(v -> {clickado1();});
        tV12.setOnClickListener(v -> {clickado1();});
        tV21.setOnClickListener(v -> {clickado3();});
        tV22.setOnClickListener(v -> {clickado3();});
        tV31.setOnClickListener(v -> { myViewPager2.setCurrentItem(2); });
        tV32.setOnClickListener(v -> { myViewPager2.setCurrentItem(2); });

        btnStart.setOnClickListener(v -> reinicioAtras());
        btnBack.setOnClickListener(v -> retroceso4());

        viewModel.getmuttextSelectD().observe(getViewLifecycleOwner(), val -> { tD = safeText(val, ""); });
        viewModel.getmuttextSelectF().observe(getViewLifecycleOwner(), val -> { tF = safeText(val, ""); });
        viewModel.getmuttextSelectG().observe(getViewLifecycleOwner(), val -> { tG = safeText(val, ""); });
        viewModel.getmuttextSelectE().observe(getViewLifecycleOwner(), val -> { tE = safeText(val, ""); });
        viewModel.getmuttextSelectS().observe(getViewLifecycleOwner(), val -> { tS = safeText(val, ""); });

        viewModel.getmutnumSelect().observe(getViewLifecycleOwner(), val -> { nS = val; });
        viewModel.getOrigen().observe(getViewLifecycleOwner(), val -> { origen = val != null ? val : 2; });

        viewModel.getTcritSelect2().observe(getViewLifecycleOwner(), val -> { if (val != null) critSelectos2 = new ArrayList<>(val); });
        viewModel.gettfines().observe(getViewLifecycleOwner(), val -> { if (val != null) fines = new ArrayList<>(val); });

        viewModel.getCriteriosCargados().observe(getViewLifecycleOwner(), criterios -> {
            if (criterios != null && !criterios.isEmpty()) {
                allCriterios = criterios;
                actualizarInterfazCriterios();
            } else if (criterios != null) {
                // CLASIFICACIÓN FINALIZADA
                StringBuilder sb = getStringBuilder();

                new AlertDialog.Builder(requireContext())
                        .setTitle("Resultado de la Clasificación")
                        .setMessage(sb.toString())
                        .setCancelable(false) // Obligamos a elegir una opción
                        .setPositiveButton("Nueva Clasificación", (dialog, which) -> {
                            reinicioAtras();
                        Log.d("fin","zz_2\nOnViewCreated\n" + sb.toString());
                        })
                        .setNegativeButton("Continuar (fichas, web, etc.)", (dialog, which) -> {
                            // Si quiere corregir, quitamos el último paso que no llevó a nada
                            if (!critSelectos2.isEmpty()) {
                                critSelectos2.remove(0);
                               // if (mAdapterC != null) mAdapterC.notifyItemRemoved(0);
                            }
                            if (!fines.isEmpty()) fines.remove(0);
                        })
                        .show();

                // El resultado final ya se guardó en el ViewModel dentro de seguirPoniendo5
                Log.d("fin", "zz_2: Diálogo de fin mostrado.");
            }
        });

        String resumen = "zz_2=================================" +
                "\nDivisión D: " + safeText(tD, "Desde cero") +
                "\nFamilia F: " + safeText(tF, "Sin familia seleccionada") +
                "\nGénero G: " + safeText(tG, "Sin género seleccionado") +
                "\nEspecie E: " + safeText(tE, "Sin especie seleccionada") +
                "\nSubespecie S: " + safeText(tS, "Sin subespecie seleccionada") +
                "\nnSel: " + nS +
                "\norigen: " + origen +
                "\nfines: " + fines.size() +
                "\ncriterios: " + allCriterios.size() +
                "\ncritSelectos2: " + critSelectos2.size() +
                "\nzz_2=================================";

        Log.d("fin", "zz_2\nOnViewCreated\nresumen=" + resumen);
        Log.d("fin", "zz_2\nOnViewCreated\ntD:" + tD + " tF:" + tF + " tG:" + tG + " tE:" + tE + " tS:" + tS +
                " nS:" + nS + " origen:" + origen +
                " fines:" + fines + " all Criterios." + allCriterios.size());
    }

    @NonNull
    private StringBuilder getStringBuilder() {
        StringBuilder cr = new StringBuilder();
        for (criterioGeneral crit : critSelectos2) {
            cr.append(crit.getCriterio()).append("\n");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Resultado final\n").append("División: ").append(tD).append("\n").
                append("Familia: ").append(tF).append("\n").append("Género: ").append(tG).append("\n").
                append("Especie: ").append(tE).append("\n").append("Subespecie: ").append(tS).append("\n").
                append("Criterios seguidos:").append("\n").append(cr).append("\n").
                append("Nueva clasificación: Sí").append("\n").append("Volver atrás: Atrás");
        return sb;
    }

    private String safeText(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value;
    }

    @Override
    public void onResume() {
        super.onResume();
        String tpollas = safeText(viewModel.getmuttextSelectD().getValue(), "");

        String resumen = "zz_2=================================" +
                "\nDivisión D: " + safeText(tD, "Desde cero") +
                "\nFamilia F: " + safeText(tF, "Sin familia seleccionada") +
                "\nGénero G: " + safeText(tG, "Sin género seleccionado") +
                "\nEspecie E: " + safeText(tE, "Sin especie seleccionada") +
                "\nSubespecie S: " + safeText(tS, "Sin subespecie seleccionada") +
                "\nnSel: " + nS +
                "\norigen: " + origen +
                "\nfines: " + fines.size() +
                "\ncriterios: " + allCriterios.size() +
                "\ncritSelectos2: " + critSelectos2.size() +
                "\ngetmuttextSelectD: " + tpollas +
                "\nzz_2=================================";

        Log.d("fin", "zz_2\nOnResume\nresumen=" + resumen);

        if (origen == 0 || critSelectos2.isEmpty()) {
            consuStringIni = recuperarCadenaAjustada(nS, tD, tF, tG);
        } else {
            actualizarInterfazCriterios();
        }
        viewModel.cargarCriteriosAsync(todasPlantas, consuStringIni, getContext());
    }

    @Override
    public void onPause() {
        super.onPause();
        viewModel.setOrigen(2);
        viewModel.setConsuIni(consuStringIni);
        viewModel.setTcritSelect2(critSelectos2);
        viewModel.settfines(fines);
    }

    private void actualizarInterfazCriterios() {
        mRecyclerViewb.setLayoutManager(new LinearLayoutManager(getContext()));
        mAdapterC = new MiCritGeneral(critSelectos2, this, zz_2_clave_clasificar.this);
        mRecyclerViewb.setAdapter(mAdapterC);
        mAdapterC.setOnItemClickListener((crit, position) ->
        { for (int x = 0; x <= position; x++) retroceso4(); });
        
        scr2.setVisibility(View.INVISIBLE);
        scr1.setVisibility(View.VISIBLE);
        
        if (!allCriterios.isEmpty()) {
            actualizartVs(0);
            String str = allCriterios.get(0).getGrupo() + ". " + allCriterios.get(0).getFamilia();
            tV0.setText(str);
        }
        btnBack.setEnabled(!critSelectos2.isEmpty());
        btnStart.setEnabled(!critSelectos2.isEmpty());
    }

    private void retroceso4() {
        if (critSelectos2.isEmpty()) return;
        criterioGeneral ultimo = critSelectos2.get(0);
        int tipo = fines.get(0);
        int inic = (tipo == -1) ? ultimo.getId() - 1 : ultimo.getId();
        critSelectos2.remove(0);
        fines.remove(0);
        consuStringIni = "Select * from AAAA_Clave_general_4 where (Id = " + inic + " or Id = " + (inic + 1) + ") order by Id ";
        viewModel.cargarCriteriosAsync(todasPlantas, consuStringIni, getContext());
    }

    private void clickado1() { seguirPoniendo5(0, 0); }
    private void clickado3() { seguirPoniendo5(1, -1); }

    private void seguirPoniendo5(int pos, int finis) {
        if (pos >= allCriterios.size()) return;
        criterioGeneral critActual = allCriterios.get(pos);
        comprobarFigLam(critActual.getFigura(), critActual.getLamina());
        
        String dest = critActual.getDestino();
        int nivelJerarquico = critActual.getId_Auto();
        try {
            int paso0 = Integer.parseInt(dest);
            consuStringIni = "Select * from AAAA_Clave_general_4 where Nivel=" + critActual.getNivel() + " AND Jerarquia=" + critActual.getJerarquia() + " AND Paso=" + paso0;
        } catch (NumberFormatException e) {
            // Es un nombre de planta/familia. Actualizamos ViewModel.
            actualizarViewModelSegunDestino(nivelJerarquico, dest);
            consuStringIni = "Select * from AAAA_Clave_general_4 where Observaciones like '%" + dest + "%' order by Id";
        }
        viewModel.cargarCriteriosAsync(todasPlantas, consuStringIni, getContext());
        critSelectos2.add(0, critActual);
        fines.add(0, finis);
    }

    private void actualizarViewModelSegunDestino(int nivelJerarquico, String dest) {
        if (nivelJerarquico <= 0) return;

        switch (nivelJerarquico) {
            case 1: // División
                viewModel.setmuttextSelectD(dest);
                // Limpiamos todo lo inferior
                viewModel.setmuttextSelectF("");
                viewModel.setmuttextSelectG("");
                viewModel.setmuttextSelectE("");
                viewModel.setmuttextSelectS("");
                break;
            case 2: // Familia
                viewModel.setmuttextSelectF(dest);
                viewModel.setmuttextSelectG("");
                viewModel.setmuttextSelectE("");
                viewModel.setmuttextSelectS("");
                break;
            case 3: // Género
                viewModel.setmuttextSelectG(dest);
                viewModel.setmuttextSelectE("");
                viewModel.setmuttextSelectS("");
                break;
            case 4: // Especie
                viewModel.setmuttextSelectE(dest);
                viewModel.setmuttextSelectS("");
                break;
            case 5: // Subespecie
            case 6: // Variedad
                viewModel.setmuttextSelectS(dest);
                break;
            default: break;
        }
    }

    private void comprobarFigLam(String fig, String lam) {
        tV31.setVisibility(View.GONE);
        tV32.setVisibility(View.GONE);
        if (fig != null && fig.contains("fig")) {
            tV31.setVisibility(View.VISIBLE);
            tV31.setText(requireContext().getString(R.string.verfig));
            ripFigAsync(fig);
        }
        if (lam != null && lam.contains("lám")) {
            tV32.setVisibility(View.VISIBLE);
            tV32.setText(requireContext().getString(R.string.verlam));
            ripLamAsync(lam);
        }
    }

    private void ripFigAsync(String text) {
        String nu = obtenerPrimerNumero(text);
        if (nu == null) return;
        int num = Integer.parseInt(nu);
        viewModel.getFigurasAsync(todasPlantas, "select * from Figuras where NumFig = " + num, list -> {
            if (!list.isEmpty()) {
                viewModel.setPieFig(list.get(0).getTitulo());
                viewModel.setresIdFig(getResources().getIdentifier("fig_" + list.get(0).getNumFig(), "drawable", getActivity().getPackageName()));
            }
        });
    }

    private void ripLamAsync(String text) {
        String nu = obtenerPrimerNumero(text);
        if (nu == null) return;
        int num = Integer.parseInt(nu);
        viewModel.getLaminasAsync(todasPlantas, "select * from Laminas2 where NumLam = " + num, list -> {
            if (!list.isEmpty()) {
                viewModel.setPieFig(list.get(0).getTitulo());
                viewModel.setresIdFig(getResources().getIdentifier("lam_" + list.get(0).getNumFichero(), "drawable", getActivity().getPackageName()));
            }
        });
    }

    public String obtenerPrimerNumero(String texto) {
        if (texto == null) return null;
        Pattern p = Pattern.compile("\\d+");
        Matcher m = p.matcher(texto);
        return m.find() ? m.group() : null;
    }

    private void actualizartVs(int idx) {
        if (idx + 1 >= allCriterios.size()) return;
        criterioGeneral c1 = allCriterios.get(idx);
        criterioGeneral c2 = allCriterios.get(idx + 1);
        tV11.setText(c1.getCriterio());
        tV12.setText(c1.getDestino());
        tV11.setTag(idx);
        tV21.setText(c2.getCriterio());
        tV22.setText(c2.getDestino());
        tV21.setTag(idx + 1);
    }

    private String recuperarCadenaAjustada(int n, String d, String f, String g) {
        if (n == 0) return "select * from AAAA_Clave_general_4 where jerarquia < 0 order by Id";
        // Si hay un género seleccionado (bit 32), empezamos por el género
        if ((n & 32) != 0 && g != null && !g.isEmpty()) {
            return "select * from AAAA_Clave_general_4 where Observaciones like '%" + g + "%' order by Id";
        }
        // Si hay una familia seleccionada (bit 16), empezamos por la familia
        if ((n & 16) != 0 && f != null && !f.isEmpty()) {
            return "select * from AAAA_Clave_general_4 where Observaciones like '%" + f + "%' order by Id";
        }
        if ((((n & 2) != 0) || ((n & 4) != 0) || ((n & 8) != 0)) && d != null && !d.isEmpty()){
            return "select * from AAAA_Clave_general_4 where Grupo like '%" + d + "%' order by Id";
        }
        // Caso por defecto (Divisiones o General)
        return "select * from AAAA_Clave_general_4 where jerarquia < 0 order by Id";
    }

    private void reinicioAtras() {
        critSelectos2.clear();
        fines.clear();
        myViewPager2.setCurrentItem(0);
    }

    @Override public void OnItemClick(criterioGeneral crit, int position) {}
}
