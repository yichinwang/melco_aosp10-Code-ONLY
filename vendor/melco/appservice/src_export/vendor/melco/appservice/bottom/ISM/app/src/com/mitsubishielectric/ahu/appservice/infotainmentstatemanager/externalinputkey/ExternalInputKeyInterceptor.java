/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKI_INTERCEPTION_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKI_INTERCEPTION_ON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** This class implements key interception functionality */
public final class ExternalInputKeyInterceptor implements IExternalInputKeyInterceptor {
    private final ExternalInputKeyManager mExternalInputKeyManager;
    private final IExternalInputKeyServiceListener mExternalInputKeyServiceListener;

    private final List<KeyPriorityPair> mKeyPriorityList =
            Arrays.asList(
                    new KeyPriorityPair(EKey.BROWSE_ENTER, EKeyPriority.PRIORITY_MAX),
                    new KeyPriorityPair(EKey.TUNE_SCROLL, EKeyPriority.PRIORITY_MAX));

    public ExternalInputKeyInterceptor(
            ExternalInputKeyManager externalInputKeyManager,
            IExternalInputKeyServiceListener externalInputKeyServiceListener) {
        mExternalInputKeyManager =
                Objects.requireNonNull(
                        externalInputKeyManager,
                        "ISM. ExternalInputKeyInterceptor. externalInputKeyManager is null");
        mExternalInputKeyServiceListener =
                Objects.requireNonNull(
                        externalInputKeyServiceListener,
                        "ISM. ExternalInputKeyInterceptor. externalInputKeyServiceListener is null");
    }

    @Override
    public void keyInterceptionOn() {
        MLog.i(ISM_FUNCTION_ID, EIKI_INTERCEPTION_ON);
        for (KeyPriorityPair pair : mKeyPriorityList) {
            mExternalInputKeyManager.subscribeKeyPress(pair, mExternalInputKeyServiceListener);
        }
    }

    @Override
    public void keyInterceptionOff() {
        MLog.i(ISM_FUNCTION_ID, EIKI_INTERCEPTION_OFF);
        for (KeyPriorityPair pair : mKeyPriorityList) {
            mExternalInputKeyManager.unsubscribeKeyPress(
                    pair.getKeyCode(), mExternalInputKeyServiceListener);
        }
    }
}
