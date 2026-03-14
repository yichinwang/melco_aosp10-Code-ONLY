/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo;
import com.mitsubishielectric.ahu.translationapi.providers.Constants;

import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.ACTUAL_TEXT;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.FONT_FACE;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.FONT_SIZE;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.FONT_STYLE;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.HEIGHT;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.ISO_CODE_ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.LINE_COUNT;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.STRING_ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.TEXT_FIELD_ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.TRUNCATION_OVERFLOW;
import static com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo.Keys.WIDTH;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.QUERY_LIMIT;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID_URI;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE_URI;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.TEXT_VIEW_INFO_RAW_INSERT_URI;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class TextViewInfoDaoImpl extends PersistentDaoImpl<TextViewInfo> implements TextViewInfoDao {
    private static final int SMALLEST_USE_CASE_QUERY_LIMIT = 1;
    private static final String TAG = TextViewInfoDaoImpl.class.getSimpleName();
    private Uri mUriWithLimit = getUri().buildUpon().appendQueryParameter(QUERY_LIMIT, String.valueOf(SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID_URI)).build();

    public TextViewInfoDaoImpl(Context context, ContentResolver contentResolver) {
        super(context, contentResolver);
    }

    @Override
    protected TextViewInfo prepareToRead(Cursor cursor) {
        final int id = cursor.getInt(cursor.getColumnIndex(ID));
        final int stringId = cursor.getInt(cursor.getColumnIndex(STRING_ID));
        final String actualText = cursor.getString(cursor.getColumnIndex(ACTUAL_TEXT));
        final float width = cursor.getFloat(cursor.getColumnIndex(WIDTH));
        final float height = cursor.getFloat(cursor.getColumnIndex(HEIGHT));
        final int fontSize = cursor.getInt(cursor.getColumnIndex(FONT_SIZE));
        final int lineCount = cursor.getInt(cursor.getColumnIndex(LINE_COUNT));
        final String fontFace = cursor.getString(cursor.getColumnIndex(FONT_FACE));
        final String fontStyle = cursor.getString(cursor.getColumnIndex(FONT_STYLE));
        final String textFieldId = cursor.getString(cursor.getColumnIndex(TEXT_FIELD_ID));
        final float truncationOverflow = cursor.getFloat(cursor.getColumnIndex(TRUNCATION_OVERFLOW));
        final int isoCodeId = cursor.getInt(cursor.getColumnIndex(ISO_CODE_ID));

        final TextViewInfo textViewInfo = new TextViewInfo(id);
        textViewInfo.setStringId(stringId);
        textViewInfo.setActualText(actualText);
        textViewInfo.setWidth(width);
        textViewInfo.setHeight(height);
        textViewInfo.setFontSize(fontSize);
        textViewInfo.setLineCount(lineCount);
        textViewInfo.setFontFace(fontFace);
        textViewInfo.setFontStyle(fontStyle);
        textViewInfo.setTextFieldId(textFieldId);
        textViewInfo.setTruncationOverflow(truncationOverflow);
        textViewInfo.setISOCodeId(isoCodeId);
        return textViewInfo;
    }

    @Override
    protected ContentValues prepareToSave(TextViewInfo persistent) {
        ContentValues cv = new ContentValues();
        cv.put(STRING_ID, persistent.getStringId());
        cv.put(ACTUAL_TEXT, persistent.getActualText());
        cv.put(WIDTH, persistent.getWidth());
        cv.put(HEIGHT, persistent.getHeight());
        cv.put(FONT_SIZE, persistent.getFontSize());
        cv.put(LINE_COUNT, persistent.getLineCount());
        cv.put(FONT_FACE, persistent.getFontFace());
        cv.put(FONT_STYLE, persistent.getFontStyle());
        cv.put(TEXT_FIELD_ID, persistent.getTextFieldId());
        cv.put(TRUNCATION_OVERFLOW, persistent.getTruncationOverflow());
        cv.put(ISO_CODE_ID, persistent.getISOCodeId());
        return cv;
    }

    @Override
    protected Uri getUri() {
        return Constants.TEXT_VIEW_INFO_URI;
    }

    @Override
    public TextViewInfo getSmallestUseCaseForStringId(int stringId) {
        TextViewInfo result = null;
        String[] arguments = new String[] {String.valueOf(stringId), String.valueOf(stringId)};
        try (Cursor cursor = query(SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID_URI, null, null, arguments, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                result = prepareToRead(cursor);
            }
        }
        return result;
    }

    @Override
    public TextViewInfo getSmallestUseCaseForStringValue(String value) {
        TextViewInfo result = null;
        String[] arguments = new String[] {value, value};
        try (Cursor cursor = query(SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE_URI, null, null, arguments, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                result = prepareToRead(cursor);
            }
        }
        return result;
    }

    @Override
    public void addTextViewInfoForString(TextViewInfo ti, String stringName, String isoCode) {
        ContentProviderClient client = null;
        ContentValues cv = new ContentValues();
        cv.put("string_info.name", stringName);
        cv.put(ACTUAL_TEXT, ti.getActualText());
        cv.put(WIDTH, ti.getWidth());
        cv.put(HEIGHT, ti.getHeight());
        cv.put(FONT_SIZE, ti.getFontSize());
        cv.put(LINE_COUNT, ti.getLineCount());
        cv.put(FONT_FACE, ti.getFontFace());
        cv.put(FONT_STYLE, ti.getFontStyle());
        cv.put(TEXT_FIELD_ID, ti.getTextFieldId());
        cv.put(TRUNCATION_OVERFLOW, ti.getTruncationOverflow());
        cv.put("iso_code.name", isoCode);
        try {
            client = getContentProviderClient(TEXT_VIEW_INFO_RAW_INSERT_URI);
            client.insert( TEXT_VIEW_INFO_RAW_INSERT_URI, cv);
        } catch (RemoteException e) {
            GLog.d(TAG, "addTextViewInfoForString, e: "+e.getMessage());
        } finally {
            if (client != null) {
                client.close();
            }
        }
    }

    @Override
    public void clearData() {
        delete(mUri, null, null);
    }
}
