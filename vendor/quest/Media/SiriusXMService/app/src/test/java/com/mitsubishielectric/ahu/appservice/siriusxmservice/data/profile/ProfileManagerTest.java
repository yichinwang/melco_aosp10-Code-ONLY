/*
 * @file      ProfileManagerTest.java
 * @brief     SiriusXM profile manager testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile;


import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone.DeviceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for ProfileManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ProfileManager.class,
        ProfileManager.class,ContentValues.class,Uri.class,
        ProfileManager.class,SiriusxmFactoryResetManager.class,IDeviceManagerService.class})
public class ProfileManagerTest {

    /**
     * Member variable for keeping the SiriusxmFrameWorkInterface instance
     */
    ProfileManager mProfileManager;

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the Context instance
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the IPersonalAccountVehicleInterface instance
     */
    @Mock
    IPersonalAccountVehicleInterface mPersonalAccountVehicleInterface;

    /**
     * Member variable for keeping the IPersonalAccountUtilInterface instance
     */
    @Mock
    IPersonalAccountUtilInterface mPersonalAccountUtilInterface;

    /**
     * Member variable for keeping the instance of array list for the preset list.
     */
    @Mock
    private ArrayList<PresetList> mPresetArrayList;

    /**
     * @brief Method which initializes mocks.
     * @throws Exception Throws exception.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmFactoryResetManager.class);
        PowerMockito.mockStatic(IDeviceManagerService.class);
        Class clazz = Whitebox.getInnerClassType(DeviceManager.class, "DeviceManagerConnection");
        Constructor constructor = Whitebox.getConstructor(clazz, DeviceManager.class);
        SiriusxmFactoryResetManager siriusxmFactoryResetManager = mock
                (SiriusxmFactoryResetManager.class);
        PowerMockito.when(SiriusxmFactoryResetManager.getInstance()).thenReturn(siriusxmFactoryResetManager);
        mProfileManager = new ProfileManager(mContext);
        TestUtils.setFieldValue("mDeviceManagerService", mProfileManager, mSiriusxmServiceManager);
    }

    /**
     * @brief Method to test loadCurrentProfile.
     */
    @Test
    public void testLoadCurrentProfile() throws Exception {
        mSiriusxmServiceManager.getInstance();
        mProfileManager.loadCurrentProfile();
    }

    /**
     * @brief Method to test getAccountId.
     */
    @Test
    public void testGetAccountId() throws Exception {
        Whitebox.setInternalState(mProfileManager,"mPersonalAccountUtilInterface",mPersonalAccountUtilInterface);
        mProfileManager.getAccountId();
    }

    /**
     * @brief Method to test onAccountLoaded
     */
    @Test
    public void testOnAccountLoaded() throws Exception {
        mProfileManager.onAccountLoaded();
    }

    /**
     * @brief Method to test getPresetData
     */
    @Test
    public void testSavePresetData() throws Exception {
        mProfileManager.savePresetData("string",1);
    }

    /**
     * @brief Method to test getPresetData
     */
    @Test
    public void testGetPresetData() throws Exception {
        mProfileManager.getPresetData();
    }

    /**
     * @brief Method to test onAccountLoaded
     */
    @Test
    public void testGetPresetWithId() {
        mProfileManager.getPresetWithId(1);
    }

    /**
     * @brief Method to test onAccountLoaded
     */
    @Test
    public void testGetIsPresetDefault() throws Exception {
        mProfileManager.getPresetList();
    }

    /**
     * @brief Method to test onAccountLoaded
     */
    @Test
    public void testGenerateOemId() throws Exception {
        mProfileManager.generateOemId();
    }

    /**
     * @brief Method to test storeDefaultValuestoPersonalAccount.
     */
    @Test
    public void testStoreDefaultValuestoPersonalAccount() throws Exception {
        Whitebox.setInternalState(mProfileManager,"mPresetArrayList",mPresetArrayList);
        mProfileManager.storeDefaultValuestoPersonalAccount();
    }

    /**
     * @brief Method to test bindServices.
     */
    @Test
    public void testBindServices() throws Exception {
        mProfileManager.bindServices();
    }

    /**
     * @brief Method to test setDefaultPresetList.
     */
    @Test
    public void testSetDefaultPresetList() throws Exception {
        List<SiriusxmPresetInfo> siriusxmPresetInfos = new ArrayList<>();
        SiriusxmPresetInfo siriusxmPresetInfo = mock(SiriusxmPresetInfo.class);
        siriusxmPresetInfos.add(siriusxmPresetInfo);

        mProfileManager.setDefaultPresetList(siriusxmPresetInfos,1);
    }

    /**
     * @brief Method to test saveProfileGupId.
     */
    @Test (expected = NullPointerException.class)
    public void testSaveProfileOemId() throws Exception {
        ContentValues contentValues = mock(ContentValues.class);
        ContentResolver contentResolver = mock(ContentResolver.class);
        Uri uri = mock(Uri.class);
        String url = "content://" + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + SiriusxmConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        PowerMockito.mockStatic(ContentValues.class);
        PowerMockito.mockStatic(Uri.class);
        PowerMockito.whenNew(Uri.class)
                .withNoArguments()
                .thenReturn(uri);
        PowerMockito.whenNew(ContentValues.class)
                .withNoArguments()
                .thenReturn(contentValues);
        when(Uri.parse(url)).thenReturn(uri);
        when(mContext.getContentResolver()).thenReturn(contentResolver);
        mProfileManager.saveOemId("oemId");
    }

    /**
     * @brief Method to test saveProfileGupId.
     */
    @Test
    public void testgetProfileOemId() throws Exception {
        mProfileManager.getOemId();
    }

    /**
     * @brief Method to test getOriginalPresetData.
     */
    @Test
    public void testGetOriginalPresetData() throws Exception {
        mProfileManager.getOriginalPresetData();
    }

    /**
     * @brief Method to test saveProfileGupId.
     */
    @Test
    public void testisKeepCurrent() throws Exception {
        mProfileManager.isKeepCurrent();
    }

    /**
     * @brief Method to test saveProfileGupId.
     */
    @Test
    public void testisPaInitialised() throws Exception {
        mProfileManager.isPaInitialised();
    }


    /**
     * @brief Method to test setIsPresetDefault.
     */
    @Test
    public void testSetIsPresetDefault() throws Exception {
        mProfileManager.setIsPresetDefault(true);
    }

    /**
     * @brief Method to test createMixedPresetJsonData.
     */
    @Test
    public void testCreateMixedPresetJsonData() throws Exception {
        List<PresetList> presetLists = new ArrayList<>();
        PresetList presetList1 = mock(PresetList.class);
        presetLists.add(presetList1);
        mProfileManager.createMixedPresetJsonData(presetLists);
    }

    /**
     * @brief Method to test parseMixedPresetJsonData.
     */
    @Test
    public void test_parseMixedPresetJsonData() throws Exception {
        mProfileManager.parseMixedPresetJsonData("presetData");
    }

    /**
     * @brief Method to test parseMixedPresetForPresetAdvance.
     */
    @Test
    public void test_parseMixedPresetForPresetAdvance() throws Exception {
        mProfileManager.parseMixedPresetForPresetAdvance("presetData");
    }

    /**
     * @brief Method to test setPresetData.
     */
    @Test
    public void test_setPresetData() throws Exception {
        List<PresetList> parsePresetList = mock(List.class);
        Whitebox.invokeMethod(mProfileManager, "setPresetData", parsePresetList);
    }

    /**
     * @brief Method to test convertToPreset.
     */
    @Test
    public void test_convertToPreset() throws Exception {
        SiriusxmPresetInfo info = mock(SiriusxmPresetInfo.class);
        Whitebox.invokeMethod(mProfileManager, "convertToPreset", info);
    }

    /**
     * @brief Method to test parseSiriusxmContent.
     */
    @Test
    public void test_parseSiriusxmContent() throws Exception {
        SiriusxmChannelContent channelContent = mock(SiriusxmChannelContent.class);
        Whitebox.invokeMethod(mProfileManager, "parseSiriusxmContent", channelContent);
    }

    /**
     * @brief Method to test updateProfileNameAndPreference.
     */
    @Test
    public void test_updateProfileNameAndPreference() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "updateProfileNameAndPreference");
    }

    /**
     * @brief Method to test validateProfilePropertyChangeFromCloud.
     */
    @Test
    public void test_validateProfilePropertyChangeFromCloud() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "validateProfilePropertyChangeFromCloud","profilePropertyData");
    }

    /**
     * @brief Method to test storeCurrentPresetData.
     */
    @Test
    public void test_storeCurrentPresetData() throws Exception {
        List<PresetList> presetList = mock(List.class);
        Whitebox.invokeMethod(mProfileManager, "storeCurrentPresetData", presetList);
    }

    /**
     * @brief Method to test setDefaultPreset.
     */
    @Test
    public void test_setDefaultPreset() throws Exception {
        Whitebox.invokeMethod(mProfileManager, "setDefaultPreset", "isPresetDefault");
    }

    /**
     * @brief Method to test setDefaultValues.
     */
    @Test
    public void test_setDefaultValues() throws Exception {
        List<PresetList> presetList = mock(List.class);
        JSONObject presetObj = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "setDefaultValues", 1,presetList,presetObj);
    }

    /**
     * @brief Method to test setPresetSourceSirius.
     */
    @Test
    public void test_setPresetSourceSirius() throws Exception {
        List<PresetList> presetList = mock(List.class);
        JSONObject presetObj = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "setPresetSourceSirius", 1,presetList,presetObj);
    }

    /**
     * @brief Method to test parseJsonToPresetList.
     */
    @Test
    public void test_parseJsonToPresetList() throws Exception {
        JSONObject jsonObject = mock(JSONObject.class);
        List<PresetList> fullPresetList = mock(List.class);
        Whitebox.invokeMethod(mProfileManager, "parseJsonToPresetList", jsonObject,fullPresetList);
    }

    /**
     * @brief Method to test setSiriusDefaultPresetList.
     */
    @Test
    public void test_setSiriusDefaultPresetList() throws Exception {
        JSONObject obj = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "setSiriusDefaultPresetList", obj);
    }

    /**
     * @brief Method to test handlePresetSourceType.
     */
    @Test
    public void test_handlePresetSourceType() throws Exception {
        JSONObject obj = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "handlePresetSourceType", obj);
    }

    /**
     * @brief Method to test setSiriusPresetListInfo.
     */
    @Test
    public void test_setSiriusPresetListInfo() throws Exception {
        JSONObject obj = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "setSiriusPresetListInfo", obj);
    }

    /**
     * @brief Method to test invalidJsonDataParse.
     */
    @Test
    public void test_invalidJsonDataParse() throws Exception {
        JSONObject obj = mock(JSONObject.class);
        Whitebox.invokeMethod(mProfileManager, "invalidJsonDataParse", obj);
    }

    /**
     * @brief Method to test setChannelContent.
     */
    @Test
    public void test_setChannelContent() throws Exception {
        List<PresetList> presetList = mock(List.class);
        Whitebox.invokeMethod(mProfileManager, "setChannelContent", presetList, 1);
    }
}
