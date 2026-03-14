/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.content;
import android.media.AudioManager;
import android.os.Handler;
import java.util.HashMap;

import javax.sound.sampled.AudioInputStream;

public abstract class Context {
    private static boolean isException = false;
    public static final String AUDIO_SERVICE = "audio";
    public static final int BIND_AUTO_CREATE = 0x0001;
    private static HashMap<BroadcastReceiver, IntentFilter> mBroadCastList = new HashMap<>();

    private boolean isAudioManagerMocked = false;
    private AudioManager audioManager;

    public Object getSystemService(String name) {
        if (isAudioManagerMocked) {
            isAudioManagerMocked = false;
            return audioManager;
        } else if (name.equals(Context.AUDIO_SERVICE)) {
            return new AudioManager();
        } else {
            return null;
        }
    }

    public void setMockedAudioManager(AudioManager mockedAudioManager) {
        audioManager = mockedAudioManager;
        isAudioManagerMocked = true;
    }

    public Intent registerReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        return null;
    }

    public static IntentFilter getBroadcast(BroadcastReceiver receiver) {
        return mBroadCastList.get(receiver);
    }

    public Intent registerReceiver(
            BroadcastReceiver receiver, IntentFilter filter,
            String broadcastPermission, Handler scheduler) {
        mBroadCastList.put(receiver, filter);
        return null;
    }

    public void unregisterReceiver(BroadcastReceiver receiver) {
        if (isException) {
            isException = false;
            throw new IllegalArgumentException();
        }
    }

    public boolean bindService(Intent service, ServiceConnection conn, int flags) {
        conn.onServiceConnected(null, null);
        conn.onServiceDisconnected(null);
        return true;
    }

    public void sendBroadcast(Intent intent) {
    }

    public ComponentName startService(Intent service) {
        return null;
    }

    public boolean stopService(Intent service) {
        return false;
    }

    public static void isThrowExceptionNeed(boolean flag) {
        isException = flag;
    }
}