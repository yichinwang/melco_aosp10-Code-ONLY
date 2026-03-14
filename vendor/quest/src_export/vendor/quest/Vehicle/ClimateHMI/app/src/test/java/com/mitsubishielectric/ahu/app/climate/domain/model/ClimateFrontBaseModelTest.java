/**
 * @file       ClimateFrontBaseModelTest.java
 * @brief      This file contains test implementation of ClimateFrontBaseModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

/**
 * @brief Test class for ClimateFrontBaseModel.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*" })
@PrepareForTest({ClimateFrontBaseModel.class, HvacServiceInterfaceManager.class, HvacServiceListener.class,
        Message.class, Bundle.class, Looper.class, Handler.class})
public class ClimateFrontBaseModelTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Instance of the HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of the ClimateFrontBaseModel.
     */
    @Mock
    ClimateFrontBaseModel mClimateFrontBaseModel;

    /**
     * Instance of the feature list.
     */
    @Mock
    List<ClimateProperty> mFeatureListData;

    /**
     * Instance of the IClimateFrontBaseModelNotify.
     */
    @Mock
    IClimateFrontBaseModelNotify presenterListener;
    
    /**
     * Instance of the HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of HvacServiceListener.
     */
    @Mock
    HvacServiceListener mHvacServiceListener;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mClimateProperty;

    /**
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of the Handler.
     */
    @Mock
    Handler mHandler;

    /**
     * Instance of the Message.
     */
    @Mock
    Message mMessage;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(Looper.class);
        PowerMockito.mockStatic(Handler.class);
        suppress(constructor(HvacServiceListener.class));
        suppress(constructor(HvacServiceInitialState.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        mClimateFrontBaseModel = new ClimateFrontBaseModel();

        mFeatureListData = new ArrayList<>();
        mFeatureListData.add(mClimateProperty);

        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceListener", mHvacServiceListener);
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceInitialState", mHvacServiceInitialState);
        setPrivateField(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);
    }

    /**
     * Method to be called before a test case
     */
    private void setPrivateField(Object objectClass, String fieldName, Object value) throws Exception {
        Field privateField = objectClass.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(objectClass, value);
    }


    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_startObserving() throws Exception {
        mClimateFrontBaseModel.startObserving();

    }
    /**
     * @brief Method to test stopObserving() method.
     */
    @Test
    public void test_stopObserving() {
        mClimateFrontBaseModel.stopObserving();
    }

    /**
     * @brief Method to test isPropertySupported() method.
     */
    @Test
    public void test_isPropertySupported() throws Exception {
        for (int i = 0;i<1000;i++) {
           mClimateFrontBaseModel.isPropertySupported(i);
        }

    }
    /**
     * @brief Method to test getSupportedProperties() method.
     */
    @Test
    public void test_getSupportedProperties() {
        mFeatureListData =  mClimateFrontBaseModel.getSupportedProperties();
    }

    /**
     * @brief Method to test addPresenterListener() method.
     */
    @Test
    public void test_addPresenterListener() {
        mClimateFrontBaseModel.addPresenterListener(presenterListener);
    }
    
    /**
     * @brief Method to test updateInitialClimateStatus() method.
     */
    @Test
    public void test_updateInitialClimateStatus() {
        mClimateFrontBaseModel.updateInitialClimateStatus();

    }

    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        setPrivateField(mClimateFrontBaseModel, "mHandler", mHandler);
        mClimateFrontBaseModel.notifyPropertyChange(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER,10);
    }

    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange_handlerNull() {
        mClimateFrontBaseModel.notifyPropertyChange(HvacServiceInterfaceConstants.FeatureKind.HVAC_POWER, 0);
    }

    /**
     * @brief Method to test setClimateVisibility() method.
     */
    @Test
    public void test_setClimateVisibility() {
        mClimateFrontBaseModel.setClimateVisibility(true);
    }

    /**
     * @brief Method to test getFrontHvacPowerStatus() method.
     */
    @Test
    public void test_getFrontHvacPowerStatus() {
        mClimateFrontBaseModel.getFrontHvacPowerStatus();
    }


    /**
     * @brief Method to test getFrontHvacPowerStatus() method.
     */
    @Test
    public void test_handleMessgae() throws Exception {
        Whitebox.setInternalState(mClimateFrontBaseModel, "mHandler", mHandler);
        Object object = Whitebox.getInternalState(mClimateFrontBaseModel, "mHandler");
        Whitebox.invokeMethod(object, "handleMessage", mMessage);
    }

}