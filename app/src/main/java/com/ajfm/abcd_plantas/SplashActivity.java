package com.ajfm.abcd_plantas;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.ajfm.abcd_plantas.modelos.*;
import java.util.ArrayList;
import java.util.List;

public class SplashActivity extends AppCompatActivity {
    // Variables estáticas para compatibilidad con código antiguo
    public static List<planta> allPlantasTotal = new ArrayList<>();
    public static List<planta> allPlantasUsar = new ArrayList<>();
    public static List<familia> allFamiliasClaves = new ArrayList<>();
    public static List<grupo> allGrupos = new ArrayList<>();
    public static List<familia_unificada> allFamUnificadas = new ArrayList<>();
    public static List<genero> allGeneros = new ArrayList<>();
    public static List<IdsGenero> allGenerosUnic = new ArrayList<>();
    
    // Otros estados globales
    public final static String acero = "Vengo vacio¡¡";
    public static String consultaGlobal = acero;
    public static int idFamiliaGlobalClave = 0;
    public static String nombGeneroGlobal = acero;
    public static int pasadas_ZZ_11 = 0;
    public static final String[] divisiones = new String[]{"Clave General", "Pteridophyta", "Gymnospermae", "Angiospermae"};
    public static android.database.sqlite.SQLiteDatabase todasPlantas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Es importante que el usuario sepa que la app está trabajando
        Toast.makeText(this, "Preparando base de datos botánica...", Toast.LENGTH_SHORT).show();

        PlantasRepository repo = PlantasRepository.getInstance();
        repo.init(this, () -> {
            Log.d("splash", "Repositorio listo. Sincronizando listas...");
            
            // Sincronización de campos estáticos
            allPlantasTotal.clear(); allPlantasTotal.addAll(repo.allPlantas);
            allPlantasUsar.clear(); allPlantasUsar.addAll(repo.allPlantas);
            allFamUnificadas.clear(); allFamUnificadas.addAll(repo.allFamUnificadas);
            allGeneros.clear(); allGeneros.addAll(repo.allGeneros);
            allGenerosUnic.clear(); allGenerosUnic.addAll(repo.allGenerosUnic);
            allFamiliasClaves.clear(); allFamiliasClaves.addAll(repo.allFamiliasClaves);
            allGrupos.clear(); allGrupos.addAll(repo.allGrupos);
            
            // Abrimos la base de datos para el resto de la app
            try {
                com.ajfm.abcd_plantas.adaptadores.Plantas_DB_HELPER helper = new com.ajfm.abcd_plantas.adaptadores.Plantas_DB_HELPER(this);
                todasPlantas = helper.getReadableDatabase();
            } catch (Exception e) {
                Log.e("splash", "No se pudo abrir la DB para uso global: " + e.getMessage());
            }

            Log.d("splash", "Sincronización terminada. Iniciando MainActivity.");
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        });
    }
}
