/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.Mockito.clearInvocations;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockIDeviceManager;
import com.mitsubishielectric.ahu.efw.cms.representation.models.BluetoothDevice;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultBluetoothDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

public class REF_6987_BtPairingRequestTest extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private IConnectionManagementServiceListener mListener;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mListener = Mockito.mock(IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(mListener);

        MockIDeviceManager deviceManagerMock = (MockIDeviceManager) getIDeviceManagerService();
        mCmsBinder.registerService(Constants.InteractionServiceIdentificator.DEVICE_MANAGER,
                deviceManagerMock);
    }

    public void testPairRequest() throws RemoteException {
        BluetoothDevice btDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(getBluetoothAdapterRepr().bondDevice(btDevice.getAddress()));

        clearInvocations(mListener);
        mCmsBinder.acceptBluetoothPairingRequest(btDevice.getAddress());

        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyAboutSuccessfulBluetoothPairingRequest(btDevice.getAddress());
    }

    public void testPairRequestForWrongDevice() throws RemoteException {
        BluetoothDevice btDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(getBluetoothAdapterRepr().bondDevice(btDevice.getAddress()));
        BluetoothDevice btDevice1 = DefaultBluetoothDevices.TEST_DEVICE_1.getBluetoothDevice();
        assertTrue(getBluetoothAdapterRepr().bondDevice(btDevice1.getAddress()));

        clearInvocations(mListener);
        mCmsBinder.acceptBluetoothPairingRequest(btDevice1.getAddress());

        Mockito.verify(mListener, Mockito.timeout(100).times(0))
                .notifyAboutSuccessfulBluetoothPairingRequest(btDevice.getAddress());

        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyAboutSuccessfulBluetoothPairingRequest(btDevice1.getAddress());
    }
}
