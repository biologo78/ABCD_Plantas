package com.ajfm.abcd_plantas.fragmentos;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ajfm.abcd_plantas.ModeloVision;
import com.ajfm.abcd_plantas.R;
import com.github.chrisbanes.photoview.PhotoView;
import com.squareup.picasso.Picasso;

public class zz_9_figuraminas extends Fragment {

    private ImageView imV1, imV2;
    private TextView tit1, tit2;
    private String pieLam = "Flora Ibérica", pieFig = "Abreviaturas";
    private int resIdLam = 0, resIdFig = 0;
    private ModeloVision viewModel;
    private int idFU = 0;
    private int nS = 0;
    private String tD = "<->", tF = "<->", tG = "<->";
    private int origen;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ModeloVision.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_zz_9_figuraminas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        imV1 = view.findViewById(R.id.imV1);
        imV2 = view.findViewById(R.id.imV2);
        tit1 = view.findViewById(R.id.titulo1);
        tit2 = view.findViewById(R.id.titulo2);

        //imV1.setOnClickListener(this::onClick);
        //imV2.setOnClickListener(this::onClick);
        //tit1.setOnClickListener(this::onClick);
        //tit2.setOnClickListener(this::onClick);
        tit1.setOnClickListener(alternarImagenes);
        tit2.setOnClickListener(alternarImagenes);
        imV1.setOnClickListener(alternarImagenes);
        imV2.setOnClickListener(alternarImagenes);

        int defFlora = getResources().getIdentifier("lam_a", "drawable", requireActivity().getPackageName());
        int defAbrv = getResources().getIdentifier("lam_b", "drawable", requireActivity().getPackageName());


        viewModel.getmuttextSelectD().observe(getViewLifecycleOwner(), val -> tD = val);
        viewModel.getmuttextSelectF().observe(getViewLifecycleOwner(), val1 -> tF = val1);
        viewModel.getmuttextSelectG().observe(getViewLifecycleOwner(), val2 -> tG = val2);

        viewModel.getmutnumSelect().observe(getViewLifecycleOwner(), val3 -> nS = val3);
        viewModel.getOrigen().observe(getViewLifecycleOwner(), val4 -> origen = val4 != null ? val4 : 9);

        viewModel.getPieLam().observe(getViewLifecycleOwner(), s -> { if(s != null) { pieLam = s; tit1.setText(s); } });
        viewModel.getPieFig().observe(getViewLifecycleOwner(), s -> { if(s != null) { pieFig = s; tit2.setText(s); } });

        viewModel.getidFU().observe(getViewLifecycleOwner(), fu -> idFU = fu != null ? fu : 0);

        viewModel.getResIdLam().observe(getViewLifecycleOwner(), resId -> {
            resIdLam = (resId != null && resId != 0) ? resId : defFlora;
            if (resIdLam != 0) Picasso.get()
                    .load(resIdLam)
                    .resize(com.ajfm.abcd_plantas.MainActivity.widthImg, com.ajfm.abcd_plantas.MainActivity.heightImg)
                    .onlyScaleDown()
                    .centerInside()
                    .into(imV1);
        });

        viewModel.getResIdFig().observe(getViewLifecycleOwner(), resId -> {
            resIdFig = (resId != null && resId != 0) ? resId : defAbrv;
            if (resIdFig != 0) Picasso.get()
                    .load(resIdFig)
                    .resize(com.ajfm.abcd_plantas.MainActivity.widthImg, com.ajfm.abcd_plantas.MainActivity.heightImg)
                    .onlyScaleDown()
                    .centerInside()
                    .into(imV2);
            if (resId != null && resId != 0) {
                imV2.setVisibility(View.VISIBLE);
                imV1.setVisibility(View.INVISIBLE);
            }
        });

        Log.d("compro", "zz_9=================================" +
                "tD:" + tD + " tF:" + tF + " tG:" + tG + " nS:" + nS + " origen:" + origen +
                " pieLam:" + pieLam + " pieFig:" + pieFig + " resIdLam:" + resIdLam + " resIdFig:" + resIdFig +
                "zz_9======saliendo==onViewCreated=======");
    }


    View.OnClickListener alternarImagenes = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            if (imV1.getVisibility() == View.VISIBLE) {
                imV1.setVisibility(View.GONE);
                imV2.setVisibility(View.VISIBLE);
            } else {
                imV2.setVisibility(View.GONE);
                imV1.setVisibility(View.VISIBLE);
            }
        }
    };
/*    private void onClick(View v) {
        if (imV2.getVisibility() == View.VISIBLE) {
            imV2.setVisibility(View.GONE);
            imV1.setVisibility(View.VISIBLE);
        } else {
            imV2.setVisibility(View.VISIBLE);
            imV1.setVisibility(View.GONE);
            }
        if (imV1.getVisibility() == View.VISIBLE) {
            imV1.setVisibility(View.GONE);
            imV2.setVisibility(View.VISIBLE);
        } else {
            imV1.setVisibility(View.VISIBLE);
            imV2.setVisibility(View.GONE);
            }
    }*/

    @Override
    public void onPause() {
        super.onPause();
        viewModel.setOrigen(9);
        viewModel.setPieFig(pieFig);
        viewModel.setPieLam(pieLam);
        viewModel.setresIdFig(resIdFig);
        viewModel.setresIdLam(resIdLam);
    }
}
