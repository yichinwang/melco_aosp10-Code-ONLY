/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.content.Intent;
import android.content.res.AssetManager;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;
import android.util.Log;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerTestUtil;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MediaKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImplTest;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.exceptions.CannotReadException;
import org.jaudiotagger.audio.exceptions.CannotWriteException;
import org.jaudiotagger.audio.exceptions.InvalidAudioFrameException;
import org.jaudiotagger.audio.exceptions.ReadOnlyFileException;
import org.jaudiotagger.audio.wav.WavOptions;
import org.jaudiotagger.audio.wav.WavSaveOptions;
import org.jaudiotagger.audio.wav.WavSaveOrder;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.TagException;
import org.jaudiotagger.tag.TagOptionSingleton;
import org.jaudiotagger.tag.images.ArtworkFactory;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

import static junit.framework.Assert.assertTrue;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

@RunWith(AndroidJUnit4.class)
public class AllIntegrationTest {
    private static final String TAG = AllIntegrationTest.class.getSimpleName();

    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
    private ContentManagerImpl mContentManager;
    private StorageScannerImpl mStorageScanner;
    private StorageDeviceReceiverImpl mReceiver;

    //ScanInfo格納
    private  @NonNull
    Map<StorageVolumeInfo.Id, ScanInfo> mScanInfoMap = new ConcurrentHashMap<>();

    private CountDownLatch mMountCounter;
    private CountDownLatch mUnmountCounter;
    private CountDownLatch mInitContentCounter;
    private CountDownLatch mFolderFileScanWait;
    private CountDownLatch mFolderFileContentAvailableWait;
    private CountDownLatch mFolderFileContentWait;
    private CountDownLatch mMetaDataScanWait;
    private CountDownLatch mMetaDataContentAvailableWait;
    private CountDownLatch mMetaDataContentWait;
    private CountDownLatch mScanCompleteWait;

    private static StorageVolumeInfo.Id newStorageVolumeInfoId(String uuid) {
        return ContentManagerTestUtil.newStorageVolumeInfoId(uuid);
    }

    private static StorageVolumeInfo newStorageVolumeInfo(String uuid, @MediaKind int mediaKind, @NonNull String volumeName, @NonNull String mountPath) {
        return ContentManagerTestUtil.newStorageVolumeInfo(uuid, mediaKind, volumeName, mountPath);
    }

    private static ContentInfo newContentInfo(@ContentKind int contentKind, boolean isExistScannedContent, boolean isExistUnScannedContent) {
        return ContentManagerTestUtil.newContentInfo(contentKind, isExistScannedContent, isExistUnScannedContent);
    }

    private static ScanInfo newScanInfo(@ScanStatus int scanStatus, boolean isMddbSizeLimitReached, boolean isContentNumLimitReached, boolean isMddbError) {
        return ContentManagerTestUtil.newScanInfo(scanStatus, isMddbSizeLimitReached, isContentNumLimitReached, isMddbError);
    }

    // 要メンテ @Before
    public void setUp() {
        ContentManagerImpl contentManager = new ContentManagerImpl();
        StorageDeviceReceiverImpl storageDeviceReceiver = new StorageDeviceReceiverImpl();
        StorageScannerImpl storageScanner = new StorageScannerImpl(contentManager, storageDeviceReceiver);

        MddbModule.setContentManager(contentManager);
        MddbModule.setStorageReceiver(storageDeviceReceiver);
        MddbModule.setStorageScanner(storageScanner);
        mStorageScanner = storageScanner;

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
        ContentManagerTestUtil.setDatabaseFactory(mContentManager, context, locale);
        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, context, locale);

