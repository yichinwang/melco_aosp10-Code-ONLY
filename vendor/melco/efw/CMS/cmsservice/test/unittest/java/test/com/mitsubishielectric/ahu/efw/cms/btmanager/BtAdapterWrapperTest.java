package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.bluetooth.BluetoothAdapter;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothState;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtAdapterWrapper;

import junit.framework.TestCase;

import java.util.function.Supplier;

public class BtAdapterWrapperTest extends TestCase {

    private BluetoothAdapter mAdapter;
    private BtAdapterWrapper mWrapper;

    public void testConvertAdaptersConstants() {
        doAnswer(i -> BluetoothAdapter.STATE_ON).when(mAdapter).getState();
        assertEquals(BluetoothState.ENABLED, mWrapper.getState());

        doAnswer(i -> BluetoothAdapter.STATE_OFF).when(mAdapter).getState();
        assertEquals(BluetoothState.DISABLED, mWrapper.getState());

        doAnswer(i -> BluetoothAdapter.STATE_TURNING_ON).when(mAdapter).getState();
        assertEquals(BluetoothState.ENABLING, mWrapper.getState());

        doAnswer(i -> BluetoothAdapter.STATE_TURNING_OFF).when(mAdapter).getState();
        assertEquals(BluetoothState.DISABLING, mWrapper.getState());

        doAnswer(i -> BluetoothAdapter.ERROR).when(mAdapter).getState();
        assertEquals(BluetoothState.ERROR, mWrapper.getState());
    }

    public void testNullAdapter() {
        Supplier<BluetoothAdapter> bluetoothAdapterProvider = mock(Supplier.class);
        BtAdapterWrapper wrapper = new BtAdapterWrapper(bluetoothAdapterProvider);
        doAnswer(i -> null).when(bluetoothAdapterProvider).get();

        assertEquals(BluetoothState.ERROR, wrapper.getState());
    }

    @Override
    protected void setUp() throws Exception {
        mAdapter = mock(BluetoothAdapter.class);
        mWrapper = new BtAdapterWrapper(() -> mAdapter);
    }
}
