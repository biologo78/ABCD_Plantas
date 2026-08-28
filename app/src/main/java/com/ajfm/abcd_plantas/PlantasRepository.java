package com.ajfm.abcd_plantas;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.ajfm.abcd_plantas.adaptadores.Plantas_DB_HELPER;
import com.ajfm.abcd_plantas.modelos.*;
import java.util.ArrayList;
import java.util.List;

public class PlantasRepository {
    private static PlantasRepository instance;
    public final List<planta> allPlantas = new ArrayList<>();
    public final List<familia_unificada> allFamUnificadas = new ArrayList<>();
    public final List<genero> allGeneros = new ArrayList<>();
    public final List<IdsGenero> allGenerosUnic = new ArrayList<>();
    public final List<familia> allFamiliasClaves = new ArrayList<>();
    public final List<grupo> allGrupos = new ArrayList<>();
    public final List<especiesUnicas> allEspeciesUnicas = new ArrayList<>();

    private PlantasRepository() {}

    public static synchronized PlantasRepository getInstance() {
        if (instance == null) instance = new PlantasRepository();
        return instance;
    }

    public void init(Context context, Runnable onComplete) {
        if (!allFamUnificadas.isEmpty()) {
            if (onComplete != null) onComplete.run();
            return;
        }

        new Thread(() -> {
            try {
                Log.d("repo", "Iniciando carga de DB...");
                Plantas_DB_HELPER helper = new Plantas_DB_HELPER(context);
                SQLiteDatabase db = helper.getWritableDatabase();

                // 1. Familias Unificadas
                Cursor cFU = db.rawQuery("Select * from Familias_unificadas order by id", null);
                if (cFU.moveToFirst()) {
                    do {
                        allFamUnificadas.add(new familia_unificada(
                            cFU.getInt(0), cFU.getString(1), cFU.getString(2), cFU.getInt(3),
                            cFU.getInt(4), cFU.getInt(5), cFU.getInt(6), cFU.getInt(7),
                            cFU.getInt(8), cFU.getInt(9), cFU.getString(10), cFU.getString(11), cFU.getInt(12)));
                    } while (cFU.moveToNext());
                }
                cFU.close();

                // 2. Generos Unicos (Para Spinners) - CORREGIDO ÍNDICES
                Cursor cGU = db.rawQuery("Select Id, idFuc, Nombre_Genero, Nombre_Familia, Nombre_Grupo, figura, " +
                        "lamina, Estado_Observ, Descripcion, Id_en_su_tabla, numTabla from AABB_Generos_unidos_4 order by Nombre_Familia, Nombre_Genero", null);
                if (cGU.moveToFirst()) {
                    do {
                        allGenerosUnic.add(new IdsGenero(
                            cGU.getLong(0), cGU.getLong(1), cGU.getString(2),
                                cGU.getString(3),
                            cGU.getString(4), cGU.getString(5), cGU.getString(6), cGU.getString(7),
                            cGU.getString(8), cGU.getLong(9), cGU.getInt(10)));
                    } while (cGU.moveToNext());
                }
                cGU.close();
                Log.d("repo", "Cargados " + allGenerosUnic.size() + " géneros únicos");

                // 3. Generos Totales
                Cursor cG = db.rawQuery("SELECT * from Generos", null);
                if (cG.moveToFirst()) {
                    do {
                        allGeneros.add(new genero(cG.getInt(0), cG.getInt(1),
                                cG.getString(2), cG.getString(3), cG.getString(4),
                                cG.getString(5), cG.getString(6), cG.getInt(7),
                                cG.getString(8), cG.getInt(9)));
                    } while (cG.moveToNext());
                }
                cG.close();

                // 4. Plantas
                Cursor cP = db.rawQuery("Select * from Planta", null);
                if (cP.moveToFirst()) {
                    do {
                        allPlantas.add(new planta(cP.getInt(0), cP.getInt(1), cP.getString(2), cP.getString(3), cP.getString(4), cP.getString(5), cP.getInt(6), cP.getInt(7), cP.getInt(8), cP.getInt(9), cP.getInt(10), cP.getString(11), cP.getString(12), 0, 0, cP.getInt(13), cP.getString(14), cP.getInt(15)));
                    } while (cP.moveToNext());
                }
                cP.close();

                if (onComplete != null) new android.os.Handler(android.os.Looper.getMainLooper()).post(onComplete);
            } catch (Exception e) {
                Log.e("repo", "Error carga: " + e.getMessage());
                if (onComplete != null) new android.os.Handler(android.os.Looper.getMainLooper()).post(onComplete);
            }
        }).start();
    }

