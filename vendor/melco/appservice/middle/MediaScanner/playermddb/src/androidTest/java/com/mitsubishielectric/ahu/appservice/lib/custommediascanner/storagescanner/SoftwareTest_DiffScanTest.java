/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MddbModule;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.CategoryListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManagerTestUtil;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImpl;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagedevicereceiver.StorageDeviceReceiverImplTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager.FOLDERFILELIST_ROOT_ID;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;


@RunWith(AndroidJUnit4.class)
public class SoftwareTest_DiffScanTest {

    private static final String TAG = SoftwareTest_DiffScanTest.class.getSimpleName();
    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
    private ContentManagerImpl mContentManager;
    private StorageDeviceReceiverImpl mReceiver;
    private Locale mLocale = new Locale("en", "US");
    private Context mContext = InstrumentationRegistry.getTargetContext();
    private static final String ROOT_DIR = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/DiffScanTest";

    ///////////////////////////////////////////////////////////////////////////////////////////////
    //実機試験かどうかのフラグ
    private boolean mIsSwTest = false;

    ///////////////////////////////////////////////////////////////////////////////////////////////
    //実機試験の場合は「VolumeID」を変更すること
    private String mVolumeId = "UUID1";

    private StorageVolumeInfo.Id mStorageVolumeId = ContentManagerTestUtil.newStorageVolumeInfoId(mVolumeId);
    private String coverArtDirectoryPath = Paths.get(mContext.getFilesDir().getPath(), "AlbumCoverArt",mVolumeId).toString();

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

        //結合試験はオンメモリ
        if(!mIsSwTest) {
            // USBマウントパスを試験用に書き換える
            StorageDeviceReceiverImplTest.setUsbMountPath(mReceiver, mMountPathBase);

            // インメモリDBに変更する
            ContentManagerTestUtil.setDatabaseFactory(mContentManager, mContext, mLocale);
            ContentManagerTestUtil.setMediaContentDatabaseFactoryNonClose(mContentManager, mContext, mLocale);
        }

