/**
 * @file       ClimateRearBasePresenterTest.java
 * @brief      This file contains test implementation of ClimateRearBasePresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.rear;

import android.content.Context;

import com.mitsubishielectric.ahu.app.climate.common.constant.ResourceConstants;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.ClimateRearBaseHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.ClimateRearBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.rear.IClimateRearBaseModelNotifier;
import com.mitsubishielectric.ahu.app.climate.presentation.view.rear.IClimateRearBasePage;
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

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateRearBasePresenter.class, HvacServiceInterfaceManager.class,
        ClimateRearBaseModel.class, IClimateRearBasePage.class, LogUtility.class})
public class ClimateRearBasePresenterTest {

    /**
     * Instance of the ViewInterface
     */
    @Mock
    IClimateRearBasePage mIClimateRearBasePage;

    /**
     * Instance of ClimateRearBasePresenter.
     */
    @Mock
    ClimateRearBasePresenter mClimateRearBasePresenter;

    /**
     * Instance of ClimateRearBaseModel.
     */
    @Mock
    ClimateRearBaseModel mClimateRearBaseModel;

    /**
     * Instance of ClimateRearBaseHandler.
     */
    @Mock
    ClimateRearBaseHandler mClimateRearBaseHandler;

    /**
     * Instance of the IClimateRearBaseModelNotifier.
     */
    @Mock
    IClimateRearBaseModelNotifier mIClimateRearBaseModelNotifier;

    /**
     * Instance of IClimateRearBaseModelNotifier.
     */
    Object mClimateRearBaseModelNotifierObject;
    
    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceInterfaceManager.class));
        suppress(constructor(LogUtility.class));
        PowerMockito.whenNew(ClimateRearBaseHandler.class).withArguments(mIClimateRearBaseModelNotifier).
                thenReturn(mClimateRearBaseHandler);
        PowerMockito.whenNew(ClimateRearBaseModel.class).withNoArguments()
                .thenReturn(mClimateRearBaseModel);
        mClimateRearBasePresenter = new ClimateRearBasePresenter(mContext,mIClimateRearBasePage);
        mClimateRearBaseModelNotifierObject = setField();
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField() throws Exception {
        Field privateField = mClimateRearBasePresenter.getClass().getDeclaredField("mClimateRearBaseModelNotifier");
        privateField.setAccessible(true);
        return privateField.get(mClimateRearBasePresenter);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param className : name of the data member
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(Object className, String name, Class<?>... parameterTypes) throws Exception {
        Method method = className.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        ClimateRearBasePresenter result = new ClimateRearBasePresenter(mContext,mIClimateRearBasePage);
        Assert.assertNotNull(result);
    }

    /**
     * @breif Method to register the observer.
     */
    @Test
    public void test_start() {
        mClimateRearBasePresenter.start();
    }

    /**
     * @breif Method to unRegister the observer.
     */
    @Test
    public void test_stop() {
        mClimateRearBasePresenter.stop();
    }

    /**
     * @breif Method to test get the initial data details.
     */
    @Test
    public void test_loadInitialDetails() {
        mClimateRearBasePresenter.loadInitialDetails();
    }
    /**
     * @breif Method to test update the rear power status change.
     */
    @Test
    public void test_rearPowerStatusChanged() {
        for (int i =0;i<10 ; i++){
            mClimateRearBasePresenter.rearPowerStatusChanged(i);
        }
    }

    /**
     * @breif Method to test isPowerStatusChanged.
     */
    @Test
    public void test_isPowerStatusChanged() {
        int[] powerStatus ={-1,0,1,2,3,4,5,6,7};
        for (int j : powerStatus) {
            when(mClimateRearBaseModel.getRearHvacPowerStatus()).thenReturn(j);
            mClimateRearBasePresenter.isPowerStatusChanged();

        }
    }

    /**
     * @breif Method to test updateNewPowerChange.
     */
    @Test
    public void test_updateNewPowerChange() {
        when(mClimateRearBaseModel.isRearTabAvailable()).thenReturn(true);
        mClimateRearBasePresenter.updateNewPowerChange();
    }

    /**
     * @breif Method to test setClimateVisibility.
     */
    @Test
    public void test_setClimateVisibility_true() {
        mClimateRearBasePresenter.setClimateVisibility(true);
    }

    /**
     * @breif Method to test setRearScreenVisibility.
     */
    @Test
    public void test_setRearScreenVisibility() {
        mClimateRearBasePresenter.setRearScreenVisibility(true);
    }

    /**
     * @breif Method to test onUpdateLeftTemperatureStatus.
     */
    @Test
    public void test_onRearPowerStatusChanged() throws Exception {
        Method method = setPrivateMethod(mClimateRearBaseModelNotifierObject,"onRearPowerStatusChanged", int.class);
        method.invoke(mClimateRearBaseModelNotifierObject,  0);
    }

    /**
     * @breif Method to test onClimateRearBlowerStatusChange.
     */
    @Test
    public void test_onClimateRearBlowerStatusChange() throws Exception {
        Method method = setPrivateMethod(mClimateRearBaseModelNotifierObject,"onClimateRearBlowerStatusChange", int.class);
        method.invoke(mClimateRearBaseModelNotifierObject,  0);
    }
}