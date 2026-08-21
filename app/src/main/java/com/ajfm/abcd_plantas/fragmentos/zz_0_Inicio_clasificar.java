package com.ajfm.abcd_plantas.fragmentos;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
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

    private RadioGroup  rbGroup;
    private RadioButton rbDiv, rbFam, rbGen;
     private Button btn7;
    private Spinner spnDiv, spnFam, spnGen;
    private LinearLayout llH1, llH2, llH3;
    private EditText etDiv, etFam, etGen;

    private List<String> listFamilies = new ArrayList<>();
    private List<String> listGenres = new ArrayList<>();
    private ArrayAdapter<String> adapterDiv;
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

        rbGroup = view.findViewById(R.id.rbGroup);
        rbDiv = view.findViewById(R.id.rbDiv);
        rbFam = view.findViewById(R.id.rbFam);
        rbGen = view.findViewById(R.id.rbGen);

        btn7 = view.findViewById(R.id.btn7);

        llH1 = view.findViewById(R.id.llH1);
        llH2 = view.findViewById(R.id.llH2);
        llH3 = view.findViewById(R.id.llH3);

        etDiv = view.findViewById(R.id.etDiv);
        etFam = view.findViewById(R.id.etFam);
        etGen = view.findViewById(R.id.etGen);

        spnDiv = view.findViewById(R.id.spinDiv);
        spnFam = view.findViewById(R.id.spinFam);
        spnGen = view.findViewById(R.id.spinGen);

        rbGroup.setVisibility(VISIBLE);

        setupListeners();
        setupObservers();

        return view;
    }

    private void setupListeners() {
        rbGroup.setOnCheckedChangeListener((group, checkedId) -> {
            limpiarListas();
            if (checkedId == R.id.rbDiv) {
                etDiv.setHint("Elige una División");
                llH1.setVisibility(VISIBLE);//DIV
                llH2.setVisibility(GONE);//FAM
                llH3.setVisibility(GONE);//GEN
            } else if (checkedId == R.id.rbFam) {
                etFam.setHint("Escriba para filtrar Familias");
                llH1.setVisibility(GONE);//DIV
                llH2.setVisibility(VISIBLE);//FAM
                llH3.setVisibility(GONE);//GEN
            } else if (checkedId == R.id.rbGen) {
                etGen.setHint("Escriba para filtrar Géneros");
                llH1.setVisibility(GONE);//DIV
                llH2.setVisibility(GONE);//FAM
                llH3.setVisibility(VISIBLE);//GEN
                }
            refreshData();
        });
        spnDiv.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) textSelectD = "";
                else {
                    textSelectD = (String) spnDiv.getItemAtPosition(position);
                }
                if (rbDiv.isChecked()) {
                    textSelectF = "";
                    textSelectG = "";
                }
                refreshData();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                textSelectD = "";
            }
        });
        spnFam.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = (String) spnFam.getItemAtPosition(position);
                if (rbFam.isChecked()) {
                    textSelectF = selected;
                    textSelectG = "";
                    viewModel.obtenerGenerosPorFamiliaAsync(textSelectF);
                } /*else {
                    textSelectG = selected;
                    familia_unificada fu = encontrarFUDeGenero(selected);
                    if (fu != null) {
                        textSelectF = fu.getFamili1();
                        if (textSelectD.isEmpty()) textSelectD = fu.getClava_estado();
                    }
                }*/
                btn7.setVisibility(VISIBLE);
                hideKeyboard();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spnGen.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) textSelectG = "";
                else textSelectG = (String) spnGen.getItemAtPosition(position);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { textSelectG = ""; }
        });

        etDiv.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {filterList(s.toString());}
            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        etFam.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterList(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

       // btn2.setOnClickListener(v -> limpiarTodo());
        
        btn7.setOnClickListener(v -> {
            int nSel = calcularNumSelect();
            String resumen = "D: " + (textSelectD.isEmpty() ? "Todas" : textSelectD) + "\nF: " + textSelectF;
            if (!textSelectG.isEmpty()) resumen += "\nG: " + textSelectG;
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
        viewModel.getFamiliasFiltradas().observe(getViewLifecycleOwner(),opciones ->{
            List<String> divisiones0 = new ArrayList<>();
            if (opciones != null) {
                divisiones0 = sortAlphabeticallyIgnoringNumber(opciones);
                divisiones0.add(0, "--- Sin División seleccionada ---");
                adapterDiv = new ArrayAdapter<>(requireContext(), R.layout.unspinner, divisiones0);
                adapterDiv.setDropDownViewResource(R.layout.unspinner);
                spnDiv.setAdapter(adapterDiv);
                Log.d("spin", "spnDiv cargado con " + divisiones0.size() + " items");
            }
            });

        viewModel.getOpcionesFiltradas().observe(getViewLifecycleOwner(), opciones -> {
            if (opciones != null) {
                listFamilies = sortAlphabeticallyIgnoringNumber(opciones);
                listFamilies.add(0, "--- Sin Familia seleccionada ---");
                adapterFam = new ArrayAdapter<>(requireContext(), R.layout.unspinner, listFamilies);
                adapterFam.setDropDownViewResource(R.layout.unspinner4);
                spnFam.setAdapter(adapterFam);
                Log.d("spin", "spnFam cargado con " + listFamilies.size() + " items");
            }
        });

        viewModel.getGenerosFiltrados().observe(getViewLifecycleOwner(), generos -> {
            if (generos != null) {
                listGenres = sortAlphabeticallyIgnoringNumber(generos);
                listGenres.add(0, "--- Sin género seleccionado ---");
                adapterGen = new ArrayAdapter<>(requireContext(), R.layout.unspinner, listGenres);
                adapterGen.setDropDownViewResource(R.layout.unspinner3);
                spnGen.setAdapter(adapterGen);
                llH3.setVisibility(VISIBLE);
                Log.d("spin", "spnGen cargado con " + listGenres.size() + " items");

            }
        });
    }

    private void refreshData() {
        int t = 0;
        if (rbDiv.isChecked()) t = 1;
        if (rbFam.isChecked()) t = 16;
        if (rbGen.isChecked()) t = 32;
        viewModel.obtenerOpcionesAsync(t);
    }

    private void filterList(String query) {
        List<String> filtered = new ArrayList<>();
        for (String s : listFamilies) {
            if (extractText(s).toLowerCase().contains(query.toLowerCase())) filtered.add(s);
        }
        adapterFam = new ArrayAdapter<>(requireContext(), R.layout.unspinner, filtered);
        spnFam.setAdapter(adapterFam);
    }

    private int calcularNumSelect() {
        int n = 0;
        if (rbDiv.isChecked()) n += 1;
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
        textSelectD="";   textSelectF = ""; textSelectG = "";
        if (adapterFam != null) adapterFam.notifyDataSetChanged();
        if (adapterGen != null) adapterGen.notifyDataSetChanged();
    }

    private void limpiarTodo() {
        rbGroup.clearCheck();
        llH2.setVisibility(GONE); llH3.setVisibility(GONE);
        textSelectD = ""; textSelectF = ""; textSelectG = "";
        etDiv.setText("");
        etFam.setText("");
        etGen.setText("");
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

    private familia_unificada encontrarFUDe(String nombreDiv){
        for (familia_unificada f : PlantasRepository.getInstance().allFamUnificadas) {
            if (f.getClava_estado().equalsIgnoreCase(nombreDiv)){
                for (String d : divisiones){
                    if (d.equalsIgnoreCase(f.getClava_estado())) return f;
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