        // MDDB開始
        MddbModule.start(mContext, mLocale, Charset.defaultCharset());
    }

    @After
    public void tearDown() {
        MddbModule.stop();
        mContentManager.systemReset();
        TestFileManager.clearUpdateFileList();
        ContentManagerTestUtil.closeDataBase();
    }

    class Subscriber {
        private CountDownLatch mMountCounter;
        private CountDownLatch mUnmountCounter;
        private CountDownLatch mInitContentCounter;
        private CountDownLatch mFolderFileScanWait;
        private List<CountDownLatch> mFolderFileContentAvailableWaits;
        private List<CountDownLatch> mFolderFileContentGetWaits;
        private CountDownLatch mFolderFileContentWait;
        private CountDownLatch mMetaDataScanWait;
        private CountDownLatch mMetaDataContentAvailableWait;
        private CountDownLatch mMetaDataContentWait;
        private CountDownLatch mCoverArtScanWait;
        private CountDownLatch mCoverArtContentAvailableWait;
        private CountDownLatch mCoverArtContentWait;
        private CountDownLatch mScanCompleteWait;

        Subscriber mountWait(CountDownLatch countDownLatch) {
            mMountCounter = countDownLatch;
            return this;
        }
        Subscriber unmountWait(CountDownLatch countDownLatch) {
            mUnmountCounter = countDownLatch;
            return this;
        }
        Subscriber initContentWait(CountDownLatch countDownLatch) {
            mInitContentCounter = countDownLatch;
            return this;
        }
        Subscriber folderFileScanWait(CountDownLatch countDownLatch) {
            mFolderFileScanWait = countDownLatch;
            return this;
        }
        Subscriber folderFileContentAvailableWait(CountDownLatch countDownLatch) {
            mFolderFileContentAvailableWaits = new ArrayList<>();
            mFolderFileContentAvailableWaits.add(countDownLatch);
            return this;
        }
        Subscriber folderFileContentAvailableWaits(List<CountDownLatch> countDownLatchs) {
            mFolderFileContentAvailableWaits = countDownLatchs;
            return this;
        }
        Subscriber folderFileContentAllWait(CountDownLatch countDownLatch) {
            mFolderFileContentWait = countDownLatch;
            return this;
        }
        Subscriber metaDataScanWait(CountDownLatch countDownLatch) {
            mMetaDataScanWait = countDownLatch;
            return this;
        }
        Subscriber metaDataContentAvailableWait(CountDownLatch countDownLatch) {
            mMetaDataContentAvailableWait = countDownLatch;
            return this;
        }
        Subscriber metaDataContentWait(CountDownLatch countDownLatch) {
            mMetaDataContentWait = countDownLatch;
            return this;
        }
        Subscriber coverArtScanWait(CountDownLatch countDownLatch) {
            mCoverArtScanWait = countDownLatch;
            return this;
        }
        Subscriber coverArtContentAvailableWait(CountDownLatch countDownLatch) {
            mCoverArtContentAvailableWait = countDownLatch;
            return this;
        }
        Subscriber coverArtContentWait(CountDownLatch countDownLatch) {
            mCoverArtContentWait = countDownLatch;
            return this;
        }
        Subscriber scanCompleteWait(CountDownLatch countDownLatch) {
            mScanCompleteWait = countDownLatch;
            return this;
        }
        void subscribe() {
            mContentManager.subscribeMountListener(new ContentManager.MountListener() {
                @Override
                public void onMounted(@NonNull StorageVolumeInfo volumeInfo) {
                    mMountCounter.countDown();
                }

                @Override
                public void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId) {
                    mUnmountCounter.countDown();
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
                            mFolderFileScanWait.countDown();
                            break;
                        }
                        case ScanStatus.METADATA: {
                            if (null == mMetaDataScanWait) {
                                fail("METADATA mMetaDataScanWait is called when can not called");
                            }
                            // MetaDataScan開始
                            mMetaDataScanWait.countDown();
                            break;
                        }
                        case ScanStatus.COVERART: {
                            if (null == mCoverArtScanWait) {
                                fail("COVERART mCoverArtScanWait is called when can not called");
                            }
                            // MetaDataScan開始
                            mCoverArtScanWait.countDown();
                            break;
                        }
                        case ScanStatus.COMPLETE: {
                            if (null == mScanCompleteWait) {
                                fail("COMPLETE mMetaDataScanWait is called when can not called");
                            }
                            // MetaDataScan開始
                            mScanCompleteWait.countDown();
                            break;
                        }
                        case ScanStatus.PENDING: {
                            if (null == mScanCompleteWait) {
                                fail("COMPLETE mMetaDataScanWait is called when can not called");
                            }
                            // MetaDataScan開始
                            mScanCompleteWait.countDown();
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
                                // FolderFileScan未実施
                                mInitContentCounter.countDown();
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
                                mFolderFileContentWait.countDown();
                            }
                            break;
                        }
                        case ContentKind.METADATA: {
                            if (!contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mInitContentCounter) {
                                    fail("METADATA mInitContentCounter is called when can not called");
                                }
                                // MetaDataScan未実施
                                mInitContentCounter.countDown();
                            }
                            if (contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mMetaDataContentAvailableWait) {
                                    fail("METADATA mMetaDataContentAvailableWait is called when can not called");
                                }
                                // MetaDataContent取得可能
                                mMetaDataContentAvailableWait.countDown();
                            }
                            if (contentInfo.isExistScannedContent() && !contentInfo.isExistUnScannedContent()) {
                                if (null == mMetaDataContentWait) {
                                    fail("METADATA mMetaDataContentWait is called when can not called");
                                }
                                // MetaDataScanがコンテンツ有りで完了
                                mMetaDataContentWait.countDown();
                            }
                            break;
                        }
                        case ContentKind.COVERART: {
                            if (!contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mInitContentCounter) {
                                    fail("COVERART mInitContentCounter is called when can not called");
                                }
                                mInitContentCounter.countDown();
                            }
                            if (contentInfo.isExistScannedContent() && contentInfo.isExistUnScannedContent()) {
                                if (null == mCoverArtContentAvailableWait) {
                                    fail("COVERART mCoverArtContentAvailableWait is called when can not called");
                                }
                                // CoverArtContent取得可能
                                mCoverArtContentAvailableWait.countDown();
                            }
                            if (contentInfo.isExistScannedContent() && !contentInfo.isExistUnScannedContent()) {
                                if (null == mCoverArtContentWait) {
                                    fail("COVERART mCoverArtContentWait is called when can not called");
                                }
                                // MetaDataScanがコンテンツ有りで完了
                                mCoverArtContentWait.countDown();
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

    private void mountUsb(String mountPath, String uuid) throws Exception {
        if(!mIsSwTest) {
            Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_MOUNTED, mountPath, uuid);
            StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
        }
    }

    private void unmountUsb(String mountPath, String uuid) throws Exception {
        if(!mIsSwTest) {
            Intent intent = StorageDeviceReceiverImplTest.createIntent(Intent.ACTION_MEDIA_UNMOUNTED, mountPath, uuid);
            StorageDeviceReceiverImplTest.getReceiver(mReceiver).onReceive(InstrumentationRegistry.getTargetContext(), intent);
        }
    }


    //新規デバイス挿入～スキャン完了～デバイス抜去
    private void prepareDiffScan(String path,boolean isUnmount) throws Exception {
        //テストデータをコピー
        if(!mIsSwTest) {
            TestFileManager.loadTestFile(path, ROOT_DIR);
        }

        //デバイス挿入
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        //CountDownLatch folderFileContentAvailableWait = new CountDownLatch(2);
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

        mountUsb(ROOT_DIR, mVolumeId);

        // マウント通知まで待機
        //mountCounter.await();
        // コンテンツ初期状態通知まで待機
        //initContentCounter.await();

        // FolderFileScan開始まで待機
        //folderFileScanWait.await();

        // FolderFileContent取得可能まで待機
        //folderFileContentAvailableWait.await();
        // FolderFileScan完了まで待機
        //folderFileContentWait.await();

        //スキャン完了待機
        scanCompleteWait.await();

        if(isUnmount) {
            //デバイス抜去
            unmountUsb(ROOT_DIR, mVolumeId);

            unmountCounter.await();
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    //////Folder File 関連の試験////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    /**
     * フォルダファイル差分スキャン試験1.
     * ・新規デバイス挿入
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_FolderFile_New() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice001",false);

        //◆手順
        int fileNum = mContentManager.findFileNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);
        assertThat(fileNum, is(16));

        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
                add("File0-0-2.mp3");
                add("File0-0-3.mp3");
                add("File1-1-1.mp3");
                add("File1-1-2.mp3");
                add("File1-2-1.mp3");
                add("File1-2-2.mp3");
                add("File1-2-3.mp3");
                add("File2-0-1.mp3");
                add("File2-0-2.mp3");
                add("File2-1-1.mp3");
                add("File2-1-2.mp3");
                add("File2-1-3.mp3");
                add("File3-0-1.mp3");
                add("File3-0-2.mp3");
                add("File3-0-3.mp3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (FolderFileListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * フォルダファイル差分スキャン試験2.
     * ・同一デバイス
     * ・フォルダ追加
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_FolderFile_FolderAdd() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FolderAdd1",false);

        //◆手順
        int fileNum = mContentManager.findFolderFileListItemNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);
        assertThat(fileNum, is(7));

        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Folder1");
                add("Folder2");
                add("Folder3");
                add("Folder4");
                add("File0-0-1.mp3");
                add("File0-0-2.mp3");
                add("File0-0-3.mp3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (FolderFileListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * フォルダファイル差分スキャン試験3.
     * ・同一デバイス
     * ・フォルダ削除
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_FolderFile_FolderDel() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FolderDel1",false);

        int rootNum = mContentManager.findFolderFileListItemNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);
        List<FolderFileListItem> rootLists = mContentManager.findFolderFileListItems(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, rootNum);
        assertThat(rootNum, is(6));

        FolderFileListItem.Id folder2Id = FOLDERFILELIST_ROOT_ID;
        for(FolderFileListItem item:rootLists) {
            if( item.getTitle().equals("Folder2") ) {
                folder2Id = item.getFolderFileListItemId();
                break;
            }
        }

        //◆手順
        int fileNum = mContentManager.findFolderFileListItemNum(mStorageVolumeId, folder2Id);
        assertThat(fileNum, is(2));

        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId, folder2Id, 1, fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("File2-0-1.mp3");
                add("File2-0-2.mp3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (FolderFileListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * フォルダファイル差分スキャン試験4.
     * ・同一デバイス
     * ・ファイル追加
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_FolderFile_FileAdd() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileAdd1",false);

        //◆手順
        int fileNum = mContentManager.findFileNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);
        assertThat(fileNum, is(17));

        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
                add("File0-0-2.mp3");
                add("File0-0-3.mp3");
                add("File1-1-1.mp3");
                add("File1-1-2.mp3");
                add("File1-1-3.mp3");
                add("File1-2-1.mp3");
                add("File1-2-2.mp3");
                add("File1-2-3.mp3");
                add("File2-0-1.mp3");
                add("File2-0-2.mp3");
                add("File2-1-1.mp3");
                add("File2-1-2.mp3");
                add("File2-1-3.mp3");
                add("File3-0-1.mp3");
                add("File3-0-2.mp3");
                add("File3-0-3.mp3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (FolderFileListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * フォルダファイル差分スキャン試験5.
     * ・同一デバイス
     * ・ファイル削除
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_FolderFile_FileDel() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel1",false);

        //◆手順
        int fileNum = mContentManager.findFileNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);
        assertThat(fileNum, is(15));

        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
                add("File0-0-2.mp3");
                add("File0-0-3.mp3");
                add("File1-1-1.mp3");
                add("File1-1-2.mp3");
                add("File1-2-1.mp3");
                add("File1-2-2.mp3");
                add("File1-2-3.mp3");
                add("File2-0-1.mp3");
                add("File2-0-2.mp3");
                add("File2-1-1.mp3");
                add("File2-1-2.mp3");
                add("File2-1-3.mp3");
                add("File3-0-2.mp3");
                add("File3-0-3.mp3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (FolderFileListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * フォルダファイル差分スキャン試験6.
     * ・同一デバイス
     * ・ファイル更新
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_FolderFile_FileUpdate() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
                add("PlaylistFile1.wpl");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate1",false);

        //◆手順
        int fileNum = mContentManager.findFileNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);
        assertThat(fileNum, is(16));

        List<FolderFileListItem> lists = mContentManager.findFileList(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
                add("File0-0-2.mp3");
                add("File0-0-3.mp3");
                add("File1-1-1.mp3");
                add("File1-1-2.mp3");
                add("File1-2-1.mp3");
                add("File1-2-2.mp3");
                add("File1-2-3.mp3");
                add("File2-0-1.mp3");
                add("File2-0-2.mp3");
                add("File2-1-1.mp3");
                add("File2-1-2.mp3");
                add("File2-1-3.mp3");
                add("File3-0-1.mp3");
                add("File3-0-2.mp3");
                add("File3-0-3.mp3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (FolderFileListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * フォルダファイル差分スキャン試験7.
     * ・同一デバイス
     * ・フォルダファイル全削除
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_FolderFile_AllDel() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/NoContent",false);

        //◆手順
        int fileNum = mContentManager.findFileNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);
        assertThat(fileNum, is(0));
    }

    /**
     * フォルダファイル差分スキャン試験8.
     * ・同一デバイス
     * ・全ファイル更新
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_FolderFile_AllUpdate() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/NewDevice003",false);

        //◆手順
        //指定箇所
        int fileNum = mContentManager.findFolderFileListItemNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);
        assertThat(fileNum, is(6));

        List<FolderFileListItem> lists = mContentManager.findFolderFileListItems(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Folder11");
                add("Folder12");
                add("Folder13");
                add("File10-0-1.mp3");
                add("File10-0-2.mp3");
                add("File10-0-3.mp3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (FolderFileListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));


        //ファイルリスト
        int fileNum2 = mContentManager.findFileNum(mStorageVolumeId, FOLDERFILELIST_ROOT_ID);
        assertThat(fileNum2, is(16));

        List<FolderFileListItem> lists2 = mContentManager.findFileList(mStorageVolumeId, FOLDERFILELIST_ROOT_ID, 1, fileNum2);
        List<String> expectedContentNames2 = new ArrayList<String>(){
            {
                add("File10-0-1.mp3");
                add("File10-0-2.mp3");
                add("File10-0-3.mp3");
                add("File11-1-1.mp3");
                add("File11-1-2.mp3");
                add("File11-2-1.mp3");
                add("File11-2-2.mp3");
                add("File11-2-3.mp3");
                add("File12-0-1.mp3");
                add("File12-0-2.mp3");
                add("File12-1-1.mp3");
                add("File12-1-2.mp3");
                add("File12-1-3.mp3");
                add("File13-0-1.mp3");
                add("File13-0-2.mp3");
                add("File13-0-3.mp3");
            }
        };
        List<String> actualContentNames2 = new ArrayList<>();
        for (FolderFileListItem listItem : lists2) {
            actualContentNames2.add(listItem.getTitle());
        }
        assertThat(actualContentNames2, is(equalTo(expectedContentNames2)));
        assertThat(lists2.size(), is(expectedContentNames2.size()));
    }

    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    //////Meta Data関連の試験///////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    /**
     * MetaData差分スキャン試験1.
     * ・新規デバイス
     * ・SONGリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_New_Song() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice002",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG);
        assertThat(fileNum, is(9));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Track0-0-1");
                add("Track0-0-2");
                add("Track0-0-3");
                add("Track1-1-1");
                add("Track1-1-2");
                add("Track1-2-1");
                add("Track1-2-2");
                add("Track1-2-3");
                add("Track4-1-1");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }
    
    /**
     * MetaData差分スキャン試験2.
     * ・同一デバイス
     * ・SONGリスト確認
     * ・初回スキャン時にキャンセルあり
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_Same_Song() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        //MetaDataScan中にデバッガにてキャンセルを行う
        prepareDiffScan("DiffScan/NewDevice002",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG);
        assertThat(fileNum, is(9));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Track0-0-1");
                add("Track0-0-2");
                add("Track0-0-3");
                add("Track1-1-1");
                add("Track1-1-2");
                add("Track1-2-1");
                add("Track1-2-2");
                add("Track1-2-3");
                add("Track4-1-1");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験3.
     * ・新規デバイス
     * ・Albumリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_New_Album() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice002",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Album1");
                add("Album2");
                add("Album3");
                add("Album40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験4.
     * ・新規デバイス
     * ・Artistリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_New_Artist() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice002",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Artist1");
                add("Artist2");
                add("Artist40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験5.
     * ・新規デバイス
     * ・Genreリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_New_Genre() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice002",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Genre1");
                add("Genre2");
                add("Genre3");
                add("Genre40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験6.
     * ・同一デバイス
     * ・ファイル追加
     * ・SONGリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileAdd_Song() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileAdd2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG);
        assertThat(fileNum, is(10));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Track0-0-1");
                add("Track0-0-2");
                add("Track0-0-3");
                add("Track0-0-4");
                add("Track1-1-1");
                add("Track1-1-2");
                add("Track1-2-1");
                add("Track1-2-2");
                add("Track1-2-3");
                add("Track4-1-1");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験7.
     * ・同一デバイス
     * ・ファイル追加
     * ・ALBUMリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileAdd_Album() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileAdd2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Album1");
                add("Album2");
                add("Album3");
                add("Album40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験8.
     * ・同一デバイス
     * ・ファイル追加
     * ・ARTISTリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileAdd_Artist() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileAdd2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Artist1");
                add("Artist2");
                add("Artist40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験9.
     * ・同一デバイス
     * ・ファイル追加
     * ・GENREリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileAdd_Genre() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileAdd2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE);
        assertThat(fileNum, is(5));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Genre1");
                add("Genre2");
                add("Genre3");
                add("Genre4");
                add("Genre40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験10.
     * ・同一デバイス
     * ・ファイル削除
     * ・SONGリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileDel_Song() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG);
        assertThat(fileNum, is(8));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Track0-0-2");
                add("Track0-0-3");
                add("Track1-1-1");
                add("Track1-1-2");
                add("Track1-2-1");
                add("Track1-2-2");
                add("Track1-2-3");
                add("Track4-1-1");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験11.
     * ・同一デバイス
     * ・ファイル削除
     * ・ALBUMリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileDel_Album() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Album1");
                add("Album2");
                add("Album3");
                add("Album40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験12.
     * ・同一デバイス
     * ・ファイル削除
     * ・ARTISTリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileDel_Artist() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Artist1");
                add("Artist2");
                add("Artist40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験13.
     * ・同一デバイス
     * ・ファイル削除
     * ・GENREリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileDel_Genre() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Genre1");
                add("Genre2");
                add("Genre3");
                add("Genre40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験14.
     * ・同一デバイス
     * ・ファイル削除
     * ・カテゴリ更新
     * ・SONGリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileDel_CategoryUp_Song() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel4",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG);
        assertThat(fileNum, is(8));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Track0-0-1");
                add("Track0-0-2");
                add("Track0-0-3");
                add("Track1-1-1");
                add("Track1-1-2");
                add("Track1-2-1");
                add("Track1-2-2");
                add("Track1-2-3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験15.
     * ・同一デバイス
     * ・ファイル削除
     * ・カテゴリ更新
     * ・ALBUMリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileDel_CategoryUp_Album() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel4",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Album1");
                add("Album2");
                add("Album3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験16.
     * ・同一デバイス
     * ・ファイル削除
     * ・カテゴリ更新
     * ・ARTISTリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileDel_CategoryUp_Artist() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel4",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        assertThat(fileNum, is(2));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Artist1");
                add("Artist2");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験17.
     * ・同一デバイス
     * ・ファイル削除
     * ・カテゴリ更新
     * ・ジャンルリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileDel_CategoryUp_Genre() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel4",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Genre1");
                add("Genre2");
                add("Genre3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験18.
     * ・同一デバイス
     * ・ファイル更新
     * ・SONGリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileUpdate_Song() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG);
        assertThat(fileNum, is(9));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Track0-0-1");
                add("Track0-0-2");
                add("Track0-0-3");
                add("Track1-1-1");
                add("Track1-1-2");
                add("Track1-2-1");
                add("Track1-2-2");
                add("Track1-2-3");
                add("Track4-1-1");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験19.
     * ・同一デバイス
     * ・ファイル更新
     * ・ALBUMリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileUpdate_Album() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Album1");
                add("Album2");
                add("Album3");
                add("Album40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験20.
     * ・同一デバイス
     * ・ファイル更新
     * ・ARTISTリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileUpdate_Artist() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Artist1");
                add("Artist2");
                add("Artist40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験21.
     * ・同一デバイス
     * ・ファイル更新
     * ・GENREリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileUpdate_Genre() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);
        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Genre1");
                add("Genre2");
                add("Genre3");
                add("Genre40");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験22.
     * ・同一デバイス
     * ・ファイル更新
     * ・カテゴリ更新
     * ・SONGリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileUpdate_CategoryUp_Song() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File4-1-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate3",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG);
        assertThat(fileNum, is(9));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Track0-0-1");
                add("Track0-0-2");
                add("Track0-0-3");
                add("Track1-1-1");
                add("Track1-1-2");
                add("Track1-2-1");
                add("Track1-2-2");
                add("Track1-2-3");
                add("Track4-1-1");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験23.
     * ・同一デバイス
     * ・ファイル更新
     * ・カテゴリ更新
     * ・ALBUMリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileUpdate_CategoryUp_Album() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File4-1-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate3",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Album1");
                add("Album2");
                add("Album3");
                add("Album41");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験24.
     * ・同一デバイス
     * ・ファイル更新
     * ・カテゴリ更新
     * ・ARTISTリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileUpdate_CategoryUp_Artist() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File4-1-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate3",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Artist1");
                add("Artist2");
                add("Artist41");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験25.
     * ・同一デバイス
     * ・ファイル更新
     * ・カテゴリ更新
     * ・GENREリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_FileUpdate_CategoryUp_Genre() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File4-1-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate3",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Genre1");
                add("Genre2");
                add("Genre3");
                add("Genre41");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験26.
     * ・同一デバイス
     * ・ファイル全削除
     * ・SONG/ALBUM/ARTIST/GENRE件数確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_AllDel() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/NoContent",false);

        //◆手順
        int songNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG);
        int albumNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        int artistNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        int genreNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE);
        assertThat(songNum, is(0));
        assertThat(albumNum, is(0));
        assertThat(artistNum, is(0));
        assertThat(genreNum, is(0));
    }

    /**
     * MetaData差分スキャン試験27.
     * ・同一デバイス
     * ・ファイル全更新
     * ・SONGリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_AllUpdate_Song() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/NewDevice004",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG);
        assertThat(fileNum, is(8));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.SONG,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Track10-0-1");
                add("Track10-0-2");
                add("Track10-0-3");
                add("Track11-1-1");
                add("Track11-1-2");
                add("Track11-2-1");
                add("Track11-2-2");
                add("Track11-2-3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験28.
     * ・同一デバイス
     * ・ファイル全更新
     * ・ALBUMリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_AllUpdate_Album() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/NewDevice004",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(7));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Album10");
                add("Album10");
                add("Album10");
                add("Album11");
                add("Album11");
                add("Album11");
                add("Album11");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験29.
     * ・同一デバイス
     * ・ファイル全更新
     * ・ARTISTリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_AllUpdate_Artist() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/NewDevice004",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Artist10");
                add("Artist11");
                add("Artist12");
                add("Artist13");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }

    /**
     * MetaData差分スキャン試験30.
     * ・同一デバイス
     * ・ファイル全更新
     * ・GENREリスト確認
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_MetaData_AllUpdate_Genre() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/NewDevice004",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.GENRE,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("Genre10");
                add("Genre11");
                add("Genre12");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }


    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    /////////Playlist File 関連の試験///////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    /**
     * Playlist差分スキャン試験1.
     * ・新規デバイス
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_New() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice001",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(2));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName1");
                add("TestPlayName2");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(0).getId(),CategoryKind.SONG);
        assertThat(fileNum, is(2));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(0).getId(), CategoryKind.SONG,1,trackFileNum);
        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track0-0-2");
                add("Track0-0-3");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(lists.size(), is(expectedTrackContentNames.size()));
    }

    /**
     * Playlist差分スキャン試験2.
     * ・同一デバイス
     * ・スキャンキャンセル
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_Same() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        //プレイリストコンテンツ挿入中にキャンセル実施
        prepareDiffScan("DiffScan/NewDevice001",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(2));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName1");
                add("TestPlayName2");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(0).getId(),CategoryKind.SONG);
        assertThat(fileNum, is(2));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(0).getId(), CategoryKind.SONG,1,trackFileNum);
        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track0-0-2");
                add("Track0-0-3");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(lists.size(), is(expectedTrackContentNames.size()));
    }

    /**
     * Playlist差分スキャン試験3.
     * ・同一デバイス
     * ・プレイリストファイル追加
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_PlaylistFile_Add() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileAdd1",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName1");
                add("TestPlayName2");
                add("TestPlayName3");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(2).getId(),CategoryKind.SONG);
        assertThat(fileNum, is(3));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(2).getId(), CategoryKind.SONG,1,trackFileNum);
        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track1-2-1");
                add("Track1-2-2");
                add("Track1-2-3");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(lists.size(), is(expectedTrackContentNames.size()));
    }

    /**
     * Playlist差分スキャン試験4.
     * ・同一デバイス
     * ・プレイリストファイル削除
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_PlaylistFile_Del() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel1",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(1));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName1");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(0).getId(),CategoryKind.SONG);
        assertThat(trackFileNum, is(2));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(0).getId(), CategoryKind.SONG,1,trackFileNum);
        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track0-0-2");
                add("Track0-0-3");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(trackLists.size(), is(expectedTrackContentNames.size()));
    }

    /**
     * Playlist差分スキャン試験5.
     * ・同一デバイス
     * ・プレイリストファイル更新
     * ・リスト更新あり
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_PlaylistFile_Update_ListUpdate() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("PlaylistFile1.wpl");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/PlaylistUpdate1",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(2));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName1");
                add("TestPlayName4");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(0).getId(),CategoryKind.SONG);
        assertThat(trackFileNum, is(3));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(0).getId(), CategoryKind.SONG,1,trackFileNum);

        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track0-0-2");
                add("Track0-0-3");
                add("Track1-1-1");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(trackLists.size(), is(expectedTrackContentNames.size()));
    }

    /**
     * Playlist差分スキャン試験6.
     * ・同一デバイス
     * ・プレイリストファイル更新
     * ・リスト更新なし
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_PlaylistFile_Update_ListNonUpdate() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("PlaylistFile1.wpl");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/PlaylistUpdate2",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(2));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName1");
                add("TestPlayName4");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(0).getId(),CategoryKind.SONG);
        assertThat(fileNum, is(2));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(0).getId(), CategoryKind.SONG,1,trackFileNum);

        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track0-0-2");
                add("Track0-0-3");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(trackLists.size(), is(expectedTrackContentNames.size()));
    }

    /**
     * Playlist差分スキャン試験7.
     * ・同一デバイス
     * ・トラック削除
     * ・リスト更新あり
     * ・トラックリストあり
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_TrackDel_ListUpdate_Track() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel3",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(2));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName1");
                add("TestPlayName4");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(0).getId(),CategoryKind.SONG);
        assertThat(trackFileNum, is(1));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(0).getId(), CategoryKind.SONG,1,trackFileNum);
        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track0-0-3");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(trackLists.size(), is(expectedTrackContentNames.size()));
    }

    /**
     * Playlist差分スキャン試験8.
     * ・同一デバイス
     * ・トラック削除
     * ・リスト更新あり
     * ・トラックリストなし
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_TrackDel_ListUpdate_TrackNon() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel4",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(1));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName1");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(0).getId(),CategoryKind.SONG);
        assertThat(trackFileNum, is(2));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(0).getId(), CategoryKind.SONG,1,trackFileNum);

        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track0-0-2");
                add("Track0-0-3");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(trackLists.size(), is(expectedTrackContentNames.size()));
    }

    /**
     * Playlist差分スキャン試験9.
     * ・同一デバイス
     * ・トラック削除
     * ・リスト更新なし
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_TrackDel_ListNonUpdate() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel2",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(2));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName1");
                add("TestPlayName4");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(0).getId(),CategoryKind.SONG);
        assertThat(trackFileNum, is(2));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(0).getId(), CategoryKind.SONG,1,trackFileNum);

        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track0-0-2");
                add("Track0-0-3");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(trackLists.size(), is(expectedTrackContentNames.size()));
    }

    /**
     * Playlist差分スキャン試験10.
     * ・同一デバイス
     * ・全ファイル削除
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_AllDel() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/NoContent",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(0));
    }

    /**
     * Playlist差分スキャン試験11.
     * ・同一デバイス
     * ・全ファイル更新
     *
     * @throws Exception
     */
    @Test
    public void diffScanTest_Playlist_AllUpdate() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice001",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/NewDevice003",false);

        //◆手順

        //プレイリストファイル
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST);
        assertThat(fileNum, is(2));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.PLAYLIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("TestPlayName11");
                add("TestPlayName12");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));

        //コンテンツ（トラックリスト）
        int trackFileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,lists.get(0).getId(),CategoryKind.SONG);
        assertThat(trackFileNum, is(2));

        List<CategoryListItem> trackLists = mContentManager.findCategoryListItems(mStorageVolumeId, lists.get(0).getId(), CategoryKind.SONG,1,trackFileNum);
        List<String> expectedTrackContentNames = new ArrayList<String>(){
            {
                add("Track10-0-1");
                add("Track10-0-2");
            }
        };
        List<String> actualTrackContentNames = new ArrayList<>();
        for (CategoryListItem listItem : trackLists) {
            actualTrackContentNames.add(listItem.getTitle());
        }
        assertThat(actualTrackContentNames, is(equalTo(expectedTrackContentNames)));
        assertThat(trackLists.size(), is(expectedTrackContentNames.size()));
    }


    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    /////////Cover Art関連の試験////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    /**
     * CoverArt差分スキャン試験1.
     * ・新規デバイス
     *
     * @throws Exception
     */
    // @Test
    public void diffScanTest_CoverArt_New() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice002",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album1",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album2",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                add(new CoverArtCheckItem("Album3",Paths.get(coverArtDirectoryPath,"00000003.jpg").toString()));
                add(new CoverArtCheckItem("Album40",Paths.get(coverArtDirectoryPath,"00000028.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
                add(new CoverArtCheckItem("Album40",""));
            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));
    }

    /**
     * CoverArt差分スキャン試験2.
     * ・同一デバイス
     * ・トラック追加
     * ・新規アルバム
     *
     * @throws Exception
     */
    //@Test
    public void diffScanTest_CoverArt_TrackAdd_NewAlbum() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileAdd3",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(5));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album1",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album2",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                add(new CoverArtCheckItem("Album3",Paths.get(coverArtDirectoryPath,"00000003.jpg").toString()));
                add(new CoverArtCheckItem("Album40",Paths.get(coverArtDirectoryPath,"00000028.jpg").toString()));
                add(new CoverArtCheckItem("Album50",Paths.get(coverArtDirectoryPath,"00000032.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
                add(new CoverArtCheckItem("Album40",""));
                add(new CoverArtCheckItem("Album50",""));

            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));

        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));
    }

    /**
     * CoverArt差分スキャン試験3.
     * ・同一デバイス
     * ・トラック追加
     * ・同一アルバム
     *
     * @throws Exception
     */
    //@Test
    public void diffScanTest_CoverArt_TrackAdd_SameAlbum() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileAdd2",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album1",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album2",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                add(new CoverArtCheckItem("Album3",Paths.get(coverArtDirectoryPath,"00000003.jpg").toString()));
                add(new CoverArtCheckItem("Album40",Paths.get(coverArtDirectoryPath,"00000028.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
                add(new CoverArtCheckItem("Album40",""));
            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));
    }

    /**
     * CoverArt差分スキャン試験4.
     * ・同一デバイス
     * ・トラック削除
     * ・アルバム先頭曲
     *
     * @throws Exception
     */
