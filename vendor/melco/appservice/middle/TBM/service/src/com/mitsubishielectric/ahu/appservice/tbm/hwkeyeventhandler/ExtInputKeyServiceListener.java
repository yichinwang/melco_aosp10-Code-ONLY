/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECEIKSL_ONKEYCB_IGNORE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECEIKSL_ONKEYLONGPRESSCB_IGNORE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;

/**
 * ECallExternalInputKeyServiceListener class serve to ignore (do nothing) in case of method
 * invocation
 *
 * Should not be tested (platform dependent code).
 */
final class ExtInputKeyServiceListener extends IExternalInputKeyServiceListener.Stub {

    /**
     * Listener method for getting external input key press notifications.
     * @param     key : Pressed key name.
     * @param     value : Pressed key action.
     * @param     priority : pressed key priority.
     */
    @Override
    public void onKeyCB(int key, int value, int priority) {
        MLog.i(TBM_FUNCTION_ID, ECEIKSL_ONKEYCB_IGNORE, key, value, priority);
    }

    /**
     * Listener method for getting external input long key press notifications.
     * @param     key : Pressed key name.
     */
    @Override
    public void onKeyLongPressCB(int key) {
        MLog.i(TBM_FUNCTION_ID, ECEIKSL_ONKEYLONGPRESSCB_IGNORE, key);
    }

    @Override
    public void onKeyShortPressCB(int key) {
    }

}
