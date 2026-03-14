/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.database;

import android.content.ContentValues;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.Arrays;
import java.util.Collection;

public final class DataBaseUtils {

    public static final Collection<String> TABLES =
            Arrays.asList(
                    ExtraDataTable.TABLE_NAME, DeviceTable.TABLE_NAME, CapabilityTable.TABLE_NAME);

    public static final String ALL_TABLE_COLUMNS = "*";

    public static final String DEVICE_ID = "DeviceId";

    public static final class DeviceTable {

        public static final String TABLE_NAME = "Device";

        public static final String ID = "Id";

        public static final String NAME = "Name";

        public static final String LAST_ACTIVE_CAPABILITY = "LastActiveCapability";

        private DeviceTable() {}
    }

    public static final class CapabilityTable {

        public static final String TABLE_NAME = "Capability";

        public static final String NAME = "Name";

        private CapabilityTable() {}
    }

    public static final class ExtraDataTable {

        public static final String TABLE_NAME = "ExtraData";

        public static final String KEY = "Key";

        public static final String VALUE = "Value";

        private ExtraDataTable() {}
    }

    @NonNull
    static String getSelection(@Nullable String table) {
        String selection = DeviceTable.TABLE_NAME.equals(table) ? DeviceTable.ID : DEVICE_ID;
        selection += " = ?";

        return selection;
    }

    @NonNull
    static String[] getSelectionArgs(@NonNull DeviceInformation info) {
        return new String[] {Integer.toString(info.getId())};
    }

    @NonNull
    static ContentValues fillDeviceTableRow(@NonNull DeviceInformation info) {
        ContentValues values = new ContentValues();

        values.put(DeviceTable.ID, info.getId());
        values.put(DeviceTable.NAME, info.getName());
        values.put(DeviceTable.LAST_ACTIVE_CAPABILITY, info.getLastActiveCapability());

        return values;
    }

    @NonNull
    static ContentValues fillCapabilityTableRow(int deviceId, @Nullable String capability) {
        ContentValues values = new ContentValues();

        values.put(CapabilityTable.NAME, capability);
        values.put(DEVICE_ID, deviceId);

        return values;
    }

    @NonNull
    static ContentValues fillExtraDataTableRow(
            int deviceId, @NonNull String key, @Nullable String value) {
        ContentValues values = new ContentValues();

        values.put(ExtraDataTable.KEY, key);
        values.put(ExtraDataTable.VALUE, value);
        values.put(DEVICE_ID, deviceId);

        return values;
    }

    private DataBaseUtils() {}
}
