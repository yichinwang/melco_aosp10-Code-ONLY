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
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class to do the unit testing of the class ClimateWidgetModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ComfortWidgetBaseModel.class, ClimateSeatServiceInterfaceManager.class,
        ClimateSeatServiceListener.class, Bundle.class})
public class ComfortWidgetBaseModelTest {

    /**
     * Instance of the IComfortWidgetModelNotifier.
     */
    @Mock
    IComfortWidgetModelNotifier mBaseModelNotifier;

    /**
     * Instance of the ComfortWidgetBaseModel.
     */

    ComfortWidgetBaseModel mComfortWidgetBaseModel;

    /**
     * Instance of the feature list.
     */
    private List<ClimateProperty> mFeatureListData;

    /**
     * Instance of the ComfortWidgetBaseModel.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Method to be called before a test case
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mComfortWidgetBaseModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mComfortWidgetBaseModel, value);
    }

    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mComfortWidgetBaseModel = new ComfortWidgetBaseModel();
        suppress(constructor(ClimateSeatServiceListener.class));
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        ClimateSeatServiceInterfaceManager climateSeatServiceInterfaceManager = Mockito.mock
                (ClimateSeatServiceInterfaceManager.class);
        PowerMockito.mockStatic(ClimateSeatServiceInterfaceManager.class);
        when(ClimateSeatServiceInterfaceManager.getInstance()).
                thenReturn(climateSeatServiceInterfaceManager);
    }

    /**
     * Method to test bindService service.
     */
    @Test
    public void test_bindService() throws Exception{
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        mComfortWidgetBaseModel.bindService(mContext);
    }

    /**
     * Method to test UnbindService service.
     */
    @Test
    public void test_unbindService() throws Exception{
        mComfortWidgetBaseModel.unBindService(mContext);
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_startObserving() {
        mComfortWidgetBaseModel.startObserving();

    }
    /**
     * @brief Method to test stopObserving() method.
     */
    @Test
    public void test_stopObserving() {
        mComfortWidgetBaseModel.stopObserving();

    }

    /**
     * @brief Method to test isPropertySupported() method.
     */
    @Test
    public void test_isPropertySupported() {
        int property = 0;
        for (int i = 0;i<1000;i++) {
            property = mComfortWidgetBaseModel.isPropertySupported(i);
            Assert.assertNotNull(property);
        }
    }

    /**
     * @brief Method to test getSupportedProperties() method.
     */
    @Test
    public void test_getSupportedProperties() {
        mFeatureListData =  mComfortWidgetBaseModel.getSupportedProperties();
        Assert.assertNotNull(mFeatureListData);

    }

    /**
     * @brief Method to test addPresenterListener() method.
     */
    @Test
    public void test_addPresenterListener() {
        mComfortWidgetBaseModel.addPresenterListener(mBaseModelNotifier);

    }

    /**
     * @brief Method to test notifyPropertyChange_connected() method.
     */
    @Test
    public void test_notifyPropertyChange_connectedStatus() throws Exception {
        setPrivateField("mBaseModelNotifier",mBaseModelNotifier);
        mComfortWidgetBaseModel.notifyPropertyChange(Constants.CLIMATE_SEAT_SERVICE_INITIALIZED,
                1);
    }

    /**
     * @brief Method to test notifyPropertyChange method with .
     */
    @Test
    public void test_notifyPropertyChange_notConnectedStatus() throws Exception {
        setPrivateField("mBaseModelNotifier",mBaseModelNotifier);
        mComfortWidgetBaseModel.notifyPropertyChange(Constants.CLIMATE_SEAT_SERVICE_INITIALIZED,
                2);
    }


    /**
     * @brief Method to test updateWidgetVisibilityChanged method with .
     */
    @Test
    public void test_updateWidgetVisibilityChanged() throws Exception {
        setPrivateField("mBaseModelNotifier",mBaseModelNotifier);
        mComfortWidgetBaseModel.updateWidgetVisibilityChanged(true);
    }

    /**
     * @brief Method to test notifyPropertyChange method with propertyType not climate seat service
     * initialized.
     */
    @Test
    public void test_notifyPropertyChange_propertyTypeNotClimateSeatService() throws Exception {
        setPrivateField("mBaseModelNotifier",mBaseModelNotifier);
        mComfortWidgetBaseModel.notifyPropertyChange(1,2);
    }
}