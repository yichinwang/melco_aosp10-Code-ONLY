/*
 * @file      ProfileSettingTest.java
 * @brief     SiriusXM testing class file for ProfileSettingTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */
package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model;

import org.junit.Assert;
import org.junit.Test;

/**
 * @brief SiriusXM testing class file for ProfileSettingTest.
 */
public class ProfileSettingTest {

    /**
     * Test variable.
     */
    ProfileSetting profileSetting = new ProfileSetting();

    /**
     * @brief Test method.
     */
    @Test
    public void testIsValidTuneStart() throws Exception {
        boolean result = profileSetting.isValidTuneStart();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testIsValidFamilySafe() throws Exception {
        boolean result = profileSetting.isValidFamilySafe();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testIsValidArtistSongAlert() throws Exception {
        boolean result = profileSetting.isValidArtistSongAlert();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testIsValidSportsAlert() throws Exception {
        boolean result = profileSetting.isValidSportsAlert();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testIsValidAllAlerts() throws Exception {
        boolean result = profileSetting.isValidAllAlerts();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testSetTuneStart() throws Exception {
        profileSetting.setTuneStart(true);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testGetTuneStart() throws Exception {
        boolean result = profileSetting.getTuneStart();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testSetFamilySafe() throws Exception {
        profileSetting.setFamilySafe(true);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testGetFamilySafe() throws Exception {
        boolean result = profileSetting.getFamilySafe();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testSetArtistSongNotification() throws Exception {
        profileSetting.setArtistSongNotification(true);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testGetArtistSongNotification() throws Exception {
        boolean result = profileSetting.getArtistSongNotification();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testSetSportsAlert() throws Exception {
        profileSetting.setSportsAlert(true);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testGetSportsAlert() throws Exception {
        boolean result = profileSetting.getSportsAlert();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testSetAllNotification() throws Exception {
        profileSetting.setAllNotification(true);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testGetAllNotification() throws Exception {
        boolean result = profileSetting.getAllNotification();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test method.
     */
    @Test
    public void testToString() throws Exception {
        String result = profileSetting.toString();
        Assert.assertNotNull(result);
    }
}

