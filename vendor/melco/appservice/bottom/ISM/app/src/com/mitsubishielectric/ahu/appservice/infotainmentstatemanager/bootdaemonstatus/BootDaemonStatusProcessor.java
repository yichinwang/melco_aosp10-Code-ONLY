/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.BDSP_BOOT_DAEMON_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.BDSP_ILLEGAL_SCREEN_PROGRESS;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.BDSP_NOTIFY_BOOT_DAEMON_STATE_FAIL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EBootDaemonStatus;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IBootDaemonStatusListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * This class notifies Screen Progress status to internal listeners upon receiving Boot Daemon
 * status = 'Finished' from VPS
 */
public class BootDaemonStatusProcessor extends IBootDaemonStatusListener.Stub {
    private final List<IBootDaemonStatusProcessorListener> mListeners = new ArrayList<>();

    public void addListener(IBootDaemonStatusProcessorListener listener) {
        mListeners.add(
                Objects.requireNonNull(
                        listener,
                        "ISM. BootDaemonStatusProcessor. "
                                + "IBootDaemonStatusProcessorListener is null"));
    }

    @Override
    public void notifyBootDaemonStatus(
            EBootDaemonStatus bootDaemonStatus, EScreenProgress screenProgress)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                BDSP_BOOT_DAEMON_STATE_CHANGED,
                "BootDaemon status: " + bootDaemonStatus + ", Screen: " + screenProgress);

        if (bootDaemonStatus == EBootDaemonStatus.FINISH) {
            processBootDaemonFinish(screenProgress);
        }
    }

    private void processBootDaemonFinish(EScreenProgress screenProgress) {
        if (screenProgress == EScreenProgress.UNKNOWN) {
            MLog.w(ISM_FUNCTION_ID, BDSP_ILLEGAL_SCREEN_PROGRESS, screenProgress.toString());
            return;
        }

        for (IBootDaemonStatusProcessorListener listener : mListeners) {
            try {
                listener.bootDaemonFinished(screenProgress);
            } catch (Exception e) {
                logException(BDSP_NOTIFY_BOOT_DAEMON_STATE_FAIL, e);
            }
        }
    }
}
