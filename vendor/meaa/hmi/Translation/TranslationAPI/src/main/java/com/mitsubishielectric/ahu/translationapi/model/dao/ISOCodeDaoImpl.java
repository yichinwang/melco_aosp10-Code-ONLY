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

import com.mitsubishielectric.ahu.translationapi.model.entity.ISOCode;
import com.mitsubishielectric.ahu.translationapi.providers.Constants;

import static com.mitsubishielectric.ahu.translationapi.model.entity.ISOCode.Keys.COUNTRY;
import static com.mitsubishielectric.ahu.translationapi.model.entity.ISOCode.Keys.ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.ISOCode.Keys.LANGUAGE;
import static com.mitsubishielectric.ahu.translationapi.model.entity.ISOCode.Keys.NAME;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public class ISOCodeDaoImpl extends PersistentDaoImpl<ISOCode> implements ISOCodeDao {

    public ISOCodeDaoImpl(Context context, ContentResolver contentResolver) {
        super(context, contentResolver);
    }

    @Override
    protected ISOCode prepareToRead(Cursor cursor) {
        final int id = cursor.getInt(cursor.getColumnIndex(ID));
        final String code = cursor.getString(cursor.getColumnIndex(NAME));
        final String language = cursor.getString(cursor.getColumnIndex(LANGUAGE));
        final String country = cursor.getString(cursor.getColumnIndex(COUNTRY));
        final ISOCode isoCode = new ISOCode(id, code);
        isoCode.setLanguage(language);
        isoCode.setCountry(country);
        return isoCode;
    }

    @Override
    protected ContentValues prepareToSave(ISOCode persistent) {
        ContentValues cv = new ContentValues();
        cv.put(NAME, persistent.getCode());
        cv.put(LANGUAGE, persistent.getLanguage());
        cv.put(COUNTRY, persistent.getCountry());
        return cv;
    }

    @Override
    protected Uri getUri() {
        return Constants.ISO_CODE_URI;
    }

    @Override
    public ISOCode getISOCodeByName(String name) {
        ISOCode isoCode = null;
        String selection = NAME + "=?";
        String[] selectionArgs = new String[]{name};
        Cursor cursor = query(mUri, null, selection, selectionArgs, null);
        try {
            if (cursor != null && cursor.moveToFirst()) {
                isoCode = prepareToRead(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return isoCode;
    }
}
