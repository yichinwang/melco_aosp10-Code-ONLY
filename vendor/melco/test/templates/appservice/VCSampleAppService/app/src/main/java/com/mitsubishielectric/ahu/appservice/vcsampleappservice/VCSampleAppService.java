/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.vcsampleappservice;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import static com.mitsubishielectric.ahu.appservice.vcsampleappservice.VCSampleAppServiceLog.SAMPLE_FUNCTION_ID;

public class VCSampleAppService extends Service {

    private static final int ERROR_RET = -1;
    private static final int MAX_ARRAY_SIZE = 1024;

    private static final String CONFIG_VALUE = "Config_value";

    private VCSampleServiceConnecter mServiceConnecter = null;
    private ServiceLog mServiceLog = null;

    /**
     * Type of vehicle config to read
     */
    private enum CONFIG_TYPE {
        INT,
        BYTE,
        BYTE_ARRAY,
        STRING
    }

    /**
     * Lifecycle onCreate.
     */
    @Override
    public void onCreate() {
        super.onCreate();

        // Required if using logdog.
        MLog.initialize(SAMPLE_FUNCTION_ID, VCSampleAppServiceLog.logMessageFormats);
        String className = VCSampleAppService.class.getCanonicalName();
        mServiceLog = new ServiceLog(SAMPLE_FUNCTION_ID, className);
        mServiceLog.logOnCreate();

        mServiceConnecter = new VCSampleServiceConnecter(this, className, SAMPLE_FUNCTION_ID);

        // Should implement for using Extended FW.
        // register BroadcastReceiver of Extended Service Manager.
        mServiceConnecter.registerEsmBroadcastReceiver();
    }

    /**
     * Lifecycle onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();

        // Should implement for using Extended FW.
        // unsubscribe to Vehicle Power Service.
        // unregister BroadcastReceiver of Extended Service Manager.
        mServiceLog.logOnDestroy();
        mServiceConnecter.disconnect();
    }

    /**
     * onStartCommand.
     * called from VehiclePowerService at coldboot or from ActiveManager at selfreboot.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mServiceLog.logOnStartCommand();
        super.onStartCommand(intent, flags, startId);

        // Should implement for using Extended FW.
        // connect to Extended FW Manager.
        // and should return START_STICKY.
        mServiceConnecter.connectToEsm(intent);

        return START_STICKY;
    }

    /**
     * onBind().
     * Implementation that considers the operation when called before onStartCommand.
     *
     * @param intent The Intent that was used to bind to this service.
     */
    @Override
    public IBinder onBind(Intent intent) {
        mServiceLog.logOnBind();
        mServiceConnecter.connectToEsm(null);
        return mBinder;
    }

    /**
     * Define your application's IBinder.
     */
    private final IVCSampleAppService.Stub mBinder = new IVCSampleAppService.Stub() {
        @Override
        public int getVehicleConfig(String configName, int configType, Bundle configValue)
                throws RemoteException {
            int ret = ERROR_RET;
            if (configName == null || configValue == null) {
                MLog.e(SAMPLE_FUNCTION_ID, VCSampleAppServiceLog.LogID.VEHICLE_CONFIG_STRING);
                return ret;
            }
            CONFIG_TYPE type = CONFIG_TYPE.values()[configType];
            switch (type) {
                case INT:
                    VCInt vcInt = new VCInt();
                    ret = VehicleConfigManager.getInstance().getInt(configName, vcInt);
                    configValue.putInt(CONFIG_VALUE, vcInt.value);
                    break;
                case BYTE:
                    VCByte vcByte = new VCByte();
                    ret = VehicleConfigManager.getInstance().getByte(configName, vcByte);
                    configValue.putByte(CONFIG_VALUE, vcByte.value);
                    break;
                case BYTE_ARRAY:
                    byte[] vcByteArray = new byte[MAX_ARRAY_SIZE];
                    ret = VehicleConfigManager.getInstance().getByteArray(configName, vcByteArray);
                    configValue.putByteArray(CONFIG_VALUE, vcByteArray);
                    break;
                case STRING:
                    VCString vcString = new VCString();
                    ret = VehicleConfigManager.getInstance().getString(configName, vcString);
                    configValue.putString(CONFIG_VALUE, vcString.value);
                    break;
                default:
                    break;
            }
            return ret;
        }
    };
}
