/**
 * @file       KeySensePresenterTest.java
 * @brief      This file contains test implementation of KeySensePresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.keysense;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.keysense.KeySenseModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense.IKeySenseView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense.KeySenseKeyPadFragment;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for KeySenseModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VsmServiceInterfaceManager.class, LogUtility.class,
        SystemSettingsInterfaceManager.class})
public class KeySensePresenterTest {

    /**
     * variable to store mock object of KeySenseModel.
     */
    @Mock
    KeySenseModel mKeySenseModel;

    /**
     * variable to store mock object of IKeySenseView.
     */
    @Mock
    IKeySenseView mIKeySenseView;

    /**
     * variable to store mock object of KeySensePresenter.
     */
    KeySensePresenter keySensePresenter;

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        KeySenseKeyPadFragment keySenseKeyPadFragment =
                Mockito.mock(KeySenseKeyPadFragment.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLogUtility);

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);

        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);


        keySensePresenter = new KeySensePresenter(keySenseKeyPadFragment);
    }

    /**
     * @brief Method to test setPinNumber().
     */
    @Test
    public void test_setPinNumber() throws Exception {
        keySensePresenter.setPinNumber(0, "3454");
    }

    /**
     * @brief Method to test showIncorrectPinPopUp().
     */
    @Test
    public void test_showIncorrectPinPopUp() throws Exception {
        keySensePresenter.showIncorrectPinPopUp(0);
    }

    /**
     * @brief Method to test showKeysensePinEntryBlocked().
     */
    @Test
    public void test_showKeysensePinEntryBlocked() throws Exception {
        keySensePresenter.showKeysensePinEntryBlocked(0);
    }

    /**
     * @brief Method to test errorPinNumber().
     */
    @Test
    public void test_errorPinNumber() throws Exception {
        keySensePresenter.errorPinNumber(0);
    }

    /**
     * @brief Method to test replaceMeWithExpectedResult().
     */
    @Test
    public void test_getPin() throws Exception {
        String result = keySensePresenter.getPin();
    }

    /**
     * @brief Method to test activateKeySense().
     */
    @Test
    public void test_activateKeySense() throws Exception {
        int result = keySensePresenter.activateKeySense();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test deactivateKeySense().
     */
    @Test
    public void test_deactivateKeySense() throws Exception {
        int result = keySensePresenter.deactivateKeySense();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test startTimer().
     */
    @Test
    public void test_startTimer() throws Exception {
        keySensePresenter.startTimer();
    }

    /**
     * @brief Method to test setRestrictionStatus().
     */
    @Test
    public void test_setRestrictionStatus() throws Exception {
        keySensePresenter.setRestrictionStatus(true);
    }

    /**
     * @brief Method to test showConfirmPopup().
     */
    @Test
    public void test_showConfirmPopup() throws Exception {
        keySensePresenter.showConfirmPopup(0);
    }

    /**
     * @brief Method to test applyStyleForKeySenseKeyPad().
     */
    @Test
    public void test_applyStyleForKeySenseKeyPad() throws Exception {
        keySensePresenter.applyStyleForKeySenseKeyPad(0);
    }

    /**
     * @brief Method to test getKeySenseStatus().
     */
    @Test
    public void test_getKeySenseStatus() throws Exception {
        when(mKeySenseModel.getKeySenseStatus()).thenReturn(0);
        int result = keySensePresenter.getKeySenseStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test comparePiN().
     */
    @Test
    public void test_comparePiN() throws Exception {
        when(mKeySenseModel.comparePiN(anyInt())).thenReturn(0);
        int result = keySensePresenter.comparePiN(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test startKeySenseSettingsList().
     */
    @Test
    public void test_startKeySenseSettingsList() throws Exception {
        keySensePresenter.startKeySenseSettingsList(0);
    }

    /**
     * @brief Method to test closeKeyPad().
     */
    @Test
    public void test_closeKeyPad() throws Exception {
        keySensePresenter.closeKeyPad();
    }
}