        // MDDB開始
        MddbModule.start(context, locale, Charset.defaultCharset());
    }

    // 要メンテ @After
    public void tearDown() {
//        MddbModule.stop();
    }

    class Subscriber {
        private List<CountDownLatch> mMountCounters;
        private List<CountDownLatch> mUnmountCounters;
        private List<CountDownLatch> mInitContentCounter;
        private List<CountDownLatch> mFolderFileScanWait;
        private List<CountDownLatch> mFolderFileContentAvailableWaits;
        private List<CountDownLatch> mFolderFileContentGetWaits;
        private List<CountDownLatch> mFolderFileContentWait;
        private List<CountDownLatch> mMetaDataScanWait;
        private List<CountDownLatch> mMetaDataContentAvailableWait;
        private List<CountDownLatch> mMetaDataContentWait;
        private List<CountDownLatch> mCoverArtScanWait;
        private List<CountDownLatch> mCoverArtContentAvailableWait;
        private List<CountDownLatch> mCoverArtContentWait;
        private List<CountDownLatch> mScanCompleteWaits;
        private List<CountDownLatch> mScanPendingWaits;

        Subscriber mountWait(CountDownLatch countDownLatch) {
            if (null == mMountCounters) {
                mMountCounters = new ArrayList<>();
            }
            mMountCounters.add(countDownLatch);
            return this;
        }
        Subscriber unmountWait(CountDownLatch countDownLatch) {
            if (null == mUnmountCounters) {
                mUnmountCounters = new ArrayList<>();
            }
            mUnmountCounters.add(countDownLatch);
            return this;
        }
        Subscriber initContentWait(CountDownLatch countDownLatch) {
            if (null == mInitContentCounter) {
                mInitContentCounter = new ArrayList<>();
            }
            mInitContentCounter.add(countDownLatch);
            return this;
        }
        Subscriber folderFileScanWait(CountDownLatch countDownLatch) {
            if (null == mFolderFileScanWait) {
                mFolderFileScanWait = new ArrayList<>();
            }
            mFolderFileScanWait.add(countDownLatch);
            return this;
        }
        Subscriber folderFileContentAvailableWait(CountDownLatch countDownLatch) {
            if (null == mFolderFileContentAvailableWaits) {
                mFolderFileContentAvailableWaits = new ArrayList<>();
            }
            mFolderFileContentAvailableWaits.add(countDownLatch);
            return this;
        }
        Subscriber folderFileContentAvailableWaits(List<CountDownLatch> countDownLatchs) {
            mFolderFileContentAvailableWaits = countDownLatchs;
            return this;
        }
        Subscriber folderFileContentAllWait(CountDownLatch countDownLatch) {
            if (null == mFolderFileContentWait) {
                mFolderFileContentWait = new ArrayList<>();
            }
            mFolderFileContentWait.add(countDownLatch);
            return this;
        }
        Subscriber metaDataScanWait(CountDownLatch countDownLatch) {
            if (null == mMetaDataScanWait) {
                mMetaDataScanWait = new ArrayList<>();
            }
            mMetaDataScanWait.add(countDownLatch);
            return this;
        }
        Subscriber metaDataContentAvailableWait(CountDownLatch countDownLatch) {
            if (null == mMetaDataContentAvailableWait) {
                mMetaDataContentAvailableWait = new ArrayList<>();
            }
            mMetaDataContentAvailableWait.add(countDownLatch);
            return this;
        }
        Subscriber metaDataContentWait(CountDownLatch countDownLatch) {
            if (null == mMetaDataContentWait) {
                mMetaDataContentWait = new ArrayList<>();
            }
            mMetaDataContentWait.add(countDownLatch);
            return this;
        }
        Subscriber coverArtScanWait(CountDownLatch countDownLatch) {
            if (null == mCoverArtScanWait) {
                mCoverArtScanWait = new ArrayList<>();
            }
            mCoverArtScanWait.add(countDownLatch);
            return this;
        }
        Subscriber coverArtContentAvailableWait(CountDownLatch countDownLatch) {
            if (null == mCoverArtContentAvailableWait) {
                mCoverArtContentAvailableWait = new ArrayList<>();
            }
            mCoverArtContentAvailableWait.add(countDownLatch);
            return this;
        }
        Subscriber coverArtContentWait(CountDownLatch countDownLatch) {
            if (null == mCoverArtContentWait) {
                mCoverArtContentWait = new ArrayList<>();
            }
            mCoverArtContentWait.add(countDownLatch);
            return this;
        }
        Subscriber scanCompleteWait(CountDownLatch countDownLatch) {
            if (null == mScanCompleteWaits) {
                mScanCompleteWaits = new ArrayList<>();
            }
            mScanCompleteWaits.add(countDownLatch);
            return this;
        }
        Subscriber scanPendingWait(CountDownLatch countDownLatch) {
            if (null == mScanPendingWaits) {
                mScanPendingWaits = new ArrayList<>();
            }
            mScanPendingWaits.add(countDownLatch);
            return this;
        }

        void subscribe() {
            mContentManager.subscribeMountListener(new ContentManager.MountListener() {
                @Override
                public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                    if (null == mMountCounters) {
                        fail("FOLDERFILE mMountCounters is called when can not called");
                    }
                    if (mMountCounters.isEmpty()) {
                        return;
                    }
                    // FolderFileContent取得可能
                    mMountCounters.get(0).countDown();
                    if (0 == mMountCounters.get(0).getCount()) {
                        mMountCounters.remove(0);
                    }
                }

                @Override
                public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
                    if (null == mUnmountCounters) {
                        fail("FOLDERFILE mMountCounters is called when can not called");
                    }
                    if (mUnmountCounters.isEmpty()) {
                        return;
                    }
                    // FolderFileContent取得可能
                    mUnmountCounters.get(0).countDown();
                    if (0 == mUnmountCounters.get(0).getCount()) {
                        mUnmountCounters.remove(0);
                    }
                }
            });
            mContentManager.subscribeScanListener(new ContentManager.ScanListener() {
                @Override
                public void onScanInfoUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ScanInfo scanInfo) {
                    switch (scanInfo.getScanStatus()) {
                        case ScanStatus.UNEXECUTE: {
                            break;
                        }
                        case ScanStatus.FOLDEFFILE: {
                            if (null == mFolderFileScanWait) {
                                fail("FOLDERFILE mFolderFileScanWait is called when can not called");
                            }
                            // FolderFileScan開始
                            if (mFolderFileScanWait.isEmpty()) {
                                return;
                            }
                            // FolderFileContent取得可能
                            mFolderFileScanWait.get(0).countDown();
                            if (0 == mFolderFileScanWait.get(0).getCount()) {
                                mFolderFileScanWait.remove(0);
                            }
                            break;
                        }
                        case ScanStatus.METADATA: {
                            if (null == mMetaDataScanWait) {
                                fail("METADATA mMetaDataScanWait is called when can not called");
                            }
                            // MetaDataScan開始
                            if (mMetaDataScanWait.isEmpty()) {
                                return;
                            }
                            // FolderFileContent取得可能
                            mMetaDataScanWait.get(0).countDown();
                            if (0 == mMetaDataScanWait.get(0).getCount()) {
                                mMetaDataScanWait.remove(0);
                            }
                            break;
                        }
                        case ScanStatus.COVERART: {
                            if (null == mCoverArtScanWait) {
                                fail("COVERART mCoverArtScanWait is called when can not called");
                            }
                            // CoverArtScan開始
                            if (mCoverArtScanWait.isEmpty()) {
                                return;
                            }
                            // FolderFileContent取得可能
                            mCoverArtScanWait.get(0).countDown();
                            if (0 == mCoverArtScanWait.get(0).getCount()) {
                                mCoverArtScanWait.remove(0);
                            }
                            break;
                        }
                        case ScanStatus.COMPLETE: {
                            // Scan完了
                            if (null == mScanCompleteWaits) {
                                fail("FOLDERFILE mScanCompleteWaits is called when can not called");
                            }
                            if (mScanCompleteWaits.isEmpty()) {
                                return;
                            }
                            // FolderFileContent取得可能
                            mScanCompleteWaits.get(0).countDown();
                            if (0 == mScanCompleteWaits.get(0).getCount()) {
                                mScanCompleteWaits.remove(0);
                            }
                            break;
                        }
                        case ScanStatus.PENDING: {
                            // Scan完了
                            if (null == mScanPendingWaits) {
                                fail("FOLDERFILE mScanCompleteWaits is called when can not called");
                            }
                            if (mScanPendingWaits.isEmpty()) {
                                return;
                            }
                            // FolderFileContent取得可能
                            mScanPendingWaits.get(0).countDown();
                            if (0 == mScanPendingWaits.get(0).getCount()) {
                                mScanPendingWaits.remove(0);
                            }
                            break;
                        }
                        default: {
                            break;
                        }
                    }
                }
            });
            mContentManager.subscribeContentListener(new ContentManager.ContentListener() {
                int folderFileContentAvailableCount = 0;
                @Override
                public void onContentUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ContentInfo contentInfo) {
                    switch (contentInfo.getContentKind()) {
                        case ContentKind.FOLDERFILE: {
                            if (!contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mInitContentCounter) {
                                    fail("FOLDERFILE mInitContentCounter is called when can not called");
                                }
                                if (mInitContentCounter.isEmpty()) {
                                    return;
                                }
                                mInitContentCounter.get(0).countDown();
                                if (0 == mInitContentCounter.get(0).getCount()) {
                                    mInitContentCounter.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mFolderFileContentAvailableWaits) {
                                    fail("FOLDERFILE mFolderFileContentAvailableWait is called when can not called");
                                }
                                if (mFolderFileContentAvailableWaits.isEmpty()) {
                                    return;
                                }
                                // FolderFileContent取得可能
                                mFolderFileContentAvailableWaits.get(0).countDown();
                                if (0 == mFolderFileContentAvailableWaits.get(0).getCount()) {
                                    mFolderFileContentAvailableWaits.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && !contentInfo.isExistUnScannedContent()) {
                                if (null == mFolderFileContentWait) {
                                    fail("FOLDERFILE mFolderFileContentWait is called when can not called");
                                }
                                // FolderFileScanがコンテンツ有りで完了
                                if (mFolderFileContentWait.isEmpty()) {
                                    return;
                                }
                                mFolderFileContentWait.get(0).countDown();
                                if (0 == mFolderFileContentWait.get(0).getCount()) {
                                    mFolderFileContentWait.remove(0);
                                }
                            }
                            break;
                        }
                        case ContentKind.METADATA: {
                            if (!contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mInitContentCounter) {
                                    fail("METADATA mInitContentCounter is called when can not called");
                                }
                                // MetaDataScan未実施
                                if (mInitContentCounter.isEmpty()) {
                                    return;
                                }
                                mInitContentCounter.get(0).countDown();
                                if (0 == mInitContentCounter.get(0).getCount()) {
                                    mInitContentCounter.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mMetaDataContentAvailableWait) {
                                    fail("METADATA mMetaDataContentAvailableWait is called when can not called");
                                }
                                // MetaDataContent取得可能
                                if (mMetaDataContentAvailableWait.isEmpty()) {
                                    return;
                                }
                                mMetaDataContentAvailableWait.get(0).countDown();
                                if (0 == mMetaDataContentAvailableWait.get(0).getCount()) {
                                    mMetaDataContentAvailableWait.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && !contentInfo.isExistUnScannedContent()) {
                                if (null == mMetaDataContentWait) {
                                    fail("METADATA mMetaDataContentWait is called when can not called");
                                }
                                // MetaDataScanがコンテンツ有りで完了
                                if (mMetaDataContentWait.isEmpty()) {
                                    return;
                                }
                                mMetaDataContentWait.get(0).countDown();
                                if (0 == mMetaDataContentWait.get(0).getCount()) {
                                    mMetaDataContentWait.remove(0);
                                }
                            }
                            break;
                        }
                        case ContentKind.COVERART: {
                            if (!contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mInitContentCounter) {
                                    fail("COVERART mInitContentCounter is called when can not called");
                                }
                                if (mInitContentCounter.isEmpty()) {
                                    return;
                                }
                                mInitContentCounter.get(0).countDown();
                                if (0 == mInitContentCounter.get(0).getCount()) {
                                    mInitContentCounter.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mCoverArtContentAvailableWait) {
                                    fail("COVERART mCoverArtContentAvailableWait is called when can not called");
                                }
                                // CoverArtContent取得可能
                                if (mCoverArtContentAvailableWait.isEmpty()) {
                                    return;
                                }
                                mCoverArtContentAvailableWait.get(0).countDown();
                                if (0 == mCoverArtContentAvailableWait.get(0).getCount()) {
                                    mCoverArtContentAvailableWait.remove(0);
                                }
                            }
                            if (contentInfo.isExistScannedContent() && !contentInfo.isExistUnScannedContent()) {
                                if (null == mCoverArtContentWait) {
                                    fail("COVERART mCoverArtContentWait is called when can not called");
                                }
                                // MetaDataScanがコンテンツ有りで完了
                                if (mCoverArtContentWait.isEmpty()) {
                                    return;
                                }
                                mCoverArtContentWait.get(0).countDown();
                                if (0 == mCoverArtContentWait.get(0).getCount()) {
                                    mCoverArtContentWait.remove(0);
                                }
                            }
                            break;
                        }
                        default: {
                            break;
                        }
                    }
                }
            });
        }
    }

    private void createFolderFiles(String mountPath, List<String> filePaths) throws Exception {
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        for (String filePath : filePaths) {
            String[] path = filePath.split("/");
            if (path[path.length-1].startsWith("File")) {
                File file = new File(mountPath + filePath);
                File parentFolder = file.getParentFile();
                parentFolder.mkdirs();
                String suffix = file.getName().substring(file.getName().lastIndexOf('.')+1, file.getName().length());
                file.createNewFile();
            } else if (path[path.length-1].startsWith("Playlist")) {
                    File file = new File( mountPath + filePath);
                    File parentFolder = file.getParentFile();
                    parentFolder.mkdirs();
                    try {
                        file.createNewFile();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    String suffix = file.getName().substring(file.getName().lastIndexOf('.')+1, file.getName().length());
                    if (suffix.equalsIgnoreCase("m3u") || suffix.equalsIgnoreCase("m3u8")) {
                        createM3uPlaylist(file);
                    } else if (suffix.equalsIgnoreCase("pls")) {
                        createPlsPlaylist(file);
                    } else if (suffix.equalsIgnoreCase("wpl")) {
                        createWplPlaylist(file);
                    } else if (suffix.equalsIgnoreCase("rmp")) {
                        createRmpPlaylist(file);
                    }
                    if (!Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath() + "/FolderFileScanTest/test.mp3"))) {
                        copyFile("FolderFileScan/test.mp3", InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath() + "/FolderFileScanTest/test.mp3");
                    }
            } else {
                File file = new File( mountPath + filePath);
                file.mkdirs();
            }
        }
    }

    private void createFolderFiles2(String mountPath, List<Pair<String, MetaData>> pairs) throws Exception {
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        for (Pair<String, MetaData> pair : pairs) {
            String[] path = pair.first.split("/");
            if (path[path.length-1].startsWith("Playlist")) {
                File file = new File( mountPath + pair.first);
                File parentFolder = file.getParentFile();
                parentFolder.mkdirs();
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                String suffix = file.getName().substring(file.getName().lastIndexOf('.')+1, file.getName().length());
                if (suffix.equalsIgnoreCase("m3u") || suffix.equalsIgnoreCase("m3u8")) {
                    createM3uPlaylist(file);
                } else if (suffix.equalsIgnoreCase("pls")) {
                    createPlsPlaylist(file);
                } else if (suffix.equalsIgnoreCase("wpl")) {
                    createWplPlaylist(file);
                } else if (suffix.equalsIgnoreCase("rmp")) {
                    createRmpPlaylist(file);
                }
            } else if (path[path.length-1].startsWith("Folder")) {
                File file = new File( mountPath + pair.first);
                file.mkdirs();
            } else {
                File file = new File(mountPath + pair.first);
                File parentFolder = file.getParentFile();
                parentFolder.mkdirs();
                String suffix = file.getName().substring(file.getName().lastIndexOf('.')+1, file.getName().length());
                copyFile("FolderFileScan/test." + suffix, file.getAbsolutePath());
                setMetaData(file, pair.second, new File(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png"));
            }
        }
    }

    private void setMetaData(File file, MetaData metaDataContent, File coverArtFile) throws TagException {
        AudioFile audioFile = null;
        try {
            audioFile = AudioFileIO.read(file);
        } catch (CannotReadException | IOException | ReadOnlyFileException | InvalidAudioFrameException e) {
            e.printStackTrace();
        }

        Tag tag = audioFile.getTag();
        tag.setField(FieldKey.ARTIST,metaDataContent.getArtistName());
        tag.setField(FieldKey.ALBUM,metaDataContent.getAlbumName());
        tag.setField(FieldKey.GENRE, metaDataContent.getGenreName());
        tag.setField(FieldKey.TITLE, metaDataContent.getTrackName());
        tag.setField(FieldKey.TRACK, metaDataContent.getTrackNumber());
        tag.setField(FieldKey.ALBUM_ARTIST, metaDataContent.getAlbumArtistName());

        try {
            tag.setField(ArtworkFactory.createArtworkFromFile(coverArtFile));
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            audioFile.commit();
        } catch (CannotWriteException e) {
            e.printStackTrace();
        }
    }

    private void createFolderFilesWithAlbumArt(String mountPath, List<Pair<String, MetaData>> pairs, Path albumArtDir) throws Exception {
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        for (Pair<String, MetaData> pair : pairs) {
            String[] path = pair.first.split("/");
            if (path[path.length-1].startsWith("Playlist")) {
                File file = new File( mountPath + pair.first);
                File parentFolder = file.getParentFile();
                parentFolder.mkdirs();
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                String suffix = file.getName().substring(file.getName().lastIndexOf('.')+1, file.getName().length());
                if (suffix.equalsIgnoreCase("m3u") || suffix.equalsIgnoreCase("m3u8")) {
                    createM3uPlaylist(file);
                } else if (suffix.equalsIgnoreCase("pls")) {
                    createPlsPlaylist(file);
                } else if (suffix.equalsIgnoreCase("wpl")) {
                    createWplPlaylist(file);
                } else if (suffix.equalsIgnoreCase("rmp")) {
                    createRmpPlaylist(file);
                }
            } else if (path[path.length-1].startsWith("Folder")) {
                File file = new File( mountPath + pair.first);
                file.mkdirs();
            } else {
                File file = new File(mountPath + pair.first);
                File parentFolder = file.getParentFile();
                parentFolder.mkdirs();
                String suffix = file.getName().substring(file.getName().lastIndexOf('.')+1, file.getName().length());
                copyFile("FolderFileScan/test." + suffix, file.getAbsolutePath());
                setMetaDataWithAlbumArt(file, pair.second, albumArtDir);
            }
        }
    }

    private void setMetaDataWithAlbumArt(File file, MetaData metaData, Path albumArtDir) throws TagException {
        AudioFile audioFile = null;
        try {
            audioFile = AudioFileIO.read(file);
        } catch (CannotReadException | IOException | ReadOnlyFileException | InvalidAudioFrameException e) {
            e.printStackTrace();
        }

        Tag tag = audioFile.getTag();
        tag.setField(FieldKey.ARTIST,metaData.getArtistName());
        tag.setField(FieldKey.ALBUM,metaData.getAlbumName());
        tag.setField(FieldKey.GENRE, metaData.getGenreName());
        tag.setField(FieldKey.TITLE, metaData.getTrackName());
        tag.setField(FieldKey.TRACK, metaData.getTrackNumber());
        tag.setField(FieldKey.ALBUM_ARTIST, metaData.getAlbumArtistName());

        Path albumArtPath = Paths.get(albumArtDir.toString(), metaData.getCoverArtName());
        try {
            tag.deleteArtworkField();
            tag.setField(ArtworkFactory.createArtworkFromFile(albumArtPath.toFile()));
        } catch (IOException e) {
            e.printStackTrace();
        }

        try {
            audioFile.commit();
        } catch (CannotWriteException e) {
            e.printStackTrace();
        }
    }

    private void createPlaylists(String mountPath, List<String> filePaths) throws Exception {
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        for (String filePath : filePaths) {
            String[] path = filePath.split("/");
            if (path[path.length-1].startsWith("Playlist")) {
                File file = new File( mountPath + filePath);
                File parentFolder = file.getParentFile();
                parentFolder.mkdirs();
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                String suffix = file.getName().substring(file.getName().lastIndexOf('.')+1, file.getName().length());
                if (suffix.equalsIgnoreCase("m3u") || suffix.equalsIgnoreCase("m3u8")) {
                    createM3uPlaylist(file);
                } else if (suffix.equalsIgnoreCase("pls")) {
                    createPlsPlaylist(file);
                } else if (suffix.equalsIgnoreCase("wpl")) {
                    createWplPlaylist(file);
                } else if (suffix.equalsIgnoreCase("rmp")) {
                    createRmpPlaylist(file);
                }
            } else {
                File file = new File( mountPath + filePath);
                file.mkdirs();
            }
        }
        copyFile("FolderFileScan/test.mp3", mountPath + "/test.mp3");
    }

    private void createM3uPlaylist(File file) {
        OutputStreamWriter osw = null;
        try {
            osw  = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
        BufferedWriter bw = new BufferedWriter(osw);
        PrintWriter pw = new PrintWriter(bw);
        pw.print("/test.mp3");
        pw.close();
    }

    private void createPlsPlaylist(File file) {
        OutputStreamWriter osw = null;
        try {
            osw  = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
        BufferedWriter bw = new BufferedWriter(osw);
        PrintWriter pwPls = new PrintWriter(bw);
        pwPls.println("[playlist]");
        pwPls.print("File1=");
        pwPls.print("/test.mp3");
        pwPls.close();
    }

    private void createWplPlaylist(File file) {
        OutputStreamWriter osw = null;
        try {
            osw  = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
        BufferedWriter bw = new BufferedWriter(osw);
        PrintWriter pwWpl = new PrintWriter(bw);
        pwWpl.println("<?wpl version=\"1.0\"?>");
        pwWpl.println("<smil>");
        pwWpl.println("<head>");
        pwWpl.println("</head>");
        pwWpl.println("<body>");
        pwWpl.println("<seq>");
        pwWpl.print("<media src=\"");
        pwWpl.print("/test.mp3");
        pwWpl.println("\" />");
        pwWpl.println("</seq>");
        pwWpl.println("</body>");
        pwWpl.println("<smil>");
        pwWpl.print("File1=");
        pwWpl.close();
    }

    private void createRmpPlaylist(File file) {
        OutputStreamWriter osw = null;
        try {
            osw  = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
        BufferedWriter bw = new BufferedWriter(osw);
        PrintWriter pwrmp = new PrintWriter(bw);
        pwrmp.println("<PACKAGE>");
        pwrmp.print("<TARGET>");
        pwrmp.print(file.getName().substring(0, file.getName().lastIndexOf('.')));
        pwrmp.println("</TARGET>");
        pwrmp.println("<TRACKLIST>");
        pwrmp.println("<TRACK>");
        pwrmp.print("<FILENAME>");
        pwrmp.print("/test.mp3");
        pwrmp.println("</FILENAME>");
        pwrmp.println("</TRACK>");
        pwrmp.println("</TRACKLIST>");
        pwrmp.println("</PACKAGE>");
        pwrmp.close();
    }

    static private void copyFile(String assetPath, String to) throws Exception {
        Path path = Paths.get(to);
        if (!Files.exists(path.getParent())) {
            Files.createDirectories(path.getParent());
        }

        AssetManager assetManager = InstrumentationRegistry.getContext().getAssets();
        BufferedInputStream input = new BufferedInputStream(assetManager.open(assetPath));
        Files.copy(input, Paths.get(to));
    }

    static private void deleteFolder(Path path) throws Exception {
        if (!Files.exists(path)) {
            return;
        }
        if (Files.isDirectory(path)) {
            String[] children = path.toFile().list();
            for (String child : children) {
                deleteFolder(Paths.get(path.toString(), child));
            }
        }
        Files.delete(path);
    }

    static private void deleteFile(String filePath) throws Exception {
        Path path = Paths.get(filePath);
        Files.deleteIfExists(path);
    }

    @Test
    public void dummy() {
        
    }

    // @Test
    public void folderFileScanTest_MaxFolderNum() throws Exception {
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_FolderNumMax.csv");
        for (String filePath : filePaths) {
            File file = new File(InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest" + filePath);
            file.mkdirs();
        }
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                        .unmountWait(unmountCounter)
                        .initContentWait(initContentCounter)
                        .folderFileScanWait(folderFileScanWait)
                        .folderFileContentAvailableWait(folderFileContentAvailableWait)
                        .folderFileContentAllWait(folderFileContentWait)
                        .metaDataScanWait(metaDataScanWait)
                        .metaDataContentAvailableWait(metaDataContentAvailableWait)
                        .metaDataContentWait(metaDataContentWait)
                        .scanCompleteWait(scanCompleteWait)
                        .subscribe();

        mountUsb(mMountPathBase + "/FolderFileScanTest", "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(1));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        assertThat(rootFolderItems.get(0).getTitle(), is(equalTo("Folder1-0001")));

        int folder1ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1ItemNum, is(1));
        List<FolderFileListItem> folder1Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        assertThat(folder1Items.get(0).getTitle(), is(equalTo("Folder2-0001")));

        int folder2ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1Items.get(0).getFolderFileListItemId());
        assertThat(folder2ItemNum, is(1));
        List<FolderFileListItem> folder2Items = mContentManager.findFolderFileListItems(volumeId, folder1Items.get(0).getFolderFileListItemId(), 1, folder2ItemNum);
        assertThat(folder2Items.size(), is(folder2ItemNum));
        assertThat(folder2Items.get(0).getTitle(), is(equalTo("Folder3-0001")));

        int folder3ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder2Items.get(0).getFolderFileListItemId());
        assertThat(folder3ItemNum, is(1));
        List<FolderFileListItem> folder3Items = mContentManager.findFolderFileListItems(volumeId, folder2Items.get(0).getFolderFileListItemId(), 1, folder3ItemNum);
        assertThat(folder3Items.size(), is(folder3ItemNum));
        assertThat(folder3Items.get(0).getTitle(), is(equalTo("Folder4-0001")));

        int folder4ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder3Items.get(0).getFolderFileListItemId());
        assertThat(folder4ItemNum, is(1));
        List<FolderFileListItem> folder4Items = mContentManager.findFolderFileListItems(volumeId, folder3Items.get(0).getFolderFileListItemId(), 1, folder4ItemNum);
        assertThat(folder4Items.size(), is(folder4ItemNum));
        assertThat(folder4Items.get(0).getTitle(), is(equalTo("Folder5-0001")));

        int folder5ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder4Items.get(0).getFolderFileListItemId());
        assertThat(folder5ItemNum, is(1));
        List<FolderFileListItem> folder5Items = mContentManager.findFolderFileListItems(volumeId, folder4Items.get(0).getFolderFileListItemId(), 1, folder5ItemNum);
        assertThat(folder5Items.size(), is(folder5ItemNum));
        assertThat(folder5Items.get(0).getTitle(), is(equalTo("Folder6-0001")));

        int folder6ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder5Items.get(0).getFolderFileListItemId());
        assertThat(folder6ItemNum, is(1));
        List<FolderFileListItem> folder6Items = mContentManager.findFolderFileListItems(volumeId, folder5Items.get(0).getFolderFileListItemId(), 1, folder6ItemNum);
        assertThat(folder6Items.size(), is(folder6ItemNum));
        assertThat(folder6Items.get(0).getTitle(), is(equalTo("Folder7-0001")));

        int folder7ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder6Items.get(0).getFolderFileListItemId());
        assertThat(folder7ItemNum, is(1017));
        List<FolderFileListItem> folder7Items = mContentManager.findFolderFileListItems(volumeId, folder6Items.get(0).getFolderFileListItemId(), 1, folder7ItemNum);
        assertThat(folder7Items.size(), is(folder7ItemNum));
        assertThat(folder7Items.get(0).getTitle(), is(equalTo("Folder8-0001")));
        assertThat(folder7Items.get(folder7ItemNum-1).getTitle(), is(equalTo("Folder8-1017")));
    }


    // @Test
    public void folderFileScanTest_MaxHierarchy() throws Exception {
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MaxHierarchy.csv");
        for (String filePath : filePaths) {
            File file = new File( mountPath + filePath);
            file.mkdirs();
        }
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();


        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(1));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        assertThat(rootFolderItems.get(0).getTitle(), is(equalTo("Folder1-0001")));

        int folder1ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1ItemNum, is(1));
        List<FolderFileListItem> folder1Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        assertThat(folder1Items.get(0).getTitle(), is(equalTo("Folder2-0001")));

        int folder2ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1Items.get(0).getFolderFileListItemId());
        assertThat(folder2ItemNum, is(1));
        List<FolderFileListItem> folder2Items = mContentManager.findFolderFileListItems(volumeId, folder1Items.get(0).getFolderFileListItemId(), 1, folder2ItemNum);
        assertThat(folder2Items.size(), is(folder2ItemNum));
        assertThat(folder2Items.get(0).getTitle(), is(equalTo("Folder3-0001")));

        int folder3ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder2Items.get(0).getFolderFileListItemId());
        assertThat(folder3ItemNum, is(1));
        List<FolderFileListItem> folder3Items = mContentManager.findFolderFileListItems(volumeId, folder2Items.get(0).getFolderFileListItemId(), 1, folder3ItemNum);
        assertThat(folder3Items.size(), is(folder3ItemNum));
        assertThat(folder3Items.get(0).getTitle(), is(equalTo("Folder4-0001")));

        int folder4ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder3Items.get(0).getFolderFileListItemId());
        assertThat(folder4ItemNum, is(1));
        List<FolderFileListItem> folder4Items = mContentManager.findFolderFileListItems(volumeId, folder3Items.get(0).getFolderFileListItemId(), 1, folder4ItemNum);
        assertThat(folder4Items.size(), is(folder4ItemNum));
        assertThat(folder4Items.get(0).getTitle(), is(equalTo("Folder5-0001")));

        int folder5ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder4Items.get(0).getFolderFileListItemId());
        assertThat(folder5ItemNum, is(1));
        List<FolderFileListItem> folder5Items = mContentManager.findFolderFileListItems(volumeId, folder4Items.get(0).getFolderFileListItemId(), 1, folder5ItemNum);
        assertThat(folder5Items.size(), is(folder5ItemNum));
        assertThat(folder5Items.get(0).getTitle(), is(equalTo("Folder6-0001")));

        int folder6ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder5Items.get(0).getFolderFileListItemId());
        assertThat(folder6ItemNum, is(1));
        List<FolderFileListItem> folder6Items = mContentManager.findFolderFileListItems(volumeId, folder5Items.get(0).getFolderFileListItemId(), 1, folder6ItemNum);
        assertThat(folder6Items.size(), is(folder6ItemNum));
        assertThat(folder6Items.get(0).getTitle(), is(equalTo("Folder7-0001")));

        int folder7ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder6Items.get(0).getFolderFileListItemId());
        assertThat(folder7ItemNum, is(1));
        List<FolderFileListItem> folder7Items = mContentManager.findFolderFileListItems(volumeId, folder6Items.get(0).getFolderFileListItemId(), 1, folder7ItemNum);
        assertThat(folder7Items.size(), is(folder7ItemNum));
        assertThat(folder7Items.get(0).getTitle(), is(equalTo("Folder8-0001")));

        int folder8ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder7Items.get(0).getFolderFileListItemId());
        assertThat(folder8ItemNum, is(0));
    }

    // @Test
    public void folderFileScanTest_MaxFolderName() throws Exception {
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MaxFolderName.csv");
        for (String filePath : filePaths) {
            File file = new File( mountPath + filePath);
            file.mkdirs();
        }
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(1));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        assertThat(rootFolderItems.get(0).getTitle(), is(equalTo("Folder1-000100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000")));

        int folder1ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1ItemNum, is(1));
        List<FolderFileListItem> folder1Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        assertThat(folder1Items.get(0).getTitle(), is(equalTo("Folder2-000100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000")));

        int folder2ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1Items.get(0).getFolderFileListItemId());
        assertThat(folder2ItemNum, is(1));
        List<FolderFileListItem> folder2Items = mContentManager.findFolderFileListItems(volumeId, folder1Items.get(0).getFolderFileListItemId(), 1, folder2ItemNum);
        assertThat(folder2Items.size(), is(folder2ItemNum));
        assertThat(folder2Items.get(0).getTitle(), is(equalTo("Folder3-000100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000")));

        int folder3ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder2Items.get(0).getFolderFileListItemId());
        assertThat(folder3ItemNum, is(1));
        List<FolderFileListItem> folder3Items = mContentManager.findFolderFileListItems(volumeId, folder2Items.get(0).getFolderFileListItemId(), 1, folder3ItemNum);
        assertThat(folder3Items.size(), is(folder3ItemNum));
        assertThat(folder3Items.get(0).getTitle(), is(equalTo("Folder4-000100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000")));

        int folder4ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder3Items.get(0).getFolderFileListItemId());
        assertThat(folder4ItemNum, is(1));
        List<FolderFileListItem> folder4Items = mContentManager.findFolderFileListItems(volumeId, folder3Items.get(0).getFolderFileListItemId(), 1, folder4ItemNum);
        assertThat(folder4Items.size(), is(folder4ItemNum));
        assertThat(folder4Items.get(0).getTitle(), is(equalTo("Folder5-000100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000")));

        int folder5ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder4Items.get(0).getFolderFileListItemId());
        assertThat(folder5ItemNum, is(1));
        List<FolderFileListItem> folder5Items = mContentManager.findFolderFileListItems(volumeId, folder4Items.get(0).getFolderFileListItemId(), 1, folder5ItemNum);
        assertThat(folder5Items.size(), is(folder5ItemNum));
        assertThat(folder5Items.get(0).getTitle(), is(equalTo("Folder6-000100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000")));

        int folder6ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder5Items.get(0).getFolderFileListItemId());
        assertThat(folder6ItemNum, is(1));
        List<FolderFileListItem> folder6Items = mContentManager.findFolderFileListItems(volumeId, folder5Items.get(0).getFolderFileListItemId(), 1, folder6ItemNum);
        assertThat(folder6Items.size(), is(folder6ItemNum));
        assertThat(folder6Items.get(0).getTitle(), is(equalTo("Folder7-000100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000")));

        int folder7ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder6Items.get(0).getFolderFileListItemId());
        assertThat(folder7ItemNum, is(1));
        List<FolderFileListItem> folder7Items = mContentManager.findFolderFileListItems(volumeId, folder6Items.get(0).getFolderFileListItemId(), 1, folder7ItemNum);
        assertThat(folder7Items.size(), is(folder7ItemNum));
        assertThat(folder7Items.get(0).getTitle(), is(equalTo("Folder8-000100000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000")));
    }

    // @Test
    public void folderFileScanTest_MaxFileNum_Level8() throws Exception {
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MaxFileNum.csv");
        for (String filePath : filePaths) {
            String[] path = filePath.split("/");
            if (path[path.length-1].startsWith("File")) {
                File file = new File( mountPath + filePath);
                File parentFolder = file.getParentFile();
                parentFolder.mkdirs();
                file.createNewFile();
            }
        }

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();


        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(1));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        assertThat(rootFolderItems.get(0).getTitle(), is(equalTo("Folder1-0001")));

        int folder1ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1ItemNum, is(1));
        List<FolderFileListItem> folder1Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        assertThat(folder1Items.get(0).getTitle(), is(equalTo("Folder2-0001")));

        int folder2ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1Items.get(0).getFolderFileListItemId());
        assertThat(folder2ItemNum, is(1));
        List<FolderFileListItem> folder2Items = mContentManager.findFolderFileListItems(volumeId, folder1Items.get(0).getFolderFileListItemId(), 1, folder2ItemNum);
        assertThat(folder2Items.size(), is(folder2ItemNum));
        assertThat(folder2Items.get(0).getTitle(), is(equalTo("Folder3-0001")));

        int folder3ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder2Items.get(0).getFolderFileListItemId());
        assertThat(folder3ItemNum, is(1));
        List<FolderFileListItem> folder3Items = mContentManager.findFolderFileListItems(volumeId, folder2Items.get(0).getFolderFileListItemId(), 1, folder3ItemNum);
        assertThat(folder3Items.size(), is(folder3ItemNum));
        assertThat(folder3Items.get(0).getTitle(), is(equalTo("Folder4-0001")));

        int folder4ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder3Items.get(0).getFolderFileListItemId());
        assertThat(folder4ItemNum, is(1));
        List<FolderFileListItem> folder4Items = mContentManager.findFolderFileListItems(volumeId, folder3Items.get(0).getFolderFileListItemId(), 1, folder4ItemNum);
        assertThat(folder4Items.size(), is(folder4ItemNum));
        assertThat(folder4Items.get(0).getTitle(), is(equalTo("Folder5-0001")));

        int folder5ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder4Items.get(0).getFolderFileListItemId());
        assertThat(folder5ItemNum, is(1));
        List<FolderFileListItem> folder5Items = mContentManager.findFolderFileListItems(volumeId, folder4Items.get(0).getFolderFileListItemId(), 1, folder5ItemNum);
        assertThat(folder5Items.size(), is(folder5ItemNum));
        assertThat(folder5Items.get(0).getTitle(), is(equalTo("Folder6-0001")));

        int folder6ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder5Items.get(0).getFolderFileListItemId());
        assertThat(folder6ItemNum, is(1));
        List<FolderFileListItem> folder6Items = mContentManager.findFolderFileListItems(volumeId, folder5Items.get(0).getFolderFileListItemId(), 1, folder6ItemNum);
        assertThat(folder6Items.size(), is(folder6ItemNum));
        assertThat(folder6Items.get(0).getTitle(), is(equalTo("Folder7-0001")));

        int folder7ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder6Items.get(0).getFolderFileListItemId());
        assertThat(folder7ItemNum, is(20000));
        List<FolderFileListItem> folder7Items = mContentManager.findFolderFileListItems(volumeId, folder6Items.get(0).getFolderFileListItemId(), 1, folder7ItemNum);
        assertThat(folder7Items.size(), is(folder7ItemNum));
        assertThat(folder7Items.get(0).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder7Items.get(folder7ItemNum-1).getTitle(), is(equalTo("File8-20000.mp3")));

    }

    // @Test
    public void folderFileScanTest_MaxFileName() throws Exception {
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MaxFileName.csv");
        createFolderFiles(mountPath, filePaths);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(2));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        assertThat(rootFolderItems.get(1).getTitle(), is(equalTo("File1-0001000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000.mp3")));

        int folder1ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1ItemNum, is(2));
        List<FolderFileListItem> folder1Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        assertThat(folder1Items.get(1).getTitle(), is(equalTo("File2-0001000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000.mp3")));

        int folder2ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1Items.get(0).getFolderFileListItemId());
        assertThat(folder2ItemNum, is(2));
        List<FolderFileListItem> folder2Items = mContentManager.findFolderFileListItems(volumeId, folder1Items.get(0).getFolderFileListItemId(), 1, folder2ItemNum);
        assertThat(folder2Items.size(), is(folder2ItemNum));
        assertThat(folder2Items.get(1).getTitle(), is(equalTo("File3-0001000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000.mp3")));

        int folder3ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder2Items.get(0).getFolderFileListItemId());
        assertThat(folder3ItemNum, is(2));
        List<FolderFileListItem> folder3Items = mContentManager.findFolderFileListItems(volumeId, folder2Items.get(0).getFolderFileListItemId(), 1, folder3ItemNum);
        assertThat(folder3Items.size(), is(folder3ItemNum));
        assertThat(folder3Items.get(1).getTitle(), is(equalTo("File4-0001000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000.mp3")));

        int folder4ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder3Items.get(0).getFolderFileListItemId());
        assertThat(folder4ItemNum, is(2));
        List<FolderFileListItem> folder4Items = mContentManager.findFolderFileListItems(volumeId, folder3Items.get(0).getFolderFileListItemId(), 1, folder4ItemNum);
        assertThat(folder4Items.size(), is(folder4ItemNum));
        assertThat(folder4Items.get(1).getTitle(), is(equalTo("File5-0001000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000.mp3")));

        int folder5ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder4Items.get(0).getFolderFileListItemId());
        assertThat(folder5ItemNum, is(2));
        List<FolderFileListItem> folder5Items = mContentManager.findFolderFileListItems(volumeId, folder4Items.get(0).getFolderFileListItemId(), 1, folder5ItemNum);
        assertThat(folder5Items.size(), is(folder5ItemNum));
        assertThat(folder5Items.get(1).getTitle(), is(equalTo("File6-0001000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000.mp3")));

        int folder6ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder5Items.get(0).getFolderFileListItemId());
        assertThat(folder6ItemNum, is(2));
        List<FolderFileListItem> folder6Items = mContentManager.findFolderFileListItems(volumeId, folder5Items.get(0).getFolderFileListItemId(), 1, folder6ItemNum);
        assertThat(folder6Items.size(), is(folder6ItemNum));
        assertThat(folder6Items.get(1).getTitle(), is(equalTo("File7-0001000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000.mp3")));

        int folder7ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder6Items.get(0).getFolderFileListItemId());
        assertThat(folder7ItemNum, is(2));
        List<FolderFileListItem> folder7Items = mContentManager.findFolderFileListItems(volumeId, folder6Items.get(0).getFolderFileListItemId(), 1, folder7ItemNum);
        assertThat(folder7Items.size(), is(folder7ItemNum));
        assertThat(folder7Items.get(1).getTitle(), is(equalTo("File8-0001000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000.mp3")));


    }

    // @Test
    public void folderFileScanTest_MaxPlaylistNum_Level8() throws Exception {
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MaxPlaylistNum.csv");
        createPlaylists(mountPath, filePaths);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();

        // MetaDataScan開始まで待機
        metaDataScanWait.await();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait.await();
        // MetaDataScan完了まで待機
        metaDataContentWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int playlistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        assertThat(playlistNum, is(100));

        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, playlistNum);
        assertThat(playlists.size(), is(100));
        assertThat(playlists.get(0).getTitle(), is(equalTo("Playlist8-00001")));
        assertThat(playlists.get(playlistNum-1).getTitle(), is(equalTo("Playlist8-00100")));
    }

    // @Test
    public void folderFileScanTest_TargetFolderFilePlaylist() throws Exception {
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_TargetFolderFilePlaylist.csv");
        createFolderFiles(mountPath, filePaths);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();

        // MetaDataScan開始まで待機
        metaDataScanWait.await();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait.await();
        // MetaDataScan完了まで待機
        metaDataContentWait.await();


        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(62));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        assertThat(rootFolderItems.get(0).getTitle(), is(equalTo("Folder1-0001")));
        assertThat(rootFolderItems.get(1).getTitle(), is(equalTo("File1-00001.mp3")));
        assertThat(rootFolderItems.get(5).getTitle(), is(equalTo("File1-00015.wav")));
        assertThat(rootFolderItems.get(13).getTitle(), is(equalTo("File1-00024.m4a")));
        assertThat(rootFolderItems.get(17).getTitle(), is(equalTo("File1-00029.aac")));
        assertThat(rootFolderItems.get(25).getTitle(), is(equalTo("File1-00038.3gp")));
        assertThat(rootFolderItems.get(29).getTitle(), is(equalTo("File1-00043.ts")));
        assertThat(rootFolderItems.get(33).getTitle(), is(equalTo("File1-00048.mp4")));
        assertThat(rootFolderItems.get(37).getTitle(), is(equalTo("File1-00053.flac")));
        assertThat(rootFolderItems.get(53).getTitle(), is(equalTo("File1-00070.ogg")));

        int folder1ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder1ItemNum, is(61));
        List<FolderFileListItem> folder1Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder1ItemNum);
        assertThat(folder1Items.size(), is(folder1ItemNum));
        assertThat(folder1Items.get(0).getTitle(), is(equalTo("Folder2-0001")));
        assertThat(folder1Items.get(1).getTitle(), is(equalTo("File2-00001.mp3")));
        assertThat(folder1Items.get(5).getTitle(), is(equalTo("File2-00015.wav")));
        assertThat(folder1Items.get(13).getTitle(), is(equalTo("File2-00024.m4a")));
        assertThat(folder1Items.get(17).getTitle(), is(equalTo("File2-00029.aac")));
        assertThat(folder1Items.get(25).getTitle(), is(equalTo("File2-00038.3gp")));
        assertThat(folder1Items.get(29).getTitle(), is(equalTo("File2-00043.ts")));
        assertThat(folder1Items.get(33).getTitle(), is(equalTo("File2-00048.mp4")));
        assertThat(folder1Items.get(37).getTitle(), is(equalTo("File2-00053.flac")));
        assertThat(folder1Items.get(53).getTitle(), is(equalTo("File2-00070.ogg")));


        int folder2ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder1Items.get(0).getFolderFileListItemId());
        assertThat(folder2ItemNum, is(61));
        List<FolderFileListItem> folder2Items = mContentManager.findFolderFileListItems(volumeId, folder1Items.get(0).getFolderFileListItemId(), 1, folder2ItemNum);
        assertThat(folder2Items.size(), is(folder2ItemNum));
        assertThat(folder2Items.get(0).getTitle(), is(equalTo("Folder3-0001")));
        assertThat(folder2Items.get(1).getTitle(), is(equalTo("File3-00001.mp3")));
        assertThat(folder2Items.get(5).getTitle(), is(equalTo("File3-00015.wav")));
        assertThat(folder2Items.get(13).getTitle(), is(equalTo("File3-00024.m4a")));
        assertThat(folder2Items.get(17).getTitle(), is(equalTo("File3-00029.aac")));
        assertThat(folder2Items.get(25).getTitle(), is(equalTo("File3-00038.3gp")));
        assertThat(folder2Items.get(29).getTitle(), is(equalTo("File3-00043.ts")));
        assertThat(folder2Items.get(33).getTitle(), is(equalTo("File3-00048.mp4")));
        assertThat(folder2Items.get(37).getTitle(), is(equalTo("File3-00053.flac")));
        assertThat(folder2Items.get(53).getTitle(), is(equalTo("File3-00070.ogg")));


        int folder3ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder2Items.get(0).getFolderFileListItemId());
        assertThat(folder3ItemNum, is(61));
        List<FolderFileListItem> folder3Items = mContentManager.findFolderFileListItems(volumeId, folder2Items.get(0).getFolderFileListItemId(), 1, folder3ItemNum);
        assertThat(folder3Items.size(), is(folder3ItemNum));
        assertThat(folder3Items.get(0).getTitle(), is(equalTo("Folder4-0001")));
        assertThat(folder3Items.get(1).getTitle(), is(equalTo("File4-00001.mp3")));
        assertThat(folder3Items.get(5).getTitle(), is(equalTo("File4-00015.wav")));
        assertThat(folder3Items.get(13).getTitle(), is(equalTo("File4-00024.m4a")));
        assertThat(folder3Items.get(17).getTitle(), is(equalTo("File4-00029.aac")));
        assertThat(folder3Items.get(25).getTitle(), is(equalTo("File4-00038.3gp")));
        assertThat(folder3Items.get(29).getTitle(), is(equalTo("File4-00043.ts")));
        assertThat(folder3Items.get(33).getTitle(), is(equalTo("File4-00048.mp4")));
        assertThat(folder3Items.get(37).getTitle(), is(equalTo("File4-00053.flac")));
        assertThat(folder3Items.get(53).getTitle(), is(equalTo("File4-00070.ogg")));

        int folder4ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder3Items.get(0).getFolderFileListItemId());
        assertThat(folder4ItemNum, is(61));
        List<FolderFileListItem> folder4Items = mContentManager.findFolderFileListItems(volumeId, folder3Items.get(0).getFolderFileListItemId(), 1, folder4ItemNum);
        assertThat(folder4Items.size(), is(folder4ItemNum));
        assertThat(folder4Items.get(0).getTitle(), is(equalTo("Folder5-0001")));
        assertThat(folder4Items.get(1).getTitle(), is(equalTo("File5-00001.mp3")));
        assertThat(folder4Items.get(5).getTitle(), is(equalTo("File5-00015.wav")));
        assertThat(folder4Items.get(13).getTitle(), is(equalTo("File5-00024.m4a")));
        assertThat(folder4Items.get(17).getTitle(), is(equalTo("File5-00029.aac")));
        assertThat(folder4Items.get(25).getTitle(), is(equalTo("File5-00038.3gp")));
        assertThat(folder4Items.get(29).getTitle(), is(equalTo("File5-00043.ts")));
        assertThat(folder4Items.get(33).getTitle(), is(equalTo("File5-00048.mp4")));
        assertThat(folder4Items.get(37).getTitle(), is(equalTo("File5-00053.flac")));
        assertThat(folder4Items.get(53).getTitle(), is(equalTo("File5-00070.ogg")));


        int folder5ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder4Items.get(0).getFolderFileListItemId());
        assertThat(folder5ItemNum, is(61));
        List<FolderFileListItem> folder5Items = mContentManager.findFolderFileListItems(volumeId, folder4Items.get(0).getFolderFileListItemId(), 1, folder5ItemNum);
        assertThat(folder5Items.size(), is(folder5ItemNum));
        assertThat(folder5Items.get(0).getTitle(), is(equalTo("Folder6-0001")));
        assertThat(folder5Items.get(1).getTitle(), is(equalTo("File6-00001.mp3")));
        assertThat(folder5Items.get(5).getTitle(), is(equalTo("File6-00015.wav")));
        assertThat(folder5Items.get(13).getTitle(), is(equalTo("File6-00024.m4a")));
        assertThat(folder5Items.get(17).getTitle(), is(equalTo("File6-00029.aac")));
        assertThat(folder5Items.get(25).getTitle(), is(equalTo("File6-00038.3gp")));
        assertThat(folder5Items.get(29).getTitle(), is(equalTo("File6-00043.ts")));
        assertThat(folder5Items.get(33).getTitle(), is(equalTo("File6-00048.mp4")));
        assertThat(folder5Items.get(37).getTitle(), is(equalTo("File6-00053.flac")));
        assertThat(folder5Items.get(53).getTitle(), is(equalTo("File6-00070.ogg")));


        int folder6ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder5Items.get(0).getFolderFileListItemId());
        assertThat(folder6ItemNum, is(61));
        List<FolderFileListItem> folder6Items = mContentManager.findFolderFileListItems(volumeId, folder5Items.get(0).getFolderFileListItemId(), 1, folder6ItemNum);
        assertThat(folder6Items.size(), is(folder6ItemNum));
        assertThat(folder6Items.get(0).getTitle(), is(equalTo("Folder7-0001")));
        assertThat(folder6Items.get(1).getTitle(), is(equalTo("File7-00001.mp3")));
        assertThat(folder6Items.get(5).getTitle(), is(equalTo("File7-00015.wav")));
        assertThat(folder6Items.get(13).getTitle(), is(equalTo("File7-00024.m4a")));
        assertThat(folder6Items.get(17).getTitle(), is(equalTo("File7-00029.aac")));
        assertThat(folder6Items.get(25).getTitle(), is(equalTo("File7-00038.3gp")));
        assertThat(folder6Items.get(29).getTitle(), is(equalTo("File7-00043.ts")));
        assertThat(folder6Items.get(33).getTitle(), is(equalTo("File7-00048.mp4")));
        assertThat(folder6Items.get(37).getTitle(), is(equalTo("File7-00053.flac")));
        assertThat(folder6Items.get(53).getTitle(), is(equalTo("File7-00070.ogg")));


        int folder7ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder6Items.get(0).getFolderFileListItemId());
        assertThat(folder7ItemNum, is(61));
        List<FolderFileListItem> folder7Items = mContentManager.findFolderFileListItems(volumeId, folder6Items.get(0).getFolderFileListItemId(), 1, folder7ItemNum);
        assertThat(folder7Items.size(), is(folder7ItemNum));
        assertThat(folder7Items.get(0).getTitle(), is(equalTo("Folder8-0001")));
        assertThat(folder7Items.get(1).getTitle(), is(equalTo("File8-00001.mp3")));
        assertThat(folder7Items.get(5).getTitle(), is(equalTo("File8-00015.wav")));
        assertThat(folder7Items.get(13).getTitle(), is(equalTo("File8-00024.m4a")));
        assertThat(folder7Items.get(17).getTitle(), is(equalTo("File8-00029.aac")));
        assertThat(folder7Items.get(25).getTitle(), is(equalTo("File8-00038.3gp")));
        assertThat(folder7Items.get(29).getTitle(), is(equalTo("File8-00043.ts")));
        assertThat(folder7Items.get(33).getTitle(), is(equalTo("File8-00048.mp4")));
        assertThat(folder7Items.get(37).getTitle(), is(equalTo("File8-00053.flac")));
        assertThat(folder7Items.get(53).getTitle(), is(equalTo("File8-00070.ogg")));


        int playlistNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST);
        assertThat(playlistNum, is(100));

        List<CategoryListItem> playlists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, playlistNum);
        assertThat(playlists.size(), is(playlistNum));
        assertThat(playlists.get(0).getTitle(), is(equalTo("Playlist1-m3u-00001")));
        assertThat(playlists.get(4).getTitle(), is(equalTo("Playlist1-m3u8-00001")));
        assertThat(playlists.get(8).getTitle(), is(equalTo("Playlist1-pls-00001")));
        assertThat(playlists.get(16).getTitle(), is(equalTo("Playlist1-rmp-00001")));
        assertThat(playlists.get(24).getTitle(), is(equalTo("Playlist1-wpl-00001")));

        assertThat(playlists.get(32).getTitle(), is(equalTo("Playlist2-m3u-00001")));
        assertThat(playlists.get(36).getTitle(), is(equalTo("Playlist2-m3u8-00001")));
        assertThat(playlists.get(40).getTitle(), is(equalTo("Playlist2-pls-00001")));
        assertThat(playlists.get(48).getTitle(), is(equalTo("Playlist2-rmp-00001")));
        assertThat(playlists.get(56).getTitle(), is(equalTo("Playlist2-wpl-00001")));

        assertThat(playlists.get(64).getTitle(), is(equalTo("Playlist3-m3u-00001")));
        assertThat(playlists.get(68).getTitle(), is(equalTo("Playlist3-m3u8-00001")));
        assertThat(playlists.get(72).getTitle(), is(equalTo("Playlist3-pls-00001")));
        assertThat(playlists.get(80).getTitle(), is(equalTo("Playlist3-rmp-00001")));
        assertThat(playlists.get(88).getTitle(), is(equalTo("Playlist3-wpl-00001")));

        assertThat(playlists.get(96).getTitle(), is(equalTo("Playlist4-m3u-00001")));
