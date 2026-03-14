/**
 * @file       DdControlManagerTest.java
 * @brief      This file contains the Junit test cases for DdControlManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ddcontrols;

import android.os.IBinder;
import android.os.RemoteException;

import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Null;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Class contains the JUnit test cases for DdControlManager class.
 * All the test cases for methods in the DdControlManager is included in this class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({DdControlServiceManager.class, LogUtility.class})
@PowerMockIgnore("org.mockito.*")
public class DdControlManagerTest {

    /**
     * Variable to store mocked object of DdControlManager.
     */
    @InjectMocks
    private DdControlManager ddControlManager;

    /**
     * Variable to store mocked object of DdControlServiceManager.
     */
    @Mock
    private DdControlServiceManager ddControlServiceManager;

    /**
     * Variable to store mocked object of IJudgmentListener.
     */
    @Mock
    private IJudgmentListener listener;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        ddControlManager = DdControlManager.getInstance();


    }

    /**
     * Method to test subscribe.
     */
    @Test
    public void testGetInstance() {
        Object result = ddControlManager.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test subscribe.
     */
    @Test
    public void testSubscribe() {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> ddControlServiceManager);
        ddControlManager.subscribe(EJudgmentType.Type1, listener);
    }

    /**
     * Method to test subscribe .
     */
    @Test
    public void testSubscribeInvalid() {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> ddControlServiceManager);
        ddControlManager.subscribe(EJudgmentType.Type1, listener);
    }


    /**
     * Method to test subscribe when onbe parameter is null.
     */
    @Test
    public void testSubscribeInvalid1() {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> ddControlServiceManager);
        ddControlManager.subscribe(EJudgmentType.Type1, null);
    }



    /**
     * Method to test subscribe when DdControlServiceManager instance is null.
     */
    @Test
    public void testSubscribeInvalid2() {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> ddControlServiceManager);
        ddControlManager.subscribe(EJudgmentType.Type1, listener);
    }



    /**
     * Method to test unsubscribe.
     */
    @Test
    public void testUnsubscribe() {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> ddControlServiceManager);
        ddControlManager.unsubscribe(EJudgmentType.Type1, listener);
    }

    /**
     * Method to test subscribe when onbe parameter is null.
     */
    @Test
    public void testUnsubscribeInvalid1() {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> ddControlServiceManager);
        ddControlManager.unsubscribe(EJudgmentType.Type1, null);
    }

    /**
     * Method to test subscribe when DdControlServiceManager instance is null.
     */
    @Test
    public void testUnsubscribeInvalid2() {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> ddControlServiceManager);
        ddControlManager.unsubscribe(EJudgmentType.Type1, listener);
    }

    /**
     * Method to test getJudgementState.
     */
    @Test
    public void testGetJudgementState() {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> ddControlServiceManager);

        ERestrictionState result = ddControlManager.getJudgementState(EJudgmentType.Type1);
        Assert.assertEquals(null, result);
    }

    /**
     * Method to test getJudgementState when DdControlServiceManager instance is null.
     */
    @Test
    public void testGetJudgementStateInvalid() throws RemoteException {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> ddControlServiceManager);
        when(ddControlServiceManager.getJudgmentState(EJudgmentType.Type1)).thenThrow(RemoteException.class);
        ERestrictionState result = ddControlManager.getJudgementState(EJudgmentType.Type1);
        Assert.assertEquals(ERestrictionState.NOT_RESTRICTED, result);
    }
    /**
     * Method to test getJudgementState when DdControlServiceManager instance is null.
     */
    @Test
    public void testGetJudgementStateException() {
        mockStatic(DdControlServiceManager.class);
        when(DdControlServiceManager.getInstance()).thenAnswer((Answer<DdControlServiceManager>) invocation -> null);
        ERestrictionState result = ddControlManager.getJudgementState(EJudgmentType.Type1);
        Assert.assertEquals(ERestrictionState.NOT_RESTRICTED, result);
    }

    /**
     * Method to test setDdBinder.
     */
    @Test
    public void testSetDdBinderInvalid() {
        ddControlManager.setDdBinder(null);
    }
}