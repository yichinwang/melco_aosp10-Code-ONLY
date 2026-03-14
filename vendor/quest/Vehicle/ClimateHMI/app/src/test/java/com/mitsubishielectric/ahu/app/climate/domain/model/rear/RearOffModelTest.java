/**
 * @file       RearOffModelTest.java
 * @brief      This file contains test implementation of RearOffModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacPageTouchHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceListener;
import com.mitsubishielectric.ahu.app.climate.domain.model.ITouchUpdater;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear.ClimateRearOffPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


/**
 * @brief Class to do the unit testing of the class RearOffModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HvacServiceInterfaceManager.class, RearOffModel.class,
        ClimateRearOffPresenter.class, HvacServiceListener.class, Message.class, Bundle.class, LogUtility.class})
public class RearOffModelTest {

    /**
     * Instance of RearOffModel.
     */
    RearOffModel mRearOffModel;

    /**
     * Instance of the HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of Bundle.
     */
    @Mock
    HvacPageTouchHandler mHvacPageTouchHandler;

    /**
     * Instance of Bundle.
     */
    @Mock
    RearOffModelMessageHandler mRearOffModelMessageHandler;

    /**
     * Instance for the HvacServiceInitialState.
     */
     @Mock
     HvacServiceInitialState mHvacServiceInitialState;

    @Mock
    Message msg;

    /**
     * Instance of Handler.
     */
    @Mock
    Handler mHandler;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    HvacServiceListener mHvacServiceListener;

    /**
     * Instance of the feature list.
     */
     List<ClimateProperty> mFeatureListData;

    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceInterfaceManager.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);
        mFeatureListData = new ArrayList<>();
        mRearOffModel = new RearOffModel();

        setPrivateField("mHvacServiceInitialState", mHvacServiceInitialState);
        setPrivateField("mHvacServiceListener", mHvacServiceListener);
        setPrivateField("mLogUtility", mLogUtility);
        when(mHvacServiceListener.isIgnitionOn()).thenReturn(true);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        Field privateField = mHvacServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mHvacServiceInterfaceManager, value);
    }

    /**
     * @brief Method to test toggleMaxDefrost() method.
     */
    @Test
    public void test_toggleMaxDefrost() {
        mRearOffModel.toggleMaxDefrost(0);
    }

    /**
     * @brief Method to test toggleRearDefrost() method.
     */
    @Test
    public void test_toggleRearDefrost() {
        mRearOffModel.toggleRearDefrost(0);
    }

    /**
     * @brief Method to test toggleClimatePowerStatus() method.
     */
    @Test
    public void test_toggleClimatePowerStatus() {
        mRearOffModel.toggleClimatePowerStatus(0);
    }

    /**
     * @brief Method to test setNewLockStatus() method.
     */
    @Test
    public void test_setNewLockStatus() {
        mRearOffModel.setNewLockStatus(0);
    }

    /**
     * @brief Method to test updateInitialState() method.
     */
    @Test
    public void test_updateInitialState() {
        mRearOffModel.updateInitialState();
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_startObserving() throws Exception {
        mRearOffModel.startObserving();
    }

    /**
     * @brief Method to test stopObserving() method.
     */
    @Test
    public void test_stopObserving() throws Exception {
        mRearOffModel.stopObserving();
    }

    /**
     * @brief Method to test isPropertySupported() method.
     */
    @Test
    public void test_isPropertySupported() {
        for (int i = 0;i<1000;i++) {
            mRearOffModel.isPropertySupported(i);
        }
    }

    /**
     * @brief Method to test getSupportedProperties() method.
     */
    @Test
    public void test_getSupportedProperties() {
        List<ClimateProperty> result = mRearOffModel.getSupportedProperties();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test addPresenterListener() method.
     */
    @Test
    public void test_addPresenterListener() throws Exception {
        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);
        PowerMockito.whenNew(RearOffModelMessageHandler.class).withArguments(IRearOffModelNotifier.class)
                .thenReturn(mRearOffModelMessageHandler);
        mRearOffModel.addPresenterListener(new ClimateRearOffPresenter(null, null, null));
    }

    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        setPrivateField("mHandler", mHandler);
        mRearOffModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange_handlerNull() {
        mRearOffModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to test getWlPropertyDetails() method.
     */
    @Test
    public void test_getWlPropertyDetails() {
        ArrayList<ClimateProperty> assertNotNull = mRearOffModel.getWlPropertyDetails();
        Assert.assertNotNull(assertNotNull);
    }

    /**
     * @brief Method to test getRightTempState method.
     */
    @Test
    public void test_getRightTempState() {
        mRearOffModel.getRightTempState();
    }

    /**
     * @brief Method to test getLeftTempState method.
     */
    @Test
    public void test_getLeftTempState() {
        mRearOffModel.getLeftTempState();
    }
}

