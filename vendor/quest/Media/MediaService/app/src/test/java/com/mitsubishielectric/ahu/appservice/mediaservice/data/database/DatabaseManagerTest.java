/**
 * @file        DatabaseManagerTest.java
 * @brief       This file contains the Junit test cases for DatabaseManagerTest class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Shaik Adeem Farhan
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.database;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * @brief Class contains the JUnit test cases for DatabaseManagerTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({DatabaseManager.class, LogUtility.class})
public class DatabaseManagerTest {

    /**
     * Instance of DatabaseManager
     */
    private DatabaseManager mDatabaseManager;

    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of MediaServiceDatabase
     */
    @Mock
    private MediaServiceDatabase mMediaServiceDatabase;

    /**
     * Instance of SourceState
     */
    @Mock
    private SourceState mSourceState;

    /**
     * Instance of SourceStateTable
     */
    @Mock
    private SourceStateTable mSourceStateTable;

    /**
     * Instance of DiagDataTable
     */
    @Mock
    private DiagDataTable mDiagDataTable;

    /**
     * Instance of DeviceID
     */
    private final static String mDeviceID = "AA:BB:CC:DD";

    /**
     * Instance of BrowseContext
     */
    @Mock
    private BrowseContext mBrowseContext;

    /**
     * Instance of CategoryListItem.Id
     */
    @Mock
    private CategoryListItem.Id mCategoryListItemId;

    /**
     * Instance of CategoryListItem.Id
     */
    @Mock
    private FolderFileListItem.Id mFolderFileListItemId;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in DatabaseManager class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mDatabaseManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mDatabaseManager, value);
    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        withSettings().serializable();
        MediaServiceDatabase mediaServiceDatabase = mock(MediaServiceDatabase.class);
        PowerMockito.whenNew(MediaServiceDatabase.class).withArguments(mContext).thenReturn(mediaServiceDatabase);
        mDatabaseManager = DatabaseManager.getDatabaseManager();

        when(mediaServiceDatabase.getSourceStateTable()).thenReturn(mSourceStateTable);

        when(mediaServiceDatabase.getDiagDataTable()).thenReturn(mDiagDataTable);

        when(mSourceStateTable.getSourceState(anyInt())).thenReturn(mSourceState);
        test_initDB();
    }

    /**
     * @brief Method to test initDB function
     */
    @Test
    public void test_initDB() {
        mDatabaseManager.initDb(mContext, 1);
    }

    /**
     * @brief Method to test setLastDeviceId function
     */
    @Test
    public void test_setLastDeviceId() {
        long result = mDatabaseManager.setLastDeviceId(1, mDeviceID);
        mDatabaseManager.setLastDeviceId(-1, mDeviceID);
    }

    /**
     * @brief Method to test getLastDeviceId function
     */
    @Test
    public void test_getLastDeviceID() {
        String result = mDatabaseManager.getLastDeviceId(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastDeviceId(1);
    }

    /**
     * @brief Method to test getLastFileIndex function
     */
    @Test
    public void test_getLastFileIndex() {
        long result = mDatabaseManager.getLastFileIndex(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastFileIndex(1);
    }

    /**
     * @brief Method to test setLastFileIndex function
     */
    @Test
    public void test_setLastFileIndex() {
        long result = mDatabaseManager.setLastFileIndex(1, 1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setLastFileIndex(1, 1);
    }

    /**
     * @brief Method to test getLastTimePosition function
     */
    @Test
    public void test_getLastTimePosition() {
        int result = mDatabaseManager.getLastTimePosition(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastTimePosition(1);
    }

    /**
     * @brief Method to test setLastTimePosition function
     */
    @Test
    public void test_setLastTimePosition() {
        mDatabaseManager.setLastTimePosition(1, 1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setLastTimePosition(1, 1);
    }

    /**
     * @brief Method to test getLastFileName function
     */
    @Test
    public void test_getLastFileName() {
        String result = mDatabaseManager.getLastFileName(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastFileName(1);
    }

    /**
     * @brief Method to test setLastFileName function
     */
    @Test
    public void test_setLastFileName() {
        mDatabaseManager.setLastFileName(1, "file");
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setLastFileName(1, "file");
    }

    /**
     * @brief Method to test getShuffleStatus function.
     */
    @Test
    public void test_getShuffleStatus() {
        int result = mDatabaseManager.getShuffleStatus(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getShuffleStatus(1);
    }

    /**
     * @brief Method to test setShuffleStatus function.
     */
    @Test
    public void test_setShuffleStatus() {
        long result = mDatabaseManager.setShuffleStatus(1, 1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setShuffleStatus(1, 1);
    }

    /**
     * @brief Method to test getRepeatStatus function.
     */
    @Test
    public void test_getRepeatStatus() {
        int result = mDatabaseManager.getRepeatStatus(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getRepeatStatus(1);
    }

    /**
     * @brief Method to test setRepeatStatus function.
     */
    @Test
    public void test_setRepeatStatus() {
        long result = mDatabaseManager.setRepeatStatus(1, 1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setRepeatStatus(1, 1);
    }

    /**
     * @brief Method to test getLastBrowseContext function.
     */
    @Test
    public void test_getLastBrowseContext() {
        BrowseContext result = mDatabaseManager.getLastBrowseContext(1);
        Assert.assertNotNull(result);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastBrowseContext(1);
    }

    /**
     * @brief Method to test setLastBrowseContext function.
     */
    @Test
    public void test_setLastBrowseContext() {
        long result = mDatabaseManager.setLastBrowseContext(1, mBrowseContext);
        mDatabaseManager.setLastBrowseContext(1, null);
    }

    /**
     * @brief Method to test setLastCategoryListItemId function.
     */
    @Test
    public void test_setLastCategoryListItemId() throws Exception {
        mCategoryListItemId = mock(CategoryListItem.Id.class, withSettings().serializable());
        long result = mDatabaseManager.setLastCategoryListItemId(1, mCategoryListItemId);
        Assert.assertEquals(0, result);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setLastCategoryListItemId(1, mCategoryListItemId);
    }

    /**
     * @brief Method to test getLastCategoryListItemId function.
     */
    @Test
    public void test_getLastCategoryListItemId() throws Exception {
        CategoryListItem.Id result = mDatabaseManager.getLastCategoryListItemId(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastCategoryListItemId(1);
    }

    /**
     * @brief Method to test setLastFolderListItemId function.
     */
    @Test
    public void test_setLastFolderListItemId() throws Exception {
        long result = mDatabaseManager.setLastFolderListItemId(1, mFolderFileListItemId);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setLastFolderListItemId(1, mFolderFileListItemId);
    }

    /**
     * @brief Method to test getLastFolderFileListItemId function.
     */
    @Test
    public void test_getLastFolderFileListItemId() throws Exception {
        FolderFileListItem.Id result = mDatabaseManager.getLastFolderFileListItemId(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastFolderFileListItemId(1);
    }

    /**
     * @brief Method to test setDeviceElapsedTime function.
     */
    @Test
    public void test_setDeviceElapsedTime() throws Exception {
        DiagData diagData = mock(DiagData.class);
        when(mDiagDataTable.getDiagData(anyInt())).thenReturn(diagData);
        long result = mDatabaseManager.setDeviceElapsedTime(1, 2.3f);
        Whitebox.setInternalState(mDatabaseManager, "mDiagDataTable", (Object[]) null);
        mDatabaseManager.setDeviceElapsedTime(1, 2.3f);
    }

    /**
     * @brief Method to test getDeviceElapsedTime function.
     */
    @Test
    public void test_getDeviceElapsedTime() throws Exception {
        mDatabaseManager.getDeviceElapsedTime(1);
        Whitebox.setInternalState(mDatabaseManager, "mDiagDataTable", (Object[]) null);
        mDatabaseManager.getDeviceElapsedTime(1);
    }

    /**
     * @brief Method to test setDeviceMemoryInsertions function.
     */
    @Test
    public void test_setDeviceMemoryInsertions() throws Exception {
        DiagData diagData = mock(DiagData.class);
        when(mDiagDataTable.getDiagData(anyInt())).thenReturn(diagData);
        long result = mDatabaseManager.setDeviceMemoryInsertions(1, 1);
        Whitebox.setInternalState(mDatabaseManager, "mDiagDataTable", (Object[]) null);
        mDatabaseManager.setDeviceMemoryInsertions(1, 1);
    }

    /**
     * @brief Method to test getDeviceMemoryInsertions function.
     */
    @Test
    public void test_getDeviceMemoryInsertions() throws Exception {
        int result = mDatabaseManager.getDeviceMemoryInsertions(1);
        Whitebox.setInternalState(mDatabaseManager, "mDiagDataTable", (Object[]) null);
        mDatabaseManager.getDeviceMemoryInsertions(1);
    }


    /**
     * @brief Method to test setDeviceMemoryIndexing function.
     */
    @Test
    public void test_setDeviceMemoryIndexing() throws Exception {
        DiagData diagData = mock(DiagData.class);
        when(mDiagDataTable.getDiagData(anyInt())).thenReturn(diagData);
        long result = mDatabaseManager.setDeviceMemoryIndexing(1, 1);
        Whitebox.setInternalState(mDatabaseManager, "mDiagDataTable", (Object[]) null);
        mDatabaseManager.setDeviceMemoryIndexing(1, 1);

    }

    /**
     * @brief Method to test getDeviceMemoryIndexing function.
     */
    @Test
    public void test_getDeviceMemoryIndexing() throws Exception {
        int result = mDatabaseManager.getDeviceMemoryIndexing(1);
        Whitebox.setInternalState(mDatabaseManager, "mDiagDataTable", (Object[]) null);
        mDatabaseManager.getDeviceMemoryIndexing(1);
    }

    /**
     * @brief Method to test setLastUserPauseState function.
     */
    @Test
    public void test_setLastUserPauseState() throws Exception {

        long result = mDatabaseManager.setLastUserPauseState(1, 1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setLastUserPauseState(1, 1);
    }

    /**
     * @brief Method to test getLastUserPauseState function.
     */
    @Test
    public void test_getLastUserPauseState() throws Exception {
        int result = mDatabaseManager.getLastUserPauseState(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastUserPauseState(1);
    }

    /**
     * @brief Method to test setLastCategorySongId function.
     */
    @Test
    public void test_setLastCategorySongId() throws Exception {
        mCategoryListItemId = mock(CategoryListItem.Id.class, withSettings().serializable());
        long result = mDatabaseManager.setLastCategorySongId(1, mCategoryListItemId);
        Assert.assertEquals(0, result);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setLastCategorySongId(1, mCategoryListItemId);
    }

    /**
     * @brief Method to test getLastCategorySongId function.
     */
    @Test
    public void test_getLastCategorySongId() throws Exception {
        CategoryListItem.Id result = mDatabaseManager.getLastCategorySongId(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastCategorySongId(1);
    }

    /**
     * @brief Method to test setLastFolderSongId function.
     */
    @Test
    public void test_setLastFolderSongId() throws Exception {
        mFolderFileListItemId = mock(FolderFileListItem.Id.class, withSettings().serializable());
        long result = mDatabaseManager.setLastFolderSongId(1, mFolderFileListItemId);
        Assert.assertEquals(0, result);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.setLastFolderSongId(1, mFolderFileListItemId);
    }

    /**
     * @brief Method to test getLastFolderSongId function.
     */
    @Test
    public void test_getLastFolderSongId() throws Exception {
        FolderFileListItem.Id result = mDatabaseManager.getLastFolderSongId(1);
        Whitebox.setInternalState(mDatabaseManager, "mSourceStateTable", (Object[]) null);
        mDatabaseManager.getLastFolderSongId(1);
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mDatabaseManager = null;
    }
}