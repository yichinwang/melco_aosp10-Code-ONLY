/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ECU_ONLINE_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.FEATURE_SET_SERVICE_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.FSS_BINDER_NOT_AVALIABLE;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

class FeatureSetServiceWrapper {
    private IFeatureSetService mFeatureSetService = null;

    int getMarketArea() {
        int res = -1;
        if (mFeatureSetService != null) {
            try {
                res =
                        mFeatureSetService.getIntFeature(
                                FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId());
            } catch (RemoteException e) {
                MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, FEATURE_SET_SERVICE_EXCEPTION, e.toString());
            }
        } else {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, FSS_BINDER_NOT_AVALIABLE);
        }
        return res;
    }

    int getGeographicalRegion() {
        int res = -1;
        if (mFeatureSetService != null) {
            try {
                res =
                        mFeatureSetService.getIntFeature(
                                FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId());
            } catch (RemoteException e) {
                MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, FEATURE_SET_SERVICE_EXCEPTION, e.toString());
            }
        } else {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, FSS_BINDER_NOT_AVALIABLE);
        }
        return res;
    }

    public boolean setFeatureSetServiceBinder(IBinder binder) {
        mFeatureSetService = IFeatureSetService.Stub.asInterface(binder);
        return (mFeatureSetService != null);
    }
}
