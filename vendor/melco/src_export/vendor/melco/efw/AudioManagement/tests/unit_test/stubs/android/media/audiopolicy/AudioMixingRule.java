/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.media.audiopolicy;

import android.media.AudioAttributes;

public class AudioMixingRule {
    public static final int RULE_MATCH_ATTRIBUTE_USAGE = 10;

    public static class Builder {
        public Builder addRule(AudioAttributes audioAttributes, int ruleMatchAttributeUsage) {
            return this;
        }

        public Builder addTagRule() {
            return this;
        }

        public AudioMixingRule build() {
            return new AudioMixingRule();
        }
    }
}