//        assertThat(playlists.get(100).getTitle(), is(equalTo("Playlist4-m3u8-00001")));
//        assertThat(playlists.get(104).getTitle(), is(equalTo("Playlist4-pls-00001")));
//        assertThat(playlists.get(112).getTitle(), is(equalTo("Playlist4-rmp-00001")));
//        assertThat(playlists.get(120).getTitle(), is(equalTo("Playlist4-wpl-00001")));
//
//        assertThat(playlists.get(128).getTitle(), is(equalTo("Playlist5-m3u-00001")));
//        assertThat(playlists.get(132).getTitle(), is(equalTo("Playlist5-m3u8-00001")));
//        assertThat(playlists.get(136).getTitle(), is(equalTo("Playlist5-pls-00001")));
//        assertThat(playlists.get(144).getTitle(), is(equalTo("Playlist5-rmp-00001")));
//        assertThat(playlists.get(152).getTitle(), is(equalTo("Playlist5-wpl-00001")));
//
//        assertThat(playlists.get(160).getTitle(), is(equalTo("Playlist6-m3u-00001")));
//        assertThat(playlists.get(164).getTitle(), is(equalTo("Playlist6-m3u8-00001")));
//        assertThat(playlists.get(168).getTitle(), is(equalTo("Playlist6-pls-00001")));
//        assertThat(playlists.get(176).getTitle(), is(equalTo("Playlist6-rmp-00001")));
//        assertThat(playlists.get(184).getTitle(), is(equalTo("Playlist6-wpl-00001")));
//
//        assertThat(playlists.get(192).getTitle(), is(equalTo("Playlist7-m3u-00001")));
//        assertThat(playlists.get(196).getTitle(), is(equalTo("Playlist7-m3u8-00001")));
//        assertThat(playlists.get(200).getTitle(), is(equalTo("Playlist7-pls-00001")));
//        assertThat(playlists.get(208).getTitle(), is(equalTo("Playlist7-rmp-00001")));
//        assertThat(playlists.get(216).getTitle(), is(equalTo("Playlist7-wpl-00001")));
//
//        assertThat(playlists.get(224).getTitle(), is(equalTo("Playlist8-m3u-00001")));
//        assertThat(playlists.get(228).getTitle(), is(equalTo("Playlist8-m3u8-00001")));
//        assertThat(playlists.get(232).getTitle(), is(equalTo("Playlist8-pls-00001")));
//        assertThat(playlists.get(240).getTitle(), is(equalTo("Playlist8-rmp-00001")));
//        assertThat(playlists.get(248).getTitle(), is(equalTo("Playlist8-wpl-00001")));
    }

    // @Test
    public void folderFileScanTest_ScanOrder() throws Exception {
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_ScanOrder.csv");
        createFolderFiles(mountPath, filePaths);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        List<CountDownLatch> folderFileContentAvailableWaits = new ArrayList<>();
        CountDownLatch rootScanWait = new CountDownLatch(1);
        CountDownLatch folder11ScanWait = new CountDownLatch(1);
        CountDownLatch folder21ScanWait = new CountDownLatch(1);
        CountDownLatch folder31ScanWait = new CountDownLatch(1);
        CountDownLatch folder41ScanWait = new CountDownLatch(1);
        CountDownLatch folder51ScanWait = new CountDownLatch(1);
        CountDownLatch folder61ScanWait = new CountDownLatch(1);
        CountDownLatch folder71ScanWait = new CountDownLatch(1);
        CountDownLatch folder72ScanWait = new CountDownLatch(1);
        CountDownLatch folder52ScanWait = new CountDownLatch(1);
        CountDownLatch folder32ScanWait = new CountDownLatch(1);
        CountDownLatch folder12ScanWait = new CountDownLatch(1);
        CountDownLatch folder24ScanWait = new CountDownLatch(1);
        CountDownLatch folder33ScanWait = new CountDownLatch(1);
        CountDownLatch folder34ScanWait = new CountDownLatch(1);
        folderFileContentAvailableWaits.add(rootScanWait);
        folderFileContentAvailableWaits.add(folder11ScanWait);
        folderFileContentAvailableWaits.add(folder21ScanWait);
        folderFileContentAvailableWaits.add(folder31ScanWait);
        folderFileContentAvailableWaits.add(folder41ScanWait);
        folderFileContentAvailableWaits.add(folder51ScanWait);
        folderFileContentAvailableWaits.add(folder61ScanWait);
        folderFileContentAvailableWaits.add(folder71ScanWait);
        folderFileContentAvailableWaits.add(folder72ScanWait);
        folderFileContentAvailableWaits.add(folder52ScanWait);
        folderFileContentAvailableWaits.add(folder32ScanWait);
        folderFileContentAvailableWaits.add(folder12ScanWait);
        folderFileContentAvailableWaits.add(folder24ScanWait);
        folderFileContentAvailableWaits.add(folder33ScanWait);
        folderFileContentAvailableWaits.add(folder34ScanWait);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWaits(folderFileContentAvailableWaits)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        rootScanWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(3));
        List<FolderFileListItem> rootFolderItems = mContentManager.findFolderFileListItems(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID, 1, rootFolderItemNum );
        assertThat(rootFolderItems.size(), is(rootFolderItemNum));
        assertThat(rootFolderItems.get(0).getTitle(), is(equalTo("Folder1-0001")));
        assertThat(rootFolderItems.get(1).getTitle(), is(equalTo("Folder1-0002")));
        assertThat(rootFolderItems.get(2).getTitle(), is(equalTo("File1-00001.mp3")));
        int folder11ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder11ItemNum, is(0));
        int folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));

        folder11ScanWait.await();
        folder11ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(0).getFolderFileListItemId());
        assertThat(folder11ItemNum, is(3));
        List<FolderFileListItem> folder11Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(0).getFolderFileListItemId(), 1, folder11ItemNum );
        assertThat(folder11Items.size(), is(folder11ItemNum));
        assertThat(folder11Items.get(0).getTitle(), is(equalTo("Folder2-0001")));
        assertThat(folder11Items.get(1).getTitle(), is(equalTo("Folder2-0002")));
        assertThat(folder11Items.get(2).getTitle(), is(equalTo("File2-00001.mp3")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));
        int folder21ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder11Items.get(0).getFolderFileListItemId());
        assertThat(folder21ItemNum, is(0));

        folder21ScanWait.await();
        folder21ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder11Items.get(0).getFolderFileListItemId());
        assertThat(folder21ItemNum, is(3));
        List<FolderFileListItem> folder21Items = mContentManager.findFolderFileListItems(volumeId, folder11Items.get(0).getFolderFileListItemId(), 1, folder21ItemNum );
        assertThat(folder21Items.size(), is(folder21ItemNum));
        assertThat(folder21Items.get(0).getTitle(), is(equalTo("Folder3-0001")));
        assertThat(folder21Items.get(1).getTitle(), is(equalTo("Folder3-0002")));
        assertThat(folder21Items.get(2).getTitle(), is(equalTo("File3-00001.mp3")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));
        int folder31ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(0).getFolderFileListItemId());
        assertThat(folder31ItemNum, is(0));
        int folder32ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(1).getFolderFileListItemId());
        assertThat(folder32ItemNum, is(0));

        folder31ScanWait.await();
        folder31ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(0).getFolderFileListItemId());
        assertThat(folder31ItemNum, is(1));
        List<FolderFileListItem> folder31Items = mContentManager.findFolderFileListItems(volumeId, folder21Items.get(0).getFolderFileListItemId(), 1, folder31ItemNum );
        assertThat(folder31Items.size(), is(folder31ItemNum));
        assertThat(folder31Items.get(0).getTitle(), is(equalTo("Folder4-0001")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));
        folder32ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(1).getFolderFileListItemId());
        assertThat(folder32ItemNum, is(0));
        int folder41ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder31Items.get(0).getFolderFileListItemId());
        assertThat(folder41ItemNum, is(0));

        folder41ScanWait.await();
        folder41ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder31Items.get(0).getFolderFileListItemId());
        assertThat(folder41ItemNum, is(3));
        List<FolderFileListItem> folder41Items = mContentManager.findFolderFileListItems(volumeId, folder31Items.get(0).getFolderFileListItemId(), 1, folder41ItemNum );
        assertThat(folder41Items.size(), is(folder41ItemNum));
        assertThat(folder41Items.get(0).getTitle(), is(equalTo("Folder5-0001")));
        assertThat(folder41Items.get(1).getTitle(), is(equalTo("Folder5-0002")));
        assertThat(folder41Items.get(2).getTitle(), is(equalTo("File5-00001.mp3")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));
        folder32ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(1).getFolderFileListItemId());
        assertThat(folder32ItemNum, is(0));
        int folder51ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder41Items.get(0).getFolderFileListItemId());
        assertThat(folder51ItemNum, is(0));
        int folder52ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder41Items.get(1).getFolderFileListItemId());
        assertThat(folder52ItemNum, is(0));

        folder51ScanWait.await();
        folder51ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder41Items.get(0).getFolderFileListItemId());
        assertThat(folder51ItemNum, is(2));
        List<FolderFileListItem> folder51Items = mContentManager.findFolderFileListItems(volumeId, folder41Items.get(0).getFolderFileListItemId(), 1, folder51ItemNum );
        assertThat(folder51Items.size(), is(folder51ItemNum));
        assertThat(folder51Items.get(0).getTitle(), is(equalTo("Folder6-0001")));
        assertThat(folder51Items.get(1).getTitle(), is(equalTo("File6-00001.mp3")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));
        folder32ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(1).getFolderFileListItemId());
        assertThat(folder32ItemNum, is(0));
        folder52ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder41Items.get(1).getFolderFileListItemId());
        assertThat(folder52ItemNum, is(0));
        int folder61ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder51Items.get(0).getFolderFileListItemId());
        assertThat(folder61ItemNum, is(0));

        folder61ScanWait.await();
        folder61ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder51Items.get(0).getFolderFileListItemId());
        assertThat(folder61ItemNum, is(3));
        List<FolderFileListItem> folder61Items = mContentManager.findFolderFileListItems(volumeId, folder51Items.get(0).getFolderFileListItemId(), 1, folder61ItemNum );
        assertThat(folder61Items.size(), is(folder61ItemNum));
        assertThat(folder61Items.get(0).getTitle(), is(equalTo("Folder7-0001")));
        assertThat(folder61Items.get(1).getTitle(), is(equalTo("Folder7-0002")));
        assertThat(folder61Items.get(2).getTitle(), is(equalTo("File7-00001.mp3")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));
        folder32ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(1).getFolderFileListItemId());
        assertThat(folder32ItemNum, is(0));
        folder52ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder41Items.get(1).getFolderFileListItemId());
        assertThat(folder52ItemNum, is(0));
        int folder71ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder61Items.get(0).getFolderFileListItemId());
        assertThat(folder71ItemNum, is(0));
        int folder72ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder61Items.get(1).getFolderFileListItemId());
        assertThat(folder72ItemNum, is(0));

        folder71ScanWait.await();
        folder71ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder61Items.get(0).getFolderFileListItemId());
        assertThat(folder71ItemNum, is(2));
        List<FolderFileListItem> folder71Items = mContentManager.findFolderFileListItems(volumeId, folder61Items.get(0).getFolderFileListItemId(), 1, folder71ItemNum );
        assertThat(folder71Items.size(), is(folder71ItemNum));
        assertThat(folder71Items.get(0).getTitle(), is(equalTo("Folder8-0001")));
        assertThat(folder71Items.get(1).getTitle(), is(equalTo("File8-00001.mp3")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));
        folder32ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(1).getFolderFileListItemId());
        assertThat(folder32ItemNum, is(0));
        folder52ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder41Items.get(1).getFolderFileListItemId());
        assertThat(folder52ItemNum, is(0));
        folder72ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder61Items.get(1).getFolderFileListItemId());
        assertThat(folder72ItemNum, is(0));

        folder72ScanWait.await();
        folder72ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder61Items.get(1).getFolderFileListItemId());
        assertThat(folder72ItemNum, is(1));
        List<FolderFileListItem> folder72Items = mContentManager.findFolderFileListItems(volumeId, folder61Items.get(1).getFolderFileListItemId(), 1, folder72ItemNum );
        assertThat(folder72Items.size(), is(folder72ItemNum));
        assertThat(folder72Items.get(0).getTitle(), is(equalTo("File8-00002.mp3")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));
        folder32ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(1).getFolderFileListItemId());
        assertThat(folder32ItemNum, is(0));
        folder52ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder41Items.get(1).getFolderFileListItemId());
        assertThat(folder52ItemNum, is(0));

        folder52ScanWait.await();
        folder52ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder41Items.get(1).getFolderFileListItemId());
        assertThat(folder52ItemNum, is(2));
        List<FolderFileListItem> folder52Items = mContentManager.findFolderFileListItems(volumeId, folder41Items.get(1).getFolderFileListItemId(), 1, folder52ItemNum );
        assertThat(folder52Items.size(), is(folder52ItemNum));
        assertThat(folder52Items.get(0).getTitle(), is(equalTo("File6-00002.mp3")));
        assertThat(folder52Items.get(1).getTitle(), is(equalTo("File6-00003.mp3")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));
        folder32ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(1).getFolderFileListItemId());
        assertThat(folder32ItemNum, is(0));

        folder32ScanWait.await();
        folder32ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder21Items.get(1).getFolderFileListItemId());
        assertThat(folder32ItemNum, is(1));
        List<FolderFileListItem> folder32Items = mContentManager.findFolderFileListItems(volumeId, folder21Items.get(1).getFolderFileListItemId(), 1, folder32ItemNum );
        assertThat(folder32Items.size(), is(folder32ItemNum));
        assertThat(folder32Items.get(0).getTitle(), is(equalTo("File4-00001.mp3")));
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(0));

        folder12ScanWait.await();
        folder12ItemNum = mContentManager.findFolderFileListItemNum(volumeId, rootFolderItems.get(1).getFolderFileListItemId());
        assertThat(folder12ItemNum, is(3));
        List<FolderFileListItem> folder12Items = mContentManager.findFolderFileListItems(volumeId, rootFolderItems.get(1).getFolderFileListItemId(), 1, folder12ItemNum );
        assertThat(folder12Items.size(), is(folder12ItemNum));
        assertThat(folder12Items.get(0).getTitle(), is(equalTo("Folder2-0003")));
        assertThat(folder12Items.get(1).getTitle(), is(equalTo("Folder2-0004")));
        assertThat(folder12Items.get(2).getTitle(), is(equalTo("File2-00002.mp3")));
        int folder24ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder12Items.get(1).getFolderFileListItemId());
        assertThat(folder24ItemNum, is(0));

        folder24ScanWait.await();
        folder24ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder12Items.get(1).getFolderFileListItemId());
        assertThat(folder24ItemNum, is(3));
        List<FolderFileListItem> folder24Items = mContentManager.findFolderFileListItems(volumeId, folder12Items.get(1).getFolderFileListItemId(), 1, folder24ItemNum );
        assertThat(folder24Items.size(), is(folder24ItemNum));
        assertThat(folder24Items.get(0).getTitle(), is(equalTo("Folder3-0003")));
        assertThat(folder24Items.get(1).getTitle(), is(equalTo("Folder3-0004")));
        assertThat(folder24Items.get(2).getTitle(), is(equalTo("File3-00002.mp3")));
        int folder33ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder24Items.get(0).getFolderFileListItemId());
        assertThat(folder33ItemNum, is(0));
        int folder34ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder24Items.get(1).getFolderFileListItemId());
        assertThat(folder34ItemNum, is(0));

        folder33ScanWait.await();
        folder33ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder24Items.get(0).getFolderFileListItemId());
        assertThat(folder33ItemNum, is(1));
        List<FolderFileListItem> folder33Items = mContentManager.findFolderFileListItems(volumeId, folder24Items.get(0).getFolderFileListItemId(), 1, folder33ItemNum );
        assertThat(folder33Items.size(), is(folder33ItemNum));
        assertThat(folder33Items.get(0).getTitle(), is(equalTo("File4-00002.mp3")));
        folder34ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder24Items.get(1).getFolderFileListItemId());
        assertThat(folder34ItemNum, is(0));

        folder34ScanWait.await();
        folder34ItemNum = mContentManager.findFolderFileListItemNum(volumeId, folder24Items.get(1).getFolderFileListItemId());
        assertThat(folder34ItemNum, is(1));
        List<FolderFileListItem> folder34Items = mContentManager.findFolderFileListItems(volumeId, folder24Items.get(1).getFolderFileListItemId(), 1, folder34ItemNum );
        assertThat(folder34Items.size(), is(folder34ItemNum));
        assertThat(folder34Items.get(0).getTitle(), is(equalTo("File4-00003.mp3")));

        // FolderFileScan完了まで待機
        folderFileContentWait.await();
    }

    // @Test
    public void folderFileScanTest_Unmounted() throws Exception {
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_TargetFolderFilePlaylist.csv");
        createFolderFiles(mountPath, filePaths);

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(70));

        unmountUsb(mountPath, "UUID1");

        unmountCounter.await();

        rootFolderItemNum = mContentManager.findFolderFileListItemNum(volumeId, ContentManager.FOLDERFILELIST_ROOT_ID);
        assertThat(rootFolderItemNum, is(0));
    }

    // @Test
    public void metaDataScanTest_MaxFileNum() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MaxFileNum_MetaData.csv");
