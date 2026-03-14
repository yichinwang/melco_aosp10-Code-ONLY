/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECEIKSL_ONKEYCB_IGNORE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECEIKSL_ONKEYLONGPRESSCB_IGNORE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.common.MLog",})
@PrepareForTest(MLog.class)
public class ExtInputKeyServiceListenerTest {

    ExtInputKeyServiceListener mListener;

    public ExtInputKeyServiceListenerTest() {
        PowerMockito.mockStatic(MLog.class);
        mListener = new ExtInputKeyServiceListener();
    }

    @Test
    public void onKeyCB() {
        final int key = 100;
        final int value = 200;
        final int priority = 300;
        mListener.onKeyCB(key, value, priority);
        MLog.i(TBM_FUNCTION_ID, ECEIKSL_ONKEYCB_IGNORE, key, value, priority);
    }

    @Test
    public void onKeyLongPressCB() {
        final int key = 100;
        mListener.onKeyLongPressCB(key);
        MLog.i(TBM_FUNCTION_ID, ECEIKSL_ONKEYLONGPRESSCB_IGNORE, key);
    }
}
