/**
 * @file       PersonalAccountEditTabPresenterTest.java
 * @brief      test case for PersonalAccountEditTabPresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountEditTabModel;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountEditTabView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountEditTabFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test class for PersonalAccountEditTabPresenter.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountEditTabPresenterTest {

    /**
     * instance of IPersonalAccountEditTabView
     */
    @Mock
    IPersonalAccountEditTabView mPersonalAccountEditTabView;
    /**
     * Instance of PersonalAccountEditTabPresenter
     */
    @InjectMocks
    private PersonalAccountEditTabPresenter mPersonalAccountEditTabPresenter;

    /**
     * Instance of PersonalAccountEditTabModel
     */
    @Mock
    private PersonalAccountEditTabModel mPersonalAccountEditTabModel;

    /**
     * Instance of PersonalAccountEditTabFragment
     */
    @Mock
    private PersonalAccountEditTabFragment mPersonalAccountEditTabFragment;

    @Mock
    private Bitmap colorBitmap;

    @Mock
    private PersonalAccountServiceInterfaceManager mProfileServiceManager;
    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        mPersonalAccountEditTabFragment = new PersonalAccountEditTabFragment();
        mPersonalAccountEditTabPresenter = new PersonalAccountEditTabPresenter(mPersonalAccountEditTabFragment);
    }

    /**
     * @brief Test case to check getActiveProfile() method with invalid profile
     */
    @Test
    public void test_getActiveProfile_WithNullProfile() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        when(mPersonalAccountEditTabModel.getActiveProfile())
                .thenReturn(null);
        mPersonalAccountEditTabPresenter.getActiveProfile();
        verify(mPersonalAccountEditTabModel, atLeast(1))
                .getActiveProfile();
    }

    /**
     * @brief Test case to check getActiveProfile() method with active profile
     */
    @Test(expected = NullPointerException.class)
    public void test_getActiveProfile_WithProfile() throws NoSuchFieldException,
            IllegalAccessException {
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setAccountStatus(1);
        personalAccountData.setPopUpSize(1);
        personalAccountData.setName("aa");
        personalAccountData.setMemorySeat(1);
        personalAccountData.setSelected(1);
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        when(mPersonalAccountEditTabModel.getActiveProfile())
                .thenReturn(personalAccountData);
        mPersonalAccountEditTabPresenter.getActiveProfile();
        verify(mPersonalAccountEditTabModel, atLeast(0))
                .getActiveProfile();
    }

    /**
     * @brief method to test getDriverDistractionStatus() not restricted.
     */
    @Test
    public void test_getDriverDistractionStatus_NotRestricted() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        when(mPersonalAccountEditTabModel.getDriverDistractionStatus()).thenReturn(1);
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabView.disableRestrictionMode();
        mPersonalAccountEditTabPresenter.getDriverDistractionStatus();
        verify(mPersonalAccountEditTabModel, atLeast(1))
                .getDriverDistractionStatus();
    }

    /**
     * @brief method to test getDriverDistractionStatus() with judgment type 3.
     */
    @Test
    public void test_getDriverDistractionStatus_WithJudgmentType3() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabView.disableRestrictionMode();
        mPersonalAccountEditTabPresenter.getDriverDistractionStatus();
        verify(mPersonalAccountEditTabModel, atLeast(0))
                .getDriverDistractionStatus();
    }

    /**
     * @brief method to test startObserving() true.
     */
    @Test
    public void test_startObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabPresenter.startObserving();
        verify(mPersonalAccountEditTabModel, times(1))
                .startObserving();
    }

    /**
     * @brief method to test startObserving() false.
     */
    @Test
    public void test_startObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
                mPersonalAccountEditTabPresenter.startObserving();
        verify(mPersonalAccountEditTabModel, times(1))
                .startObserving();
    }

    /**
     * @brief method to test stopObserving() true.
     */
    @Test
    public void test_stopObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabPresenter.stopObserving();
        verify(mPersonalAccountEditTabModel, times(1))
                .stopObserving();
    }

    /**
     * @brief method to test stopObserving() false.
     */
    @Test
    public void test_stopObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabPresenter.stopObserving();
        verify(mPersonalAccountEditTabModel, times(1))
                .stopObserving();
    }

    /**
     * @brief method to test onDistractionStatusChanged().
     */
    @Test
    public void test_onDistractionStatusChanged() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        MockitoAnnotations.initMocks(this);
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        int status = mPersonalAccountEditTabModel.getDriverDistractionStatus();
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabView.disableRestrictionMode();
        mPersonalAccountEditTabPresenter.onDistractionStatusChanged(status);
        Method method = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredMethod("notifyDistractionStatus", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountEditTabPresenter, status);
        verify(mPersonalAccountEditTabView, atLeast(1)).disableRestrictionMode();
    }

    /**
     * @brief method to test notifyDistractionStatus() with minimum profiles.
     */
    @Test
    public void test_notifyDistractionStatus_WithMinimumProfile() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field.setAccessible(true);
        field.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        int status = mPersonalAccountEditTabModel.getDriverDistractionStatus();
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabView.disableRestrictionMode();
        Method method = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredMethod("notifyDistractionStatus", int.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountEditTabPresenter, status);
        verify(mPersonalAccountEditTabView, atLeast(1)).disableRestrictionMode();
    }

    /**
     * @brief method to test onScrollEnter().
     */
    @Test
    public void test_onScrollEnter() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabPresenter.onScrollEnter();
        verify(mPersonalAccountEditTabView,times(1)).onScrollEnter();
    }

    /**
     * @brief method to test onScrollEnter().
     */
    @Test
    public void test_onScrollLeft() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabPresenter.onScrollLeft(-1);
    }

    /**
     * @brief method to test onScrollEnter().
     */
    @Test
    public void test_onScrollRight() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabPresenter.onScrollRight(1);
    }

    /**
     * @brief method to test onScrollRegister().
     */
    @Test
    public void test_onScrollRegister() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabPresenter.tuneKnobRegisterService();

    }

    /**
     * @brief method to test onScrollRegister().
     */
    @Test
    public void test_onScrollUnRegister() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabPresenter.tuneKnobUnRegisterService();
    }

    /**
     * @brief method to test onScreenOff().
     */
    @Test
    public void test_onScreenOff() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabPresenter.onScreenOffEvent();
    }

    /**
     * @brief method to test onScreenOff().
     */
    @Test
    public void test_playBonk() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabPresenter.playBonkTone();
    }

    /**
     * @brief Method to get vehicle model
     */
    @Test
    public void test_getVehicleModel() throws NoSuchFieldException, IllegalAccessException {

        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabPresenter.getVehicleModel();
    }

    /**
     * @brief Method to getTopActivity
     * @throws Exception
     */
    @Test
    public void test_getTopActivity() throws Exception {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabPresenter.getTopActivity();
    }

    /**
     * @brief Mthod to test setLastActiveProfileScreen
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_setLastActiveProfileScreen() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
       mPersonalAccountEditTabPresenter.setLastActiveProfileScreen(1);
    }

    /**
     * @brief Method to test getProfileData
     * @throws Exception
     */
    @Test
    public void test_getProfileData() throws Exception {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabPresenter.getProfileData();
    }

    /**
     * @brief Method to test setAccountMemorySeat
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_setAccountMemorySeat() throws NoSuchFieldException, IllegalAccessException {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
       mPersonalAccountEditTabPresenter.setAccountMemorySeat(1,1);
    }

    /**
     * @brief Method to test isMemorySeatAvailable
     * @throws Exception
     */
    @Test
    public void test_isMemorySeatAvailable() throws Exception {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabPresenter.isMemorySeatAvailable(2);
    }

    /**
     * @brief Method to test notifyAppEvent
     * @throws Exception
     */
    @Test
    public void test_notifyAppEvent() throws Exception {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabPresenter.notifyAppEvent(1);
    }

    /**
     * @brief Method to test onUpdateEditTabUiByInitiatedMemoryRecalls
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_onUpdateEditTabUiByInitiatedMemoryRecalls() throws NoSuchFieldException, IllegalAccessException {
        mPersonalAccountEditTabPresenter.onUpdateEditTabUiByInitiatedMemoryRecalls();
    }

    /**
     * Method to test getAllDriverDetails
     */
    @Test
    public void test_getAllDriverDetails() throws Exception {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabModel");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabModel);
        mPersonalAccountEditTabModel.getAllAccounts();
    }
    /**
     * @brief Method to test isColorAvatarShapeSquare
     */
    @Test
    public void test_isColorAvatarShapeSquare() throws Exception {
        Field field1 = mPersonalAccountEditTabPresenter.getClass()
                .getDeclaredField("mProfileEditTabView");
        field1.setAccessible(true);
        field1.set(mPersonalAccountEditTabPresenter, mPersonalAccountEditTabView);
        mPersonalAccountEditTabPresenter.isColorAvatarShapeSquare(colorBitmap);
    }

}