/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.notNull;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.audiopolicy.AudioMix;
import android.media.audiopolicy.AudioMixingRule;
import android.media.audiopolicy.AudioPolicy;
import android.util.SparseArray;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;

import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

public class MockedObjectsRoutingSettings {
    final int[] USAGES_ARRAY = {
/*          // Shouldn't be called
            AudioAttributes.USAGE_UNKNOWN,
            AudioAttributes.USAGE_MEDIA,
            AudioAttributes.USAGE_GAME,
            AudioAttributes.USAGE_VIRTUAL_SOURCE,
 */
            AudioAttributes.USAGE_VOICE_COMMUNICATION,
            AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING,
            AudioAttributes.USAGE_ALARM,
            AudioAttributes.USAGE_NOTIFICATION,
            AudioAttributes.USAGE_NOTIFICATION_RINGTONE,
            AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_REQUEST,
            AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT,
            AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_DELAYED,
            AudioAttributes.USAGE_NOTIFICATION_EVENT,
            AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY,
            AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE,
            AudioAttributes.USAGE_ASSISTANCE_SONIFICATION,
            AudioAttributes.USAGE_ASSISTANT};

    final Field[] ADDRESSES;
    private final AudioDeviceInfo[] mDeviceInfosMocked;
    @SuppressWarnings("unchecked")
    private final SparseArray<AudioDeviceInfo> mSparseArrayMocked = mock(SparseArray.class);
    final AudioManager mAudioManagerMocked = mock(AudioManager.class);
    private final AudioAttributes mAudioAttributesMocked = mock(AudioAttributes.class);
    final AudioAttributes.Builder mAttributesBuilderMock =
            mockAudioAttributesBuilder(mAudioAttributesMocked);
    final AudioMixingRule mAudioMixingRuleMocked = mock(AudioMixingRule.class);
    final AudioMixingRule.Builder mAudioMixingRuleBuilderMock =
            mockAudioMixingRuleBuilder(mAudioMixingRuleMocked);
    final AudioFormat mAudioFormatMocked = mock(AudioFormat.class);
    final AudioFormat.Builder mAudioFormatBuilderMocked = mockAudioFormatBuilder(
            mAudioFormatMocked);
    final AudioMix mAudioMixMocked = mock(AudioMix.class);
    final AudioMix.Builder mAudioMixBuilderMock = mock(AudioMix.Builder.class);
    final AudioPolicy mAudioPolicyMocked = mock(AudioPolicy.class);
    final AudioPolicy.Builder mAudioPolicyBuilderMocked =
            mockAudioPolicyBuilder(mAudioPolicyMocked);

    MockedObjectsRoutingSettings(AudioModeService testService) throws Exception {
        ADDRESSES = Whitebox.getFields(AudioModeManager.class,
                "ENTERTAINMENT", "ENTERTAINMENT_FAST", "NAVI",
                "TEL_8", "TEL_16", "TEL_24", "ALTERNATE");
        mDeviceInfosMocked = mockAudioDeviceInfo(ADDRESSES, mSparseArrayMocked, testService);

        // Mock getting AudioDeviceInfo array.
        when(mAudioManagerMocked.getDevices(AudioManager.GET_DEVICES_OUTPUTS))
                .thenReturn(mDeviceInfosMocked);

        whenNew(AudioMix.Builder.class).withAnyArguments().thenReturn(mAudioMixBuilderMock);
        when(mAudioMixBuilderMock.setDevice(notNull(AudioDeviceInfo.class)))
                .thenReturn(mAudioMixBuilderMock);
        when(mAudioMixBuilderMock.setFormat(notNull(AudioFormat.class)))
                .thenReturn(mAudioMixBuilderMock);
        when(mAudioMixBuilderMock.setRouteFlags(anyInt()))
                .thenReturn(mAudioMixBuilderMock);
        when(mAudioMixBuilderMock.build()).thenReturn(mAudioMixMocked);

        // Mock AudioPolicy
        whenNew(AudioPolicy.Builder.class).withAnyArguments()
                .thenReturn(mAudioPolicyBuilderMocked);
    }

