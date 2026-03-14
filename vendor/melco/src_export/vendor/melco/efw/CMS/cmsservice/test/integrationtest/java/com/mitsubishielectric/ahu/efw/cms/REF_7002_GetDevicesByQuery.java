/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_SYSFS_ENT;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_AUDIO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_PHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.BluetoothDevice;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultBluetoothDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;

public class REF_7002_GetDevicesByQuery extends BaseOnAppStartIntegrationTest {

    private final String BT_ADDR_KEY = "BT_ADDR";
    private ConnectionManagementServiceImpl mCmsBinder;
    private IConnectionManagementServiceListener mListener;
    private HardwareRepr mHardwareRepr;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mListener = Mockito.mock(IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(mListener);
        mHardwareRepr = getHardware();
    }

    public void testGetDevicesByQueryWithNoDevices() {
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
    }

    public void testGetDevicesByQueryUSBDeviceById() throws IOException, RemoteException {
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mHardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());

        DeviceInformation deviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery().fromId(1)).get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());
    }

    public void testGetDevicesByQueryBtDeviceById() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        DeviceInformation btDeviceByQuery = mCmsBinder
                .getDevicesByQuery(new DeviceQuery().fromId(1)).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));
    }

    public void testGetDevicesByQueryBtDeviceByBtMac() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        DeviceInformation btDeviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery().eqBTMac(bluetoothDevice.getAddress())).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));
    }

    public void testGetDevicesByQueryUSBDeviceByExtraData() throws IOException, RemoteException {
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mHardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());

        DeviceInformation deviceByQuery = mCmsBinder
                .getDevicesByQuery(new DeviceQuery()
                        .matchExtra(USB_ID, usbDevice.getSerial())
                        .matchExtra(USB_SYSFS_ENT, usbDevice.getConnection().getBusPortPath()))
                .get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());
    }

    public void testGetDevicesByQueryBtDeviceByExtraData() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        DeviceInformation btDeviceByQuery = mCmsBinder
                .getDevicesByQuery(new DeviceQuery()
                        .matchExtra(BT_ADDR_KEY, bluetoothDevice.getAddress())).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));
    }

    public void testGetDevicesByQueryUSBDeviceByConnectionStatus()
            throws IOException, RemoteException {
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mHardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());

        DeviceInformation deviceByQuery = mCmsBinder
                .getDevicesByQuery(new DeviceQuery().isConnected(CONN_USB)).get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());
    }

    public void testGetDevicesByQueryBtDeviceByConnectionStatus() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        DeviceInformation btDeviceByQuery = mCmsBinder
                .getDevicesByQuery(new DeviceQuery().isNotConnected("")).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));
    }

    public void testGetDevicesByQueryUSBDeviceByCapability()
            throws IOException, RemoteException {
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mHardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());

        mCmsBinder.setCapability(1, CAP_CARPLAY);
        DeviceInformation deviceByQuery = mCmsBinder
                .getDevicesByQuery(new DeviceQuery().hasCapability(CAP_CARPLAY)).get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());
    }

    public void testGetDevicesByQueryBtDeviceByCapability() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        mCmsBinder.setCapability(1, CAP_BT_PHONE);
        DeviceInformation btDeviceByQuery = mCmsBinder
                .getDevicesByQuery(new DeviceQuery().hasCapability(CAP_BT_PHONE)).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));
    }

    public void testGetDevicesByQueryUSBDeviceByCapabilityState()
            throws IOException, RemoteException {
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mHardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());

        mCmsBinder.setCapability(1, CAP_CARPLAY);
        mCmsBinder.setCapabilityState(1, CAP_CARPLAY, ACTIVE);
        DeviceInformation deviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery().actCapability(CAP_CARPLAY)).get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());

        mCmsBinder.setCapabilityState(1, CAP_CARPLAY, DISACTIVE);
        assertTrue(mCmsBinder.getDevicesByQuery(
                new DeviceQuery().actCapability(CAP_CARPLAY)).isEmpty());
    }

    public void testGetDevicesByQueryBtDeviceByCapabilityState() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        mCmsBinder.setCapability(1, CAP_BT_PHONE);
        mCmsBinder.setCapabilityState(1, CAP_BT_PHONE, ACTIVE);
        DeviceInformation btDeviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery().hasCapability(CAP_BT_PHONE)).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));

        mCmsBinder.setCapabilityState(1, CAP_BT_PHONE, DISACTIVE);
        assertTrue(mCmsBinder.getDevicesByQuery(
                new DeviceQuery().actCapability(CAP_BT_PHONE)).isEmpty());
    }

    public void testGetDevicesByQueryUSBDeviceByLogicalAnd()
            throws IOException, RemoteException {
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mHardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());

        mCmsBinder.setCapability(1, CAP_CARPLAY);
        DeviceInformation deviceByQuery = mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isConnected(CONN_USB)
                .and(d -> d.hasCapability(CAP_CARPLAY))).get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());

        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isConnected(CONN_USB)
                .and(d -> d.hasCapability(CAP_ANDROIDAUTO))).isEmpty());
    }

    public void testGetDevicesByQueryBtDeviceByLogicalAnd() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        mCmsBinder.setCapability(1, CAP_BT_PHONE);
        DeviceInformation btDeviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery().eqBTMac(bluetoothDevice.getAddress()).and(
                        d -> d.hasCapability(CAP_BT_PHONE))).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));

        assertTrue(mCmsBinder.getDevicesByQuery(
                new DeviceQuery().eqBTMac(bluetoothDevice.getAddress()).and(
                        d -> d.nothaveCapability(CAP_BT_PHONE))).isEmpty());
    }

    public void testGetDevicesByQueryUSBDeviceByLogicalAOr()
            throws IOException, RemoteException {
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mHardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());

        mCmsBinder.setCapability(1, CAP_CARPLAY);
        DeviceInformation deviceByQuery = mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isConnected(CONN_USB)
                .or(d -> d.hasCapability(CAP_CARPLAY))).get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());

        assertFalse(mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isNotConnected(CONN_USB)
                .or(d -> d.hasCapability(CAP_CARPLAY))).isEmpty());

        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isNotConnected(CONN_USB)
                .or(d -> d.hasCapability(CAP_ANDROIDAUTO))).isEmpty());
    }

    public void testGetDevicesByQueryBtDeviceByLogicalOr() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        mCmsBinder.setCapability(1, CAP_BT_PHONE);
        DeviceInformation btDeviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery().eqBTMac(bluetoothDevice.getAddress()).or(
                        d -> d.hasCapability(CAP_BT_PHONE))).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));

        assertFalse(mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .eqBTMac(bluetoothDevice.getAddress())
                .or(d -> d.hasCapability(CAP_WIFI_CARPLAY))).isEmpty());

        assertTrue(mCmsBinder.getDevicesByQuery(
                new DeviceQuery().eqBTMac("").and(
                        d -> d.nothaveCapability(CAP_WIFI_CARPLAY))).isEmpty());
    }

    public void testGetDevicesByQueryUSBDeviceByLogicalAXor()
            throws IOException, RemoteException {
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mHardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());

        mCmsBinder.setCapability(1, CAP_CARPLAY);
        DeviceInformation deviceByQuery = mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isConnected(CONN_USB)
                .xor(d -> d.hasCapability(CAP_WIFI_ANDROIDAUTO))).get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());

        deviceByQuery = mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isNotConnected(CONN_USB)
                .or(d -> d.hasCapability(CAP_CARPLAY))).get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());

        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isConnected(CONN_USB)
                .xor(d -> d.hasCapability(CAP_CARPLAY))).isEmpty());
    }

    public void testGetDevicesByQueryBtDeviceByLogicalXor() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        mCmsBinder.setCapability(1, CAP_BT_PHONE);
        DeviceInformation btDeviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery()
                        .eqBTMac(bluetoothDevice.getAddress())
                        .xor(d -> d.hasCapability(CAP_WIFI_CARPLAY))).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));

        btDeviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery()
                        .eqBTMac("")
                        .xor(d -> d.hasCapability(CAP_BT_PHONE))).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));

        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .eqBTMac(bluetoothDevice.getAddress())
                .xor(d -> d.hasCapability(CAP_BT_PHONE))).isEmpty());
    }

    public void testGetDevicesByQueryUSBDeviceByLogicalExclude()
            throws IOException, RemoteException {
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        UsbDeviceProto usbDeviceIPhone = DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE.getDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mHardwareRepr.attachUsbDevice(usbDevice);
        mHardwareRepr.attachUsbDevice(usbDeviceIPhone);
        Mockito.verify(mListener, Mockito.timeout(100).times(2)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());

        mCmsBinder.setCapability(1, CAP_ANDROIDAUTO);
        mCmsBinder.setCapability(2, CAP_CARPLAY);
        DeviceInformation deviceByQuery = mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isConnected(CONN_USB)
                .exclude(d -> d.hasCapability(CAP_ANDROIDAUTO))).get(0);
        assertEquals(usbDeviceIPhone.getSerial(), deviceByQuery.getName());

        deviceByQuery = mCmsBinder.getDevicesByQuery(new DeviceQuery()
                .isConnected(CONN_USB)
                .exclude(d -> d.hasCapability(CAP_CARPLAY))).get(0);
        assertEquals(usbDevice.getSerial(), deviceByQuery.getName());
    }

    public void testGetDevicesByQueryBtDeviceByLogicalExclude() {
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        BluetoothDevice bluetoothDevice2 =
                DefaultBluetoothDevices.TEST_DEVICE_1.getBluetoothDevice();
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        mCmsBinder.addBtDevice(bluetoothDevice2.getName(), bluetoothDevice2.getAddress());
        assertEquals(2, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        mCmsBinder.setCapability(1, CAP_BT_PHONE);
        mCmsBinder.setCapability(2, CAP_BT_AUDIO);
        DeviceInformation btDeviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery()
                        .eqBTMac(bluetoothDevice.getAddress())
                        .exclude(d -> d.hasCapability(CAP_BT_AUDIO))).get(0);
        assertEquals(bluetoothDevice.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice.getAddress(), btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));

        btDeviceByQuery = mCmsBinder.getDevicesByQuery(
                new DeviceQuery()
                        .eqBTMac(bluetoothDevice2.getAddress())
                        .exclude(d -> d.hasCapability(CAP_BT_PHONE))).get(0);
        assertEquals(bluetoothDevice2.getName(), btDeviceByQuery.getName());
        assertEquals(bluetoothDevice2.getAddress(),
                btDeviceByQuery.getExtraData().get(BT_ADDR_KEY));
    }
}
