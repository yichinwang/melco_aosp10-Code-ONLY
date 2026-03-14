/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice;

import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManagerLog.LogID;

/**
 * VehicleConfigManager.
 *
 * <p>Wrapper Java class of VehicleConfigServiceReader and VehicleConfigServiceWriter.
 *
 * @version %I%, %G%
 */
public final class VehicleConfigManager {
    private static final String TAG = "VehicleConfigManager";
    private static IVehicleConfigServiceReader sServiceReader;
    private static IVehicleConfigServiceWriter sServiceWriter;

    /**
     * This static inner class contain singleton instance of VehicleConfigManager. It allows avoid
     * to use any synchronization construct in getInstance() method.
     */
    private static class SingletonHolder {
        private static final VehicleConfigManager sInstance = new VehicleConfigManager();
    }

    /**
     * For backward compability.
     *
     * @deprecated Replaced by {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED}
     */
    @Deprecated public static final int ERR_FAILED = Error.ERR_FAILED;

    /**
     * Returns a VehicleConfigManager instance.
     *
     * <p>This method is entry point to get instance.
     *
     * @return the instance of VehicleConfigManager
     * @see VehicleConfigManager
     */
    public static VehicleConfigManager getInstance() {
        return SingletonHolder.sInstance;
    }

    /**
     * Sets an IBinder instance that defines IVehicleConfigServiceReader Binder interface. The
     * binder argument must be a corresponding IBinder instance obtained from ExtServiceManager.
     *
     * <p>This method will keep the instance with static property in VehicleConfigManager.
     *
     * @param binder the IBinder instance to be injected
     */
    public static void setReaderBinder(IBinder binder) {
        sServiceReader = IVehicleConfigServiceReader.Stub.asInterface(binder);
    }

    /**
     * Sets an IBinder instance that defines IVehicleConfigServiceWriter Binder interface. The
     * binder argument must be a corresponding IBinder instance obtained from ExtServiceManager.
     *
     * <p>This method will keep the instance with static property in VehicleConfigManager.
     *
     * @param binder the IBinder instance to be injected
     */
    public static void setWriterBinder(IBinder binder) {
        sServiceWriter = IVehicleConfigServiceWriter.Stub.asInterface(binder);
    }

    /**
     * This method wraps setByte method from VehicleConfigServiceWriter.
     *
     * <p>Returns immediately {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED} if
     * IBinder instance of VehicleConfigServiceWriter wasn't set.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     */
    public int setByte(String key, byte value) {
        int result = Error.ERR_FAILED;

        if (sServiceWriter != null) {
            try {
                result = sServiceWriter.setByte(key, value);
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.SetByteNoWriterFailure,
                    Process.myPid());
        }
        return result;
    }

    /**
     * This method wraps setByteArray method from VehicleConfigServiceWriter.
     *
     * <p>Returns immediately {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED} if
     * IBinder instance of VehicleConfigServiceWriter wasn't set.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     */
    public int setByteArray(String key, byte[] value) {
        int result = Error.ERR_FAILED;

        if (sServiceWriter != null) {
            try {
                result = sServiceWriter.setByteArray(key, value);
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.SetByteArrayNoWriterFailure,
                    Process.myPid());
        }
        return result;
    }

    /**
     * This method wraps setInt method from VehicleConfigServiceWriter.
     *
     * <p>Returns immediately {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED} if
     * IBinder instance of VehicleConfigServiceWriter wasn't set.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     */
    public int setInt(String key, int value) {
        int result = Error.ERR_FAILED;

        if (sServiceWriter != null) {
            try {
                result = sServiceWriter.setInt(key, value);
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.SetIntNoWriterFailure,
                    Process.myPid());
        }
        return result;
    }

    /**
     * This method wraps setString method from VehicleConfigServiceWriter.
     *
     * <p>Returns immediately {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED} if
     * IBinder instance of VehicleConfigServiceWriter wasn't set.
     *
     * @param key the data name to be updated
     * @param value the data to be written
     * @return the status code of operation
     */
    public int setString(String key, String value) {
        int result = Error.ERR_FAILED;

        if (sServiceWriter != null) {
            try {
                result = sServiceWriter.setString(key, value);
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.SetStringNoWriterFailure,
                    Process.myPid());
        }
        return result;
    }

