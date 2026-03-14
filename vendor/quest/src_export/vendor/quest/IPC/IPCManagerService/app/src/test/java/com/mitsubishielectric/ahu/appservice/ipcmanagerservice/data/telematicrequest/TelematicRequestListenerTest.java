/**
 * @file TelematicRequestListenerTest.java
 * @brief Test class for TelematicRequestListener.java
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.permission.PermissionChecker;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

/**
 * @breif junit test class for the TelematicsIpcSettingRequest.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicRequestListener.class, IpcTelematicReqManager.class, IipcMangerServiceListener.class,
        PermissionChecker.class, TelematicSettingRequest.class})
public class TelematicRequestListenerTest {

    /**
     * Variable to store mock object of IpcTelematicReqManager
     */
    @Mock
    IpcTelematicReqManager mIpcManger;

    /**
     * Variable to store mock object of TelematicRequestListener
     */
    @InjectMocks
    TelematicRequestListener mTelematicRequestListener;

    /**
     * Variable to store mock object of IipcMangerServiceListener
     */
    @Mock
    IipcMangerServiceListener mIpcMangerServiceListener;

    @Mock
    PermissionChecker mPermissionChecker;

    /**
     * Variable to store mock object of TelematicSettingRequest
     */
    @Mock
    TelematicSettingRequest mTelematicSettingRequest;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IpcTelematicReqManager.class);
        when(IpcTelematicReqManager.getInstance()).thenReturn(mIpcManger);
        PowerMockito.mockStatic(PermissionChecker.class);
        when(PermissionChecker.getInstance()).thenReturn(mPermissionChecker);
        mTelematicRequestListener = TelematicRequestListener.getInstance();
    }

    /**
     * @brief Method to test getStatus() method.
     */
    @Test
    public void test_getStatus() throws Exception {
        when(mIpcManger.getStatus(anyInt())).thenReturn(0);
        int result = mTelematicRequestListener.getStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test setStatus() method.
     */
    @Test
    public void test_setStatus() throws Exception {
        mTelematicRequestListener.setStatus(0, 0);
    }

    /**
     * @brief Method to test subscribe() method.
     */
    @Test
    public void test_subscribe() throws Exception {
        mTelematicRequestListener.subscribe(mIpcMangerServiceListener);
    }

    /**
     * @brief Method to test unsubscribe() method.
     */
    @Test
    public void test_unsubscribe() throws Exception {
        mTelematicRequestListener.unsubscribe(mIpcMangerServiceListener);
    }

    /**
     * @brief Method to test subscribeIpcServiceListener() method.
     */
    @Test
    public void test_subscribeIpcServiceListener() throws Exception {
        mTelematicRequestListener.subscribeIpcServiceListener(0, mIpcMangerServiceListener);
    }

    /**
     * @brief Method to test unsubscribeIpcServiceListener() method.
     */
    @Test
    public void test_unsubscribeIpcServiceListener() throws Exception {
        mTelematicRequestListener.unsubscribeIpcServiceListener(0, mIpcMangerServiceListener);
    }

    /**
     * @brief Method to test setTelematicSettingStatusRequest() method.
     */
    @Test
    public void test_setTelematicSettingStatusRequest() throws Exception {
        mTelematicRequestListener.setTelematicSettingStatusRequest(mTelematicSettingRequest);
    }

    /**
     * @brief Method to test setTelematicSettingStatusByRequest() method.
     */
    @Test
    public void test_setTelematicSettingStatusByteRequest() throws Exception {
        mTelematicRequestListener.setTelematicSettingStatusByteRequest(1, mTelematicSettingRequest);
    }
}