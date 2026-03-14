/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import com.fca.uconnect.managers.IAudioManager.AudioSettings;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Parcel.class})
public class ParcelAudioSettingsTest {

    @Mock private Parcel mParcelMock;

    private ParcelAudioSettings mParcelAudioSettings;

    @Before
    public void setup() {
        mParcelAudioSettings = new ParcelAudioSettings();
    }

    @Test
    public void REF_20098_UT_001_constructorTest() {
        assertNotNull(new ParcelAudioSettings());
    }

    @Test
    public void REF_20098_UT_002_writeToParcel() {
        mParcelAudioSettings.writeToParcel(mParcelMock ,0);
    }

    @Test
    public void REF_20098_UT_003_describeContents() {
        assertEquals(mParcelAudioSettings.describeContents(), 0);
    }

    @Test
    public void REF_20098_UT_004_createFromParcel() throws Exception {
        when(mParcelMock.readInt()).thenReturn(1, 2, 3, 4, 5, 6);
        ParcelAudioSettings obj = mParcelAudioSettings.CREATOR.createFromParcel(mParcelMock);
        assertEquals(obj.getHighFreqEQSettings(), 2);
        assertEquals(obj.getMidFreqEQSettings(), 3);
        assertEquals(obj.getLowFreqEQSettings(), 4);
        assertEquals(obj.getBalanceSettings(), 5);
        assertEquals(obj.getFaderSettings(), 6);
    }

    @Test
    public void REF_20098_UT_005_settersAndGettersTest() throws Exception {
        mParcelAudioSettings.setTone(1);
        mParcelAudioSettings.setHighFreqEQSettings(2);
        mParcelAudioSettings.setMidFreqEQSettings(3);
        mParcelAudioSettings.setLowFreqEQSettings(4);
        mParcelAudioSettings.setBalanceSettings(5);
        mParcelAudioSettings.setFaderSettings(6);

        assertEquals(mParcelAudioSettings.getHighFreqEQSettings(), 2);
        assertEquals(mParcelAudioSettings.getMidFreqEQSettings(), 3);
        assertEquals(mParcelAudioSettings.getLowFreqEQSettings(), 4);
        assertEquals(mParcelAudioSettings.getBalanceSettings(), 5);
        assertEquals(mParcelAudioSettings.getFaderSettings(), 6);
    }

    @Test
    public void REF_20098_UT_006_newArray() {
        assertEquals(mParcelAudioSettings.CREATOR.newArray(10).length, 10);
    }
}
