/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.database;

import static com.mitsubishielectric.ahu.efw.cms.database.DataBaseUtils.ALL_TABLE_COLUMNS;
import static com.mitsubishielectric.ahu.efw.cms.database.DataBaseUtils.DEVICE_ID;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.SQL_DEVICE_STORAGE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SqlDeviceStorageEnum.RESTORE_INTERNAL;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.IDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.SqlDeviceStorageEnum;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class SqlDeviceStorage implements IDeviceStorage {
    private static final String DB_EXTRA_DATA_ID_COLUMN = "deviceId";
    private LogdogCMS mLog = new LogdogCMSImpl(SQL_DEVICE_STORAGE);
    private DatabaseHelper mDataBaseHelper;
    private SQLiteDatabase mDatabase;

    public SqlDeviceStorage() {}

    @Override
    public void open(@NonNull Context context) {
        mLog.m(SqlDeviceStorageEnum.OPEN, context);
        mDataBaseHelper = new DatabaseHelper(context);
        mDatabase = getDatabase();
    }

    @Override
    public void save(@NonNull List<DeviceInformation> devices) {
        mLog.m(SqlDeviceStorageEnum.SAVE1, devices.size());

        try {
            mDatabase.beginTransaction();
            deleteAllOldDataFromDatabase();
            for (DeviceInformation info : devices) {
                saveInternal(info);
            }
            mDatabase.setTransactionSuccessful();
            mDatabase.endTransaction();
        } catch (SQLiteException e) {
            mLog.w(SqlDeviceStorageEnum.SAVE1, e);
        }
    }

    @Override
    public void save(@NonNull DeviceInformation info) {
        mLog.m(SqlDeviceStorageEnum.SAVE2, info);
        try {
            mDatabase.beginTransaction();
            deleteInternal(info);
            saveInternal(info);
            mDatabase.setTransactionSuccessful();
            mDatabase.endTransaction();
        } catch (SQLException e) {
            mLog.w(SqlDeviceStorageEnum.SAVE2, e);
        }
    }

    @Override
    public void delete(@NonNull DeviceInformation info) {
        mLog.m(SqlDeviceStorageEnum.DELETE, info.getId());
        try {
            deleteInternal(info);
        } catch (SQLiteException e) {
            mLog.w(SqlDeviceStorageEnum.DELETE, e);
        }
    }

    private void deleteInternal(@NonNull DeviceInformation info) {

        mDatabase.beginTransaction();

        for (String table : DataBaseUtils.TABLES) {
            deleteFromDatabase(
                    table, DataBaseUtils.getSelection(table), DataBaseUtils.getSelectionArgs(info));
        }

        mDatabase.setTransactionSuccessful();
        mDatabase.endTransaction();
    }

    @Nullable
    protected SQLiteDatabase getDatabase() {
        mLog.m(SqlDeviceStorageEnum.GET_DATABASE);
        SQLiteDatabase database = null;
        try {
            database = mDataBaseHelper.getWritableDatabase();
        } catch (SQLiteException e) {
            mLog.w(SqlDeviceStorageEnum.GET_DATABASE, e);
        }
        mLog.i(SqlDeviceStorageEnum.GET_DATABASE, database);
        return database;
    }

    @Override
    public void close() {
        mLog.m(SqlDeviceStorageEnum.CLOSE);
        if (mDatabase != null) {
            mDatabase.close();
        }
    }

    @NonNull
    public List<Map<String, String>> readAllExtraData() {
        List<Map<String, String>> result = new ArrayList<>();
        Cursor cursor =
                getCursor(
                        DataBaseUtils.ExtraDataTable.TABLE_NAME,
                        new String[] {ALL_TABLE_COLUMNS},
                        null,
                        null);

        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
            Map<String, String> extraData = new HashMap<>();

            String id = cursor.getString(getColumnId(cursor, DB_EXTRA_DATA_ID_COLUMN));
            String key = cursor.getString(getColumnId(cursor, DataBaseUtils.ExtraDataTable.KEY));
            String value =
                    cursor.getString(getColumnId(cursor, DataBaseUtils.ExtraDataTable.VALUE));

            extraData.put(DEVICE_ID, id);
            extraData.put(DataBaseUtils.ExtraDataTable.KEY, key);
            extraData.put(DataBaseUtils.ExtraDataTable.VALUE, value);

            result.add(extraData);
        }

        return result;
    }

    private void saveInternal(@NonNull DeviceInformation info) {
        mLog.m(SqlDeviceStorageEnum.SAVE_INTERNAL, info);
        mDatabase.beginTransaction();

        saveDevice(info);
        saveCapability(info);
        saveExtraData(info);

        mDatabase.setTransactionSuccessful();
        mDatabase.endTransaction();
    }

    private void saveExtraData(@NonNull DeviceInformation info) {
        mLog.m(SqlDeviceStorageEnum.SAVE_EXTRA_DATA, info.getExtraData());
        List<String> runtimeKeys = Constants.DeviceInfoKey.getRuntimeKeys();
        for (Map.Entry<String, String> pair : info.getExtraData().entrySet()) {
            if (!runtimeKeys.contains(pair.getKey())) {
                saveToDatabase(
                        DataBaseUtils.ExtraDataTable.TABLE_NAME,
                        DataBaseUtils.fillExtraDataTableRow(
                                info.getId(), pair.getKey(), pair.getValue()));
            }
        }
    }

    private void saveDevice(@NonNull DeviceInformation info) {
        ContentValues content = DataBaseUtils.fillDeviceTableRow(info);
        mLog.m(SqlDeviceStorageEnum.SAVE_DEVICE, content);
        saveToDatabase(DataBaseUtils.DeviceTable.TABLE_NAME, content);
    }

    private void saveCapability(@NonNull DeviceInformation info) {
        mLog.m(SqlDeviceStorageEnum.SAVE_CAPABILITY, info.getCapabilities());
        for (String capability : info.getCapabilities()) {
            saveToDatabase(
                    DataBaseUtils.CapabilityTable.TABLE_NAME,
                    DataBaseUtils.fillCapabilityTableRow(info.getId(), capability));
        }
    }

    private void saveToDatabase(@NonNull String table, @Nullable ContentValues values) {
        mDatabase.insertWithOnConflict(table, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    private void deleteAllOldDataFromDatabase() {
        for (String tableName : DataBaseUtils.TABLES) {
            deleteAllFromTable(tableName);
        }
    }

    private void deleteAllFromTable(@NonNull String table) {
        deleteFromDatabase(table, null, null);
    }

    private void deleteFromDatabase(
            @NonNull String table, @Nullable String condition, @Nullable String[] conditionArgs) {
        mDatabase.delete(table, condition, conditionArgs);
    }

    @Override
    @NonNull
    public List<DeviceInformation> restore() {
        mLog.m(SqlDeviceStorageEnum.RESTORE);
        LinkedList<DeviceInformation> list = new LinkedList<>();
        try {
            restoreInternal(list);
        } catch (SQLException e) {
            mLog.w(SqlDeviceStorageEnum.RESTORE, e);
        }

        mLog.i(SqlDeviceStorageEnum.RESTORE, "size:" + list.size());
        return list;
    }

    private void restoreInternal(@NonNull LinkedList<DeviceInformation> list) {
        mLog.i(RESTORE_INTERNAL, "start");

        mDatabase.beginTransaction();

        List<Map<String, String>> extras = readAllExtraData();
        Cursor device = getDeviceCursor();
        for (device.moveToFirst(); !device.isAfterLast(); device.moveToNext()) {
            DeviceInformation info = restoreFromDatabase(device);
            extras.stream()
                    .filter(
                            e ->
                                    info.getId()
                                            == CmsUtils.getIntegerFromString(e.get(DEVICE_ID), -1))
                    .forEach(
                            e ->
                                    info.setExtraData(
                                            e.get(DataBaseUtils.ExtraDataTable.KEY),
                                            e.get(DataBaseUtils.ExtraDataTable.VALUE)));
            mLog.i(RESTORE_INTERNAL, "extra data: " + info.getExtraData());
            list.add(info);
        }
        device.close();

        mDatabase.setTransactionSuccessful();
        mDatabase.endTransaction();

        mLog.i(RESTORE_INTERNAL, "final");
    }

    @NonNull
    private DeviceInformation restoreFromDatabase(@NonNull Cursor device) {
        DeviceInformation info = new DeviceInformation();
        restoreDevice(device, info);
        restoreCapability(info);

        return info;
    }

    @NonNull
    private Cursor getDeviceCursor() {
        return getCursor(
                DataBaseUtils.DeviceTable.TABLE_NAME, new String[] {ALL_TABLE_COLUMNS}, null, null);
    }

    @NonNull
    private Cursor getCursor(
            @NonNull String table,
            @Nullable String[] columns,
            @Nullable String selection,
            @Nullable String[] selectionArgs) {
        return mDatabase.query(table, columns, selection, selectionArgs, null, null, null);
    }

    private int getColumnId(@NonNull Cursor cursor, @NonNull String column) {
        return cursor.getColumnIndex(column);
    }

    private void restoreDevice(@NonNull Cursor device, @NonNull DeviceInformation info) {
        mLog.m(SqlDeviceStorageEnum.RESTORE_DEVICE);
        info.setId(device.getInt(getColumnId(device, DataBaseUtils.DeviceTable.ID)));
        info.setName(device.getString(getColumnId(device, DataBaseUtils.DeviceTable.NAME)));
        info.setLastActiveCapability(
                device.getString(
                        getColumnId(device, DataBaseUtils.DeviceTable.LAST_ACTIVE_CAPABILITY)));
        mLog.i(SqlDeviceStorageEnum.RESTORE_DEVICE, info);
    }

    private void restoreCapability(@NonNull DeviceInformation info) {
        mLog.m(SqlDeviceStorageEnum.RESTORE_CAPABILITY, info.getId());
        Cursor capability = getCapabilityCursor(info);
        for (capability.moveToFirst(); !capability.isAfterLast(); capability.moveToNext()) {
            info.setCapability(
                    capability.getString(
                            getColumnId(capability, DataBaseUtils.CapabilityTable.NAME)));
        }
        capability.close();
        mLog.i(SqlDeviceStorageEnum.RESTORE_CAPABILITY, info.getCapabilities());
    }

    @NonNull
    private Cursor getCapabilityCursor(@NonNull DeviceInformation info) {
        return getCursor(
                DataBaseUtils.CapabilityTable.TABLE_NAME,
                new String[] {DataBaseUtils.CapabilityTable.NAME},
                DataBaseUtils.getSelection(DataBaseUtils.CapabilityTable.TABLE_NAME),
                DataBaseUtils.getSelectionArgs(info));
    }
}