    /**
     * This method wraps initializeAllConfig method from VehicleConfigServiceWriter.
     *
     * @return the status code of operation
     */
    public int initializeAllConfig() {
        int result = Error.ERR_FAILED;

        if (sServiceWriter != null) {
            try {
                result = sServiceWriter.initializeAllConfig();
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.InitializeAllConfigNoWriterFailure,
                    Process.myPid());
        }
        return result;
    }

    /**
     * This method wraps getByte method from VehicleConfigServiceReader.
     *
     * <p>Returns immediately {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED} if
     * IBinder instance of IVehicleConfigServiceReader wasn't set.
     *
     * @param key the data name to be read
     * @param value the object to store read data
     * @return the status code of operation
     * @see VCByte
     */
    public int getByte(String key, VCByte value) {
        int result = Error.ERR_FAILED;

        if (sServiceReader != null) {
            try {
                result = sServiceReader.getByte(key, value);
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.GetByteNoReaderFailure,
                    Process.myPid());
        }
        return result;
    }

    /**
     * This method wraps getByteArray method from VehicleConfigServiceReader.
     *
     * <p>Returns immediately {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED} if
     * IBinder instance of IVehicleConfigServiceReader wasn't set.
     *
     * @param key the data name to be read
     * @param value the array to store read data
     * @return the status code of operation
     */
    public int getByteArray(String key, byte[] value) {
        int result = Error.ERR_FAILED;

        if (sServiceReader != null) {
            try {
                result = sServiceReader.getByteArray(key, value);
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.GetByteArrayNoReaderFailure,
                    Process.myPid());
        }
        return result;
    }

    /**
     * This method wraps getInt method from VehicleConfigServiceReader.
     *
     * <p>Returns immediately {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED} if
     * IBinder instance of IVehicleConfigServiceReader wasn't set.
     *
     * @param key the data name to be read
     * @param value the object to store read data
     * @return the status code of operation
     * @see VCInt
     */
    public int getInt(String key, VCInt value) {
        int result = Error.ERR_FAILED;

        if (sServiceReader != null) {
            try {
                result = sServiceReader.getInt(key, value);
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.GetIntNoReaderFailure,
                    Process.myPid());
        }
        return result;
    }

    /**
     * This method wraps getString method from VehicleConfigServiceReader.
     *
     * <p>Returns immediately {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED} if
     * IBinder instance of IVehicleConfigServiceReader wasn't set.
     *
     * @param key the data name to be read
     * @param value the object to store read data
     * @return the status code of operation
     * @see VCString
     */
    public int getString(String key, VCString value) {
        int result = Error.ERR_FAILED;

        if (sServiceReader != null) {
            try {
                result = sServiceReader.getString(key, value);
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.GetStringNoReaderFailure,
                    Process.myPid());
        }
        return result;
    }

    /**
     * This method wraps getValueSizeInBytes method from VehicleConfigServiceReader.
     *
     * <p>Returns immediately {@link com.mitsubishielectric.ahu.efw.lib.common.Error#ERR_FAILED} if
     * IBinder instance of IVehicleConfigServiceReader wasn't set.
     *
     * @param key the data name to be read
     * @param value the object to store read data
     * @return the status code of operation
     * @see VCInt
     */
    public int getValueSizeInBytes(String key, VCInt value) {
        int result = Error.ERR_FAILED;

        if (sServiceReader != null) {
            try {
                result = sServiceReader.getValueSizeInBytes(key, value);
            } catch (RemoteException ec) {
            }
        } else {
            MLog.w(
                    MLog.VEHICLECONFIG_MANAGER_FUNCTION_ID,
                    LogID.GetValueSizeNoReaderFailure,
                    Process.myPid());
        }
        return result;
    }
}
