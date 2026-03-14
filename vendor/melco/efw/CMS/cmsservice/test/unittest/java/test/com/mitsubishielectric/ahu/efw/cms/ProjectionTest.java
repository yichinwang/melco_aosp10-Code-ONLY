package com.mitsubishielectric.ahu.efw.cms;

import static android.content.Context.USB_SERVICE;
import static android.content.Context.WIFI_SERVICE;
import static android.hardware.usb.UsbManager.EXTRA_DEVICE;

import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.CONNECTED_USB;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_BT_AUDIO_WITH_IPOD;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_BT_AUDIO_WITH_USB;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_BT_PHONE_AUDIO_WITH_IPOD;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_BT_PHONE_AUDIO_WITH_USB;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_BT_PHONE_WITH_IPOD;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_BT_PHONE_WITH_USB;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_CARLIFE;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_IPOD;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_MTP;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState.STARTED_WIFI5_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_A2DP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_HFP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_START_CARLIFE_FORCE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_START_WIFI_CARPLAY_FORCE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_STOP_WIFI_CARPLAY_FORCE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_START_WIFI_ANDROID_AUTO_AUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.InteractionServiceIdentificator.DEVICE_MIRROR_MANAGER;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_AUDIO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_PHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_MTP;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_USB_IPOD;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISPOSING;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorMode;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Binder;
import android.os.Handler;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsImpl;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.concurrent.Semaphore;

public class ProjectionTest extends BaseLogCompareTest {

    public static final int FIVE_SECONDS = 5;

    public void testTerminateIpod() {
        DeviceInformation di = getDeviceInformationManager().createDevice();
        di.setConnected(CONN_USB);
        di.setCapability(CAP_USB_IPOD);
        di.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);

