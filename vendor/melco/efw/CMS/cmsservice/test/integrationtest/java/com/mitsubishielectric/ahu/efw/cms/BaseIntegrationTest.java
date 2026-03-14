/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_TIMEOUT_KEY;

import static org.mockito.Mockito.mock;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.res.AssetManager;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiManager;
import android.os.IBinder;
import android.os.ServiceManager;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BtAdapterWrapper;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsdClientMock;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockIDeviceManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockStatePriorityTableProvider;
import com.mitsubishielectric.ahu.efw.cms.representation.android.AssetManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.android.BluetoothAdapterRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.android.BluetoothManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.android.UsbManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.android.WifiManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.AoapRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.CarlifeRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.CarplayRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.NcmDeviceRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.OtgModeRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.PortPowerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.PortStateRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.ExtSrvManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VehicleConfigManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VpsManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTableProvider;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MHDescriptorReader;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import junit.framework.TestCase;

import java.io.IOException;

public abstract class BaseIntegrationTest extends TestCase {
    private static final int NO_TIMEOUT = 0;
    private final CmsContextIntegration mCmsContext = new CmsContextIntegration();

    // android mocks
    private final UsbManagerRepr mUsbManagerRepr = new UsbManagerRepr(mCmsContext::getReceivers);
    private final UsbManager mUsbManager = mUsbManagerRepr.initMock();

    private final WifiManagerRepr mWifiManagerRepr = new WifiManagerRepr(mCmsContext);
    private final WifiManager mWifiManager = mWifiManagerRepr.initMock();

    private final AssetManagerRepr mAssetManagerRepr = new AssetManagerRepr();
    private final AssetManager mAssetManager = mAssetManagerRepr.initMock();

    private final BluetoothManagerRepr mBluetoothManagerRepr = new BluetoothManagerRepr(
            mCmsContext);

    private final IDeviceManagerService mIDeviceManagerService = new MockIDeviceManager();
    private final BluetoothManager mBluetoothManager = mBluetoothManagerRepr.initMock();

    private final BluetoothAdapterRepr mBluetoothAdapterRepr = new BluetoothAdapterRepr(
            mCmsContext);
    private final BluetoothAdapter mBluetoothAdapter = mBluetoothAdapterRepr.initMock();
    private final BtAdapterWrapper mBtAdapterWrapper = new BtAdapterWrapper(
            () -> mBluetoothAdapter);

    // melco mocks
    private final ExtSrvManagerRepr mExtSrvManagerRepr = new ExtSrvManagerRepr();
    private final ExtSrvManager mExtSrvManager = mExtSrvManagerRepr.initMock();

    private final VpsManagerRepr mVpsManagerReps = new VpsManagerRepr();
    private final VehiclePowerServiceManager mVpsManager = mVpsManagerReps.initMock();

    private final VehicleConfigManagerRepr mVcsManagerRepr = new VehicleConfigManagerRepr();
    private final VehicleConfigManager mVcsManager = mVcsManagerRepr.initMock();

    private final CmsdClientMock mCmdsClient = new CmsdClientMock();

    // hardware/system mocks
    private final HardwareRepr mHardwareRepr = new HardwareRepr();
    private final OtgModeRepr mOtgModeRepr = new OtgModeRepr(mCmdsClient, mHardwareRepr);
    private final PortPowerRepr mPowerRepr = new PortPowerRepr(mHardwareRepr);
    private final NcmDeviceRepr mNcmDeviceRepr = new NcmDeviceRepr();
    private final PortStateRepr mPortStateRepr = new PortStateRepr();
    private final AoapRepr mAoapRepr = new AoapRepr(mHardwareRepr);
    private final CarplayRepr mCarplayRepr = new CarplayRepr(mHardwareRepr, mNcmDeviceRepr,
            mPortStateRepr);
    private final CarlifeRepr mCarlifeRepr = new CarlifeRepr(mHardwareRepr, mNcmDeviceRepr,
            mPortStateRepr);

    @Override
    protected void setUp() {
        mCmsContext.setSystemService(Context.WIFI_SERVICE, mWifiManager);
        mCmsContext.setSystemService(Context.USB_SERVICE, mUsbManager);
        mCmsContext.setSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER,
                mBtAdapterWrapper);

