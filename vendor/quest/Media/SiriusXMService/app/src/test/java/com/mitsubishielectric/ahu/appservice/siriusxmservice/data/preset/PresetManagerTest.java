/*
 * @file      PresetListTest.java
 * @brief     SiriusXM testing class file for PresetListTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    jithin
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.preset;

import android.content.Context;
import android.media.AudioManager;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief SiriusXM testing class file for PresetManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VehicleConfigManager.class, SiriusxmFactoryResetManager.class, SiriusxmServiceManager.class,
        VCByte.class})
@PowerMockListener(AnnotationEnabler.class)
public class PresetManagerTest {

    /**
     * Member variable to keep instance of SiriusxmNotifications.
     */
    @Mock
    SiriusxmNotifications mSourceNotifications;

    /**
     * Member variable to keep class context.
     */
    @Mock
    Context mContext;

    /**
     * Member variable to keep instance of AudioManager.
     */
    @Mock
    AudioManager mAudioManager;

    /**
     * Member variable to keep instance of ProfileManager.
     */
    @Mock
    ProfileManager mProfileManager;

    /**
     * Member variable to keep instance of VCByte.
     */
    @Mock
    VCByte mVCByte;

    /**
     * Member variable to keep instance of VehicleConfigManager.
     */
    @Mock
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Member variable to keep instance of SiriusxmServiceManager.
     */
    @Mock
    SiriusxmServiceManager siriusxmServiceManager;

    /**
     * Member variable to keep instance of PresetManager.
     */
    PresetManager presetManager;

    /**
     * @brief Method which initializes mocks.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmFactoryResetManager.class);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        SiriusxmFactoryResetManager siriusxmFactoryResetManager = mock
                (SiriusxmFactoryResetManager.class);
        when(SiriusxmServiceManager.getInstance()).thenReturn(siriusxmServiceManager);
        when(SiriusxmFactoryResetManager.getInstance()).thenReturn(siriusxmFactoryResetManager);
        presetManager = new PresetManager(mSourceNotifications, mProfileManager);
        TestUtils.setFieldValue("mAudioManager", presetManager, mAudioManager);
        TestUtils.setFieldValue("mProfileManager", presetManager, mProfileManager);
    }

    /**
     * @brief Method to get preset list when source is SXM.
     */
    @Test
    public void testGetPresetListForSXM() {
        List<PresetList> parsePresetList = new ArrayList<>();
        PresetList presetList = new PresetList();
        presetList.setId(new StationIdInfo());
        presetList.setBand(0);
        presetList.setChannelContent(new SiriusxmChannelContent());
        presetList.setFrequency(101);
        presetList.setPresetIndex(25);
        presetList.setSourceType(1);
        parsePresetList.add(presetList);
        when(mProfileManager.getPresetList()).thenReturn(parsePresetList);
        Assert.assertEquals(presetManager.getPresetList().get(0).getSourceType(),
                SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        when(mProfileManager.getPresetList()).thenReturn(null);
        presetManager.getPresetList();
    }

    /**
     * @brief Method to get preset list when source is Radio.
     */
    @Test
    public void testGetPresetListForRadio() {
        List<PresetList> parsePresetList = new ArrayList<>();
        PresetList presetList = new PresetList();
        presetList.setId(new StationIdInfo());
        presetList.setBand(0);
        presetList.setChannelContent(new SiriusxmChannelContent());
        presetList.setFrequency(101);
        presetList.setPresetIndex(25);
        presetList.setSourceType(0);
        parsePresetList.add(presetList);
        when(mProfileManager.getPresetList()).thenReturn(parsePresetList);
        SiriusxmPresetInfo presetInfo1 = new SiriusxmPresetInfo();
        presetInfo1.setSourceType(parsePresetList.get(0).getSourceType());
        Assert.assertEquals(presetManager.getPresetList().get(0).getSourceType(),
                SiriusxmConstants.PRESET_SOURCE_RADIO);
    }

    /**
     * @brief Method to get preset list when source is invalid.
     */
    @Test
    public void testGetPresetListForInvalid() {
        List<PresetList> parsePresetList = new ArrayList<>();
        PresetList presetList = new PresetList();
        presetList.setId(new StationIdInfo());
        presetList.setBand(0);
        presetList.setChannelContent(new SiriusxmChannelContent());
        presetList.setFrequency(101);
        presetList.setPresetIndex(25);
        presetList.setSourceType(-1);
        parsePresetList.add(presetList);
        when(mProfileManager.getPresetList()).thenReturn(parsePresetList);
        SiriusxmPresetInfo presetInfo1 = new SiriusxmPresetInfo();
        presetInfo1.setSourceType(parsePresetList.get(0).getSourceType());
        Assert.assertEquals(presetManager.getPresetList().get(0).getSourceType(),
                SiriusxmConstants.INVALID_INDEX);
    }

    /**
     * @brief Method to store preset data.
     * @throws Exception Throws Json exception.
     */
    @Test
    public void testStorePreset() throws Exception {
        when(mProfileManager.createMixedPresetJsonData(Collections.emptyList())).thenReturn
                ("createMixedPresetJsonDataResponse");
        when(mProfileManager.getPresetList()).thenReturn(Collections.emptyList());

        int result = presetManager.storePreset(0, 0);
        Assert.assertEquals(0, result);
        when(SiriusxmServiceManager.getInstance().storePresetInEmma(0, 0)).thenReturn(1);
        presetManager.storePreset(0,0);
    }

    /**
     * @brief Method to delete preset values.
     * @throws Exception Throws Json exception.
     */
    @Test
    public void testDeletePreset() throws Exception {
        when(mProfileManager.createMixedPresetJsonData(Collections.emptyList())).thenReturn
                ("createMixedPresetJsonDataResponse");
        when(mProfileManager.getPresetList()).thenReturn(Collections.emptyList());

        int result = presetManager.deletePreset(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to get preset list visible items when source is SXM.
     */
    @Test
    public void testGetPresetListVisibleItems_SXM() {
        List<PresetList> parsePresetList = new ArrayList<>();
        PresetList presetList = new PresetList();
        presetList.setId(new StationIdInfo());
        presetList.setBand(0);
        presetList.setChannelContent(new SiriusxmChannelContent());
        presetList.setFrequency(101);
        presetList.setPresetIndex(25);
        presetList.setSourceType(1);
        parsePresetList.add(presetList);
        when(mProfileManager.getPresetList()).thenReturn(parsePresetList);
        SiriusxmPresetInfo presetInfo1 = new SiriusxmPresetInfo();
        presetInfo1.setSourceType(parsePresetList.get(0).getSourceType());
        Assert.assertEquals(presetManager.getPresetListVisibleItems(1).get(0).getSourceType(),
                SiriusxmConstants.PRESET_SOURCE_SIRIUS);
    }

    /**
     * @brief Method to get preset list visible items when source is Radio.
     */
    @Test
    public void testGetPresetListVisibleItemsForRadio() {
        List<PresetList> parsePresetList = new ArrayList<>();
        PresetList presetList = new PresetList();
        presetList.setId(new StationIdInfo());
        presetList.setBand(0);
        presetList.setChannelContent(new SiriusxmChannelContent());
        presetList.setFrequency(101);
        presetList.setPresetIndex(25);
        presetList.setSourceType(0);
        parsePresetList.add(presetList);
        when(mProfileManager.getPresetList()).thenReturn(parsePresetList);
        SiriusxmPresetInfo presetInfo1 = new SiriusxmPresetInfo();
        presetInfo1.setSourceType(parsePresetList.get(0).getSourceType());
        Assert.assertEquals(presetManager.getPresetListVisibleItems(1).get(0).getSourceType(),
                SiriusxmConstants.PRESET_SOURCE_RADIO);
    }

    /**
     * @brief Method to get preset list visible items when source is invalid.
     */
    @Test
    public void testGetPresetListVisibleItemsForInvalid() {
        List<PresetList> parsePresetList = new ArrayList<>();
        PresetList presetList = new PresetList();
        presetList.setId(new StationIdInfo());
        presetList.setBand(0);
        presetList.setChannelContent(new SiriusxmChannelContent());
        presetList.setFrequency(101);
        presetList.setPresetIndex(25);
        presetList.setSourceType(-1);
        parsePresetList.add(presetList);
        when(mProfileManager.getPresetList()).thenReturn(parsePresetList);
        SiriusxmPresetInfo presetInfo1 = new SiriusxmPresetInfo();
        presetInfo1.setSourceType(parsePresetList.get(0).getSourceType());
        Assert.assertEquals(presetManager.getPresetListVisibleItems(1).get(0).getSourceType(),
                SiriusxmConstants.INVALID_INDEX);
    }

    /**
     * @brief Method to test loadCurrentProfile.
     */
    @Test
    public void testLoadCurrentProfile() throws Exception {
        presetManager.loadCurrentProfile();
    }
}

