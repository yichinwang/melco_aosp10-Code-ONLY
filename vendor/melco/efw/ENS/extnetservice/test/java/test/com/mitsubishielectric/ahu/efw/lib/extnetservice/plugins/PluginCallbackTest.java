package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import junit.framework.TestCase;

public class PluginCallbackTest extends TestCase {

    public void testGetResultMessage() {
        PluginCallback callback = new PluginCallback();
        assertNull(callback.getResultMessage());

        callback.onFinish(ResultCode.RC_OK.getCode(), "OK");
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResultCode());
    }
}
