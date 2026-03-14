/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.fssadapter;

import static android.content.Context.BIND_AUTO_CREATE;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.FSS_CONN_SERVICE_CONNECTED_NULL_BINDER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.FSS_CONN_SERVICE_CONNECTED_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.FSS_CONN_SERVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.FSS_CONN_TRY_BIND_SERVICE_NOT_FOUND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

public final class FssConnector implements IFssConnector {

    private final ServiceConnection mFssConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            if (service != null) {
                MLog.i(TBM_FUNCTION_ID, FSS_CONN_SERVICE_CONNECTED_SUCCESS);
                mFeatureSetService = IFeatureSetService.Stub.asInterface(service);
            } else {
                MLog.w(TBM_FUNCTION_ID, FSS_CONN_SERVICE_CONNECTED_NULL_BINDER);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            MLog.w(TBM_FUNCTION_ID, FSS_CONN_SERVICE_DISCONNECTED);
            mFeatureSetService = null;
        }
    };

    private IFeatureSetService mFeatureSetService;

    public FssConnector(Context context) {
        bindFeatureSetService(context);
    }

    @Override
    public IFeatureSetService getFeatureSetService() {
        return mFeatureSetService;
    }

    private void bindFeatureSetService(Context context) {
        ComponentName componentName = new ComponentName(
                Const.FEATURE_SET_SERVICE_PACKAGE,
                Const.FEATURE_SET_SERVICE_CLASS_NAME);
        Intent fssIntent = new Intent();
        fssIntent.setComponent(componentName);
        boolean bindingResult = context.bindService(fssIntent, mFssConnection, BIND_AUTO_CREATE);
        if (!bindingResult) {
            MLog.w(TBM_FUNCTION_ID, FSS_CONN_TRY_BIND_SERVICE_NOT_FOUND);
        }
    }
}
