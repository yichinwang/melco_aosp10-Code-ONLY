/**
 * @file EngModeDetailPresenterTest.java
 * @brief This file contains test implementation of EngModeDetailPresenter class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.presentation.presenter;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.AlertDialog;
import android.os.RemoteException;
import android.widget.RadioButton;

import androidx.fragment.app.FragmentActivity;

import com.android.internal.app.LocalePicker;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeDetailModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.EngModeDetailsFragment;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.IEngModeDetailView;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Test for EngModeDetailPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EngModeDetailPresenter.class, EngModeDataSource.class, EngModeDetailModel.class,
        EngModeInterfaceManager.class, LocalePicker.class, ENetPath.class})
public class EngModeDetailPresenterTest {

    /**
     * Variable to hold invalid EngMode view id.
     */
    private static final int INVALID_ENGMODE_VIEW_ID = -1;

    /**
     * Variable to hold value for VehicleSpeedLockout.
     */
    private static final String mVehicleSpeedLockout = "true";

    /**
     * variable to store mock object of EngModeDetailPresenter.
     */
    EngModeDetailPresenter mEngModeDetailPresenter;

    /**
     * variable to store mock object of EngModeDetailModel.
     */
    @Mock
    EngModeDetailModel mEngModeDetailModel;

    /**
     * variable to store mock object of FragmentActivity.
     */
    @Mock
    FragmentActivity fragmentActivity;

    /**
     * variable to store mock object of EngModeDetailsFragment.
     */
    @Mock
    EngModeDetailsFragment mEngModeDetailsFragment;

    /**
     * variable to store mock object of mEngModeDetailsHistory.
     */
    ArrayList<Integer> mEngModeDetailsHistory = new ArrayList<>();

    /**
     * variable to store mock object of IEngModeDetailView.
     */
    @Mock
    IEngModeDetailView mEngModeDetailView;

    /**
     * variable to store mock object of DialogBuilder.
     */
    @Mock
    AlertDialog.Builder mDialogBuilder;

    /**
     * Variable to hold EngMode details list for log information property value
     */
    private List<EngModeListItem> mEngModeListItem;

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(EngModeDetailModel.class);
        whenNew(EngModeDetailModel.class).withNoArguments().thenReturn(mEngModeDetailModel);
        mEngModeListItem = new ArrayList<>();
        initializeEngModeList();
        mEngModeDetailPresenter = new EngModeDetailPresenter(mEngModeDetailView);
        Whitebox.setInternalState(mEngModeDetailPresenter, "mEngModeDetailModel", mEngModeDetailModel);
        Whitebox.setInternalState(mEngModeDetailPresenter, "mEngModeDetailListItems", mEngModeListItem);

    }

    /**
     * Method to initialize mEngModeListItems.
     */
    public void initializeEngModeList() {

        EngModeListItem engModeListItem;

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_FLASH_LOADER_VERSION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                "", -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_APPINFO,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                "", -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants.EngModeKindId.ECU_VOLTAGE_BYTE,
                EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_TEN_STEP,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.THEMES_OPTION_LIST,
                EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS_DEBUG_PORT,
                EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_SPEED_LOCKOUT,
                EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS, mVehicleSpeedLockout,
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_AMTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_MWTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_FMTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER,
                EngModeHmiConstants.EngModeMainList.RADIO_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_ANTENNA,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_INFORMATION,
                EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.USB_INFORMATION_CE_DEVICE_ID,
                EngModeHmiConstants.EngModeMainList.USB_INFORMATION, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.USB_INFORMATION_DEVICE_STATUS,
                EngModeHmiConstants.EngModeMainList.USB_INFORMATION, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_PHONES,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_STREAMING_AUDIO_DEVICES,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_FRIENDLY_NAME,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_MAC_ADDRESS,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_CONNECTED_DEVICES,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES_RECEIVED_SIGNAL_STRENGTH_FOR_CONNECTED_DEVICES,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_SETTINGS,
                EngModeHmiConstants.EngModeMainList.BT_DEVICES, "",
                -1);
        mEngModeListItem.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.WIFI_CONNECTION_STATUS,
                EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .WIFI_ANTENNA_STATUS_SIGNAL_STRENGTH,
                EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .WIFI_PARAMETERS_WIFI_SSID,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .WIFI_PARAMETERS_IP_CONFIG,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .WIFI_PARAMETERS_WIFI_MAC_ADDRESS,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .WIFI_PARAMETERS_NETWORK_PASSWORD,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .WIFI_PARAMETERS_NUMBER_OF_CONNECTED_DEVICES,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS, "",
                -1);
        mEngModeListItem.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .WIFI_PARAMETERS_BYTE_COUNT,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS, "",
                -1);
        mEngModeListItem.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .WIFI_PARAMETERS_RSSI_OF_EACH_CONNECTED_DEVICE,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS, "",
                -1);
        mEngModeListItem.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .WIFI_PARAMETERS_WIFI_MODE,
                EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.MIC_1_STATUS_BYTE,
                EngModeHmiConstants.EngModeMainList.MICROPHONE_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.MIC_2_STATUS_BYTE,
                EngModeHmiConstants.EngModeMainList.MICROPHONE_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.FL_SPEAKER_STATUS,
                EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.FR_SPEAKER_STATUS,
                EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);
        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.RL_SPEAKER_STATUS,
                EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS, "",
                -1);

        engModeListItem = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.RR_SPEAKER_STATUS,
                EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.PROJECTION_MODE_STATUS_SW_VERSION,
                EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.PROJECTION_MODE_STATUS_STATUS,
                EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_DEBUGPORT,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_USB_CONTROLLER,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_THEMES,
                EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC, "",
                -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SETTINGS_VEHICLE_DATA,
                EngModeHmiConstants.EngModeMainList.SETTINGS,
                "--", -1);
        mEngModeListItem.add(engModeListItem);

        engModeListItem = new EngModeListItem(EngModeHmiConstants
                .EngModeMainList.SETTINGS_ENGMODE_SETTINGS,
                EngModeHmiConstants.EngModeMainList.SETTINGS,
                "--", -1);
        mEngModeListItem.add(engModeListItem);
    }

    /**
     * Method to test loadEngModeDetailList for sw information.
     */
    @Test
    public void test_loadEngModeDetailList_swInformation_case() {

        when(mEngModeDetailModel.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                mEngModeDetailsFragment.getActivity())).thenReturn(mEngModeListItem);
        when(mEngModeDetailModel.getActiveEngModeDetailId()).thenReturn(EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION);

        mEngModeDetailPresenter.loadEngModeDetailList(mEngModeDetailsFragment.getActivity());

        verify(mEngModeDetailModel, times(1)).
                getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION, mEngModeDetailsFragment.getActivity());
        verify(mEngModeDetailView, times(1)).
                updateEngModeDetailList(mEngModeDetailModel
                        .getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                                mEngModeDetailsFragment.getActivity()));
    }

    /**
     * Method to test startObserver.
     */
    @Test
    public void test_startObserver() {

        mEngModeDetailPresenter.startObserver();
        verify(mEngModeDetailModel, times(1)).startObserving();
    }

    /**
     * Method to test stopObserver.
     */
    @Test
    public void test_stopObserver() {
        mEngModeDetailPresenter.stopObserver();
        verify(mEngModeDetailModel, times(1)).stopObserving();
    }

    /**
     * Method to test onEngModePropertyChanged.
     */
    @Test
    public void test_onEngModePropertyChanged_system_info() {

        when(mEngModeDetailModel.getActiveViewId()).thenReturn(EngModeHmiConstants.EngModeViewId
                .ENG_MODE_DETAIL_LIST_VIEW);
        mEngModeDetailPresenter.onEngModePropertyChanged(mEngModeDetailModel.
                getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION, mEngModeDetailsFragment.getActivity()));
        verify(mEngModeDetailView, times(1)).
                updateChangedEngModeDetails(mEngModeDetailModel.getEngModeDetailList(
                        EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION, mEngModeDetailsFragment.getActivity()));
    }

    /**
     * Method to test onEngModePropertyChanged.
     */
    @Test
    public void test_onEngModePropertyChanged_system_status() {


        when(mEngModeDetailModel.getActiveViewId()).thenReturn(EngModeHmiConstants.EngModeViewId
                .ENG_MODE_DETAIL_LIST_VIEW);
        mEngModeDetailPresenter.onEngModePropertyChanged(mEngModeDetailModel.
                getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS, mEngModeDetailsFragment.getActivity()));
        verify(mEngModeDetailView, times(1)).
                updateChangedEngModeDetails(mEngModeDetailModel.getEngModeDetailList(
                        EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS, mEngModeDetailsFragment.getActivity()));
    }

    /**
     * Method to test onEngModePropertyChanged.
     */
    @Test
    public void test_onEngModePropertyChanged_system_settings() {

        when(mEngModeDetailModel.getActiveViewId()).thenReturn(EngModeHmiConstants.EngModeViewId
                .ENG_MODE_DETAIL_LIST_VIEW);
        mEngModeDetailPresenter.onEngModePropertyChanged(mEngModeDetailModel.
                getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS, mEngModeDetailsFragment.getActivity()));
        verify(mEngModeDetailView, times(1)).
                updateChangedEngModeDetails(mEngModeDetailModel.getEngModeDetailList(
                        EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS, mEngModeDetailsFragment.getActivity()));
    }

    /**
     * Method to test onEngModePropertyChanged.
     */
    @Test
    public void test_onEngModePropertyChanged_null() {
        mEngModeDetailPresenter.onEngModePropertyChanged(null);
        verify(mEngModeDetailView, times(0)).
                updateChangedEngModeDetails(mEngModeDetailModel.getEngModeDetailList(-1,
                        mEngModeDetailsFragment.getActivity()));
    }

    /**
     * Method to test loadEngModeListView.
     */
    @Test
    public void test_loadEngModeListView() throws NoSuchFieldException, IllegalAccessException {
        EngModeListItem engModeListItem;
        engModeListItem = new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION,
                EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION, "",
                -1);
        mEngModeListItem.add(EngModeHmiConstants
                .ZERO_INDEX, engModeListItem);
        Whitebox.setInternalState(mEngModeDetailPresenter, "mEngModeDetailListItems", mEngModeListItem);
        mEngModeDetailPresenter.loadEngModeListView(1);
        mEngModeDetailPresenter.loadEngModeListView(0);

    }

    /**
     * Method to test loadEngModeListView.
     */
    @Test
    public void test_loadEngModeListView_invalid() {
        mEngModeDetailPresenter.loadEngModeListView(0);
    }

    /**
     * Method to test setEngModeToggleStatus toggle button click.
     */
    @Test
    public void test_onToggleButtonClicked_true() {
        int position = 0;
        Boolean ischecked = true;
        mEngModeDetailPresenter.onToggleButtonClicked(position, ischecked);
        verify(mEngModeDetailModel, times(1))
                .setEngModeToggleStatus(mEngModeListItem.get(position).getPropertyId()
                        , ischecked);
    }

    /**
     * Method to test setEngModeToggleStatus toggle button click.
     */
    @Test
    public void test_onToggleButtonClicked_false() {
        int position = 0;
        Boolean ischecked = false;
        mEngModeDetailPresenter.onToggleButtonClicked(position, ischecked);
        verify(mEngModeDetailModel, times(1))
                .setEngModeToggleStatus(mEngModeListItem.get(position).getPropertyId(), ischecked);
    }

    /**
     * Method to test loadEngModeDetailSubList.
     */
    @Test
    public void test_loadEngModeDetailSubList() {
        int position = 0;
        int selectedId = mEngModeListItem.get(position).getPropertyId();
        when(mEngModeDetailModel.getEngModeDetailList(selectedId, null)).thenReturn(mEngModeListItem);
        mEngModeDetailPresenter.loadEngModeDetailSubList(position);
    }

    /**
     * Method to test loadEngModeDetailSubList.
     */
    @Test
    public void test_loadEngModeDetailSubList_display_screen() {
        int position = 5;
        mEngModeDetailPresenter.loadEngModeDetailSubList(position);
        verify(mEngModeDetailView, times(1)).showScreen(EngModeHmiConstants
                .EngModeMainList.DISPLAY_SCREENTEST_TEN_STEP);
    }

    /**
     * Method to test loadEngModeDetailSubList.
     */
    @Test
    public void test_loadEngModeDetailSubList_null() {
        int position = 0;

        mEngModeDetailPresenter.loadEngModeDetailSubList(position);
    }

    /**
     * Method to test loadEngModeDetailSubList.
     */
    @Test
    public void test_loadEngModeDetailSubList_else() {
        int position = 0;
        mEngModeListItem = null;
        Whitebox.setInternalState(mEngModeDetailPresenter, "mEngModeDetailListItems", mEngModeListItem);

        mEngModeDetailPresenter.loadEngModeDetailSubList(position);
    }

    /**
     * Method to test loadPreviousLevel.
     */
    @Test
    public void test_loadPreviousLevel_showScreen() {
        mEngModeDetailsHistory.add(1);
        mEngModeDetailsHistory.add(1);
        Whitebox.setInternalState(mEngModeDetailPresenter, "mEngModeDetailsHistory", mEngModeDetailsHistory);
        mEngModeDetailPresenter.loadPreviousLevel();
    }


    /**
     * Method to test clearEngModeDetailsHistory.
     */
    @Test
    public void test_clearEngModeDetailsHistory() {
        mEngModeDetailPresenter.clearEngModeDetailsHistory();
    }

    /**
     * Method to test onRadioButtonChanged.
     */
    @Test
    public void test_onRadioButtonChanged() throws Exception {
        ArrayList<RadioButton> arrayList = new ArrayList<>();
        arrayList.add(null);
        mEngModeDetailPresenter.onRadioButtonChanged(0, arrayList);
    }

    @Test
    public void test_onRadioButtonChanged_try() throws Exception {
        // mEngModeDetailPresenter.onRadioButtonChanged(0,new ArrayList<>());
        Whitebox.setInternalState(mEngModeDetailPresenter, "mEngModeDetailModel", mEngModeDetailModel);
        mEngModeDetailPresenter.onRadioButtonChanged(0, new ArrayList<>());
    }

    @Test
    public void test_onRadioButtonChanged_catch() throws Exception {
        // mEngModeDetailPresenter.onRadioButtonChanged(0,new ArrayList<>());
        Whitebox.setInternalState(mEngModeDetailPresenter, "mEngModeDetailModel", mEngModeDetailModel);
        Mockito.doThrow(RemoteException.class).when(mEngModeDetailModel).setEngModeRadioGroupData(17, 0);
        mEngModeDetailPresenter.onRadioButtonChanged(0, new ArrayList<>());
    }

    /**
     * Method to test sendCountToProgress.
     */
    @Test
    public void test_sendCountToProgress() throws Exception {
        mEngModeDetailPresenter.sendCountToProgress(1);
    }

    /**
     * Method to test updateProgress.
     */
    @Test
    public void test_updateProgress() throws Exception {
        mEngModeDetailPresenter.updateProgress();
    }

    @Test
    public void test_notifyBaselineResetComplete() throws Exception {
        //Whitebox.invokeMethod(mEngModeDetailPresenter,"showToast",boolean.class,String.class);
        mEngModeDetailPresenter.notifyBaselineResetComplete(true);
    }

    @Test
    public void test_notifyResetIvsm() {
        mEngModeDetailPresenter.notifyResetIvsm(true);
    }

    @Test
    public void test_onExternalInputKeyObserved() {
        mEngModeDetailPresenter.onExternalInputKeyObserved(1);
    }

    /**
     * Method to test onEngModeViewChangedForSubListSelection for general detali list with checked status.
     */
    @Test
    public void test_onEngModeViewChangedForSubListSelection() throws Exception {
        mEngModeDetailPresenter.onEngModeViewChangedForSubListSelection(0);
    }

    /**
     * Method to test onEngModeViewChangedForSubListSelection for general detali list with not checked status.
     */
    @Test
    public void test_onEngModeViewChangedForSubListSelection_false() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));

        mEngModeDetailPresenter.onEngModeViewChangedForSubListSelection(9);
    }

    /**
     * Method to test onEngModeViewChangedForSubListSelection for themes.
     */
    @Test
    public void test_onEngModeViewChangedForSubListSelection_themes() throws Exception {

        mEngModeDetailPresenter.onEngModeViewChangedForSubListSelection(6);
        verify(mEngModeDetailModel, times(1))
                .setEngModeThemesStatus(EngModeHmiConstants.EngModeMainList.THEMES_OPTION_LIST, 6);
        verify(mEngModeDetailView, times(1)).updateChangedEngModeDetails(mEngModeListItem);
    }

    /**
     * Method to test onEngModeViewChangedForSubListSelection for language.
     */
    @Test
    public void test_onEngModeViewChangedForSubListSelection_language() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));

        mEngModeDetailPresenter.onEngModeViewChangedForSubListSelection(2);
    }

    /**
     * Method to test downloadOrRestoreData.
     */
    @Test
    public void test_downloadOrRestoreData() throws Exception {

        int propertyId = mEngModeListItem.get(0).getPropertyId();
        String propertyValue = mEngModeListItem.get(0).getPropertyValue();
        when(mEngModeDetailModel.isUsbAvailable()).thenReturn(true);
        mEngModeDetailPresenter.downloadOrRestoreData(0);
        verify(mEngModeDetailView, times(1)).showProgressBar();
        verify(mEngModeDetailModel, times(1))
                .downloadOrRestoreDataToUsb(propertyId, propertyValue);
    }

    /**
     * Method to test downloadOrRestoreData.
     */
    @Test
    public void test_downloadOrRestoreData_false() throws Exception {


        when(mEngModeDetailModel.isUsbAvailable()).thenReturn(false);
        mEngModeDetailPresenter.downloadOrRestoreData(0);
        verify(mEngModeDetailView, times(1)).displayToast("No USB Device connected");
    }

    /**
     * Method to test displayToast.
     */
    @Test
    public void test_displayToast() throws Exception {
        String displaymessage = "displaymessage";
        mEngModeDetailPresenter.displayToast(displaymessage);
    }

    /**
     * Method to test test DismissDialog.
     */
    @Test
    public void test_dismissDialog() throws Exception {
        mEngModeDetailPresenter = new EngModeDetailPresenter(mEngModeDetailView);
        mEngModeDetailPresenter.dismissDialog();
        verify(mEngModeDetailView, times(1)).dismissProgressBar();
    }

    /**
     * Method to test showToast.
     */
    @Test
    public void test_showToast() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailPresenter, "showToast", true, "null");
    }

    /**
     * Method to test checkForFotaSettingNetworkPath.
     */
    @Test
    public void test_checkForFotaSettingNetworkPath() throws Exception {
        EngModeListItem item = new EngModeListItem(0, 0, "null", 0);
        int[] propertyIds = new int[]{
                EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_NONE,
                EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_TBM,
                EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_WIFI,
        };
        for (int id : propertyIds) {
            item.setPropertyId(id);
            Whitebox.invokeMethod(mEngModeDetailPresenter, "checkForFotaSettingNetworkPath", item);
        }
    }

    /**
     * Method to test showDialogAlert.
     */
    @Test
    public void test_showDialogAlert() throws Exception {
        Whitebox.setInternalState(mEngModeDetailPresenter, "mContext", fragmentActivity);
        whenNew(AlertDialog.Builder.class).withArguments(fragmentActivity).thenReturn(mDialogBuilder);
        mEngModeDetailPresenter.showDialogAlert(1, "null");
    }
}