/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.vcsampleappservice;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.efwutils.ServiceConnecter;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.IVehiclePowerServiceListenerLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import static com.mitsubishielectric.ahu.appservice.vcsampleappservice.VCSampleAppServiceLog.SAMPLE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_READER_SERVICE;

public class VCSampleServiceConnecter extends ServiceConnecter {

    private final String mClassName;
    private final int mLogFuncId;
    private IVehiclePowerServiceListenerLog mVehiclePowerServiceListenerLog;

    public VCSampleServiceConnecter(Context context, String name, int functionId) {
        super(context, name);
        this.mClassName = name;
        this.mLogFuncId = functionId;
        this.mVehiclePowerServiceListenerLog = new IVehiclePowerServiceListenerLog(SAMPLE_FUNCTION_ID, name);
    }

    /**
     * This API register ESM Broadcast Receiver for reboot.
     */
    @Override
    public void registerEsmBroadcastReceiver() {
        setVpsListener(mVehiclePowerServiceListener);
        super.registerEsmBroadcastReceiver();
    }

    /**
     * This API notifies that ESM is connected.
     * So, application can request to obtain other Extended FW's IBinder by connectToExtendedFw().
     */
    @Override
    public void onEsmConnected() {
        // **********************************************************
        //   Should implement for each accessing Extended FW service.
        // **********************************************************
        connectToExtendedFw(VEHICLE_CONFIG_READER_SERVICE);
    }

    /**
     * This API notifies that an Extended FW is connected with its IBinder.
     * So, application can access it after setting the IBinder by setBinder().
     *
     * @param serviceName Name of Extended FW which is connected.
     * @param iBinder     IBinder of Extended FW which is connected.
     */
    @Override
    public void onExtendedFwConnected(String serviceName, IBinder iBinder) {
        switch (serviceName) {
            // **********************************************************
            //   Should implement for each accessing Extended FW service.
            // **********************************************************
            case VEHICLE_CONFIG_READER_SERVICE:
                VehicleConfigManager.setReaderBinder(iBinder);
                break;
            default:
                MLog.w(mLogFuncId, VCSampleAppServiceLog.LogID.UNKNOWN_SERVICE, serviceName);
                return;
        }
        MLog.i(mLogFuncId, VCSampleAppServiceLog.LogID.CONNECTED_SERVICE, serviceName);
    }

    /**
     * This listner provides function to recieve power state notifications from Vehicle Power Service.
     */
    private final IVehiclePowerServiceListener mVehiclePowerServiceListener =
            new IVehiclePowerServiceListener.Stub() {
                @Override
                public void onAppStart() {
                    // called in onAppStart() IVehiclePowerServiceListener.
                    // So, you can implement procedure for coldboot here.
                    mVehiclePowerServiceListenerLog.logOnAppStart();

                    // After completing the necessary procedure, notify startComplete()
                    try {
                        VehiclePowerServiceManager.getInstance().startComplete(mClassName);
                    } catch (RemoteException e) {
                        MLog.w(mLogFuncId, VCSampleAppServiceLog.LogID.STARTCOMPLETE_ERROR);
                    }
                }

                @Override
                public void onAppStop() {
                    // called in onAppStop() IVehiclePowerServiceListener.
                    // So, you can implement procedure for suspend here.
                    // mVehiclePowerServiceListenerLog.logOnAppStop();

                    // After completing the necessary procedure, notify stopCompleteApp()
                    try {
                        VehiclePowerServiceManager.getInstance().stopCompleteApp(mClassName);
                    } catch (RemoteException e) {
                        MLog.w(mLogFuncId, VCSampleAppServiceLog.LogID.STOPCOMPLETE_ERROR);
                    }
                }

                @Override
                public void onAppRestart() {
                    // called in onAppRestart() IVehiclePowerServiceListener.
                    // So, you can implement procedure for suspend cancel here.
                    mVehiclePowerServiceListenerLog.logOnAppRestart();

                    // After completing the necessary procedure, notify restartCompleteApp()
                    try {
                        VehiclePowerServiceManager.getInstance().restartCompleteApp(mClassName);
                    } catch (RemoteException e) {
                        MLog.w(mLogFuncId, VCSampleAppServiceLog.LogID.RESTARTCOMPLETE_ERROR);
                    }
                }

                @Override
                public void onAppResume() {
                    // called in onAppRestart() IVehiclePowerServiceListener.
                    // So, you can implement procedure for resume here.
                    mVehiclePowerServiceListenerLog.logOnAppResume();

                    // After completing the necessary procedure, notify resumeCompleteApp()
                    try {
                        VehiclePowerServiceManager.getInstance().resumeCompleteApp(mClassName);
                    } catch (RemoteException e) {
                        MLog.w(mLogFuncId, VCSampleAppServiceLog.LogID.RESUMECOMPLETE_ERROR);
                    }
                }
            };
}
