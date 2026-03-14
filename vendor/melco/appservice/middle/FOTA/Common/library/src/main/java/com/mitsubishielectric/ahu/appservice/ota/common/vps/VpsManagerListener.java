/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.vps;

import android.app.Service;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

public class VpsManagerListener extends IVehiclePowerServiceListener.Stub {
    private VehiclePowerServiceManager mVpsManager;
    private IVpsManagerListener mIVpsManagerListener;
    private final String mClassName;

    public VpsManagerListener(Class<? extends Service>  clazz) {
        mClassName = clazz.getCanonicalName();
       IBinder esmBinder = ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE);
       VehiclePowerServiceManager.setBinder(esmBinder);
       mVpsManager = VehiclePowerServiceManager.getInstance();
       try {
           mVpsManager.subscribeApp(this, mClassName);
       } catch (RemoteException e) {
           CommonLog.e(LibOtaCommonLog.LogID.VPS_MANAGER_EXCEPTION, e.toString());
       }
    }

    public void setListener(IVpsManagerListener vpsManagerListener) {
        mIVpsManagerListener = vpsManagerListener;
    }

    @Override
    public void onAppStart() {
        if (mIVpsManagerListener != null) {
            mIVpsManagerListener.onAppStart();
        } else {
            startProcessingComplete();
        }
    }

    @Override
    public void onAppRestart() {
        if (mIVpsManagerListener != null) {
            mIVpsManagerListener.onAppRestart();
        } else {
            restartProcessingComplete();
        }
    }

    @Override
    public void onAppStop() {
        if (mIVpsManagerListener != null) {
            mIVpsManagerListener.onAppStop();
        } else {
            stopProcessingComplete();
        }
    }

    @Override
    public void onAppResume() {
        if (mIVpsManagerListener != null) {
            mIVpsManagerListener.onAppResume();
        } else {
            resumeProcessingComplete();
        }
    }

    public void stopProcessingComplete() {
        if (mVpsManager != null) {
            try {
                CommonLog.d(LibOtaCommonLog.LogID.VPS_MANAGER_STOP_PROCESSING);
                mVpsManager.stopCompleteApp(mClassName);
            } catch (RemoteException e) {
                CommonLog.e(LibOtaCommonLog.LogID.VPS_MANAGER_EXCEPTION, e.toString());
            }
        } else {
            CommonLog.e(LibOtaCommonLog.LogID.VPS_MANAGER_IS_NULL);
        }
    }

    public void resumeProcessingComplete() {
        if (mVpsManager != null) {
            try {
                CommonLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, "VpsManagerListener: resume processing complete");
                mVpsManager.resumeCompleteApp(mClassName);
            } catch (RemoteException e) {
                CommonLog.e(LibOtaCommonLog.LogID.VPS_MANAGER_EXCEPTION, e.toString());
            }
        } else {
            CommonLog.e(LibOtaCommonLog.LogID.VPS_MANAGER_IS_NULL);
        }
    }

    public void startProcessingComplete() {
        if (mVpsManager != null) {
            try {
                CommonLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, "VpsManagerListener: start processing complete");
                mVpsManager.startComplete(mClassName);
            } catch (RemoteException e) {
                CommonLog.e(LibOtaCommonLog.LogID.VPS_MANAGER_EXCEPTION, e.toString());
            }
        } else {
            CommonLog.e(LibOtaCommonLog.LogID.VPS_MANAGER_IS_NULL);
        }
    }

    public void restartProcessingComplete() {
        if (mVpsManager != null) {
            try {
                CommonLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, "VpsManagerListener: restart processing complete");
                mVpsManager.restartCompleteApp(mClassName);
            } catch (RemoteException e) {
                CommonLog.e(LibOtaCommonLog.LogID.VPS_MANAGER_EXCEPTION, e.toString());
            }
        } else {
            CommonLog.e(LibOtaCommonLog.LogID.VPS_MANAGER_IS_NULL);
        }
    }

}
