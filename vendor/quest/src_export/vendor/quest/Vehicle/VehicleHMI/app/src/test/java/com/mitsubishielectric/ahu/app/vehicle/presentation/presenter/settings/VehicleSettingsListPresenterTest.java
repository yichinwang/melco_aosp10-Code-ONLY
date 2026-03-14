/**
 * @file       VehicleSettingsListPresenterTest.java
 * @brief      This file contains test implementation of VehicleSettingsListPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Mounika
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.IVehicleSettingsListModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsListModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripContainerModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsListPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IVehicleSettingsListView;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleSettingsListPresenter.class, LogUtility.class,
        VsmServiceInterfaceManager.class, VehicleTripContainerModel.class, ISystemSettingServiceListener.Stub.class,SystemSettingsInterfaceManager.class})
public class VehicleSettingsListPresenterTest {
    /**
     * variable to store mock object of VehicleSettingsListPresenter.
     */
    private VehicleSettingsListPresenter mVehicleSettingsListPresenter;

    SettingsListItem settingsListItem;

    /**
     * variable to store mock object of VehicleSettingsListModel.
     */
    @Mock
    private VehicleSettingsListModel mVehicleSettingsListModel;

    /**
     * variable to store mock object of VehicleSettingsListView.
     */
    @Mock
    private IVehicleSettingsListView mVehicleSettingsListView;

    @Mock
    private IVehicleSettingsListModelNotify presenterListener;

    /**
     * Variable to hod settings list.
     */
    private ArrayList<SettingsListItem> mSettingsList;

    /**
     * Variable to hold invalid settings id
     */
    private static final int INVALID_SETTINGS_ID = -1;

    /**
     * Instance of LogUtility.
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */


    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        suppress(constructor(VehicleTripContainerModel.class));

        mSettingsList = new ArrayList<SettingsListItem>();

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);

        SystemSettingsInterfaceManager systemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> systemSettingsInterfaceManager);

        mVehicleSettingsListPresenter  = new VehicleSettingsListPresenter(mVehicleSettingsListView);
        PowerMockito.whenNew(VehicleSettingsListModel.class).withNoArguments().thenReturn(mVehicleSettingsListModel);
    }
    /**
     * Method to be called after a test case to release the resources
     */
    @After
    public void tearDown(){
        mSettingsList = null;
    }

    /**
     * Method to load Settings list data
     */

    public void initSettingsListData() {
        mSettingsList.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.LIGHTS,
                0,0,null, true));
        mSettingsList.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.UNITS,
                0,0,null, true));
        mSettingsList.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.MIRRORS,
                0,0,null, true));
        mSettingsList.add(new SettingsListItem(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                0,0,null, true));
        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                0,0,null, true));

        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.ENGINEERING_MODE,
                0,0,null, true));
        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.DEALER_MODE,
                0,0,null, true));
        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.ANTI_THEFT,
                0,0,null, true));
        mSettingsList.add( new SettingsListItem(VsmServiceInterfaceConstants.Kind.COMPASS,
                0,0,null, true));
    }


    /**
     * Method to test loadSettingsDetails.
     */
    @Test
    public void test_loadSettingsList() {
        mVehicleSettingsListView.updateSettingsList(mSettingsList);
        mVehicleSettingsListPresenter.loadSettingsList();
    }
    /**
     * Method to test loadSettingsDetails.
     */
    @Test
    public void test_loadSettingsList_invalid() {
        mVehicleSettingsListView.updateSettingsList(null);
        mVehicleSettingsListPresenter.loadSettingsList();
    }

    /**
     * Method to test getSelectedPosition.
     */
    @Test
    public void test_getSelectedPosition() {
        mVehicleSettingsListModel.addPresenterListener(presenterListener);
        mVehicleSettingsListPresenter.getSelectedPosition(0);

    }

    /**
     * Method to test loadSettingsDetails for engineeering mode.
     */
    @Test
    public void test_loadSettingsDetails_engineeeringmode() {
        int index = VsmServiceInterfaceConstants.Kind.ENGINEERING_MODE;
        mVehicleSettingsListPresenter.loadSettingsDetails(index, 1);
        verify(mVehicleSettingsListView, times(1)).
                startEngineeringMode();
    }

    /**
     * Method to test loadSettingsDetails for dealer mode.
     */
    @Test
    public void test_loadSettingsDetails_dealermode() {
        int index = VsmServiceInterfaceConstants.Kind.DEALER_MODE;
        mVehicleSettingsListPresenter.loadSettingsDetails(index,2);
        verify(mVehicleSettingsListView, times(1)).
                startDealerMode();
    }

    /**
     * Method to test loadSettingsDetails for anti-theft.
     */
    @Test
    public void test_loadSettingsDetails_antitheft() {
        int index = VsmServiceInterfaceConstants.Kind.ANTI_THEFT;
        mVehicleSettingsListPresenter.loadSettingsDetails(index, 3);
        verify(mVehicleSettingsListView, times(1)).
                startAntiTheft();
    }

    /**
     * Method to test loadSettingsDetails for key-sense.
     */
    @Test
    public void test_loadSettingsDetails_keysense() {
        int settingId = VsmServiceInterfaceConstants.Kind.KEY_SENSE;
        mVehicleSettingsListPresenter.loadSettingsDetails(settingId, 3);
    }

    /**
     * Method to test loadSettingsDetails for driver distraction.
     */
    @Test
    public void test_loadSettingsDetails_driverDistraction() {
        int settingId = VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3;
        mVehicleSettingsListPresenter.loadSettingsDetails(settingId, 3);
    }

    /**
     * Method to test loadSettingsDetails for compass.
     */
    @Test
    public void test_loadSettingsDetails_compass() {
        int index = VsmServiceInterfaceConstants.Kind.COMPASS;
        mVehicleSettingsListPresenter.loadSettingsDetails(index, 2);
        verify(mVehicleSettingsListView, times(1)).
                startCompass();
    }

    /**
     * Method to test loadSettingsDetails for ignition.
     */
    @Test
    public void test_loadSettingsDetails_showIgn() {
        int index = VsmServiceInterfaceConstants.Kind.SHOW_IGN_OFF_POPUP;
        mVehicleSettingsListPresenter.loadSettingsDetails(index, 1);
    }
    /**
     * Method to test loadSettingsDetails for Audio.
     */
    @Test
    public void test_loadSettingsDetails_audio() {
        int index = VsmServiceInterfaceConstants.Kind.AUDIO;
        mVehicleSettingsListPresenter.loadSettingsDetails(index, 1);
    }
    /**
     * Method to test loadSettingsDetails for Mirror and wipers.
     */
    @Test
    public void test_loadSettingsDetails_mirrors() {
        int index = VsmServiceInterfaceConstants.Kind.MIRRORS;
        when(mVehicleSettingsListModel.getSettingMainList()).thenReturn(mSettingsList);
        mVehicleSettingsListPresenter.loadSettingsDetails(index, 1);
    }
    /**
     * Method to test loadSettingsDetails for doors and locks.
     */
    @Test
    public void test_loadSettingsDetails_doors() {
        int index = VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK;
        when(mVehicleSettingsListModel.getSettingMainList()).thenReturn(mSettingsList);
        mVehicleSettingsListPresenter.loadSettingsDetails(index, 2);
    }

    /**
     * Method to test loadSettingsDetails for safety.
     */
    @Test
    public void test_loadSettingsDetails_safety() {
        int index = VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE;
        when(mVehicleSettingsListModel.getSettingMainList()).thenReturn(mSettingsList);
        mVehicleSettingsListPresenter.loadSettingsDetails(index, 1);
    }

    /**
     * Method to test start Observer.
     */
    @Test
    public void test_startObserving() {
        mVehicleSettingsListPresenter.startObserver();
    }

    /**
     * Method to test stop Observer.
      */
    @Test
    public void test_stopObserving() {
        mVehicleSettingsListPresenter.stopObserver();
   }

    /**
     * Method to test onExternalInputKeyObserved when tune knobe browse enter.
     */
    @Test
    public void test_onExternalInputKeyObserved_browseEnter() {
        mVehicleSettingsListPresenter.onExternalInputKeyObserved(
                VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER);
        verify(mVehicleSettingsListView, times(1)).
                onTuneKnobEnterPressed();
    }

    /**
     * Method to test onExternalInputKeyObserved when tune knobe right rotation.
     */
    @Test
    public void test_onExternalInputKeyObserved_right_rotation() {
        mVehicleSettingsListPresenter.onExternalInputKeyObserved
                (VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION);
        verify(mVehicleSettingsListView, times(1)).
                onTuneKnobRightScroll();
    }

    /**
     * Method to test onExternalInputKeyObserved when tune knobe left rotation.
     */
    @Test
    public void test_onExternalInputKeyObserved_left_rotation() {
        mVehicleSettingsListPresenter.onExternalInputKeyObserved(
                VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION);
        verify(mVehicleSettingsListView, times(1)).
                onTuneKnobLeftScroll();
    }

    /**
     * Method to test onExternalInputKeyObserved invalid.
     */
    @Test
    public void test_onExternalInputKeyObserved_invalid() {
        mVehicleSettingsListPresenter.onExternalInputKeyObserved(INVALID_SETTINGS_ID);
        verify(mVehicleSettingsListView, times(0)).
                onTuneKnobLeftScroll();
        verify(mVehicleSettingsListView, times(0)).
                onTuneKnobRightScroll();
        verify(mVehicleSettingsListView, times(0)).
                onTuneKnobEnterPressed();
    }

    /**
     * Method to test updateImplementationStatus.
     */
    @Test
    public void test_updateImplementationStatus() {
        mVehicleSettingsListPresenter.updateImplementationStatus(anyBoolean());
        verify(mVehicleSettingsListView, times(1)).
                updateImplementationStatus(anyBoolean());
    }


    /**
     * @brief Method to test startTimer.
     */
    @Test
    public void test_startTimer() {
        mVehicleSettingsListPresenter.startTimer();
    }

    /**
     * @brief Method to test showKeysensePinEntryBlocked.
     */
    @Test
    public void test_showKeysensePinEntryBlocked() {
        mVehicleSettingsListPresenter.showKeysensePinEntryBlocked(2233);
    }

    /**
     * @brief Method to test showDdcPopup.
     */
    @Test
    public void test_showDdcPopup() {
        mVehicleSettingsListPresenter.showDdcPopup(2233, 1);
    }

    /**
     * @brief Method to test onBankScrollItemChanged.
     */
    @Test
    public void test_onBankScrollItemChanged() {
        mVehicleSettingsListPresenter.onBankScrollItemChanged();
    }

    /**
     * @brief Method to test startExternalKeyListener.
     */
    @Test
    public void test_startExternalKeyListener() {
        mVehicleSettingsListPresenter.startExternalKeyListener();
    }

    /**
     * @brief Method to test stopExternalKeyListener.
     */
    @Test
    public void test_stopExternalKeyListener() {
        mVehicleSettingsListPresenter.stopExternalKeyListener();
    }

    /**
     * @brief Method to test notifyCloseKeypad.
     */
    @Test
    public void test_notifyCloseKeypad() {
        mVehicleSettingsListPresenter.notifyCloseKeypad();
    }

    /**
     * @brief Method to test closeKeypad.
     */
    @Test
    public void test_closeKeypad() {
        mVehicleSettingsListPresenter.closeKeypad();
    }

    /**
     * @brief Method to test getKeySenseTimerStatus.
     */
    @Test
    public void test_getKeySenseTimerStatus() {
        mVehicleSettingsListPresenter.getKeySenseTimerStatus();
    }

    /**
     * @brief Method to test showPinSetUpKeyPad.
     */
    @Test
    public void test_showPinSetUpKeyPad() {
        mVehicleSettingsListPresenter.showPinSetUpKeyPad(2334);
    }

    /**
     * @brief Method to test startKeysenseSettingsList.
     */
    @Test
    public void test_startKeysenseSettingsList() {
        mVehicleSettingsListPresenter.startKeysenseSettingsList(2334, 1);
    }

    /**
     * @brief Method to test updateTimeoutReset.
     */
    @Test
    public void test_updateTimeoutReset() {
        mVehicleSettingsListPresenter.updateTimeoutReset();
    }

    /**
     * @brief Method to test updateSettingsList.
     */
    @Test
    public void test_updateSettingsList() {
        mVehicleSettingsListPresenter.updateSettingsList(2334);
    }

    /**
     * @brief Method to test getworkingConditions.
     */
    @Test
    public void test_getworkingConditions() {
        mVehicleSettingsListPresenter.getworkingConditions();
    }

    /**
     * @brief Method to test onRefreshLanguageList.
     */
    @Test
    public void test_onRefreshLanguageList() {
        mVehicleSettingsListPresenter.onRefreshLanguageList();
    }

    /**
     * @brief Method to test setReturnFromLanguage.
     */
    @Test
    public void test_setReturnFromLanguage() {
        mVehicleSettingsListPresenter.setReturnFromLanguage(true);
    }

    /**
     * @brief Method to test isReturnFromLanguage.
     */
    @Test
    public void test_isReturnFromLanguage() {
        mVehicleSettingsListPresenter.isReturnFromLanguage();
    }
}
