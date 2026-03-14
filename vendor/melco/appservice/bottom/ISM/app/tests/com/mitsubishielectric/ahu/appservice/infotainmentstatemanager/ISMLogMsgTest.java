package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({MLog.class})
public class ISMLogMsgTest {
    private ISMLogMsg mISMLogMsg;

    @Before
    public void seUp() {
        mISMLogMsg = new ISMLogMsg();
        PowerMockito.mockStatic(MLog.class);
    }

    @Test
    public void logException() {
        ISMLogMsg.logException(0, new Exception("TEST"));
        PowerMockito.verifyStatic(MLog.class);
        MLog.w(ISM_FUNCTION_ID, 0, "TEST");
    }

    @Test
    public void logExceptionNull() {
        Exception e = new Exception();
        ISMLogMsg.logException(0, e);
        PowerMockito.verifyStatic(MLog.class);
        MLog.w(ISM_FUNCTION_ID, 0, e.toString());
    }

    @Test
    public void logThrowable() {
        ISMLogMsg.logThrowable(0, new Throwable("TEST"));
        PowerMockito.verifyStatic(MLog.class);
        MLog.e(ISM_FUNCTION_ID, 0, "TEST");
    }

    @Test
    public void logThrowableNull() {
        Throwable e = new Throwable();
        ISMLogMsg.logThrowable(0, e);
        PowerMockito.verifyStatic(MLog.class);
        MLog.e(ISM_FUNCTION_ID, 0, e.toString());
    }
}
