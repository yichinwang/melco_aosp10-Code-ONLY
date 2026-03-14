/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.Assert.fail;

// スキャンの待機・監視クラス
class SubscriberTestUtil {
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

    SubscriberTestUtil mountWait(CountDownLatch countDownLatch) {
        if (null == mMountCounters) {
            mMountCounters = new ArrayList<>();
        }
        mMountCounters.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil unmountWait(CountDownLatch countDownLatch) {
        if (null == mUnmountCounters) {
            mUnmountCounters = new ArrayList<>();
        }
        mUnmountCounters.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil initContentWait(CountDownLatch countDownLatch) {
        if (null == mInitContentCounter) {
            mInitContentCounter = new ArrayList<>();
        }
        mInitContentCounter.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil folderFileScanWait(CountDownLatch countDownLatch) {
        if (null == mFolderFileScanWait) {
            mFolderFileScanWait = new ArrayList<>();
        }
        mFolderFileScanWait.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil folderFileContentAvailableWait(CountDownLatch countDownLatch) {
        if (null == mFolderFileContentAvailableWaits) {
            mFolderFileContentAvailableWaits = new ArrayList<>();
        }
        mFolderFileContentAvailableWaits.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil folderFileContentAvailableWaits(List<CountDownLatch> countDownLatches) {
        mFolderFileContentAvailableWaits = countDownLatches;
        return this;
    }
    SubscriberTestUtil folderFileContentAllWait(CountDownLatch countDownLatch) {
        if (null == mFolderFileContentWait) {
            mFolderFileContentWait = new ArrayList<>();
        }
        mFolderFileContentWait.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil metaDataScanWait(CountDownLatch countDownLatch) {
        if (null == mMetaDataScanWait) {
            mMetaDataScanWait = new ArrayList<>();
        }
        mMetaDataScanWait.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil metaDataContentAvailableWait(CountDownLatch countDownLatch) {
        if (null == mMetaDataContentAvailableWait) {
            mMetaDataContentAvailableWait = new ArrayList<>();
        }
        mMetaDataContentAvailableWait.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil metaDataContentWait(CountDownLatch countDownLatch) {
        if (null == mMetaDataContentWait) {
            mMetaDataContentWait = new ArrayList<>();
        }
        mMetaDataContentWait.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil coverArtScanWait(CountDownLatch countDownLatch) {
        if (null == mCoverArtScanWait) {
            mCoverArtScanWait = new ArrayList<>();
        }
        mCoverArtScanWait.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil coverArtContentAvailableWait(CountDownLatch countDownLatch) {
        if (null == mCoverArtContentAvailableWait) {
            mCoverArtContentAvailableWait = new ArrayList<>();
        }
        mCoverArtContentAvailableWait.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil coverArtContentWait(CountDownLatch countDownLatch) {
        if (null == mCoverArtContentWait) {
            mCoverArtContentWait = new ArrayList<>();
        }
        mCoverArtContentWait.add(countDownLatch);
        return this;
    }
    SubscriberTestUtil scanCompleteWait(CountDownLatch countDownLatch) {
        if (null == mScanCompleteWaits) {
            mScanCompleteWaits = new ArrayList<>();
        }
        mScanCompleteWaits.add(countDownLatch);
        return this;
    }
    void subscribe( ContentManagerImpl contentManager ) {
        contentManager.subscribeMountListener(new ContentManager.MountListener() {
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
        contentManager.subscribeScanListener(new ContentManager.ScanListener() {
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
                    default: {
                        break;
                    }
                }
            }
        });
        contentManager.subscribeContentListener(new ContentManager.ContentListener() {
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