//    @Test
    public void diffScanTest_CoverArt_TrackDel_AlbumTop() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);
        CoverArtFileCheckInfo beforeInfo = getCoverArtFileChechInfo("00000001.jpg");

        Thread.sleep(1000);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel2",false);
        CoverArtFileCheckInfo afterInfo = getCoverArtFileChechInfo("00000001.jpg");

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album1",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album2",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                add(new CoverArtCheckItem("Album3",Paths.get(coverArtDirectoryPath,"00000003.jpg").toString()));
                add(new CoverArtCheckItem("Album40",Paths.get(coverArtDirectoryPath,"00000028.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
                add(new CoverArtCheckItem("Album40",""));
            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));


        //Album1のカバーアートが更新されていること
        //Album1は「00000001.jpg」
        if(!beforeInfo.getExist() || !afterInfo.getExist()) {
            fail();
        } else {
            if(beforeInfo.getModified() == afterInfo.getModified()) {
                fail();
            }
        }
    }

    /**
     * CoverArt差分スキャン試験5.
     * ・同一デバイス
     * ・トラック削除
     * ・アルバム非先頭曲
     *
     * @throws Exception
     */
//    @Test
    public void diffScanTest_CoverArt_TrackDel_NonAlbumTop() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        CoverArtFileCheckInfo beforeInfo = getCoverArtFileChechInfo("00000001.jpg");

        Thread.sleep(1000);


        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel3",false);
        CoverArtFileCheckInfo afterInfo = getCoverArtFileChechInfo("00000001.jpg");

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album1",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album2",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                add(new CoverArtCheckItem("Album3",Paths.get(coverArtDirectoryPath,"00000003.jpg").toString()));
                add(new CoverArtCheckItem("Album40",Paths.get(coverArtDirectoryPath,"00000028.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
                add(new CoverArtCheckItem("Album40",""));
            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));

        //Album1のカバーアートが更新されていないこと
        //Album1は「00000001.jpg」
        if(!beforeInfo.getExist() || !afterInfo.getExist()) {
            fail();
        } else {
            if(beforeInfo.getModified() != afterInfo.getModified()) {
                fail();
            }
        }

    }

    /**
     * CoverArt差分スキャン試験6.
     * ・同一デバイス
     * ・トラック削除
     * ・アルバム削除
     *
     * @throws Exception
     */
