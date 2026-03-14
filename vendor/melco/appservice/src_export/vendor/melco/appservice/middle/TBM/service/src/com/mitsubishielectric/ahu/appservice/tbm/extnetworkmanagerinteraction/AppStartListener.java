/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppRestartListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppResumeListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppStartListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_EXNTM_ON_APP_START;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

public final class AppStartListener implements IAppStartListener, IAppRestartListener,
        IAppResumeListener {

    private final IExtNetworkManagerNotificator mExtNetworkManagerNotificator;
    private boolean mAppStarted;

    public AppStartListener(IExtNetworkManagerNotificator notificator) {
        Objects.requireNonNull(notificator, "TBM.AppStartListener: " +
                               "ExtNetworkManagerNotificator shouldn't be null");
        mExtNetworkManagerNotificator = notificator;
    }

    @Override
    public void onAppStart() {
        if (!mAppStarted) {
            MLog.i(TBM_FUNCTION_ID, TBM_EXNTM_ON_APP_START);
            mExtNetworkManagerNotificator.registerPlugin();
            mAppStarted = true;
        }
    }

    @Override
    public void onAppRestart() {
        onAppStart();
    }

    @Override
    public void onAppResume() {
        onAppStart();
    }
}
