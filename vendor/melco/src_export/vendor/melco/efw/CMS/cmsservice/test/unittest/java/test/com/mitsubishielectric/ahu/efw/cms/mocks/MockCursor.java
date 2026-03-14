/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.content.ContentResolver;
import android.database.CharArrayBuffer;
import android.database.ContentObserver;
import android.database.Cursor;
import android.database.DataSetObserver;
import android.net.Uri;
import android.os.Bundle;
import android.util.Pair;

import java.util.List;

public final class MockCursor implements Cursor {
    private static boolean mIsKeyNotPresent;
    private List<List<Pair<String, String>>> mStoredValues;

    public MockCursor(List<List<Pair<String, String>>> storedValue) {
        mStoredValues = storedValue;
        mIsKeyNotPresent = false;
    }

    @Override
    public int getCount() {
        return mStoredValues.size();
    }

    @Override
    public int getPosition() {
        return 0;
    }

    @Override
    public boolean move(int i) {
        return false;
    }

    @Override
    public boolean moveToPosition(int i) {
        return false;
    }

    @Override
    public boolean moveToFirst() {
        return false;
    }

    @Override
    public boolean moveToLast() {
        return false;
    }

    @Override
    public boolean moveToNext() {
        return false;
    }

    @Override
    public boolean moveToPrevious() {
        return false;
    }

    @Override
    public boolean isFirst() {
        return false;
    }

    @Override
    public boolean isLast() {
        return false;
    }

    @Override
    public boolean isBeforeFirst() {
        return false;
    }

    @Override
    public boolean isAfterLast() {
        if ((mStoredValues.isEmpty() || mIsKeyNotPresent)) {
            if (!mStoredValues.isEmpty() && mStoredValues.get(0).isEmpty()) {
                mStoredValues.remove(0);
                mIsKeyNotPresent = false;
            }
            return true;
        } else {
            return false;
        }
    }

    @Override
    public int getColumnIndex(String key) {
        int index = -1;
        List<Pair<String, String>> currentRecord = mStoredValues.get(0);

        for (int i = 0; i < currentRecord.size(); ++i) {
            if (currentRecord.get(i).first.equalsIgnoreCase(key)) {
                index = i;
                break;
            }
        }
        return index;
    }

    @Override
    public int getColumnIndexOrThrow(String s) throws IllegalArgumentException {
        return 0;
    }

    @Override
    public String getColumnName(int i) {
        return null;
    }

    @Override
    public String[] getColumnNames() {
        return new String[0];
    }

    @Override
    public int getColumnCount() {
        return 0;
    }

    @Override
    public byte[] getBlob(int i) {
        return new byte[0];
    }

    @Override
    public String getString(int index) {
        Pair<String, String> foundValue = mStoredValues.get(0).get(index);
        mStoredValues.get(0).remove(index);

        mIsKeyNotPresent = mStoredValues.get(0)
                .stream()
                .noneMatch(p -> p.first.equals(foundValue.first));

        return foundValue.second;
    }

    @Override
    public void copyStringToBuffer(int i, CharArrayBuffer charArrayBuffer) {

    }

    @Override
    public short getShort(int i) {
        return 0;
    }

    @Override
    public int getInt(int index) {
        return Integer.valueOf(getString(index));
    }

    @Override
    public long getLong(int i) {
        return 0;
    }

    @Override
    public float getFloat(int i) {
        return 0;
    }

    @Override
    public double getDouble(int i) {
        return 0;
    }

    @Override
    public int getType(int i) {
        return 0;
    }

    @Override
    public boolean isNull(int i) {
        return false;
    }

    @Override
    public void deactivate() {

    }

    @Override
    public boolean requery() {
        return false;
    }

    @Override
    public void close() {

    }

    @Override
    public boolean isClosed() {
        return false;
    }

    @Override
    public void registerContentObserver(ContentObserver contentObserver) {

    }

    @Override
    public void unregisterContentObserver(ContentObserver contentObserver) {

    }

    @Override
    public void registerDataSetObserver(DataSetObserver dataSetObserver) {

    }

    @Override
    public void unregisterDataSetObserver(DataSetObserver dataSetObserver) {

    }

    @Override
    public void setNotificationUri(ContentResolver contentResolver, Uri uri) {

    }

    @Override
    public Uri getNotificationUri() {
        return null;
    }

    @Override
    public boolean getWantsAllOnMoveCalls() {
        return false;
    }

    @Override
    public void setExtras(Bundle bundle) {

    }

    @Override
    public Bundle getExtras() {
        return null;
    }

    @Override
    public Bundle respond(Bundle bundle) {
        return null;
    }
}
