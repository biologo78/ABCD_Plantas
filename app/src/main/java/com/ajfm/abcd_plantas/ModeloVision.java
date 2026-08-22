package com.ajfm.abcd_plantas;

import static android.app.ProgressDialog.show;
import static android.widget.Toast.LENGTH_LONG;

import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ajfm.abcd_plantas.modelos.*;
import java.util.ArrayList;
import java.util.List;
import static com.ajfm.abcd_plantas.SplashActivity.divisiones;

import kotlin.collections.ArrayDeque;

public class ModeloVision extends ViewModel {
    public ModeloVision() {
        // Este log imprimirá la dirección de memoria exacta del ViewModel
        android.util.Log.d("TEST_VM", "Instancia ViewModel creada: " + System.identityHashCode(this));
    }
    private final MutableLiveData<List<String>> opcionesFiltradas = new MutableLiveData<>();
    public LiveData<List<String>> getOpcionesFiltradas() { return opcionesFiltradas; }

    private final MutableLiveData<List<String>> familiasFiltradas = new MutableLiveData<>();
    public LiveData<List<String>> getFamiliasFiltradas() {return familiasFiltradas;}
    private final MutableLiveData<List<String>> generosFiltrados = new MutableLiveData<>();
    public LiveData<List<String>> getGenerosFiltrados() { return generosFiltrados; }

    private final MutableLiveData<List<genero>> allGeneros = new MutableLiveData<>();
    public LiveData<List<genero>> getAllGeneros() { return allGeneros; }

    private final MutableLiveData<planta> plantaSeleccionada = new MutableLiveData<>();
    public LiveData<planta> getPlantaSeleccionada() { return plantaSeleccionada; }
    public void setPlantaSeleccionada(planta p) { plantaSeleccionada.setValue(p); }

    // Variables de estado
    private final MutableLiveData<String> muttextSelectD = new MutableLiveData<>("");
    private final MutableLiveData<String> muttextSelectF = new MutableLiveData<>("");
    private final MutableLiveData<String> muttextSelectG = new MutableLiveData<>("");
    private final MutableLiveData<Integer> mutnumSelect = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> origen = new MutableLiveData<>(0);
    private final MutableLiveData<String> consuIni = new MutableLiveData<>("");
    private final MutableLiveData<List<criterioGeneral>> tcritSelect2 = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Integer>> tfines = new MutableLiveData<>(new ArrayList<>());

    public MutableLiveData<String> pieFig = new MutableLiveData<>("");
    public MutableLiveData<String> pieLam = new MutableLiveData<>("");
    public MutableLiveData<Integer> resIdFig = new MutableLiveData<>(0);
    public MutableLiveData<Integer> resIdLam = new MutableLiveData<>(0);

    // Getters
    public LiveData<String> getmuttextSelectD() { return muttextSelectD; }
    public LiveData<String> getmuttextSelectF() { return muttextSelectF; }
    public LiveData<String> getmuttextSelectG() { return muttextSelectG; }
    public LiveData<Integer> getmutnumSelect() { return mutnumSelect; }
    public LiveData<Integer> getOrigen() { return origen; }
    public LiveData<String> getConsuIni() { return consuIni; }
    public LiveData<List<criterioGeneral>> getTcritSelect2() { return tcritSelect2; }
    public LiveData<List<Integer>> gettfines() { return tfines; }
    public LiveData<String> getPieFig() { return pieFig; }
    public LiveData<String> getPieLam() { return pieLam; }
    public LiveData<Integer> getResIdFig() { return resIdFig; }
    public LiveData<Integer> getResIdLam() { return resIdLam; }

    // Setters
    public void setmuttextSelectD(String v) {
        if (v == null) return;
        String t = v.trim();
        if (t.isEmpty()) {
            android.util.Log.d("VM_DBG","ModeloVision: ignored empty setmuttextSelectD");
            return;
        }
        android.util.Log.d("VM_DBG","ModeloVision: setmuttextSelectD='"+t+"'");
        muttextSelectD.setValue(t);
    }

    public void setmuttextSelectF(String v) {
        if (v == null) return;
        String t = v.trim();
        if (t.isEmpty()) {
            android.util.Log.d("VM_DBG","ModeloVision: ignored empty setmuttextSelectF");
            return;
        }
        android.util.Log.d("VM_DBG","ModeloVision: setmuttextSelectF='"+t+"'");
        muttextSelectF.setValue(t);
    }

