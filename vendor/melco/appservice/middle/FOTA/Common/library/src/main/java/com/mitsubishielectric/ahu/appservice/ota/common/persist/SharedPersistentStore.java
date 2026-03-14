/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Objects;

public class SharedPersistentStore implements IPersistentStore {
    private static final String BASE_DIR = "/data/vendor/ota";
    private static final String PREFIX = BASE_DIR + File.separator + "shared_";

    private static IPersistentStore sIPersistentStore = null;

    public static synchronized IPersistentStore getInstance() {
        if (sIPersistentStore == null) {
            sIPersistentStore = new SharedPersistentStore();
        }
        return sIPersistentStore;
    }

    private SharedPersistentStore() {
    }

    private enum EDataType {
        INT(".int"), STRING(".str"), LONG(".long"), BOOLEAN(".bool");

        private final String mType;

        EDataType(String type) {
            mType = type;
        }

        EDataType[] others() {
            return Arrays.stream(EDataType.values()).filter(type -> type != this).toArray(EDataType[]::new);
        }

        @Override
        public String toString() {
            return mType;
        }
    }

    @Override
    public int readInt(String key, int defValue) {
        String data = readData(genPath(key, EDataType.INT));
        try {
            return  (data == null) ? defValue : Integer.parseInt(data);
        } catch (NumberFormatException e) {
            CommonLog.w(LibOtaCommonLog.LogID.SPS_PARSE_ERROR, data + " Exception: " + e.toString());
        }
        return defValue;
    }

    @Override
    public String readString(String key, String defValue) {
        String data = readData(genPath(key, EDataType.STRING));
        return  (data == null) ? defValue : data;
    }

    @Override
    public long readLong(String key, long defValue) {
        String data = readData(genPath(key, EDataType.LONG));
        try {
            return  (data == null) ? defValue : Long.parseLong(data);
        } catch (NumberFormatException e) {
            CommonLog.w(LibOtaCommonLog.LogID.SPS_PARSE_ERROR, data + " Exception: " + e.toString());
        }
        return defValue;
    }

    @Override
    public boolean readBoolean(String key, boolean defValue) {
        String data = readData(genPath(key, EDataType.BOOLEAN));
        return  (data == null) ? defValue : Boolean.parseBoolean(data);
    }

    @Override
    public boolean writeInt(String key, int value) {
        return !isKeyInUseByOtherType(key, EDataType.INT) && writeData(genPath(key, EDataType.INT ), Integer.toString(value));
    }

    @Override
    public boolean writeString(String key, String value) {
        return !isKeyInUseByOtherType(key, EDataType.STRING) && writeData(PREFIX + key + EDataType.STRING, value);
    }

    @Override
    public boolean writeLong(String key, long value) {
        return !isKeyInUseByOtherType(key, EDataType.LONG) && writeData(PREFIX + key + EDataType.LONG, Long.toString(value));
    }

    @Override
    public boolean writeBoolean(String key, boolean value) {
        return !isKeyInUseByOtherType(key, EDataType.BOOLEAN) && writeData(PREFIX + key + EDataType.BOOLEAN, Boolean.toString(value));
    }

    @Override
    public synchronized boolean remove(String key) {
        boolean result = false;
        for (EDataType type: EDataType.values()) {
            File file = new File(genPath(key, type));
            if (file.exists()) {
                try {
                    CommonLog.i(LibOtaCommonLog.LogID.SPS_REMOVE_KEY,
                            file.getAbsolutePath() + " is succeeded: " + Objects.toString(result));
                    Files.delete(file.toPath());
                    result = true;
                } catch (IOException e) {
                    CommonLog.w(LibOtaCommonLog.LogID.SPS_ERROR_IS, e.toString());
                    break;
                }
            }
        }

        return result;
    }

    private synchronized String readData(@NonNull String path) {
        String result = null;

        if (Paths.get(path).toFile().exists()) {
            try {
                result = new String(Files.readAllBytes(Paths.get(path)));
            } catch (IOException e) {
                CommonLog.w(LibOtaCommonLog.LogID.SPS_ERROR_IS, e.toString());
            }
        }

        CommonLog.i(LibOtaCommonLog.LogID.SPS_READ_DATA, path + ", value " + Objects.toString(result));

        return result;

    }

    private void extendFilePermissions(String path) {
        new File(path).setReadable(true, false);
        new File(path).setWritable(true, false);
    }

    private synchronized boolean writeData(@NonNull String path, String data) {
        CommonLog.i(LibOtaCommonLog.LogID.SPS_WRITE_DATA, path + " write value: " + data);
        boolean result = false;
        try (FileOutputStream os = new FileOutputStream(path)) {
            os.write(data.getBytes(), 0, data.length());
            os.getFD().sync();
            extendFilePermissions(path);
            result = true;
        } catch (IOException e) {
            CommonLog.w(LibOtaCommonLog.LogID.SPS_ERROR_IS, e.toString());
        }

        return result;
    }

    private String genPath(@NonNull String key, @NonNull EDataType type) {
        return PREFIX + key + type;
    }

    private boolean isKeyInUseByOtherType(@NonNull String key, @NonNull  EDataType  currentType) {
        boolean result = Arrays.stream(currentType.others()).anyMatch(type -> new File(genPath(key, type)).exists());
        CommonLog.i(LibOtaCommonLog.LogID.SPS_KEY_IN_USE, key + " in use: " + Objects.toString(result));
        return result;
    }
}
