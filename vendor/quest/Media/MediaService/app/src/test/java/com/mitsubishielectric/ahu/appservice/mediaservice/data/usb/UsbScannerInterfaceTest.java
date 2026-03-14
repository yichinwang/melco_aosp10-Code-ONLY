/**
 * @file        UsbScannerInterfaceTest.java
 * @brief       This file contains the Junit test cases for UsbScannerInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu V Nair
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.usb;

import android.content.Context;

import androidx.collection.ArraySet;

import android.util.SparseArray;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKeywordSearchToken;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileKeywordSearchToken;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.usb.MediaListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner.StorageScanner;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Class contains the JUnit test cases for UsbScannerInterface class.
 * All the test cases for methods in the UsbScannerInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({UsbScannerInterface.class, DatabaseManager.class, LogUtility.class,
        UsbScannerListener.class, MediaServiceManager.class})
public class UsbScannerInterfaceTest {

    /**
     * Mock of UsbScannerInterface class.
     */
    private UsbScannerInterface mUsbScannerInterface;

    /**
     * Member variable for keeping the instance of DeviceConnectionInfo;
     */
    @Mock
    private DeviceConnectionInfo mDeviceConnectionInfo;
    /**
     * Member variable to store the instance of UsbScannerListener
     */
    private UsbScannerListener mUsbScannerListener;

    /**
     * Mock of Context class.
     */
    private Context mContext;

    /**
     * Mock of Context class.
     */
    private final String mDeviceID = "AA:11:15:77";

    /**
     * Member variable for keeping the playing context
     */
    private BrowseContext mActivePlayingContext;

    /**
     * Member variable for keeping the browsing context
     */
    private BrowseContext mActiveBrowsingContext;

    /**
     * Mock of BrowseContext class.
     */
    private BrowseContext mBrowseContext;

    /**
     * Mock of BrowseFilter class.
     */
    private BrowseFilter mBrowseFilter;

    /**
     * Mock of MediaServiceManager class.
     */
    private MediaServiceManager mMediaServiceManager;

    /**
     * Mock of ContentManager class.
     */
    private ContentManager mContentManager;
    /**
     * Member variable for storing storage scanner  object
     */
    private StorageScanner mStorageScanner;
    /**
     * Mock of DatabaseManager class.
     */
    private DatabaseManager mDatabaseManager;

    /**
     * Mock of StorageVolumeInfo class.
     */
    private StorageVolumeInfo mStorageVolumeInfo;

    /**
     * Mock of StorageVolumeInfo.Id class.
     */
    private StorageVolumeInfo.Id mStorageVolueInfoId;

    /**
     * Mock of ContentInfo class.
     */
    private ContentInfo mContentInfo;

    /**
     * Mock of IUsbManagerListener class.
     */
    private IUsbManagerListener mListener;

    /**
     * Mock of sparsearray of CategoryListItem.Id items.
     */
    private SparseArray<CategoryListItem.Id> mPlaylistMap;

    /**
     * Mock of CategoryListItem.Id class.
     */
    private CategoryListItem.Id mCategoryListItemId;

    /**
     * Mock of FolderFileListItem.Id class.
     */
    private FolderFileListItem.Id mFolderFileListItem;

    /**
     * Mock of ScanInfo class.
     */
    private ScanInfo mScanInfo;

    /**
     * Mock of SourceNotifications class.
     */
    private CategoryListItem mCategoryListItem;

    /**
     * Mock for SparseArray of FolderFileListItem.Id
     */
    SparseArray<FolderFileListItem.Id> mBrowseFolderListMap;

    /**
     * Mock for SparseArray of CategoryListItem.Id
     */
    private SparseArray<CategoryListItem.Id> mBrowseCategoryListMap;

    /**
     * Instance of collection class
     */
    private Set<String> mSearchCharacterCandidates;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in UsbScannerInterface class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mUsbScannerInterface.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mUsbScannerInterface, value);
    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(DatabaseManager.class);
        mDatabaseManager = mock(DatabaseManager.class);
        when(DatabaseManager.getDatabaseManager()).thenReturn(mDatabaseManager);
        PowerMockito.mockStatic(UsbScannerListener.class);
        mUsbScannerListener = mock(UsbScannerListener.class);
        when(UsbScannerListener.getInstance()).thenReturn(mUsbScannerListener);
        mActivePlayingContext = mock(BrowseContext.class);
        mBrowseContext = mock(BrowseContext.class);
        when(mDatabaseManager.getLastBrowseContext(anyInt())).thenReturn(mActivePlayingContext);
        when(mDatabaseManager.getLastBrowseContext(anyInt())).thenReturn(mBrowseContext);
        when(mDatabaseManager.getLastDeviceId(anyInt())).thenReturn(mDeviceID);
        mContentManager = mock(ContentManager.class);
        mStorageScanner = mock(StorageScanner.class);
        when(UsbScannerListener.getContentManager()).thenReturn(mContentManager);
        when(UsbScannerListener.getStorageScanner()).thenReturn(mStorageScanner);
        mListener = mock(IUsbManagerListener.class);
        mContext = mock(Context.class);
        mUsbScannerInterface = new UsbScannerInterface();
        mStorageVolumeInfo = mock(StorageVolumeInfo.class);
        mStorageVolueInfoId = mock(StorageVolumeInfo.Id.class);
        mContentInfo = mock(ContentInfo.class);
        setPrivateField("mActivePlayingStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        setPrivateField("mActiveFolderBrowseStorageVolumeInfo", mStorageVolumeInfo);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
    }

    /**
     * @brief Method to test initialize UsbScannerInterface method
     */
    @Test
    public void test_init() {
        mUsbScannerInterface.init(mContext, mListener, Constants.SourceType.USB1,
                Constants.ServiceType.USB_MSC1, "1");
    }

    /**
     * @brief Method to test get  connection status
     */
    @Test
    public void test_getConnectionStatus() {
        mUsbScannerInterface.getConnectionStatus();
    }

    /**
     * @brief Method to test de-initialize UsbScannerInterface method
     */
    @Test
    public void test_destroy() {
        mUsbScannerInterface.destroy();
    }

    /**
     * @brief Method to test find file path method
     * @throws NoSuchFieldException:   handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: handles unhandled IllegalAccessException
     */
    @Test
    public void test_findFilePath() throws Exception {
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        mPlaylistMap = mock(SparseArray.class);
        mCategoryListItemId = mock(CategoryListItem.Id.class);
        when(mPlaylistMap.get(1)).thenReturn(mCategoryListItemId);
        setPrivateField("mCategoryPlaylistMap", mPlaylistMap);
        Mockito.when(mContentManager.findFilePath(mStorageVolueInfoId,
                mCategoryListItemId)).thenReturn("songpath");
        assertEquals("songpath", mUsbScannerInterface.findFilePath(1, 1));
        mBrowseFolderListMap = mock(SparseArray.class);
        mFolderFileListItem = mock(FolderFileListItem.Id.class);

        when(mBrowseFolderListMap.get(1)).thenReturn(mFolderFileListItem);
        setPrivateField("mFolderPlaylistMap", mBrowseFolderListMap);
        Mockito.when(mContentManager.findFilePath(mStorageVolueInfoId,
                mFolderFileListItem)).thenReturn("songpath");
        assertEquals("songpath", mUsbScannerInterface.findFilePath(1, 2));
    }

    /**
     * @brief Method to test get search items
     */
    @Test
    public void test_getSearchItemSize() throws Exception {
        BrowseContext mActiveBrowsingContext = mock(BrowseContext.class);
        setPrivateField("mActiveBrowsingContext", mActiveBrowsingContext);
        setPrivateField("mActiveFolderBrowseStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        FolderFileListItem.Id id = mock(FolderFileListItem.Id.class);
        mBrowseFolderListMap = mock(SparseArray.class);
        setPrivateField("mBrowseFolderListMap", mBrowseFolderListMap);
        when(mBrowseFolderListMap.get(1)).thenReturn(id);
        BrowseFilter mBrowseFilter = mock(BrowseFilter.class);
        Mockito.when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        Mockito.when(mActiveBrowsingContext.getItemId()).thenReturn("1");
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(0);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        List<FolderFileListItem> folderFileListItems = new ArrayList<>();
        FolderFileListItem folderFileListItem = mock(FolderFileListItem.class);
        when(folderFileListItem.getFolderFileListItemId()).thenReturn(id);
        when(folderFileListItem.getTitle()).thenReturn("Musictitle");
        folderFileListItems.add(folderFileListItem);
        FolderFileKeywordSearchToken folderSearchToken = mock(FolderFileKeywordSearchToken.class);
        when(mContentManager.setUpFolderFileKeywordSearch(mStorageVolueInfoId, id)).thenReturn(folderSearchToken);
        mUsbScannerInterface.getSearchItemSize("song", 9);
        when(mContentManager.setUpAllFileKeywordSearch(
                mStorageVolueInfoId, id)).thenReturn(folderSearchToken);
        mUsbScannerInterface.getSearchItemSize("song", 10);
        setPrivateField("mActivePlayingStorageVolumeInfo", mStorageVolumeInfo);
        CategoryListItem.Id catId = mock(CategoryListItem.Id.class);
        Mockito.when(mActiveBrowsingContext.getCategoryType()).thenReturn(1);
        CategoryKeywordSearchToken keywordSearchToken = mock(CategoryKeywordSearchToken.class);
        when(mContentManager.setUpCategoryKeywordSearch(
                mStorageVolueInfoId, catId, 1)).thenReturn(keywordSearchToken);
        mBrowseCategoryListMap = mock(SparseArray.class);
        setPrivateField("mBrowseCategoryListMap", mBrowseCategoryListMap);
        when(mBrowseCategoryListMap.get(1)).thenReturn(catId);
        mUsbScannerInterface.getSearchItemSize("song", 5);
    }

    /**
     * @brief Method to test get search items
     */
    @Test
    public void test_getAbcIndexTableBrowseFolder() throws Exception {
        setPrivateField("mActiveBrowsingContext", mBrowseContext);
        when(mBrowseContext.getItemId()).thenReturn("1");
        for (int i = 2; i < 10; i++) {
            when(mBrowseContext.getCategoryType()).thenReturn(i);
            mUsbScannerInterface.getAbcIndexTable();
        }
        setPrivateField("mActiveFolderBrowseStorageVolumeInfo", null);
        when(mBrowseContext.getCategoryType()).thenReturn(9);
        mUsbScannerInterface.getAbcIndexTable();
        setPrivateField("mActivePlayingStorageVolumeInfo", null);
        when(mBrowseContext.getCategoryType()).thenReturn(6);
        mUsbScannerInterface.getAbcIndexTable();
    }

    /**
     * @throws NoSuchFieldException:   handles unhandled NoSuchFieldException
     * @throws IllegalAccessException: handles unhandled IllegalAccessException
     * @brief Method to test get search items
     */
    @Test
    public void test_getPlayList() throws Exception {
        setPrivateField("mActivePlayingStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        FolderFileListItem.Id id = mock(FolderFileListItem.Id.class);
        List<FolderFileListItem> folderFileListItems = new ArrayList<>();
        FolderFileListItem folderFileListItem = mock(FolderFileListItem.class);
        when(folderFileListItem.getFolderFileListItemId()).thenReturn(id);
        when(folderFileListItem.getTitle()).thenReturn("Musictitle");
        folderFileListItems.add(folderFileListItem);
        when(mContentManager.findFileNum(
                mStorageVolueInfoId, ContentManager.FOLDERFILELIST_ROOT_ID)).thenReturn(1);
        when(mContentManager.findFileList(
                mStorageVolueInfoId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, 1)).thenReturn(folderFileListItems);
        Assert.assertNotNull(mUsbScannerInterface.getPlayList());
    }

    /**
     * @brief Method to test on contend updated method
     */
    @Test
    public void test_onContentUpdated() throws Exception {
        IUsbManagerListener mScannerListener = mock(IUsbManagerListener.class);
        setPrivateField("mActivePlayingStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mScannerListener", mScannerListener);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        Mockito.when(mStorageVolueInfoId.toString()).thenReturn(mDeviceID);
        Mockito.when(mContentInfo.getContentKind()).thenReturn(1);
        Mockito.when(mContentInfo.isExistScannedContent()).thenReturn(true);
        mUsbScannerInterface.onContentUpdated(mStorageVolumeInfo, mContentInfo);
        setPrivateField("mActivePlayingStorageVolumeInfo", null);
        mUsbScannerInterface.onContentUpdated(mStorageVolumeInfo, mContentInfo);
    }

    /**
     * @brief Method to test on mounted method
     */
    @Test
    public void test_onMounted() throws Exception {
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        Mockito.when(mStorageVolueInfoId.toString()).thenReturn(mDeviceID);
        setPrivateField("mActivePlayingStorageVolumeInfo", null);
        try {
            mUsbScannerInterface.onMounted(mStorageVolumeInfo);
        } catch (Exception ex) {
        }
        setPrivateField("mActivePlayingStorageVolumeInfo", mStorageVolumeInfo);
        try {
            mUsbScannerInterface.onMounted(mStorageVolumeInfo);
        } catch (Exception ex) {
        }
    }

    /**
     * @brief Method to test on un mounted method
     */
    @Test
    public void test_onUnmounted() throws Exception {
        setPrivateField("mActivePlayingStorageVolumeInfo", mStorageVolumeInfo);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        Mockito.when(mStorageVolueInfoId.toString()).thenReturn(mDeviceID);
        Whitebox.setInternalState(mUsbScannerInterface, "mScannerListener",
                mock(IUsbManagerListener.class));
        mUsbScannerInterface.onUnmounted(mStorageVolumeInfo);
        setPrivateField("mActivePlayingStorageVolumeInfo", null);
        mUsbScannerInterface.onUnmounted(mStorageVolumeInfo);
    }

    /**
     * @brief Method to test on scan info update method
     */
    @Test
    public void test_onScanInfoUpdated() throws Exception {
        mScanInfo = mock(ScanInfo.class);
        IUsbManagerListener mScannerListener = mock(IUsbManagerListener.class);
        setPrivateField("mScannerListener", mScannerListener);
        mUsbScannerInterface.onScanInfoUpdated(mStorageVolumeInfo, mScanInfo);
        setPrivateField("mActivePlayingStorageVolumeInfo", null);
        mUsbScannerInterface.onScanInfoUpdated(mStorageVolumeInfo, mScanInfo);
    }

    /**
     * @brief Method to test get category list size
     * @throws IllegalAccessException:   Handles unhandled IllegalAccessException
     * @throws NoSuchFieldException:     Handles unhandled NoSuchFieldException
     * @throws NoSuchMethodException:    Handles unhandled NoSuchMethodException
     * @throws InvocationTargetException : Handles unhandled InvocationTargetException
     */
    @Test
    public void test_getCategoryListSize() throws IllegalAccessException, NoSuchFieldException,
            NoSuchMethodException, InvocationTargetException, Exception {
        setPrivateField("mActivePlayingStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        Mockito.when(mBrowseContext.getItemId()).thenReturn("1");
        assertEquals(0, mUsbScannerInterface.getCategoryListSize(mBrowseContext));
    }

    /**
     * @brief Method to test get category list items
     */
    @Test
    public void test_getCategoryListItems() throws Exception {
        setPrivateField("mActivePlayingStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        BrowseFilter mBrowseFilter = mock(BrowseFilter.class);
        Mockito.when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        Mockito.when(mBrowseContext.getItemId()).thenReturn("1");
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(0);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        CategoryListItem.Id id = mock(CategoryListItem.Id.class);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        CategoryListItem categoryListItem = mock(CategoryListItem.class);
        categoryListItems.add(categoryListItem);
        mBrowseCategoryListMap = mock(SparseArray.class);
        setPrivateField("mBrowseCategoryListMap", mBrowseCategoryListMap);
        when(mBrowseCategoryListMap.get(1)).thenReturn(id);
        when(mContentManager.findCategoryListItems(
                mStorageVolueInfoId, id, 0,
                1, 0)).thenReturn(categoryListItems);
        when(categoryListItem.getId()).thenReturn(id);
        Assert.assertNotNull(mUsbScannerInterface.getCategoryListItems(mBrowseFilter));
        Mockito.when(mBrowseContext.getListType()).thenReturn(2);
        setPrivateField("mCategorySearchResult", categoryListItems);
        Assert.assertNotNull(mUsbScannerInterface.getCategoryListItems(mBrowseFilter));
    }

    /**
     * @brief Method to test getCategoryPlaylist items
     */
    @Test
    public void test_getCategoryPlaylist() throws Exception {
        setPrivateField("mActivePlayingStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        BrowseFilter mBrowseFilter = mock(BrowseFilter.class);
        Mockito.when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        Mockito.when(mBrowseContext.getItemId()).thenReturn("1");
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(0);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        CategoryListItem.Id id = mock(CategoryListItem.Id.class);
        List<CategoryListItem> categoryListItems = new ArrayList<>();
        CategoryListItem categoryListItem = mock(CategoryListItem.class);
        categoryListItems.add(categoryListItem);
        when(categoryListItem.getId()).thenReturn(id);
        when(mContentManager.findCategoryListItems(
                mStorageVolueInfoId, id, 1,
                1, 0)).thenReturn(categoryListItems);
        mUsbScannerInterface.getCategoryPlaylist(id, 1);
    }

    /**
     * @brief Method to test getFolderListSize with Parameter BrowseContext
     */
    @Test
    public void test_getFolderListSize() throws Exception {
        setPrivateField("mActiveFolderBrowseStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        BrowseFilter mBrowseFilter = mock(BrowseFilter.class);
        Mockito.when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        Mockito.when(mBrowseContext.getItemId()).thenReturn("1");
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(0);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        CategoryListItem.Id id = mock(CategoryListItem.Id.class);
        mUsbScannerInterface.getFolderListSize(mBrowseContext);
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(9);
        mUsbScannerInterface.getFolderListSize(mBrowseContext);
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(10);
        mUsbScannerInterface.getFolderListSize(mBrowseContext);
    }

    /**
     * @brief Method to test getFolderListSize with Parameter FolderFileListItem.Id and categoryType
     */
    @Test
    public void test_getFolderListSize_Category() throws Exception {
        setPrivateField("mActiveFolderBrowseStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        FolderFileListItem.Id id = mock(FolderFileListItem.Id.class);
        mUsbScannerInterface.getFolderListSize(id, 1);
        mUsbScannerInterface.getFolderListSize(id, 9);
        mUsbScannerInterface.getFolderListSize(id, 10);
    }

    /**
     * @brief Method to test getFolderListItems
     */
    @Test
    public void test_getFolderListItems() throws Exception {
        setPrivateField("mActiveFolderBrowseStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        FolderFileListItem.Id id = mock(FolderFileListItem.Id.class);
        mBrowseFolderListMap = mock(SparseArray.class);
        setPrivateField("mBrowseFolderListMap", mBrowseFolderListMap);
        when(mBrowseFolderListMap.get(1)).thenReturn(id);
        BrowseFilter mBrowseFilter = mock(BrowseFilter.class);
        Mockito.when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        Mockito.when(mBrowseContext.getItemId()).thenReturn("1");
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(0);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        List<FolderFileListItem> folderFileListItems = new ArrayList<>();
        FolderFileListItem folderFileListItem = mock(FolderFileListItem.class);
        when(folderFileListItem.getFolderFileListItemId()).thenReturn(id);
        when(folderFileListItem.getTitle()).thenReturn("Musictitle");
        folderFileListItems.add(folderFileListItem);
        when(mContentManager.findFolderFileListItems(mStorageVolueInfoId, id, 1, 0)).thenReturn(folderFileListItems);
        mUsbScannerInterface.getFolderListItems(mBrowseFilter);
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(9);
        mUsbScannerInterface.getFolderListItems(mBrowseFilter);
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(10);
        mUsbScannerInterface.getFolderListItems(mBrowseFilter);
        when(mBrowseContext.getListType()).thenReturn(2);
        setPrivateField("mFolderSearchResult", folderFileListItems);
        Assert.assertNotNull(mUsbScannerInterface.getFolderListItems(mBrowseFilter));
    }

    /**
     * @brief Method to test getCurrentFolderFileListItems
     */
    @Test
    public void test_getCurrentFolderFileListItems() throws Exception {
        setPrivateField("mActiveFolderBrowseStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        FolderFileListItem.Id id = mock(FolderFileListItem.Id.class);
        mBrowseFolderListMap = mock(SparseArray.class);
        setPrivateField("mBrowseFolderListMap", mBrowseFolderListMap);
        when(mBrowseFolderListMap.get(1)).thenReturn(id);
        BrowseFilter mBrowseFilter = mock(BrowseFilter.class);
        Mockito.when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        Mockito.when(mBrowseContext.getItemId()).thenReturn("1");
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(0);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        List<FolderFileListItem> folderFileListItems = new ArrayList<>();
        FolderFileListItem folderFileListItem = mock(FolderFileListItem.class);
        when(folderFileListItem.getFolderFileListItemId()).thenReturn(id);
        when(folderFileListItem.getTitle()).thenReturn("Musictitle");
        folderFileListItems.add(folderFileListItem);
        when(mContentManager.findFolderFileListItems(mStorageVolueInfoId, id, 1, 0)).thenReturn(folderFileListItems);
        mUsbScannerInterface.getCurrentFolderFileListItems(mBrowseFilter);
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(9);
        mUsbScannerInterface.getCurrentFolderFileListItems(mBrowseFilter);
        Mockito.when(mBrowseContext.getCategoryType()).thenReturn(10);
        mUsbScannerInterface.getCurrentFolderFileListItems(mBrowseFilter);
        when(mBrowseContext.getListType()).thenReturn(2);
        setPrivateField("mFolderSearchResult", folderFileListItems);
        Assert.assertNotNull(mUsbScannerInterface.getCurrentFolderFileListItems(mBrowseFilter));
    }

    /**
     * @brief Method to test getFolderPlaylist with Parameter FolderFileListItem.Id and categoryType
     */
    @Test
    public void test_getFolderPlaylist_Category() throws Exception {
        setPrivateField("mActiveFolderBrowseStorageVolumeInfo", mStorageVolumeInfo);
        setPrivateField("mContentManager", mContentManager);
        Mockito.when(mStorageVolumeInfo.getId()).thenReturn(mStorageVolueInfoId);
        FolderFileListItem.Id id = mock(FolderFileListItem.Id.class);
        List<FolderFileListItem> folderFileListItems = new ArrayList<>();
        FolderFileListItem folderFileListItem = mock(FolderFileListItem.class);
        when(folderFileListItem.getFolderFileListItemId()).thenReturn(id);
        when(folderFileListItem.getTitle()).thenReturn("Musictitle");
        folderFileListItems.add(folderFileListItem);
        when(mContentManager.findFolderFileListItems(
                mStorageVolueInfoId, id, 1,
                0)).thenReturn(folderFileListItems);
        when(folderFileListItem.getFolderFileKind()).thenReturn(1);
        when(folderFileListItem.getFolderFileListItemId()).thenReturn(id);
        mUsbScannerInterface.getFolderPlaylist(id, 1);
        mUsbScannerInterface.getFolderPlaylist(id, 9);
        Assert.assertNotNull(mUsbScannerInterface.getFolderPlaylist(id, 10));
    }


    /**
     * @brief Method to test getSearchCharacterCandidates
     */
    @Test
    public void test_getSearchCharacterCandidates() throws Exception {

        mSearchCharacterCandidates = new ArraySet<>();
        mSearchCharacterCandidates.add("SampleCharacterSet1");
        mSearchCharacterCandidates.add("CharacterSet2");

        setPrivateField("mSearchCharacterCandidates", mSearchCharacterCandidates);
        Assert.assertEquals("CS", mUsbScannerInterface.getSearchCharacterCandidates());

    }

    /**
     * @brief Method to test updateResumePlayInfo
     */
    @Test
    public void test_updateResumePlayInfo() throws Exception {


        mUsbScannerInterface.updateResumePlayInfo(1, 1, "Song");

    }

    /**
     * @brief Method to test getLastFolderFileListId
     */
    @Test
    public void test_getLastFolderFileListId() throws Exception {


        assertNotNull(mUsbScannerInterface.getLastFolderFileListId());

    }

    /**
     * @brief Method to test getLastCategoryFileListId
     */
    @Test
    public void test_getLastCategoryFileListId() throws Exception {
        assertNotNull(mUsbScannerInterface.getLastCategoryFileListId());
    }

    /**
     * @brief Method to test findMountedVolumes
     */
    @Test
    public void test_findMountedVolumes() throws Exception {
        List<StorageVolumeInfo> storageVolumeInfoList = new ArrayList<>();
        storageVolumeInfoList.add(mStorageVolumeInfo);
        when(mContentManager.findMountedVolumes()).thenReturn(storageVolumeInfoList);
        assertNotNull(mUsbScannerInterface.findMountedVolumes());
    }

    /**
     * @brief Method to test getCategorySongId
     */
    @Test
    public void test_getCategorySongId() throws Exception {
        assertNotNull(mUsbScannerInterface.getCategorySongId(1));
    }

    /**
     * @brief Method to test getLastCategorySongId
     */
    @Test
    public void test_getLastCategorySongId() throws Exception {
        mCategoryListItemId = mock(CategoryListItem.Id.class);
        when(mDatabaseManager.getLastCategorySongId(0)).thenReturn(mCategoryListItemId);
        setPrivateField("mDatabaseManager", mDatabaseManager);
        mCategoryListItemId = mock(CategoryListItem.Id.class);
        Method privateMethod = mUsbScannerInterface.getClass().getDeclaredMethod("getLastCategorySongId");
        privateMethod.setAccessible(true);
        Assert.assertNotNull(privateMethod.invoke(mUsbScannerInterface));
    }

    /**
     * @brief Method to test setLastCategorySongId
     */
    @Test
    public void test_setLastCategorySongId() throws Exception {
        mCategoryListItemId = mock(CategoryListItem.Id.class);
        Method privateMethod = mUsbScannerInterface.getClass().getDeclaredMethod("setLastCategorySongId", CategoryListItem.Id.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mUsbScannerInterface, mCategoryListItemId);
    }

    /**
     * @brief Method to test setLastDeviceId
     */
    @Test
    public void test_setLastDeviceId() throws Exception {
        mCategoryListItemId = mock(CategoryListItem.Id.class);
        Method privateMethod = mUsbScannerInterface.getClass().getDeclaredMethod("setLastDeviceId", String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mUsbScannerInterface, mDeviceID);
    }

    /**
     * @brief Method to test getLastDeviceId
     */
    @Test
    public void test_getLastDeviceId() throws Exception {
        when(mDatabaseManager.getLastDeviceId(0)).thenReturn(mDeviceID);
        mCategoryListItemId = mock(CategoryListItem.Id.class);
        Method privateMethod = mUsbScannerInterface.getClass().getDeclaredMethod("getLastDeviceId");
        privateMethod.setAccessible(true);

        assertEquals(privateMethod.invoke(mUsbScannerInterface), mDeviceID);
    }

    /**
     * @brief Method to test setScanPriority
     */
    @Test
    public void test_setScanPriority() throws Exception {
        setPrivateField("mStorageScanner", mStorageScanner);
        mUsbScannerInterface.setScanPriority();
    }

    /**
     * @brief Method to test isCurrentPlayingList
     */
    @Test
    public void test_isCurrentPlayingList() throws Exception {
        setPrivateField("mActivePlayingContext", mBrowseContext);
        Assert.assertEquals(true, mUsbScannerInterface.isCurrentPlayingList(mBrowseContext));
        Assert.assertEquals(false, mUsbScannerInterface.isCurrentPlayingList(null));
    }

    /**
     * @brief Method to test isMediaContentAvailable
     */
    @Test
    public void test_isMediaContentAvailable() throws Exception {
        when(mContentManager.findFileNum(mStorageVolueInfoId,
                ContentManager.FOLDERFILELIST_ROOT_ID)).thenReturn(1);
        Assert.assertEquals(true, mUsbScannerInterface.isMediaContentAvailable(mStorageVolumeInfo));
    }

    /**
     * @brief Method to test setActiveStorageVolume
     */
    @Test
    public void test_setActiveStorageVolume() throws Exception {
        mUsbScannerInterface.setActiveStorageVolume(mStorageVolumeInfo);
    }

    /**
     * @brief Method to test getScanStatus
     */
    @Test
    public void test_getScanStatus() throws Exception {
        mScanInfo = mock(ScanInfo.class);
        when(mContentManager.findScanInfo(mStorageVolueInfoId)).thenReturn(mScanInfo);
        when(mScanInfo.getScanStatus()).thenReturn(2);
        Assert.assertEquals(2, mUsbScannerInterface.getScanStatus(mStorageVolumeInfo));
    }

    /**
     * @brief Method to test getActiveVolumeScanStatus
     */
    @Test
    public void test_getActiveVolumeScanStatus() throws Exception {
        mScanInfo = mock(ScanInfo.class);
        when(mContentManager.findScanInfo(mStorageVolueInfoId)).thenReturn(mScanInfo);
        when(mScanInfo.getScanStatus()).thenReturn(1);
        Assert.assertEquals(1, mUsbScannerInterface.getActiveVolumeScanStatus());
    }

    /**
     * @brief Method to test setLastCategoryFileListId
     */
    @Test
    public void test_setLastCategoryFileListId() throws Exception {
        mCategoryListItemId = mock(CategoryListItem.Id.class);
        Method privateMethod = mUsbScannerInterface.getClass().getDeclaredMethod("setLastCategoryFileListId", CategoryListItem.Id.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(mUsbScannerInterface, mCategoryListItemId);
    }

    /**
     * @brief Method to test getCurrentBrowseList
     */
    @Test
    public void test_getCurrentBrowseList() throws Exception {

        mCategoryListItemId = mock(CategoryListItem.Id.class);
        mBrowseFilter = mock(BrowseFilter.class);
        when(mBrowseFilter.getBrowseContext()).thenReturn(mBrowseContext);
        List<BrowseItem> mBrowseItemList = new ArrayList<>();
        setPrivateField("mBrowseItemList", mBrowseItemList);
        Method privateMethod = mUsbScannerInterface.getClass().getDeclaredMethod("getCurrentBrowseList", BrowseFilter.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mUsbScannerInterface, mBrowseFilter);
    }

    /**
     * @brief Method to test getLastFileIndex
     */
    @Test
    public void test_getLastFileIndex() throws Exception {
        when(mDatabaseManager.getLastFileIndex(0)).thenReturn(1);
        Assert.assertEquals(1, mUsbScannerInterface.getLastFileIndex());

    }

    /**
     * @brief Method to test getLastFileName
     */
    @Test
    public void test_getLastFileName() throws Exception {
        when(mDatabaseManager.getLastFileName(0)).thenReturn("Song");
        Assert.assertEquals("Song", mUsbScannerInterface.getLastFileName());
    }

    /**
     * @brief Method to test getLastTimePosition
     */
    @Test
    public void test_getLastTimePosition() throws Exception {
        when(mDatabaseManager.getLastTimePosition(0)).thenReturn(2);
        Assert.assertEquals(2, mUsbScannerInterface.getLastTimePosition());
    }

    /**
     * @brief Method to test  getLastBrowseContext
     */
    @Test
    public void test_getLastBrowseContext() throws Exception {
        Assert.assertEquals(mBrowseContext, mUsbScannerInterface.getLastBrowseContext());
    }

    /**
     * @brief Method to test  getLastFolderSongId
     */
    @Test
    public void test_getLastFolderSongId() throws Exception {
        FolderFileListItem.Id mFolderFileListItemId = mock(FolderFileListItem.Id.class);
        when(mDatabaseManager.getLastFolderSongId(0)).thenReturn(mFolderFileListItemId);
        Assert.assertEquals(mFolderFileListItemId, mUsbScannerInterface.getLastFolderSongId());
    }

    /**
     * @brief Method to test  exitBrowse
     */
    @Test
    public void test_exitBrowse() throws Exception {
        mUsbScannerInterface.exitBrowse();
    }


    /**
     * @brief Method to test  getRootFolderListSize
     */
    @Test
    public void test_getRootFolderListSize() throws Exception {
        mUsbScannerInterface.getRootFolderListSize();
    }

    /**
     * @brief Method to test  selectRootFolderItem
     */
    @Test
    public void test_selectRootFolderItem() throws Exception {
        mUsbScannerInterface.selectRootFolderItem(1);
    }

    /**
     * @brief Method to test  onSelectSongFromFolder
     */
    @Test
    public void test_onSelectSongFromFolder() throws Exception {
        mUsbScannerInterface.onSelectSongFromFolder();
    }

    /**
     * @brief Method to test  getCurrentTrackListSize
     */
    @Test
    public void test_getCurrentTrackListSize() throws Exception {
        assertEquals(mUsbScannerInterface.getCurrentTrackListSize(), 0);
    }

    /**
     * @brief Method to test  getCurrentTrackListItems
     */
    @Test
    public void test_getCurrentTrackListItems() throws Exception {
        Assert.assertNotNull(mUsbScannerInterface.getCurrentTrackListItems());
    }

    /**
     * @brief Method to test_onScannerInitialized
     */
    @Test(expected = NullPointerException.class)
    public void test_onScannerInitialized() throws Exception {
        mUsbScannerInterface.onScannerInitialized();
    }

    /**
     * @brief Method to test getDeviceName method.
     */
    @Test
    public void test_getDeviceName() {
        Whitebox.setInternalState(mUsbScannerInterface, "mDeviceConnectionInfo", mDeviceConnectionInfo);
        mUsbScannerInterface.getDeviceName();
        Whitebox.setInternalState(mUsbScannerInterface, "mDeviceConnectionInfo", (Object[]) null);
        mUsbScannerInterface.getDeviceName();
    }

    /**
     * @brief Method to test isResumePlaybackNeeded method.
     */
    @Test
    public void test_isResumePlaybackNeeded() {
        mUsbScannerInterface.isResumePlaybackNeeded();
    }

    /**
     * @brief Method to test unRegisterEvents method.
     */
    @Test(expected = NullPointerException.class)
    public void test_unRegisterEvents() {
        mUsbScannerInterface.unRegisterEvents();
    }

    /**
     * @brief Method to test getSongIndexFromId method.
     */
    @Test
    public void test_getSongIndexFromId() {
        mUsbScannerInterface.getSongIndexFromId(1);
    }

    /**
     * @brief Method to test getSongIndexFromId method.
     */
    @Test
    public void test_setUpSearchTokens() {
        try {
            Whitebox.invokeMethod(mUsbScannerInterface, "setUpSearchTokens", 1);
            Whitebox.invokeMethod(mUsbScannerInterface, "setUpSearchTokens", 9);
            Whitebox.invokeMethod(mUsbScannerInterface, "setUpSearchTokens", 10);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test updateSearchCharacterCandidates method.
     */
    @Test
    public void test_updateSearchCharacterCandidates() {
        try {
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchCharacterCandidates", 1, "test");
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchCharacterCandidates", 9, "test");
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchCharacterCandidates", 10, "test");
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchCharacterCandidates", -1, "test");
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchCharacterCandidates", -1, null);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test searchFolder method.
     */
    @Test
    public void test_searchFolder() {
        try {
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "searchFolder", "test");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test searchFolderSong method.
     */
    @Test
    public void test_searchFolderSong() {
        try {
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "searchFolderSong", "test");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test updateSearchResult method.
     */
    @Test
    public void test_updateSearchResult() {
        try {
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchResult", 1, "test");
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchResult", 9, "test");
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchResult", 10, "test");
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchResult", -1, "test");
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "updateSearchResult", 1, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test updateSearchResult method.
     */
    @Test
    public void test_tearDownSearchTokens() {
        try {
            Whitebox.invokeMethod(mUsbScannerInterface,
                    "tearDownSearchTokens");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test validateFilePath method.
     */
    @Test
    public void test_validateFilePath() {
        mUsbScannerInterface.validateFilePath("test");
    }

    /**
     * @brief Method to test startOrStopSearch method.
     */
    @Test
    public void test_startOrStopSearch() {
        mUsbScannerInterface.startOrStopSearch(1, 0, "test");
        mUsbScannerInterface.startOrStopSearch(1, 1, "test");
        mUsbScannerInterface.startOrStopSearch(1, 2, "test");
        mUsbScannerInterface.startOrStopSearch(1, 3, "test");
    }
}