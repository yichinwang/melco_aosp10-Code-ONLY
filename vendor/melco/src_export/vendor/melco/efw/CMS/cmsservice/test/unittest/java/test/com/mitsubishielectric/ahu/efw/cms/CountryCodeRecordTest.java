/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.CountryCodeTableSpecialValues.*;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_ANDROID_AUTO_2_4_GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_ANDROID_AUTO_5GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARPLAY_2_4GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARPLAY_5GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_MODE_NONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_INVALID;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;

import org.junit.Assert;
import org.junit.Test;

public class CountryCodeRecordTest {

    @Test
    public void testCreateCountryCodeRecord() {
        CountryCodeRecord countryCodeRecord = new CountryCodeRecord(0,"00",-1,0, -1,0);
        Assert.assertNotNull(countryCodeRecord);
        Assert.assertEquals(0, countryCodeRecord.getId());
        Assert.assertEquals("00", countryCodeRecord.getISO());
        Assert.assertEquals(WIFI_CARPLAY_5GHZ|WIFI_CARPLAY_2_4GHZ, countryCodeRecord.getAvailableModes());
    }

    @Test
    public void testCreateCountryCodeRecordForCarPlay() {
        CountryCodeRecord countryCodeRecord = new CountryCodeRecord(1,"US",-1,116, -1,-1);
        Assert.assertEquals(WIFI_CARPLAY_5GHZ, countryCodeRecord.getAvailableModes());
    }

    @Test
    public void  testCreateCountryCodeRecordForAndroidAuto() {
        CountryCodeRecord countryCodeRecord = new CountryCodeRecord(2,"US",11,-1, -1, -1);
        Assert.assertEquals(WIFI_ANDROID_AUTO_5GHZ, countryCodeRecord.getAvailableModes());
    }

    @Test
    public void testMultipleModes() {
        CountryCodeRecord countryCodeRecord = new CountryCodeRecord(3,"BA",11,12, -1, -1);
        int modes = countryCodeRecord.getAvailableModes();
        Assert.assertEquals(WIFI_ANDROID_AUTO_5GHZ | WIFI_CARPLAY_5GHZ, modes);
        CountryCodeRecord ccr = new CountryCodeRecord(3, "UA", 36,116, 0,0);
        Assert.assertEquals(WIFI_CARPLAY_5GHZ
                |WIFI_ANDROID_AUTO_5GHZ
                |WIFI_CARPLAY_2_4GHZ
                |WIFI_ANDROID_AUTO_2_4_GHZ, ccr.getAvailableModes());
    }

    @Test
    public void testBand() {
        CountryCodeRecord countryCodeRecord = new CountryCodeRecord(3,"BA",11,12, 0,56);
        Assert.assertEquals(11, countryCodeRecord.getBand(CAP_WIFI_ANDROIDAUTO, Constants.WIFI_5HGZ_BAND));
        Assert.assertEquals(12, countryCodeRecord.getBand(CAP_WIFI_CARPLAY, Constants.WIFI_5HGZ_BAND));
        Assert.assertEquals(0, countryCodeRecord.getBand(CAP_WIFI_ANDROIDAUTO, Constants.WIFI_2HGZ_BAND));
        Assert.assertEquals(56, countryCodeRecord.getBand(CAP_WIFI_CARPLAY, Constants.WIFI_2HGZ_BAND));
        Assert.assertEquals(MODE_NOT_SUPPORTED, countryCodeRecord.getBand(CAP_INVALID, Constants.WIFI_2HGZ_BAND));
        Assert.assertEquals(MODE_NOT_SUPPORTED, countryCodeRecord.getBand(CAP_WIFI_CARPLAY, -1));
    }

    @Test
    public void testBinaryGetter() {
        CountryCodeRecord countryCodeRecord = new CountryCodeRecord(3, "BA", 1, 0, 44, 0);
        Assert.assertTrue(countryCodeRecord.isModeSupported(WIFI_ANDROID_AUTO_5GHZ));
        Assert.assertTrue(countryCodeRecord.isModeSupported(WIFI_ANDROID_AUTO_2_4_GHZ));
        Assert.assertTrue(countryCodeRecord.isModeSupported(WIFI_CARPLAY_5GHZ));
        Assert.assertTrue(countryCodeRecord.isModeSupported(WIFI_CARPLAY_2_4GHZ));
        Assert.assertFalse(countryCodeRecord.isModeSupported(WIFI_MODE_NONE));
    }

    @Test
    public void testBinaryGetterEqualsModeNotSupported() {
        CountryCodeRecord countryCodeRecord = new CountryCodeRecord(3, "BA", MODE_NOT_SUPPORTED,
                MODE_NOT_SUPPORTED, MODE_NOT_SUPPORTED, MODE_NOT_SUPPORTED);
        Assert.assertEquals(false, countryCodeRecord.isModeSupported(WIFI_ANDROID_AUTO_5GHZ));
        Assert.assertEquals(false, countryCodeRecord.isModeSupported(WIFI_ANDROID_AUTO_2_4_GHZ));
        Assert.assertEquals(false, countryCodeRecord.isModeSupported(WIFI_CARPLAY_5GHZ));
        Assert.assertEquals(false, countryCodeRecord.isModeSupported(WIFI_CARPLAY_2_4GHZ));
    }

    @Test
    public void testBandGetter() {
        CountryCodeRecord countryCodeRecord = new CountryCodeRecord(3,"BA",1,0, 44, 0);
        Assert.assertEquals(1, countryCodeRecord.getModeBand(WIFI_ANDROID_AUTO_5GHZ));
        Assert.assertEquals(0, countryCodeRecord.getModeBand(WIFI_CARPLAY_5GHZ));
        Assert.assertEquals(44, countryCodeRecord.getModeBand(WIFI_ANDROID_AUTO_2_4_GHZ));
        Assert.assertEquals(0, countryCodeRecord.getModeBand(WIFI_CARPLAY_2_4GHZ));
    }
}
