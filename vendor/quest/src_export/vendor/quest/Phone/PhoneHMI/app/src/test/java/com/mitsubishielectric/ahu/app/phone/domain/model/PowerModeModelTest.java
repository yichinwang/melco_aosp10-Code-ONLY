/**
 * @file        PowerModeModelTest.java
 * @brief       Test class for PowerModeModel class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceEventHandler;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceEventListener;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief Test class for PowerModeModel used to handle power mode functionality related events, method and data.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneServiceEventHandler.class, PhoneServiceEventListener.class})
public class PowerModeModelTest {

    /**
     * Instance of PhoneServiceInterface.
     */
    @Mock
    PhoneServiceInterface mPhoneServiceInterface;
    /**
     * Instance of IPowerModeModel.
     */
    IPowerModeModel mPowerModeModel;

    /**
     * @brief method to initialize all objects
     */
    @Before
    public void setUp() {
        PowerMockito.suppress(MemberMatcher.constructor(PhoneServiceEventHandler.class));
        PowerMockito.suppress(MemberMatcher.constructor(PhoneServiceEventListener.class));
        MockitoAnnotations.initMocks(this);
        mPowerModeModel=PowerModeModel.getInstance();
    }

    /**
     * @brief Test function used to  test getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        IPowerModeModel result = PowerModeModel.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Test function used to  test onPowerOffPopupYesPressed
     */
    @Test
    public void testOnPowerOffPopupYesPressed() throws Exception {
        Field fieldPhoneServiceInterface = mPowerModeModel.getClass().getDeclaredField("mPhoneServiceInterface");
        fieldPhoneServiceInterface.setAccessible(true);
        fieldPhoneServiceInterface.set(mPowerModeModel, mPhoneServiceInterface);
        mPowerModeModel.onPowerOffPopupYesPressed();
    }

    /**
     * @brief Test function used to  test onPowerOffPopupNoPressed
     */
    @Test
    public void testOnPowerOffPopupNoPressed() throws Exception {
        Field fieldPhoneServiceInterface = mPowerModeModel.getClass().getDeclaredField("mPhoneServiceInterface");
        fieldPhoneServiceInterface.setAccessible(true);
        fieldPhoneServiceInterface.set(mPowerModeModel, mPhoneServiceInterface);
        mPowerModeModel.onPowerOffPopupNoPressed();
    }

    /**
     * @brief Test function used to  test onPowerOffPopupYesPressed
     */
    @Test
    public void testOnPowerOffPopupYesPressedNull() throws Exception {
        Field fieldPhoneServiceInterface = mPowerModeModel.getClass().getDeclaredField("mPhoneServiceInterface");
        fieldPhoneServiceInterface.setAccessible(true);
        fieldPhoneServiceInterface.set(mPowerModeModel, null);
        mPowerModeModel.onPowerOffPopupYesPressed();
    }

    /**
     * @brief Test function used to  test onPowerOffPopupNoPressed
     */
    @Test
    public void testOnPowerOffPopupNoPressedNull() throws Exception {
        Field fieldPhoneServiceInterface = mPowerModeModel.getClass().getDeclaredField("mPhoneServiceInterface");
        fieldPhoneServiceInterface.setAccessible(true);
        fieldPhoneServiceInterface.set(mPowerModeModel, null);
        mPowerModeModel.onPowerOffPopupNoPressed();
    }
}