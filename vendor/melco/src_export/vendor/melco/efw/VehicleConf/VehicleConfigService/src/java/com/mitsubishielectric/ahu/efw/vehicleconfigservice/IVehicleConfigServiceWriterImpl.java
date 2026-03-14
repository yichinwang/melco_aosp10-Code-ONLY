/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.vehicleconfigservice;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Binder;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.IVehicleConfigServiceWriter;

/**
 * IVehicleConfigServiceWriterImpl implements the Binder interface of IVehicleConfigServiceWriter,
 * which defines the RPC interface for the VehicleConfigServiceWriter.
 *
 * @version %I%, %G%
 */
class IVehicleConfigServiceWriterImpl extends IVehicleConfigServiceWriter.Stub {
    /** The string representing an Android permission for service access */
    private static final String WRITE_PERMISSION =
            "com.mitsubishielectric.ahu.efw.vehicleconfigservice.permission.WRITE_ACCESS";

    /** The Context of the Service */
    private Context mContext = null;

    /** Class constructor specifying Context */
    public IVehicleConfigServiceWriterImpl(Context context) {
        mContext = context;
    }

    static {
        System.loadLibrary("vehicle_config_writer_jni");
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
     * Native method to set byte by specified key.
     *
     * <p>This method performs writing new byte value to the specified key.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     */
    private native int setByteNative(String key, byte value);

    /**
     * Native method to set byte array by specified key.
     *
     * <p>This method performs writing new byte array value to the specified key.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     */
    private native int setByteArrayNative(String key, byte[] value);

    /**
     * Native method to set int by specified key.
     *
     * <p>This method performs writing new int value to the specified key.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     */
    private native int setIntNative(String key, int value);

    /**
     * Native method to set string by specified key.
     *
     * <p>This method performs writing new string value to the specified key.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     */
    private native int setStringNative(String key, String value);

    /**
     * Native method to reset Vehicle Configuration data to default state.
     *
     * <p>This method performs writing new string value to the specified key.
     *
     * @return the status code of operation
     */
    private native int initializeAllConfigNative();

    /**
     * Wrapper method for {@link #setByteNative(String, byte)} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     * @see #setByteNative(String, byte)
     */
    public int setByte(String key, byte value) {
        int retValue = Error.ERR_FAILED;
        if (permissionGrantedForWrite()) {
            MLog.i(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.CallingProcess,
                    Binder.getCallingPid());
            retValue = setByteNative(key, value);
        } else {
            MLog.w(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.PermissionDenied,
                    Binder.getCallingPid());
        }
        return retValue;
    }

    /**
     * Wrapper method for {@link #setByteArrayNative(String, byte[])} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     * @see #setByteArrayNative(String, byte[])
     */
    public int setByteArray(String key, byte[] value) {
        int retValue = Error.ERR_FAILED;
        if (permissionGrantedForWrite()) {
            MLog.i(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.CallingProcess,
                    Binder.getCallingPid());
            retValue = setByteArrayNative(key, value);
        } else {
            MLog.w(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.PermissionDenied,
                    Binder.getCallingPid());
        }
        return retValue;
    }

    /**
     * Wrapper method for {@link #setIntNative(String, int)} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     * @see #setIntNative(String, int)
     */
    public int setInt(String key, int value) {
        int retValue = Error.ERR_FAILED;
        if (permissionGrantedForWrite()) {
            MLog.i(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.CallingProcess,
                    Binder.getCallingPid());
            retValue = setIntNative(key, value);
        } else {
            MLog.w(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.PermissionDenied,
                    Binder.getCallingPid());
        }
        return retValue;
    }

    /**
     * Wrapper method for {@link #setStringNative(String, String)} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     * @see #setStringNative(String, String)
     */
    public int setString(String key, String value) {
        int retValue = Error.ERR_FAILED;
        if (permissionGrantedForWrite()) {
            MLog.i(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.CallingProcess,
                    Binder.getCallingPid());
            retValue = setStringNative(key, value);
        } else {
            MLog.w(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.PermissionDenied,
                    Binder.getCallingPid());
        }
        return retValue;
    }

    /**
     * Wrapper method for {@link #initializeAllConfigNative()} JNI function.
     *
     * <p>This method always returns immediately by calling native method.
     *
     * @see #initializeAllConfigNative()
     * @return the status code of operation
     */
    public int initializeAllConfig() {
        int retValue = Error.ERR_FAILED;
        if (permissionGrantedForWrite()) {
            MLog.i(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.CallingProcess,
                    Binder.getCallingPid());
            retValue = initializeAllConfigNative();
        } else {
            MLog.w(
                    MLog.VEHICLECONFIGWRITER_SERVICE_FUNCTION_ID,
                    VehicleConfigServiceWriterLog.LogID.PermissionDenied,
                    Binder.getCallingPid());
        }
        return retValue;
    }

    /**
     * Checks if the caller has required permission.
     *
     * <p>This method verifies that package that sent the current transaction has a permission
     * {@link #WRITE_PERMISSION}.
     *
     * @return the boolean that indicates whether or not permission is granted
     */
    private boolean permissionGrantedForWrite() {
        if (mContext != null) {
            return mContext.checkCallingPermission(WRITE_PERMISSION)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return false;
    }
}
