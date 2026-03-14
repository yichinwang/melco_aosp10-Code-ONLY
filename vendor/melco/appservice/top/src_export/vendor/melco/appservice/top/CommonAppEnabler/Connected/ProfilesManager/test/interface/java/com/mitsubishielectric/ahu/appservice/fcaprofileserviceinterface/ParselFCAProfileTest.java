/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.net.URI;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Parcel.class})
public class ParselFCAProfileTest {

    private int ARRAY_LENGTH = 10;
    private int DESCRIBE_CONTENTS_RETURN_VALUE = 0;
    private String PROFILE_ID = "profileID";
    private String USER_NAME = "userMame";
    private String AVATAR_URI_STRING = "avatarURI";
    private URI AVATAR_URI = URI.create(AVATAR_URI_STRING);

    @Mock private Parcel mParcelMock;

    private ParselFCAProfile mParselFCAProfile;

    @Before
    public void setup() {
        mParselFCAProfile = new ParselFCAProfile(PROFILE_ID, USER_NAME, AVATAR_URI);
    }

    @Test
    public void REF_9011_UT_001_ParselFCAProfile_constructorTest() {
        assertNotNull(new ParselFCAProfile());
    }

    @Test
    public void REF_9011_UT_002_ParselFCAProfile_constructorWithSettingsTest() {
        assertNotNull(mParselFCAProfile);
        assertEquals(PROFILE_ID, mParselFCAProfile.getProfileID());
        assertEquals(USER_NAME, mParselFCAProfile.getUsername());
        assertEquals(AVATAR_URI, mParselFCAProfile.getAvatarURI());
    }

    @Test
    public void REF_9011_UT_003_ParselFCAProfile_writeToParcel() {
        mParselFCAProfile.writeToParcel(mParcelMock, 0);
        verify(mParcelMock).writeString(PROFILE_ID);
        verify(mParcelMock).writeString(USER_NAME);
        verify(mParcelMock).writeString(AVATAR_URI_STRING);
    }

    @Test
    public void REF_9011_UT_004_ParselFCAProfile_createFromParcel() throws Exception {
        when(mParcelMock.readString()).thenReturn(PROFILE_ID, USER_NAME, AVATAR_URI_STRING);
        ParselFCAProfile obj = ParselFCAProfile.CREATOR.createFromParcel(mParcelMock);
        assertEquals(obj.getProfileID(), PROFILE_ID);
        assertEquals(obj.getUsername(), USER_NAME);
        assertEquals(obj.getAvatarURI(), AVATAR_URI);
    }

    @Test
    public void REF_9011_UT_005_ParselFCAProfile_newArray() {
        assertEquals(ParselFCAProfile.CREATOR.newArray(ARRAY_LENGTH).length, ARRAY_LENGTH);
    }

    @Test
    public void REF_9011_UT_006_ParselFCAProfile_describeContents() {
        assertEquals(mParselFCAProfile.describeContents(), DESCRIBE_CONTENTS_RETURN_VALUE);
    }

    @Test
    public void REF_9011_UT_007_ParselFCAProfile_readFromParcel() {
        when(mParcelMock.readString()).thenReturn(PROFILE_ID, USER_NAME, AVATAR_URI_STRING);
        mParselFCAProfile.readFromParcel(mParcelMock);
        assertEquals(PROFILE_ID, mParselFCAProfile.getProfileID());
        assertEquals(USER_NAME, mParselFCAProfile.getUsername());
        assertEquals(AVATAR_URI, mParselFCAProfile.getAvatarURI());
    }
}