//    @Test
    public void diffScanTest_CoverArt_TrackDel_AlbumDel() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileDel4",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(3));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album1",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album2",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                add(new CoverArtCheckItem("Album3",Paths.get(coverArtDirectoryPath,"00000003.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));
    }

    /**
     * CoverArt差分スキャン試験7.
     * ・同一デバイス
     * ・トラック更新
     * ・アルバム先頭曲
     *
     * @throws Exception
     */
//    @Test
    public void diffScanTest_CoverArt_TrackUpdate_AlbumTop() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);
        CoverArtFileCheckInfo beforeInfo = getCoverArtFileChechInfo("00000001.jpg");

        Thread.sleep(1000);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File0-0-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate2",false);

        CoverArtFileCheckInfo afterInfo = getCoverArtFileChechInfo("00000001.jpg");

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album1",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album2",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                add(new CoverArtCheckItem("Album3",Paths.get(coverArtDirectoryPath,"00000003.jpg").toString()));
                add(new CoverArtCheckItem("Album40",Paths.get(coverArtDirectoryPath,"00000028.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
                add(new CoverArtCheckItem("Album40",""));
            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));

        //Album1のカバーアートが更新されていること
        //Album1は「00000001.jpg」
        if(!beforeInfo.getExist() || !afterInfo.getExist()) {
            fail();
        } else {
            if(beforeInfo.getModified() == afterInfo.getModified()) {
                fail();
            }
        }

    }

    /**
     * CoverArt差分スキャン試験8.
     * ・同一デバイス
     * ・トラック更新
     * ・アルバム非先頭曲
     *
     * @throws Exception
     */
