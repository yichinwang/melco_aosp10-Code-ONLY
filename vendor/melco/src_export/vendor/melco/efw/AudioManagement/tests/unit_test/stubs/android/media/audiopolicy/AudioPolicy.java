/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.media.audiopolicy;

import android.media.AudioFocusInfo;
import android.os.Looper;
import com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService;

public class AudioPolicy {
    public static class Builder {
        private Looper looper;

        public Builder(AudioModeService audioModeService) {
        }

        public Builder setLooper(Looper looper) {
            return this;
        }

        public Builder addMix(AudioMix audioMix) {
            return this;
        }

        public AudioPolicy build() {
            return new AudioPolicy();
        }

        public void setIsAudioFocusPolicy(boolean b) {

        }

        public void setAudioPolicyFocusListener(AudioPolicyFocusListener listener) {
        }
    }

    public static abstract class AudioPolicyFocusListener {
        public void onAudioFocusRequest(AudioFocusInfo afi, int requestResult) {
        }

        public void onAudioFocusAbandon(AudioFocusInfo afi) {
        }
    }
}
