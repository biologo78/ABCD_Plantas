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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ajfm.abcd_plantas.ModeloVision;
import com.ajfm.abcd_plantas.R;
import com.ajfm.abcd_plantas.modelos.criterioGeneral;
import com.ajfm.abcd_plantas.PlantasRepository;
import com.ajfm.abcd_plantas.modelos.IdsGenero;

import java.util.ArrayList;
import java.util.List;

public class zz_0_Inicio_clasificar extends Fragment {
    private String textSelectD = "";
    private String textSelectF = "";
    private String textSelectG = "";

    private RadioGroup rbGroup;
    private RadioButton rbDiv, rbFam, rbGen;
    private Button btn7;
    private Spinner spnDiv, spnFam, spnGen;
    private LinearLayout llH1, llH2, llH3;
    private EditText etDiv, etFam, etGen;

    private List<String> listFamilies = new ArrayList<>();
    private List<String> listGenres = new ArrayList<>();
    private ArrayAdapter<String> adapterDiv, adapterFam, adapterGen;

    private ModeloVision viewModel;

    public zz_0_Inicio_clasificar() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_zz_0__inicio_clasificar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Referencias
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

        setupDivisionSpinner();
        setupListeners();
        setupObservers();
    }

    @Override
    public void onResume() {
        super.onResume();
        syncUiFromViewModel();
    }

    private void setupDivisionSpinner() {
        List<String> divisionsList = new ArrayList<>();
        divisionsList.add("--- Sin División seleccionada ---");
        for (String division : divisiones) {
            if (division != null && !division.trim().isEmpty()) divisionsList.add(division);
        }
        adapterDiv = new ArrayAdapter<>(requireContext(), R.layout.unspinner, divisionsList);
        adapterDiv.setDropDownViewResource(R.layout.unspinner);
        spnDiv.setAdapter(adapterDiv);
    }

    private void setupListeners() {
        rbGroup.setOnCheckedChangeListener((group, checkedId) -> {
            textSelectD = ""; textSelectF = ""; textSelectG = "";
            if (checkedId == R.id.rbDiv) {
                updateSelectorVisibility(true, false, false);
                viewModel.obtenerOpcionesAsync(1, null);
            } else if (checkedId == R.id.rbFam) {
                updateSelectorVisibility(false, true, false);
                viewModel.obtenerOpcionesAsync(16, null);
            } else if (checkedId == R.id.rbGen) {
                updateSelectorVisibility(false, false, true);
                viewModel.obtenerOpcionesAsync(32, null);
            }
        });

        spnDiv.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                textSelectD = position == 0 ? "" : (String) spnDiv.getItemAtPosition(position);
                if (rbDiv.isChecked() && !textSelectD.isEmpty()) {
                    updateSelectorVisibility(true, true, false);
                    viewModel.obtenerOpcionesAsync(16, textSelectD);
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spnFam.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                textSelectF = position == 0 ? "" : (String) spnFam.getItemAtPosition(position);
                if ((rbDiv.isChecked() || rbFam.isChecked()) && !textSelectF.isEmpty()) {
                    updateSelectorVisibility(rbDiv.isChecked(), true, true);
                    viewModel.obtenerGenerosPorFamiliaAsync(textSelectF);
                }
                hideKeyboard();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spnGen.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                textSelectG = position == 0 ? "" : (String) spnGen.getItemAtPosition(position);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        etDiv.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterDivisionList(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        etFam.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterFamilyList(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        etGen.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterGenreList(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        btn7.setOnClickListener(v -> {
            PlantasRepository repo = PlantasRepository.getInstance();
            // Lógica de jerarquía solo para el resumen
            if (!textSelectG.isEmpty()) {
                IdsGenero tax = repo.getTaxonomiaDeGenero(textSelectG);
                if (tax != null) {
                    textSelectF = tax.getNombreFamilia();
                    textSelectD = tax.getNombreGrupo();
                }
            } else if (!textSelectF.isEmpty()) {
                String div = repo.getDivisionDeFamilia(textSelectF);
                if (!div.isEmpty()) textSelectD = div;
            }

            StringBuilder sb = new StringBuilder("===============================");
            if (!textSelectG.isEmpty()) {
                sb.append("\nDivisión: ").append(textSelectD).append("\nFamilia: ").append(textSelectF).append("\nGénero: ").append(textSelectG);
            } else if (!textSelectF.isEmpty()) {
                sb.append("\nDivisión: ").append(textSelectD).append("\nFamilia: ").append(textSelectF);
            } else if (!textSelectD.isEmpty()) {
                sb.append("\nDivisión: ").append(textSelectD);
            } else {
                sb.append("\n(Desde cero)");
            }
            sb.append("\n===============================");

            // Guardar en ViewModel
            viewModel.setmuttextSelectD(textSelectD);
            viewModel.setmuttextSelectF(textSelectF);
            viewModel.setmuttextSelectG(textSelectG);
            viewModel.setmutnumSelect(calcularNumSelect());
            viewModel.setidFU(repo.idFUnificadas(textSelectF));
            viewModel.setOrigen(0);
            viewModel.setTcritSelect2(new ArrayList<>());

            new AlertDialog.Builder(requireContext())
                    .setTitle("Iniciar Clasificación")
                    .setMessage("¿Desea empezar con:\n" + sb.toString() + "?")
                    .setPositiveButton("Sí", (dialog, which) -> myViewPager2.setCurrentItem(1))
                    .setNegativeButton("No", null).show();
        });
    }

    private void setupObservers() {
        viewModel.getFamiliasFiltradas().observe(getViewLifecycleOwner(), opciones -> {
            if (opciones == null) return;
            listFamilies = sortAlphabeticallyIgnoringNumber(opciones);
            setFamilyAdapter(listFamilies);
        });

        viewModel.getGenerosFiltrados().observe(getViewLifecycleOwner(), generos -> {
            if (generos == null) return;
            listGenres = sortAlphabeticallyIgnoringNumber(generos);
            setGenreAdapter(listGenres);
        });
    }

    private void setFamilyAdapter(List<String> items) {
        List<String> base = new ArrayList<>();
        base.add("--- Sin Familia seleccionada ---");
        for (String item : items) if (item != null && !item.trim().isEmpty()) base.add(item);
        adapterFam = new ArrayAdapter<>(requireContext(), R.layout.unspinner, base);
        adapterFam.setDropDownViewResource(R.layout.unspinner4);
        spnFam.setAdapter(adapterFam);
        if (!textSelectF.isEmpty()) selectSpinnerValue(spnFam, textSelectF);
    }

    private void setGenreAdapter(List<String> items) {
        List<String> base = new ArrayList<>();
        base.add("--- Sin género seleccionado ---");
        for (String item : items) if (item != null && !item.trim().isEmpty()) base.add(item);
        adapterGen = new ArrayAdapter<>(requireContext(), R.layout.unspinner, base);
        adapterGen.setDropDownViewResource(R.layout.unspinner3);
        spnGen.setAdapter(adapterGen);
        if (!textSelectG.isEmpty()) selectSpinnerValue(spnGen, textSelectG);
    }

    private void selectSpinnerValue(Spinner spinner, String value) {
        if (spinner == null || value == null || value.isEmpty()) return;
        ArrayAdapter<?> adapter = (ArrayAdapter<?>) spinner.getAdapter();
        if (adapter == null) return;
        for (int i = 0; i < adapter.getCount(); i++) {
            if (String.valueOf(adapter.getItem(i)).equalsIgnoreCase(value)) {
                spinner.setSelection(i, false);
                return;
            }
        }
    }

    private void syncUiFromViewModel() {
        String d = viewModel.getmuttextSelectD().getValue();
        String f = viewModel.getmuttextSelectF().getValue();
        String g = viewModel.getmuttextSelectG().getValue();
        if (d != null && !d.isEmpty()) { textSelectD = d; selectSpinnerValue(spnDiv, d); }
        if (f != null && !f.isEmpty()) { textSelectF = f; selectSpinnerValue(spnFam, f); }
        if (g != null && !g.isEmpty()) { textSelectG = g; selectSpinnerValue(spnGen, g); }
    }

    private void updateSelectorVisibility(boolean d, boolean f, boolean g) {
        llH1.setVisibility(d ? VISIBLE : GONE);
        llH2.setVisibility(f ? VISIBLE : GONE);
        llH3.setVisibility(g ? VISIBLE : GONE);
    }

    private void filterDivisionList(String query) {
        List<String> filtered = new ArrayList<>();
        for (String item : divisiones) if (item != null && item.toLowerCase().contains(query.toLowerCase())) filtered.add(item);
        if (query.trim().isEmpty()) { filtered.clear(); for(String s : divisiones) filtered.add(s); }
        filtered.add(0, "--- Sin División seleccionada ---");
        adapterDiv = new ArrayAdapter<>(requireContext(), R.layout.unspinner, filtered);
        spnDiv.setAdapter(adapterDiv);
    }

    private void filterFamilyList(String query) {
        if (listFamilies.isEmpty()) return;
        List<String> filtered = new ArrayList<>();
        for (String item : listFamilies) if (item != null && !item.contains("---") && extractText(item).toLowerCase().contains(query.toLowerCase())) filtered.add(item);
        setFamilyAdapter(query.isEmpty() ? listFamilies : filtered);
    }

    private void filterGenreList(String query) {
        if (listGenres.isEmpty()) return;
        List<String> filtered = new ArrayList<>();
        for (String item : listGenres) if (item != null && !item.contains("---") && extractText(item).toLowerCase().contains(query.toLowerCase())) filtered.add(item);
        setGenreAdapter(query.isEmpty() ? listGenres : filtered);
    }

    private int calcularNumSelect() {
        int n = 0;
        if (rbDiv.isChecked()) n += 1;
        if (rbFam.isChecked()) n += 16;
        if (rbGen.isChecked()) n += 32;
        if (!textSelectG.isEmpty()) n |= 32;
        if (textSelectD != null && textSelectD.equals(divisiones[1])) n += 2;
        if (textSelectD != null && textSelectD.equals(divisiones[2])) n += 4;
        if (textSelectD != null && textSelectD.equals(divisiones[3])) n += 8;
        return n;
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        View focus = requireActivity().getCurrentFocus();
        if (focus != null) imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
    }

    public static String extractText(String item) {
        if (item == null || item.isEmpty()) return "";
        int i = 0;
        while (i < item.length() && !Character.isLetter(item.charAt(i))) i++;
        return i < item.length() ? item.substring(i).trim() : item.trim();
    }

    public static List<String> sortAlphabeticallyIgnoringNumber(List<String> items) {
        List<String> sorted = new ArrayList<>(items);
        sorted.sort((i1, i2) -> extractText(i1).compareToIgnoreCase(extractText(i2)));
        return sorted;
    }
}