//    @Test
    public void diffScanTest_CoverArt_TrackUpdate_NonAlbumTop() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);

        CoverArtFileCheckInfo beforeInfo = getCoverArtFileChechInfo("00000001.jpg");

        Thread.sleep(1000);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File0-0-2.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate4",false);

        CoverArtFileCheckInfo afterInfo = getCoverArtFileChechInfo("00000001.jpg");

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album1",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album2",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                add(new CoverArtCheckItem("Album3",Paths.get(coverArtDirectoryPath,"00000003.jpg").toString()));
                add(new CoverArtCheckItem("Album40",Paths.get(coverArtDirectoryPath,"00000028.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
                add(new CoverArtCheckItem("Album40",""));
            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));

        //Album1のカバーアートが更新されていないこと
        //Album1は「00000001.jpg」
        if(!beforeInfo.getExist() || !afterInfo.getExist()) {
            fail();
        } else {
            if(beforeInfo.getModified() != afterInfo.getModified()) {
                fail();
            }
        }
    }

    /**
     * CoverArt差分スキャン試験9.
     * ・同一デバイス
     * ・トラック更新
     * ・アルバム削除
     *
     * @throws Exception
     */
//    @Test
    public void diffScanTest_CoverArt_TrackUpdate_AlbumDel() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);
        CoverArtFileCheckInfo beforeInfo = getCoverArtFileChechInfo("00000004.jpg");
        Thread.sleep(1000);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File4-1-1.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        //同一デバイススキャン
        prepareDiffScan("DiffScan/FileUpdate3",false);
        CoverArtFileCheckInfo afterInfo = getCoverArtFileChechInfo("00000004.jpg");

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album1",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album2",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                add(new CoverArtCheckItem("Album3",Paths.get(coverArtDirectoryPath,"00000003.jpg").toString()));
                add(new CoverArtCheckItem("Album41",Paths.get(coverArtDirectoryPath,"00000029.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
                add(new CoverArtCheckItem("Album41",""));
            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));

        //Album10のカバーアートが削除されていること
        //Album10は「00000004.jpg」
        if(!beforeInfo.getExist() || afterInfo.getExist()) {
            fail();
        }
    }

    /**
     * CoverArt差分スキャン試験10.
     * ・同一デバイス
     * ・全ファイル削除
     *
     * @throws Exception
     */
