package android.bluetooth;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BluetoothHeadsetClient implements BluetoothProfile, IBluetoothProfileExtension {
    public static final int STATE_AUDIO_DISCONNECTED = 0;
    public static final String ACTION_CONNECTION_STATE_CHANGED =
            "android.bluetooth.headsetclient.profile.action.CONNECTION_STATE_CHANGED";
    public static final int STATE_AUDIO_CONNECTED = 1;

    private boolean mBoolResult = false;

    private int mIntResult = 0;

    public void setTestResult(boolean result) {
        mBoolResult = result;
    }

    public void setTestResult(int result) {
        mIntResult = result;
    }

    @Override
    public List<BluetoothDevice> getConnectedDevices() {
        return (mBoolResult)
                ? Arrays.asList(new BluetoothDevice("00:00:00:01"))
                : Collections.emptyList();
    }

    @Override
    public List<BluetoothDevice> getDevicesMatchingConnectionStates(int[] ints) {
        return Collections.emptyList();
    }

    @Override
    public int getConnectionState(BluetoothDevice bluetoothDevice) {
        return mIntResult;
    }

    public boolean disconnect(BluetoothDevice device) {
        return mBoolResult;
    }

    public boolean connect(BluetoothDevice device) {
        return mBoolResult;
    }

    public boolean connectAudio(BluetoothDevice device) {
        return mBoolResult;
    }

    public boolean disconnectAudio(BluetoothDevice device) {
        return mBoolResult;
    }

    public int getAudioState(BluetoothDevice device) {
        return mIntResult;
    }
}