    public void setmuttextSelectG(String v) {
        if (v == null) return;
        String t = v.trim();
        if (t.isEmpty()) {
            android.util.Log.d("VM_DBG","ModeloVision: ignored empty setmuttextSelectG");
            return;
        }
        android.util.Log.d("VM_DBG","ModeloVision: setmuttextSelectG='"+t+"'");
        muttextSelectG.setValue(t);
    }

    public void setmutnumSelect(int v) {
        Integer cur = mutnumSelect.getValue();
        if (v <= 0) {
            android.util.Log.d("VM_DBG","ModeloVision: ignored non-positive setmutnumSelect="+v);
            return;
        }
        // Ignore regressions to a smaller positive value unless current is null or zero
        if (cur != null && cur > 0 && v < cur) {
            android.util.Log.d("VM_DBG","ModeloVision: ignored smaller setmutnumSelect="+v+" current="+cur);
            return;
        }
        if (cur != null && cur == v) return;
        android.util.Log.d("VM_DBG","ModeloVision: setmutnumSelect="+v);
        mutnumSelect.setValue(v);
    }
    public void setOrigen(int v) { origen.setValue(v); }
    public void setConsuIni(String v) { consuIni.setValue(v); }
    public void setTcritSelect2(List<criterioGeneral> v) { tcritSelect2.setValue(v); }
    public void settfines(List<Integer> v) { tfines.setValue(v); }
    public void setPieFig(String v) { pieFig.setValue(v); }
    public void setPieLam(String v) { pieLam.setValue(v); }
    public void setresIdFig(int v) { resIdFig.setValue(v); }
    public void setresIdLam(int v) { resIdLam.setValue(v); }
    public void setAllGeneros(List<genero> v) { allGeneros.setValue(v); }

    public void obtenerOpcionesAsync(int t) {
        obtenerOpcionesAsync(t, null);
    }

    public void obtenerOpcionesAsync(int t, String division) {
        new Thread(() -> {
            List<String> resList = new ArrayList<>();
            PlantasRepository repo = PlantasRepository.getInstance();
            Log.d("vm", "obtenerOpcionesAsync: t=" + t + ", division=" + division);

            switch (t) {
                case 1:
                    for (String d : divisiones) {
                        if (d != null && !d.trim().isEmpty()) resList.add(d);
                    }
                    break;
                case 16:
                    if (division == null || division.trim().isEmpty()) {
                        resList.addAll(repo.getFamiliasTodas());
                    } else {
                        resList.addAll(repo.getFamiliasPorDivision(division));
                    }
                    Log.d("vm", "familiasFiltradas size=" + resList.size());
                    familiasFiltradas.postValue(resList);
                    opcionesFiltradas.postValue(resList);
                    return;
                case 32:
                    resList.addAll(repo.getGenerosTodos());
                    Log.d("vm", "generosFiltrados size=" + resList.size());
                    // Post to generosFiltrados so fragments observing genres receive the list
                    generosFiltrados.postValue(resList);
                    return;
                default:
                    break;
            }

            Log.d("vm", "Posteando " + resList.size() + " opciones");
            opcionesFiltradas.postValue(resList);
        }).start();
    }

    public void obtenerGenerosPorFamiliaAsync(String nombreFamilia) {
        new Thread(() -> {
            List<String> resList = new ArrayList<>();
            PlantasRepository repo = PlantasRepository.getInstance();
            if (nombreFamilia != null && !nombreFamilia.trim().isEmpty()) {
                resList.addAll(repo.getGenerosPorFamilia(nombreFamilia));
            }
            generosFiltrados.postValue(resList);
        }).start();
    }

    public void cargarCriteriosAsync(SQLiteDatabase db, String q, android.content.Context ctx) {
        new Thread(() -> {
            List<criterioGeneral> list = new ArrayList<>();
            try {
                android.database.Cursor c = db.rawQuery(q, null);
                if (c.moveToFirst()) {
                    do {
                        list.add(new criterioGeneral(c.getInt(0),
                        c.getInt(1), c.getInt(2), c.getInt(3),
                        c.getString(4), c.getString(5), c.getString(6),
                        c.getString(7), c.getString(8), c.getInt(9),
                        c.getString(10), c.getInt(11), c.getString(12),
                        c.getString(13), c.getString(14), c.getString(15),
                        c.getInt(16), c.getInt(17))); }
                    while (c.moveToNext()); }
                c.close();
            } catch(Exception e) {
                Log.d("vm", "Error cargando criterios: " + e.getMessage());
            }
            criteriosCargados.postValue(list);
        }).start();
    }

