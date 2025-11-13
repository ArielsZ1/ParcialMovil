package com.example.formulario;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "AppDatabase.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla de usuarios
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "user_id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";

    // Tabla de registros
    private static final String TABLE_RECORDS = "records";
    private static final String COLUMN_RECORD_ID = "record_id";
    private static final String COLUMN_RECORD_TEXT = "record_text";
    private static final String COLUMN_RECORD_USER = "user";
    private static final String COLUMN_CREATED_AT = "created_at";

    // SQL para crear tablas
    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + "("
                    + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_USERNAME + " TEXT UNIQUE,"
                    + COLUMN_PASSWORD + " TEXT"
                    + ")";

    private static final String CREATE_TABLE_RECORDS =
            "CREATE TABLE " + TABLE_RECORDS + "("
                    + COLUMN_RECORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_RECORD_TEXT + " TEXT,"
                    + COLUMN_RECORD_USER + " TEXT,"
                    + COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP"
                    + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_RECORDS);
        insertDefaultUser(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDS);
        onCreate(db);
    }

    private void insertDefaultUser(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, "usuario");
        values.put(COLUMN_PASSWORD, "123456");
        db.insert(TABLE_USERS, null, values);
    }

    public boolean checkUserCredentials(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();

        return count > 0;
    }

    public boolean insertRecord(String recordText, String user) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_RECORD_TEXT, recordText);
        values.put(COLUMN_RECORD_USER, user);

        long result = db.insert(TABLE_RECORDS, null, values);
        return result != -1;
    }

    public Cursor getAllRecords() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_RECORDS,
                null, null, null, null, null,
                COLUMN_CREATED_AT + " DESC");
    }

    // Método para verificar si la BD existe y mostrar información
    public void checkDatabaseExists(Context context) {
        File dbFile = context.getDatabasePath(DATABASE_NAME);
        Log.d("DATABASE_PATH", "Ruta de la BD: " + dbFile.getAbsolutePath());
        Log.d("DATABASE_EXISTS", "¿Existe la BD? " + dbFile.exists());

        if (dbFile.exists()) {
            Log.d("DATABASE_SIZE", "Tamaño: " + dbFile.length() + " bytes");
        } else {
            Log.d("DATABASE", "La BD aún no se ha creado");
        }

        // Listar todas las bases de datos de la app
        String[] databaseList = context.databaseList();
        Log.d("DATABASE_LIST", "Bases de datos encontradas:");
        for (String dbName : databaseList) {
            Log.d("DATABASE_LIST", "- " + dbName);
        }
    }
}