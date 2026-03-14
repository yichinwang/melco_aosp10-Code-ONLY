/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.InteractionServiceIdentificator.DEVICE_MANAGER;

import static org.mockito.Mockito.clearInvocations;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockIDeviceManager;
import com.mitsubishielectric.ahu.efw.cms.representation.models.BluetoothDevice;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultBluetoothDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

public class REF_6988_BtPairingRequestNotifyTest extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private IConnectionManagementServiceListener mListener;

    private final String BT_PAIRING_PASS = "1111";

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mListener = Mockito.mock(IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(mListener);

        MockIDeviceManager deviceManagerMock = (MockIDeviceManager) getIDeviceManagerService();
        mCmsBinder.registerService(DEVICE_MANAGER, deviceManagerMock);
    }

    public void testBtDevicePairRequestNotification() throws RemoteException {
        BluetoothDevice btDev = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(getBluetoothAdapterRepr().bondDevice(btDev.getAddress()));

        clearInvocations(mListener);
        mCmsBinder.acceptBluetoothPairingRequest(btDev.getAddress());
        mCmsBinder.notifyBluetoothPairingRequest(btDev.getAddress(), BT_PAIRING_PASS);

        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyAboutSuccessfulBluetoothPairingRequest(btDev.getAddress());

        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyBluetoothPairingRequest(btDev.getAddress(), BT_PAIRING_PASS);
    }

    public void testMultiDevicesPairRequestNotification() throws RemoteException {
        BluetoothDevice btDev = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(getBluetoothAdapterRepr().bondDevice(btDev.getAddress()));
        BluetoothDevice btDev1 = DefaultBluetoothDevices.TEST_DEVICE_1.getBluetoothDevice();
        assertTrue(getBluetoothAdapterRepr().bondDevice(btDev1.getAddress()));

        clearInvocations(mListener);
        mCmsBinder.acceptBluetoothPairingRequest(btDev.getAddress());
        mCmsBinder.notifyBluetoothPairingRequest(btDev.getAddress(), BT_PAIRING_PASS);

        mCmsBinder.acceptBluetoothPairingRequest(btDev1.getAddress());
        mCmsBinder.notifyBluetoothPairingRequest(btDev1.getAddress(), BT_PAIRING_PASS);

        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyAboutSuccessfulBluetoothPairingRequest(btDev.getAddress());
        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyBluetoothPairingRequest(btDev.getAddress(), BT_PAIRING_PASS);

        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyAboutSuccessfulBluetoothPairingRequest(btDev1.getAddress());
        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyBluetoothPairingRequest(btDev1.getAddress(), BT_PAIRING_PASS);
    }

    public void testNoPairRequestNotification() throws RemoteException {
        BluetoothDevice btDev = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(getBluetoothAdapterRepr().bondDevice(btDev.getAddress()));

        Mockito.verify(mListener, Mockito.timeout(100).times(0))
                .notifyAboutSuccessfulBluetoothPairingRequest(btDev.getAddress());
        Mockito.verify(mListener, Mockito.timeout(100).times(0))
                .notifyBluetoothPairingRequest(btDev.getAddress(), BT_PAIRING_PASS);
    }

    public void testNoSecondPairRequestNotification() throws RemoteException {
        BluetoothDevice btDev = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(getBluetoothAdapterRepr().bondDevice(btDev.getAddress()));
        BluetoothDevice btDev1 = DefaultBluetoothDevices.TEST_DEVICE_1.getBluetoothDevice();
        assertTrue(getBluetoothAdapterRepr().bondDevice(btDev1.getAddress()));

        clearInvocations(mListener);
        mCmsBinder.acceptBluetoothPairingRequest(btDev.getAddress());
        mCmsBinder.notifyBluetoothPairingRequest(btDev.getAddress(), BT_PAIRING_PASS);

        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyAboutSuccessfulBluetoothPairingRequest(btDev.getAddress());
        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyBluetoothPairingRequest(btDev.getAddress(), BT_PAIRING_PASS);

        Mockito.verify(mListener, Mockito.timeout(100).times(0))
                .notifyAboutSuccessfulBluetoothPairingRequest(btDev1.getAddress());
        Mockito.verify(mListener, Mockito.timeout(100).times(0))
                .notifyBluetoothPairingRequest(btDev1.getAddress(), BT_PAIRING_PASS);
    }
}