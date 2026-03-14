/**
 * @file       KeySenseModelTest.java
 * @brief      This file contains test implementation of KeySenseModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.keysense;

import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.keysense.IKeySenseModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.keysense.KeySensePresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.keysense.KeySenseKeyPadFragment;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Test for KeySenseModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VsmServiceInterfaceManager.class, LogUtility.class,
        SystemSettingsInterfaceManager.class, ISystemSettingServiceListener.Stub .class})
public class KeySenseModelTest {

    /**
     * variable to store mock object of IKeySenseModelNotify.
     */
    @Mock
    IKeySenseModelNotify mKeySensePresenter;

    /**
     * variable to store mock object of KeySenseModel.
     */
    KeySenseModel mKeySenseModel;

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    SystemSettingsInterfaceManager mSystemSettingsInterfaceManager;

    /**
     * @brief Method to be called before a test case.
     */

    /**
     * Instance of SystemSettingsInterfaceManager.
     */


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLogUtility);
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);
        mKeySenseModel=PowerMockito.mock(KeySenseModel.class);
        //mKeySenseModel = new KeySenseModel();
    }

    /**
     * @brief Method to test addPresenterListener().
     */
    @Test
    public void test_addPresenterListener() throws Exception {

        mKeySenseModel.addPresenterListener(new KeySensePresenter(new KeySenseKeyPadFragment()));
    }

    /**
     * @brief Method to test setKeySensePin().
     */
    @Test
    public void test_setKeySensePin() throws Exception {
        mKeySenseModel.setKeySensePin(0, "21");
    }

    /**
     * @brief Method to test validateInCorrectKeySensePin().
     */
    @Test
    public void test_validateInCorrectKeySensePin() throws Exception {
        mKeySenseModel.validateInCorrectKeySensePin(0);
    }

    /**
     * @brief Method to test setRestrictionStatus().
     */
    @Test
    public void test_setRestrictionStatus() throws Exception {
        mKeySenseModel.setRestrictionStatus(true);
    }

    /**
     * @brief Method to test showKeySenseConfirmPopup().
     */
    @Test
    public void test_showKeySenseConfirmPopup() throws Exception {
        mKeySenseModel.showKeySenseConfirmPopup(0);
    }

    /**
     * @brief Method to test applyStyleForKeySenseKeyPad().
     */
    @Test
    public void test_applyStyleForKeySenseKeyPad() throws Exception {
        mKeySenseModel.applyStyleForKeySenseKeyPad(0);
    }

    /**
     * @brief Method to test getKeySenseStatus().
     */
    @Test
    public void test_getKeySenseStatus() throws Exception {
        int result = mKeySenseModel.getKeySenseStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test showIncorrectPinPopUp().
     */
    @Test
    public void test_showIncorrectPinPopUp() throws Exception {
        mKeySenseModel.showIncorrectPinPopUp(0);
    }

    /**
     * @brief Method to test showKeysensePinEntryBlocked().
     */
    @Test
    public void test_showKeysensePinEntryBlocked() throws Exception {
        mKeySenseModel.showKeysensePinEntryBlocked(0);
    }

    /**
     * @brief Method to test startTimer().
     */
    @Test
    public void test_startTimer() throws Exception {
        mKeySenseModel.startTimer();
    }

    /**
     * @brief Method to test comparePiN().
     */
    @Test
    public void test_comparePiN() throws Exception {
        int result = mKeySenseModel.comparePiN(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test startKeySenseSettingsList().
     */
    @Test
    public void test_startKeySenseSettingsList() throws Exception {
        mKeySenseModel.startKeySenseSettingsList(0);
    }

    /**
     * @brief Method to test notifySettingsPropertyChange().
     */
    @Test
    public void test_notifySettingsPropertyChange() throws Exception {
        mKeySenseModel.notifySettingsPropertyChange(0, 0);
        mKeySenseModel.notifySettingsPropertyChange(0, 1);
        mKeySenseModel.notifySettingsPropertyChange(3086, 1);

    }

}

