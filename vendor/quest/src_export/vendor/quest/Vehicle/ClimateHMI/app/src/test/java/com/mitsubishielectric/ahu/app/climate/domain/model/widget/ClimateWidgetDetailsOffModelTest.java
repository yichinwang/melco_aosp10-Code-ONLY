/**
 * @file       ClimateWidgetDetailsOffModelTest.java
 * @brief      This file contains test implementation of ClimateWidgetDetailsOffModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;

/**
 * @brief Class to do the unit testing of the class ClimateWidgetDetailsOffModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateWidgetDetailsOffModel.class, HvacServiceListener.class,
        HvacServiceInterfaceManager.class, LogUtility.class})
public class ClimateWidgetDetailsOffModelTest {

    /**
     * Instance of the HvacServiceInterfaceManager
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of the ClimateWidgetDetailsOffModel
     */
    @Mock
    ClimateWidgetDetailsOffModel mClimateWidgetDetailsOffModel;

    /**
     * Instance of the HvacServiceListener
     */
    @Mock
    HvacServiceListener mHvacServiceListener;

    /**
     * Instance of IClimateServiceInterface.
     */
    @Mock
    IHvacServiceInterface mHvacServiceInterface;

    /**
     * Instance of the LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(LogUtility.class));
        suppress(constructor(HvacServiceListener.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        mClimateWidgetDetailsOffModel = new ClimateWidgetDetailsOffModel();

        setPrivateField("mLogUtility", mLogUtility);
        setPrivateField("mHvacServiceListener", mHvacServiceListener);
        setPrivateField("mHvacServiceInterface", mHvacServiceInterface);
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
     * @brief Method to check the setPowerButtonStatus method.
     */
    @Test
    public void test_setPowerButtonStatus() {
        mClimateWidgetDetailsOffModel.setPowerButtonStatus(0);
        mHvacServiceInterfaceManager.toggleClimatePower(0,0);
    }
}