/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.provider.MediaStore;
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager.FOLDERFILELIST_ROOT_ID;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;

import static junit.framework.Assert.assertTrue;


@RunWith(AndroidJUnit4.class)
public class SoftwareTest_AlbumArtistScanTest {

    private static final String TAG = SoftwareTest_AlbumArtistScanTest.class.getSimpleName();
    private String mMountPathBase = Paths.get(InstrumentationRegistry.getTargetContext().getFilesDir().getPath()).toString();
    private ContentManagerImpl mContentManager;
    private StorageDeviceReceiverImpl mReceiver;
    private Locale mLocale = new Locale("en", "US");
    private Context mContext = InstrumentationRegistry.getTargetContext();
    private static final String ROOT_DIR = InstrumentationRegistry.getTargetContext().getFilesDir().getPath() + "/DiffScanTest";

    private CountDownLatch mScanStartCountLatch;
    private CountDownLatch mScanStopCountLatch;
    private int mScanStartCount = 0;
    private int mScanStopCount = 0;

    ///////////////////////////////////////////////////////////////////////////////////////////////
    //実機試験かどうかのフラグ
    private boolean mIsSwTest = false;

    ///////////////////////////////////////////////////////////////////////////////////////////////
    //実機試験の場合は「VolumeID」を変更すること
    private String mVolumeId = "UUID1";

    private StorageVolumeInfo.Id mStorageVolumeId = ContentManagerTestUtil.newStorageVolumeInfoId(mVolumeId);
    private String coverArtDirectoryPath = Paths.get(mContext.getFilesDir().getPath(), "AlbumCoverArt",mVolumeId).toString();


