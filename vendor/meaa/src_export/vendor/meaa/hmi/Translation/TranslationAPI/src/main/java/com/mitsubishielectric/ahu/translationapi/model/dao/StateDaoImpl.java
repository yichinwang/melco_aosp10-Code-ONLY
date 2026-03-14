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
import android.text.TextUtils;

import com.mitsubishielectric.ahu.translationapi.model.entity.State;
import com.mitsubishielectric.ahu.translationapi.providers.Constants;

import static com.mitsubishielectric.ahu.translationapi.model.entity.State.Keys.ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.State.Keys.NAME;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public class StateDaoImpl extends PersistentDaoImpl<State> implements StateDao {

    public StateDaoImpl(Context context, ContentResolver contentResolver) {
        super(context, contentResolver);
    }

    @Override
    protected State prepareToRead(Cursor cursor) {
        final int id = cursor.getInt(cursor.getColumnIndex(ID));
        final String name = cursor.getString(cursor.getColumnIndex(NAME));
        return new State(id, name);
    }

    @Override
    protected ContentValues prepareToSave(State persistent) {
        ContentValues cv = new ContentValues();
        cv.put(NAME, persistent.getName());
        return cv;
    }

    @Override
    protected Uri getUri() {
        return Constants.STATE_URI;
    }

    @Override
    public State getStateByName(String name) {
        if (TextUtils.isEmpty(name)) return null;
        State state = null;
        String selection = State.Keys.NAME + " =?";
        String[] selectionArgs = new String[]{name};
        Cursor cursor = query(mUri, null, selection, selectionArgs, null);
        try {
            if (cursor != null && cursor.moveToFirst()) {
                state = prepareToRead(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return state;
    }

    @Override
    public State getStateById(int id) {
        State state = null;
        String selection = State.Keys.ID + " =?";
        String[] selectionArgs = new String[]{String.valueOf(id)};
        Cursor cursor = query(mUri, null, selection, selectionArgs, null);
        try {
            if (cursor != null && cursor.moveToFirst()) {
                state = prepareToRead(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return state;
    }
}
