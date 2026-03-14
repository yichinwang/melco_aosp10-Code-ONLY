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
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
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
public class SoftwareTest_GenerationManageTest {
    private static final String TAG = SoftwareTest_GenerationManageTest.class.getSimpleName();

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

    @Before
    public void setUp() {

        mStorageScanner = (StorageScannerImpl) MddbModule.getStorageScanner();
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

    @After
    public void tearDown() {
        MddbModule.stop();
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
    public void dummy(){

    }


    // @Test
    public void generationManage_single_usb_normal() throws Exception {
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        String UUID1 = "UUID1";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    // @Test
    public void generationManage_multi_usb_normal() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

        //事前スキャン実施のデバイス数
        int deviceNum = 8;

        CountDownLatch mountCounter = new CountDownLatch(deviceNum+1);
        CountDownLatch unmountCounter = new CountDownLatch(deviceNum);
        CountDownLatch initContentCounter = new CountDownLatch(3*deviceNum);
        CountDownLatch folderFileScanWait = new CountDownLatch(deviceNum);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(deviceNum);
        CountDownLatch folderFileContentWait = new CountDownLatch(deviceNum);
        CountDownLatch metaDataScanWait = new CountDownLatch(deviceNum);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(deviceNum);
        CountDownLatch metaDataContentWait = new CountDownLatch(deviceNum);
        CountDownLatch coverArtScanWait = new CountDownLatch(deviceNum);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(deviceNum);
        CountDownLatch coverArtContentWait = new CountDownLatch(deviceNum);
        CountDownLatch scanCompleteWait = new CountDownLatch(deviceNum);

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)

                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";
        String UUID3  = "UUID3";
        String UUID4  = "UUID4";
        String UUID5  = "UUID5";
        String UUID6  = "UUID6";
        String UUID7  = "UUID7";
        String UUID8  = "UUID8";
        String UUID9  = "UUID9";
        String UUID10 = "UUID10";

        //USB1をマウント
        mountUsb(mountPath, UUID1);
        mountUsb(mountPath, UUID2);
        mountUsb(mountPath, UUID3);
        mountUsb(mountPath, UUID4);
        mountUsb(mountPath, UUID5);
        mountUsb(mountPath, UUID6);
        mountUsb(mountPath, UUID7);
        mountUsb(mountPath, UUID8);
        mountUsb(mountPath, UUID9);

        //Scan完了まで待機
        scanCompleteWait.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    // @Test
    public void generationManage_single_usb_no_unmount_scanstart() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        new Subscriber()
                .mountWait(mountCounter)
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

        String UUID1  = "UUID1";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //スキャン結果の確認
         int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    // @Test
    public void generationManage_single_usb_no_unmount_folderfile() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        new Subscriber()
                .mountWait(mountCounter)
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

        String UUID1  = "UUID1";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    // @Test
    public void generationManage_single_usb_no_unmount_metadatastart() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        new Subscriber()
                .mountWait(mountCounter)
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

        String UUID1  = "UUID1";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    // @Test
    public void generationManage_single_usb_no_unmount_coverartstart() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        new Subscriber()
                .mountWait(mountCounter)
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

        String UUID1  = "UUID1";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }


    // @Test
    public void generationManage_multi_usb_no_unmount_scanstart( ) throws Exception {
        //複数本接続/スキャン時削除できるUSBなし
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)
                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtContent取得可能まで待機
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //USB2をマウント
        mountUsb(mountPath, UUID2);

        // マウント通知まで待機
        mountCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    // @Test
    public void generationManage_multi_usb_no_unmount_folderfile( ) throws Exception {
        //複数本接続/スキャン時削除できるUSBなし
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)
                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //USB2をマウント
        mountUsb(mountPath, UUID2);

        // マウント通知まで待機
        mountCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }



    // @Test
    public void generationManage_multi_usb_no_unmount_metadata( ) throws Exception {
        //複数本接続/スキャン時削除できるUSBなし
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)
                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //USB2をマウント
        mountUsb(mountPath, UUID2);

