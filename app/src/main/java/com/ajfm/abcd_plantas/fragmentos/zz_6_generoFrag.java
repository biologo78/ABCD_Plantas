package com.ajfm.abcd_plantas.fragmentos;

import static com.ajfm.abcd_plantas.MainActivity.tabLayout;
//import static com.ajfm.abcd_plantas.SplashActivity.nombGeneroGlobal;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentContainerView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ajfm.abcd_plantas.ModeloVision;
import com.ajfm.abcd_plantas.PlantasRepository;
import com.ajfm.abcd_plantas.R;
import com.ajfm.abcd_plantas.adaptadores.AdaptadorGenero;
import com.ajfm.abcd_plantas.modelos.IdsGenero;
import com.ajfm.abcd_plantas.modelos.genero;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class zz_6_generoFrag extends Fragment implements AdaptadorGenero.OnItemClickListener {

    private TextView tVgen, tV33;
    private RecyclerView gRecyclerViewG;
    private AdaptadorGenero gAdapterG;
    public static List<genero> hallados;
    private String genYesp;
    private LinearLayoutCompat ll03;
    private FragmentContainerView fragment_container_view_tag;
    private ModeloVision viewModel;
    private String tD = "<->", tF = "<->", tG = "<->";
    private String pieLam = "Flora Ibérica", pieFig = "Abreviaturas";
    private int resIdLam = 0, resIdFig = 0;
    private int idFU = 0;
    private int nS = 0;
    private int origen;

    private int defFlora, defAbrv;

    public zz_6_generoFrag() {

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("onde", "Entro en onCreate zz_3 ===================================");
        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);
        hallados = new ArrayList<>();

        Log.d("onde", "Salgo de onCreate zz_3");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_zz_6_generofrag, container, false);
        tVgen = view.findViewById(R.id.tVgen);
        tV33 = (TextView) view.findViewById(R.id.tV3);
        ll03 = view.findViewById(R.id.ll03);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d("onde", "Entro en onViewCreated zz_3");

        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);

        //ll03.setVisibility(View.GONE);

        gRecyclerViewG = (RecyclerView) view.findViewById(R.id.rCy);
        gRecyclerViewG.setHasFixedSize(true); //si sabemos que no va a zz_7_cambiar de tamaño
        gRecyclerViewG.setItemAnimator(new DefaultItemAnimator());

        RecyclerView.LayoutManager glayoutManagerG = new LinearLayoutManager(getContext());
        gRecyclerViewG.setLayoutManager(glayoutManagerG);
        gAdapterG = new AdaptadorGenero(hallados);
        gRecyclerViewG.setAdapter(gAdapterG);
        gAdapterG.setOnItemClickListener(this);

        viewModel.getmuttextSelectD().observe(getViewLifecycleOwner(), val -> tD = val);
        viewModel.getmuttextSelectF().observe(getViewLifecycleOwner(), val1 -> tF = val1);
        viewModel.getmuttextSelectG().observe(getViewLifecycleOwner(), val2 -> tG = val2);
        viewModel.getidFU().observe(getViewLifecycleOwner(), fu -> idFU = fu != null ? fu : 0);
        viewModel.getmutnumSelect().observe(getViewLifecycleOwner(), val3 -> nS = val3);
        viewModel.getOrigen().observe(getViewLifecycleOwner(), val4 -> origen = val4 != null ? val4 : 9);
        viewModel.getidFU().observe(getViewLifecycleOwner(), fu -> idFU = fu != null ? fu : 0);

    }

    private void actualizarUI() {
        List<genero> todosGeneros = PlantasRepository.getInstance().allGeneros;
        hallados = obtenerGeneros(idFU, todosGeneros);
        int hay = hallados.size();
        if (hay > 0) {
            String heys = Integer.toString(hay);
            String str = "Hay " + heys + " géneros en total en la familia " + tF;
            String str2 = "Familia de búsqueda " + tF;
            tV33.setText(str2);
            tVgen.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
            tVgen.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tVgen.setText(str);

        } else {
            String str = "No hay ninguna familia seleccionada";
            tVgen.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
            tVgen.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tVgen.setText(str);
        }
        Log.d("onde", "Salgo en onViewCreated zz_3");
    }

    @Override
    public void OnItemClick(View v, int position) {
        Log.d("onde", "Entro en onItemClick zz_3");

        if (!hallados.isEmpty()) {
            genYesp = hallados.get(position).getgGeneroyFamilia();
            //nombGeneroGlobal = hallados.get(position).getgGeneroyFamilia();
            if (genYesp != null && genYesp.contains(" ")) {
                // Si contiene espacios, separamos
                String[] partes = genYesp.trim().split("\\s+");

                if (partes.length >= 1) viewModel.setmuttextSelectG(partes[0]); // Género
                if (partes.length >= 2) viewModel.setmuttextSelectE(partes[1]); // Especie
            } else if (genYesp != null && !genYesp.isEmpty()) {
                // Si solo hay una palabra, es el Género
                viewModel.setmuttextSelectG(genYesp);
                viewModel.setmuttextSelectE(""); // Limpiamos especie
            }
            int pos = tabLayout.getSelectedTabPosition();
            tabLayout.selectTab(tabLayout.getTabAt(pos + 1));
            Log.d("culo", "Genero y especie elegido: " + genYesp);
        } else {
            String no = "No hay ninguna familia seleccionada ";
        }
        Log.d("onde", "Salgo en onItemClick zz_3");
    }

    private List<genero> obtenerGeneros(int fimili, List<genero> todosGeneros) {
        Log.d("onde", "Entro en obtenerGeneros zz_3");
        List<genero> hallando = new ArrayList<>();
        int genes = 0;
        if (todosGeneros != null) {
            for (genero egen : todosGeneros) {
                if (egen.getgId_en_FUClave() == (fimili)) {
                    hallando.add(egen);
                    genes++;
                }
            }
        }
        hallados = hallando;
        int hay = hallando.size();
        if (hay > 0) {
            gAdapterG = new AdaptadorGenero(hallando);
            gRecyclerViewG.setAdapter(gAdapterG);
            gAdapterG.notifyDataSetChanged();
            String heys = Integer.toString(hay);
            String str = heys + " géneros en " + hallando.get(0).getgFamilia();
            tVgen.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
            tVgen.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tVgen.setText(str);
        } else {
            Log.d("nohay", "No hay generos en la familia con ese id:" + fimili);
        }
        Log.d("onde", "Salgo de obtenerGeneros zz_3");
        return hallando;
    }

    @Override
    public void onResume() {
        super.onResume();
        actualizarUI();
    }
}