    private final MutableLiveData<List<criterioGeneral>> criteriosCargados = new MutableLiveData<>();
    public LiveData<List<criterioGeneral>> getCriteriosCargados() { return criteriosCargados; }

    private final MutableLiveData<List<planta>> resultadosBusqueda = new MutableLiveData<>();
    public LiveData<List<planta>> getResultadosBusqueda() { return resultadosBusqueda; }
    public void realizarBusquedaAsync(SQLiteDatabase db, String q, android.content.res.Resources r, String pkg) {
        new Thread(() -> {
            List<planta> resList = new ArrayList<>();
            try {
                android.database.Cursor c = db.rawQuery(q, null);
                if (c.moveToFirst()) {
                    do {
                        String nA = c.getString(11); String nB = c.getString(12);
                        if (nA != null && nA.length() > 4) nA = nA.substring(0, nA.length() - 4);
                        if (nB != null && nB.length() > 4) nB = nB.substring(0, nB.length() - 4);
                        int rA = r.getIdentifier(nA, "drawable", pkg);
                        int rB = r.getIdentifier(nB, "drawable", pkg);
                        if (rA == 0) rA = r.getIdentifier("flora/0", "drawable", pkg);
                        resList.add(new planta(c.getInt(0), c.getInt(1), c.getString(2), c.getString(3), c.getString(4), c.getString(5), c.getInt(6), c.getInt(7), c.getInt(8), c.getInt(9), c.getInt(10), c.getString(11), c.getString(12), rA, rB != 0 ? rB : rA, c.getInt(13), c.getString(14), c.getInt(15)));
                    } while (c.moveToNext());
                }
                c.close();
            } catch(Exception e) {}
            resultadosBusqueda.postValue(resList);
        }).start();
    }

    public interface QueryCallback<T> { void onResult(List<T> res); }
    public void getFigurasAsync(SQLiteDatabase db, String q, QueryCallback<figura> cb) {
        new Thread(() -> {
            List<figura> res = new ArrayList<>();
            try {
                android.database.Cursor c = db.rawQuery(q, null);
                if (c.moveToFirst()) { do { res.add(new figura(c.getInt(0), c.getInt(1), c.getString(2), c.getString(3))); } while (c.moveToNext()); }
                c.close();
            } catch(Exception e) {}
            new Handler(Looper.getMainLooper()).post(() -> cb.onResult(res));
        }).start();
    }

    public void getLaminasAsync(SQLiteDatabase db, String q, QueryCallback<lamina> cb) {
        new Thread(() -> {
            List<lamina> res = new ArrayList<>();
            try {
                android.database.Cursor c = db.rawQuery(q, null);
                if (c.moveToFirst()) { do { res.add(new lamina(c.getInt(0), c.getInt(1), c.getString(2), c.getString(3), c.getInt(5))); } while (c.moveToNext()); }
                c.close();
            } catch(Exception e) {}
            new Handler(Looper.getMainLooper()).post(() -> cb.onResult(res));
        }).start();
    }

    public void getEspeciesUnicasAsync(SQLiteDatabase db, String q, QueryCallback<especiesUnicas> cb) {
        new Thread(() -> {
            List<especiesUnicas> res = new ArrayList<>();
            try {
                android.database.Cursor c = db.rawQuery(q, null);
                if (c.moveToFirst()) { do { res.add(new especiesUnicas(c.getLong(0), c.getLong(1), c.getString(2), c.getString(3), c.getString(4), c.getString(5), c.getString(6), c.getString(7), c.getString(8), c.getString(9), c.getLong(10), c.getInt(11))); } while (c.moveToNext()); }
                c.close();
            } catch(Exception e) {}
            new Handler(Looper.getMainLooper()).post(() -> cb.onResult(res));
        }).start();
    }

    public void getGenerosUnicosAsync(SQLiteDatabase db, String q, QueryCallback<IdsGenero> cb) {
        new Thread(() -> {
            List<IdsGenero> res = new ArrayList<>();
            try {
                android.database.Cursor c = db.rawQuery(q, null);
                if (c.moveToFirst()) { do { res.add(new IdsGenero(c.getLong(0), c.getLong(1), c.getString(2), c.getString(3), c.getString(4), c.getString(5), c.getString(6), c.getString(7), c.getString(8), c.getLong(9), c.getInt(10))); } while (c.moveToNext()); }
                c.close();
            } catch(Exception e) {}
            new Handler(Looper.getMainLooper()).post(() -> cb.onResult(res));
        }).start();
    }
}
