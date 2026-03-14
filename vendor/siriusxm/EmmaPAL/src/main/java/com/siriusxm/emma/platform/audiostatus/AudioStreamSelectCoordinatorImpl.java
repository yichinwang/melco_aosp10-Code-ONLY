package com.siriusxm.emma.platform.audiostatus;

import android.util.Log;

// TODO: This PAL is not used currently
public class AudioStreamSelectCoordinatorImpl implements IAudioStreamSelectCoordinator {

    private static final String TAG = AudioStreamSelectCoordinatorImpl.class.getSimpleName();

    private static AudioStreamSelectCoordinatorImpl instance;

    private AudioStreamSelectFactory audioStreamSelectFactory;

    private AudioStreamId grantedStreamId = AudioStreamId.SXM_UNKNOWN_STREAM;

    public static AudioStreamSelectCoordinatorImpl getInstance() {
        if (instance == null) {
			Log.d(TAG, "Creating AudioStreamSelectCoordinatorImpl instance");
            instance = new AudioStreamSelectCoordinatorImpl();
        }
        return instance;
    }

    private AudioStreamSelectCoordinatorImpl() {
        this.audioStreamSelectFactory = AudioStreamSelectFactory.INSTANCE;
    }

    @Override
    public void updateSelectedAudioStream(int selectedStreamId) {

        grantedStreamId = AudioStreamId.SXM_UNKNOWN_STREAM;

        if (selectedStreamId == AudioStreamId.SXM_SAT_STREAM.ordinal()) {
            grantedStreamId = AudioStreamId.SXM_SAT_STREAM;
        } else if (selectedStreamId == AudioStreamId.SXM_IP_STREAM.ordinal()) {
            grantedStreamId = AudioStreamId.SXM_IP_STREAM;
        }

        Log.d(TAG, "Audio stream updated: " + grantedStreamId.name());
		onAudioStreamSelectGranted(AudioStreamId.SXM_SAT_STREAM);
    }

    @Override
    public void onAudioStreamSelectGranted(AudioStreamId grantedStreamId) {
        Log.d(TAG, "onAudioStreamSelectGranted: " + grantedStreamId.name());
        audioStreamSelectFactory.onAudioStreamSelectGranted(grantedStreamId);
    }
}

