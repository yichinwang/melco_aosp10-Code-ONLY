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

import com.mitsubishielectric.ahu.translationapi.model.entity.ProductVariant;
import com.mitsubishielectric.ahu.translationapi.providers.Constants;

import static com.mitsubishielectric.ahu.translationapi.model.entity.ProductVariant.Keys.ID;
import static com.mitsubishielectric.ahu.translationapi.model.entity.ProductVariant.Keys.NAME;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public class ProductVariantDaoImpl extends PersistentDaoImpl<ProductVariant> implements ProductVariantDao {

    public ProductVariantDaoImpl(Context context, ContentResolver contentResolver) {
        super(context, contentResolver);
    }

    @Override
    protected ProductVariant prepareToRead(Cursor cursor) {
        final int id = cursor.getInt(cursor.getColumnIndex(ID));
        final String name = cursor.getString(cursor.getColumnIndex(NAME));
        return new ProductVariant(id, name);
    }

    @Override
    protected ContentValues prepareToSave(ProductVariant persistent) {
        ContentValues cv = new ContentValues();
        cv.put(NAME, persistent.getName());
        return cv;
    }

    @Override
    protected Uri getUri() {
        return Constants.PRODUCT_VARIANT_URI;
    }

    @Override
    public ProductVariant getProductVariantByName(@NonNull String name) {
        if (TextUtils.isEmpty(name)) return null;
        ProductVariant productVariant = null;
        String selection = NAME + "=?";
        String[] selectionArgs = new String[]{name};
        Cursor cursor = query(mUri, null, selection, selectionArgs, null);
        try {
            if (cursor != null && cursor.moveToFirst()) {
                productVariant = prepareToRead(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return productVariant;
    }
}
