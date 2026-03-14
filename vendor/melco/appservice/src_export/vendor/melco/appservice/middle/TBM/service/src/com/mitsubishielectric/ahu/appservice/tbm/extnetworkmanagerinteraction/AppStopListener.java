/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppStopListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_ON_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

public final class AppStopListener implements IAppStopListener {

    private final ITbmEntityController mEntityController;
    private final INetworkBindingProcessor mNetworkBindingProcessor;

    public AppStopListener(ITbmEntityController controller,
            INetworkBindingProcessor networkBindingProcessor) {
        Objects.requireNonNull(controller, "TBM.AppStopListener: " +
                               "ITbmEntityController shouldn't be null");
        mEntityController = controller;
        mNetworkBindingProcessor = networkBindingProcessor;
    }

    @Override
    public void onAppStop() {
        MLog.i(TBM_FUNCTION_ID, TBM_EXNTM_ON_APP_STOP);
        mEntityController.setEntityAvailable(false);
        mNetworkBindingProcessor.updateBindingStatus(false);
    }
}
