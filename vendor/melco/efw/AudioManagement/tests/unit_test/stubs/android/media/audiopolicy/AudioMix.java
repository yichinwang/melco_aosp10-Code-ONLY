/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.media.audiopolicy;

import android.media.AudioDeviceInfo;
import android.media.AudioFormat;

public class AudioMix {

    public static final int ROUTE_FLAG_RENDER = 0x1;

    AudioMix() {

    }

    public static class Builder {
        private AudioDeviceInfo device;

        public Builder(AudioMixingRule mixingRule) {
        }

        public Builder setDevice(AudioDeviceInfo device) {
            this.device = device;
            return this;
        }

        public Builder setFormat(AudioFormat audioFormat) {
            return this;
        }

        public Builder setRouteFlags(int routeFlagRender) {
            return this;
        }

        public AudioMix build() {
            return new AudioMix();
        }
    }
}
