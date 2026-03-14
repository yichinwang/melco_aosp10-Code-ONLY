/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.cpucomsampleappservice;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.efwutils.ServiceConnecter;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.IVehiclePowerServiceListenerLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

public class CpuComSampleServiceConnecter extends ServiceConnecter {

    private final String mClassName;
    private final int mLogFuncId;
    private ICpuComServiceErrorListener mCpuComServiceErrorListener;
    private IVehiclePowerServiceListenerLog mVehiclePowerServiceListenerLog;

    public CpuComSampleServiceConnecter(Context context, String name, int functionId) {
        super(context, name);
        this.mClassName = name;
        this.mLogFuncId = functionId;
        this.mVehiclePowerServiceListenerLog = new IVehiclePowerServiceListenerLog(functionId, name);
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
        connectToExtendedFw(Const.CPU_COM_SERVICE);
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
            case Const.CPU_COM_SERVICE:
                CpuComManager.setBinder(iBinder);

                //Subscribe Error Listener
                subscribeErrorListener();
                break;
            default:
                MLog.w(mLogFuncId, CpuComSampleAppServiceLog.LogID.UNKNOWN_SERVICE);
                break;
        }
        MLog.i(mLogFuncId, CpuComSampleAppServiceLog.LogID.CONNECTED_SERVICE);
    }

    /**
     * This API disconnects Service.
     */
    @Override
    public void disconnect() {
        if (mCpuComServiceErrorListener != null) {
            CpuComManager.getInstance().unsubscribeErrorCB(mCpuComServiceErrorListener);
        }

        super.disconnect();
    }

    /**
     * This listener provides function to receive power state notifications from Vehicle Power Service.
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
                        MLog.w(mLogFuncId, CpuComSampleAppServiceLog.LogID.STARTCOMPLETE_ERROR);
                    }
                }

                @Override
                public void onAppStop() {
                    // called in onAppStop() IVehiclePowerServiceListener.
                    // So, you can implement procedure for suspend here.
                    mVehiclePowerServiceListenerLog.logOnAppStop();

                    // After completing the necessary procedure, notify stopCompleteApp()
                    try {
                        VehiclePowerServiceManager.getInstance().stopCompleteApp(mClassName);
                    } catch (RemoteException e) {
                        MLog.w(mLogFuncId, CpuComSampleAppServiceLog.LogID.STOPCOMPLETE_ERROR);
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
                        MLog.w(mLogFuncId, CpuComSampleAppServiceLog.LogID.RESTARTCOMPLETE_ERROR);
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
                        MLog.w(mLogFuncId, CpuComSampleAppServiceLog.LogID.RESUMECOMPLETE_ERROR);
                    }
                }
            };

    /**
     * This API set ICpuComServiceErrorListener.
     *
     * @param listener ICpuComServiceErrorListener
     */
    public void setICpuComServiceErrorListener(ICpuComServiceErrorListener listener) {
        mCpuComServiceErrorListener = listener;
    }

    private void subscribeErrorListener() {
        if (mCpuComServiceErrorListener != null) {
            CpuComManager.getInstance().subscribeErrorCB(mCpuComServiceErrorListener);
        }
    }
}
