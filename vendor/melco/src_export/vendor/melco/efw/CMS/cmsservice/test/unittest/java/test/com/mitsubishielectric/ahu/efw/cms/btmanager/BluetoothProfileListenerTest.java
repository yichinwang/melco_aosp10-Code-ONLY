package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListener;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;

import junit.framework.TestCase;

import org.mockito.Mockito;
import org.mockito.verification.VerificationMode;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class BluetoothProfileListenerTest extends TestCase {

    public static final VerificationMode ONCE = times(1);
    private MockProfileListener mListener;
    private BluetoothA2dp mProfile;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mProfile = Mockito.mock(BluetoothA2dp.class);
        mListener = new MockProfileListener();
        mListener.onServiceConnected(BluetoothProfile.A2DP, mProfile);
    }

    public void testType() {
        assertEquals(BluetoothProfile.A2DP, mListener.getType());
    }

    public void testOnServiceConnected() {
        BluetoothDevice d = Mockito.mock(BluetoothDevice.class);

        doAnswer(i -> true).when(mProfile).connect(any());

        mListener.onServiceDisconnected(BluetoothProfile.A2DP);
        mListener.onServiceConnected(BluetoothProfile.A2DP, null);
        boolean connectResult = mListener.connect(d);
        verify(mProfile, never()).connect(any());
        assertFalse(connectResult);

        mListener.onServiceConnected(BluetoothProfile.A2DP, mProfile);
        connectResult = mListener.connect(d);
        verify(mProfile, ONCE).connect(any());
        assertTrue(connectResult);
    }

    public void testConnectedDevices() {
        BluetoothDevice connected = mock(BluetoothDevice.class);
        BluetoothDevice disconnected = mock(BluetoothDevice.class);

        List<BluetoothDevice> connectedDevices = Collections.singletonList(connected);
        Function<BluetoothDevice, Integer> stateRetriever = d -> connectedDevices.contains(d)
                ? BluetoothA2dp.STATE_CONNECTED
                : BluetoothA2dp.STATE_DISCONNECTED;

        doAnswer(i -> stateRetriever.apply(i.getArgument(0)))
                .when(mProfile)
                .getConnectionState(any());
        doAnswer(i -> connectedDevices)
                .when(mProfile)
                .getConnectedDevices();

        assertEquals(BluetoothA2dp.STATE_CONNECTED, mListener.getConnectionState(connected));
        assertEquals(BluetoothA2dp.STATE_DISCONNECTED, mListener.getConnectionState(disconnected));

        assertEquals(Collections.singletonList(connected), mListener.getConnectedDevices());
    }

    public void testDoProfileActionWithVoidResult() {
        mListener.adjustVolume(10);
//        verify(mProfile, ONCE).adjustAvrcpAbsoluteVolume(anyInt());

        mListener.onServiceDisconnected(BluetoothProfile.A2DP);
        mListener.adjustVolume(20);
//        verify(mProfile, never()).adjustAvrcpAbsoluteVolume(eq(20));
    }

    public void testRegister() {
        BtManagerImpl mng = mock(BtManagerImpl.class);
        ConnectionManagementService ctx = mock(ConnectionManagementService.class);
        doAnswer(i -> mng).when(ctx).getBtAdapter();
        mListener.register(ctx);

        verify(mng, ONCE).getProfileProxy(any(), any(), anyInt());
    }

    public void test() {
        BtManagerImpl mng = mock(BtManagerImpl.class);
        ConnectionManagementService ctx = mock(ConnectionManagementService.class);
        doAnswer(i -> mng).when(ctx).getBtAdapter();

        mListener.close(ctx);
        mListener.close(ctx);

        verify(mng, ONCE).closeProfileProxy(anyInt(), any());
    }

    private static class MockProfileListener extends BluetoothProfileListener<BluetoothA2dp> {

        public MockProfileListener() {
            super(BluetoothProfile.A2DP, BluetoothA2dp.class);
        }

        @Override
        protected boolean disconnect(@NonNull BluetoothA2dp profile,
                @NonNull BluetoothDevice device) {
            return profile.disconnect(device);
        }

        @Override
        protected boolean connect(@NonNull BluetoothA2dp profile, @NonNull BluetoothDevice device) {
            return profile.connect(device);
        }

        public void adjustVolume(int vol) {
//            doProfileAction(p -> p.adjustAvrcpAbsoluteVolume(vol));
        }
    }
}
