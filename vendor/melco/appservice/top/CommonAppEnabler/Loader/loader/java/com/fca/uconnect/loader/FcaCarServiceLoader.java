/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.fca.ahu.lib.fcacarlib.EVManager;
import com.fca.ahu.lib.fcacarlib.SRTManager;
import com.fca.ahu.lib.fcacarlib.VehicleACNManager;
import com.fca.ahu.lib.fcacarlib.VehicleComfortManager;
import com.fca.ahu.lib.fcacarlib.VehicleCruiseControlManager;
import com.fca.ahu.lib.fcacarlib.VehicleDriveStatusManager;
import com.fca.ahu.lib.fcacarlib.VehicleExtrasManager;
import com.fca.ahu.lib.fcacarlib.VehicleHVACManager;
import com.fca.ahu.lib.fcacarlib.VehiclePowerTrainManager;
import com.fca.ahu.lib.fcacarlib.VehicleStatusManager;
import com.fca.ahu.lib.fcacarlib.VehicleTripManager;
import com.fca.ahu.lib.fcacarlib.VehicleInputManager;
import com.fca.ahu.lib.fcacarlib.VehicleConfigManager;
import com.fca.ahu.lib.fcacarlib.VehicleUnitsManager;
import com.fca.ahu.lib.fcacarlib.VehicleWarningManager;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;
import com.fca.uconnect.managers.IFcaBaseInterface;
import static com.fca.uconnect.loader.LoaderConstants.*;

/**
 * Created by Oleksandr Nikitin on 26-JUL-2019
 * <p>
 * The class implements procedures of binding
 * to FcaCarService and creating instances of
 * the FcaCarService managers.
 */
public class FcaCarServiceLoader extends BaseLoader {

    /**
     * Constructor
     *
     * @param managerName Array of Strings values.
     * @param pkgService     String package name of a service
     * @param clsService     String full name of a service
     */
    FcaCarServiceLoader(String[] managerName, String pkgService, String clsService) {
        super(managerName, pkgService, clsService);
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_FCACARSERVICE_LOADER_CREATED);
    }

    /**
     * The creation process for each manager
     *
     * @param managerName String name of the manager
     * @return Object which will be casted to the manager
     */
    @Override
    Object createManager(String managerName) {
        Object manager;
        if (IEV_MANAGER.equals(managerName)) {
            manager = new EVManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (ISRT_MANAGER.equals(managerName)) {
            manager = new SRTManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_ACN_MANAGER.equals(managerName)) {
            manager = new VehicleACNManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_COMFORT_MANAGER.equals(managerName)) {
            manager = new VehicleComfortManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_CONGIG_MANAGER.equals(managerName)) {
            manager = new VehicleConfigManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_CRUISE_CONTROL_MANAGER.equals(managerName)) {
            manager = new VehicleCruiseControlManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_DRIVE_STATUS_MANAGER.equals(managerName)) {
            manager = new VehicleDriveStatusManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_EXTRAS_MANAGER.equals(managerName)) {
            manager = new VehicleExtrasManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_HVAC_MANAGER.equals(managerName)) {
            manager = new VehicleHVACManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_INPUT_MANAGER.equals(managerName)) {
            manager = new VehicleInputManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_POWER_TRAIN_MANAGER.equals(managerName)) {
            manager = new VehiclePowerTrainManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_STATUS_MANAGER.equals(managerName)) {
            manager = new VehicleStatusManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_TRIP_MANAGER.equals(managerName)) {
            manager = new VehicleTripManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_UNITS_MANAGER.equals(managerName)) {
            manager = new VehicleUnitsManager((IFcaCarServiceInterface) mAidlInterface);
        } else if (IVEHICLE_WARNING_MANAGER.equals(managerName)) {
            manager = new VehicleWarningManager((IFcaCarServiceInterface) mAidlInterface);
        } else {
            manager = null;
        }
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_FCACARSERVICE_MANAGER_CREATED,
                managerName);
        return manager;
    }

    /**
     * Implementation with IFcaCarServiceInterface aidl interface.
     *
     * @return ServiceConnection to corresponding service.
     */
    @Override
    ServiceConnection createServiceConnection() {
        ServiceConnection fcaCarServiceConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                mAidlInterface = IFcaCarServiceInterface.Stub.asInterface(service);
                if (mAidlInterface != null) {
                    MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_FCACARSERVICECONNECTION_CONNECTED);
                    sendConnectedCallBack();
                }
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_FCACARSERVICECONNECTION_DISCONNECTED);
                sendDisconnectedCallBack();
            }
        };
        return fcaCarServiceConnection;
    }
}