//        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_TargetFolderFilePlaylist.csv");
        copyFile("art.png", InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        createFolderFiles2(mountPath, pairs);
        deleteFile(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");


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
        new Subscriber().mountWait(mountCounter)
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

        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();
        Log.d(TAG, "metaDataScanTest_MaxFileNum Folder File Scan Time "
                + String.valueOf(System.currentTimeMillis() - folderFileScanStart) + "[ms]");

        // MetaDataScan開始まで待機
        metaDataScanWait.await();
        long metaDataScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait.await();
        // MetaDataScan完了まで待機
        metaDataContentWait.await();

        Log.d(TAG, "metaDataScanTest_MaxFileNum MetaData Scan Time "
                + String.valueOf(System.currentTimeMillis() - metaDataScanStart) + "[ms]");

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
//        // CoverArtContent取得可能まで待機
//        coverArtContentAvailableWait.await();
//        // CoverArtScan完了まで待機
//        coverArtContentWait.await();

        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int trackAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
//        assertThat(trackAllNum, is(2000));
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackAllNum);
        assertThat(tracks.size(), is(trackAllNum));
        assertThat(tracks.get(0).getTitle(), is(equalTo("track00001")));
//        assertThat(tracks.get(trackAllNum-1).getTitle(), is(equalTo("track20000")));

        int albumAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
//        assertThat(albumAllNum, is(2000));
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumAllNum);
        assertThat(albums.size(), is(albumAllNum));
        assertThat(albums.get(0).getTitle(), is(equalTo("album00001")));
