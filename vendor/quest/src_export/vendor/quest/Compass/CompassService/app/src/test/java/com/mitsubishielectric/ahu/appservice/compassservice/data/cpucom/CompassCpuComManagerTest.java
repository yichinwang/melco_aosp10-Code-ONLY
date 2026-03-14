package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.compassservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({CompassCpuComManager.class, CpuComManager.class,
        LogUtility.class, CompassCpuManager.class})
public class CompassCpuComManagerTest {
    /**
     * Instance of mock object of CpuCommand.
     */
    @Mock
    private CpuCommand mCmd;
    /**
     * Instance of mock object of IBinder.
     */
    @Mock
    private IBinder mservice;
    /**
     * Instance of mock object of ICpuComServiceListener.
     */
    @Mock
    private ICpuComServiceListener mICpuComServiceListener;

    /**
     * Instance of mock object of CpuComManager.
     */
    private CpuComManager mCpuComManager;
    /**
     * Instance of mock object of ICpuComServiceErrorListener.
     */
    @Mock
    private ICpuComServiceErrorListener mICpuComServiceErrorListener;

    /**
     * Instance of mock object of CompassCpuComManager.
     */
    CompassCpuComManager compassCpuComManager;

    /**
     * Variable to hold hexa value.
     */
    private static final String RESULT_HEX_VALUE= "0A020F0B";

    /**
     * Variable to hold byte array value.
     */
    private static  byte[] BYTEARRAY_VALUE = null;

    /**
     * Variable to hold valid invocation value.
     */
    private static final int VALID_INVOCATION = 1;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(CpuComManager.class);
        mCpuComManager = mock(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation -> mCpuComManager);

    }


    /**
     * Method to test send command to CpuComService
     */
    @Test
    public void test_sendCommand() throws Exception {
        compassCpuComManager = CompassCpuComManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));

        compassCpuComManager.sendCommand(mCmd);
        verify(mCpuComManager,times(1)).sendCmd(mCmd);
    }

    /**
     * Method to test send command to CpuComService
     */
    @Test
    public void test_getInstance() throws Exception {
        compassCpuComManager = CompassCpuComManager.getInstance();
        Assert.assertNotNull(compassCpuComManager);
    }

    /**
     * Method to test send command to CpuComService
     */
    @Test
    public void test_Constructor() throws Exception {
        Whitebox.invokeConstructor(CompassCpuComManager.class);
    }


    /**
     * Method ti test convert Byte Array to Hex
     */
    @Test
    public void test_byteArrayToHex()  {
        compassCpuComManager = CompassCpuComManager.getInstance();
        BYTEARRAY_VALUE = new byte[] {10, 2, 15, 11};
        String result = compassCpuComManager.byteArrayToHex(BYTEARRAY_VALUE);
        Assert.assertEquals(RESULT_HEX_VALUE, result);
    }

    /**
     * Method to test subscribe command for CpuComService
     */
    @Test
    public void test_subscribe_null() throws Exception {
        compassCpuComManager = CompassCpuComManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(CpuComManager.class, "getInstance"));
        compassCpuComManager.subscribe(mCmd, mICpuComServiceListener);
    }

    /**
     * Method to test subscribe command for CpuComService
     */
    @Test
    public void test_subscribe() throws Exception {
        compassCpuComManager = CompassCpuComManager.getInstance();

        compassCpuComManager.subscribe(mCmd, mICpuComServiceListener);
        verify(mCpuComManager, times(1)).subscribeCB(mCmd, mICpuComServiceListener);
    }


    /**
     * Method to test subscribe list of command for CpuComService
     */
    @Test
    public void test_subscribeList() throws Exception {
        compassCpuComManager = CompassCpuComManager.getInstance();

        compassCpuComManager.subscribeList(Arrays.<CpuCommand>asList(), mICpuComServiceListener);
        verify(mCpuComManager,times(1)).
                subscribeListCB(Arrays.<CpuCommand>asList(), mICpuComServiceListener);
    }

    /**
     * Method to test subscribe list of command for CpuComService
     */
    @Test
    public void test_subscribeList_null() throws Exception {
        compassCpuComManager = CompassCpuComManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));

        compassCpuComManager.subscribeList(Arrays.<CpuCommand>asList(), mICpuComServiceListener);
    }

    /**
     * Method to test subscribe error listener for CpuComService
     */
    @Test
    public void test_subscribeError() throws Exception {
        compassCpuComManager = CompassCpuComManager.getInstance();

        compassCpuComManager.subscribeError(mICpuComServiceErrorListener);
        verify(mCpuComManager,times(1)).
                subscribeErrorCB(mICpuComServiceErrorListener);
    }

    /**
     * Method to test subscribe error listener for CpuComService
     */
    @Test
    public void test_subscribeError_null() throws Exception {
        compassCpuComManager = CompassCpuComManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));

        compassCpuComManager.subscribeError(mICpuComServiceErrorListener);

    }


    /**
     * Method to test unsubscribe command for CpuComService
     */
    @Test
    public void test_unsubscribe() {
        compassCpuComManager = CompassCpuComManager.getInstance();

        compassCpuComManager.unsubscribe(mCmd, mICpuComServiceListener);
        verify(mCpuComManager,times(1)).
                unsubscribeCB(mCmd, mICpuComServiceListener);
    }

    /**
     * Method to test unsubscribe command for CpuComService
     */
    @Test
    public void test_unsubscribe_null() {
        compassCpuComManager = CompassCpuComManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));

        compassCpuComManager.unsubscribe(mCmd, mICpuComServiceListener);
    }

    /**
     * Method to test set binder of CpuComService
     */
    @Test
    public void test_setCpuComBinder() throws Exception {
        compassCpuComManager = CompassCpuComManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(CpuComManager.class, "setBinder"));
        PowerMockito.suppress(PowerMockito.method(CompassCpuManager.class, "getInstance"));
        PowerMockito.suppress(PowerMockito.method(CompassCpuComManager.class, "notifyCpuComServiceBinderReceived"));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        mCpuComManager = mock(CpuComManager.class);
        CompassCpuManager compassCpuManager = mock(CompassCpuManager.class);
        compassCpuComManager.setCpuComBinder(mservice);

    }
}
