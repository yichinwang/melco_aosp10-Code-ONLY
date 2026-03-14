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
import com.mitsubishielectric.ahu.translationapi.model.entity.Translation;
import com.mitsubishielectric.ahu.translationapi.providers.Constants;
import java.util.LinkedHashMap;
import java.util.Map;
import static com.mitsubishielectric.ahu.translationapi.model.entity.Translation.Keys.ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.Translation.Keys.ISO_CODE_ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.Translation.Keys.PRODUCT_VARIANT_ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.Translation.Keys.STRING_ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.Translation.Keys.TEXT_VALUE;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.TRANSLATION_FOR_LOCALE_URI;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class TranslationDaoImpl extends PersistentDaoImpl<Translation> implements TranslationDao {

    public TranslationDaoImpl(Context context, ContentResolver contentResolver) {
        super(context, contentResolver);
    }

    @Override
    protected Translation prepareToRead(Cursor cursor) {
        final int id = cursor.getInt(cursor.getColumnIndex(ID));
        final int variantId = cursor.getInt(cursor.getColumnIndex(PRODUCT_VARIANT_ID));
        final int strokeId = cursor.getInt(cursor.getColumnIndex(STRING_ID));
        final int isoCodeId = cursor.getInt(cursor.getColumnIndex(ISO_CODE_ID));
        final String textValue = cursor.getString(cursor.getColumnIndex(TEXT_VALUE));
        return new Translation(id, variantId, strokeId, isoCodeId, textValue);
    }

    @Override
    protected ContentValues prepareToSave(Translation persistent) {
        ContentValues cv = new ContentValues();
        cv.put(PRODUCT_VARIANT_ID, persistent.getProductVariantId());
        cv.put(STRING_ID, persistent.getStringId());
        cv.put(ISO_CODE_ID, persistent.getISOCodeId());
        cv.put(TEXT_VALUE, persistent.getTextValue());
        return cv;
    }

    @Override
    protected Uri getUri() {
        return Constants.TRANSLATION_URI;
    }

    @Override
    public int addTranslationForString(int variantId, int stringId, Map<Integer, String> values) {
        int result = 0;
        if (values.size() == 0) return result;

        ContentValues[] contentValues = new ContentValues[values.size()];
        int i = 0;
        for (Map.Entry<Integer, String> entry : values.entrySet()) {
            ContentValues cv = new ContentValues();
            cv.put(PRODUCT_VARIANT_ID, variantId);
            cv.put(STRING_ID, stringId);
            cv.put(ISO_CODE_ID, entry.getKey());
            cv.put(TEXT_VALUE, entry.getValue());
            contentValues[i++] = cv;
        }
        result = bulkInsert(mUri, contentValues);

        return result;
    }

    @Override
    public Map<String, String> getTranslationsForString(int stringId) {
        Map<String, String> translations = new LinkedHashMap<>();

        String[] projection = new String[] {"translation.text_value", "iso_code.name"};
        String selection = "string_info.id=?" + " AND " + "iso_code.id=translation.iso_code_id" + " AND " + "translation.string_id=string_info.id";
        String[] arguments = new String[] {String.valueOf(stringId)};

        Cursor cursor = query(TRANSLATION_FOR_LOCALE_URI, projection, selection, arguments, null);
        try {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String locale = cursor.getString(cursor.getColumnIndex(ISOCode.Keys.NAME));
                    String text = cursor.getString(cursor.getColumnIndex(Translation.Keys.TEXT_VALUE));
                    translations.put(locale, text);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return translations;
    }
}
