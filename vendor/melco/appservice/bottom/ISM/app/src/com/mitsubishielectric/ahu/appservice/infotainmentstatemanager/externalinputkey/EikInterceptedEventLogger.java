/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKIEL_IGNORE_ONKEYCB;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EIKIEL_IGNORE_ONKEYLONGCB;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/** The purpose of this class is to read and discard key delivery events */
public final class EikInterceptedEventLogger extends IExternalInputKeyServiceListener.Stub {
    @Override
    public void onKeyCB(int key, int value, int priority) throws RemoteException {
        MLog.i(ISM_FUNCTION_ID, EIKIEL_IGNORE_ONKEYCB, key, value, priority);
    }

    @Override
    public void onKeyLongPressCB(int key) throws RemoteException {
        MLog.i(ISM_FUNCTION_ID, EIKIEL_IGNORE_ONKEYLONGCB, key);
    }

    @Override
    public void onKeyShortPressCB(int key) throws RemoteException {
        // STUB
    }
}
