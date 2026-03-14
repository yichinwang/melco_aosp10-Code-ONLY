/**
 * @file      DriverDistractionModelTest.java
 * @brief     Test class for DriverDistractionModel class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.mockito.Mockito.*;
/*
 *@brief   This class is for JUNIT testcases of  DriverDistractionModel.
 */
@RunWith(RobolectricTestRunner.class)
public class DriverDistractionModelTest {
    /**
     * Instance of PhoneServiceInterface .
     */
    @Mock
    PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Instance of DriverDistractionStatusChange .
     */
    @Mock
    private IDriverDistractionModel.IDriverDistractionStatusChange mDdStateChangeListener;

    /**
     * Instance of PhoneCallbackManagerModel .
     */
    @Mock
    PhoneCallbackManagerModel mPhoneCallbackManagerModel;
    /**
     * Instance of DriverDistractionModel .
     */
    @InjectMocks
    DriverDistractionModel mDriverDistractionModel;
    /**
     * @brief Test function used to set up testcases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // mDriverDistractionModel = DriverDistractionModel.getInstance();
    }
    /**
     * @brief Test function used to test GetInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        mDriverDistractionModel.getInstance();
    }

    /**
     * @brief Test function used to test GetDdState when phone service interface is null
     */
    @Test
    public void test_getDdStateNull() throws Exception {
        Field fieldPhoneServiceInterface = mDriverDistractionModel.getClass().getDeclaredField("mPhoneServiceInterface");
        fieldPhoneServiceInterface.setAccessible(true);
        fieldPhoneServiceInterface.set(mDriverDistractionModel, null);
        int result = mDriverDistractionModel.getDdState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test GetInstance.
     */
    @Test
    public void testGetInstanceNull() throws Exception {
        IDriverDistractionModel result = DriverDistractionModel.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test function used to test SetStateChangedListener.
     */
    @Test
    public void testSetStateChangedListener() throws Exception {
        mDriverDistractionModel.setStateChangedListener( null);
    }

    /**
     * @brief Test function used to test AddListener.
     */
    @Test
    public void testAddListener() throws Exception {
        mDriverDistractionModel.addListener();
    }

    /**
     * @brief Test function used to test onDdStateChanged.
     */
    @Test
    public void testOnDdStateChanged() throws Exception {
        Field fieldDdStateChangeListener = mDriverDistractionModel.getClass().getDeclaredField("mDdStateChangeListener");
        fieldDdStateChangeListener.setAccessible(true);
        fieldDdStateChangeListener.set(mDriverDistractionModel, mDdStateChangeListener);
        mDriverDistractionModel.onDdStateChanged(0, 0);
    }

    /**
     * @brief Test function used to test RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        mDriverDistractionModel.removeListener();
    }
    /**
     * @brief Test function used to test NotifyStatus.
     */
    @Test
    public void testNotifyStatus() throws Exception {
        DriverDistractionInformation driverDistractionInformation=mock(DriverDistractionInformation.class);
        mDriverDistractionModel.notifyStatus(0, new HashMap() {{put("KEY_DDSERVICE_DATA", driverDistractionInformation);}});
    }
    /**
     * @brief Test function used to test GetDdState.
     */
    @Test
    public void testGetDdState() throws Exception {
        when(mPhoneServiceInterface.getJudgementState()).thenReturn(0);
        int result = mDriverDistractionModel.getDdState();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to test PlayRejectionTone.
     */
    @Test
    public void testPlayRejectionTone() throws Exception {
        mDriverDistractionModel.playRejectionTone();
    }


    /**
     * @brief Test function used to test callDurationChanged.
     */
    @Test
    public void test_callDurationChanged() throws Exception {
        mDriverDistractionModel.callDurationChanged(0, 0);
    }

    /**
     * @brief Test function used to test callAudioTransferStatusChanged.
     */
    @Test
    public void test_callAudioTransferStatusChanged() throws Exception {
        mDriverDistractionModel.callAudioTransferStatusChanged("deviceId", 0);
    }

    /**
     * @brief Test function used to test callMuteStatusChanged.
     */
    @Test
    public void test_callMuteStatusChanged() throws Exception {
        mDriverDistractionModel.callMuteStatusChanged(0);
    }

    /**
     * @brief Test function used to test callStatusChanged.
     */
    @Test
    public void test_callStatusChanged() throws Exception {
        mDriverDistractionModel.callStatusChanged(null);
    }


    /**
     * @brief Test function used to test PlayRejectionTone.
     */
    @Test
    public void testPlayRejectionToneNull() throws Exception {
        Field field = mDriverDistractionModel.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(mDriverDistractionModel, null);
        mDriverDistractionModel.playRejectionTone();
    }


    /**
     * @brief Test function used to test callDurationChanged.
     */
    @Test
    public void test_rebindSuccessPhoneService() throws Exception {
        mDriverDistractionModel.rebindSuccessPhoneService();
    }
}
