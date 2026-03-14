/**
 * @file      DeviceServiceEventListenerTest.java
 * @brief     Test class for DeviceServiceEventListener class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.IBinder;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerCallbacks;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.HashMap;

import static org.mockito.Mockito.*;
/*
 *@brief   This class is for JUNIT testcases of  DeviceServiceEventListener.
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({BidiFormatter.class, PhoneUtilities.class})
@RunWith(RobolectricTestRunner.class)
public class DeviceServiceEventListenerTest {

    @InjectMocks
    DeviceServiceEventListener mDeviceServiceEventListener;

    @Mock
    DeviceServiceEventHandler mDeviceServiceEventHandler;
    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Variable used for storing device id.
     */
    private String mPackageName = PhoneHmiConstants.VEHICLE_PACKAGE;

    /**
     * Stores the paired device name.
     */
    private String mPairedDeviceName="Android Phone";
    /**
     * @brief method used to set all object
     */

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mDeviceServiceEventHandler = mock(DeviceServiceEventHandler.class);
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("45788");
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
        PowerMockito.mockStatic(PhoneUtilities.class);
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap=new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
    }

    /**
     * @brief Test function used to test BluetoothConnectivityStatus
     */
    @Test
    public void test_bluetoothConnectivityStatus() throws Exception {
        mDeviceServiceEventListener.bluetoothConnectivityStatus(0, 0);
    }

    /**
     * @brief Test function used to test PairingStatus
     */
    @Test
    public void test_pairingStatus() throws Exception {
        mDeviceData =new DeviceData();
        mDeviceData.setDeviceId("45788");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap=new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);
        mDeviceServiceEventListener.pairingStatus(0, mDeviceData);
    }

    /**
     * @brief Test function used to test NotifyAudioStateChanged
     */
    @Test
    public void test_notifyAudioStateChanged() throws Exception {
        mDeviceServiceEventListener.notifyAudioStateChanged(mDeviceId, 0);
    }

    /**
     * @brief Test function used to  test NotifyDeviceDetailsChange
     */
    @Test
    public void test_notifyDeviceDetailsChange() throws Exception {
        mDeviceServiceEventListener.notifyDeviceDetailsChange(mDeviceData);
    }

    /**
     * @brief Test function used to test NotifyPairedDeviceListChanged
     */
    @Test
    public void test_notifyPairedDeviceListChanged() throws Exception {
        mDeviceServiceEventListener.notifyPairedDeviceListChanged();
    }

    /**
     * @brief Test function used to test NotifyActivePhoneChanged
     */
    @Test
    public void test_notifyActivePhoneChanged() throws Exception {
        mDeviceServiceEventListener.notifyActivePhoneChanged(mDeviceId);
    }

    /**
     * @brief Test function used to test NotifyActivePhoneChanged when device id is null
     */
    @Test
    public void test_notifyActivePhoneChangedNull() throws Exception {
        mDeviceServiceEventListener.notifyActivePhoneChanged(null);
    }

    /**
     * @brief Test function used to test NotifyFavoriteDeviceListChanged
     */
    @Test
    public void test_notifyFavoriteDeviceListChanged() throws Exception {
        mDeviceServiceEventListener.notifyFavoriteDeviceListChanged(Arrays.<String>asList("String"));
    }

    /**
     * @brief Test function used to test NotifySortedDeviceListChanged
     */
    @Test
    public void test_notifySortedDeviceListChanged() throws Exception {
        mDeviceServiceEventListener.notifySortedDeviceListChanged(Arrays.<String>asList("String"));
    }

    /**
     * @brief Test function used to test PairRequest
     */
    @Test
    public void test_pairRequest() throws Exception {
        mDeviceServiceEventListener.pairRequest(0,mDeviceData);
    }

    /**
     * @brief Test function used to  test NotifyDeviceDataStatusChanged
     */
    @Test
    public void test_notifyDeviceDataStatusChanged() throws Exception {
        mDeviceServiceEventListener.notifyDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test function used to test NotifySupportedProfilesChanged
     */
    @Test
    public void test_notifySupportedProfilesChanged() throws Exception {
        mDeviceServiceEventListener.notifySupportedProfilesChanged(mDeviceData);
    }

    /**
     * @brief Test function used to test NotifySupportedProfilesChanged when device data is null
     */
    @Test
    public void test_notifySupportedProfilesChangedNull() throws Exception {
        mDeviceServiceEventListener.notifySupportedProfilesChanged(null);
    }

    /**
     * @brief Test function used to test NotifyBluetoothDeviceFound
     */
    @Test
    public void test_notifyBluetoothDeviceFound() throws Exception {
        mDeviceServiceEventListener.notifyBluetoothDeviceFound(Arrays.<DeviceData>asList(mDeviceData));
    }

    /**
     * @brief Test function used to test NotifyDownloadStateChanged
     */
    @Test
    public void test_notifyDownloadStateChanged() throws Exception {
        mDeviceServiceEventListener.notifyDownloadStateChanged(mDeviceId, 0xF2);
    }

    /**
     * @brief Test function used to test notifyCarLifeConnectingScreenShowing
     */
    @Test
    public void test_notifyCarLifeConnectingScreenShowing() throws Exception {
        mDeviceServiceEventListener.notifyCarLifeConnectingScreenShowing(true);
    }

    /**
     * @brief Test function used to test notifyActiveCallInProgress
     */
    @Test
    public void test_notifyActiveCallInProgress() throws Exception {
        mDeviceServiceEventListener.notifyActiveCallInProgress();
    }

    /**
     * @brief Test function used to test NotifyBtDeviceCapabilitiesChanged
     */
    @Test
    public void test_notifyBtDeviceCapabilitiesChanged() throws Exception {
        mDeviceServiceEventListener.notifyBtDeviceCapabilitiesChanged(mDeviceId);
    }

    /**
     * @brief Test function used to test NotifyBtDeviceCapabilitiesChanged when device id is null
     */
    @Test
    public void test_notifyBtDeviceCapabilitiesChangedNull() throws Exception {
        mDeviceServiceEventListener.notifyBtDeviceCapabilitiesChanged(null);
    }

    /**
     * @brief Test function used to test NotifyAddDeviceButtonStateChanged
     */
    @Test
    public void test_notifyAddDeviceButtonStateChanged() throws Exception {
        mDeviceServiceEventListener.notifyAddDeviceButtonStateChanged(true);
    }

    /**
     * @brief Test function used to test NotifyUsbDeviceAttached
     */
    @Test
    public void test_notifyUsbDeviceAttached() throws Exception {
        mDeviceServiceEventListener.notifyUsbDeviceAttached(mDeviceData);
    }

    /**
     * @brief Test function used to test NotifyUsbDeviceAttached when device data is null
     */
    @Test
    public void test_notifyUsbDeviceAttachedNull() throws Exception {
        mDeviceServiceEventListener.notifyUsbDeviceAttached(null);
    }

    /**
     * @brief Test function used to test NotifyUsbDeviceDetached
     */
    @Test
    public void test_notifyUsbDeviceDetached() throws Exception {
        mDeviceServiceEventListener.notifyUsbDeviceDetached(mDeviceData);
    }

    /**
     * @brief Test function used to test NotifyUsbDeviceDetached when device data is null
     */
    @Test
    public void test_notifyUsbDeviceDetachedNull() throws Exception {
        mDeviceServiceEventListener.notifyUsbDeviceDetached(null);
    }

    /**
     * @brief Test function used to test AsInterface
     */
    @Test
    public void test_asInterface() throws Exception {
        IDeviceManagerCallbacks result = DeviceServiceEventListener.asInterface(null);

    }

    /**
     * @brief Test function used to test AsBinder
     */
    @Test
    public void test_asBinder() throws Exception {
        IBinder result = mDeviceServiceEventListener.asBinder();

    }

    /**
     * @brief Test function used to test OnTransact
     */
    @Test
    public void test_onTransact() throws Exception {
        boolean result = mDeviceServiceEventListener.onTransact(0, null, null, 0);

    }

    /**
     * @brief Test function used to test notifyDeviceDeletion
     */
    @Test
    public void test_notifyDeviceDeletion() throws Exception {
        mDeviceServiceEventListener.notifyDeviceDeletion(mDeviceId, true,mDeviceData );
    }
    /**
     * @brief Test function used to test notifyDeviceDeletion when device id is null
     */
    @Test
    public void test_notifyDeviceDeletionNull() throws Exception {
        mDeviceServiceEventListener.notifyDeviceDeletion(null, true, null);
    }

    /**
     * @brief Test function used to test notifyDeviceDeletion when device data is null
     */
    @Test
    public void test_notifyDeviceDeletionDevicedataNull() throws Exception {
        mDeviceServiceEventListener.notifyDeviceDeletion(mDeviceId, true, null );
    }
    /**
     * @brief Test function used to test notifyBluetoothDiscoveryFinished
     */
    @Test
    public void test_notifyBluetoothDiscoveryFinished() throws Exception {
        mDeviceServiceEventListener.notifyBluetoothDiscoveryFinished(Arrays.<DeviceData>asList(mDeviceData) );
    }

    /**
     * @brief Test function used to test notifyOnAppStopStatus
     */
    @Test
    public void test_notifyOnAppStopStatus() throws Exception {
        mDeviceServiceEventListener.notifyOnAppStopStatus(true );
    }

    /**
     * @brief Test function used to test notifyDevicePhoneNumber
     */
    @Test
    public void test_notifyDevicePhoneNumber() throws Exception {
        mDeviceServiceEventListener.notifyDevicePhoneNumber(mDeviceId, "phonenumber" );
    }

    /**
     * @brief Test function used to test notifyDownloadPhoneBookSize
     */
    @Test
    public void test_notifyDownloadPhoneBookSize() throws Exception {
        mDeviceServiceEventListener.notifyDownloadPhoneBookSize(mDeviceId, "SIM/telecom/pb.vcf",4 );
    }

    /**
     * @brief Test function used to test notifySiriStatusChange
     */
    @Test
    public void test_notifySiriStatusChange() throws Exception {
        mDeviceServiceEventListener.notifySiriStatusChange(true);
    }

    /**
     * @brief Test function used to test notifyProjectionScreenShowing
     */
    @Test
    public void test_notifyProjectionScreenShowing() throws Exception {
        mDeviceServiceEventListener.notifyProjectionScreenShowing(true);
    }

    /**
     * @brief Test function used to test notifyBondBondedToHmi
     */
    @Test
    public void test_notifyBondBondedToHmi() throws Exception {
        mDeviceServiceEventListener.notifyBondBondedToHmi(mDeviceId);
    }

    /**
     * @brief Test function used to test notifyProjectionScreenShowing
     */
    @Test
    public void test_notifyPackageNameOnTopActivityChange() throws Exception {
        mDeviceServiceEventListener.notifyPackageNameOnTopActivityChange(mPackageName);
    }

    /**
     * @brief Test function used to notify HU name
     */
    @Test
    public void test_notifyHeadUnitName() throws Exception {
        mDeviceServiceEventListener.notifyHeadUnitName("Uconnect-123456");
    }

    /**
     * @brief Test function used to notify HU name when HU name is null
     */
    @Test
    public void test_notifyHeadUnitNameNull() throws Exception {
        mDeviceServiceEventListener.notifyHeadUnitName(null);
    }

    /**
     * @brief Test function used to set highlight to Menubar icon
     */
    @Test
    public void test_notifyMenuBarHighlight() throws Exception {
        mDeviceServiceEventListener.notifyMenuBarHighlight("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function used to set Global DND status upon per device dnd changes
     */
    @Test
    public void test_notifyGlobalDndUponPerDeviceChange() throws Exception {
        mDeviceServiceEventListener.notifyGlobalDndUponPerDeviceChange();
    }
}

