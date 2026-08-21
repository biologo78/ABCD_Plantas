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

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ajfm.abcd_plantas.ModeloVision;
import com.ajfm.abcd_plantas.R;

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

        setupDivisionSpinner();
        setupListeners();
        setupObservers();

        return view;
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
            textSelectD = "";
            textSelectF = "";
            textSelectG = "";
            setFamilyAdapter(new ArrayList<>());
            setGenreAdapter(new ArrayList<>());

            if (checkedId == R.id.rbDiv) {
                setupDivisionSpinner();
                etDiv.setHint("Elige una División");
                llH1.setVisibility(VISIBLE);
                llH2.setVisibility(GONE);
                llH3.setVisibility(GONE);
                viewModel.obtenerOpcionesAsync(1, null);
            } else if (checkedId == R.id.rbFam) {
                etFam.setHint("Escriba para filtrar Familias");
                llH1.setVisibility(GONE);
                llH2.setVisibility(VISIBLE);
                llH3.setVisibility(GONE);
                viewModel.obtenerOpcionesAsync(16, null);
            } else if (checkedId == R.id.rbGen) {
                etGen.setHint("Escriba para filtrar Géneros");
                llH1.setVisibility(GONE);
                llH2.setVisibility(GONE);
                llH3.setVisibility(VISIBLE);
                viewModel.obtenerOpcionesAsync(32, null);
            }
        });

        spnDiv.setOnTouchListener((v, event) -> { android.util.Log.d("VM_DBG", "spnDiv touched adapterCount=" + (spnDiv.getAdapter() != null ? spnDiv.getAdapter().getCount() : -1)); return false; });
        spnDiv.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    textSelectD = "";
                    setFamilyAdapter(new ArrayList<>());
                    setGenreAdapter(new ArrayList<>());
                    return;
                }

                textSelectD = (String) spnDiv.getItemAtPosition(position);
                textSelectF = "";
                textSelectG = "";
                setGenreAdapter(new ArrayList<>());
                // update ViewModel with division selection
                viewModel.setmuttextSelectD(textSelectD);
                viewModel.setmutnumSelect(calcularNumSelect());
                if (rbDiv.isChecked()) {
                    viewModel.obtenerOpcionesAsync(16, textSelectD);
                }
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {
                textSelectD = "";
            }
        });

        spnFam.setOnTouchListener((v, event) -> { android.util.Log.d("VM_DBG", "spnFam touched adapterCount=" + (spnFam.getAdapter() != null ? spnFam.getAdapter().getCount() : -1)); return false; });
        spnFam.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    textSelectF = "";
                    setGenreAdapter(new ArrayList<>());
                    return;
                }

                textSelectF = (String) spnFam.getItemAtPosition(position);
                textSelectG = "";
                // Update ViewModel with family selection and request genres
                viewModel.setmuttextSelectF(textSelectF);
                viewModel.setmutnumSelect(calcularNumSelect());
                if (rbDiv.isChecked() || rbFam.isChecked()) {
                    viewModel.obtenerGenerosPorFamiliaAsync(textSelectF);
                }
                hideKeyboard();
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {
                textSelectF = "";
            }
        });

        spnGen.setOnTouchListener((v, event) -> { android.util.Log.d("VM_DBG", "spnGen touched adapterCount=" + (spnGen.getAdapter() != null ? spnGen.getAdapter().getCount() : -1)); return false; });
        spnGen.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    textSelectG = "";
                    return;
                }
                textSelectG = (String) spnGen.getItemAtPosition(position);
                // update ViewModel with genre selection
                viewModel.setmuttextSelectG(textSelectG);
                viewModel.setmutnumSelect(calcularNumSelect());
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {
                textSelectG = "";
            }
        });

        etDiv.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDivisionList(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        etFam.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterFamilyList(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        etGen.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterGenreList(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btn7.setOnClickListener(v -> {
            int nSel = calcularNumSelect();
            String resumen = "D: " + (textSelectD.isEmpty() ? "Todas" : textSelectD) + "\nF: " + textSelectF;
            if (!textSelectG.isEmpty()) resumen += "\nG: " + textSelectG;

            viewModel.setmuttextSelectD(textSelectD);
            viewModel.setmuttextSelectF(textSelectF);
            viewModel.setmuttextSelectG(textSelectG);
            viewModel.setmutnumSelect(nSel);

            new AlertDialog.Builder(requireContext())
                    .setTitle("Iniciar Clasificación")
                    .setMessage("¿Desea empezar con:\n" + resumen + "?")
                    .setPositiveButton("Sí", (dialog, which) -> myViewPager2.setCurrentItem(1))
                    .setNegativeButton("No", null)
                    .show();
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
        for (String item : items) {
            if (item != null && !item.trim().isEmpty()) base.add(item);
        }
        if (base.isEmpty() || !base.get(0).equals("--- Sin Familia seleccionada ---")) {
            base.add(0, "--- Sin Familia seleccionada ---");
        }
        adapterFam = new ArrayAdapter<>(requireContext(), R.layout.unspinner, base);
        adapterFam.setDropDownViewResource(R.layout.unspinner4);
        spnFam.setAdapter(adapterFam);
        android.util.Log.d("VM_DBG", "zz_0 setFamilyAdapter size=" + base.size());
        // Auto-select first real item (index 1) to improve UX and populate ViewModel
        if (base.size() > 1) {
            spnFam.setSelection(1);
            String sel = base.get(1);
            textSelectF = sel;
            viewModel.setmuttextSelectF(sel);
            // update numSelect
            viewModel.setmutnumSelect(calcularNumSelect());
            android.util.Log.d("VM_DBG", "zz_0 auto-selected family=" + sel);
        }
    }

    private void setGenreAdapter(List<String> items) {
        List<String> base = new ArrayList<>();
        for (String item : items) {
            if (item != null && !item.trim().isEmpty()) base.add(item);
        }
        if (base.isEmpty() || !base.get(0).equals("--- Sin género seleccionado ---")) {
            base.add(0, "--- Sin género seleccionado ---");
        }
        adapterGen = new ArrayAdapter<>(requireContext(), R.layout.unspinner, base);
        adapterGen.setDropDownViewResource(R.layout.unspinner3);
        spnGen.setAdapter(adapterGen);
        android.util.Log.d("VM_DBG", "zz_0 setGenreAdapter size=" + base.size());
        // Auto-select first real item (index 1)
        if (base.size() > 1) {
            spnGen.setSelection(1);
            String sel = base.get(1);
            textSelectG = sel;
            viewModel.setmuttextSelectG(sel);
            viewModel.setmutnumSelect(calcularNumSelect());
            android.util.Log.d("VM_DBG", "zz_0 auto-selected genre=" + sel);
        }
    }

    private void filterDivisionList(String query) {
        List<String> filtered = new ArrayList<>();
        for (String item : divisiones) {
            if (item != null && item.toLowerCase().contains(query.toLowerCase())) {
                filtered.add(item);
            }
        }
        if (query.trim().isEmpty()) {
            filtered.clear();
            filtered.addAll(List.of(divisiones));
        }
        filtered.add(0, "--- Sin División seleccionada ---");
        adapterDiv = new ArrayAdapter<>(requireContext(), R.layout.unspinner, filtered);
        spnDiv.setAdapter(adapterDiv);
    }

    private void filterFamilyList(String query) {
        if (listFamilies.isEmpty()) {
            return;
        }
        if (query == null || query.trim().isEmpty()) {
            setFamilyAdapter(listFamilies);
            return;
        }
        List<String> filtered = new ArrayList<>();
        for (String item : listFamilies) {
            if (item != null && !item.equals("--- Sin Familia seleccionada ---")
                    && extractText(item).toLowerCase().contains(query.toLowerCase())) {
                filtered.add(item);
            }
        }
        setFamilyAdapter(filtered);
    }

    private void filterGenreList(String query) {
        if (listGenres.isEmpty()) {
            return;
        }
        if (query == null || query.trim().isEmpty()) {
            setGenreAdapter(listGenres);
            return;
        }
        List<String> filtered = new ArrayList<>();
        for (String item : listGenres) {
            if (item != null && !item.equals("--- Sin género seleccionado ---")
                    && extractText(item).toLowerCase().contains(query.toLowerCase())) {
                filtered.add(item);
            }
        }
        setGenreAdapter(filtered);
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
        listFamilies.clear();
        listGenres.clear();
        textSelectD = "";
        textSelectF = "";
        textSelectG = "";
        if (adapterFam != null) adapterFam.notifyDataSetChanged();
        if (adapterGen != null) adapterGen.notifyDataSetChanged();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        View focus = requireActivity().getCurrentFocus();
        if (focus != null) imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
    }

    public static List<String> sortAlphabeticallyIgnoringNumber(List<String> items) {
        List<String> sorted = new ArrayList<>(items);
        sorted.sort((i1, i2) -> extractText(i1).compareToIgnoreCase(extractText(i2)));
        return sorted;
    }

    public static String extractText(String item) {
        if (item == null || item.isEmpty()) return "";
        int i = 0;
        while (i < item.length() && !Character.isLetter(item.charAt(i))) i++;
        return i < item.length() ? item.substring(i).trim() : item.trim();
    }
}
