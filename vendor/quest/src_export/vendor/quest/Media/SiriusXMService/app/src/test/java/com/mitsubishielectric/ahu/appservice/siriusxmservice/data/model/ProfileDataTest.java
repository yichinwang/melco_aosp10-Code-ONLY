/*
 * @file      ProfileDataTest.java
 * @brief     SiriusXM testing class file for ProfileDataTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */
package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model;

import com.siriusxm.emma.generated.Presets;
import com.siriusxm.emma.generated.VectorArtistAndSongAlert;
import com.siriusxm.emma.generated.VectorSportsFavoriteItem;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @brief SiriusXM testing class file for ProfileDataTest.
 */
public class ProfileDataTest {

    /**
     * @brief Test variable.
     */
    @Mock
    ProfileSetting mProfileSetting;

    /**
     * @brief Test variable.
     */
    @Mock
    VectorSportsFavoriteItem mVectorSportsFavoriteItem;

    /**
     * @brief Test variable.
     */
    @Mock
    VectorArtistAndSongAlert mArtistAndSongAlert;

    /**
     * @brief Test variable.
     */
    @Mock
    Presets mPresets;

    /**
     * @brief Test variable.
     */
    @InjectMocks
    ProfileData profileData;

    /**
     * @brief Test setup.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testGetProfileSetting() throws Exception {
        ProfileSetting result = profileData.getProfileSetting();
        Assert.assertNotNull( result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testSetVectorSportsFavoriteItem() throws Exception {
        VectorSportsFavoriteItem expected = mock(VectorSportsFavoriteItem.class);
        profileData.setVectorSportsFavoriteItem(expected);
        VectorSportsFavoriteItem result = profileData.getVectorSportsFavoriteItem();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testGetArtistAndSongAlert() throws Exception {
        VectorArtistAndSongAlert expected = mock(VectorArtistAndSongAlert.class);
        profileData.setArtistAndSongAlert(expected);
        VectorArtistAndSongAlert result = profileData.getArtistAndSongAlert();
        Assert.assertEquals(expected, result);
    }

    /**
     * @brief Test method setPresets.
     */
    @Test
    public void test_setPresets() {
        Presets presets = mock(Presets.class);
        profileData.setPresets(presets);
    }

    /**
     * @brief Test method getPresets.
     */
    @Test
    public void test_getPresets() {
        profileData.getPresets();
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testToString() throws Exception {
        String result = profileData.toString();
        Assert.assertNotNull(result);
    }
}