/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

/**
 * Created by Oleksandr Chubenko (oleksandr.chuebnko@globallogic.com).
 */

import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.RemoteException;
import android.util.Log;

/**
 * This class handles RemoteException and DeadObjectException using the ContentProviderClient
 * in case ContentProvider has been killed by the system and avoids the IllegalArgumentException
 */
public class BasicDaoImpl implements BasicDao{

    private final static String TAG = BasicDaoImpl.class.getSimpleName();
    protected ContentResolver mContentResolver;

    public BasicDaoImpl(ContentResolver contentResolver) {
        mContentResolver = contentResolver;
    }

    protected ContentProviderClient getContentProviderClient(Uri uri) throws RemoteException {
        Log.d(TAG, "getContentProviderClient, uri: " +uri);
        String authority = uri.getAuthority();
        ContentProviderClient contentProviderClient =
                mContentResolver.acquireUnstableContentProviderClient(authority);
        if (contentProviderClient == null) {
            Log.d(TAG, "getContentProviderClient(): Failed to acquire provider for: " + authority);
            throw new RemoteException("Failed to acquire provider for " + authority);
        }
        return contentProviderClient;
    }

    @Override
    public int add(Uri uri, ContentValues cv) {
        ContentProviderClient client = null;
        try {
            client = getContentProviderClient(uri);
            Uri resultUri = client.insert(uri, cv);
            return (int) ContentUris.parseId(resultUri);
        } catch (RemoteException e) {
            Log.d(TAG, "add, uri: "+uri+", cv: "+cv+", e: "+e.getMessage());
            return -1;
        } finally {
            if (client != null) {
                client.close();
            }
        }
    }

    @Override
    public int update(Uri uri, ContentValues cv, String selection, String[] selectionArgs) {
        ContentProviderClient client = null;
        try {
            client = getContentProviderClient(uri);
            return client.update(uri, cv, selection, selectionArgs);
        } catch (RemoteException e) {
            Log.d(TAG, "update, uri: "+uri+", cv: "+cv+", e: "+e.getMessage());
            return -1;
        } finally {
            if (client != null) {
                client.close();
            }
        }
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        ContentProviderClient client = null;
        try {
            client = getContentProviderClient(uri);
            return client.delete(uri, selection, selectionArgs);
        } catch (RemoteException e) {
            Log.d(TAG, "update, uri: "+uri+", selection: "+selection+", e: "+e.getMessage());
            return -1;
        } finally {
            if (client != null) {
                client.close();
            }
        }
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        ContentProviderClient client = null;
        try {
            client = getContentProviderClient(uri);
            return client.query(uri, projection, selection, selectionArgs, sortOrder);
        } catch (RemoteException e) {
            Log.d(TAG, "query, uri: "+uri+", selection: "+selection+", e: "+e.getMessage());
            return null;
        } finally {
            if (client != null) {
                client.close();
            }
        }
    }

    @Override
    public int bulkInsert(Uri uri, ContentValues[] cv) {
        ContentProviderClient client = null;
        try {
            client = getContentProviderClient(uri);
            return client.bulkInsert(uri, cv);
        } catch (RemoteException e) {
            Log.d(TAG, "bulkInsert, uri: "+uri+", cv: "+cv+", e: "+e.getMessage());
            return -1;
        } finally {
            if (client != null) {
                client.close();
            }
        }
    }

}
