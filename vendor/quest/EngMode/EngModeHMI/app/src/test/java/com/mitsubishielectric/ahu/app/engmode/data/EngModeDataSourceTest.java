/**
 * @file       EngModeDataSourceTest.java
 * @brief      This file contains test implementation of EngModeDataSource class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.data;

import android.content.Context;
import androidx.fragment.app.FragmentActivity;

import com.android.internal.app.LocalePicker;
import com.mitsubishielectric.ahu.hmi.SystemProperties;
import com.mitsubishielectric.ahu.app.engmode.common.components.EngModePropertyKindType;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.IEngModeModelNotify;
import com.mitsubishielectric.ahu.app.engmode.domain.model.ThemeManager;
import com.mitsubishielectric.ahu.app.engmode.presentation.presenter.EngModeMainPresenter;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.EngModeMainFragment;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_SETTINGS;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.initMocks;

/**
 * @brief Test for EngModeDataSource class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EngModeDataSource.class, VCString.class, VCByte.class,
        EngModeInterfaceManager.class, SystemProperties.class, LocalePicker.class, ThemeManager.class,
        VehicleCfgManager.class})
public class EngModeDataSourceTest {

    /**
     * variable to store mock object of EngModeDataSource.
     */
    EngModeDataSource mEngModeDataSource;

    /**
     * variable to store mock object of list of EngModeListItem.
     */
    @Mock
    List<EngModeListItem> mEngModeLists;

    /**
     * variable to store mock object of mEngModeModelNotify.
     */
    @Mock
    IEngModeModelNotify mEngModeModelNotify;

    /**
     * variable to store mock object of list of EngModeListItem.
     */
    @Mock
    List<EngModeListItem> mEngModeDetailsList;


    /**
     * variable to store mock object of EngModePropertyKindType.
     */
    @Mock
    EngModePropertyKindType mEngModePropertyKindType;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        initMocks(this);
        initialize();
        initDetailList();
    }

    private void initDetailList() {
        EngModeListItem ecuvoltage = new EngModeListItem(EngModeServiceInterfaceConstants
                .EngModeKindId.ECU_VOLTAGE_BYTE,
                EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS,
                "12.0", EngModeHmiConstants.Units.INVALID);
        mEngModeLists.add(ecuvoltage);

        EngModeListItem flashmemorystatus = new EngModeListItem(EngModeHmiConstants.EngModeMainList
                .SYSTEM_STATUS_FLASH_MEMORY_STATUS,
                EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS, "",
                EngModeHmiConstants.Units.INVALID);
        mEngModeLists.add(flashmemorystatus);
    }

    private void initialize() {
        EngModeListItem systemInformation =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                0, "", 0);
        mEngModeLists.add(systemInformation);
        EngModeListItem systemStatus =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS,
                0, "", 0);
        mEngModeLists.add(systemStatus);
        EngModeListItem systemSettings =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS,
                0, "", 0);
        mEngModeLists.add(systemSettings);
        EngModeListItem radioStatus =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                0, "", 0);
        mEngModeLists.add(radioStatus);
        EngModeListItem navigationGnssInformation =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION,
                0, "", 0);
        mEngModeLists.add(navigationGnssInformation);
        EngModeListItem usbInformation =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.USB_INFORMATION,
                0, "", 0);
        mEngModeLists.add(usbInformation);
        EngModeListItem btDevices =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.BT_DEVICES,
                0, "", 0);
        mEngModeLists.add(btDevices);
        EngModeListItem wifiAntennaStatus =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS,
                0, "", 0);
        mEngModeLists.add(wifiAntennaStatus);
        EngModeListItem wifiParameters =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                0, "", 0);
        mEngModeLists.add(wifiParameters);
        EngModeListItem microphoneStatus =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.MICROPHONE_STATUS,
                0, "", 0);
        mEngModeLists.add(microphoneStatus);
        EngModeListItem speakerStatus =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS,
                0, "", 0);
        mEngModeLists.add(speakerStatus);
        EngModeListItem projectionModeStatus =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS,
                0, "", 0);
        mEngModeLists.add(projectionModeStatus);
        EngModeListItem restoreUserData =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.RESTORE_USER_DATA,
                0, "", 0);
        mEngModeLists.add(restoreUserData);
        EngModeListItem storeUserData =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.DOWNLOAD_USER_DATA,
                0, "", 0);
        mEngModeLists.add(storeUserData);
        EngModeListItem supplierSpecific =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                0, "", 0);
        mEngModeLists.add(supplierSpecific);
        EngModeListItem cameraModeInfo =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.CAMERA_MODE,
                0, "", 0);
        mEngModeLists.add(cameraModeInfo);
        EngModeListItem settings =
        new EngModeListItem(EngModeHmiConstants.EngModeMainList.SETTINGS,
                0, "", 0);
        mEngModeLists.add(settings);
    }

    /**
     * Method to test the getInstance.
     */
    @Test
    public void test_getInstance() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));


        EngModeDataSource result = EngModeDataSource.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeMainList.
     */
    @Test
    public void test_getEngModeMainList() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        List<EngModeListItem> result = mEngModeDataSource.getEngModeMainList();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeMainList.
     */
    @Test
    public void test_getEngModeMainList_with_values() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        when(mEngModeLists.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeMainList();
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_null() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(0, null);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_mainsettings() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.MAIN_SETTINGS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_sysinfo() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SYSTEM_INFORMATION, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_sysstatus() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SYSTEM_STATUS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_syssettings() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SYSTEM_SETTINGS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_radio_status() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.RADIO_STATUS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_navigation() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.NAVIGATION_GNSS_INFORMATION, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_usb_info() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.USB_INFORMATION, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_wifi_antenna_status() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.WIFI_ANTENNA_STATUS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_wifi_parameters() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.WIFI_PARAMETERS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_bt_devices() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.BT_DEVICES, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_mic_status() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.MICROPHONE_STATUS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_speaker_status() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SPEAKER_STATUS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_projection_mode_status() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.PROJECTION_MODE_STATUS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_supplier_specific() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_system_info_appinfo() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SYSTEM_INFO_APPINFO, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_system_info_radio_part_info() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_system_status_flash_memory_status() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SYSTEM_STATUS_FLASH_MEMORY_STATUS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_flash_status_of_memory() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.FLASH_MEMORY_STATUS_FLASH_STATUS_OF_MEMORY, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_display_screentest() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SYSTEM_SETTINGS_DISPLAY_SCREENTEST, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_radio_status_am_tuner() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.RADIO_STATUS_AMTUNER, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_radio_status_fm_tuner() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.RADIO_STATUS_FMTUNER, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_supplier_specific_debugport() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        PowerMockito.suppress(MemberMatcher.method(EngModeInterfaceManager.class, "getStatus"));
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_DEBUGPORT, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_gps_info() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_INFORMATION, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_gps_antenna() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_ANTENNA, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_bt_devices_bt_phones() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.BT_DEVICES_BT_PHONES, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_bt_devices_streaming_audio_devices() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.BT_DEVICES_BT_STREAMING_AUDIO_DEVICES, context);
        Assert.assertNotNull(result);
    }


    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_bt_friendlyname_macAddress() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.BT_DEVICES_BT_FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_CONNECTED_DEVICES, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_bt_signal_strength() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);

        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.BT_DEVICES_RECEIVED_SIGNAL_STRENGTH_FOR_CONNECTED_DEVICES, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_usb_controller() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_USB_CONTROLLER, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_settings_vehicle_data() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SETTINGS_VEHICLE_DATA, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_engmode_settings() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SETTINGS_ENGMODE_SETTINGS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_engmode_themes() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_THEMES, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_engmode_language() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_settings()  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SETTINGS, context);
        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_MwTuner() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_MWTUNER, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getMwTuner");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test(expected = NullPointerException.class)
    public void test_getEngModeDetailList_SdarInfo() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VehicleCfgManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        PowerMockito.suppress(PowerMockito.field(EngModeDataSource.class, "mVehicleCfgManager"));
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getSdarInfo");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test(expected = NullPointerException.class)
    public void test_getEngModeDetailList_SdarTuner() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VehicleCfgManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        PowerMockito.suppress(PowerMockito.field(EngModeDataSource.class, "mVehicleCfgManager"));
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getSdarTuner");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test(expected = NullPointerException.class)
    public void test_getEngModeDetailList_dabTuner() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        PowerMockito.suppress(PowerMockito.field(EngModeDataSource.class, "mVehicleCfgManager"));
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getDabTuner");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test(expected = NullPointerException.class)
    public void test_getEngModeDetailList_sdarBitError() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        PowerMockito.suppress(PowerMockito.field(EngModeDataSource.class, "mVehicleCfgManager"));
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getSdarBitError");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test(expected = NullPointerException.class)
    public void test_getEngModeDetailList_dabBitError() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        PowerMockito.suppress(PowerMockito.field(EngModeDataSource.class, "mVehicleCfgManager"));
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.DAB_BIT_ERROR_RATE, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getDabBitError");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test()
    public void test_getEngModeDetailList_SwUpdateSettings() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SW_UPDATE_SETTINGS, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getSwUpdateSettings");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test()
    public void test_getEngModeDetailList_FotaSettings() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_FOTA_SETTINGS, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getFotaSettings");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test()
    public void test_getEngModeDetailList_FotaFixNwkPath() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_PATH, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getFotaFixNwkPath");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test(expected = NullPointerException.class)
    public void test_getEngModeDetailList_SdarCapability() throws Exception  {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(MemberMatcher.constructor(ThemeManager.class));
        mEngModeDataSource = new EngModeDataSource();
        EngModeDataSource spy = PowerMockito.spy(mEngModeDataSource);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        PowerMockito.suppress(PowerMockito.field(EngModeDataSource.class, "mVehicleCfgManager"));
        spy.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR, context);
        PowerMockito.verifyPrivate(spy, Mockito.times(1)).invoke("getSdarCapability");
    }

    /**
     * Method to test the getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList_system_settings_debug_port() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = Mockito.mock(EngModeDataSource.class);
        FragmentActivity context = new FragmentActivity();
        when(mEngModeDetailsList.isEmpty()).thenReturn(true);
        List<EngModeListItem> result = mEngModeDataSource.getEngModeDetailList(EngModeHmiConstants
                .EngModeMainList.SYSTEM_SETTINGS_DEBUG_PORT, context);

        Assert.assertNotNull(result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_italian() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.ITALIAN);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.ITALIAN, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_english() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();

        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.ENGLISH);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.ENGLISH, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_epsonal() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.ESPANOL);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.ESPANOL, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_francias() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.FRANCAIS);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.FRANCAIS, result);
    }
    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_portugues() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.PORTUGUES);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.PORTUGUES, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_polish() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.POLISH);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.POLISH, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_dutch() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.DUTCH);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.DUTCH, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_deutsch() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.DEUTSCH);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.DEUTSCH, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_brazilian() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.BRAZILIAN);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.BRAZILIAN, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_turkish() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.TURKISH);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.TURKISH, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_mexican() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.MEXICAN);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.MEXICAN, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_english_us() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.ENGLISH_US);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.ENGLISH_US, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_canadian() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.CANADIAN);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.CANADIAN, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_russian() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.RUSSIAN);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.RUSSIAN, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_chinese() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.CHINESE);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.CHINESE, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_japanese() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.JAPANESE);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.JAPANESE, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_korean() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.KOREAN);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.KOREAN, result);
    }

    /**
     * Method to test the getLanguageId.
     */
    @Test
    public void test_getLanguageId_arabic() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        int result = mEngModeDataSource.getLanguageId(EngModeHmiConstants.LocaleId.ARABIC);
        Assert.assertEquals(EngModeHmiConstants.LanguageId.ARABIC, result);
    }

    /**
     * Method to test the setEngModeStatus.
     */
    @Test
    public void test_setEngModeStatus() {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeStatus(0, "value");
    }

    /**
     * Method to test the setEngModeToggleStatus.
     */
    @Test
    public void test_setEngModeToggleStatus_true() {
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(EngModeInterfaceManager.class, "setStatus"));
        mEngModeDataSource = new EngModeDataSource();

        when(mEngModePropertyKindType.isEngModeToggleKind(EngModeServiceInterfaceConstants
                .EngModeKindId.SERIAL_LOG )).thenReturn(true);
        mEngModeDataSource.setEngModeToggleStatus(EngModeServiceInterfaceConstants
                .EngModeKindId.SERIAL_LOG, true);
    }

    /**
     * Method to test the setEngModeToggleStatus.
     */
    @Test
    public void test_setEngModeToggleStatus_false() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(EngModeInterfaceManager.class, "setStatus"));

        mEngModeDataSource = new EngModeDataSource();
        when(mEngModePropertyKindType.isEngModeToggleKind(EngModeServiceInterfaceConstants
                .EngModeKindId.SERIAL_LOG )).thenReturn(true);
        mEngModeDataSource.setEngModeToggleStatus(EngModeServiceInterfaceConstants
                .EngModeKindId.SERIAL_LOG, false);
    }

    /**
     * Method to test the setEngModeToggleStatus.
     */
    @Test
    public void test_setEngModeToggleStatus_false_engmodeTogglekind() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(EngModeInterfaceManager.class, "setStatus"));

        mEngModeDataSource = new EngModeDataSource();
        when(mEngModePropertyKindType.isEngModeToggleKind(123 )).thenReturn(false);
        mEngModeDataSource.setEngModeToggleStatus(EngModeServiceInterfaceConstants
                .EngModeKindId.SERIAL_LOG, false);

    }

    /**
     * Method to test the setEngModeToggleStatus.
     */
    @Test
    public void test_setEngModeToggleStatus_bt_property() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        when(mEngModePropertyKindType.isEngModeToggleKind(BT_DEVICES_BT_SETTINGS )).thenReturn(false);
        mEngModeDataSource.setEngModeToggleStatus(BT_DEVICES_BT_SETTINGS, false);
    }

    /**
     * Method to test the addPresenterListener.
     */
    @Test
    public void test_addPresenterListener() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.addPresenterListener(new EngModeMainPresenter(new EngModeMainFragment()));
    }

    /**
     * Method to test the setEngModeRadioGroupStatus.
     */
    @Test
    public void test_setEngModeRadioGroupStatus_built_in() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(SystemProperties.class, "set"));
        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeRadioGroupStatus(EngModeHmiConstants.EngModeMainList.USB_CONTROLLER_OPTIONS,
                EngModeHmiConstants.UsbDeviceController.BUILT_IN_UDC);
    }

    /**
     * Method to test the setEngModeRadioGroupStatus.
     */
    @Test
    public void test_setEngModeRadioGroupStatus_media() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(SystemProperties.class, "set"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeRadioGroupStatus(EngModeHmiConstants.EngModeMainList.USB_CONTROLLER_OPTIONS,
                EngModeHmiConstants.UsbDeviceController.MEDIAHUB_UDC);
    }

    /**
     * Method to test the setEngModeRadioGroupStatus.
     */
    @Test
    public void test_setEngModeRadioGroupStatus() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeRadioGroupStatus(0, 0);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_italian() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));
        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.ITALIAN);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_english() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.ENGLISH);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_espanol() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.ESPANOL);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.FRANCAIS);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_portugues() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.PORTUGUES);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_polish() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.POLISH);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_dutch() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.DUTCH);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_deutsch() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.DEUTSCH);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_brazilian() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.BRAZILIAN);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_turkish() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.TURKISH);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_mexican() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();

        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.MEXICAN);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_english_us() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.ENGLISH_US);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_canadian() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.CANADIAN);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_russian() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));
        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.RUSSIAN);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_chinese() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.CHINESE);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_japanese() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.JAPANESE);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_korean() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.KOREAN);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_arabic() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(EngModeHmiConstants.LanguageId.ARABIC);
    }

    /**
     * Method to test the setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus_default() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));

        mEngModeDataSource = new EngModeDataSource();
        mEngModeDataSource.setEngModeLanguageStatus(123);
    }

    /**
     * Method to test the setEngModeThemesStatus.
     */
    @Test
    public void test_getDebugPort() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCString.class));
        PowerMockito.suppress(MemberMatcher.constructor(VCByte.class));
        PowerMockito.suppress(PowerMockito.method(LocalePicker.class, "updateLocale"));
        PowerMockito.suppress(PowerMockito.method(EngModeInterfaceManager.class, "getStatus"));


        mEngModeDataSource = new EngModeDataSource();
        Whitebox.invokeMethod(mEngModeDataSource, "getDebugPort");
    }

    /**
     * Method to be called after a test case
     */
    @After
    public void validate() {
        validateMockitoUsage();
    }

}