        // マウント通知まで待機
        mountCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID2);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }


    // @Test
    public void generationManage_multi_usb_no_unmount_coverart( ) throws Exception {
        //複数本接続/スキャン時削除できるUSBなし
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)
                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //USB2をマウント
        mountUsb(mountPath, UUID2);

        // マウント通知まで待機
        mountCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID2);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    //複数本接続/スキャン時削除できるUSBあり
    // @Test
    public void generationManage_multi_usb_unmount_scanstart() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)
                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //USB1をアンマウント
        unmountUsb(mountPath, UUID1);

        //USB2をマウント
        mountUsb(mountPath, UUID2);

        // マウント通知まで待機
        mountCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID2);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    //複数本接続/スキャン時削除できるUSBあり
    // @Test
    public void generationManage_multi_usb_unmount_folderfile() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)
                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //USB1をアンマウント
        unmountUsb(mountPath, UUID1);

        //USB2をマウント
        mountUsb(mountPath, UUID2);

        // マウント通知まで待機
        mountCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID2);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    //複数本接続/スキャン時削除できるUSBあり
    // @Test
    public void generationManage_multi_usb_unmount_metadata() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)
                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //USB1をアンマウント
        unmountUsb(mountPath, UUID1);

        //USB2をマウント
        mountUsb(mountPath, UUID2);

        // マウント通知まで待機
        mountCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID2);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    //複数本接続/スキャン時削除できるUSBあり
    // @Test
    public void generationManage_multi_usb_unmount_coverart() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)
                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //USB1をアンマウント
        unmountUsb(mountPath, UUID1);

        //USB2をマウント
        mountUsb(mountPath, UUID2);

        // マウント通知まで待機
        mountCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID2);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }


    //複数本接続/ERROR終了/再接続/スキャン時削除できるUSBなし
    // @Test
    public void generationManage_multi_usb_reconnect_no_unmount() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/GenerationManagementTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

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

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)
                .subscribe();

        String UUID1  = "UUID1";
        String UUID2  = "UUID2";

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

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

        // CoverArtScan開始まで待機
        coverArtScanWait.await();
        // CoverArtScan完了まで待機
        coverArtContentWait.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //USB1をアンマウント
        unmountUsb(mountPath, UUID1);

        //USB2をマウント
        mountUsb(mountPath, UUID2);

        // マウント通知まで待機
        mountCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //USB1をマウント
        mountUsb(mountPath, UUID1);

        // マウント通知まで待機
        mountCounter.await();

        //Scan完了まで待機
        scanCompleteWait.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));
    }

    //複数本接続/ERROR終了/再接続/スキャン時削除できるUSBあり
    // @Test
    public void generationManage_multi_usb_reconnect_unmount() throws Exception {
        //テストデータをコピー
        TagOptionSingleton.getInstance().setWavOptions(WavOptions.READ_INFO_ONLY);
        TagOptionSingleton.getInstance().setWavSaveOptions(WavSaveOptions.SAVE_BOTH);
        TagOptionSingleton.getInstance().setWavSaveOrder(WavSaveOrder.INFO_THEN_ID3);

        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumCoverArt"));
        }
        if (Files.exists(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"))) {
            deleteFolder(Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));
        }
        String mountPath = InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtScanTest";
        if (Files.exists(Paths.get(mountPath))) {
            deleteFolder(Paths.get(mountPath));
        }
        // テストファイルをコピー
        TestFileManager.loadTestFile("AlbumArtFile", InstrumentationRegistry.getTargetContext().getFilesDir() + "/AlbumArtFile");
        List<Pair<String, MetaData>> pairs = CsvReader.read(InstrumentationRegistry.getTargetContext(), "AlbumArtScan/ArtistTheScanTest.csv");
        createFolderFilesWithAlbumArt(mountPath, pairs, Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getAbsolutePath(), "AlbumArtFile"));

        //事前スキャン実施のデバイス数
        int deviceNum = 8;

        CountDownLatch mountCounter = new CountDownLatch(deviceNum+1);
        CountDownLatch unmountCounter = new CountDownLatch(4);
        CountDownLatch initContentCounter = new CountDownLatch(3*deviceNum);
        CountDownLatch folderFileScanWait = new CountDownLatch(deviceNum);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(deviceNum);
        CountDownLatch folderFileContentWait = new CountDownLatch(deviceNum);
        CountDownLatch metaDataScanWait = new CountDownLatch(deviceNum);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(deviceNum);
        CountDownLatch metaDataContentWait = new CountDownLatch(deviceNum);
        CountDownLatch coverArtScanWait = new CountDownLatch(deviceNum);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(deviceNum);
        CountDownLatch coverArtContentWait = new CountDownLatch(deviceNum);
        CountDownLatch scanCompleteWait = new CountDownLatch(deviceNum);

        CountDownLatch mountCounter2 = new CountDownLatch(1);
        CountDownLatch unmountCounter2 = new CountDownLatch(1);
        CountDownLatch initContentCounter2 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait2 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait2 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait2 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait2 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait2 = new CountDownLatch(1);

        CountDownLatch mountCounter3 = new CountDownLatch(1);
        CountDownLatch unmountCounter3 = new CountDownLatch(1);
        CountDownLatch initContentCounter3 = new CountDownLatch(3);
        CountDownLatch folderFileScanWait3 = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait3 = new CountDownLatch(1);
        CountDownLatch folderFileContentWait3 = new CountDownLatch(1);
        CountDownLatch metaDataScanWait3 = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait3 = new CountDownLatch(1);
        CountDownLatch metaDataContentWait3 = new CountDownLatch(1);
        CountDownLatch coverArtScanWait3 = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait3 = new CountDownLatch(1);
        CountDownLatch coverArtContentWait3 = new CountDownLatch(1);
        CountDownLatch scanCompleteWait3 = new CountDownLatch(1);


        new Subscriber()
                .mountWait(mountCounter)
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

                .mountWait(mountCounter2)
                .initContentWait(initContentCounter2)
                .folderFileScanWait(folderFileScanWait2)
                .folderFileContentAvailableWait(folderFileContentAvailableWait2)
                .folderFileContentAllWait(folderFileContentWait2)
                .metaDataScanWait(metaDataScanWait2)
                .metaDataContentAvailableWait(metaDataContentAvailableWait2)
                .metaDataContentWait(metaDataContentWait2)
                .coverArtScanWait(coverArtScanWait2)
                .coverArtContentAvailableWait(coverArtContentAvailableWait2)
                .coverArtContentWait(coverArtContentWait2)
                .scanCompleteWait(scanCompleteWait2)

                .mountWait(mountCounter3)
                .initContentWait(initContentCounter3)
                .folderFileScanWait(folderFileScanWait3)
                .folderFileContentAvailableWait(folderFileContentAvailableWait3)
                .folderFileContentAllWait(folderFileContentWait3)
                .metaDataScanWait(metaDataScanWait3)
                .metaDataContentAvailableWait(metaDataContentAvailableWait3)
                .metaDataContentWait(metaDataContentWait3)
                .coverArtScanWait(coverArtScanWait3)
                .coverArtContentAvailableWait(coverArtContentAvailableWait3)
                .coverArtContentWait(coverArtContentWait3)
                .scanCompleteWait(scanCompleteWait3)

                .subscribe();
        String UUID1  = "UUID1";
        String UUID2  = "UUID2";
        String UUID3  = "UUID3";
        String UUID4  = "UUID4";
        String UUID5  = "UUID5";
        String UUID6  = "UUID6";
        String UUID7  = "UUID7";
        String UUID8  = "UUID8";
        String UUID9  = "UUID9";
        String UUID10 = "UUID10";


        mountUsb(mountPath + "/" + UUID2, UUID2);
        mountUsb(mountPath + "/" + UUID3, UUID3);
        mountUsb(mountPath + "/" + UUID4, UUID4);
        mountUsb(mountPath + "/" + UUID5, UUID5);
        mountUsb(mountPath + "/" + UUID6, UUID6);
        mountUsb(mountPath + "/" + UUID7, UUID7);
        mountUsb(mountPath + "/" + UUID8, UUID8);
        mountUsb(mountPath + "/" + UUID9, UUID9);
        //mountUsb(mountPath + "/" + UUID10, UUID10);


        mountCounter.await();

        //スキャン完了待機
        scanCompleteWait.await();

        //****************************************************************
        //試験対象USBの挿入
        mountUsb(mountPath + "/" + UUID1, UUID1);

        //Scan開始前に最大DBサイズ変更


        // マウント通知まで待機
        mountCounter2.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter2.await();

        //Scan完了まで待機
        scanCompleteWait2.await();

        //スキャン結果の確認
        int scanStatus = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus, is(ScanStatus.COMPLETE));

        unmountUsb(mountPath + "/" + UUID6, UUID6);
        unmountUsb(mountPath + "/" + UUID7, UUID7);
        unmountUsb(mountPath + "/" + UUID8, UUID8);
        unmountUsb(mountPath + "/" + UUID9, UUID9);
        unmountCounter.await();


        //USB1を抜去
        unmountUsb(mountPath + "/" + UUID1, UUID1);
        unmountCounter2.await();

        //****************************************************************
        //USB1を再接続
        mountUsb(mountPath + "/" + UUID1, UUID1);


        // マウント通知まで待機
        mountCounter3.await();
        // コンテンツ初期状態通知まで待機
        initContentCounter3.await();

        // FolderFileScan開始まで待機
        folderFileScanWait3.await();
        // FolderFileContent取得可能まで待機
        folderFileContentAvailableWait3.await();
        // FolderFileScan完了まで待機
        folderFileContentWait3.await();

        // MetaDataScan開始まで待機
        metaDataScanWait3.await();
        // FolderFileContent取得可能まで待機
        metaDataContentAvailableWait3.await();
        // MetaDataScan完了まで待機
        metaDataContentWait3.await();

        // CoverArtScan開始まで待機
        coverArtScanWait3.await();
        // CoverArtScan完了まで待機
        coverArtContentWait3.await();

        //Scan完了まで待機
        scanCompleteWait3.await();

        //スキャン結果の確認
        int scanStatus2 = mContentManager.getScanStatus(UUID1);
        assertThat(scanStatus2, is(ScanStatus.COMPLETE));
    }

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
