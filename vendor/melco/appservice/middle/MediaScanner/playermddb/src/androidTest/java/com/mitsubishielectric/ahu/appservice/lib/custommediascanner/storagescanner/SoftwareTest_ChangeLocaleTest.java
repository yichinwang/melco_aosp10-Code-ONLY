/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.content.Intent;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;
import android.util.Log;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKeywordSearchToken;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerTestUtil;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileKeywordSearchToken;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImplTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.nio.charset.Charset;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

@RunWith(AndroidJUnit4.class)
public class SoftwareTest_ChangeLocaleTest {
    private static final String TAG = SoftwareTest_ChangeLocaleTest.class.getSimpleName();



    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
    private ContentManagerImpl mContentManager;
    private StorageScannerImpl mStorageScanner;
    private StorageDeviceReceiverImpl mReceiver;


    private static StorageVolumeInfo.Id newStorageVolumeInfoId(String uuid) {
        return ContentManagerTestUtil.newStorageVolumeInfoId(uuid);
    }

    // 要メンテ setUp / tearDownで必要な処理が足りておらず、連続実施できていない状態
    @Before
    public void setUp() {
        try {
            // 初期化
            mReceiver = (StorageDeviceReceiverImpl) MddbModule.getStorageReceiver();
        }catch (ExceptionInInitializerError e) {
            e.getCause().printStackTrace();
        }
        mContentManager = (ContentManagerImpl) MddbModule.getContentManager();

        // PC試験環境でUSBデバイス名取得できるようにする("usb1"固定)
        StorageDeviceReceiverImpl.StorageManagerWrapper storageManager =
                spy(new StorageDeviceReceiverImpl.StorageManagerWrapper());
        doReturn("usb1").when(storageManager).findVolumeDescriptionByUuid((Context) any(), anyString());
        mReceiver.setStorageManagerWrapper(storageManager);

        // USBマウントパスを試験用に書き換える
        StorageDeviceReceiverImplTest.setUsbMountPath(mReceiver, mMountPathBase);

        // インメモリDBに変更する
        Context context = InstrumentationRegistry.getTargetContext();
        Locale locale = new Locale("en", "US");
//        ContentManagerTestUtil.setDatabaseFactory(mContentManager, context, locale);
//        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, context, locale);

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());
    }

    @After
    public void tearDown() {
        MddbModule.stop();
        mContentManager.systemReset();
    }

        // USB0本におけるLocale変更(Jp->En->Ru->Jp->Ru->En->Jp)
        // 要メンテ @Tes
    public void changeLocale_normal_usb0() {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ChangeLocaleTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        subscriber.subscribe();

        // VolumeID取得
        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        setUpKeywordSearch(volumeId);

        // locale変更
        Locale japanLocale = new Locale("ja_JP");
        mContentManager.setLocale(japanLocale);
    }

    // USB1本におけるLocale変更(Jp->En->Ru->Jp->Ru->En->Jp)
    // 要メンテ @Test
    public void changeLocale_normal_usb1() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ChangeLocaleTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        subscriber.mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        scanCompleteWait.await();

        // VolumeID取得
        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        setUpKeywordSearch(volumeId);

        // locale変更
        Locale japanLocale = new Locale("ja_JP");
        mContentManager.setLocale(japanLocale);
        checkLocale("Japan", volumeId);

        // locale変更(English)
        Locale englishLocale = new Locale("en_US");
        mContentManager.setLocale(englishLocale);
        checkLocale("English", volumeId);

        // locale変更(Russia)
        Locale russiaLocale = new Locale("ru_RU");
        mContentManager.setLocale(russiaLocale);
        checkLocale("Russia", volumeId);

        // locale変更(Japan)
        mContentManager.setLocale(japanLocale);
        checkLocale("Japan", volumeId);

        // locale変更(Russia)
        mContentManager.setLocale(russiaLocale);
        checkLocale("Russia", volumeId);

        // locale変更(English)
        mContentManager.setLocale(englishLocale);
        checkLocale("English", volumeId);

        // locale変更(Japan)
        mContentManager.setLocale(japanLocale);
        checkLocale("Japan", volumeId);
    }

    // USB10本におけるLocale変更(Jp->En->Ru->Jp->Ru->En->Jp)
    @Test
    public void changeLocale_normal_usb10() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ChangeLocaleTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(10);
        subscriber.mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(rootPath.resolve("UUID1"), "UUID1");
        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        mountUsb(rootPath.resolve("UUID3"), "UUID3");
        mountUsb(rootPath.resolve("UUID4"), "UUID4");
        mountUsb(rootPath.resolve("UUID5"), "UUID5");
        mountUsb(rootPath.resolve("UUID6"), "UUID6");
        mountUsb(rootPath.resolve("UUID7"), "UUID7");
        mountUsb(rootPath.resolve("UUID8"), "UUID8");
        mountUsb(rootPath.resolve("UUID9"), "UUID9");
        mountUsb(rootPath.resolve("UUID10"), "UUID10");

        scanCompleteWait.await();

        // VolumeID取得
        List<StorageVolumeInfo.Id> volumeIds = new ArrayList<>();
        volumeIds.add(newStorageVolumeInfoId("UUID1"));
        volumeIds.add(newStorageVolumeInfoId("UUID2"));
        volumeIds.add(newStorageVolumeInfoId("UUID3"));
        volumeIds.add(newStorageVolumeInfoId("UUID4"));
        volumeIds.add(newStorageVolumeInfoId("UUID5"));
        volumeIds.add(newStorageVolumeInfoId("UUID6"));
        volumeIds.add(newStorageVolumeInfoId("UUID7"));
        volumeIds.add(newStorageVolumeInfoId("UUID8"));
        volumeIds.add(newStorageVolumeInfoId("UUID9"));
        volumeIds.add(newStorageVolumeInfoId("UUID10"));

        for (StorageVolumeInfo.Id volumeId : volumeIds) {
            setUpKeywordSearch(volumeId);
        }

        // locale変更
        Locale japanLocale = new Locale("ja_JP");
        mContentManager.setLocale(japanLocale);

        for (StorageVolumeInfo.Id volumeId : volumeIds) {
            checkLocale("Japan", volumeId);
        }

        // locale変更(English)
        Locale englishLocale = new Locale("en_US");
        mContentManager.setLocale(englishLocale);

        for (StorageVolumeInfo.Id volumeId : volumeIds) {
            checkLocale("English", volumeId);
        }

        // locale変更(Russia)
        Locale russiaLocale = new Locale("ru_RU");
        mContentManager.setLocale(russiaLocale);

        for (StorageVolumeInfo.Id volumeId : volumeIds) {
            checkLocale("Russia", volumeId);
        }

        // locale変更(Japan)
        mContentManager.setLocale(japanLocale);
        for (StorageVolumeInfo.Id volumeId : volumeIds) {
            checkLocale("Japan", volumeId);
        }

        // locale変更(Russia)
        mContentManager.setLocale(russiaLocale);
        for (StorageVolumeInfo.Id volumeId : volumeIds) {
            checkLocale("Russia", volumeId);
        }

        // locale変更(English)
        mContentManager.setLocale(englishLocale);
        for (StorageVolumeInfo.Id volumeId : volumeIds) {
            checkLocale("English", volumeId);
        }

        // locale変更(Japan)
        mContentManager.setLocale(japanLocale);
        for (StorageVolumeInfo.Id volumeId : volumeIds) {
            checkLocale("Japan", volumeId);
        }

    }

    // USB1本追加におけるLocale変更(Jp->En->Ru->Jp->Ru->En->Jp)
    // 要メンテ @Test
    public void changeLocale_normal_add_usb1() throws Exception {
        List<Pair<Path, MetaData>> mediaFilePathsWithMetaData = new ArrayList<>();
        List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths = new ArrayList<>();
        List<Path> folderPaths = new ArrayList<>();
        List<Path> otherFilePaths = new ArrayList<>();
        MediaCsvReader.read(InstrumentationRegistry.getTargetContext(),
                "SoftwareTest/ChangeLocaleTest.csv",
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths);

        Path rootPath = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "ROOT");
        MediaFactory.createFolderFiles(
                rootPath,
                mediaFilePathsWithMetaData,
                playlistFilePathsWithContentPaths,
                folderPaths,
                otherFilePaths
        );

        ContentManagerSubscriber subscriber = new ContentManagerSubscriber(mContentManager);
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait1 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait3 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait4 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait5 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait6 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait7 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait8 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait9 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait10 = new CountDownLatch(10);
        subscriber.mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait1)
                .scanCompleteWait(scanCompleteWait2)
                .scanCompleteWait(scanCompleteWait3)
                .scanCompleteWait(scanCompleteWait4)
                .scanCompleteWait(scanCompleteWait5)
                .scanCompleteWait(scanCompleteWait6)
                .scanCompleteWait(scanCompleteWait7)
                .scanCompleteWait(scanCompleteWait8)
                .scanCompleteWait(scanCompleteWait9)
                .scanCompleteWait(scanCompleteWait10)
                .subscribe();

        mountUsb(rootPath.resolve("UUID1"), "UUID1");

        scanCompleteWait1.await();

        // VolumeID取得
        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        setUpKeywordSearch(volumeId);

        // locale変更
        Locale japanLocale = new Locale("ja_JP");
        mContentManager.setLocale(japanLocale);
        checkLocale("Japan", volumeId);

        CountDownLatch folderFileContentWaitAfterSetLocale = new CountDownLatch(1);
        subscriber.folderFileContentAllWait(folderFileContentWaitAfterSetLocale);
        // locale変更(English)
        Locale englishLocale = new Locale("en_US");
        mContentManager.setLocale(englishLocale);
        folderFileContentWaitAfterSetLocale.await();
        checkLocale("English", volumeId);

        // locale変更(Russia)
        Locale russiaLocale = new Locale("ru_RU");
        mContentManager.setLocale(russiaLocale);
        checkLocale("Russia", volumeId);

        // locale変更(Japan)
        mContentManager.setLocale(japanLocale);
        checkLocale("Japan", volumeId);

        // locale変更(Russia)
        mContentManager.setLocale(russiaLocale);
        checkLocale("Russia", volumeId);

        // locale変更(English)
        mContentManager.setLocale(englishLocale);
        checkLocale("English", volumeId);

        // locale変更(Japan)
        mContentManager.setLocale(japanLocale);
        checkLocale("Japan", volumeId);

        // VolumeID取得
        mountUsb(rootPath.resolve("UUID2"), "UUID2");
        scanCompleteWait2.await();
        StorageVolumeInfo.Id volumeIdAdd2 = newStorageVolumeInfoId("UUID2");
        setUpKeywordSearch(volumeIdAdd2);
        checkLocale("Japan", volumeIdAdd2);

        CountDownLatch folderFileContentWait2AfterSetLocale = new CountDownLatch(2);
        subscriber.folderFileContentAllWait(folderFileContentWait2AfterSetLocale);
        // locale変更(English)
        mContentManager.setLocale(englishLocale);
        folderFileContentWait2AfterSetLocale.await();

        // VolumeID取得
        mountUsb(rootPath.resolve("UUID3"), "UUID3");
        scanCompleteWait3.await();
        StorageVolumeInfo.Id volumeIdAdd3 = newStorageVolumeInfoId("UUID3");
        setUpKeywordSearch(volumeIdAdd3);
        checkLocale("English", volumeIdAdd3);

        CountDownLatch folderFileContentWait3AfterSetLocale = new CountDownLatch(3);
        subscriber.folderFileContentAllWait(folderFileContentWait3AfterSetLocale);
        // locale変更(Russia)
        mContentManager.setLocale(russiaLocale);
        folderFileContentWait3AfterSetLocale.await();

        // VolumeID取得
        mountUsb(rootPath.resolve("UUID4"), "UUID4");
        scanCompleteWait4.await();
        StorageVolumeInfo.Id volumeIdAdd4 = newStorageVolumeInfoId("UUID4");
        setUpKeywordSearch(volumeIdAdd4);
        checkLocale("Russia", volumeIdAdd4);

        CountDownLatch folderFileContentWait4AfterSetLocale = new CountDownLatch(4);
        subscriber.folderFileContentAllWait(folderFileContentWait4AfterSetLocale);
        // locale変更(Japan)
        mContentManager.setLocale(japanLocale);
        folderFileContentWait4AfterSetLocale.await();

        // VolumeID取得
        mountUsb(rootPath.resolve("UUID5"), "UUID5");
        scanCompleteWait5.await();
        StorageVolumeInfo.Id volumeIdAdd5 = newStorageVolumeInfoId("UUID5");
        setUpKeywordSearch(volumeIdAdd5);
        checkLocale("Japan", volumeIdAdd5);

        CountDownLatch folderFileContentWait5AfterSetLocale = new CountDownLatch(5);
        subscriber.folderFileContentAllWait(folderFileContentWait5AfterSetLocale);
        // locale変更(Russia)
        mContentManager.setLocale(russiaLocale);
        folderFileContentWait5AfterSetLocale.await();

        // VolumeID取得
        mountUsb(rootPath.resolve("UUID6"), "UUID6");
        scanCompleteWait6.await();
        StorageVolumeInfo.Id volumeIdAdd6 = newStorageVolumeInfoId("UUID6");
        setUpKeywordSearch(volumeIdAdd6);
        checkLocale("Russia", volumeIdAdd6);

        CountDownLatch folderFileContentWait6AfterSetLocale = new CountDownLatch(6);
        subscriber.folderFileContentAllWait(folderFileContentWait6AfterSetLocale);
        // locale変更(English)
        mContentManager.setLocale(englishLocale);
        folderFileContentWait6AfterSetLocale.await();

        // VolumeID取得
        mountUsb(rootPath.resolve("UUID7"), "UUID7");
        scanCompleteWait7.await();
        StorageVolumeInfo.Id volumeIdAdd7 = newStorageVolumeInfoId("UUID7");
        setUpKeywordSearch(volumeIdAdd7);
        checkLocale("English", volumeIdAdd7);

        CountDownLatch folderFileContentWait7AfterSetLocale = new CountDownLatch(7);
        subscriber.folderFileContentAllWait(folderFileContentWait7AfterSetLocale);
        // locale変更(Japan)
        mContentManager.setLocale(japanLocale);
        folderFileContentWait7AfterSetLocale.await();

        // VolumeID取得
        mountUsb(rootPath.resolve("UUID8"), "UUID8");
        scanCompleteWait8.await();
        StorageVolumeInfo.Id volumeIdAdd8 = newStorageVolumeInfoId("UUID8");
        setUpKeywordSearch(volumeIdAdd8);
        checkLocale("Japan", volumeIdAdd8);
    }

    public void checkLocale(String locale, StorageVolumeInfo.Id volumeId) {
        // Locale判定
        switch (locale) {
            case "Japan":
                checkSort(2, 3, 4, volumeId);
                break;
            case "English":
                checkSort(4, 2, 3, volumeId);
                break;
            case "Russia":
                checkSort(4, 3, 2, volumeId);
                break;
        }

    }

    public void setUpKeywordSearch(StorageVolumeInfo.Id volumeId) {
        mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        mContentManager.setUpCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        mContentManager.setUpFolderFileKeywordSearch(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        mContentManager.setUpAllFileKeywordSearch(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
    }

    public void checkSort(int japaneseIndex, int englishIndex, int russianIndex, StorageVolumeInfo.Id volumeId) {
        List<String> keywords = new ArrayList<>();
        keywords.add("track00");
        keywords.add("album00");
        keywords.add("artist00");
        keywords.add("genre00");
        keywords.add("mp3");

        // 全Track
        CategoryKeywordSearchToken songToken =
                ContentManagerTestUtil.newCategoryKeywordSearchToken(
                        volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        List<CategoryListItem> tracks =
                mContentManager.findCategoryKeywordSearchList(songToken, keywords.get(0));
        assertThat(tracks.get(0).getTitle(), is(equalTo("%-track00001")));
        assertThat(tracks.get(1).getTitle(), is(equalTo("9-track00002")));
        assertThat(tracks.get(japaneseIndex).getTitle(), is(equalTo("ぁ-track00003")));
        assertThat(tracks.get(englishIndex).getTitle(), is(equalTo("z-track00004")));
        assertThat(tracks.get(russianIndex).getTitle(), is(equalTo("ж-track00005")));

        // 全Album
        CategoryKeywordSearchToken albumToken =
                ContentManagerTestUtil.newCategoryKeywordSearchToken(
                        volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        List<CategoryListItem> albums =
                mContentManager.findCategoryKeywordSearchList(albumToken, keywords.get(1));
        assertThat(albums.get(0).getTitle(), is(equalTo("#-album00001")));
        assertThat(albums.get(1).getTitle(), is(equalTo("3-album00002")));
        assertThat(albums.get(japaneseIndex).getTitle(), is(equalTo("ゎ-album00003")));
        assertThat(albums.get(englishIndex).getTitle(), is(equalTo("b-album00004")));
        assertThat(albums.get(russianIndex).getTitle(), is(equalTo("ы-album00005")));

        // 全Artist
        CategoryKeywordSearchToken artistToken =
                ContentManagerTestUtil.newCategoryKeywordSearchToken(
                        volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        List<CategoryListItem> artists =
                mContentManager.findCategoryKeywordSearchList(artistToken, keywords.get(2));
        assertThat(artists.get(0).getTitle(), is(equalTo("_-artist00001")));
        assertThat(artists.get(1).getTitle(), is(equalTo("5-artist00002")));
        assertThat(artists.get(japaneseIndex).getTitle(), is(equalTo("を-artist00003")));
        assertThat(artists.get(englishIndex).getTitle(), is(equalTo("c-artist00004")));
        assertThat(artists.get(russianIndex).getTitle(), is(equalTo("ю-artist00005")));

        // 全Genre
        CategoryKeywordSearchToken genreToken =
                ContentManagerTestUtil.newCategoryKeywordSearchToken(
                        volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        List<CategoryListItem> genres =
                mContentManager.findCategoryKeywordSearchList(genreToken, keywords.get(3));
        assertThat(genres.get(0).getTitle(), is(equalTo("!-genre00001")));
        assertThat(genres.get(1).getTitle(), is(equalTo("0-genre00002")));
        assertThat(genres.get(japaneseIndex).getTitle(), is(equalTo("ん-genre00003")));
        assertThat(genres.get(englishIndex).getTitle(), is(equalTo("d-genre00004")));
        assertThat(genres.get(russianIndex).getTitle(), is(equalTo("д-genre00005")));

        // folderFile
        FolderFileKeywordSearchToken folderFileKeywordSearchToken =
                ContentManagerTestUtil.newFolderFileKeywordSearchToken(
                        volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 0);
        List<FolderFileListItem> folderFileListItems =
                mContentManager.findFolderFileKeywordSearchList(folderFileKeywordSearchToken, keywords.get(4));
        assertThat(folderFileListItems.get(0).getTitle(), is(equalTo("&-File01.mp3")));
        assertThat(folderFileListItems.get(1).getTitle(), is(equalTo("1-File02.mp3")));
        assertThat(folderFileListItems.get(englishIndex).getTitle(), is(equalTo("a-File04.mp3")));
        assertThat(folderFileListItems.get(russianIndex).getTitle(), is(equalTo("и-File05.mp3")));
        assertThat(folderFileListItems.get(japaneseIndex).getTitle(), is(equalTo("あ-File03.mp3")));

        // 全リスト
        FolderFileKeywordSearchToken allFileKeywordSearchToken =
                ContentManagerTestUtil.newFolderFileKeywordSearchToken(
                        volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1);
        List<FolderFileListItem> tracksAll =
                mContentManager.findAllFileKeywordSearchList(allFileKeywordSearchToken, keywords.get(4));
        assertThat(tracksAll.get(0).getTitle(), is(equalTo("&-File01.mp3")));
        assertThat(tracksAll.get(1).getTitle(), is(equalTo("1-File02.mp3")));
        assertThat(tracksAll.get(englishIndex).getTitle(), is(equalTo("a-File04.mp3")));
        assertThat(tracksAll.get(russianIndex).getTitle(), is(equalTo("и-File05.mp3")));
        assertThat(tracksAll.get(japaneseIndex).getTitle(), is(equalTo("あ-File03.mp3")));
    }

    private void mountUsb(Path mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, mountPath.toString(), uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    private void unmountUsb(Path mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_UNMOUNTED, mountPath.toString(), uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }
}
