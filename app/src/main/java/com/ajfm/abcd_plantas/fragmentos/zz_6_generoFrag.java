package com.ajfm.abcd_plantas.fragmentos;

import static com.ajfm.abcd_plantas.MainActivity.tabLayout;
import static com.ajfm.abcd_plantas.SplashActivity.idFamiliaGlobalClave;
import static com.ajfm.abcd_plantas.SplashActivity.nombGeneroGlobal;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.ajfm.abcd_plantas.R;
import com.ajfm.abcd_plantas.adaptadores.AdaptadorGenero;
import com.ajfm.abcd_plantas.modelos.genero;

import java.util.ArrayList;
import java.util.List;

public class zz_6_generoFrag extends Fragment implements AdaptadorGenero.OnItemClickListener {

    private TextView tVgen;
    private RecyclerView gRecyclerViewG;
    private RecyclerView.LayoutManager glayoutManagerG;
    private AdaptadorGenero gAdapterG;
    public static List<genero> hallados;
    public static String genYesp;
    private LinearLayoutCompat ll03;

    //private IRemitente emisor3;
    //private IReceptor receptor3;
    private TextView tV3;
    private FragmentContainerView fragment_container_view_tag;
    private ModeloVision viewModel;

    public zz_6_generoFrag() {

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("onde", "Entro en onCreate zz_3 ===================================");
        hallados = new ArrayList<>();

/*        getParentFragmentManager().setFragmentResultListener("key5", this, new FragmentResultListener() {
            @Override
            public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                String cCrear = result.getString("conCre");
            }
        });*/

        Log.d("onde", "Salgo de onCreate zz_3");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d("onde", "Entro en onCreateView zz_3-------------------------");
        // Inflate the layout for this fragment
        Log.d("life","Entrando en zz_3... onCreateView");


        View view = inflater.inflate(R.layout.fragment_zz_3_generofrag, container, false);
        tVgen = (TextView) view.findViewById(R.id.tVgen);


        Log.d("onde", "Salgo de onCreateView zz_3");
        Log.d("life","Saliendo de zz_3... onCreateView");
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d("onde", "Entro en onStart zz_3");
        // Se cargará a través del observador en onViewCreated
        Log.d("onde", "Salgo en onStart zz_3");
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d("onde", "Entro en onViewCreated zz_3");
        
        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);

        ll03 = view.findViewById(R.id.ll03);
        ll03.setVisibility(View.INVISIBLE);

        //Este LinearLayoutCompat no es visible porque lo usé para las pruebas de las interfaces, contiene un textview y un boton
        //para enviar a la interface el dato que se elija, como en realidad no ha hecho falta porque el envío lo he incluido
        //en el AdaptadorGenero no quiero eliminarlo por si vuelve a fallar, para volverlo a mostrar hay que hacerlo visible y
        //modificar los Constraint en el XML , lo que hay debajo 'tapa' el LLC y hay que cambiar su Top_ofTopof ="parent"
        //por Top_ofBottomof = "@id/linearLayoutCompat

        tV3 = (TextView) view.findViewById(R.id.tV3);
        fragment_container_view_tag = view.findViewById(R.id.fragment_container_view_tag);
        /*Button btnSender2 = view.findViewById(R.id.button3);
        btnSender2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                emisor3.dataSended(gener);
                int pos = tabLayout.getSelectedTabPosition();
                tabLayout.selectTab(tabLayout.getTabAt(pos + 1));
                tV3.setText(Integer.toString(pos));
            }
        });*/

        gRecyclerViewG = (RecyclerView) view.findViewById(R.id.rCy);
        gRecyclerViewG.setHasFixedSize(true); //si sabemos que no va a zz_7_cambiar de tamaño
        gRecyclerViewG.setItemAnimator(new DefaultItemAnimator());

        glayoutManagerG = new LinearLayoutManager(getContext());
        gRecyclerViewG.setLayoutManager(glayoutManagerG);
        gAdapterG = new AdaptadorGenero(hallados);
        gRecyclerViewG.setAdapter(gAdapterG);
        gAdapterG.setOnItemClickListener(this);

        viewModel.getAllGeneros().observe(getViewLifecycleOwner(), generos -> {
            obtenerGeneros(idFamiliaGlobalClave, generos);
        });

        int hay = hallados.size();
        if (hay>0){
            String heys = Integer.toString(hay);
            String str = "Hay " + heys + " géneros en total";
            tVgen.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
            tVgen.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            tVgen.setText(str);
            Log.d("onde", "Salgo de onViewCreated zz_3");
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

        if (hallados.size() > 0) {
            genYesp = hallados.get(position).getgGeneroyFamilia();

            nombGeneroGlobal = hallados.get(position).getgGeneroyFamilia();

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
        Log.d("onde", "Entro en onResume zz_3");

        /* requireActivity().getSupportFragmentManager().setFragmentResultListener("key3", this, new FragmentResultListener() {
            @Override
            public void onFragmentResult(@NonNull String requestKey, @NonNull Bundle result) {
                int faml = result.getInt("idFamilia");
                Toast.makeText(getContext(), "Recibido de FragmentManager correcto, con key3 y list(idFamilia)= " + faml, Toast.LENGTH_SHORT).show();
                obtenerGeneros(faml);
            }
        });*/

        Log.d("onde", "Salgo en onResume zz_3");
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d("onde", "Entro en onPause zz_3");
        Log.d("onde", "Salgo en onPause zz_3");

    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d("onde", "Entro en onStop zz_3");
        Log.d("onde", "Salgo en onStop zz_3");

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("onde", "Entro en onDestroy zz_3");
        Log.d("onde", "Salgo en onDestroy zz_3");

    }
}
