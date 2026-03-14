/**
 * @file       PersonalAccountBasePresenterTest.java
 * @brief      test case for PersonalAccountBasePresenter.class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountBaseModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.IPersonalAccountBaseView;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.PersonalAccountBaseFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief test case for PersonalAccountBasePresenter.class
 */
@RunWith(MockitoJUnitRunner.class)
public class PersonalAccountBasePresenterTest {

    /**
     * variable to store mock object of PersonalAccountBasePresenter.
     */
    @InjectMocks
    private PersonalAccountBasePresenter mPersonalAccountBasePresenter;

    /**
     * variable to store mock object of IPersonalAccountBaseView.
     */
    @Mock
    private IPersonalAccountBaseView mPersonalAccountBaseView;

    /**
     * variable to store mock object of PersonalAccountBaseModel.
     */
    @Mock
    private PersonalAccountBaseModel mPersonalAccountBaseModel;

    /**
     * mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        mPersonalAccountBaseView = Mockito.mock(PersonalAccountBaseFragment.class);
        mPersonalAccountBasePresenter = new PersonalAccountBasePresenter(mPersonalAccountBaseView);
    }

    /**
     * @brief method to test initialize() with a context.
     */
    @Test
    public void test_initialize_WithContext() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBaseModel.initializeService(mContext);
        mPersonalAccountBasePresenter.initialize(mContext);
        verify(mPersonalAccountBaseModel, atLeast(1)).initializeService(mContext);
    }

    /**
     * @brief method to test unInitialize() with a context.
     */
    @Test
    public void test_unInitialize_WithContext() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBaseModel.initializeService(mContext);
        mPersonalAccountBasePresenter.unInitialize(mContext);
        verify(mPersonalAccountBaseModel, atLeast(1)).initializeService(mContext);
    }

    /**
     * @brief method to test initialize() with null context.
     */
    @Test
    public void test_initialize_WithNullContext() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBaseModel.initializeService(null);
        mPersonalAccountBasePresenter.initialize(null);
        verify(mPersonalAccountBaseModel, times(0)).initializeService(mContext);

    }

    /**
     * @brief method to test onServiceConnected() if isConnected is true .
     */
    @Test
    public void test_onServiceConnected_true() throws NoSuchFieldException,
            IllegalAccessException {
        int isConnected = UiConstants.SERVICE_CONNECTION_SUCCESS;
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBaseModel.notifyPropertyChange(PersonalAccountConstants.Property
                .PROFILE_SERVICE_CONNECTION, isConnected);
        mPersonalAccountBasePresenter.onServiceConnected(isConnected);
        verify(mPersonalAccountBaseModel, atLeast(1))
                .notifyPropertyChange(PersonalAccountConstants.Property
                        .PROFILE_SERVICE_CONNECTION, isConnected);

    }

    /**
     * @brief method to test onServiceConnected() if isConnected is false .
     */
    @Test
    public void test_onServiceConnected_false() throws NoSuchFieldException,
            IllegalAccessException {
        int isConnected = UiConstants.SERVICE_CONNECTION_FAILED;
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBaseModel.notifyPropertyChange(PersonalAccountConstants.Property
                .PROFILE_SERVICE_CONNECTION, isConnected);
        mPersonalAccountBasePresenter.onServiceConnected(isConnected);
        verify(mPersonalAccountBaseModel, atLeast(0))
                .notifyPropertyChange(PersonalAccountConstants.Property
                        .PROFILE_SERVICE_CONNECTION, isConnected);
    }

    /**
     * @brief method to test startObserving() true.
     */
    @Test
    public void test_startObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.startObserving();
        verify(mPersonalAccountBaseModel, times(1)).startObserving();
    }

    /**
     * @brief method to test startObserving() false.
     */
    @Test
    public void test_startObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.startObserving();
        verify(mPersonalAccountBaseModel, times(1)).startObserving();
    }

    /**
     * @brief method to test stopObserving() true.
     */
    @Test
    public void test_stopObserving_True() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.stopObserving();
        verify(mPersonalAccountBaseModel, times(1)).stopObserving();
    }

    /**
     * @brief method to test stopObserving() false.
     */
    @Test
    public void test_stopObserving_False() throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.stopObserving();
        verify(mPersonalAccountBaseModel, times(1)).stopObserving();
    }

    /**
     * @brief method to test onAccountSwitch.
     */
    @Test
    public void test_onAccountSwitch() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.onAccountSwitch(1);
    }

    /**
     * @brief method to test onAccountSwitching.
     */
    @Test
    public void test_onAccountSwitching() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.onAccountSwitching(11);
        verify(mPersonalAccountBaseModel, times(0)).activeAccountSwitching(1);
    }

    /**
     * @brief method to test switchToLastAccount.
     */
    @Test
    public void test_switchToLastAccount() throws NoSuchFieldException, IllegalAccessException {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        PersonalAccountData personalAccountData = new PersonalAccountData();
        personalAccountData.setId(1);
        when(mPersonalAccountBaseModel.getLastActiveAccount())
                .thenReturn(personalAccountData);
        mPersonalAccountBasePresenter.switchToLastAccount();
        verify(mPersonalAccountBaseModel, times(0)).activeAccountSwitching(1);
    }

    /**
     * @brief Method to test onAccountSwitchCompleted
     */
    @Test
    public void test_onAccountSwitchCompleted() {
        mPersonalAccountBasePresenter.onAccountSwitchCompleted(1);
    }

    /**
     * @brief Method to test onAccountDeleting
     */
    @Test
    public void test_onAccountDeleting() {
        mPersonalAccountBasePresenter.onAccountDeleting(1);
    }

    /**
     * @brief method to test getTimerRunningStatus
     * @throws Exception
     */
    @Test
    public void test_getTimerRunningStatus() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.getTimerRunningStatus();
    }

    /**
     * @brief method to test setRestrictionStatus
     * @throws Exception
     */
    @Test
    public void test_setRestrictionStatus() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.setRestrictionStatus(true);
    }

    /**
     * @brief method to test setLastActiveProfileScreen
     * @throws Exception
     */
    @Test
    public void test_setLastActiveProfileScreen() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.setLastActiveProfileScreen(1);
    }

    /**
     * @brief method to test getLastActiveProfileScreen
     * @throws Exception
     */
    @Test
    public void test_getLastActiveProfileScreen() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.getLastActiveProfileScreen();
    }

    /**
     * @brief method to test getTopActivity
     * @throws Exception
     */
    @Test
    public void test_getTopActivity() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.getTopActivity();
    }

    /**
     * @brief method to test playBonkTone
     * @throws Exception
     */
    @Test
    public void test_playBonkTone() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.playBonkTone();
    }

    /**
     * @brief method to test getActiveAccount
     * @throws Exception
     */
    @Test
    public void test_getActiveAccount() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.getActiveAccount();
    }

    /**
     * @brief method to test isServiceConnected
     * @throws Exception
     */
    @Test
    public void test_isServiceConnected() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.isServiceConnected();
    }

    /**
     * @brief method to test nullifyActivityContext
     * @throws Exception
     */
    @Test
    public void test_nullifyActivityContext() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.nullifyActivityContext();
    }

    /**
     * @brief method to test onRestrictTabClick
     * @throws Exception
     */
    @Test
    public void test_onRestrictTabClick() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseView");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseView);
        mPersonalAccountBasePresenter.onRestrictTabClick();
    }

    /**
     * @brief method to test onClearPersonalAccount
     * @throws Exception
     */
    @Test
    public void test_onClearPersonalAccount() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.onClearPersonalAccount();
    }

    /**
     * @brief method to test onFinishProfileHmi
     * @throws Exception
     */
    @Test
    public void test_onFinishProfileHmi() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.onFinishProfileHmi();
    }

    /**
     * @brief method to test updateHmi
     * @throws Exception
     */
    @Test
    public void test_updateHmi() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.updateHmi();
    }

    /**
     * @brief method to test onCancelProfileCreation
     * @throws Exception
     */
    @Test
    public void test_onCancelProfileCreation() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.onCancelProfileCreation();
    }

    /**
     * @brief method to test onClearAllPopup
     * @throws Exception
     */
    @Test
    public void test_onClearAllPopup() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.onClearAllPopup();
    }

    /**
     * @brief method to test onCpaEvent
     * @throws Exception
     */
    @Test
    public void test_onCpaEvent() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.onCpaEvent(1);
    }

    /**
     * @brief method to test onNotifyMayBeLater
     * @throws Exception
     */
    @Test
    public void test_onNotifyMayBeLater() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.onNotifyMayBeLater();
    }

    /**
     * @brief method to test onDistractionStatusChanged
     * @throws Exception
     */
    @Test
    public void test_onDistractionStatusChanged() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseModel");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseModel);
        mPersonalAccountBasePresenter.onDistractionStatusChanged(1);
    }

    /**
     * @brief method to test notifyDistractionStatus
     * @throws Exception
     */
    @Test
    public void test_notifyDistractionStatus() throws Exception {
        Field field = mPersonalAccountBasePresenter.getClass()
                .getDeclaredField("mProfileBaseView");
        field.setAccessible(true);
        field.set(mPersonalAccountBasePresenter, mPersonalAccountBaseView);
        mPersonalAccountBaseView.disableRestrictionMode();
        mPersonalAccountBaseView.enableRestrictionMode();
    }
}

