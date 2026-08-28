package com.ajfm.abcd_plantas;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.ajfm.abcd_plantas.adaptadores.ViewPagerAdapter2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

public class MainActivity extends AppCompatActivity {

    public static int widthTotal;
    public static int heightTotal;
    public static int widthImg;
    public static int heightImg;
    public static boolean flagBuscado;

    public static TabLayout tabLayout;
    public static ViewPager2 myViewPager2;
    public static ViewPagerAdapter2 myAdapter;

    private final String[] labels = new String[]{"Inicio", "Clasificar", "Fig/Lám","Fichas", "Género",
            "Ver en Web", "Buscar en fichas", "Salir"};

    private ModeloVision viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ajuste de UI para barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        });

        Log.d("life", "MainActivity onCreate");

        DisplayMetrics metrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metrics);
        widthTotal = metrics.widthPixels;
        heightTotal = metrics.heightPixels;
        widthImg = widthTotal - 15;
        heightImg = heightTotal - 15;

        viewModel = new ViewModelProvider(this).get(ModeloVision.class);

        // La carga de datos ya se realizó en el Splash y está en el Repositorio Global.
        // No necesitamos inicializar nada aquí.

        configViewPager2();
    }

    private void configViewPager2() {
        tabLayout = findViewById(R.id.tabs);
        myViewPager2 = findViewById(R.id.viewPager2);
        myViewPager2.setOrientation(ViewPager2.ORIENTATION_HORIZONTAL);
        myAdapter = new ViewPagerAdapter2(getSupportFragmentManager(), getLifecycle());
        myViewPager2.setOffscreenPageLimit(5);
        myViewPager2.setAdapter(myAdapter);

        new TabLayoutMediator(tabLayout, myViewPager2, (tab, position) -> tab.setText(labels[position])).attach();

        // Registramos un callback para guardar la última pestaña visitada (que no sea Salir)
        myViewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                // Si la posición no es la 7 (Salir ahora es la séptima tras ocultar dos), la guardamos
                if (position != 7) {
                    viewModel.setLastTab(position);
                }
            }
        });
    }
}
