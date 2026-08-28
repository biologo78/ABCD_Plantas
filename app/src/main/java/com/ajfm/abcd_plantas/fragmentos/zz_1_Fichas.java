package com.ajfm.abcd_plantas.fragmentos;

import static com.ajfm.abcd_plantas.SplashActivity.acero;
import static com.ajfm.abcd_plantas.SplashActivity.allPlantasUsar;
import static com.ajfm.abcd_plantas.SplashActivity.consultaGlobal;
import static com.ajfm.abcd_plantas.SplashActivity.todasPlantas;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import androidx.lifecycle.ViewModelProvider;

import com.ajfm.abcd_plantas.ModeloVision;
import com.ajfm.abcd_plantas.R;
import com.ajfm.abcd_plantas.adaptadores.FichaAdaptador;
import com.ajfm.abcd_plantas.hilos.HiloAbrirBDD2;
import com.ajfm.abcd_plantas.modelos.planta;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import androidx.lifecycle.ViewModelProvider;

public class zz_1_Fichas extends Fragment implements FichaAdaptador.OnItemClickListener {

    //=======================================================
    //private IRemitente emisor1;
    //private IReceptor receptor1;
    private TextView tV1;
    private LinearLayoutCompat ll01;
    public static int fichay = 0;

    public static RecyclerView mRecyclerView;
    public static RecyclerView.LayoutManager mlayoutManager;
    public static FichaAdaptador mAdapter;

    private TextView tV2;
    private EditText eT1;
    //private String str;
    private Button btnIr;
    private ModeloVision viewModel;
    private String tD = "<->", tF = "<->", tG = "<->";
    private int idFU = 0;



    public zz_1_Fichas() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("compro", "Entro en onCreate zz_1");
        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);
        Log.d("compro", "Salgo en onCreate zz_1");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d("compro", "Entro en onCreateView zz_1");

        View view = inflater.inflate(R.layout.fragment_zz_1_fichas, container, false);

        //String info = "Hay " + Integer.toString(allPlantasUsar.size()) + " fichas";

        ll01 = view.findViewById(R.id.ll01);
        ll01.setVisibility(View.INVISIBLE);
        tV1 = view.findViewById(R.id.tV1);
        tV2 = (TextView) view.findViewById(R.id.tV2);
        tV2.setGravity(Gravity.CENTER_VERTICAL);
        eT1 = (EditText) view.findViewById(R.id.eT0);
        btnIr = (Button) view.findViewById(R.id.btnIr);

        btnIr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String posi = eT1.getText().toString();
                int l = posi.length();
                String pono = posi.substring(5, l);
                int posit = Integer.parseInt(pono);
                Objects.requireNonNull(mRecyclerView.getLayoutManager()).scrollToPosition(posit);
            }
        });

        // Inflate the layout for this fragment
        Log.d("compro", "Salgo en onCreateView zz_1");

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d("compro", "Entro en onViewCreated zz_1");

        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);

        mRecyclerView = (RecyclerView) view.findViewById(R.id.recyclerV);
        mlayoutManager = new LinearLayoutManager(getContext());
        mRecyclerView.setLayoutManager(mlayoutManager);
        mAdapter = new FichaAdaptador(allPlantasUsar);
        mRecyclerView.setAdapter(mAdapter);
        mAdapter.setOnItemClickListener(this);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());

        viewModel.getmuttextSelectD().observe(getViewLifecycleOwner(), val -> tD = val);
        viewModel.getmuttextSelectG().observe(getViewLifecycleOwner(), val2 -> tG = val2);
        viewModel.getmuttextSelectF().observe(getViewLifecycleOwner(), val -> tF = val != null ? val : "");

        // Observamos el ID de la familia. Este es el disparador fiable para la búsqueda.
        viewModel.getidFU().observe(getViewLifecycleOwner(), fu -> {
            idFU = fu != null ? fu : 0;
            Log.d("compro", "zz_1: Nuevo idFU recibido: " + idFU);

            if (idFU > 0) {
                if (todasPlantas == null) {
                    Log.e("compro", "zz_1: Base de datos null");
                    return;
                }

                // Usamos el ID directamente en la consulta, que es mucho más rápido y seguro
                consultaGlobal = "select * from planta where id_en_FUClave = " + idFU + " ORDER by Nombre_cientifico";
                
                view.postDelayed(() -> {
                    if (isAdded() && getActivity() != null) {
                        Log.d("compro", "Ejecutando búsqueda por ID: " + idFU);
                        viewModel.realizarBusquedaAsync(todasPlantas, consultaGlobal, getResources(), getActivity().getPackageName());
                    }
                }, 300);
            }
        });

        viewModel.getResultadosBusqueda().observe(getViewLifecycleOwner(), plantas -> {
            allPlantasUsar.clear();
            allPlantasUsar.addAll(plantas);
            mAdapter.notifyDataSetChanged();

            Log.d("compro", "Salgo en onViewCreated zz_1");
            String info = "Hay " + allPlantasUsar.size() + " fichas";
            tV2.setText(info);
            
            if (plantas.isEmpty()) {
                Toast.makeText(getContext(),"No hay fichas de esa familia",Toast.LENGTH_LONG).show();
            }
        });

        Log.d("compro", "Salgo en onViewCreated zz_1");
    }

    private String extraerTextoLimpio(String item) {
        if (item == null || item.isEmpty()) return "";
        
        // 1. Quitar números y símbolos del principio (ej: "7. Rutáceas" -> "Rutáceas")
        int i = 0;
        while (i < item.length() && !Character.isLetter(item.charAt(i))) i++;
        String texto = i < item.length() ? item.substring(i).trim() : item.trim();
        
        // 2. Quitar acentos (ej: "Rutáceas" -> "Rutaceas")
        texto = java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD);
        texto = texto.replaceAll("\\p{M}", "");
        
        return texto;
    }


    @Override
    public void onResume() {
        super.onResume();
        Log.d("compro", "Entro en onResume zz_1 -----------------------------------");
        String info = "Hay " + Integer.toString(allPlantasUsar.size()) + " fichas";
        tV2.setText(info);
        Log.d("compro", "Salgo en onResume zz_1 --------------------------------------");

    }
    /* 
    public int realizarBusqueda(String consulta0) {
        ...
    }
    */

    @Override
    public void onPause() {
        super.onPause();
        Log.d("compro", "Entro en onPause zz_1");
        Log.d("compro", "Salgo en onPause zz_1");

    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d("compro", "Entro en onStop zz_1");
        Log.d("compro", "Salgo en onStop zz_1");

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("compro", "Entro en onDestroy zz_1");
        Log.d("compro", "Salgo en onDestroy zz_1");

    }

    @Override
    public void OnItemClick(View v, int position) {
        planta p = allPlantasUsar.get(position);
        viewModel.setPlantaSeleccionada(p);
        Toast.makeText(getContext(), "Seleccionada: " + p.getmNombreCientifico(), Toast.LENGTH_SHORT).show();
        Log.d("compro", "Pulsado sobre " + p.getmNombreCientifico());
    }
}