        mCmsContext.setExtSrvManager(mExtSrvManager);
        mCmsContext.setVpsManger(mVpsManager);
        mCmsContext.setVehicleConfigManager(mVcsManager);
        mCmsContext.setAssetManager(mAssetManager);

        mAssetManagerRepr.setResources(MHDescriptorReader.FILE_NAME,
                BaseLogCompareTest::getMediaHubDescriptorsStream);
        try {
            MockStatePriorityTableProvider provider =
                    new MockStatePriorityTableProvider(mCmsContext,
                            "state-priority-table/state-priority-table.csv");
            mAssetManagerRepr.setResources(StatePriorityTableProvider.STATE_PRIORITY_TABLE_NAME,
                    provider::getTableStream);
        } catch (IOException e) {
            throw new IllegalStateException("State priority table is not initialized");
        }

        mExtSrvManagerRepr.addService(Const.FIREWALL_SERVICE, mock(IBinder.class));

        mHardwareRepr.subscribe(mUsbManagerRepr.getUsbListener());
        String sysfs;
        try {
            sysfs = mHardwareRepr.getSysfsUsbDevices().getCanonicalPath();
        } catch (IOException e) {
            throw new IllegalStateException("Hardware is not initialized");
        }

        mCmsContext.initComponents(mCmdsClient);

        mCmsContext.getProperties().setProperty(UsbManagerImpl.LINUX_USB_DEVICE_PATH, sysfs);
        mCmsContext.subscribeSystemProperties(mOtgModeRepr);
        mCmsContext.subscribeSystemProperties(mPowerRepr);

        mCmdsClient.addMockListener(mAoapRepr);
        mCmdsClient.addMockListener(mCarplayRepr);
        mCmdsClient.addMockListener(mCarlifeRepr);

        mOtgModeRepr.setReattachOnSwitch(true);
        mOtgModeRepr.setupAptiveSwitch(true);

        ServiceManager.addService(BluetoothAdapter.BLUETOOTH_MANAGER_SERVICE, mBluetoothManager);

        mCmsContext
                .getSharedPreferences()
                .edit()
                .putInt(WLAN_DRIVER_TIMEOUT_KEY, NO_TIMEOUT)
                .apply();
    }

    public CmsdClientMock getCmsdClientMock() {
        return mCmdsClient;
    }

    public CmsContextIntegration getCmsContext() {
        return mCmsContext;
    }

    public ExtSrvManagerRepr getExtSrvManager() {
        return mExtSrvManagerRepr;
    }

    public VpsManagerRepr getVpsManager() {
        return mVpsManagerReps;
    }

    public VehicleConfigManagerRepr getVcsManager() {
        return mVcsManagerRepr;
    }

    public WifiManagerRepr getWifiManagerRepr() {
        return mWifiManagerRepr;
    }

    public HardwareRepr getHardware() {
        return mHardwareRepr;
    }

    public OtgModeRepr getOtgModeRepr() {
        return mOtgModeRepr;
    }

    public AoapRepr getAoapModeRepr() {
        return mAoapRepr;
    }

    public CarplayRepr getCarplayModeRepr() {
        return mCarplayRepr;
    }

    public CarlifeRepr getCarlifeModeRepr() {
        return mCarlifeRepr;
    }

    public NcmDeviceRepr getNcmDeviceRepr() {
        return mNcmDeviceRepr;
    }

    public PortStateRepr getPortStateRepr() {
        return mPortStateRepr;
    }

    public PortPowerRepr getPowerRepr() {
        return mPowerRepr;
    }

    public BluetoothManagerRepr getBluetoothManagerRepr() {
        return mBluetoothManagerRepr;
    }

    public BluetoothAdapterRepr getBluetoothAdapterRepr() {
        return mBluetoothAdapterRepr;
    }

    public IDeviceManagerService getIDeviceManagerService() {
        return mIDeviceManagerService;
    }

    @Override
    protected void tearDown() throws Exception {
        getNcmDeviceRepr().cancel();
        getPortStateRepr().cancel();
    }
}
