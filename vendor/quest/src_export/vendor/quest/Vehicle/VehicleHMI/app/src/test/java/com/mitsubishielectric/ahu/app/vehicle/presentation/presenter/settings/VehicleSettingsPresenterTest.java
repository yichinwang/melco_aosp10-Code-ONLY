/**
 * @file       VehicleSettingsPresenterTest.java
 * @brief      This file contains test implementation of VehicleSettingsPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsListModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IVehicleSettingsView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.VehicleSettingsFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleSettingsPresenter.class, LogUtility.class})
public class VehicleSettingsPresenterTest {

    /** variable to store mock object of VehicleSettingsPresenter.
     */

    private VehicleSettingsPresenter mVehicleSettingsPresenter;

    /**
     * variable to store mock object of VehicleSettingsModel.
     */
    @Mock
    private VehicleSettingsModel mVehicleSettingsModel;

    /**
     * variable to store mock object of IVehicleSettingsView.
     */
    @Mock
     private IVehicleSettingsView vehicleSettingsView;

    /**
     * variable to store mock object of VehicleSettingsFragment.
     */
    @Mock
    private VehicleSettingsFragment mVehicleSettingsFragment;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to hold invalid settings view id
     */
    private static final int INVALID_SETTING_VIEW_ID = -1;

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(VehicleSettingsModel.class).withNoArguments().thenReturn(mVehicleSettingsModel);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        mVehicleSettingsPresenter = new VehicleSettingsPresenter(vehicleSettingsView);
    }

    /**
     * Method to test loadSettingsDetails.
     */
    @Test
    public void test_loadSettingsView_if_case() {
        when(mVehicleSettingsModel.getActiveSettingsView(true)).thenReturn(INVALID_SETTING_VIEW_ID);
        mVehicleSettingsPresenter.loadSettingsListView();
        verify(mVehicleSettingsFragment, times(0)).updateSettingsListView();
        verify(mVehicleSettingsFragment, times(0))
                .updateSettingsDetailsView(0,true);
    }

    /**
     * Method to test loadSettingsDetails listView.
     */
    @Test
    public void test_loadSettingsView_listView() {
        when(mVehicleSettingsModel.getActiveSettingsView(true)).
                thenReturn(VehicleHmiConstants.SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
        mVehicleSettingsPresenter.loadSettingsListView();

    }

    /**
     * Method to test loadSettingsDetails detailView.
     */
    @Test
    public void test_loadSettingsView_detailedView() {
        when(mVehicleSettingsModel.getActiveSettingsView(true)).
                thenReturn(VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW);
        mVehicleSettingsPresenter.loadSettingsListView();

    }

    /**
     * Method to test loadDateSettingsView.
     */
    @Test
    public void test_loadDateSettingsView() {
        mVehicleSettingsPresenter.loadDateSettingsView();

    }

    /**
     * Method to test initialize.
     */
    @Test
    public void test_initialize() {
        mVehicleSettingsPresenter.initialize(mContext);
        verify(mVehicleSettingsModel, times(1))
                .initializeSettings(mContext);
    }

    /**
     * Method to test startObserver
     */
    @Test
    public void test_startObserver() {
        mVehicleSettingsPresenter.startObserver();
        verify(mVehicleSettingsModel, times(1)).startObserving();
    }

    /**
     * Method to test stopObserver
     */
    @Test
    public void test_stopObserver() {
        mVehicleSettingsPresenter.stopObserver();
        verify(mVehicleSettingsModel, times(1)).stopObserving();
    }

    /**
     * Method to test resetToMainList.
     */
    @Test
    public void test_resetToMainList() {
        mVehicleSettingsPresenter.resetToMainList();
        verify(mVehicleSettingsModel, times(1)).resetToMain();
    }

    /**
     * @brief Method to test onViewChanged
     */
    @Test
    public void test_onViewChanged_listView() {
        int id[] = {0, 26, 12, 23, 24, 27};
        for (int i = 0; i < id.length; i++) {
            mVehicleSettingsPresenter.onViewChanged(id[i]);
        }
    }

    /**
     * Method to test onViewChanged
     */
    @Test
    public void test_onViewChanged_detailView() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.VEHICLE_DETAIL_LIST_VIEW);

    }

    /**
     * Method to test onViewChanged() method for balance fade.
     */
    @Test
    public void test_onViewChanged_balanceFade() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.BALANCE_FADE);

    }

    /**
     * Method to test onViewChanged() method for EQUALIZER.
     */
    @Test
    public void test_onViewChanged_equalizer() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.EQUALIZER);

    }

    /**
     * Method to test onViewChanged() method for SPEED_ADJUSTED_VOLUME.
     */
    @Test
    public void test_onViewChanged_speedAdjustVolume() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.SPEED_ADJUSTED_VOLUME);

    }

    /**
     * Method to test onViewChanged() method for SURROUND_SOUND.
     */
    @Test
    public void test_onViewChanged_surroundSound() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.SURROUND_SOUND);

    }

    /**
     * Method to test onViewChanged() method for LOUDNESS.
     */
    @Test
    public void test_onViewChanged_loudness() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.LOUDNESS);

    }

    /**
     * Method to test onViewChanged() method for AUX_VOLUME_OFFSET.
     */
    @Test
    public void test_onViewChanged_auxVolumeOffset() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.AUX_VOLUME_OFFSET);

    }

    /**
     * Method to test onViewChanged() method for AUTO_PLAY.
     */
    @Test
    public void test_onViewChanged_autoPlay() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.AUTO_PLAY);

    }

    /**
     * Method to test onViewChanged() method for AUTO_ON_RADIO.
     */
    @Test
    public void test_onViewChanged_autoOnRadio() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.AUTO_ON_RADIO);

    }

    /**
     * Method to test onViewChanged() method for RADIO_OFF_WITH_DOOR.
     */
    @Test
    public void test_onViewChanged_radioOffWithDoor() {
        mVehicleSettingsPresenter.onViewChanged(
                VehicleHmiConstants.SettingsViewId.RADIO_OFF_WITH_DOOR);

    }

    /**
     * Method to test onViewChanged
     */
    @Test
    public void test_onViewChanged_invalid() {
        mVehicleSettingsPresenter.onViewChanged(INVALID_SETTING_VIEW_ID);
        verify(mVehicleSettingsFragment, times(0))
                .updateSettingsDetailsView(0,true);
        verify(mVehicleSettingsFragment, times(0)).updateSettingsListView();
    }

    /**
     * Method to test onSystemSettingServiceConnected
     */
    @Test
    public void test_onVsmServiceConnected() {
        mVehicleSettingsPresenter.onSystemSettingServiceConnected();
        verify(mVehicleSettingsModel, times(1))
                .getActiveSettingsView(true);
    }

    /**
     * Method to test loadMyProfileSettingView.
     */
    @Test
    public void test_loadMyProfileSettingView() {
        mVehicleSettingsPresenter.loadMyProfileSettingView();

    }

    /**
     * Method to test loadNotificationSettingView.
     */
    @Test
    public void test_loadNotificationSettingView() {
        mVehicleSettingsPresenter.loadNotificationSettingView();

    }

    /**
     * Method to test updateSettingDisplayStatus.
     */
    @Test
    public void test_updateSettingDisplayStatus() {
        int status = 1;
        mVehicleSettingsPresenter.updateSettingDisplayStatus(status);
    }

    /**
     * Method to test stopInitializeSettings.
     */
    @Test
    public void test_stopInitializeSettings() {
        mVehicleSettingsPresenter.stopInitializeSettings(mContext);
    }

    /**
     * @brief Method to test updateToPreviousMode.
     */
    @Test
    public void test_updateToPreviousMode() {
        for (int i = 0; i < 4; i++) {
            when(mVehicleSettingsModel.getActiveSettingsView(VehicleHmiConstants
                    .CONSTANT_BOOLEAN_FALSE)).thenReturn(i);
            mVehicleSettingsPresenter.updateToPreviousMode();
        }
    }

}