        checkTerminateIpod(di, STARTED_IPOD, CONNECTED_USB);
        checkTerminateIpod(di, STARTED_BT_PHONE_WITH_IPOD, STARTED_BT_PHONE_WITH_USB);
        checkTerminateIpod(di, STARTED_BT_AUDIO_WITH_IPOD, STARTED_BT_AUDIO_WITH_USB);
        checkTerminateIpod(di, STARTED_BT_PHONE_AUDIO_WITH_IPOD, STARTED_BT_PHONE_AUDIO_WITH_USB);
    }

    public void testCarLifeConnectionAfterReplugUsb() {
        setMulithreadTest(true);
        clearConnectedUsbDevice(getContext());

        // configure wifi
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(WIFI_SERVICE);
        when(wifiManager.setWifiEnabled(anyBoolean())).thenReturn(true);
        when(wifiManager.getWifiApConfiguration()).then(i -> {
            WifiConfiguration result = new WifiConfiguration();
            result.apBand = WifiManager.WIFI_FREQUENCY_BAND_5GHZ;
            return result;
        });
        when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);

        // configure device
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        device.setExtraData(BT_ADDRESS, "00:11:22:CC:BB:AA");
        device.setCapability(CAP_MTP);
        device.setCapability(CAP_CARLIFE);
        device.setState(STARTED_MTP.name());
        device.setCapabilityState(CAP_MTP, 2);

        // mock DMM
        DeviceMirrorManager dmm = getDeviceMirrorManager();
        mockDmmConnect(service, dmm);

        LockableCmsCallback firstStart = requestProjection(device.getId(),
                EV_START_CARLIFE_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, firstStart.getResult(FIVE_SECONDS));
        assertEquals(ACTIVE, device.getCapabilityState(CAP_CARLIFE));
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_MTP));
        assertEquals(2, device.getCapabilities().size());
        assertEquals(STARTED_CARLIFE.name(), device.getState());

        LockableCmsCallback secondStart = requestProjection(device.getId(),
                EV_START_CARLIFE_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, secondStart.getResult(FIVE_SECONDS));
        assertEquals(ACTIVE, device.getCapabilityState(CAP_CARLIFE));
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_MTP));
        assertEquals(2, device.getCapabilities().size());
        assertEquals(STARTED_CARLIFE.name(), device.getState());
    }

    public void testStopStartedWirelessCpWithUsb() throws Exception {
        // CACDF-16910
        // When requested stop projection and there is no device on USB bus because of role switch
        // then device should become to state disconnected all.
        setMulithreadTest(true);
        clearConnectedUsbDevice(getContext());

        UsbDevice usbDevice = getUsbDeviceWithCustomSerialNumber(FAKE_USB_DEVICE_SERIAL_01);
        // configure wifi
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(WIFI_SERVICE);
        when(wifiManager.setWifiEnabled(anyBoolean())).thenReturn(true);
        when(wifiManager.getWifiApConfiguration()).then(i -> {
            WifiConfiguration result = new WifiConfiguration();
            result.apBand = WifiManager.WIFI_FREQUENCY_BAND_5GHZ;
            return result;
        });
        when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);

        // configure device
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setExtraData(USB_ID, usbDevice.getSerialNumber());
        device.setExtraData(USB_IDPRODUCT, "" + usbDevice.getProductId());
        device.setExtraData(USB_IDVENDOR, "" + usbDevice.getVendorId());
        device.setExtraData(BT_ADDRESS, "00:11:22:CC:BB:AA");
        device.setCapability(CAP_USB_IPOD);
        device.setCapability(CAP_WIFI_CARPLAY);

        // mock DMM
        DeviceMirrorManager dmm = getDeviceMirrorManager();
        mockDmmListenForWireless(service, dmm);
        mockDmmDisconnect(service, dmm);

        LockableCmsCallback startCb = requestProjection(device.getId(),
                EV_START_WIFI_CARPLAY_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, startCb.getResult(FIVE_SECONDS));
        assertEquals(ACTIVE, device.getCapabilityState(CAP_WIFI_CARPLAY));
        assertEquals(STARTED_WIFI5_CARPLAY.toString(), device.getState());

        Intent usbIntent = new Intent(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        usbIntent.putExtra(EXTRA_DEVICE, usbDevice);
        configureUsbManager(getContext());

        getCmsBroadcastReceiver().onReceive(getContext(), usbIntent);
        Thread.sleep(50);

        // Simulate role switch during stop CP

        when(dmm.disconnect(any(DeviceMirrorDevice.class)))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();

                    // Device is connected with USB so we imitate reset usb bus to host
                    DeviceMirrorDevice mirrorDevice = (DeviceMirrorDevice) args[0];
                    service.getDeviceMirrorListenerImpl().startingSwitchMode(mirrorDevice, 0);

                    clearConnectedUsbDevice(getContext());

                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            (DeviceMirrorDevice) args[0],
                            DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal(),
                            0);

                    configureUsbManager(getContext());
                    getCmsBroadcastReceiver().handle(getContext(), usbIntent);
                    service.getActionReceiver().onReceive(getContext(), usbIntent);
                    return true;
                });

        LockableCmsCallback stopCb = requestProjection(device.getId(), EV_STOP_WIFI_CARPLAY_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, stopCb.getResult(FIVE_SECONDS));
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_WIFI_CARPLAY));
        assertEquals(CONNECTED_USB.toString(), device.getState());
    }

    public void testCarLifeRevert() {
        DeviceInformation di = getDeviceInformationManager().createDevice();
        di.setConnected(CONN_USB);
        di.setCapability(CAP_CARLIFE);
        di.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        di.setState(CONNECTED_USB.toString());

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        doAnswer(i -> {
            IUsbManager usbManager = getContext().getLocalService(IUsbManager.class);
            doAnswer(inv -> Collections.emptyList()).when(usbManager).getDeviceList();

            DeviceMirrorDevice dmd = i.getArgument(0);
            getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                    DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                    0);
            return true;
        }).when(dmm).connect(any(), anyInt());

        MockCmsCallback cb = new MockCmsCallback();
        getService().requestProjection(di.getId(), EV_START_CARLIFE_FORCE, cb);


        assertEquals(Constants.FAILURE_STATUS, cb.getResult());
        assertFalse(di.getConnected().contains(CONN_USB));
    }

    public void testResetQueuedProjections() throws Exception {
        // CACDF-17146
        MockCmsImpl service = getService();

        setMulithreadTest(true);
        clearConnectedUsbDevice(getContext());

        // configure wifi
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(WIFI_SERVICE);
        when(wifiManager.setWifiEnabled(anyBoolean())).thenReturn(true);
        when(wifiManager.getWifiApConfiguration()).then(i -> {
            WifiConfiguration result = new WifiConfiguration();
            result.apBand = WifiManager.WIFI_FREQUENCY_BAND_5GHZ;
            return result;
        });
        when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);

        // configure device
        DeviceInformation device = service.createDevice();
        device.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        device.setExtraData(BT_ADDRESS, "00:11:22:CC:BB:AA");
        device.setCapability(CAP_USB_IPOD);
        device.setCapability(CAP_WIFI_CARPLAY);

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        when(dmm.listenForWirelessDevice(any(DeviceMirrorDevice.class),
                anyInt(),
                eq(DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA))).thenAnswer(i -> true);

        Semaphore requestProjectionLock = new Semaphore(1);
        requestProjectionLock.acquire(1);
        MockCmsCallback projectionCb = new MockCmsCallback() {
            @Override
            public void finish(int i) {
                requestProjectionLock.release(1);
            }
        };

        // start wireless AA
        new Thread(() -> service.requestProjection(device.getId(),
                EV_START_WIFI_CARPLAY_FORCE,
                projectionCb)).start();

        Thread.sleep(200);

        // queue USB_ATTACH
        configureUsbManager(getContext());
        MockCmsCallback usbAttach = new MockCmsCallback();
        service.requestAction(0, TransitionEvent.EV_CONNECT_USB, usbAttach);


        // queue second start CP
        MockCmsCallback secondProjection = new MockCmsCallback();
        new Thread(() -> service.requestProjection(device.getId(),
                EV_START_WIFI_CARPLAY_FORCE,
                secondProjection)).start();

        Thread.sleep(200);

        // re-registering DMM to drop queued action for starting projection
        service.registerService(DEVICE_MIRROR_MANAGER, mock(Binder.class));

        requestProjectionLock.acquire(1);

        Thread.sleep(200);

        assertEquals(Constants.FAILURE_STATUS, projectionCb.getResult());
        assertEquals(Constants.ACTION_REJECTED, secondProjection.getResult());
        assertEquals(Constants.SUCCESS_STATUS, usbAttach.getResult());
    }

    public void testRequestProjectionWithMergingDevices() throws Exception {
        // CACDF-17843
        setMulithreadTest(true);
        clearConnectedUsbDevice(getContext());

        // configure wifi
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(WIFI_SERVICE);
        when(wifiManager.setWifiEnabled(anyBoolean())).thenReturn(true);
        when(wifiManager.getWifiApConfiguration()).then(i -> {
            WifiConfiguration result = new WifiConfiguration();
            result.apBand = WifiManager.WIFI_FREQUENCY_BAND_5GHZ;
            return result;
        });
        when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);

        // configure devices
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation wifiDevice = service.createDevice();
        wifiDevice.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        wifiDevice.setExtraData(BT_ADDRESS, "00:11:22:CC:BB:AA");
        wifiDevice.setCapability(CAP_USB_IPOD);
        wifiDevice.setCapability(CAP_WIFI_CARPLAY);

        DeviceInformation usbDevice = service.createDevice();
        usbDevice.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        when(dmm.listenForWirelessDevice(any(DeviceMirrorDevice.class),
                anyInt(),
                eq(DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA)))
                .thenAnswer(i -> {
                    getService().mergeDevices(wifiDevice.getExtraData(BT_ADDRESS),
                            usbDevice.getId());
                    Thread.sleep(100);
                    DeviceMirrorDevice dmd = i.getArgument(0);
                    dmd.setDeviceId(usbDevice.getId());
                    getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                            DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal(),
                            0);
                    return true;
                });

        LockableCmsCallback startCb = requestProjection(wifiDevice.getId(),
                EV_START_WIFI_CARPLAY_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, startCb.getResult(FIVE_SECONDS));
        assertNull(getService().getDeviceInformation(wifiDevice.getId()));
        assertEquals(STARTED_WIFI5_CARPLAY.toString(), usbDevice.getState());
        assertEquals(ACTIVE, usbDevice.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testTerminateIpodAfterMergingWithWirelessCpDevice() throws Exception {
        // CACDF-23943
        MockCmsImpl service = getService();
        setMulithreadTest(true);
        clearConnectedUsbDevice(getContext());

        // configure wifi
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(WIFI_SERVICE);
        when(wifiManager.setWifiEnabled(anyBoolean())).thenReturn(true);
        when(wifiManager.getWifiApConfiguration()).then(i -> {
            WifiConfiguration result = new WifiConfiguration();
            result.apBand = WifiManager.WIFI_FREQUENCY_BAND_5GHZ;
            return result;
        });
        when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);

        // configure devices

        DeviceInformation wifiDevice = service.createDevice();
        wifiDevice.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        wifiDevice.setExtraData(BT_ADDRESS, "00:11:22:CC:BB:AA");
        wifiDevice.setCapability(CAP_USB_IPOD);
        wifiDevice.setCapability(CAP_WIFI_CARPLAY);

        DeviceInformation usbDevice = service.createDevice();
        usbDevice.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        usbDevice.setConnected(CONN_USB);
        usbDevice.setState(TransitionState.STARTED_IPOD.toString());
        usbDevice.setCapabilityState(CAP_USB_IPOD, ACTIVE);

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        when(dmm.listenForWirelessDevice(any(DeviceMirrorDevice.class),
                anyInt(),
                eq(DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA)))
                .thenAnswer(i -> {
                    service.mergeDevices(wifiDevice.getExtraData(BT_ADDRESS),
                            usbDevice.getId());
                    Thread.sleep(100);
                    DeviceMirrorDevice dmd = i.getArgument(0);
                    dmd.setDeviceId(usbDevice.getId());
                    service.getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                            DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal(),
                            0);
                    return true;
                });
        LockableCmsCallback startCb = requestProjection(wifiDevice.getId(),
                EV_START_WIFI_CARPLAY_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, startCb.getResult(FIVE_SECONDS));
        assertNull(service.getDeviceInformation(wifiDevice.getId()));
        assertEquals(STARTED_WIFI5_CARPLAY.toString(), usbDevice.getState());
        assertEquals(ACTIVE, usbDevice.getCapabilityState(CAP_WIFI_CARPLAY));
        assertEquals(ACTIVE, usbDevice.getCapabilityState(CAP_USB_IPOD));

        DeviceMirrorDevice dmd = new DeviceMirrorDevice();
        dmd.setDeviceId(usbDevice.getId());
        dmd.setConnMode(DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber());
        dmd.setLinkType(DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
        dmd.setCurrentMode(DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber());

        service.getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                1);

        assertEquals(STARTED_WIFI5_CARPLAY.toString(), usbDevice.getState());
        assertEquals(DISACTIVE, usbDevice.getCapabilityState(CAP_USB_IPOD));
        assertEquals(ACTIVE, usbDevice.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testRequestProjectionSwitchingBetweenWiredAndWireless() throws Exception {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();

        DeviceInformation wiredDevice = service.createDevice();
        wiredDevice.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        wiredDevice.setState(TransitionState.CONNECTED_USB.toString());
        wiredDevice.setCapability(CAP_ANDROIDAUTO);
        wiredDevice.setCapability(CAP_MTP);

        DeviceInformation wirelessDevice = service.createDevice();
        wirelessDevice.setExtraData(USB_ID, "WirelessSerialId");
        wirelessDevice.setExtraData(BT_ADDRESS, "00:00:00:11:00:22");
        wirelessDevice.setState(TransitionState.DISCONNECTED_ALL.toString());
        wirelessDevice.setCapability(CAP_WIFI_ANDROIDAUTO);

        DeviceMirrorManager dmm = getDeviceMirrorManager();

        when(((WifiManager) getContext().getSystemService(Context.WIFI_SERVICE)).setWifiEnabled(
                anyBoolean())).thenReturn(true);
        mockDmmConnect(service, dmm);

        mockDmmListenForWireless(service, dmm);
        mockDmmDisconnect(service, dmm);

        LockableCmsCallback startCb = requestProjection(wiredDevice.getId(),
                Constants.Events.EV_START_ANDROID_AUTO_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, startCb.getResult(FIVE_SECONDS));
        assertEquals(ACTIVE, wiredDevice.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(TransitionState.STARTED_ANDROID_AUTO.toString(), wiredDevice.getState());

        getService().unsetSwitchModeFlag(wiredDevice.getId());
        LockableCmsCallback stopCb = requestProjection(wiredDevice.getId(),
                Constants.Events.EV_STOP_ANDROID_AUTO_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, stopCb.getResult(FIVE_SECONDS));
        assertEquals(DISACTIVE, wiredDevice.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(CONNECTED_USB.toString(), wiredDevice.getState());
        assertEquals(DISACTIVE, wiredDevice.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(DISACTIVE, wiredDevice.getCapabilityState(CAP_MTP));

        LockableCmsCallback startCb2 = requestProjection(wirelessDevice.getId(),
                Constants.Events.EV_START_WIFI_ANDROID_AUTO_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, startCb2.getResult(FIVE_SECONDS));
        assertEquals(ACTIVE, wirelessDevice.getCapabilityState(CAP_WIFI_ANDROIDAUTO));
        assertEquals(TransitionState.STARTED_WIFI5_ANDROID_AUTO.toString(), wirelessDevice.getState());

        getService().unsetSwitchModeFlag(wiredDevice.getId());

        LockableCmsCallback startWiredCb = requestProjection(wiredDevice.getId(),
                Constants.Events.EV_START_ANDROID_AUTO_FORCE);

        assertEquals(Constants.SUCCESS_STATUS, startWiredCb.getResult(FIVE_SECONDS));
        assertEquals(ACTIVE, wiredDevice.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(TransitionState.STARTED_ANDROID_AUTO.toString(), wiredDevice.getState());
    }

    public void testDeferAction() throws Exception {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        device.setExtraData(BT_ADDRESS, "FF:11:AA:BB:22:CC");
        device.setState(TransitionState.STARTED_BT_PHONE_AUDIO_WITH_IPOD.toString());
        device.setCapabilityState(CAP_USB_IPOD, ACTIVE);
        device.setCapabilityState(CAP_BT_AUDIO, ACTIVE);
        device.setCapabilityState(CAP_BT_PHONE, ACTIVE);
        device.setConnected(CONN_HFP);
        device.setConnected(CONN_A2DP);

        device.setCapability(CAP_CARPLAY);
        device.setCapability(CAP_USB_IPOD);

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        mockDmmDisconnect(service, dmm);

        doAnswer(i -> {
            Object[] args = i.getArguments();
            service.getDeviceMirrorListenerImpl().onStatusChanged(
                    (DeviceMirrorDevice) args[0],
                    DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal(),
                    0);
            return true;
        }).when(dmm).connect(Mockito.any(), Mockito.anyInt());

        LockableCmsCallback startCb = requestProjection(device.getId(),
                Constants.Events.EV_START_CARPLAY_FORCE);

        assertEquals(Constants.FAILURE_STATUS, startCb.getResult(FIVE_SECONDS * 1000));
        assertEquals(STARTED_BT_PHONE_AUDIO_WITH_USB.toString(), device.getState());
    }

    public void testTermWifiAndroidAuto() {
        DeviceInformation device = getService().createDevice();
        device.setCapability(CAP_ANDROIDAUTO);
        device.setCapabilityState(CAP_WIFI_ANDROIDAUTO, ACTIVE);
        device.setState(TransitionState.STARTED_WIFI5_ANDROID_AUTO_WITH_USB.toString());
        device.setConnected(CONN_USB);

        DeviceMirrorDevice dmd = new DeviceMirrorDevice();
        dmd.setDeviceId(device.getId());
        dmd.setConnMode(
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
        dmd.setLinkType(DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS.ordinal());
        dmd.setCurrentMode(
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());

        getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                1);
        assertEquals(CONNECTED_USB.toString(), device.getState());
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_WIFI_ANDROIDAUTO));
    }

    public void testTermAndroidAuto() {
        DeviceInformation device = getService().createDevice();
        device.setCapability(CAP_ANDROIDAUTO);
        device.setCapabilityState(CAP_ANDROIDAUTO, ACTIVE);
        device.setState(TransitionState.STARTED_ANDROID_AUTO.toString());
        device.setConnected(CONN_USB);

        DeviceMirrorDevice dmd = new DeviceMirrorDevice();
        dmd.setDeviceId(device.getId());
        dmd.setConnMode(
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
        dmd.setLinkType(DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
        dmd.setCurrentMode(
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());

        getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                1);
        assertEquals(CONNECTED_USB.toString(), device.getState());
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_ANDROIDAUTO));
    }

    public void testTermCarplay() {
        DeviceInformation device = getService().createDevice();
        device.setCapability(CAP_CARPLAY);
        device.setCapabilityState(CAP_CARPLAY, ACTIVE);
        device.setState(TransitionState.STARTED_CARPLAY.toString());
        device.setConnected(CONN_USB);

        DeviceMirrorDevice dmd = new DeviceMirrorDevice();
        dmd.setDeviceId(device.getId());
        dmd.setConnMode(DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());
        dmd.setLinkType(DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
        dmd.setCurrentMode(
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());

        getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                1);
        assertEquals(CONNECTED_USB.toString(), device.getState());
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_CARPLAY));
    }

    public void testTermWifiCarplay() {
        DeviceInformation device = getService().createDevice();
        device.setCapability(CAP_WIFI_CARPLAY);
        device.setCapabilityState(CAP_WIFI_CARPLAY, ACTIVE);
        device.setConnected(CONN_USB);
        device.setState(TransitionState.STARTED_WIFI5_CARPLAY_WITH_USB.toString());

        DeviceMirrorDevice dmd = new DeviceMirrorDevice();
        dmd.setDeviceId(device.getId());
        dmd.setConnMode(DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());
        dmd.setLinkType(DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS.ordinal());
        dmd.setCurrentMode(
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());

        getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                1);
        assertEquals(CONNECTED_USB.toString(), device.getState());
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testTermIpod() {
        DeviceInformation device = getService().createDevice();
        device.setCapability(CAP_WIFI_CARPLAY);
        device.setCapabilityState(CAP_WIFI_CARPLAY, ACTIVE);
        device.setCapability(CAP_USB_IPOD);
        device.setCapabilityState(CAP_USB_IPOD, ACTIVE);
        device.setState(STARTED_WIFI5_CARPLAY.toString());
        device.unsetConnected(CONN_USB);

        DeviceMirrorDevice dmd = new DeviceMirrorDevice();
        dmd.setDeviceId(device.getId());
        dmd.setConnMode(DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber());
        dmd.setLinkType(DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
        dmd.setCurrentMode(
                DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber());

        getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal(),
                0);

        assertEquals(STARTED_WIFI5_CARPLAY.toString(), device.getState());
        assertEquals(ACTIVE, device.getCapabilityState(CAP_WIFI_CARPLAY));
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_USB_IPOD));
    }

    public void testCarlife() {
        DeviceInformation device = getService().createDevice();
        device.setCapability(CAP_CARLIFE);
        device.setCapabilityState(CAP_CARLIFE, ACTIVE);
        device.setState(TransitionState.STARTED_CARLIFE.toString());
        device.setConnected(CONN_USB);

        DeviceMirrorDevice dmd = new DeviceMirrorDevice();
        dmd.setDeviceId(device.getId());
        dmd.setConnMode(DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber());
        dmd.setLinkType(DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
        dmd.setCurrentMode(DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber());

        getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                1);
        assertEquals(CONNECTED_USB.toString(), device.getState());
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_CARLIFE));
    }

    public void testProjectionAndroidAutoWithDisposingCapability() throws InterruptedException {
        MockCmsImpl service = getService();

        DeviceInformation device = getService().createDevice();
        device.setCapability(CAP_WIFI_ANDROIDAUTO);
        device.setCapabilityState(CAP_WIFI_ANDROIDAUTO, DISPOSING);
        device.setState(TransitionState.DISCONNECTED_ALL.toString());

        Semaphore requestProjectionLock = new Semaphore(1);
        requestProjectionLock.acquire(1);
        MockCmsCallback projectionCb = new MockCmsCallback() {
            @Override
            public void finish(int i) {
                requestProjectionLock.release(1);
            }
        };

        new Thread(() -> service.requestProjection(device.getId(),
                EV_START_WIFI_ANDROID_AUTO_AUTO,
                projectionCb)).start();

        requestProjectionLock.acquire(1);
        assertEquals(Constants.REJECT_PROJECTION_DUE_TO_CAP_IN_DISPOSING_STATE,
                projectionCb.getResult());
    }

    private void checkTerminateIpod(DeviceInformation di,
                                    TransitionState startedBtPhoneAudioWithIpod,
                                    TransitionState startedBtPhoneAudioWithUsb) {
        DeviceMirrorDevice dmd = new DeviceMirrorDevice();
        dmd.setDeviceId(di.getId());
        dmd.setConnMode(DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber());
        dmd.setLinkType(DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal());
        dmd.setCurrentMode(DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber());

        di.setCapabilityState(CAP_USB_IPOD, ACTIVE);
        di.setState(startedBtPhoneAudioWithIpod.toString());

        getService().getDeviceMirrorListenerImpl().onStatusChanged(dmd,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                0);
        assertEquals(startedBtPhoneAudioWithUsb.toString(), di.getState());
    }

    @Override
    protected Handler createHandler() {
        Handler spy = spy(new Handler());
        doAnswer(pd -> {
            new Thread(() -> {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                ((Runnable) pd.getArgument(0)).run();
            }).start();
            return null;
        }).when(spy).postDelayed(any(), anyLong());
        return spy;
    }

    private void mockDmmListenForWireless(ConnectionManagementServiceImpl service,
            DeviceMirrorManager dmm) {
        doAnswer(i -> {
            Object[] args = i.getArguments();
            service.getDeviceMirrorListenerImpl().onStatusChanged(
                    (DeviceMirrorDevice) args[0],
                    DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal(),
                    0);
            return true;
        }).when(dmm).listenForWirelessDevice(any(DeviceMirrorDevice.class),
                anyInt(),
                eq(DeviceMirrorConst.HU_REQUEST_CONNECT_WIRELESSAA));
    }

    private void mockDmmDisconnect(ConnectionManagementServiceImpl service,
            DeviceMirrorManager dmm) {
        doAnswer(i -> {
            Object[] args = i.getArguments();
            service.getDeviceMirrorListenerImpl().onStatusChanged(
                    (DeviceMirrorDevice) args[0],
                    DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal(),
                    0);
            return true;
        }).when(dmm).disconnect(any());
    }

    private void clearConnectedUsbDevice(Context context) {
        final UsbManager usbManager = mock(UsbManager.class);
        when(context.getSystemService(USB_SERVICE)).then(invocation -> usbManager);
        when(usbManager.getDeviceList()).then(invocation -> new HashMap<>());
    }

    private void mockDmmConnect(ConnectionManagementServiceImpl service, DeviceMirrorManager dmm) {
        doAnswer(i -> {
            Object[] args = i.getArguments();
            service.getDeviceMirrorListenerImpl().onStatusChanged(
                    (DeviceMirrorDevice) args[0],
                    DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal(),
                    0);
            return true;
        }).when(dmm).connect(Mockito.any(), anyInt());
    }

    private LockableCmsCallback requestProjection(int deviceId, int event) {
        LockableCmsCallback reqProjResult = new LockableCmsCallback();
        new Thread(() -> getService().requestProjection(deviceId,
                event,
                reqProjResult)).start();
        return reqProjResult;
    }
}
