/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.variantinfo;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import com.fca.uconnect.managers.IVariantInfo;
import com.fca.ahu.lib.variantinfolib.VariantInfo;
import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface.IFcaVariantInfoService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.connections.IServiceConnectionHandler;
import com.mitsubishielectric.ahu.lib.utillib.connections.ServiceConnector;

/**
 * The implementation of ServiceConnection to VariantInfo
 */
public final class VariantInfoConnection {

    private static final String PKG_VARIANT_INFO_SERVICE =
       "com.mitsubishielectric.ahu.appservice.fcacarserviceconnected";

    private static final String CLS_VARIANT_INFO_SERVICE =
       "com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.FcaVariantInfoService";

    private static final String LOG_TAG = AppManagerService.class.getSimpleName();

    private final ServiceConnector mConnector;

    public VariantInfoConnection(Context context) {
        mConnector = new ServiceConnector(context, LOG_TAG, mConnectionHandler,
                new ComponentName(PKG_VARIANT_INFO_SERVICE, CLS_VARIANT_INFO_SERVICE));
    }

    public void connect() {
        mConnector.connectToService();
    }

    public void disconnect() {
        mConnector.disconnectFromService();
    }

    private final IServiceConnectionHandler mConnectionHandler = new IServiceConnectionHandler() {

        private VariantInfoConnectionEstablisher mEstablisher;

        @Override
        public boolean initManager(ComponentName componentName, IBinder binder) {
            if (binder == null) {
                MLog.w(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.LOG_ID_VI_NULLED_BINDER);
                return false;
            }

            VarianInfoManager manager = VarianInfoManager.getInstance();
            manager.setVariantInfo(
                    new VariantInfo(IFcaVariantInfoService.Stub.asInterface(binder)));
            int tbmPresentValue = manager.getTBMPresentAvoidingCache();
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_VI_INIT_MANAGER_TBM_VAL, tbmPresentValue);
            if (tbmPresentValue == IVariantInfo.VALUE_STATE_SNA) {
                manager.setCachedTBMPresent(AppManagerLoader.PROPERTY_NOT_SUPPORTED_VALUE);
                mEstablisher = new VariantInfoConnectionEstablisher();
                mEstablisher.start();
            } else {
                manager.setCachedTBMPresent(tbmPresentValue);
                AppManagerLoader.getInstance().launch();
                MLog.i(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_VI_CONNECTED);
            }

            return true;
        }

        @Override
        public boolean uninitManager(ComponentName componentName) {
            MLog.i(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_VI_DISCONNECTED);
            VarianInfoManager manager = VarianInfoManager.getInstance();
            if (mEstablisher != null) {
                mEstablisher.stop();
            }
            manager.setVariantInfo(null);
            return true;
        }

    };

}
