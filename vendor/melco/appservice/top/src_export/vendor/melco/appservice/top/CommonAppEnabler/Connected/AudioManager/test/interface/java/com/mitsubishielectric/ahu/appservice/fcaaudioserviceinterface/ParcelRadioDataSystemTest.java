/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelRadioDataSystem;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Parcel.class})
public class ParcelRadioDataSystemTest {

    private final String RADIO_ID = "radio id";
    private final String PROGRAM_ID = "program id";
    private final String TIMEZONE = "timezone";
    private final String AUDIO_META_DATA = "meta data";
    private final String LOG_RADIO_ID = " radioID:";
    private final String LOG_PROGRAM_ID = " programID:";
    private final String LOG_REQUEST_TIME = " requestTime:";
    private final String LOG_TIMEZONE = " timezone:";
    private final String LOG_AUDIO_META_DATA = " audioMetaData:";

    private final long REQUEST_TIME = 3178L;
    private final double GPS_LATITUDE = 1.1;
    private final double GPS_LONGITUDE = 2.2;

    @Mock private Parcel mParcelMock;

    private ParcelRadioDataSystem mParcelRadioDataSystem;

    @Before
    public void setup() {
        mParcelRadioDataSystem = new ParcelRadioDataSystem();
    }

    @Test
    public void REF_20099_UT_001_constructorTest() {
        assertNotNull(new ParcelRadioDataSystem());
    }

    @Test
    public void REF_20099_UT_002_writeToParcel() {
        mParcelRadioDataSystem.writeToParcel(mParcelMock, 0);
    }

    @Test
    public void REF_20099_UT_003_describeContents() {
        assertEquals(mParcelRadioDataSystem.describeContents(), 0);
    }

    @Test
    public void REF_20099_UT_004_createFromParcel() throws Exception {
        when(mParcelMock.readString()).thenReturn(RADIO_ID, PROGRAM_ID, TIMEZONE, AUDIO_META_DATA);
        when(mParcelMock.readLong()).thenReturn(REQUEST_TIME);
        when(mParcelMock.readDouble()).thenReturn(GPS_LATITUDE, GPS_LONGITUDE);

        ParcelRadioDataSystem res = mParcelRadioDataSystem.CREATOR.createFromParcel(mParcelMock);

        assertEquals(res.getRadioID(), RADIO_ID);
        assertEquals(res.getProgramID(), PROGRAM_ID);
        assertEquals(res.getRequestTime(), REQUEST_TIME);
        assertEquals(res.getTimezone(), TIMEZONE);
        assertEquals(res.getGPSLatitude(), GPS_LATITUDE, 0d);
        assertEquals(res.getGPSLongitude(), GPS_LONGITUDE, 0d);
        assertEquals(res.getAudioMetadata(), AUDIO_META_DATA);
    }

    @Test
    public void REF_20099_UT_004_settersAndGettersTest() throws Exception {
        mParcelRadioDataSystem.setRadioID(RADIO_ID);
        mParcelRadioDataSystem.setProgramID(PROGRAM_ID);
        mParcelRadioDataSystem.setRequestTime(REQUEST_TIME);
        mParcelRadioDataSystem.setTimezone(TIMEZONE);
        mParcelRadioDataSystem.setGPSLatitude(GPS_LATITUDE);
        mParcelRadioDataSystem.setGPSLongitude(GPS_LONGITUDE);
        mParcelRadioDataSystem.setAudioMetadata(AUDIO_META_DATA);

        assertEquals(mParcelRadioDataSystem.getRadioID(), RADIO_ID);
        assertEquals(mParcelRadioDataSystem.getProgramID(), PROGRAM_ID);
        assertEquals(mParcelRadioDataSystem.getRequestTime(), REQUEST_TIME);
        assertEquals(mParcelRadioDataSystem.getTimezone(), TIMEZONE);
        assertEquals(mParcelRadioDataSystem.getGPSLatitude(), GPS_LATITUDE, 0d);
        assertEquals(mParcelRadioDataSystem.getGPSLongitude(), GPS_LONGITUDE, 0d);
        assertEquals(mParcelRadioDataSystem.getAudioMetadata(), AUDIO_META_DATA);

        assertEquals(mParcelRadioDataSystem.toString(), new String(LOG_RADIO_ID + RADIO_ID +
                LOG_PROGRAM_ID + PROGRAM_ID + LOG_REQUEST_TIME + REQUEST_TIME + LOG_TIMEZONE +
                TIMEZONE + LOG_AUDIO_META_DATA + AUDIO_META_DATA));
    }

    @Test
    public void REF_20099_UT_005_newArray() {
        assertEquals(mParcelRadioDataSystem.CREATOR.newArray(10).length, 10);
    }
}
