/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import com.fca.uconnect.managers.IAudioManager.AudioPlaybackInfo;
import com.fca.uconnect.managers.IAudioManager.AudioPlaybackState;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioPlaybackInfo;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Parcel.class})
public class ParcelAudioPlaybackInfoTest {

    @Mock private Parcel mParcelMock;

    private ParcelAudioPlaybackInfo mParcelAudioPlaybackInfo;

    @Before
    public void setup() {
        mParcelAudioPlaybackInfo = new ParcelAudioPlaybackInfo();
    }

    @Test
    public void REF_20097_UT_001_constructorTest() {
        assertNotNull(new ParcelAudioPlaybackInfo());
    }

    @Test
    public void REF_20097_UT_002_writeToParcel() {
        mParcelAudioPlaybackInfo.writeToParcel(mParcelMock, 0);
    }

    @Test
    public void REF_20097_UT_003_createFromParcel() throws Exception {
        when(mParcelMock.readSerializable()).thenReturn(AudioPlaybackState.PLAYING);
        when(mParcelMock.readString()).thenReturn("");
        ParcelAudioPlaybackInfo obj = ParcelAudioPlaybackInfo.CREATOR.createFromParcel(mParcelMock);

        assertEquals(obj.getAudioPlaybackStatus(), AudioPlaybackState.PLAYING);
        assertEquals(obj.getAudioMetadata(), "");
    }

    @Test
    public void REF_20097_UT_004_newArray() {
        assertEquals(ParcelAudioPlaybackInfo.CREATOR.newArray(10).length, 10);
    }

    @Test
    public void REF_20097_UT_005_describeContents() {
        assertEquals(mParcelAudioPlaybackInfo.describeContents(), 0);
    }

    @Test
    public void REF_20097_UT_006_setAudioPlaybackStatus() throws Exception {
        mParcelAudioPlaybackInfo.setAudioPlaybackStatus(AudioPlaybackState.PLAYING);
        assertEquals(mParcelAudioPlaybackInfo.getAudioPlaybackStatus(), AudioPlaybackState.PLAYING);
    }

    @Test
    public void REF_20097_UT_007_setAudioMetadata() throws Exception {
        mParcelAudioPlaybackInfo.setAudioMetadata("");
        assertEquals(mParcelAudioPlaybackInfo.getAudioMetadata(), "");
    }
}