    private AudioDeviceInfo[] mockAudioDeviceInfo(
            final Field[] ADDRESSES, SparseArray<AudioDeviceInfo> sparseArrayMocked,
            AudioModeService testService) throws Exception {
        final int SAMPLE_RATE = 48000;
        final int ENCODING = 2;
        AudioDeviceInfo[] deviceInfosMocked = new AudioDeviceInfo[ADDRESSES.length];
        for (int i = 0; i < ADDRESSES.length; ++i) {
            deviceInfosMocked[i] = mock(AudioDeviceInfo.class);
            // getting private property from testing class AudioModeService
            when(deviceInfosMocked[i].getAddress()).thenReturn((String)ADDRESSES[i].get(testService));
            when(deviceInfosMocked[i].getChannelMasks()).thenReturn(new int[]{0x4 | 0x8});
            when(deviceInfosMocked[i].getSampleRates()).thenReturn(new int[]{SAMPLE_RATE});
            when(deviceInfosMocked[i].getEncodings()).thenReturn(new int[]{ENCODING});
            when(sparseArrayMocked.get(i)).thenReturn(deviceInfosMocked[i]);
        }
        whenNew(SparseArray.class).withNoArguments().thenReturn(sparseArrayMocked);
        return deviceInfosMocked;
    }

    private AudioAttributes.Builder mockAudioAttributesBuilder(
            AudioAttributes audioAttributesMocked) throws Exception {
        AudioAttributes.Builder attributesBuilderMocked = mock(AudioAttributes.Builder.class);
        whenNew(AudioAttributes.Builder.class).withNoArguments().thenReturn(
                attributesBuilderMocked);
        when(attributesBuilderMocked.setUsage(anyInt())).thenReturn(attributesBuilderMocked);
        when(attributesBuilderMocked.build()).thenReturn(audioAttributesMocked);
        return attributesBuilderMocked;
    }

    private AudioMixingRule.Builder mockAudioMixingRuleBuilder(
            AudioMixingRule audioMixingRuleMocked) throws Exception {
        AudioMixingRule.Builder audioMixingRuleBuilderMocked = mock(
                AudioMixingRule.Builder.class);
        when(audioMixingRuleBuilderMocked.addRule(notNull(AudioAttributes.class), anyInt()))
                .thenReturn(audioMixingRuleBuilderMocked);
        when(audioMixingRuleBuilderMocked.addTagRule())
                .thenReturn(audioMixingRuleBuilderMocked);
        when(audioMixingRuleBuilderMocked.build()).thenReturn(audioMixingRuleMocked);
        whenNew(AudioMixingRule.Builder.class).withNoArguments()
                .thenReturn(audioMixingRuleBuilderMocked);
        return audioMixingRuleBuilderMocked;
    }

    // Mock AudioPolicy.Builder methods
    private AudioPolicy.Builder mockAudioPolicyBuilder(final AudioPolicy audioPolicyMocked)
            throws Exception {
        AudioPolicy.Builder audioPolicyBuilderMock = mock(AudioPolicy.Builder.class);
        when(audioPolicyBuilderMock.setLooper(null)).thenReturn(audioPolicyBuilderMock);
        when(audioPolicyBuilderMock.addMix(null)).thenReturn(audioPolicyBuilderMock);
        when(audioPolicyBuilderMock.build()).thenReturn(audioPolicyMocked);
        return audioPolicyBuilderMock;
    }

    // Mock AudioPolicy.Builder methods
    private AudioFormat.Builder mockAudioFormatBuilder(final AudioFormat audioFormatMocked)
            throws Exception {
        AudioFormat.Builder audioFormatBuilderMock = mock(AudioFormat.Builder.class);
        whenNew(AudioFormat.Builder.class).withAnyArguments().thenReturn(audioFormatBuilderMock);
        when(audioFormatBuilderMock.setSampleRate(anyInt())).thenReturn(audioFormatBuilderMock);
        when(audioFormatBuilderMock.setChannelMask(anyInt())).thenReturn(audioFormatBuilderMock);
        when(audioFormatBuilderMock.setEncoding(anyInt())).thenReturn(audioFormatBuilderMock);
        when(audioFormatBuilderMock.build()).thenReturn(audioFormatMocked);
        return audioFormatBuilderMock;
    }
}