//        assertThat(albums.get(albumAllNum-1).getTitle(), is(equalTo("album20000")));

        int artistAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
//        assertThat(artistAllNum, is(2000));
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistAllNum);
        assertThat(artists.size(), is(artistAllNum));
        assertThat(artists.get(0).getTitle(), is(equalTo("artist00001")));
//        assertThat(artists.get(artistAllNum-1).getTitle(), is(equalTo("artist20000")));

        int genreAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
//        assertThat(genreAllNum, is(2000));
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, genreAllNum);
        assertThat(genres.size(), is(genreAllNum));
        assertThat(genres.get(0).getTitle(), is(equalTo("genre00001")));
//        assertThat(genres.get(genreAllNum-1).getTitle(), is(equalTo("genre20000")));
    }

    // @Test
    public void metaDataScan_null() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_TitleEmpty.csv");
        copyFile("art.png", InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        createFolderFiles2(mountPath, pairs);
        deleteFile(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        copyFile("FolderFileScan/test.wav", InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest/File8-00002.wav");
        copyFile("setDataSourceFail.mp3", InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest/setDataSourceFail.mp3");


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
        new Subscriber().mountWait(mountCounter)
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

        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();
        Log.d(TAG, "metaDataScanTest_MaxFileNum Folder File Scan Time "
                + String.valueOf(System.currentTimeMillis() - folderFileScanStart) + "[ms]");

        // MetaDataScan開始まで待機
        metaDataScanWait.await();
        long metaDataScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait.await();
        // MetaDataScan完了まで待機
        metaDataContentWait.await();

        Log.d(TAG, "metaDataScanTest_MaxFileNum MetaData Scan Time "
                + String.valueOf(System.currentTimeMillis() - metaDataScanStart) + "[ms]");

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtContent取得可能まで待機
        coverArtContentAvailableWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        scanCompleteWait.await();

        // 全Track
        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int trackAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackAllNum, is(2));
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackAllNum);
        assertThat(tracks.size(), is(trackAllNum));
        assertThat(tracks.get(0).getTitle(), is(equalTo("File8-00001")));
        assertThat(tracks.get(1).getTitle(), is(equalTo("File8-00002")));

        String filePathTrack1 = mContentManager.findFilePath(volumeId, tracks.get(0).getId());
        assertThat(filePathTrack1,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00001.mp3")));

        String filePathTrack2 = mContentManager.findFilePath(volumeId, tracks.get(1).getId());
        assertThat(filePathTrack2,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/File8-00002.wav")));

        // 全Album
        int albumAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        assertThat(albumAllNum, is(2));
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumAllNum);
        assertThat(albums.size(), is(albumAllNum));
        assertThat(albums.get(0).getTitle(), is(equalTo("")));
        assertThat(albums.get(1).getTitle(), is(equalTo("")));

        // Track in Album
        int trackNumInAlbum1 = mContentManager.findCategoryListItemNum(volumeId, albums.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum1, is(1));
        List<CategoryListItem> tracksInAlbum1 = mContentManager.findCategoryListItems(volumeId, albums.get(0).getId(), CategoryKind.SONG, 1, trackNumInAlbum1);
        assertThat(tracksInAlbum1.size(), is(trackNumInAlbum1));
        assertThat(tracksInAlbum1.get(0).getTitle(), is(equalTo("File8-00002")));

        String filePathTrackInAlbum1 = mContentManager.findFilePath(volumeId, tracksInAlbum1.get(0).getId());
        assertThat(filePathTrackInAlbum1,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/File8-00002.wav")));

        int trackNumInAlbum2 = mContentManager.findCategoryListItemNum(volumeId, albums.get(1).getId(), CategoryKind.SONG);
        assertThat(trackNumInAlbum2, is(1));
        List<CategoryListItem> tracksInAlbum2 = mContentManager.findCategoryListItems(volumeId, albums.get(1).getId(), CategoryKind.SONG, 1, trackNumInAlbum2);
        assertThat(tracksInAlbum2.size(), is(trackNumInAlbum2));
        assertThat(tracksInAlbum2.get(0).getTitle(), is(equalTo("File8-00001")));

        String filePathTrackInAlbum2 = mContentManager.findFilePath(volumeId, tracksInAlbum2.get(0).getId());
        assertThat(filePathTrackInAlbum2,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00001.mp3")));

        // 全Artist
        int artistAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artistAllNum, is(2));
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistAllNum);
        assertThat(artists.size(), is(artistAllNum));
        assertThat(artists.get(0).getTitle(), is(equalTo("artist00001")));
        assertThat(artists.get(1).getTitle(), is(equalTo("")));

        // Album in Artist
        int albumNumInArtist1 = mContentManager.findCategoryListItemNum(volumeId, artists.get(0).getId(), CategoryKind.ALBUM);
        assertThat(albumNumInArtist1, is(1));
        List<CategoryListItem> albumsInArtist1 = mContentManager.findCategoryListItems(volumeId, artists.get(0).getId(), CategoryKind.ALBUM, 1, albumNumInArtist1);
        assertThat(albumsInArtist1.size(), is(albumNumInArtist1));
        assertThat(albumsInArtist1.get(0).getTitle(), is(equalTo("")));

        int albumNumInArtist2 = mContentManager.findCategoryListItemNum(volumeId, artists.get(1).getId(), CategoryKind.ALBUM);
        assertThat(albumNumInArtist2, is(1));
        List<CategoryListItem> albumsInArtist2 = mContentManager.findCategoryListItems(volumeId, artists.get(1).getId(), CategoryKind.ALBUM, 1, albumNumInArtist2);
        assertThat(albumsInArtist2.size(), is(albumNumInArtist2));
        assertThat(albumsInArtist2.get(0).getTitle(), is(equalTo("")));

        // Track in Album in Artist
        int trackNuminAlbum1InArtist1 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist1.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNuminAlbum1InArtist1, is(1));
        List<CategoryListItem> tracksInAlbum1InArtist1 = mContentManager.findCategoryListItems(volumeId, albumsInArtist1.get(0).getId(), CategoryKind.SONG, 1, trackNuminAlbum1InArtist1);
        assertThat(tracksInAlbum1InArtist1.size(), is(trackNuminAlbum1InArtist1));
        assertThat(tracksInAlbum1InArtist1.get(0).getTitle(), is(equalTo("File8-00001")));

        String filePathTrackInAlbum1InArtist1 = mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist1.get(0).getId());
        assertThat(filePathTrackInAlbum1InArtist1,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00001.mp3")));

        int trackNuminAlbum1InArtist2 = mContentManager.findCategoryListItemNum(volumeId, albumsInArtist2.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNuminAlbum1InArtist2, is(1));
        List<CategoryListItem> tracksInAlbum1InArtist2 = mContentManager.findCategoryListItems(volumeId, albumsInArtist2.get(0).getId(), CategoryKind.SONG, 1, trackNuminAlbum1InArtist2);
        assertThat(tracksInAlbum1InArtist2.size(), is(trackNuminAlbum1InArtist2));
        assertThat(tracksInAlbum1InArtist2.get(0).getTitle(), is(equalTo("File8-00002")));

        String filePathTrackInAlbum1InArtist2 = mContentManager.findFilePath(volumeId, tracksInAlbum1InArtist2.get(0).getId());
        assertThat(filePathTrackInAlbum1InArtist2,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/File8-00002.wav")));

        // Track in Artist
        int trackNumInArtist1 = mContentManager.findCategoryListItemNum(volumeId, artists.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInArtist1, is(1));
        List<CategoryListItem> tracksInArtist1 = mContentManager.findCategoryListItems(volumeId, artists.get(0).getId(), CategoryKind.SONG, 1, trackNumInArtist1);
        assertThat(tracksInArtist1.size(), is(trackNumInArtist1));
        assertThat(tracksInArtist1.get(0).getTitle(), is(equalTo("File8-00001")));

        String filePathTrackInArtist1 = mContentManager.findFilePath(volumeId, tracksInArtist1.get(0).getId());
        assertThat(filePathTrackInArtist1,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00001.mp3")));

        int trackNumInArtist2 = mContentManager.findCategoryListItemNum(volumeId, artists.get(1).getId(), CategoryKind.SONG);
        assertThat(trackNumInArtist2, is(1));
        List<CategoryListItem> tracksInArtist2 = mContentManager.findCategoryListItems(volumeId, artists.get(1).getId(), CategoryKind.SONG, 1, trackNumInArtist2);
        assertThat(tracksInArtist2.size(), is(trackNumInArtist2));
        assertThat(tracksInArtist2.get(0).getTitle(), is(equalTo("File8-00002")));

        String filePathTrackInArtist2 = mContentManager.findFilePath(volumeId, tracksInArtist2.get(0).getId());
        assertThat(filePathTrackInArtist2,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/File8-00002.wav")));

        // 全Genre
        int genreAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        assertThat(genreAllNum, is(1));
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, genreAllNum);
        assertThat(genres.size(), is(genreAllNum));
        assertThat(genres.get(0).getTitle(), is(equalTo("")));

        // Track in Genre
        int trackNumInGenre1 = mContentManager.findCategoryListItemNum(volumeId, genres.get(0).getId(), CategoryKind.SONG);
        assertThat(trackNumInGenre1, is(2));
        List<CategoryListItem> tracksInGenre1 = mContentManager.findCategoryListItems(volumeId, genres.get(0).getId(), CategoryKind.SONG, 1, trackNumInGenre1);
        assertThat(tracksInGenre1.size(), is(trackNumInGenre1));
        assertThat(tracksInGenre1.get(0).getTitle(), is(equalTo("File8-00001")));
        assertThat(tracksInGenre1.get(1).getTitle(), is(equalTo("File8-00002")));

        String filePathTrackInGenre1 = mContentManager.findFilePath(volumeId, tracksInGenre1.get(0).getId());
        assertThat(filePathTrackInGenre1,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/Folder1-0001/Folder2-0001/Folder3-0001/Folder4-0001/Folder5-0001/Folder6-0001/Folder7-0001/File8-00001.mp3")));

        String filePathTrackInGenre2 = mContentManager.findFilePath(volumeId, tracksInGenre1.get(1).getId());
        assertThat(filePathTrackInGenre2,
                is(equalTo(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath()
                        + "/FolderFileScanTest/File8-00002.wav")));
    }

    // @Test
    public void metaDataScanTest_Unmounted() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MetaDataScanUnmount.csv");
//        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_TargetFolderFilePlaylist.csv");
        copyFile("art.png", InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        createFolderFiles2(mountPath, pairs);
        deleteFile(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe();

        mountUsb(mountPath, "UUID1");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();
        Log.d(TAG, "metaDataScanTest_MaxFileNum Folder File Scan Time "
                + String.valueOf(System.currentTimeMillis() - folderFileScanStart) + "[ms]");

        // MetaDataScan開始まで待機
        metaDataScanWait.await();
        long metaDataScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait.await();
//        // MetaDataScan完了まで待機
//        metaDataContentWait.await();

        Log.d(TAG, "metaDataScanTest_MaxFileNum MetaData Scan Time "
                + String.valueOf(System.currentTimeMillis() - metaDataScanStart) + "[ms]");

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(50));

        unmountUsb(mountPath, "UUID1");

        unmountCounter.await();

        trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(0));
    }

    // @Test
    public void multiDeviceTest_normal() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MultiDevice.csv");
        copyFile("art.png", InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        createFolderFiles2(mountPath, pairs);
        deleteFile(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch mountCounterUuid2 = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounterUuid2 = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch initContentCounterUuid2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileScanWaitUuid2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWaitUuid2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWaitUuid2 = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .mountWait(mountCounterUuid2)
                .unmountWait(unmountCounter)
                .unmountWait(unmountCounterUuid2)
                .initContentWait(initContentCounter)
                .initContentWait(initContentCounterUuid2)
                .folderFileScanWait(folderFileScanWait)
                .folderFileScanWait(folderFileScanWaitUuid2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWaitUuid2)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWaitUuid2)
                .subscribe();

        mountUsb(mountPath + "/UUID1", "UUID1");

        mountUsb(mountPath + "/UUID2", "UUID2");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // マウント通知まで待機
        mountCounterUuid2.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        unmountUsb(mountPath + "/UUID1", "UUID1");

        unmountCounter.await();

        // FolderFileScan開始まで待機
        folderFileScanWaitUuid2.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWaitUuid2.await();

        // FolderFileScan完了まで待機
        folderFileContentWait.await();
        Log.d(TAG, "metaDataScanTest_MaxFileNum Folder File Scan Time "
                + String.valueOf(System.currentTimeMillis() - folderFileScanStart) + "[ms]");

        // MetaDataScan開始まで待機
        metaDataScanWait.await();
        long metaDataScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait.await();
        // MetaDataScan完了まで待機
        metaDataContentWait.await();

        Log.d(TAG, "metaDataScanTest_MaxFileNum MetaData Scan Time "
                + String.valueOf(System.currentTimeMillis() - metaDataScanStart) + "[ms]");

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtContent取得可能まで待機
        coverArtContentAvailableWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        scanCompleteWaitUuid2.await();

        StorageVolumeInfo.Id volumeIdUuid2 = newStorageVolumeInfoId("UUID2");
        int trackAllNumUuid2 = mContentManager.findCategoryListItemNum(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackAllNumUuid2, is(1000));
        List<CategoryListItem> tracksUuid2 = mContentManager.findCategoryListItems(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackAllNumUuid2);
        assertThat(tracksUuid2.size(), is(trackAllNumUuid2));
        assertThat(tracksUuid2.get(0).getTitle(), is(equalTo("track01001")));
//        assertThat(tracks.get(trackAllNum-1).getTitle(), is(equalTo("track20000")));

        int albumAllNumUuid2 = mContentManager.findCategoryListItemNum(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        assertThat(albumAllNumUuid2, is(1000));
        List<CategoryListItem> albumsUuid2 = mContentManager.findCategoryListItems(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumAllNumUuid2);
        assertThat(albumsUuid2.size(), is(albumAllNumUuid2));
        assertThat(albumsUuid2.get(0).getTitle(), is(equalTo("album01001")));
//        assertThat(albums.get(albumAllNum-1).getTitle(), is(equalTo("album20000")));

        int artistAllNumUuid2 = mContentManager.findCategoryListItemNum(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artistAllNumUuid2, is(1000));
        List<CategoryListItem> artistsUuid2 = mContentManager.findCategoryListItems(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistAllNumUuid2);
        assertThat(artistsUuid2.size(), is(artistAllNumUuid2));
        assertThat(artistsUuid2.get(0).getTitle(), is(equalTo("artist01001")));
//        assertThat(artists.get(artistAllNum-1).getTitle(), is(equalTo("artist20000")));

        int genreAllNumUuid2 = mContentManager.findCategoryListItemNum(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        assertThat(genreAllNumUuid2, is(1000));
        List<CategoryListItem> genresUuid2 = mContentManager.findCategoryListItems(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, genreAllNumUuid2);
        assertThat(genresUuid2.size(), is(genreAllNumUuid2));
        assertThat(genresUuid2.get(0).getTitle(), is(equalTo("genre01001")));
//        assertThat(genres.get(genreAllNum-1).getTitle(), is(equalTo("genre20000")));

    }

    // @Test
    public void multiDeviceTest_normal2() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MultiDevice.csv");
        copyFile("art.png", InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        createFolderFiles2(mountPath, pairs);
        deleteFile(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch mountCounterUuid2 = new CountDownLatch(1);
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
        CountDownLatch scanCompleteWaitUuid2 = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .mountWait(mountCounterUuid2)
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
                .scanCompleteWait(scanCompleteWaitUuid2)
                .subscribe();

        mountUsb(mountPath + "/UUID1", "UUID1");

        mountUsb(mountPath + "/UUID2", "UUID2");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // マウント通知まで待機
        mountCounterUuid2.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        folderFileContentWait.await();
        Log.d(TAG, "metaDataScanTest_MaxFileNum Folder File Scan Time "
                + String.valueOf(System.currentTimeMillis() - folderFileScanStart) + "[ms]");

        // MetaDataScan開始まで待機
        metaDataScanWait.await();
        long metaDataScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait.await();
        // MetaDataScan完了まで待機
        metaDataContentWait.await();

        Log.d(TAG, "metaDataScanTest_MaxFileNum MetaData Scan Time "
                + String.valueOf(System.currentTimeMillis() - metaDataScanStart) + "[ms]");

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtContent取得可能まで待機
        coverArtContentAvailableWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int trackAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackAllNum, is(1000));
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackAllNum);
        assertThat(tracks.size(), is(trackAllNum));
        assertThat(tracks.get(0).getTitle(), is(equalTo("track00001")));
//        assertThat(tracks.get(trackAllNum-1).getTitle(), is(equalTo("track20000")));

        int albumAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        assertThat(albumAllNum, is(1000));
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumAllNum);
        assertThat(albums.size(), is(albumAllNum));
        assertThat(albums.get(0).getTitle(), is(equalTo("album00001")));
//        assertThat(albums.get(albumAllNum-1).getTitle(), is(equalTo("album20000")));

        int artistAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artistAllNum, is(1000));
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistAllNum);
        assertThat(artists.size(), is(artistAllNum));
        assertThat(artists.get(0).getTitle(), is(equalTo("artist00001")));
//        assertThat(artists.get(artistAllNum-1).getTitle(), is(equalTo("artist20000")));

        int genreAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        assertThat(genreAllNum, is(1000));
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, genreAllNum);
        assertThat(genres.size(), is(genreAllNum));
        assertThat(genres.get(0).getTitle(), is(equalTo("genre00001")));
//        assertThat(genres.get(genreAllNum-1).getTitle(), is(equalTo("genre20000")));


        scanCompleteWaitUuid2.await();

        StorageVolumeInfo.Id volumeIdUuid2 = newStorageVolumeInfoId("UUID2");
        int trackAllNumUuid2 = mContentManager.findCategoryListItemNum(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackAllNumUuid2, is(1000));
        List<CategoryListItem> tracksUuid2 = mContentManager.findCategoryListItems(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackAllNumUuid2);
        assertThat(tracksUuid2.size(), is(trackAllNumUuid2));
        assertThat(tracksUuid2.get(0).getTitle(), is(equalTo("track01001")));
//        assertThat(tracks.get(trackAllNum-1).getTitle(), is(equalTo("track20000")));

        int albumAllNumUuid2 = mContentManager.findCategoryListItemNum(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        assertThat(albumAllNumUuid2, is(1000));
        List<CategoryListItem> albumsUuid2 = mContentManager.findCategoryListItems(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumAllNumUuid2);
        assertThat(albumsUuid2.size(), is(albumAllNumUuid2));
        assertThat(albumsUuid2.get(0).getTitle(), is(equalTo("album01001")));
//        assertThat(albums.get(albumAllNum-1).getTitle(), is(equalTo("album20000")));

        int artistAllNumUuid2 = mContentManager.findCategoryListItemNum(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artistAllNumUuid2, is(1000));
        List<CategoryListItem> artistsUuid2 = mContentManager.findCategoryListItems(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistAllNumUuid2);
        assertThat(artistsUuid2.size(), is(artistAllNumUuid2));
        assertThat(artistsUuid2.get(0).getTitle(), is(equalTo("artist01001")));
//        assertThat(artists.get(artistAllNum-1).getTitle(), is(equalTo("artist20000")));

        int genreAllNumUuid2 = mContentManager.findCategoryListItemNum(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        assertThat(genreAllNumUuid2, is(1000));
        List<CategoryListItem> genresUuid2 = mContentManager.findCategoryListItems(volumeIdUuid2, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, genreAllNumUuid2);
        assertThat(genresUuid2.size(), is(genreAllNumUuid2));
        assertThat(genresUuid2.get(0).getTitle(), is(equalTo("genre01001")));
//        assertThat(genres.get(genreAllNum-1).getTitle(), is(equalTo("genre20000")));

    }

    // @Test
    public void multiDeviceTest_normal3() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MultiDevice.csv");
        copyFile("art.png", InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        createFolderFiles2(mountPath, pairs);
        deleteFile(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch mountCounterUuid2 = new CountDownLatch(1);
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
        CountDownLatch scanCompleteWaitUuid2 = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .mountWait(mountCounterUuid2)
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
                .scanCompleteWait(scanCompleteWaitUuid2)
                .subscribe();

        mountUsb(mountPath + "/UUID1", "UUID1");

        mountUsb(mountPath + "/UUID2", "UUID2");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();

        // マウント通知まで待機
        mountCounterUuid2.await();

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        unmountUsb(mountPath + "/UUID2", "UUID2");
        unmountCounter.await();

        // FolderFileScan完了まで待機
        folderFileContentWait.await();
        Log.d(TAG, "metaDataScanTest_MaxFileNum Folder File Scan Time "
                + String.valueOf(System.currentTimeMillis() - folderFileScanStart) + "[ms]");

        // MetaDataScan開始まで待機
        metaDataScanWait.await();
        long metaDataScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait.await();
        // MetaDataScan完了まで待機
        metaDataContentWait.await();

        Log.d(TAG, "metaDataScanTest_MaxFileNum MetaData Scan Time "
                + String.valueOf(System.currentTimeMillis() - metaDataScanStart) + "[ms]");

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtContent取得可能まで待機
        coverArtContentAvailableWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        scanCompleteWait.await();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int trackAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackAllNum, is(1000));
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG, 1, trackAllNum);
        assertThat(tracks.size(), is(trackAllNum));
        assertThat(tracks.get(0).getTitle(), is(equalTo("track00001")));
//        assertThat(tracks.get(trackAllNum-1).getTitle(), is(equalTo("track20000")));

        int albumAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
        assertThat(albumAllNum, is(1000));
        List<CategoryListItem> albums = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM, 1, albumAllNum);
        assertThat(albums.size(), is(albumAllNum));
        assertThat(albums.get(0).getTitle(), is(equalTo("album00001")));
//        assertThat(albums.get(albumAllNum-1).getTitle(), is(equalTo("album20000")));

        int artistAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
        assertThat(artistAllNum, is(1000));
        List<CategoryListItem> artists = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, artistAllNum);
        assertThat(artists.size(), is(artistAllNum));
        assertThat(artists.get(0).getTitle(), is(equalTo("artist00001")));
