/**
 * @file        AlexaSamManagerTest.java
 * Class used to handle alexa sam manager test.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import com.mitsubishielectric.ahu.efw.lib.dauth.ISecurityNotificationCallback;
import com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

/**
 *  Class used to handle alexa sam manager test.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.dauth.SecurityNotificationReceiver")
@PrepareForTest({AlexaAdapterLog.class})
public class AlexaSamManagerTest {

    /**
     * Variable to store the object of AlexaAdapterLog.
     */
    @Mock
    private AlexaAdapterLog mAdapterLog;

    /**
     * Variable to store the object of ISecurityNotificationCallback.
     */
    private ISecurityNotificationCallback mSecurityCallback;

    /**
     * Variable to store the object of SecurityNotificationReceiver.
     */
    private SecurityNotificationReceiver mSecurityNotificationReceiver;

    /**
     * Variable to store the object of AlexaSamManager.
     */
    private AlexaSamManager mAlexaSamManager;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(SecurityNotificationReceiver.class);
        PowerMockito.suppress(constructor(SecurityNotificationReceiver.class));
        PowerMockito.suppress(methodsDeclaredIn(SecurityNotificationReceiver.class));
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils", mAdapterLog);
        mAlexaSamManager = AlexaSamManager.getInstance();
        Whitebox.setInternalState(mAlexaSamManager, "mAdapterLog",
                mAdapterLog);
        mSecurityCallback = Whitebox.getInternalState(mAlexaSamManager,
                "mSecurityCallback");
        mSecurityNotificationReceiver = mock(SecurityNotificationReceiver.class);
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void test_getInstance() {
        assertEquals(mAlexaSamManager, AlexaSamManager.getInstance());
    }

    /**
     * Method to test getSamState.
     */
    @Test
    public void test_getSamState() {
        Whitebox.setInternalState(mAlexaSamManager, "mSamEnabled", true);
        assertTrue(mAlexaSamManager.getSamState());
    }

    /**
     * Method to test registerSamListener.
     */
    @Test
    public void test_registerSamListener() {
        Whitebox.setInternalState(mAlexaSamManager,
                "mNotificationReceiver", mSecurityNotificationReceiver);
        mAlexaSamManager.registerSamListener();
        assertNotNull(Whitebox.getInternalState(mAlexaSamManager, "mNotificationReceiver"));
    }

    /**
     * Method to test registerSamListener_receiverNull.
     */
    @Test
    public void test_registerSamListener_receiverNull() {
        Whitebox.setInternalState(mAlexaSamManager, "mNotificationReceiver", (Object)null);
        mAlexaSamManager.registerSamListener();
        assertNotNull(Whitebox.getInternalState(mAlexaSamManager, "mNotificationReceiver"));
    }

    /**
     * Method to test terminateSamListener.
     */
    @Test
    public void test_terminateSamListener() {
        mAlexaSamManager.registerSamListener();
        mAlexaSamManager.terminateSamListener();
        assertNull(Whitebox.getInternalState(mAlexaSamManager, "mNotificationReceiver"));
    }

    /**
     * Method to test terminateSamListener_listenerNull.
     */
    @Test
    public void test_terminateSamListener_listenerNull() {
        Whitebox.setInternalState(mAlexaSamManager, "mNotificationReceiver", (Object)null);
        mAlexaSamManager.terminateSamListener();
        assertNull(Whitebox.getInternalState(mAlexaSamManager, "mNotificationReceiver"));
    }

    /**
     * Method to test securityCallback_notify.
     */
    @Test
    public void test_securityCallback_notify() {
        mSecurityCallback.onNotify(true, 1L);
        assertTrue(Whitebox.getInternalState(mAlexaSamManager, "mSamEnabled"));
        assertEquals(1L,
                (long) Whitebox.getInternalState(mAlexaSamManager, "mLatestSeqId"));
    }

    /**
     * Method to test securityCallback_notifySamState.
     */
    @Test
    public void test_securityCallback_notifySamState() {
        Whitebox.setInternalState(mAlexaSamManager, "mLatestSeqId", -1L);
        mSecurityCallback.onNotify(true, -2L);
        assertEquals(-1L,
                (long) Whitebox.getInternalState(mAlexaSamManager, "mLatestSeqId"));
    }

    @After
    public void after() {
        mAlexaSamManager = null;
        mSecurityCallback = null;
    }
}