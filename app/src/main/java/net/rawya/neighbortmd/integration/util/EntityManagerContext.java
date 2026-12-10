package net.rawya.neighbortmd.integration.util;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import net.rawya.neighbortmd.integration.db.to.entity.NoiseDataTO;
import net.rawya.neighbortmd.integration.db.to.entity.NoiseTO;
import net.rawya.neighbortmd.integration.db.util.NeighbortmdSQLiteOpenHelper;

import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author:$
 * $Revision: $
 * $Date:  $
 *
 * Description: $RCSfile: $
 * </pre>
 */

public class EntityManagerContext {

    private static final String LOG_TAG = EntityManagerContext.class.getName();
    public static final CircularFifoQueue entityQueue = new CircularFifoQueue();

    // public EntityManagerContext() {
    //     super("EntityManagerContext");
    //}

    public static synchronized void close() {
        SQLiteDatabase db = NeighbortmdSQLiteOpenHelper.getDatabase();
        //db.close();
    }

    public static <E> E find(E to) {
        SQLiteDatabase db = NeighbortmdSQLiteOpenHelper.getDatabase();
        E retTO = to;

        if (to instanceof NoiseTO) {
            NoiseTO srcNoiseTO = (NoiseTO) to;
            Cursor cursor = db.rawQuery("select ROWID, * from noise where 1=1 and noise_id=? order by noise_id", new String[]{String.valueOf(srcNoiseTO.getNoiseId())});
            while (cursor.moveToNext()) {
                long rowid = cursor.getLong(0);
                Log.d(LOG_TAG, "rowid: " + cursor.getLong(0));
                Log.d(LOG_TAG, "noise_id: " + cursor.getLong(1));
                Log.d(LOG_TAG, "noise_timestamp: " + new Timestamp(cursor.getLong(2)));
                Log.d(LOG_TAG, "pattern: " + cursor.getInt(3));
                Log.d(LOG_TAG, "----");

                srcNoiseTO.setNoiseId(cursor.getLong(1));
                srcNoiseTO.setNoiseTimestamp(new Timestamp(cursor.getLong(2)));
                srcNoiseTO.setPattern(BooleanUtils.toBoolean(cursor.getInt(3)));
                srcNoiseTO.setNoiseDataTOs(new LinkedHashSet<NoiseDataTO>());

                Cursor subCursor = db.rawQuery("select * from noise_data where noise_id=?", new String[]{String.valueOf(rowid)});
                while (subCursor.moveToNext()) {
                    Log.d(LOG_TAG, "sample: " + subCursor.getShort(2));

                    NoiseDataTO srcNoiseDataTO = new NoiseDataTO();
                    srcNoiseTO.getNoiseDataTOs().add(srcNoiseDataTO);

                    srcNoiseDataTO.setNoiseId(rowid);
                    srcNoiseDataTO.setSample(subCursor.getShort(2));
                }
                Log.d(LOG_TAG, "----");
            }

            cursor.close();
        }

        return to;
    }

    public static <E> List<E> query(E to) {
        SQLiteDatabase db = NeighbortmdSQLiteOpenHelper.getDatabase();

        List<E> retTOs = new ArrayList();

        if (to instanceof NoiseTO) {
            Cursor cursor = db.rawQuery("select ROWID, * from noise where 1=1 order by noise_id", null);
            while (cursor.moveToNext()) {
                NoiseTO retNoiseTO = new NoiseTO();
                retTOs.add((E) retNoiseTO);

                long rowid = cursor.getLong(0);
                Log.d(LOG_TAG, "rowid: " + cursor.getLong(0));
                Log.d(LOG_TAG, "noise_id: " + cursor.getLong(1));
                Log.d(LOG_TAG, "noise_timestamp: " + new Timestamp(cursor.getLong(2)));
                Log.d(LOG_TAG, "pattern: " + cursor.getInt(3));
                Log.d(LOG_TAG, "----");

                retNoiseTO.setNoiseId(cursor.getLong(1));
                retNoiseTO.setNoiseTimestamp(new Timestamp(cursor.getLong(2)));
                retNoiseTO.setPattern(BooleanUtils.toBoolean(cursor.getInt(3), 1, 0));
                ///Cursor subCursor = db.rawQuery("select * from noise_data where noise_id=?", new String[]{String.valueOf(rowid)});
                //while (subCursor.moveToNext()) {
                //    Log.d(LOG_TAG, "sample: " + subCursor.getShort(2));
                //}
                //Log.d(LOG_TAG, "----");
            }

            cursor.close();
        }

        return retTOs;
    }

    public static void merge(Object to) {
        // write to database
        SQLiteDatabase db = NeighbortmdSQLiteOpenHelper.getDatabase();

        if (to instanceof NoiseTO) {
            NoiseTO srcNoiseTO = (NoiseTO) to;

            if (true) {
                Log.d(LOG_TAG, "srcNoiseTO.getNoiseId: " + srcNoiseTO.getNoiseId());
                Log.d(LOG_TAG, "srcNoiseTO.getNoiseTimestamp: " + (null == srcNoiseTO.getNoiseTimestamp() ? "null" : srcNoiseTO.getNoiseTimestamp()));
                Log.d(LOG_TAG, "srcNoiseTO.isPattern: " + srcNoiseTO.isPattern());
            }

            if (null == srcNoiseTO.getNoiseTimestamp()) {
                srcNoiseTO.setNoiseTimestamp(new Timestamp(System.currentTimeMillis()));
            }

            ContentValues contentValues = new ContentValues();
            contentValues.put("noise_timestamp", srcNoiseTO.getNoiseTimestamp().getTime());
            contentValues.put("pattern", BooleanUtils.toInteger(srcNoiseTO.isPattern(), 1, 0));

            if (null == srcNoiseTO.getNoiseId()) {

                // insert a valid row into your table
                long rowId = db.insert("noise", null, contentValues);

                if (false) {
                    Log.d(LOG_TAG, "srcNoiseTO.getNoiseDataTOs: " + (null == srcNoiseTO || null == srcNoiseTO.getNoiseDataTOs() ? "is null."
                            : ToStringBuilder.reflectionToString(srcNoiseTO.getNoiseDataTOs(), ToStringStyle.MULTI_LINE_STYLE)));
                }

                for (NoiseDataTO srcNoiseDataTO : (null == srcNoiseTO.getNoiseDataTOs() ? new HashSet<NoiseDataTO>() : srcNoiseTO.getNoiseDataTOs())) {
                    ContentValues values = new ContentValues();
                    values.put("noise_id", rowId);
                    values.put("sample", new Short(srcNoiseDataTO.getSample()));

                    //Log.d(LOG_TAG, "insert noise_data: " + srcNoiseDataTO.getSample());
                    long rowId2 = db.insert("noise_data", null, values);
                }

            } else {

                // String table, ContentValues values, String whereClause, String[] whereArgs
                //db.update("noise", contentValues, "noise_id=?", new String[]{Double.toString(srcNoiseTO.getNoiseId())});
                db.update("noise", contentValues, "noise_id=?", new String[]{Double.toString(srcNoiseTO.getNoiseId())});
            }
        }
    }
}
