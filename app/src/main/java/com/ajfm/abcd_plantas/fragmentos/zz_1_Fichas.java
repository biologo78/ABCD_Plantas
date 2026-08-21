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

    public zz_1_Fichas() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("onde", "Entro en onCreate zz_1");
        Log.d("onde", "Salgo en onCreate zz_1");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d("onde", "Entro en onCreateView zz_1");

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

        /* 
        if (!consultaGlobal.equals(acero)){
            allPlantasUsar.clear();
            ...
        } 
        */

        // Inflate the layout for this fragment
        Log.d("onde", "Salgo en onCreateView zz_1");

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d("onde", "Entro en onViewCreated zz_1");

        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);

        mRecyclerView = (RecyclerView) view.findViewById(R.id.recyclerV);
        mlayoutManager = new LinearLayoutManager(getContext());
        mRecyclerView.setLayoutManager(mlayoutManager);
        mAdapter = new FichaAdaptador(allPlantasUsar);
        mRecyclerView.setAdapter(mAdapter);
        mAdapter.setOnItemClickListener(this);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());

        viewModel.getResultadosBusqueda().observe(getViewLifecycleOwner(), plantas -> {
            allPlantasUsar.clear();
            allPlantasUsar.addAll(plantas);
            mAdapter.notifyDataSetChanged();
            
            String info = "Hay " + allPlantasUsar.size() + " fichas";
            tV2.setText(info);
            
            if (plantas.isEmpty()) {
                Toast.makeText(getContext(),"No hay fichas de esa familia",Toast.LENGTH_LONG).show();
            }
        });

        if (!consultaGlobal.equals(acero)){
            Log.d("concol","ConsultaGlobal: " + consultaGlobal);
            viewModel.realizarBusquedaAsync(todasPlantas, consultaGlobal, getResources(), getActivity().getPackageName());
        }

        Log.d("onde", "Salgo en onViewCreated zz_1");
    }


    @Override
    public void onResume() {
        super.onResume();
        Log.d("onde", "Entro en onResume zz_1 -----------------------------------");
        String info = "Hay " + Integer.toString(allPlantasUsar.size()) + " fichas";
        Log.d("recy",info);
        tV2.setText(info);
        Log.d("onde", "Salgo en onResume zz_1 --------------------------------------");

    }
    /* 
    public int realizarBusqueda(String consulta0) {
        ...
    }
    */

    @Override
    public void onPause() {
        super.onPause();
        Log.d("onde", "Entro en onPause zz_1");
        Log.d("onde", "Salgo en onPause zz_1");

    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d("onde", "Entro en onStop zz_1");
        Log.d("onde", "Salgo en onStop zz_1");

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("onde", "Entro en onDestroy zz_1");
        Log.d("onde", "Salgo en onDestroy zz_1");

    }

    @Override
    public void OnItemClick(View v, int position) {
        Toast.makeText(getContext(), "Pulsado sobre " + allPlantasUsar.get(position).getmNombreCientifico(), Toast.LENGTH_SHORT).show();
        Log.d("click", "Pulsado sobre " + allPlantasUsar.get(position).getmNombreCientifico());
    }
}