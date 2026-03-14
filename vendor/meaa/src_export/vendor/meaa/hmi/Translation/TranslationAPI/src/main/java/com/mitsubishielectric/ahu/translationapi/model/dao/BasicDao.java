/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

/**
 * Created by Oleksandr Chubenko (oleksandr.chubenko@globallogic.com).
 */
public interface BasicDao {

    public int add(Uri uri, ContentValues cv);

    public int update(Uri uri, ContentValues cv, String selection, String[] selectionArgs);

    public int delete(Uri uri, String selection, String[] selectionArgs);

    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder);

    public int bulkInsert(Uri uri, ContentValues[] cv);
}
