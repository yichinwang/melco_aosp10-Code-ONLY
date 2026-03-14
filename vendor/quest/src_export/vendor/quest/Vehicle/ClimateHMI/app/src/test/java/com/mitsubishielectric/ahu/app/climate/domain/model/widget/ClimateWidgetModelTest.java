/**
 * @file       ClimateWidgetModelTest.java
 * @brief      This file contains test implementation of ClimateWidgetModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IClimatePropertyObserver;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceListener;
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
import java.lang.reflect.Method;
import java.util.List;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class to do the unit testing of the class ClimateWidgetModel.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({HvacServiceInterfaceManager.class, ClimateWidgetModel.class,
        HvacServiceListener.class, LogUtility.class})
public class ClimateWidgetModelTest {

    /**
     * Denote property climate feature availability complete.
     */
    @Mock
    ClimateProperty mHvacAvailabilityComplete;

    /**
     * Denote property climate rear hvac.
     */
    @Mock
    ClimateProperty mFeatureCollectionStatus;

    /**
     * Instance of IClimatePropertyObserver.
     */
    @Mock
    IClimatePropertyObserver mIClimatePropertyObserver;

    /**
     * Instance of IClimateWidgetModelNotifier.
     */
    @Mock
    IClimateWidgetModelNotifier mIClimateWidgetModelNotifier;

    /**
     * Instance of the ClimateWidgetModel.
     */
    ClimateWidgetModel mClimateWidgetModel;

    /**
     * Instance of the HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of Intent.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(LogUtility.class));
        suppress(constructor(HvacServiceListener.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        mClimateWidgetModel = new ClimateWidgetModel();
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        setPrivateField(mClimateWidgetModel,"mLogUtility", mLogUtility);
        setPrivateField(mHvacServiceInterfaceManager,"mLogUtility", mLogUtility);
        setPrivateField(mClimateWidgetModel,"mModelNotifier", mIClimateWidgetModelNotifier);

    }

    /**
     * @brief Private Method used to initialize the data members in ClimateWidgetModel class.
     * @param classObject : name of the data receiver
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object classObject, String fieldName, Object value) throws Exception {
        Field privateField = classObject.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(classObject, value);
    }

    /**
     * @brief Method to check the startObserving method.
     */
    @Test
    public void testStartObserving() {
        mHvacAvailabilityComplete.registerObserver(mIClimatePropertyObserver);
        mFeatureCollectionStatus.registerObserver(mIClimatePropertyObserver);
        mClimateWidgetModel.startObserving();
    }


    /**
     * @brief Method to check the stopObserving method.
     */
    @Test
    public void testStopObserving() {
        mHvacAvailabilityComplete.unRegisterObserver(mIClimatePropertyObserver);
        mFeatureCollectionStatus.unRegisterObserver(mIClimatePropertyObserver);
        mClimateWidgetModel.stopObserving();
    }

    /**
     * @brief Method to check the addPresenterListener method.
     */
    @Test
    public void test_addPresenterListener() {
        mClimateWidgetModel.addPresenterListener(null);
    }

    /**
     * @brief Test case to check the BindClimateService method.
     */
    @Test
    public void testBindClimateService() throws Exception {
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        mClimateWidgetModel.bindClimateService(mContext);
    }

    /**
     * @brief Test case to check the getHvacPowerStatus method.
     */
    @Test
    public void test_getHvacPowerStatus() {
        int result = mClimateWidgetModel.getHvacPowerStatus();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Test case to check the updateHvacStatus method.
     */
    @Test
    public void test_updateHvacStatus() throws Exception {
        Method method = mClimateWidgetModel.getClass().getDeclaredMethod("updateHvacStatus",
                int.class);
        method.setAccessible(true);
        method.invoke(mClimateWidgetModel, 1 );
    }

    /**
     * @brief Test case to check the updateHvacStatus method.
     */
    @Test
    public void test_updateHvacStatus_null() throws Exception {
        setPrivateField(mClimateWidgetModel, "mModelNotifier", null);
        Method method = mClimateWidgetModel.getClass().getDeclaredMethod("updateHvacStatus",
                int.class);
        method.setAccessible(true);
        method.invoke(mClimateWidgetModel, 1 );
    }

    /**
     * @brief Test case to check the updateHvacStatus method with ModelNotifier instance not null.
     */
    @Test
    public void test_updateHvacStatus_modelNotifierNotNull() throws Exception {
        setPrivateField(mClimateWidgetModel,"mModelNotifier", mIClimateWidgetModelNotifier);
        Method method = mClimateWidgetModel.getClass().getDeclaredMethod("updateHvacStatus",
                int.class);
        method.setAccessible(true);
        method.invoke(mClimateWidgetModel, 1 );
    }

    /**
     * @brief Test case to check the notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        int[] property = {57, 3003, 11, 0};
        for (int j:property) {
            mClimateWidgetModel.notifyPropertyChange(j, 0);
        }

        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceInitialState", mHvacServiceInitialState);
        for (int j:property) {
            mClimateWidgetModel.notifyPropertyChange(j, 1);
        }
    }

    /**
     * @brief Test case to check unBindService method.
     */
    @Test
    public void test_unBindService() throws Exception {
        mClimateWidgetModel.unBindService(mContext);
    }

    /**
     * @brief Test case to check getSupportedProperties method.
     */
    @Test
    public void test_getSupportedProperties() throws Exception {
        List<ClimateProperty> result =  mClimateWidgetModel.getSupportedProperties();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Test case to check isPropertySupported method.
     */
    @Test
    public void test_isPropertySupported() {
        for (int i = 0;i<1000;i++) {
            mClimateWidgetModel.isPropertySupported(i);
        }
    }

    /**
     * @brief Test case to check updateWidgetVisibilityChanged method.
     */
    @Test
    public void test_updateWidgetVisibilityChanged() {
       mClimateWidgetModel.updateWidgetVisibilityChanged(true);
    }
}