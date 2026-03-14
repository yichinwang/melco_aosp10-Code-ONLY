/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.vehicleconfigservice;

import android.os.Binder;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.IVehicleConfigServiceReader;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;

/**
 * IVehicleConfigServiceReaderImpl implements the Binder interface of IVehicleConfigServiceReader,
 * which defines the RPC interface for the VehicleConfigServiceReader.
 *
 * @version %I%, %G%
 */
class IVehicleConfigServiceReaderImpl extends IVehicleConfigServiceReader.Stub {
    static {
        System.loadLibrary("vehicle_config_reader_jni");
    }

    /**
     * Native method to initialize native resources, which necessary on native side.
     *
     * <p>This method initializes native resources, when service is started.
     *
     * @return the status code of operation
     */
    public native int initNativeResource();

    /**
     * Native method to terminate native resources, which necessary on native side.
     *
     * <p>This method terminates native resources, when service is destroyed.
     *
     * @return the status code of operation
     */
    public native int terminateNativeResource();

    /**
     * Native method to get byte by specified key.
     *
     * <p>This method performs reading data by specified key to {@link VCByte} object to be sent
     * back.
     *
     * @param key the data name to be read
     * @param value the object to store the read data
     * @return the status code of operation
     * @see VCByte
     */
    private native int getByteNative(String key, VCByte value);

    /**
     * Native method to get byte array by specified key.
     *
     * <p>This method performs reading data by specified key to byte array to be sent back.
     *
     * @param key the data name to be read
     * @param value the array to store the read data
     * @return the status code of operation
     */
    private native int getByteArrayNative(String key, byte[] value);

    /**
     * Native method to get int by specified key.
     *
     * <p>This method performs reading data by specified key to {@link VCInt} object to be sent
     * back.
     *
     * @param key the data name to be read
     * @param value the object to store the read data
     * @return the status code of operation
     * @see VCInt
     */
    private native int getIntNative(String key, VCInt value);

    /**
     * Native method to get string by specified key.
     *
     * <p>This method performs reading data by specified key to {@link VCString} object to be sent
     * back.
     *
     * @param key the data name to be read
     * @param value the object to store the read data
     * @return the status code of operation
     * @see VCString
     */
    private native int getStringNative(String key, VCString value);

    /**
     * Native method to get size in bytes of data by specified key.
     *
     * <p>This method performs reading data by specified key and writes it's data size to {@link
     * VCInt} object to be sent back.
     *
     * @param key the data name to be read
     * @param value the object to store the read data
     * @return the status code of operation
     * @see VCInt
     */
    private native int getValueSizeInBytesNative(String key, VCInt value);

    /**
     * Wrapper method for {@link #getByteNative(String, VCByte)} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @param key the data name to be read
     * @param value the object to store the read data
     * @return the status code of operation
     * @see #getByteNative(String, VCByte)
     * @see VCByte
     */
    public int getByte(String key, VCByte value) {
        MLog.i(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.LogID.CallingProcess,
                Binder.getCallingPid());
        return getByteNative(key, value);
    }

    /**
     * Wrapper method for {@link #getByteArrayNative(String, byte[])} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @param key the data name to be read
     * @param value the byte array to store the read data
     * @return the status code of operation
     * @see #getByteArrayNative(String, byte[])
     */
    public int getByteArray(String key, byte[] value) {
        MLog.i(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.LogID.CallingProcess,
                Binder.getCallingPid());
        return getByteArrayNative(key, value);
    }

    /**
     * Wrapper method for {@link #getIntNative(String, VCInt)} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @param key the data name to be read
     * @param value the object to store the read data
     * @return the status code of operation
     * @see #getIntNative(String, VCInt)
     * @see VCInt
     */
    public int getInt(String key, VCInt value) {
        MLog.i(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.LogID.CallingProcess,
                Binder.getCallingPid());
        return getIntNative(key, value);
    }

    /**
     * Wrapper method for {@link #getString(String, VCString)} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @param key the data name to be read
     * @param value the object to store the read data
     * @return the status code of operation
     * @see #getStringNative(String, VCString)
     * @see VCString
     */
    public int getString(String key, VCString value) {
        MLog.i(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.LogID.CallingProcess,
                Binder.getCallingPid());
        return getStringNative(key, value);
    }

    /**
     * Wrapper method for {@link #getValueSizeInBytes(String, VCInt)} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @param key the data name to be read
     * @param value the object to store the read data
     * @return the status code of operation
     * @see #getValueSizeInBytesNative(String, VCInt)
     * @see VCInt
     */
    public int getValueSizeInBytes(String key, VCInt value) {
        MLog.i(
                MLog.VEHICLECONFIGREADER_SERVICE_FUNCTION_ID,
                VehicleConfigServiceReaderLog.LogID.CallingProcess,
                Binder.getCallingPid());
        return getValueSizeInBytesNative(key, value);
    }
}
