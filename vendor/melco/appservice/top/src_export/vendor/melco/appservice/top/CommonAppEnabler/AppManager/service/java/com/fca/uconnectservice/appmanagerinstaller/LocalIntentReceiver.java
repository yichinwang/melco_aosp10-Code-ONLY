/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.appmanagerinstaller;

import android.content.IIntentReceiver;
import android.content.IIntentSender;
import android.content.Intent;
import android.content.IntentSender;
import android.os.Bundle;
import android.os.IBinder;

import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.Utils;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;

/**
 * The add-on for AppManagerInstaller
 * <p> This class receive intents from PackageManager
 */
public class LocalIntentReceiver {

    /**
     * The queue of received broadcast
     */
    private final SynchronousQueue<Intent> mResult = new SynchronousQueue<>();

    /**
     * A description of an Intent and target action to perform with it.
     */
    private IIntentSender.Stub mLocalSender = new IIntentSender.Stub() {
        @Override
        public void send(int code, Intent intent, String resolvedType, IBinder whitelistToken,
                IIntentReceiver finishedReceiver, String requiredPermission, Bundle options) {
            try {
                mResult.offer(intent, 5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                MLog.w(AppManagerInstallerLog.FUNC_ID,
                        AppManagerInstallerLog.LOG_ID_EXCEPTION_INTERRUPTED,
                        Utils.getLastMethodFromThrowable(e));
                Thread.currentThread().interrupt();
            }
        }
    };

    /**
     * @return create intent sender
     */
    public IntentSender getIntentSender() {
        return new IntentSender((IIntentSender) mLocalSender);
    }

    /**
     * @return intent from received broadcast
     */
    public Intent getResult() throws InterruptedException {
        return mResult.take();
    }

}
