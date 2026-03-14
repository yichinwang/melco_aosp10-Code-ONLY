/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_PID;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_ON_OFF_ACTION_TIMEOUT_MS;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ACTION_WRAPPER_DO_ACTION;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.pppconservice.PppLogWrapper;
import com.mitsubishielectric.ahu.efw.pppconservice.Properties;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class PppActionWrapper {

    public static final int PERMITS = 1;
    public static final int TIMEOUT_MS = Properties.getIntProp(PROP_PPP_ON_OFF_ACTION_TIMEOUT_MS);
    private final PppLogWrapper mLog = new PppLogWrapper();
    private final ExtNetworkControllerManager mController =
            ExtNetworkControllerManager.getInstance();
    private final Semaphore mSem = new Semaphore(PERMITS);

    public boolean doAction(ParcelUuid uuid, boolean available, PppConnectionCommand config) {
        mLog.i(PPP_ACTION_WRAPPER_DO_ACTION, "act: " + (available ? "enable" : "disable"));
        AtomicBoolean remoteResult = new AtomicBoolean(false);
        IResultCallback callback =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        if (i == ResultCode.RC_OK.getCode()) {
                            mLog.i(PPP_ACTION_WRAPPER_DO_ACTION, "remoteAction: success");
                            if (available) {
                                int pid = Integer.parseInt(s);
                                mLog.i(
                                        PPP_ACTION_WRAPPER_DO_ACTION,
                                        "remoteAction ppp PID: " + pid);
                                mController.setExtraData(
                                        uuid,
                                        PPPD_PID,
                                        String.valueOf(pid),
                                        new Stub() {
                                            @Override
                                            public void onFinish(int i, String s) {
                                                mLog.i(
                                                        PPP_ACTION_WRAPPER_DO_ACTION,
                                                        "remoteAction ppp pid set result"
                                                                + ResultCode
                                                                        .getStringRepresentationFor(
                                                                                i));
                                            }
                                        });
                            } else {
                                mController.setExtraData(
                                        uuid,
                                        PPPD_PID,
                                        null,
                                        new Stub() {
                                            @Override
                                            public void onFinish(int i, String s) {
                                                mLog.i(
                                                        PPP_ACTION_WRAPPER_DO_ACTION,
                                                        "remoteAction ppp pid set result"
                                                                + ResultCode
                                                                        .getStringRepresentationFor(
                                                                                i));
                                            }
                                        });
                            }
                            remoteResult.set(true);
                            mSem.release();
                        }
                    }
                };

        try {
            if (mSem.tryAcquire()) {
                if (available) {
                    mController.addPpp(config, callback);
                } else {
                    mController.removePpp(config.getPppId(), callback);
                }
                remoteResult.set(checkSemaphore());
            } else {
                mLog.i(PPP_ACTION_WRAPPER_DO_ACTION, "Fail during last CB call");
                mSem.release();
            }
        } catch (InterruptedException e) {
            mLog.i(
                    PPP_ACTION_WRAPPER_DO_ACTION,
                    "Exception during action performing" + e.getMessage());
            Thread.currentThread().interrupt();
        }

        return remoteResult.get();
    }

    private boolean checkSemaphore() throws InterruptedException {
        boolean result = false;
        if (mSem.tryAcquire(TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
            result = true;
        } else {
            mLog.i(PPP_ACTION_WRAPPER_DO_ACTION, "remoteAction: timeout");
        }
        mSem.release();
        return result;
    }
}
