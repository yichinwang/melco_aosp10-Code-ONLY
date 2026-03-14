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
import android.text.TextUtils;

import com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo;
import com.mitsubishielectric.ahu.translationapi.providers.Constants;

import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.APP;
import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.CONTEXT_COMMENTS;
import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.LOCALIZATION_ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.NAME;
import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.REFERENCE_TEXT;
import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.STATE_DETAIL;
import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.STATE_ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.TRANSLATOR_COMMENTS;
import static com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo.Keys.TRUNCATION_COUNT;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class StringInfoDaoImpl extends PersistentDaoImpl<StringInfo> implements StringInfoDao {

    public StringInfoDaoImpl(Context context, ContentResolver contentResolver) {
        super(context, contentResolver);
    }

    @Override
    protected StringInfo prepareToRead(Cursor cursor) {
        final int id = cursor.getInt(cursor.getColumnIndex(ID));
        final String name = cursor.getString(cursor.getColumnIndex(NAME));
        final String referenceText = cursor.getString(cursor.getColumnIndex(REFERENCE_TEXT));
        final String localizationId = cursor.getString(cursor.getColumnIndex(LOCALIZATION_ID));
        final String app = cursor.getString(cursor.getColumnIndex(APP));
        final String contextComments = cursor.getString(cursor.getColumnIndex(CONTEXT_COMMENTS));
        final int stateId = cursor.getInt(cursor.getColumnIndex(STATE_ID));
        final String stateDetail = cursor.getString(cursor.getColumnIndex(STATE_DETAIL));
        final String translatorComments = cursor.getString(cursor.getColumnIndex(TRANSLATOR_COMMENTS));
        final int truncationCount = cursor.getInt(cursor.getColumnIndex(TRUNCATION_COUNT));
        final StringInfo result = new StringInfo(id, name);
        result.setReferenceText(referenceText);
        result.setLocalizationId(localizationId);
        result.setApp(app);
        result.setContextComments(contextComments);
        result.setStateId(stateId);
        result.setStateDetail(stateDetail);
        result.setTranslatorComments(translatorComments);
        result.setTruncationCount(truncationCount);
        return result;
    }

    @Override
    protected ContentValues prepareToSave(StringInfo persistent) {
        ContentValues cv = new ContentValues();
        cv.put(NAME, persistent.getName());
        cv.put(REFERENCE_TEXT, persistent.getReferenceText());
        cv.put(LOCALIZATION_ID, persistent.getLocalizationId());
        cv.put(APP, persistent.getApp());
        cv.put(CONTEXT_COMMENTS, persistent.getContextComments());
        cv.put(STATE_ID, persistent.getStateId());
        cv.put(STATE_DETAIL, persistent.getStateDetail());
        cv.put(TRANSLATOR_COMMENTS, persistent.getTranslatorComments());
        cv.put(TRUNCATION_COUNT, persistent.getTruncationCount());
        return cv;
    }

    @Override
    protected Uri getUri() {
        return Constants.STRING_INFO_URI;
    }

    @Override
    public StringInfo getStringInfoByName(@NonNull String stringIdentifier) {
        if (TextUtils.isEmpty(stringIdentifier)) return null;
        StringInfo stringInfo = null;
        String selection = NAME + "=?";
        String[] selectionArgs = new String[]{stringIdentifier};
        Cursor cursor = query(mUri, null, selection, selectionArgs, null);
        try {
            if (cursor != null && cursor.moveToFirst()) {
                stringInfo = prepareToRead(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return stringInfo;
    }

    @Override
    public void clearData() {
        String whereClause = "id!=1";
        delete(mUri, whereClause, null);
    }
}
