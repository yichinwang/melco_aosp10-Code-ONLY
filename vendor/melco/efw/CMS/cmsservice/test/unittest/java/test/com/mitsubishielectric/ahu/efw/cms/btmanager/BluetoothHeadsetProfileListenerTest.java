package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadsetClient;
import android.bluetooth.BluetoothProfile;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothHeadsetProfileListener;

import junit.framework.TestCase;

import org.mockito.Mockito;
import org.mockito.verification.VerificationMode;

public class BluetoothHeadsetProfileListenerTest extends TestCase {

    private static final VerificationMode ONCE = Mockito.times(1);
    private BluetoothHeadsetProfileListener mListener;
    private BluetoothHeadsetClient mProfile;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mProfile = Mockito.mock(BluetoothHeadsetClient.class);
        mListener = new BluetoothHeadsetProfileListener();
        mListener.onServiceConnected(BluetoothProfile.HEADSET_CLIENT, mProfile);
    }

    public void testConnect() {
        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);
        mListener.connect(d);
        Mockito.verify(mProfile, ONCE).connect(eq(d));
    }

    public void testDisconnect() {
        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);
        mListener.disconnect(d);
        Mockito.verify(mProfile, ONCE).disconnect(eq(d));
    }

    public void testConnectAudio() {
        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);
        mListener.connectAudio(d);
        Mockito.verify(mProfile, ONCE).connectAudio(eq(d));
    }

    public void testDisconnectAudio() {
        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);
        mListener.disconnectAudio(d);
        Mockito.verify(mProfile, ONCE).disconnectAudio(eq(d));
    }

    public void testGetAudioState() {
        BluetoothDevice connectedDevice = Mockito.mock(BluetoothDevice.class);
        BluetoothDevice disconnectedDevice = Mockito.mock(BluetoothDevice.class);
        doAnswer(i -> BluetoothHeadsetClient.STATE_AUDIO_CONNECTED)
                .when(mProfile)
                .getAudioState(eq(connectedDevice));

        int connectedDeviceResult = mListener.getAudioState(connectedDevice);
        assertEquals(BluetoothHeadsetClient.STATE_AUDIO_CONNECTED, connectedDeviceResult);

        int disconnectedDeviceResult = mListener.getAudioState(disconnectedDevice);
        assertEquals(BluetoothHeadsetClient.STATE_AUDIO_DISCONNECTED, disconnectedDeviceResult);
    }
}
