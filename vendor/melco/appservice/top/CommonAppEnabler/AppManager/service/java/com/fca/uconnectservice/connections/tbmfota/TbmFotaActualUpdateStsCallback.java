/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.connections.tbmfota;

import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.ITbmFotaActualUpdateStsCallback;
import com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface.TbmFotaActualUpdateSts;

/**
 * Implementation of ITbmFotaActualUpdateStsCallback for TBMFotaService.
 * Use {@link #getCallback()} to get this implementation
 */
final class TbmFotaActualUpdateStsCallback {

    private final static ITbmFotaActualUpdateStsCallback sCallbackImpl
            = new ITbmFotaActualUpdateStsCallback.Stub() {
        @Override
        public void onTbmFotaActualUpdateStsChange(TbmFotaActualUpdateSts state) {
            ApplicationManager.getInstance().setTBMupdate(state.isAvailable());
            MLog.d(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_FOTA_ON_UPDATE_STS_CHANGE,
                    Boolean.compare(state.isAvailable(), false));
        }
    };

    ITbmFotaActualUpdateStsCallback getCallback(){
        return sCallbackImpl;
    }
}
