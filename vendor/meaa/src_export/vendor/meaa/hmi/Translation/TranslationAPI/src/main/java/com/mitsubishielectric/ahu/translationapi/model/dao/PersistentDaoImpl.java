/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.translationapi.model.entity.Persistent;

import java.util.ArrayList;
import java.util.List;


/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public abstract class PersistentDaoImpl<T extends Persistent> extends BasicDaoImpl implements PersistentDao<T> {

    protected final Context mContext;
    protected final Uri mUri;



    public PersistentDaoImpl(Context context, ContentResolver contentResolver) {
        super(contentResolver == null ? context.getContentResolver() : contentResolver);
        mContext = context;
        mUri = getUri();
    }

    public int add(T persistent) {
        return add(mUri, prepareToSave(persistent));
    }

    public int update(T persistent) {
        String selection = "id=?";
        String[] selectionArgs = new String[]{String.valueOf(persistent.getId())};
        return update(mUri, prepareToSave(persistent), selection, selectionArgs);
    }

    public int delete(T persistent) {
        String selection = "id=?";
        String[] selectionArgs = new String[]{String.valueOf(persistent.getId())};
        return delete(mUri, selection, selectionArgs);
    }

    public int delete(int persistentId) {
        String selection = "id=?";
        String[] selectionArgs = new String[]{String.valueOf(persistentId)};
        return delete(mUri, selection, selectionArgs);
    }

    public int getCount() {
        int result;
        String[] projection = new String[] {"id"};
        Cursor cursor = query(mUri, projection, null, null, null);
        result = cursor.getCount();
        return result;
    }

    public T read(int id) {
        T persistent = null;
        String selection = "id=?";
        String[] selectionArgs = new String[]{String.valueOf(id)};
        Cursor cursor = query(mUri, null, selection, selectionArgs, null);
        try {
            if (cursor.moveToFirst()) {
                persistent = prepareToRead(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return persistent;
    }

    @NonNull
    public List<T> getAllRecords() {
        return getAllRecordsSortedById(null);
    }

    @NonNull
    @Override
    public List<T> getAllRecordsSortedById(@Ordering String orderById) {
        List<T> records = new ArrayList<>();
        String sortOrder = orderById == null ? null : "id " + orderById;
        Cursor cursor = query(mUri, null, null, null, sortOrder);
        try {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    T record = prepareToRead(cursor);
                    records.add(record);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return records;
    }

    protected abstract T prepareToRead(Cursor cursor);

    protected abstract ContentValues prepareToSave(T persistent);

    protected abstract Uri getUri();
}
