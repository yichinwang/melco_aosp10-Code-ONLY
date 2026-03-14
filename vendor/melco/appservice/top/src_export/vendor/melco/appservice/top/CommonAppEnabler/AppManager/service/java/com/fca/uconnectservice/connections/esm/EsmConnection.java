package com.fca.uconnectservice.connections.esm;

import java.util.concurrent.atomic.AtomicReference;

import com.fca.uconnectservice.FcaSecureTime;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertProviderServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.ECanArchi;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.ProxiConstants.EWifiPresence;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.requests.CompletableResponse;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

/**
 * The implementation of ServiceConnection to ESM
 */
public final class EsmConnection implements ServiceConnection {

    private static EsmConnection sConnection;

    private EsmConnection(){}

    public static EsmConnection getInstance(){
        if (sConnection == null) {
            synchronized (EsmConnection.class) {
                sConnection = new EsmConnection();
            }
        }
        return sConnection;
    }

    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_ESM_CONNECT);
        ExtSrvManager.setBinder(iBinder);
        ExtSrvManager esm = ExtSrvManager.getInstance();

        IBinder certBinder = esm.getService(Const.CERTPROVIDER_SERVICE);
        if (certBinder != null) {
            CertProviderServiceManager.setBinder(certBinder);
        }

        IBinder vehicleConfigReader = esm.getService(Const.VEHICLE_CONFIG_READER_SERVICE);
        if (vehicleConfigReader != null) {
            VehicleConfigManager.setReaderBinder(vehicleConfigReader);
            VehicleConfigManagerAdapter.getInstance()
                    .initializeConnection(VehicleConfigManager.getInstance());
            AppManagerLoader.getInstance().launch();
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        MLog.i(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_ESM_DISCONNECT);
    }

}
