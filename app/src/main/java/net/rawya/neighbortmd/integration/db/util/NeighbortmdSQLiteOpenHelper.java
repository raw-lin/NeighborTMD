package net.rawya.neighbortmd.integration.db.util;

import android.content.Context;
import android.database.DatabaseErrorHandler;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import net.rawya.neighbortmd.integration.db.to.entity.NoiseDataTO;
import net.rawya.neighbortmd.integration.db.to.entity.NoiseTO;
import net.rawya.neighbortmd.util.AppUtil;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author:$
 * $Revision: $
 * $Date:  $
 *
 * Description: $RCSfile: $
 *
 * cd /data/data/net.rawya.neighbortmd
 *
 * rm /mnt/sdcard/neighbortmd.db-journal
 * rm /mnt/sdcard/neighbortmd.db
 *
 * adb pull /mnt/sdcard/neighbortmd.db
 * </pre>
 */

public class NeighbortmdSQLiteOpenHelper extends SQLiteOpenHelper {

    private static final String LOG_TAG = NeighbortmdSQLiteOpenHelper.class.getName();

    // 資料庫名稱
    // //data/data/net.rawya.neighbortmd/databases/neighbortmd.db
    //public static final String DATABASE_PATH = "/mnt/sdcard/neighbortmd.db";
    public static final String DATABASE_PATH = "neighbortmd.db";
    //public static final String DATABASE_PATH = "/mnt/sdcard/Android/data/data/net.rawya.neighbortmd/databases";

    // 資料庫版本，資料結構改變的時候要更改這個數字，通常是加一
    public static final int VERSION = 1;

    // 資料庫物件，固定的欄位變數
    private static SQLiteDatabase DATABASE;

    private static NeighbortmdSQLiteOpenHelper instance = null;

    // 建構子，在一般的應用都不需要修改
    public NeighbortmdSQLiteOpenHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    // 需要資料庫的元件呼叫這個方法，這個方法在一般的應用都不需要修改
    public NeighbortmdSQLiteOpenHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version, DatabaseErrorHandler errorHandler) {
        super(context, name, factory, version, errorHandler);

        if (NeighbortmdSQLiteOpenHelper.DATABASE == null || !NeighbortmdSQLiteOpenHelper.DATABASE.isOpen()) {
            NeighbortmdSQLiteOpenHelper.DATABASE = new NeighbortmdSQLiteOpenHelper(context, NeighbortmdSQLiteOpenHelper.DATABASE_PATH,
                    null, NeighbortmdSQLiteOpenHelper.VERSION).getWritableDatabase();
        }
    }

    public static SQLiteDatabase getDatabase() {
        return NeighbortmdSQLiteOpenHelper.getDatabase(AppUtil.getContext());
    }

    // 需要資料庫的元件呼叫這個方法，這個方法在一般的應用都不需要修改
    public static SQLiteDatabase getDatabase(Context context) {

        if (NeighbortmdSQLiteOpenHelper.DATABASE == null || !NeighbortmdSQLiteOpenHelper.DATABASE.isOpen()) {
            NeighbortmdSQLiteOpenHelper.DATABASE = //
                    new NeighbortmdSQLiteOpenHelper(context, NeighbortmdSQLiteOpenHelper.DATABASE_PATH,
                            null, NeighbortmdSQLiteOpenHelper.VERSION).getWritableDatabase();

            Log.d(LOG_TAG, "database path: " + context.getDatabasePath(NeighbortmdSQLiteOpenHelper.DATABASE_PATH));
        }

        return NeighbortmdSQLiteOpenHelper.DATABASE;
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        Log.d(LOG_TAG, "sqLiteDatabase onCreate");
        //Reflections reflections = new Reflections("net.rawya.neighbortmd.integration.db.to.entity");

//        List<Class<?>> entities = ClassFinder.getInstance().findClassesInPackage("net.rawya.neighbortmd.integration.db.to.entity");
//
//        for (Class entity : entities) {
//            Log.d(LOG_TAG, "ClassFinder: " + entity);
//        }

        try {
            //Class[] clazzs = NeighbortmdSQLiteOpenHelper.getClasses("net.rawya.neighbortmd.integration.db.to.entity");

            //sqLiteDatabase.execSQL(SqliteSequenceTO.CREATE_TABLE);
            sqLiteDatabase.execSQL(NoiseTO.CREATE_TABLE);
            sqLiteDatabase.execSQL(NoiseDataTO.CREATE_TABLE);
        } catch (Throwable e) {
            Log.e(LOG_TAG, "", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        Log.d(LOG_TAG, "sqLiteDatabase onUpgrade");
        try {
            sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + "noise");

            this.onCreate(sqLiteDatabase);
        } catch (Throwable e) {
            Log.e(LOG_TAG, "", e);
        }
    }

    public static void dropDatabase() {
        Log.d(LOG_TAG, "sqLiteDatabase drop");

        if (true) {
            // drop database
            try {
                AppUtil.getApplication().deleteDatabase(NeighbortmdSQLiteOpenHelper.DATABASE_PATH);
            } catch (Throwable e) {
                Log.e(LOG_TAG, "deleteDatabase failure", e);
            }
        }
    }
}