    public List<String> getFamiliasTodas() {
        List<String> res = new ArrayList<>();
        for (familia_unificada fu : allFamUnificadas) {
            if (fu.getFamili1() != null && !fu.getFamili1().trim().isEmpty()) {
                res.add(fu.getFamili1());
            }
        }
        return res;
    }

    private String normalizeName(String value) {
        if (value == null) return "";
        String s = value.trim();
        // remove leading non-word characters and collapse spaces
        s = s.replaceAll("^\\W+", "");
        s = s.replaceAll("\\s+", " ");
        // remove diacritics (accents)
        s = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        // keep only letters and spaces
        s = s.replaceAll("[^\\p{L}\\s]", "");
        s = s.toLowerCase();
        return s;
    }

    public int idFUnificadas (String nombreFamilia){
        if (nombreFamilia == null || nombreFamilia.trim().isEmpty()) return -1;
        for (familia_unificada fu : allFamUnificadas) {
            if (matchesNormalized(fu.getFamili1(), nombreFamilia) || 
                matchesNormalized(fu.getFamili2(), nombreFamilia)) {
                return fu.getId_FUClav();
            }
        }
        return -1;
    }

    public String getDivisionDeFamilia(String nombreFamilia) {
        if (nombreFamilia == null || nombreFamilia.trim().isEmpty()) return "";
        for (familia_unificada fu : allFamUnificadas) {
            if (matchesNormalized(fu.getFamili1(), nombreFamilia) ||
                    matchesNormalized(fu.getFamili2(), nombreFamilia)) {
                return fu.getClava_estado();
            }
        }
        return "";
    }

    public IdsGenero getTaxonomiaDeGenero(String nombreGenero) {
        if (nombreGenero == null || nombreGenero.trim().isEmpty()) return null;
        for (IdsGenero g : allGenerosUnic) {
            if (matchesNormalized(g.getNombreGenero(), nombreGenero)) {
                return g;
            }
        }
        return null;
    }
    /**
     * Compara dos cadenas de forma robusta: normaliza (quita acentos, signos, espacios) y
     * considera igual si una contiene a la otra o son exactamente iguales.
     */
    private boolean matchesNormalized(String a, String b) {
        if (a == null || b == null) return false;
        String na = normalizeName(a);
        String nb = normalizeName(b);
        if (na.isEmpty() || nb.isEmpty()) return false;
        if (na.equals(nb)) return true;
        if (na.contains(nb) || nb.contains(na)) return true;
        return false;
    }

    public List<String> getFamiliasPorDivision(String division) {
        List<String> res = new ArrayList<>();
        if (division == null || division.trim().isEmpty()) return res;
        String divisionNorm = normalizeName(division);
        for (familia_unificada fu : allFamUnificadas) {
            String estado = fu.getClava_estado();
            if (estado != null && matchesNormalized(estado, division)
                    && fu.getFamili1() != null && !fu.getFamili1().trim().isEmpty()) {
                res.add(fu.getFamili1());
            }
        }
        return res;
    }

    public List<String> getGenerosTodos() {
        List<String> res = new ArrayList<>();
        for (IdsGenero g : allGenerosUnic) {
            if (g.getNombreGenero() != null && !g.getNombreGenero().trim().isEmpty()) {
                res.add(g.getNombreGenero());
            }
        }
        return res;
    }

    public List<String> getGenerosPorFamilia(String nombreFamilia) {
        List<String> res = new ArrayList<>();
        if (nombreFamilia == null || nombreFamilia.trim().isEmpty()) return res;
        String familiaNorm = normalizeName(nombreFamilia);
        for (IdsGenero g : allGenerosUnic) {
            if (g.getNombreFamilia() != null && matchesNormalized(g.getNombreFamilia(), nombreFamilia)
                    && g.getNombreGenero() != null && !g.getNombreGenero().trim().isEmpty()) {
                res.add(g.getNombreGenero());
            }
        }
        return res;
    }
}
