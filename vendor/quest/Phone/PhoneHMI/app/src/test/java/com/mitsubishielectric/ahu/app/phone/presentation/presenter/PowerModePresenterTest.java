/**
 * @file        PowerModePresenterTest.java
 * @brief       Test class for PowerModePresenter class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sumesh S S
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.domain.model.IPowerModeModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PowerModeModel;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * @brief Test class for PowerModePresenter
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(PowerModeModel.class)
public class PowerModePresenterTest {

    /**
     * Instance of IPowerModePresenter class.
     */
    @Mock
    IPowerModePresenter sPowerModePresenter;

    /**
     * Instance of IPowerModeModel class.
     */
    @Mock
    IPowerModeModel mPowerModeModel;

    /**
     * Instance of LogUtility class.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Context class.
     */
    Context mContext;

    /**
     * Instance of IPowerModePresenter class.
     */
    IPowerModePresenter mPowerModePresenter;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        mContext = mock(Context.class);
        mPowerModeModel = mock(PowerModeModel.class);
        PowerMockito.mockStatic(PowerModeModel.class);
        when(PowerModeModel.getInstance()).thenReturn(mPowerModeModel);
        mPowerModePresenter = PowerModePresenter.getInstance();
    }

    /**
     * @brief test method used to test  getInstance method.
     */
    @Test
    public void testGetInstance() throws Exception {
        IPowerModePresenter result = PowerModePresenter.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief test method used to test  onPowerOffPopupYesPressed method.
     */
    @Test
    public void testOnPowerOffPopupYesPressed() throws Exception {
        Field field = mPowerModePresenter.getClass().getDeclaredField("mPowerModeModel");
        field.setAccessible(true);
        field.set(mPowerModePresenter, mPowerModeModel);
        mPowerModePresenter.onPowerOffPopupYesPressed();
    }

    /**
     * @brief test method used to test  onPowerOffPopupNoPressed method.
     */
    @Test
    public void testOnPowerOffPopupNoPressed() throws Exception {
        Field field = mPowerModePresenter.getClass().getDeclaredField("mPowerModeModel");
        field.setAccessible(true);
        field.set(mPowerModePresenter, mPowerModeModel);
        mPowerModePresenter.onPowerOffPopupNoPressed();
    }

    /**
     * @brief test method used to test  onPowerOffPopupYesPressed method with null.
     */
    @Test
    public void testOnPowerOffPopupYesPressedNull() throws Exception {
        Field field = mPowerModePresenter.getClass().getDeclaredField("mPowerModeModel");
        field.setAccessible(true);
        field.set(mPowerModePresenter, null);
        mPowerModePresenter.onPowerOffPopupYesPressed();
    }

    /**
     * @brief test method used to test  onPowerOffPopupNoPressed method with null.
     */
    @Test
    public void testOnPowerOffPopupNoPressedNull() throws Exception {
        Field field = mPowerModePresenter.getClass().getDeclaredField("mPowerModeModel");
        field.setAccessible(true);
        field.set(mPowerModePresenter, null);
        mPowerModePresenter.onPowerOffPopupNoPressed();
    }
}