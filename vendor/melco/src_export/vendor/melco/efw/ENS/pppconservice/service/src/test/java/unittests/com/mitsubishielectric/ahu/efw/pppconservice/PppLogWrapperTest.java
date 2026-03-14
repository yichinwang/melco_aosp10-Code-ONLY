package com.mitsubishielectric.ahu.efw.pppconservice;

import static android.os.Build.setReleaseBuildType;
import static android.os.Build.setUserdebugBuildType;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.MESSAGE_NOT_FOUND;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_INCORRECT_ID_FOR_TESTING;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_CREATE;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_ON_DESTROY_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppConSrvLog.PPP_TEST_ENS_CONNECTION_NETWORK_INTERFACES;
import static com.mitsubishielectric.ahu.efw.pppconservice.PppUtils.getLogdogMessageById;
import static org.junit.Assert.assertNotEquals;

import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import junit.framework.TestCase;

public class PppLogWrapperTest extends TestCase {

    private final String TEST_STRING_MESSAGE = "test message";
    private final Exception TEST_EXCEPTION = new Exception(TEST_STRING_MESSAGE);

    public void testInfoLogIdDebug() {
        setUserdebugBuildType();
        PppLogWrapper pppLogWrapper = new PppLogWrapper();
        pppLogWrapper.i(PPP_ON_CREATE);

        assertTrue(MLog.checkLogIdCalled(PPP_ON_CREATE));
        assertEquals(Log.pullMessage(), getLogdogMessageById(PPP_ON_CREATE));
    }

    public void testInfoLogIdStringDebug() {
        setUserdebugBuildType();
        PppLogWrapper pppLogWrapper = new PppLogWrapper();
        pppLogWrapper.i(PPP_TEST_ENS_CONNECTION_NETWORK_INTERFACES, TEST_STRING_MESSAGE);

        String logMessage = getLogdogMessageById(PPP_TEST_ENS_CONNECTION_NETWORK_INTERFACES);
        if (!logMessage.equals(MESSAGE_NOT_FOUND)) {
            logMessage = String.format(logMessage, TEST_STRING_MESSAGE);
        }

        assertTrue(MLog.checkLogIdCalled(PPP_TEST_ENS_CONNECTION_NETWORK_INTERFACES));
        assertNotEquals(MESSAGE_NOT_FOUND, logMessage);
        assertEquals(Log.pullMessage(), logMessage);
    }

    public void testInfoLogIdStringDebugMessageNotFound() {
        setUserdebugBuildType();
        PppLogWrapper pppLogWrapper = new PppLogWrapper();
        pppLogWrapper.i(PPP_INCORRECT_ID_FOR_TESTING, TEST_STRING_MESSAGE);

        String logMessage = getLogdogMessageById(PPP_INCORRECT_ID_FOR_TESTING);
        if (!logMessage.equals(MESSAGE_NOT_FOUND)) {
            logMessage = String.format(logMessage, TEST_STRING_MESSAGE);
        }

        assertTrue(MLog.checkLogIdCalled(PPP_INCORRECT_ID_FOR_TESTING));
        assertEquals(MESSAGE_NOT_FOUND + PPP_INCORRECT_ID_FOR_TESTING, logMessage);
        assertEquals(Log.pullMessage(), logMessage);
    }

    public void testErrorLogIdStringDebug() {
        setUserdebugBuildType();
        PppLogWrapper pppLogWrapper = new PppLogWrapper();
        pppLogWrapper.e(PPP_ON_DESTROY_EXCEPTION, TEST_EXCEPTION);

        String logMessage = getLogdogMessageById(PPP_ON_DESTROY_EXCEPTION);
        if (!logMessage.equals(MESSAGE_NOT_FOUND)) {
            logMessage = String.format(logMessage, TEST_STRING_MESSAGE);
        }

        assertTrue(MLog.checkLogIdCalled(PPP_ON_DESTROY_EXCEPTION));
        assertNotEquals(MESSAGE_NOT_FOUND, logMessage);
        assertEquals(Log.pullMessage(), logMessage);
    }

    public void testErrorLogIdStringDebugMessageNotFound() {
        setUserdebugBuildType();
        PppLogWrapper pppLogWrapper = new PppLogWrapper();
        pppLogWrapper.e(PPP_INCORRECT_ID_FOR_TESTING, TEST_EXCEPTION);

        String logMessage = getLogdogMessageById(PPP_INCORRECT_ID_FOR_TESTING);
        if (!logMessage.equals(MESSAGE_NOT_FOUND)) {
            logMessage = String.format(logMessage, TEST_STRING_MESSAGE);
        }

        assertTrue(MLog.checkLogIdCalled(PPP_INCORRECT_ID_FOR_TESTING));
        assertEquals(MESSAGE_NOT_FOUND + PPP_INCORRECT_ID_FOR_TESTING, logMessage);
        assertEquals(Log.pullMessage(), logMessage);
    }

    public void testDebugPrintDebug() {
        setUserdebugBuildType();
        PppLogWrapper pppLogWrapper = new PppLogWrapper();
        pppLogWrapper.d(TEST_STRING_MESSAGE);

        assertEquals(Log.pullMessage(), TEST_STRING_MESSAGE);
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        MLog.resetLogIdCallList();
        Log.resetMessageList();
    }

    @Override
    protected void tearDown() {
        setReleaseBuildType();
    }
}