//    @Test
    public void diffScanTest_CoverArt_AllDel() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);


        //同一デバイススキャン
        prepareDiffScan("DiffScan/NoContent",false);


        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(0));


        int coverArtImageNum = getCoverArtImageNum();
        assertThat(coverArtImageNum, is(0));
    }

    /**
     * CoverArt差分スキャン試験11.
     * ・同一デバイス
     * ・全ファイル更新
     *
     * @throws Exception
     */
//    @Test
    public void diffScanTest_CoverArt_AllUpdate() throws Exception {
        //初回スキャン(スキャン完了後にアンマウント)
        prepareDiffScan("DiffScan/NewDevice002",true);
        int beforeCoverArtImageNum = getCoverArtImageNum();


        //同一デバイススキャン
        prepareDiffScan("DiffScan/NewDevice004",false);

        CoverArtFileCheckInfo afterInfo1 = getCoverArtFileChechInfo("00000001.jpg");
        CoverArtFileCheckInfo afterInfo2 = getCoverArtFileChechInfo("00000002.jpg");
        CoverArtFileCheckInfo afterInfo3 = getCoverArtFileChechInfo("00000003.jpg");
        CoverArtFileCheckInfo afterInfo4 = getCoverArtFileChechInfo("00000004.jpg");
        int afterCoverArtImageNum = getCoverArtImageNum();


        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(7));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                /*
                add(new CoverArtCheckItem("Album10",Paths.get(coverArtDirectoryPath,"00000001.jpg").toString()));
                add(new CoverArtCheckItem("Album11",Paths.get(coverArtDirectoryPath,"00000002.jpg").toString()));
                */
                add(new CoverArtCheckItem("Album10",""));
                add(new CoverArtCheckItem("Album10",""));
                add(new CoverArtCheckItem("Album10",""));
                add(new CoverArtCheckItem("Album11",""));
                add(new CoverArtCheckItem("Album11",""));
                add(new CoverArtCheckItem("Album11",""));
                add(new CoverArtCheckItem("Album11",""));


            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            assertThat(listItem.getCoverArtPath().isEmpty(),is(false));
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));

        //Album1,2,3,40のカバーアートが削除されていること
        if(afterInfo1.getExist() || afterInfo2.getExist() || afterInfo3.getExist() || afterInfo4.getExist()) {
            fail();
        }

        assertThat(beforeCoverArtImageNum, is(4));
        assertThat(afterCoverArtImageNum, is(7));
    }

    /**
     * CoverArt差分スキャン試験12.
     * ・新規デバイス
     * ・不正カバーアートあり
     *
     * @throws Exception
     */
