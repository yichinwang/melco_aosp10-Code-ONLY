/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaprofileservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.core.MockRepository;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest(value = {
        MLog.class},
        fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.appservice.fcaprofileservice.ProfilesDataStorageManager*"})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ProfilesDataStorageManagerTest {

    private static final String EMPTY_STRING = "";
    private static final String DATA_FOLDER_NAME = "data";
    private static final String FOLDER_NAME_PROFILE = "data/vendor/profile_data_storage/";
    private static final String PROFILE_FILE_NAME = "profileTest";
    private static final String PROFILE_FILE_NAME_ADDITIONAL = "profileTestAdditional";
    private static final String TEST_KEY_NAME_UNKNOWN = "someKey";
    private static final String TEST_VALUE_NAME_UNKNOWN = "someValue";
    private static final String TEST_KEY_NAME_UNKNOWN_ADDITIONAL = "someKeyAdditional";
    private static final String TEST_VALUE_NAME_UNKNOWN_ADDITIONAL = "someValueAdditional";

    private static final String PROFILE_DATA_STORAGE = "{\"" + TEST_KEY_NAME_UNKNOWN + "\":\""
            + TEST_VALUE_NAME_UNKNOWN + "\"}";

    private static final String DELETE_METHOD_EXCEPTION = "delete";
    private static final String READ_ALL_BYTES_METHOD_EXCEPTION = "readAllBytes";
    private static final String WRITE_METHOD_EXCEPTION = "write";

    private ProfilesDataStorageManager mProfilesDataStorageManagerInstance;

    @Before
    public void setup() {
        mockStatic(MLog.class);

        mProfilesDataStorageManagerInstance = ProfilesDataStorageManager.getInstance();

        makeProfileDataFolder();
    }

    @After
    public void removeDataFolder() {
        recursivelyRemoveDataFolder(new File(DATA_FOLDER_NAME));
    }

    private Map<String, String> createProfileDataMap(String key, String value) {
        Map<String, String> outMap = new HashMap<>();
        outMap.put(key, value);
        return outMap;
    }

    private void makeProfileDataFolder() {
        File fileDir = new File(FOLDER_NAME_PROFILE);
        fileDir.mkdirs();
    }

    private void writeProfileDataFile(String profileData, String profileFileName)
            throws Exception {
        Files.write(Paths.get(FOLDER_NAME_PROFILE + profileFileName), profileData.getBytes(),
                    StandardOpenOption.WRITE,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
    }

    private void recursivelyRemoveDataFolder(File path) {
        File[] allContents = path.listFiles();
        if (allContents != null) {
            for (File file : allContents) {
                recursivelyRemoveDataFolder(file);
            }
        }
        path.delete();
    }

    private void mockFileClassException(String methodException) throws Exception {
        mockStatic(Files.class);
        PowerMockito.doThrow(new IOException()).when(Files.class);
        switch (methodException) {
            case DELETE_METHOD_EXCEPTION:
                Files.delete(any());
                break;
            case READ_ALL_BYTES_METHOD_EXCEPTION:
                Files.readAllBytes(any());
                break;
            case WRITE_METHOD_EXCEPTION:
                Files.write(any(), any(byte[].class), any());
                break;
            default:
                break;
        }
    }

    private Path getProfileCachePath() {
        return Paths.get(FOLDER_NAME_PROFILE + PROFILE_FILE_NAME);
    }

    /*****************************
     * writeCachedProfileDataTest
     */
    @Test
    public void REF_29593_UT_001_writeCachedProfileDataTest_profileNotExist() {
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(PROFILE_FILE_NAME,
                profileDataMap);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertEquals(profileDataMap, receivedProfileDataMap);
    }

    @Test
    public void REF_29593_UT_002_writeCachedProfileDataTest_profileExistsEmpty() throws Exception {
        writeProfileDataFile(EMPTY_STRING, PROFILE_FILE_NAME);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(PROFILE_FILE_NAME,
                profileDataMap);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertEquals(profileDataMap, receivedProfileDataMap);
    }

    @Test
    public void REF_29593_UT_003_writeCachedProfileDataTest_twiceSameProfileDataMap()
            throws Exception {
        writeProfileDataFile(EMPTY_STRING, PROFILE_FILE_NAME);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);

        mProfilesDataStorageManagerInstance.writeCachedProfileData(PROFILE_FILE_NAME,
                profileDataMap);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(PROFILE_FILE_NAME,
                profileDataMap);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertEquals(profileDataMap, receivedProfileDataMap);
    }

    @Test
    public void REF_29593_UT_004_writeCachedProfileDataTest_twiceDifferentProfileDataMap()
            throws Exception {
        writeProfileDataFile(EMPTY_STRING, PROFILE_FILE_NAME);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        Map<String, String> additionalProfileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN_ADDITIONAL, TEST_VALUE_NAME_UNKNOWN_ADDITIONAL);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(PROFILE_FILE_NAME,
                profileDataMap);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(PROFILE_FILE_NAME,
                additionalProfileDataMap);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        Map<String, String> expectedProfileDataMap = new HashMap<>();
        expectedProfileDataMap.putAll(profileDataMap);
        expectedProfileDataMap.putAll(additionalProfileDataMap);

        assertEquals(expectedProfileDataMap, receivedProfileDataMap);
    }

    @Test
    public void REF_29593_UT_005_writeCachedProfileDataTest_cachedDataNotEmpty() throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        Map<String, String> additionalProfileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN_ADDITIONAL, TEST_VALUE_NAME_UNKNOWN_ADDITIONAL);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(PROFILE_FILE_NAME,
                additionalProfileDataMap);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        Map<String, String> expectedProfileDataMap = new HashMap<>();
        expectedProfileDataMap.putAll(profileDataMap);
        expectedProfileDataMap.putAll(additionalProfileDataMap);

        assertEquals(expectedProfileDataMap, receivedProfileDataMap);
    }

    @Test
    public void REF_29593_UT_006_writeCachedProfileDataTest_emptyProfileId() throws Exception {
        writeProfileDataFile(EMPTY_STRING, PROFILE_FILE_NAME);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(EMPTY_STRING,
                profileDataMap);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertTrue(receivedProfileDataMap.isEmpty());
    }

    @Test
    public void REF_29593_UT_007_writeCachedProfileDataTest_emptyProfileData() throws Exception {
        writeProfileDataFile(EMPTY_STRING, PROFILE_FILE_NAME);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(PROFILE_FILE_NAME,
                new HashMap<>());

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertTrue(receivedProfileDataMap.isEmpty());
    }

    @Test
    public void REF_29593_UT_008_writeCachedProfileDataTest_emptyProfileIdProfileData()
            throws Exception {
        writeProfileDataFile(EMPTY_STRING, PROFILE_FILE_NAME);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(EMPTY_STRING,
                new HashMap<>());

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertTrue(receivedProfileDataMap.isEmpty());
    }

    @Test
    public void REF_29593_UT_009_writeCachedProfileDataTest_emptyProfileIdWithCachedData()
            throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        Map<String, String> expectedProfileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        Map<String, String> additionalProfileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN_ADDITIONAL, TEST_VALUE_NAME_UNKNOWN_ADDITIONAL);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(EMPTY_STRING,
                additionalProfileDataMap);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertEquals(expectedProfileDataMap, receivedProfileDataMap);
    }

    @Test
    public void REF_29593_UT_010_writeCachedProfileDataTest_emptyProfileDataWithCachedData()
            throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        Map<String, String> expectedProfileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(PROFILE_FILE_NAME,
                new HashMap<>());

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertEquals(expectedProfileDataMap, receivedProfileDataMap);
    }

    @Test
    public void REF_29593_UT_011_writeCachedProfileDataTest_emptyProfileIdAndDataWithCachedData()
            throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        Map<String, String> expectedProfileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        mProfilesDataStorageManagerInstance.writeCachedProfileData(EMPTY_STRING,
                new HashMap<>());

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertEquals(expectedProfileDataMap, receivedProfileDataMap);
    }

    @Test
    public void REF_29593_UT_012_writeCachedProfileDataTest_throwIOException() throws Exception {
        writeProfileDataFile(EMPTY_STRING, PROFILE_FILE_NAME);

        ProfilesDataStorageManager profilesDataStorageManagerSpy = spy(
                mProfilesDataStorageManagerInstance);
        doReturn(new HashMap<>()).when(profilesDataStorageManagerSpy).readCachedProfileData(any());

        mockFileClassException(WRITE_METHOD_EXCEPTION);

        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        profilesDataStorageManagerSpy.writeCachedProfileData(PROFILE_FILE_NAME, profileDataMap);

        MockRepository.remove(Files.class);
        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertTrue(receivedProfileDataMap.isEmpty());
    }

    /*****************************
     * readCachedProfileData
     */
    @Test
    public void REF_29593_UT_013_readCachedProfileDataTest_profileNotExist() {
        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertTrue(receivedProfileDataMap.isEmpty());
    }

    @Test
    public void REF_29593_UT_014_readCachedProfileDataTest_profileExists() throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertEquals(profileDataMap, receivedProfileDataMap);
    }

    @Test
    public void REF_29593_UT_015_readCachedProfileDataTest_emptyProfileId() throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(EMPTY_STRING);

        assertTrue(receivedProfileDataMap.isEmpty());
    }

    @Test
    public void REF_29593_UT_016_readCachedProfileDataTest_throwIOException() throws Exception {
        writeProfileDataFile(EMPTY_STRING, PROFILE_FILE_NAME);
        mockFileClassException(READ_ALL_BYTES_METHOD_EXCEPTION);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertTrue(receivedProfileDataMap.isEmpty());
    }

    @Test
    public void REF_29593_UT_017_readCachedProfileDataTest_throwJSONException() throws Exception {
        writeProfileDataFile(EMPTY_STRING, PROFILE_FILE_NAME);
        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertTrue(receivedProfileDataMap.isEmpty());
    }

    /*****************************
     * removeCachedProfileData
     */
    @Test
    public void REF_29593_UT_018_removeCachedProfileDataTest_profileNotExist() {
        mProfilesDataStorageManagerInstance.removeCachedProfileData(PROFILE_FILE_NAME);

        assertFalse(getProfileCachePath().toFile().exists());
    }

    @Test
    public void REF_29593_UT_019_removeCachedProfileDataTest_profileExists() throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);

        mProfilesDataStorageManagerInstance.removeCachedProfileData(PROFILE_FILE_NAME);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertTrue(receivedProfileDataMap.isEmpty());
        assertFalse(getProfileCachePath().toFile().exists());
    }

    @Test
    public void REF_29593_UT_020_removeCachedProfileDataTest_emptyProfileId() throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        mProfilesDataStorageManagerInstance.removeCachedProfileData(EMPTY_STRING);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertEquals(profileDataMap, receivedProfileDataMap);
        assertTrue(getProfileCachePath().toFile().exists());
    }

    @Test
    public void REF_29593_UT_021_removeCachedProfileDataTest_throwIOException() throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        mockFileClassException(DELETE_METHOD_EXCEPTION);

        mProfilesDataStorageManagerInstance.removeCachedProfileData(PROFILE_FILE_NAME);
        MockRepository.remove(Files.class);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);

        assertEquals(profileDataMap, receivedProfileDataMap);
        assertTrue(getProfileCachePath().toFile().exists());
    }

    /*****************************
     * removeAllCachedData
     */
    @Test
    public void REF_29593_UT_022_removeAllCachedDataTest() throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME_ADDITIONAL);

        mProfilesDataStorageManagerInstance.removeAllCachedData();

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);
        Map<String, String> receivedAdditionalProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(
                        PROFILE_FILE_NAME_ADDITIONAL);

        assertTrue(receivedProfileDataMap.isEmpty());
        assertTrue(receivedAdditionalProfileDataMap.isEmpty());
        assertFalse(getProfileCachePath().toFile().exists());
    }

    @Test
    public void REF_29593_UT_023_removeAllCachedDataTest_throwIOException() throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME_ADDITIONAL);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);
        mockFileClassException(DELETE_METHOD_EXCEPTION);

        mProfilesDataStorageManagerInstance.removeAllCachedData();
        MockRepository.remove(Files.class);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);
        Map<String, String> receivedAdditionalProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(
                        PROFILE_FILE_NAME_ADDITIONAL);

        assertEquals(profileDataMap, receivedProfileDataMap);
        assertEquals(profileDataMap, receivedAdditionalProfileDataMap);
        assertTrue(getProfileCachePath().toFile().exists());
    }

    /*****************************
     * updateCurrentProfilesList
     */
    @Test
    public void REF_29593_UT_024_updateCurrentProfilesListTest() throws Exception {
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME);
        writeProfileDataFile(PROFILE_DATA_STORAGE, PROFILE_FILE_NAME_ADDITIONAL);
        Map<String, String> profileDataMap = createProfileDataMap(
                TEST_KEY_NAME_UNKNOWN, TEST_VALUE_NAME_UNKNOWN);

        List<String> profileList = new ArrayList<String>();
        profileList.add(PROFILE_FILE_NAME);

        mProfilesDataStorageManagerInstance.updateCurrentProfilesList(profileList);

        Map<String, String> receivedProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(PROFILE_FILE_NAME);
        Map<String, String> receivedAdditionalProfileDataMap =
                mProfilesDataStorageManagerInstance.readCachedProfileData(
                        PROFILE_FILE_NAME_ADDITIONAL);

        assertEquals(profileDataMap, receivedProfileDataMap);
        assertTrue(receivedAdditionalProfileDataMap.isEmpty());
    }
 }
