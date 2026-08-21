package com.ajfm.abcd_plantas.fragmentos;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.ajfm.abcd_plantas.MainActivity.myViewPager2;
import static com.ajfm.abcd_plantas.SplashActivity.divisiones;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ajfm.abcd_plantas.ModeloVision;
import com.ajfm.abcd_plantas.PlantasRepository;
import com.ajfm.abcd_plantas.R;
import com.ajfm.abcd_plantas.modelos.IdsGenero;
import com.ajfm.abcd_plantas.modelos.familia_unificada;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class zz_0_Inicio_clasificar extends Fragment {
    private String textSelectD = "";
    private String textSelectF = "";
    private String textSelectG = "";
    private String textSelectFinal = "";

    private RadioGroup rgMainMode, rGroup;
    private RadioButton rbFam, rbGen, rB1, rB2, rB3;
    private CheckBox chkD;
    private Button btn7, btn2;
    private Spinner spn6, spn7;
    private LinearLayout llH2, llH3;
    private EditText etFam;

    private List<String> listFamilies = new ArrayList<>();
    private List<String> listGenres = new ArrayList<>();
    private ArrayAdapter<String> adapterFam;
    private ArrayAdapter<String> adapterGen;

    private ModeloVision viewModel;

    public zz_0_Inicio_clasificar() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_zz_0__inicio_clasificar, container, false);

        rgMainMode = view.findViewById(R.id.rgMainMode);
        rbFam = view.findViewById(R.id.rbFam);
        rbGen = view.findViewById(R.id.rbGen);
        
        rGroup = view.findViewById(R.id.rGroup);
        rB1 = view.findViewById(R.id.rB1);
        rB2 = view.findViewById(R.id.rB2);
        rB3 = view.findViewById(R.id.rB3);
        
        chkD = view.findViewById(R.id.chkD);
        btn2 = view.findViewById(R.id.btn2);
        btn7 = view.findViewById(R.id.btn7);

        llH2 = view.findViewById(R.id.llH2);
        llH3 = view.findViewById(R.id.llH3);
        etFam = view.findViewById(R.id.etFam);
        spn6 = view.findViewById(R.id.spin0);
        spn7 = view.findViewById(R.id.spin1);

        setupListeners();
        setupObservers();

        return view;
    }

    private void setupListeners() {
        chkD.setOnCheckedChangeListener((buttonView, isChecked) -> {
            rGroup.setVisibility(isChecked ? VISIBLE : GONE);
            if (!isChecked) {
                rB1.setChecked(false); rB2.setChecked(false); rB3.setChecked(false);
                textSelectD = "";
                refreshData();
            }
        });

        rgMainMode.setOnCheckedChangeListener((group, checkedId) -> {
            limpiarListas();
            llH2.setVisibility(VISIBLE);
            if (checkedId == R.id.rbFam) {
                etFam.setHint("Escriba para filtrar Familias");
                llH3.setVisibility(GONE);
            } else if (checkedId == R.id.rbGen) {
                etFam.setHint("Escriba para filtrar Géneros");
                llH3.setVisibility(GONE);
            }
            refreshData();
        });

        rB1.setOnCheckedChangeListener((bv, isChecked) -> { if(isChecked) { textSelectD = divisiones[1]; refreshData(); } });
        rB2.setOnCheckedChangeListener((bv, isChecked) -> { if(isChecked) { textSelectD = divisiones[2]; refreshData(); } });
        rB3.setOnCheckedChangeListener((bv, isChecked) -> { if(isChecked) { textSelectD = divisiones[3]; refreshData(); } });

        spn6.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = (String) spn6.getItemAtPosition(position);
                if (rbFam.isChecked()) {
                    textSelectF = selected;
                    textSelectG = "";
                    viewModel.obtenerGenerosPorFamiliaAsync(textSelectF);
                } else {
                    textSelectG = selected;
                    familia_unificada fu = encontrarFUDeGenero(selected);
                    if (fu != null) {
                        textSelectF = fu.getFamili1();
                        if (textSelectD.isEmpty()) textSelectD = fu.getClava_estado();
                    }
                }
                btn7.setVisibility(VISIBLE);
                hideKeyboard();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spn7.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) textSelectG = "";
                else textSelectG = (String) spn7.getItemAtPosition(position);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { textSelectG = ""; }
        });

        etFam.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterList(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        btn2.setOnClickListener(v -> limpiarTodo());
        
        btn7.setOnClickListener(v -> {
            int nSel = calcularNumSelect();
            String resumen = "D: " + (textSelectD.isEmpty() ? "Todas" : textSelectD) + "\nF: " + textSelectF;
            if (!textSelectG.isEmpty()) resumen += "\nG: " + textSelectG;
            textSelectD="unico";
            textSelectF="unico2";
            textSelectG="unico3";
            nSel=14;

            viewModel.setmuttextSelectD(Objects.requireNonNullElse(textSelectD, "vacío"));
            viewModel.setmuttextSelectF(Objects.requireNonNullElse(textSelectF,"vacío2"));
            viewModel.setmuttextSelectG(Objects.requireNonNullElse(textSelectG,"vacío3"));
            viewModel.setmutnumSelect(Objects.requireNonNullElse(nSel,0));

            Log.d("VM_DBG", "zz_0 set D=" + textSelectD + " F=" + textSelectF + " G=" + textSelectG + " n=" + nSel + " vm=" + System.identityHashCode(viewModel));
            new AlertDialog.Builder(getContext())
                .setTitle("Iniciar Clasificación")
                .setMessage("¿Desea empezar con:\n" + resumen + "?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    myViewPager2.setCurrentItem(1);
                })
                .setNegativeButton("No", null).show();
        });
    }

    private void setupObservers() {
        viewModel.getOpcionesFiltradas().observe(getViewLifecycleOwner(), opciones -> {
            if (opciones != null) {
                listFamilies = sortAlphabeticallyIgnoringNumber(opciones);
                adapterFam = new ArrayAdapter<>(requireContext(), R.layout.unspinner, listFamilies);
                adapterFam.setDropDownViewResource(R.layout.unspinner4);
                spn6.setAdapter(adapterFam);
                Log.d("ui", "spn6 cargado con " + listFamilies.size() + " items");
            }
        });

        viewModel.getGenerosFiltrados().observe(getViewLifecycleOwner(), generos -> {
            if (generos != null) {
                listGenres = sortAlphabeticallyIgnoringNumber(generos);
                listGenres.add(0, "--- Sin género seleccionado ---");
                adapterGen = new ArrayAdapter<>(requireContext(), R.layout.unspinner, listGenres);
                adapterGen.setDropDownViewResource(R.layout.unspinner3);
                spn7.setAdapter(adapterGen);
                llH3.setVisibility(VISIBLE);
            }
        });
    }

    private void refreshData() {
        int t = 0;
        if (rbFam.isChecked()) t = 16;
        if (rbGen.isChecked()) t = 32;
        if (!textSelectD.isEmpty()) {
            if (textSelectD.equals(divisiones[1])) t += 2;
            if (textSelectD.equals(divisiones[2])) t += 4;
            if (textSelectD.equals(divisiones[3])) t += 8;
        }
        viewModel.obtenerOpcionesAsync(t, textSelectD);
    }

    private void filterList(String query) {
        List<String> filtered = new ArrayList<>();
        for (String s : listFamilies) {
            if (extractText(s).toLowerCase().contains(query.toLowerCase())) filtered.add(s);
        }
        adapterFam = new ArrayAdapter<>(requireContext(), R.layout.unspinner, filtered);
        spn6.setAdapter(adapterFam);
    }

    private int calcularNumSelect() {
        int n = 0;
        if (chkD.isChecked()) n += 1;
        if (rbFam.isChecked()) n += 16;
        if (rbGen.isChecked()) n += 32;
        if (!textSelectG.isEmpty()) n |= 32;
        if (textSelectD.equals(divisiones[1])) n += 2;
        if (textSelectD.equals(divisiones[2])) n += 4;
        if (textSelectD.equals(divisiones[3])) n += 8;
        return n;
    }

    private void limpiarListas() {
        listFamilies.clear(); listGenres.clear();
        textSelectF = ""; textSelectG = "";
        if (adapterFam != null) adapterFam.notifyDataSetChanged();
        if (adapterGen != null) adapterGen.notifyDataSetChanged();
    }

    private void limpiarTodo() {
        chkD.setChecked(false); rgMainMode.clearCheck();
        rB1.setChecked(false); rB2.setChecked(false); rB3.setChecked(false);
        llH2.setVisibility(GONE); llH3.setVisibility(GONE);
        //btn7.setVisibility(GONE);
        textSelectD = ""; textSelectF = ""; textSelectG = "";
        etFam.setText("");
    }

    private familia_unificada encontrarFUDeGenero(String name) {
        for (IdsGenero g : PlantasRepository.getInstance().allGenerosUnic) {
            if (g.getNombreGenero().equalsIgnoreCase(name)) {
                for (familia_unificada fu : PlantasRepository.getInstance().allFamUnificadas) {
                    if (fu.getFamili1().equalsIgnoreCase(g.getNombreFamilia())) return fu;
                }
            }
        }
        return null;
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        View f = requireActivity().getCurrentFocus();
        if (f != null) imm.hideSoftInputFromWindow(f.getWindowToken(), 0);
    }

    public static List<String> sortAlphabeticallyIgnoringNumber(List<String> items) {
        List<String> s = new ArrayList<>(items);
        s.sort((i1, i2) -> extractText(i1).compareToIgnoreCase(extractText(i2)));
        return s;
    }

    public static String extractText(String item) {
        if (item == null || item.isEmpty()) return "";
        int i = 0;
        while (i < item.length() && !Character.isLetter(item.charAt(i))) i++;
        return i < item.length() ? item.substring(i).trim() : item.trim();
    }
}