//    @Test
    public void diffScanTest_CoverArt_New_Error() throws Exception {
        //初回スキャン
        prepareDiffScan("DiffScan/NewDevice002-Cover",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM);
        assertThat(fileNum, is(4));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ALBUM,1,fileNum);
        List<CoverArtCheckItem> expectedContentItems = new ArrayList<CoverArtCheckItem>(){
            {
                add(new CoverArtCheckItem("Album1",""));
                add(new CoverArtCheckItem("Album2",""));
                add(new CoverArtCheckItem("Album3",""));
                add(new CoverArtCheckItem("Album40",""));
            }
        };

        List<CoverArtCheckItem> actualContentItems = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            CoverArtCheckItem item = new CoverArtCheckItem(listItem.getTitle(),"");
            actualContentItems.add(item);

            if(listItem.getTitle().equals("Album1") || listItem.getTitle().equals("Album2")) {
                assertThat(listItem.getCoverArtPath().isEmpty(), is(true));
            } else {
                assertThat(listItem.getCoverArtPath().isEmpty(), is(false));
            }
        }
        assertThat(actualContentItems, is(equalTo(expectedContentItems)));
        assertThat(lists.size(), is(expectedContentItems.size()));
    }



    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////////////////////////////////////////
    private int getCoverArtImageNum() {
        File dir = new File(coverArtDirectoryPath);
        File[] fileList;
        if (dir.exists()) {
            fileList = dir.listFiles();
        } else {
            return 0;
        }
        return fileList.length;
    }

    private File[] getCoverArtImageFile() {
        File dir = new File(coverArtDirectoryPath);
        File[] fileList = null;
        if (dir.exists()) {
            fileList = dir.listFiles();
        }
        return fileList;

    }

    private CoverArtFileCheckInfo getCoverArtFileChechInfo(String name) {
        File[] fileList = getCoverArtImageFile();
        boolean isExist = false;
        long modified = 0;
        long size = 0;
        for (File item : fileList) {
            if (item.getName().equals(name)) {
                isExist = true;
                modified = item.lastModified();
                size = item.length();

                break;
            }
        }

        return new CoverArtFileCheckInfo(isExist,modified,size);
    }



    static class CoverArtCheckItem {
        String title;
        String path;

        CoverArtCheckItem(String title, String path) {
            this.title = title;
            this.path = path;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CoverArtCheckItem)) return false;
            CoverArtCheckItem f = (CoverArtCheckItem) o;
            return Objects.equals(title, f.title) &&
                    Objects.equals(path, f.path);
        }

        @Override
        public String toString() {
            return "Item: title=" + title + ", path=" + path;
        }
    }


    static class CoverArtFileCheckInfo {
        long mModified;
        boolean mIsExist;
        long mSize;

        CoverArtFileCheckInfo(boolean isExist,long modified,long size) {
            this.mModified = modified;
            this.mIsExist = isExist;
            this.mSize = size;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CoverArtFileCheckInfo)) return false;
            CoverArtFileCheckInfo f = (CoverArtFileCheckInfo) o;
            return Objects.equals(mModified, f.mModified) &&
                    Objects.equals(mIsExist, f.mIsExist) &&
                    Objects.equals(mSize, f.mSize);
        }

        @Override
        public String toString() {
            return "Item: isExist" + mIsExist + ", modified=" + mModified + ", size="+ mSize;
        }

        boolean getExist() {
            return mIsExist;
        }

        long getModified() {
            return mModified;
        }

        long getSize() {
            return mSize;
        }
    }

    private void deleteDatabaseFiles() {
        Path path = Paths.get(InstrumentationRegistry.getTargetContext().getDataDir().getPath(),"databases");
        String[] children = path.toFile().list();
        if(null==children) {
            return;
        }
        for (String child : children) {
            Path filePath = Paths.get(path.toString(), child);
            try {
                Files.delete(filePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

}
