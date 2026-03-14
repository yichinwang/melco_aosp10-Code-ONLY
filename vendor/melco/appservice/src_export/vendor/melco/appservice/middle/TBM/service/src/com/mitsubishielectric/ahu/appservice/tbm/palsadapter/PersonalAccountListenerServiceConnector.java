/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.palsadapter;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PALS_NULL_BINDER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PALS_SERVICE_CONNECTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PALS_SERVICE_CONNECTED_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PALS_SERVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PALS_SERVICE_DISCONNECTED_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.PALS_SERVICE_NOT_FOUND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

public final class PersonalAccountListenerServiceConnector {

    private final IPersonalAccountListener mPersonalAccountListener;
    private final ServiceConnection mServiceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (service != null) {
                MLog.i(TBM_FUNCTION_ID, PALS_SERVICE_CONNECTED);
                mPersonalAccountListenerService =
                        IPersonalAccountListenerService.Stub.asInterface(service);
                try {
                    mPersonalAccountListenerService.registerCallBack(mPersonalAccountListener);
                } catch (RemoteException e) {
                    logException(PALS_SERVICE_CONNECTED_REMOTE_EXCEPTION, e);
                }
            } else {
                MLog.w(TBM_FUNCTION_ID, PALS_NULL_BINDER);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            MLog.w(TBM_FUNCTION_ID, PALS_SERVICE_DISCONNECTED);
            try {
                mPersonalAccountListenerService.unregisterCallback(mPersonalAccountListener);
                mPersonalAccountListenerService = null;
            } catch (RemoteException e) {
                logException(PALS_SERVICE_DISCONNECTED_REMOTE_EXCEPTION, e);
            }
        }
    };

    private IPersonalAccountListenerService mPersonalAccountListenerService;

    public PersonalAccountListenerServiceConnector(Context context,
            IPersonalAccountListener listener) {
        mPersonalAccountListener = listener;
        bindPersonalAccountListenerService(context);
    }

    private void bindPersonalAccountListenerService(Context context) {
        Intent profileServiceIntent = new Intent();
        profileServiceIntent.setAction(PersonalAccountListenerConstants.SERVICE_BIND_ACTION);
        profileServiceIntent.setClassName(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME,
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                        + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
        profileServiceIntent.putExtra(
                PersonalAccountListenerConstants.BINDER_TYPE,
                PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);
        boolean bindingResult = context.bindService(profileServiceIntent,
                mServiceConnection, Context.BIND_AUTO_CREATE);
        if (!bindingResult) {
            MLog.w(TBM_FUNCTION_ID, PALS_SERVICE_NOT_FOUND);
        }
    }
}
