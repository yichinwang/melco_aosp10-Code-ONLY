/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.personalaccount;

import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.FCAProfile;
import android.os.RemoteException;

import java.util.Objects;

/**
 * This class is API to PersonalAccountService in AppManager project
 */
public class PersonalAccountManager {

    private IPersonalAccountServiceCallback mPersonalAccountServiceCallback;
    private IPersonalAccountCloudInterface mPersonalAccountCloudInterface;

    void setService(IPersonalAccountServiceCallback service) {
        mPersonalAccountServiceCallback = service;
        try {
            if (service != null) {
                mPersonalAccountCloudInterface = service.registerCloudInterfaces();
            }
        } catch (RemoteException e) {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_PAS_SET_SERVICE_REMOTE_EXCEPTION,
                    Objects.toString(e.getMessage()));
        }
    }

    public void registerCallBack() throws RemoteException {
        if (mPersonalAccountServiceCallback != null && mPersonalAccountCloudInterface != null) {
            mPersonalAccountServiceCallback.registerProfileManagerCallBack(
                    new PersonalAccountCallback().getCallback());
            FCAProfile fcaProfile = mPersonalAccountCloudInterface.getCurrentProfile();
            if (fcaProfile != null) {
                PersonalAccountCallback.determineCurrentValetMode(fcaProfile.getProfileId());
            }
        } else {
            MLog.e(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_PAS_REG_CB_NULLED_CB);
        }
    }

    public void unregisterCallback() throws RemoteException {
        if (mPersonalAccountServiceCallback != null) {
            mPersonalAccountServiceCallback.unregisterProfileManagerCallBack(
                    new PersonalAccountCallback().getCallback());
        } else {
            MLog.e(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_PAS_UNREG_CB_NULLED_CB);
        }
    }

}
