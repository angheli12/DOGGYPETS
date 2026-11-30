package com.ANG.doggypets;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HistorialDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "doggypets_local.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_HISTORIAL = "historial_dispensacion";
    public static final String COL_ID = "id_dispensacion";
    public static final String COL_FECHA_HORA = "fecha_hora_ms";
    public static final String COL_GRAMOS = "gramos";

    public HistorialDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_HISTORIAL + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_FECHA_HORA + " INTEGER NOT NULL, "
                + COL_GRAMOS + " REAL NOT NULL"
                + ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORIAL);
        onCreate(db);
    }

    // CREATE
    public long insertarHistorial(Date fechaHora, float gramos) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        long ms = fechaHora != null ? fechaHora.getTime() : System.currentTimeMillis();
        values.put(COL_FECHA_HORA, ms);
        values.put(COL_GRAMOS, gramos);
        long idInsertado = db.insert(TABLE_HISTORIAL, null, values);
        db.close();
        return idInsertado;
    }

    // READ (todos)
    public List<Historial> obtenerTodos() {
        List<Historial> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_HISTORIAL,
                new String[]{COL_ID, COL_FECHA_HORA, COL_GRAMOS},
                null,
                null,
                null,
                null,
                COL_FECHA_HORA + " DESC"
        );

        if (cursor.moveToFirst()) {
            int idxId = cursor.getColumnIndexOrThrow(COL_ID);
            int idxFecha = cursor.getColumnIndexOrThrow(COL_FECHA_HORA);
            int idxGramos = cursor.getColumnIndexOrThrow(COL_GRAMOS);

            do {
                int id = cursor.getInt(idxId);
                Date fecha = new Date(cursor.getLong(idxFecha));
                float gramos = cursor.getFloat(idxGramos);
                lista.add(new Historial(id, fecha, gramos));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return lista;
    }

    // READ (por ID)
    public Historial obtenerPorId(int idDispensacion) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_HISTORIAL,
                new String[]{COL_ID, COL_FECHA_HORA, COL_GRAMOS},
                COL_ID + " = ?",
                new String[]{String.valueOf(idDispensacion)},
                null,
                null,
                null
        );

        Historial item = null;
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
            Date fecha = new Date(cursor.getLong(cursor.getColumnIndexOrThrow(COL_FECHA_HORA)));
            float gramos = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_GRAMOS));
            item = new Historial(id, fecha, gramos);
        }

        cursor.close();
        db.close();
        return item;
    }

    // UPDATE
    public int actualizarHistorial(Historial historial) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        long ms = historial.getFecha_hora() != null
                ? historial.getFecha_hora().getTime()
                : System.currentTimeMillis();
        values.put(COL_FECHA_HORA, ms);
        values.put(COL_GRAMOS, historial.getGramos());

        int filasAfectadas = db.update(
                TABLE_HISTORIAL,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(historial.getId_dispensacion())}
        );
        db.close();
        return filasAfectadas;
    }

    // DELETE
    public int eliminarHistorial(int idDispensacion) {
        SQLiteDatabase db = getWritableDatabase();
        int filasEliminadas = db.delete(
                TABLE_HISTORIAL,
                COL_ID + " = ?",
                new String[]{String.valueOf(idDispensacion)}
        );
        db.close();
        return filasEliminadas;
    }
}