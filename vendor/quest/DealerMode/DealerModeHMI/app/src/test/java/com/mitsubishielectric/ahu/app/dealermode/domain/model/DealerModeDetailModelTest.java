/**
 * @file DealerModeDetailModelTest.java
 * @brief This file contains test implementation of DealerModeDetailModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;


import androidx.fragment.app.FragmentActivity;

import android.os.AsyncTask;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeDataSource;
import com.mitsubishielectric.ahu.app.dealermode.data.cms.ConnectivityInterfaceServiceManager;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Null;
import org.mockito.internal.util.reflection.FieldSetter;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;

/**
 * @brief Test for DealerModeDetailModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ConnectivityInterfaceServiceManager.class})
public class DealerModeDetailModelTest {

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_ONE = 1;

    /**
     * variable to store mock object of DealerModeDetailModel.
     */
    @InjectMocks
    DealerModeDetailModel mDealerModeDetailModel;

    /**
     * Instance to store mock object of DealerModeDataStub.
     */
    @Mock
    DealerModeDataSource mDealerModeDataStub;

    /**
     * Instance to store mock object of ConnectivityInterfaceServiceManager.
     */
    @Mock
    ConnectivityInterfaceServiceManager mConnectivityInterfaceServiceManager;

    /**
     * Instance of DealerModeProperty denoting DealerMode View.
     */
    @Mock
    private DealerModeProperty mDealerModeView;

    /**
     * Instance of DealerModeProperty denoting DealerMode ID.
     */
    @Mock
    private DealerModeProperty mDealerModeId;

    /**
     * Instance of DealerModeProperty denoting Changed DealerMode data ID.
     */
    @Mock
    private DealerModeProperty mChangedDealerModeDataId;

    /**
     * Instance of DealerModePropertyPool .
     */
    @Mock
    DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Instance of DealerMode Properties Container Model notify interface.
     */
    @Mock
    private IDealerModeDetailModelNotify mDealerModeDetailPresenter = null;

    /**
     * Instance of Context
     */
    @Mock
    FragmentActivity mContext;

    /**
     * Instance of defaultChannel
     */
    String defaultChannel;

    /**
     * Instance of propertyId
     */
    int propertyId;


    /**
     * Variable to hold invalid DealerMode Id.
     */
    private static final int INVALID_DEALER_MODE_ID = -1;

    /**
     * Variable for valid DealerMode id.
     */
    private static final int VALID_DEALER_MODE_ID = DealerModeHmiConstants.DealerModeMainList.SW_INFORMATION;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        try {
            Field fieldConnectivity = mDealerModeDetailModel.getClass().getDeclaredField("mConnectivityInterfaceServiceManager");
            FieldSetter.setField(mDealerModeDetailModel, fieldConnectivity, mConnectivityInterfaceServiceManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, DealerModeHmiConstants.TAG, e.getMessage());
        }
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mDealerModeView = null;
        mDealerModeDetailModel = null;
        mDealerModeDataStub = null;
        mDealerModeId = null;
        mChangedDealerModeDataId = null;
        mDealerModeDetailPresenter = null;
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_startObserving() {
        mDealerModeDetailModel.startObserving();
    }

    /**
     * Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() {
        mDealerModeDetailModel.stopObserving();
    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener() throws Exception{
            mDealerModeDetailModel.addPresenterListener(mDealerModeDetailPresenter);
            Field mDealerModeDetailModelField = DealerModeDetailModel.class
                    .getDeclaredField("mDealerModeDetailPresenter");
            mDealerModeDetailModelField.setAccessible(true);
            IDealerModeDetailModelNotify mIDealerModeDetailModelNotify =
                    (IDealerModeDetailModelNotify) mDealerModeDetailModelField
                            .get(mDealerModeDetailModel);
            Assert.assertSame(mDealerModeDetailPresenter, mIDealerModeDetailModelNotify);
            mDealerModeDetailModel.addPresenterListener(null);
    }

    /**
     * Method to test getDealerModeDetailList.
     */
    @Test
    public void test_getDealerModeDetailList() {
        when(mDealerModeId.getPropertyData()).thenReturn(DealerModeHmiConstants
                .DealerModeMainList.SW_INFORMATION);
        mDealerModeDetailModel.getDealerModeDetailList(DealerModeHmiConstants
                .DealerModeMainList.SW_INFORMATION, mContext);
        verify(mDealerModeDataStub, times(DATA_VALUE_ONE))
                .getDealerModeDetailList(mDealerModeId.getPropertyData(), mContext);
    }

    /**
     * Method to test getActiveDealerModeDetailId.
     */
    @Test
    public void test_getActiveDealerModeDetailId() {
        Assert.assertNotNull(mDealerModeDetailModel.getActiveDealerModeDetailId());
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange() {
        int propertyId = DealerModeHmiConstants.DealerModeMainList.SW_INFORMATION;
        int data = DealerModeHmiConstants.DealerModeMainList.SW_INFORMATION;
        when(mChangedDealerModeDataId.getPropertyType()).thenReturn(propertyId);
        mDealerModeDetailModel.notifyPropertyChange(propertyId, data);
    }

    /**
     * Method to test setDealerModeData.
     */
    @Test
    public void test_setDealerModeData() {
        mDealerModeDetailModel.setDealerModeData(VALID_DEALER_MODE_ID);
        verify(mDealerModeId, times(DATA_VALUE_ONE)).setPropertyData(VALID_DEALER_MODE_ID);
    }

    /**
     * Method to test setDealerModeData with invalid id.
     */
    @Test
    public void test_setDealerModeData_invalid() {
        mDealerModeDetailModel.setDealerModeData(INVALID_DEALER_MODE_ID);
        verify(mDealerModeId, times(DATA_VALUE_ONE)).setPropertyData(INVALID_DEALER_MODE_ID);
    }

    /**
     * Method to test DealerMode ActiveViewId.
     */
    @Test
    public void test_getActiveViewId() {
        Assert.assertNotNull(mDealerModeDetailModel.getActiveViewId());
    }

    /**
     * Method to test setDealerModeWifiChannelStatus.
     */
    @Test
    public void test_setDealerModeWifiChannelStatus(){
        mDealerModeDetailModel.setDealerModeWifiChannelStatus(defaultChannel,propertyId);
    }

    /**
     * Method to test notifyBaselineResetComplete.
     */
    @Test
    public void test_notifyBaselineResetComplete(){
        mDealerModeDetailModel.notifyBaselineResetComplete(true);
    }

    /**
     * Method to test notifyResetIvsm.
     */
    @Test
    public void test_notifyResetIvsm(){
        mDealerModeDetailModel.notifyResetIvsm(true);
    }

    /**
     * Method to test onAvailabilityChange.
     */
    @Test
    public void test_onAvailabilityChange()throws Exception{
    }
}
