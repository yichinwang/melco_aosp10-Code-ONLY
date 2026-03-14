/*
 * @file      PresetListTest.java
 * @brief     SiriusXM testing class file for PresetListTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    jithin
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.preset;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

/**
 * @brief SiriusXM testing class file for PresetList.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PresetList.class})
public class PresetListTest {

    /**
     * Member variable to keep instance of SiriusxmChannelContent.
     */
    @Mock
    SiriusxmChannelContent mSiriusxmChannelContent;

    /**
     * Member variable to keep instance of PresetList.
     */
    PresetList presetList;

    /**
     * @brief Method which initializes mocks.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        presetList=new PresetList();
        TestUtils.setFieldValue("mSiriusxmChannelContent", presetList, mSiriusxmChannelContent);
    }

    /**
     * @brief Method to get preset list as string.
     */
    @Test
    public void testToString() {
        String result = presetList.toString();
    }

    /**
     * @brief Method to get preset list parcelable values.
     */
    @Test
    public void testDescribeContents() {
        int result = presetList.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to write preset list to parcel.
     */
    @Test
    public void testWriteToParcel() {
        presetList.writeToParcel(mock(Parcel.class), 0);
    }

    /**
     * @brief Method to test getBand.
     */
    @Test
    public void test_getBand() throws Exception {
        presetList.getBand();
    }

    /**
     * @brief Method to test setBand.
     */
    @Test
    public void test_setBand() throws Exception {
        presetList.setBand(2);
    }

    /**
     * @brief Method to test getSourceType.
     */
    @Test
    public void test_getSourceType() throws Exception {
        presetList.getSourceType();
    }

    /**
     * @brief Method to test setSourceType.
     */
    @Test
    public void test_setSourceType() throws Exception {
        presetList.setSourceType(2);
    }

    /**
     * @brief Method to test getFrequency.
     */
    @Test
    public void test_getFrequency() throws Exception {
        presetList.getFrequency();
    }

    /**
     * @brief Method to test setFrequency.
     */
    @Test
    public void test_setFrequency() throws Exception {
        presetList.setFrequency(2);
    }

    /**
     * @brief Method to test getPresetIndex.
     */
    @Test
    public void test_getPresetIndex() throws Exception {
        presetList.getPresetIndex();
    }

    /**
     * @brief Method to test setPresetIndex.
     */
    @Test
    public void test_setPresetIndex() throws Exception {
        presetList.setPresetIndex(2);
    }

    /**
     * @brief Method to test getIcon.
     */
    @Test
    public void test_getIcon() throws Exception {
        presetList.getIcon();
    }

    /**
     * @brief Method to test setIcon.
     */
    @Test
    public void test_setIcon() throws Exception {
        presetList.setIcon("");
    }

    /**
     * @brief Method to test getStationName.
     */
    @Test
    public void test_getStationName() throws Exception {
        presetList.getStationName();
    }

    /**
     * @brief Method to test setStationName.
     */
    @Test
    public void test_setStationName() throws Exception {
        presetList.setStationName("");
    }

    /**
     * @brief Method to test getGenreName.
     */
    @Test
    public void test_getGenreName() throws Exception {
        presetList.getGenreName();
    }

    /**
     * @brief Method to test setGenreName.
     */
    @Test
    public void test_setGenreName() throws Exception {
        presetList.setGenreName("");
    }

    /**
     * @brief Method to test getId.
     */
    @Test
    public void test_getId() throws Exception {
        presetList.getId();
    }

    /**
     * @brief Method to test setId.
     */
    @Test
    public void test_setId() throws Exception {
        presetList.setId(new StationIdInfo());
    }

    /**
     * @brief Method to test getChannelContent.
     */
    @Test
    public void test_getChannelContent() throws Exception {
        presetList.getChannelContent();
    }

    /**
     * @brief Method to test getPresetKey.
     */
    @Test
    public void test_getPresetKey() throws Exception {
        presetList.getPresetKey();
    }

    /**
     * @brief Method to test setPresetKey.
     */
    @Test
    public void test_setPresetKey() throws Exception {
        presetList.setPresetKey(2);
    }

    /**
     * @brief Method to test setChannelContent.
     */
    @Test
    public void test_setChannelContent() throws Exception {
        presetList.setChannelContent(new SiriusxmChannelContent());
    }
}

