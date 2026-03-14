/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

public interface IPersistentStore {
        int readInt(final String key, int defValue);

        String readString(final String key, String defValue);

        long readLong(final String key, long defValue);

        boolean readBoolean(final String key, boolean defValue);

        boolean writeInt(final String key, int value);

        boolean writeString(final String key, final String value);

        boolean writeLong(final String key, long value);

        boolean writeBoolean(final String key, boolean value);

        boolean remove(final String key);
}
