/**
 * @file       VehicleCpuComManagerTest.java
 * @brief      This file contains the Junit test cases for VehicleCpuComManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */


package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom;

import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;


/**
 * @brief Class contains the JUnit test cases for VehicleCpuComManager class.
 * All the test cases for methods in the VehicleCpuComManager is included in this class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleCpuComManager.class, CpuComManager.class})
@PowerMockListener(AnnotationEnabler.class)
@PowerMockIgnore("org.mockito.*")
public class VehicleCpuComManagerTest {

    /**
     * Variable to store mocked instance of VehicleCpuComManager.
     */
    @Mock
    private VehicleCpuComManager vehicleCpuComManager;

    /**
     * Variable to store mocked instance of CpuComManager.
     */
    @Mock
    private CpuComManager mCpuComManager;

    /**
     * Variable to store mocked instance of CpuCommand.
     */
    @Mock
    private CpuCommand cpuCommand;

    @Mock
    IBinder mBinder;

    ICpuComServiceErrorListener mICpuComServiceErrorListener;

    /**
     * Variable to store mocked byte array
     */
    private byte[] mocked_data = {0x0F, 0x03, 0x08};

    /**
     * Variable to store mocked instance of ICpuComBinderReceiver
     */
    ICpuComServiceListener ICpuComServiceListener;

    @Mock
    LogUtility mLogUtility;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(LogUtility.class));
        suppress(methodsDeclaredIn(LogUtility.class));
        vehicleCpuComManager = VehicleCpuComManager.getInstance();
    }

    /**
     * Method to test registerCpuComBinderListener.
     */
    @Test
    public void testRegisterCpuComBinderListener() {
        vehicleCpuComManager.registerCpuComBinderListener(null);
    }

    /**
     * Method to test sendCommand.
     */
    @Test
    public void testSendCommand() {
        mockStatic(CpuComManager.class);
        CpuComManager comMngr = mock(CpuComManager.class);

        when(CpuCommand.class).thenAnswer((Answer<CpuCommand>) invocation -> cpuCommand);
        vehicleCpuComManager.sendCommand(cpuCommand);
    }

    /**
     * Method to test sendCommand when command is null.
     */
    @Test
    public void testSendCommandInvalid1() {
        mockStatic(CpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(vehicleCpuComManager);
        mCpuComManager.sendCmd(null);
    }

    /**
     * Method to test sendCommand when CpuComManager is null.
     */
    @Test
    public void testSendCommandInvalid2() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        mCpuComManager.sendCmd(null);
    }


    /**
     * Method to test byteArrayToHex.
     */
    @Test
    public void testByteArrayToHex() {
        String result = VehicleCpuComManager.byteArrayToHex(mocked_data);
        String output = "Data is Empty";
        Assert.assertNotEquals(output, result);
    }

    /**
     * Method to test byteArrayToHex with null data.
     */
    @Test
    public void testByteArrayToHexInvalid() {
         VehicleCpuComManager.byteArrayToHex(null);
    }

    /**
     * Method to test subscribe.
     */
    @Test
    public void testSubscribe() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.subscribe(cpuCommand, ICpuComServiceListener);
    }

    /**
     * Method to test subscribe when CpuComManager instance is null.
     */
    @Test
    public void testSubscribeInvalid() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(null);
        vehicleCpuComManager.subscribe(cpuCommand, ICpuComServiceListener);
    }

    /**
     * Method to test subscribeList.
     */
    @Test
    public void testSubscribeList() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.subscribeList(null, ICpuComServiceListener);
    }

    /**
     * Method to test subscribeList when CpuComManager instance is null.
     */
    @Test
    public void testSubscribeListInvalid() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.subscribeList(null, ICpuComServiceListener);

    }

    /**
     * Method to test subscribeError.
     */
    @Test
    public void testsubscribeError() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.subscribeError(mICpuComServiceErrorListener);
    }

    /**
     * Method to test subscribeError when CpuComManager instance is null.
     */
    @Test
    public void testsubscribeErrorInvalid() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.subscribeError(mICpuComServiceErrorListener);
    }

    /**
     * Method to test unsubscribe.
     */
    @Test
    public void testUnsubscribe() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.unsubscribe(cpuCommand, ICpuComServiceListener);
    }

    /**
     * Method to test unsubscribe when CpuComManager instance is null.
     */
    @Test
    public void testUnsubscribeInvalid() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.unsubscribe(cpuCommand, ICpuComServiceListener);
    }

    /**
     * Method to test set binder of CpuComService.
     */
    @Test
    public void testSetCpuComBinder() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.setCpuComBinder(mBinder);
    }

    /**
     * Method to test set binder of CpuComService.
     */
    @Test
    public void testSetCpuComBinderInvalid() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.setCpuComBinder(mBinder);
    }

    /**
     * Method to test notify other class that CpucomManager binder is set
     */
    @Test
    public void testNotifyCpuComServiceBinderListenerInvalid() {
        mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenAnswer((Answer<CpuComManager>) invocation ->mCpuComManager);
        vehicleCpuComManager.setCpuComBinder(mBinder);
    }
}