//        assertThat(artists.get(artistAllNum-1).getTitle(), is(equalTo("artist20000")));

        int genreAllNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE);
        assertThat(genreAllNum, is(1000));
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.GENRE, 1, genreAllNum);
        assertThat(genres.size(), is(genreAllNum));
        assertThat(genres.get(0).getTitle(), is(equalTo("genre00001")));
//        assertThat(genres.get(genreAllNum-1).getTitle(), is(equalTo("genre20000")));

    }

    // @Test
    public void shutdownTest_normal1() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MetaDataScanUnmount.csv");
//        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_TargetFolderFilePlaylist.csv");
        copyFile("art.png", InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        createFolderFiles2(mountPath, pairs);
        deleteFile(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        CountDownLatch scanPendingWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .scanCompleteWait(scanCompleteWait)
                .scanPendingWait(scanPendingWait)

                .subscribe();

        mountUsb(mountPath, "UUID1");
        mountUsb(mountPath + "/Folder1-0001", "UUID2");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        MddbModule.stop();

        scanPendingWait.await();


        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(0));
    }

    // @Test
    public void shutdownTest_normal2() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MetaDataScanUnmount.csv");
//        List<String> filePaths = CsvReader.reader(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_TargetFolderFilePlaylist.csv");
        copyFile("art.png", InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        createFolderFiles2(mountPath, pairs);
        deleteFile(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
            .unmountWait(unmountCounter)
            .initContentWait(initContentCounter)
            .folderFileScanWait(folderFileScanWait)
            .folderFileContentAvailableWait(folderFileContentAvailableWait)
            .folderFileContentAllWait(folderFileContentWait)
            .metaDataScanWait(metaDataScanWait)
            .metaDataContentAvailableWait(metaDataContentAvailableWait)
            .metaDataContentWait(metaDataContentWait)
            .scanCompleteWait(scanCompleteWait)
            .subscribe();

        mountUsb(mountPath, "UUID1");
        mountUsb(mountPath + "/Folder1-0001", "UUID2");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        MddbModule.stop();

        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
        int trackNum = mContentManager.findCategoryListItemNum(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
        assertThat(trackNum, is(0));
    }






    // @Test
    public void systemResetTest_normal1() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/FolderFileScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MultiDevice.csv");
        copyFile("art.png", InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");
        createFolderFiles2(mountPath, pairs);
        deleteFile(InstrumentationRegistry.getTargetContext().getFilesDir() + "/art.png");

        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileScanWaitRescan = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWaitRescan = new CountDownLatch(1);
        new Subscriber().mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileScanWait(folderFileScanWaitRescan)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
//                .scanCompleteWait(scanCompleteWait)
                .scanCompleteWait(scanCompleteWaitRescan)
                .subscribe();

        mountUsb(mountPath + "/UUID1", "UUID1");
        mountUsb(mountPath + "/UUID2", "UUID2");

        // マウント通知まで待機
        mountCounter.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter.await();
        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        long folderFileScanStart = System.currentTimeMillis();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait.await();

        MddbModule.systemReset();
        unmountUsb(mountPath + "/UUID1", "UUID1");
        folderFileScanWaitRescan.await();
        scanCompleteWaitRescan.await();
    }

//
//    // @Test
//    public void findKeywordSearchList_normal_001() throws Exception {
//        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
//        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
//        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);
//
//        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
//            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
//        }
//        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
//            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
//        }
//        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
//        if (Files.exists(Paths.get(mountPath))) {
//            deleteFolder(Paths.get(mountPath));
//        }
//        // テストファイルをコピー
//        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
//        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "FolderFileScan/FolderFileScanTest_MetaDataScanUnmount.csv");
//        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
//
//        CountDownLatch mountCounter = new CountDownLatch(1);
//        CountDownLatch unmountCounter = new CountDownLatch(1);
//        CountDownLatch initContentCounter = new CountDownLatch(3);
//        CountDownLatch folderFileScanWait = new CountDownLatch(1);
//        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
//        CountDownLatch folderFileContentWait = new CountDownLatch(1);
//        CountDownLatch metaDataScanWait = new CountDownLatch(1);
//        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
//        CountDownLatch metaDataContentWait = new CountDownLatch(1);
//        CountDownLatch coverArtScanWait = new CountDownLatch(1);
//        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
//        CountDownLatch coverArtContentWait = new CountDownLatch(1);
//        CountDownLatch scanCompleteWait = new CountDownLatch(1);
//        new Subscriber().mountWait(mountCounter)
//                .unmountWait(unmountCounter)
//                .initContentWait(initContentCounter)
//                .folderFileScanWait(folderFileScanWait)
//                .folderFileContentAvailableWait(folderFileContentAvailableWait)
//                .folderFileContentAllWait(folderFileContentWait)
//                .metaDataScanWait(metaDataScanWait)
//                .metaDataContentAvailableWait(metaDataContentAvailableWait)
//                .metaDataContentWait(metaDataContentWait)
//                .coverArtScanWait(coverArtScanWait)
//                .coverArtContentAvailableWait(coverArtContentAvailableWait)
//                .coverArtContentWait(coverArtContentWait)
//                .scanCompleteWait(scanCompleteWait)
//                .subscribe();
//
//        mountUsb(mountPath, "UUID1");
//
//        // マウント通知まで待機
//        mountCounter.await();
//        // コンテンツ初期状態通知まで待機
//        initContentCounter.await();
//
//        // FolderFileScan開始まで待機
//        folderFileScanWait.await();
//        long folderFileScanStart = System.currentTimeMillis();
//        // FolderFileContent取得可能まで待機
//        folderFileContentAvailableWait.await();
//        // FolderFileScan完了まで待機
//        folderFileContentWait.await();
//        Log.d(TAG, "metaDataScanTest_MaxFileNum Folder File Scan Time "
//                + String.valueOf(System.currentTimeMillis() - folderFileScanStart) + "[ms]");
//
//        // MetaDataScan開始まで待機
//        metaDataScanWait.await();
//        long metaDataScanStart = System.currentTimeMillis();
//        // FolderFileContent取得可能まで待機
//        metaDataContentAvailableWait.await();
//
//        StorageVolumeInfo.Id volumeId = newStorageVolumeInfoId("UUID1");
//        CategoryKeywordSearchToken artistToken = mContentManager.startCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST);
//        CategoryKeywordSearchToken trackToken = mContentManager.startCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.SONG);
//        CategoryKeywordSearchToken albumToken = mContentManager.startCategoryKeywordSearch(volumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.ALBUM);
//
//        List<CategoryListItem> artists = mContentManager.findCategoryKeywordSearch(artistToken, "Artist");
//        for (CategoryListItem item : artists) {
//            Log.d("TEST", item.toString());
//        }
//        List<CategoryListItem> albums = mContentManager.findCategoryKeywordSearch(albumToken, "Album");
//        for (CategoryListItem item : albums) {
//            Log.d("TEST", item.toString());
//        }
//        List<CategoryListItem> tracks = mContentManager.findCategoryKeywordSearch(trackToken, "Track002");
//        for (CategoryListItem item : tracks) {
//            Log.d("TEST", item.toString());
//        }
//
//        // MetaDataScan完了まで待機
//        metaDataContentWait.await();
//
//        artists = mContentManager.findCategoryKeywordSearch(artistToken, "Artist");
//        for (CategoryListItem item : artists) {
//            Log.d("TEST", item.toString());
//        }
//        albums = mContentManager.findCategoryKeywordSearch(albumToken, "Album");
//        for (CategoryListItem item : albums) {
//            Log.d("TEST", item.toString());
//        }
//        tracks = mContentManager.findCategoryKeywordSearch(trackToken, "Track002");
//        for (CategoryListItem item : tracks) {
//            Log.d("TEST", item.toString());
//        }
//
//        Log.d(TAG, "metaDataScanTest_MaxFileNum MetaData Scan Time "
//                + String.valueOf(System.currentTimeMillis() - metaDataScanStart) + "[ms]");
//
//        // CoverArtScan開始まで待機
//        coverArtScanWait.await();
//        // CoverArtContent取得可能まで待機
//        coverArtContentAvailableWait.await();
//        // CoverArtScan完了まで待機
//        coverArtContentWait.await();
//
//        scanCompleteWait.await();
//
//    }

    private void mountUsb(String mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, mountPath, uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    private void unmountUsb(String mountPath, String uuid) throws Exception {
        Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_UNMOUNTED, mountPath, uuid);
        StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
    }

    private List<CheckItem> newCheckItemList(List<FolderFileListItem> items) {
        List<CheckItem> list = new ArrayList<>();
        for (FolderFileListItem item : items) {
            list.add(new CheckItem(item.getFolderFileKind(), item.getTitle()));
        }
        return list;
    }

    private FolderFileListItem.Id findItemId(List<FolderFileListItem> items, String name) {
        for (FolderFileListItem item : items) {
            if (item.getTitle().equals(name)) {
                return item.getFolderFileListItemId();
            }
        }
        throw new IllegalArgumentException("cannot find " + name);
    }

    static class CheckItem {
        @FolderFileKind
        int type;
        String name;

        CheckItem(@FolderFileKind int type, String name) {
            this.type = type;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CheckItem)) return false;
            CheckItem f = (CheckItem) o;
            return type == f.type &&
                    Objects.equals(name, f.name);
        }

        @Override
        public String toString() {
            return "Item: type=" + type + ", name=" + name;
        }
    }
}
