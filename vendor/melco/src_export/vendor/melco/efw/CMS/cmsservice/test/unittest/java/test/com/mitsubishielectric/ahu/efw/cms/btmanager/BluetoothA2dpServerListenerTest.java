package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;

import android.bluetooth.BluetoothA2dpSink;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;

import junit.framework.TestCase;

import org.mockito.Mockito;
import org.mockito.verification.VerificationMode;

public class BluetoothA2dpServerListenerTest extends TestCase {

    private static final VerificationMode ONCE = Mockito.times(1);
    private BluetoothA2dpServerListener mListener;
    private BluetoothA2dpSink mProfile;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mProfile = Mockito.mock(BluetoothA2dpSink.class);
        mListener = new BluetoothA2dpServerListener();
        mListener.onServiceConnected(BluetoothProfile.A2DP_SINK, mProfile);
    }

    public void testConnectReturnFalse() {
        doAnswer(i -> false).when(mProfile).connect(any());

        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);
        boolean connectResult = mListener.connect(d);

        Mockito.verify(mProfile, ONCE).connect(eq(d));
        assertFalse(connectResult);
    }

    public void testConnectReturnTrue() {
        doAnswer(i -> true).when(mProfile).connect(any());

        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);
        boolean connectResult = mListener.connect(d);

        Mockito.verify(mProfile, ONCE).connect(eq(d));
        assertTrue(connectResult);
    }

    public void testDisconnectReturnFalse() {
        doAnswer(i -> false).when(mProfile).disconnect(any());

        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);
        boolean disconnectResult = mListener.disconnect(d);

        Mockito.verify(mProfile, ONCE).disconnect(eq(d));
        assertFalse(disconnectResult);
    }

    public void testDisconnectReturnTrue() {
        doAnswer(i -> true).when(mProfile).disconnect(any());

        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);
        boolean disconnectResult = mListener.disconnect(d);

        Mockito.verify(mProfile, ONCE).disconnect(eq(d));
        assertTrue(disconnectResult);
    }

    public void testReject() {
        mListener.reject(false);
        Mockito.verify(mProfile, ONCE).setIncomingA2dpReject(eq(false));

        mListener.reject(true);
        Mockito.verify(mProfile, ONCE).setIncomingA2dpReject(eq(true));
    }

    public void testSetProjectionA2dpRejectAddress() {
        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);
        mListener.setProjectionA2dpRejectAddress(d);
        Mockito.verify(mProfile, ONCE).setIncomingA2dpRejectAddress(eq(d));
    }
}
