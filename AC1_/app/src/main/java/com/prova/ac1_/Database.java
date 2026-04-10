package com.prova.ac1_;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class Database extends SQLiteOpenHelper {

    static final String DB_NAME = "contatos.db";
    static final int DB_VERSION = 1;
    static final String TABLE_CONTATOS = "contatos";

    static final String COL_ID = "id";
    static final String COL_NOME = "nome";
    static final String COL_TELEFONE = "telefone";
    static final String COL_EMAIL = "email";
    static final String COL_CATEGORIA = "categoria";
    static final String COL_CIDADE = "cidade";
    static final String COL_FAVORITO = "favorito";

    public Database(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE " + TABLE_CONTATOS + " ("
                        + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + COL_NOME + " TEXT NOT NULL, "
                        + COL_TELEFONE + " TEXT NOT NULL, "
                        + COL_EMAIL + " TEXT NOT NULL, "
                        + COL_CATEGORIA + " TEXT NOT NULL, "
                        + COL_CIDADE + " TEXT, "
                        + COL_FAVORITO + " INTEGER NOT NULL DEFAULT 0"
                        + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }
}