    /**
     * Intent受信レシーバ.
     */
    private final BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        /**
         * Intent受信処理.
         *
         * @param context Intent受信コンテキスト
         * @param intent  Intent(ACTION_MEDIA_MOUNTED/ACTION_MEDIA_UNMOUNTED) ※ registerIntentFilterで登録
         */
        @Override
        public void onReceive(final Context context, final Intent intent) {
            if (intent.getAction().equals(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)) {

                boolean isDoScan = intent.getBooleanExtra("DoScan", false);
                boolean isCancelScan = intent.getBooleanExtra("CancelScan", false);

                if (isDoScan) {
                    if (null != mScanStartCountLatch) {
                        mScanStartCountLatch.countDown();
                        mScanStartCount++;
                    }
                }
                if (isCancelScan) {
                    if (null != mScanStopCountLatch) {
                        mScanStopCountLatch.countDown();
                        mScanStopCount++;
                    }
                }
            }
        }
    };

    // 要メンテ @Before
    public void setUp() {

        //MediaProvider情報削除
        //デバイス抜去にてProviderの情報は消える（テスト環境では明示的に削除が必要）
        ContentResolver resolver = InstrumentationRegistry.getTargetContext().getContentResolver();
        //resolver.delete(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,null,null);
        //resolver.delete(MediaStore.Audio.Genres.EXTERNAL_CONTENT_URI,null,null);

        //DB消す
        deleteDatabaseFiles();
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

        //Intent受信登録
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        mContext.registerReceiver(mBroadcastReceiver, filter);
    }

    // 要メンテ @After
    public void tearDown() {
        MddbModule.stop();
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

        //スキャン完了待機
        scanCompleteWait.await();

        if(isUnmount) {
            //デバイス抜去
            unmountUsb(ROOT_DIR, mVolumeId);

            unmountCounter.await();
        }
    }

    @Test
    public void dummy(){

    }

    /**
     * Artistリスト試験.
     * ・Artistリスト確認
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void albumArtistListTest_Artist() throws Exception {
        //スキャン
        prepareDiffScan("AlbumArtistListTest",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        assertThat(fileNum, is(16));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("AlbumArtist001");
                add("AlbumArtist002");
                add("AlbumArtist003");
                add("AlbumArtist004");
                add("AlbumArtist005");
                add("AlbumArtist011");
                add("AlbumArtist012");
                add("AlbumArtist013");
                add("AlbumArtist014");
                add("AlbumArtist015");
                add("Artist006");
                add("Artist007");
                add("Artist008");
                add("Artist009");
                add("Artist010");
                add("");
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
     * Artistリスト試験.
     * ・Artistリスト確認
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void albumArtistListTest_ArtistDiff() throws Exception {
        //スキャン
        prepareDiffScan("AlbumArtistListTest",true);

        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File002.mp3");
                add("File003.mp3");
                add("File004.mp3");
                add("File005.mp3");
                add("File007.mp3");
                add("File022.mp3");
                add("File023.mp3");
                add("File024.mp3");
                add("File025.mp3");
                add("File027.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);


        prepareDiffScan("AlbumArtistListTestDiff",false);

        //◆手順
        int fileNum = mContentManager.findCategoryListItemNum(mStorageVolumeId,ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST);
        assertThat(fileNum, is(15));

        List<CategoryListItem> lists = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID,CategoryKind.ARTIST,1,fileNum);
        List<String> expectedContentNames = new ArrayList<String>(){
            {
                add("AlbumArtist001");
                add("AlbumArtist002-1");
                add("AlbumArtist004");
                add("AlbumArtist007");
                add("AlbumArtist011");
                add("AlbumArtist012");
                add("AlbumArtist013");
                add("AlbumArtist014");
                add("AlbumArtist015");
                add("Artist003");
                add("Artist006");
                add("Artist008");
                add("Artist009");
                add("Artist010");
                add("");
            }
        };
        List<String> actualContentNames = new ArrayList<>();
        for (CategoryListItem listItem : lists) {
            actualContentNames.add(listItem.getTitle());
        }
        assertThat(actualContentNames, is(equalTo(expectedContentNames)));
        assertThat(lists.size(), is(expectedContentNames.size()));
    }




    private List<MediaProviderTestData> mediaProviderTestDataList = new ArrayList<MediaProviderTestData>(){
        {
            add(new MediaProviderTestData.Builder().Title("Title001").Artist("Artist001").AlbumArtist("AlbumArtist001").build());
            add(new MediaProviderTestData.Builder().Title("Title002").Artist("Artist002").AlbumArtist("AlbumArtist002").build());
            add(new MediaProviderTestData.Builder().Title("Title003").Artist("Artist003").AlbumArtist("AlbumArtist003").build());
            add(new MediaProviderTestData.Builder().Title("Title004").Artist("Artist004").AlbumArtist("AlbumArtist004").build());
            add(new MediaProviderTestData.Builder().Title("Title005").Artist("Artist005").AlbumArtist("AlbumArtist005").build());
            add(new MediaProviderTestData.Builder().Title("Title006").Artist("Artist006").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title007").Artist("Artist007").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title008").Artist("Artist008").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title009").Artist("Artist009").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title010").Artist("Artist010").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title011").Artist("<unknown>").AlbumArtist("AlbumArtist011").build());
            add(new MediaProviderTestData.Builder().Title("Title012").Artist("<unknown>").AlbumArtist("AlbumArtist012").build());
            add(new MediaProviderTestData.Builder().Title("Title013").Artist("<unknown>").AlbumArtist("AlbumArtist013").build());
            add(new MediaProviderTestData.Builder().Title("Title014").Artist("<unknown>").AlbumArtist("AlbumArtist014").build());
            add(new MediaProviderTestData.Builder().Title("Title015").Artist("<unknown>").AlbumArtist("AlbumArtist015").build());
            add(new MediaProviderTestData.Builder().Title("Title016").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title017").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title018").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title019").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title020").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title021").Artist("Artist001").AlbumArtist("AlbumArtist001").build());
            add(new MediaProviderTestData.Builder().Title("Title022").Artist("Artist002").AlbumArtist("AlbumArtist002").build());
            add(new MediaProviderTestData.Builder().Title("Title023").Artist("Artist003").AlbumArtist("AlbumArtist003").build());
            add(new MediaProviderTestData.Builder().Title("Title024").Artist("Artist004").AlbumArtist("AlbumArtist004").build());
            add(new MediaProviderTestData.Builder().Title("Title025").Artist("Artist005").AlbumArtist("AlbumArtist005").build());
            add(new MediaProviderTestData.Builder().Title("Title026").Artist("Artist006").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title027").Artist("Artist007").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title028").Artist("Artist008").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title029").Artist("Artist009").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title030").Artist("Artist010").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title031").Artist("<unknown>").AlbumArtist("AlbumArtist011").build());
            add(new MediaProviderTestData.Builder().Title("Title032").Artist("<unknown>").AlbumArtist("AlbumArtist012").build());
            add(new MediaProviderTestData.Builder().Title("Title033").Artist("<unknown>").AlbumArtist("AlbumArtist013").build());
            add(new MediaProviderTestData.Builder().Title("Title034").Artist("<unknown>").AlbumArtist("AlbumArtist014").build());
            add(new MediaProviderTestData.Builder().Title("Title035").Artist("<unknown>").AlbumArtist("AlbumArtist015").build());
            add(new MediaProviderTestData.Builder().Title("Title036").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title037").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title038").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title039").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title040").Artist("<unknown>").AlbumArtist("").build());
        }
    };


    private List<MediaProviderTestData> mediaProviderTestDiffDataList = new ArrayList<MediaProviderTestData>(){
        {
            add(new MediaProviderTestData.Builder().Title("Title001").Artist("Artist001").AlbumArtist("AlbumArtist001").build());
            add(new MediaProviderTestData.Builder().Title("Title002").Artist("Artist002-1").AlbumArtist("AlbumArtist002-1").build());
            add(new MediaProviderTestData.Builder().Title("Title003").Artist("Artist003").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title004").Artist("<unknown>").AlbumArtist("AlbumArtist004").build());
            add(new MediaProviderTestData.Builder().Title("Title005").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title006").Artist("Artist006").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title007").Artist("Artist007").AlbumArtist("AlbumArtist007").build());
            add(new MediaProviderTestData.Builder().Title("Title008").Artist("Artist008").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title009").Artist("Artist009").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title010").Artist("Artist010").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title011").Artist("<unknown>").AlbumArtist("AlbumArtist011").build());
            add(new MediaProviderTestData.Builder().Title("Title012").Artist("<unknown>").AlbumArtist("AlbumArtist012").build());
            add(new MediaProviderTestData.Builder().Title("Title013").Artist("<unknown>").AlbumArtist("AlbumArtist013").build());
            add(new MediaProviderTestData.Builder().Title("Title014").Artist("<unknown>").AlbumArtist("AlbumArtist014").build());
            add(new MediaProviderTestData.Builder().Title("Title015").Artist("<unknown>").AlbumArtist("AlbumArtist015").build());
            add(new MediaProviderTestData.Builder().Title("Title016").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title017").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title018").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title019").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title020").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title021").Artist("Artist001").AlbumArtist("AlbumArtist001").build());
            add(new MediaProviderTestData.Builder().Title("Title022").Artist("Artist002-1").AlbumArtist("AlbumArtist002-1").build());
            add(new MediaProviderTestData.Builder().Title("Title023").Artist("Artist003").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title024").Artist("<unknown>").AlbumArtist("AlbumArtist004").build());
            add(new MediaProviderTestData.Builder().Title("Title025").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title026").Artist("Artist006").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title027").Artist("Artist007").AlbumArtist("AlbumArtist007").build());
            add(new MediaProviderTestData.Builder().Title("Title028").Artist("Artist008").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title029").Artist("Artist009").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title030").Artist("Artist010").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title031").Artist("<unknown>").AlbumArtist("AlbumArtist011").build());
            add(new MediaProviderTestData.Builder().Title("Title032").Artist("<unknown>").AlbumArtist("AlbumArtist012").build());
            add(new MediaProviderTestData.Builder().Title("Title033").Artist("<unknown>").AlbumArtist("AlbumArtist013").build());
            add(new MediaProviderTestData.Builder().Title("Title034").Artist("<unknown>").AlbumArtist("AlbumArtist014").build());
            add(new MediaProviderTestData.Builder().Title("Title035").Artist("<unknown>").AlbumArtist("AlbumArtist015").build());
            add(new MediaProviderTestData.Builder().Title("Title036").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title037").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title038").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title039").Artist("<unknown>").AlbumArtist("").build());
            add(new MediaProviderTestData.Builder().Title("Title040").Artist("<unknown>").AlbumArtist("").build());
        }
    };


    /**
     * MediaScanner/MediaProvider試験2.
     * ・USB1本挿入
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void mediaScannerTest_USB_Insert_1() throws Exception {
        CountDownLatch mScanStartCountLatch1 = new CountDownLatch(1);

        //スキャン
        prepareDiffScan("AlbumArtistListTest",false);

        mScanStartCountLatch1.await(2000, TimeUnit.MILLISECONDS);

        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());
        List<MediaProviderTestData> expectedList;
        expectedList =mediaProviderTestDataList;
        assertThat(ret.size(), is(expectedList.size()));


        ret.sort(new MediaProviderTestDataComparator());
        expectedList.sort(new MediaProviderTestDataComparator());
        for(int i=0 ; i <ret.size();i++ ) {
            MediaProviderTestData retData = ret.get(i);
            MediaProviderTestData expectedData = expectedList.get(i);
            assertTrue(retData.equals(expectedData));
        }
    }



    /**
     * MediaScanner/MediaProvider試験2.
     * ・USB1本挿入
     *
     * @throws Exception
     */
    // 要メンテ @Test
    public void mediaScannerTest_USB_Insert_Diff() throws Exception {
        CountDownLatch mScanStartCountLatch1 = new CountDownLatch(1);
        CountDownLatch mScanStartCountLatch2 = new CountDownLatch(1);
        //スキャン
        prepareDiffScan("AlbumArtistListTest",true);


        mScanStartCountLatch1.await(2000, TimeUnit.MILLISECONDS);


        //MediaProvider情報削除
        //デバイス抜去にてProviderの情報は消える（テスト環境では明示的に削除が必要）
        ContentResolver resolver = InstrumentationRegistry.getTargetContext().getContentResolver();
        //resolver.delete(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,null,null);
        //resolver.delete(MediaStore.Audio.Genres.EXTERNAL_CONTENT_URI,null,null);


        //更新ファイルリスト
        ArrayList<String> updateFiles = new ArrayList<String>(){
            {
                add("File002.mp3");
                add("File003.mp3");
                add("File004.mp3");
                add("File005.mp3");
                add("File007.mp3");
                add("File022.mp3");
                add("File023.mp3");
                add("File024.mp3");
                add("File025.mp3");
                add("File027.mp3");
            }
        };
        TestFileManager.setUpdateFileList(updateFiles);

        prepareDiffScan("AlbumArtistListTestDiff",false);

        //
        // mScanStartCountLatch.await();
        mScanStartCountLatch2.await(2000, TimeUnit.MILLISECONDS);


        List<MediaProviderTestData> ret = readMediaProviderTestData(InstrumentationRegistry.getTargetContext());
        List<MediaProviderTestData> expectedList;
        expectedList =mediaProviderTestDiffDataList;
        assertThat(ret.size(), is(expectedList.size()));

        ret.sort(new MediaProviderTestDataComparator());
        expectedList.sort(new MediaProviderTestDataComparator());
        for(int i=0 ; i <ret.size();i++ ) {
            MediaProviderTestData retData = ret.get(i);
            MediaProviderTestData expectedData = expectedList.get(i);
            assertTrue(retData.equals(expectedData));
        }
    }
















    public class MediaProviderTestDataComparator implements Comparator<MediaProviderTestData> {
        public int compare(MediaProviderTestData a, MediaProviderTestData b) {
            //タイトルで並び替え
            String no1 = a.getTitle();
            String no2 = b.getTitle();
            return no1.compareTo(no2);
        }
    }


    private List<MediaProviderTestData> readMediaProviderTestData(Context context) {

        List<MediaProviderTestData> returnData = new ArrayList<>();

        try {
            ContentResolver resolver = context.getContentResolver();

            // Music
            Cursor cursor = resolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                null,
                null,
                null,
                null
            );

            //項目名の一覧を出力
            if(cursor.getCount() == 0) {
                return returnData;
            }

            while (cursor.moveToNext()) {
                MediaProviderTestData data = new MediaProviderTestData.Builder()
                    .Title(cursor.getString(cursor.getColumnIndex(MediaStore.MediaColumns.TITLE)))
                    .Artist(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)))
                    //.AlbumArtist(cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ARTIST)))
                    .AlbumArtist(cursor.getString(cursor.getColumnIndex("album_artist")))
                    .build();

                returnData.add(data);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return returnData;
    }



    static class MediaProviderTestData {
        String mTitle;
        String mArtist;
        String mAlbumArtist;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MediaProviderTestData)) return false;
            MediaProviderTestData f = (MediaProviderTestData) o;
            return
                Objects.equals(mTitle, f.mTitle) &&
                Objects.equals(mArtist, f.mArtist) &&
                Objects.equals(mAlbumArtist, f.mAlbumArtist)
                ;
        }



        public static class Builder {
            private String mTitle;
            private String mArtist;
            private String mAlbumArtist;

            public MediaProviderTestData.Builder Title(String title) {
                this.mTitle = title;
                return this;
            }

            public MediaProviderTestData.Builder Artist(String artist) {
                this.mArtist = artist;
                return this;
            }

            public MediaProviderTestData.Builder AlbumArtist(String albumArtist) {
                this.mAlbumArtist = albumArtist;
                return this;
            }

            public MediaProviderTestData build() {
                return new MediaProviderTestData(this);
            }
        }

        public MediaProviderTestData(MediaProviderTestData.Builder builder) {
            this.mTitle = builder.mTitle;
            this.mArtist = builder.mArtist;
            this.mAlbumArtist = builder.mAlbumArtist;
        }

        String getTitle(){return mTitle;}
        String getArtist(){return mArtist;}
        String getAlbumArtist(){return mAlbumArtist;}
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
