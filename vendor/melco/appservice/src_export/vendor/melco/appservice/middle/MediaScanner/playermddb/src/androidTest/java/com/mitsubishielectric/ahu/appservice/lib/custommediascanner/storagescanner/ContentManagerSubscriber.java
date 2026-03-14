/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import androidx.annotation.NonNull;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentManager;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanInfo;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.StorageVolumeInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.Assert.fail;

public class ContentManagerSubscriber {
    private ContentManager mContentManager;
    private List<Pair<String, CountDownLatch>> mMountCounters;
    private List<Pair<String, CountDownLatch>> mUnmountCounters;
    private List<Pair<String, CountDownLatch>> mInitContentCounter;
    private List<Pair<String, CountDownLatch>> mFolderFileScanWait;
    private List<Pair<String, CountDownLatch>> mFolderFileContentAvailableWaits;
    private List<Pair<String, CountDownLatch>> mFolderFileContentGetWaits;
    private List<Pair<String, CountDownLatch>> mFolderFileContentWait;
    private List<Pair<String, CountDownLatch>> mMetaDataScanWait;
    private List<Pair<String, CountDownLatch>> mMetaDataContentAvailableWait;
    private List<Pair<String, CountDownLatch>> mMetaDataContentWait;
    private List<Pair<String, CountDownLatch>> mCoverArtScanWait;
    private List<Pair<String, CountDownLatch>> mCoverArtContentAvailableWait;
    private List<Pair<String, CountDownLatch>> mCoverArtContentWait;
    private List<Pair<String, CountDownLatch>> mScanCompleteWaits;

    public ContentManagerSubscriber(ContentManager contentManager) {
        mContentManager = contentManager;
    }

    ContentManagerSubscriber mountWait(CountDownLatch countDownLatch) {
        if (null == mMountCounters) {
            mMountCounters = new ArrayList<>();
        }
        mMountCounters.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber unmountWait(CountDownLatch countDownLatch) {
        if (null == mUnmountCounters) {
            mUnmountCounters = new ArrayList<>();
        }
        mUnmountCounters.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber initContentWait(CountDownLatch countDownLatch) {
        if (null == mInitContentCounter) {
            mInitContentCounter = new ArrayList<>();
        }
        mInitContentCounter.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber folderFileScanWait(CountDownLatch countDownLatch) {
        if (null == mFolderFileScanWait) {
            mFolderFileScanWait = new ArrayList<>();
        }
        mFolderFileScanWait.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber folderFileContentAvailableWait(CountDownLatch countDownLatch) {
        if (null == mFolderFileContentAvailableWaits) {
            mFolderFileContentAvailableWaits = new ArrayList<>();
        }
        mFolderFileContentAvailableWaits.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber folderFileContentAllWait(CountDownLatch countDownLatch) {
        if (null == mFolderFileContentWait) {
            mFolderFileContentWait = new ArrayList<>();
        }
        mFolderFileContentWait.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber metaDataScanWait(CountDownLatch countDownLatch) {
        if (null == mMetaDataScanWait) {
            mMetaDataScanWait = new ArrayList<>();
        }
        mMetaDataScanWait.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber metaDataContentAvailableWait(CountDownLatch countDownLatch) {
        if (null == mMetaDataContentAvailableWait) {
            mMetaDataContentAvailableWait = new ArrayList<>();
        }
        mMetaDataContentAvailableWait.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber metaDataContentWait(CountDownLatch countDownLatch) {
        if (null == mMetaDataContentWait) {
            mMetaDataContentWait = new ArrayList<>();
        }
        mMetaDataContentWait.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber coverArtScanWait(CountDownLatch countDownLatch) {
        if (null == mCoverArtScanWait) {
            mCoverArtScanWait = new ArrayList<>();
        }
        mCoverArtScanWait.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber coverArtContentAvailableWait(CountDownLatch countDownLatch) {
        if (null == mCoverArtContentAvailableWait) {
            mCoverArtContentAvailableWait = new ArrayList<>();
        }
        mCoverArtContentAvailableWait.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber coverArtContentWait(CountDownLatch countDownLatch) {
        if (null == mCoverArtContentWait) {
            mCoverArtContentWait = new ArrayList<>();
        }
        mCoverArtContentWait.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber scanCompleteWait(CountDownLatch countDownLatch) {
        if (null == mScanCompleteWaits) {
            mScanCompleteWaits = new ArrayList<>();
        }
        mScanCompleteWaits.add(new Pair<>("", countDownLatch));
        return this;
    }

    ContentManagerSubscriber mountWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mMountCounters) {
            mMountCounters = new ArrayList<>();
        }
        mMountCounters.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber unmountWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mUnmountCounters) {
            mUnmountCounters = new ArrayList<>();
        }
        mUnmountCounters.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber initContentWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mInitContentCounter) {
            mInitContentCounter = new ArrayList<>();
        }
        mInitContentCounter.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber folderFileScanWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mFolderFileScanWait) {
            mFolderFileScanWait = new ArrayList<>();
        }
        mFolderFileScanWait.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber folderFileContentAvailableWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mFolderFileContentAvailableWaits) {
            mFolderFileContentAvailableWaits = new ArrayList<>();
        }
        mFolderFileContentAvailableWaits.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber folderFileContentAllWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mFolderFileContentWait) {
            mFolderFileContentWait = new ArrayList<>();
        }
        mFolderFileContentWait.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber metaDataScanWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mMetaDataScanWait) {
            mMetaDataScanWait = new ArrayList<>();
        }
        mMetaDataScanWait.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber metaDataContentAvailableWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mMetaDataContentAvailableWait) {
            mMetaDataContentAvailableWait = new ArrayList<>();
        }
        mMetaDataContentAvailableWait.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber metaDataContentWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mMetaDataContentWait) {
            mMetaDataContentWait = new ArrayList<>();
        }
        mMetaDataContentWait.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber coverArtScanWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mCoverArtScanWait) {
            mCoverArtScanWait = new ArrayList<>();
        }
        mCoverArtScanWait.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber coverArtContentAvailableWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mCoverArtContentAvailableWait) {
            mCoverArtContentAvailableWait = new ArrayList<>();
        }
        mCoverArtContentAvailableWait.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber coverArtContentWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mCoverArtContentWait) {
            mCoverArtContentWait = new ArrayList<>();
        }
        mCoverArtContentWait.add(new Pair<>(Uuid, countDownLatch));
        return this;
    }

    ContentManagerSubscriber scanCompleteWait(String Uuid, CountDownLatch countDownLatch) {
        if (null == mScanCompleteWaits) {
            mScanCompleteWaits = new ArrayList<>();
        }
        mScanCompleteWaits.add(new Pair<>(Uuid, countDownLatch));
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
                if (mMountCounters.get(0).first.isEmpty()) {
                    mMountCounters.get(0).second.countDown();
                } else {
                    if (mMountCounters.get(0).first.equals(volumeInfo.getId().getUuid())) {
                        mMountCounters.get(0).second.countDown();
                    }
                }
                if (0 == mMountCounters.get(0).second.getCount()) {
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
                if (mUnmountCounters.get(0).first.isEmpty()) {
                    mUnmountCounters.get(0).second.countDown();
                } else {
                    if (mUnmountCounters.get(0).first.equals(volumeId.getUuid())) {
                        mUnmountCounters.get(0).second.countDown();
                    }
                }
                if (0 == mUnmountCounters.get(0).second.getCount()) {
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
                        if (mFolderFileScanWait.get(0).first.isEmpty()) {
                            mFolderFileScanWait.get(0).second.countDown();
                        } else {
                            if (mFolderFileScanWait.get(0).first.equals(volumeId.getUuid())) {
                                mFolderFileScanWait.get(0).second.countDown();
                            }
                        }
                        if (0 == mFolderFileScanWait.get(0).second.getCount()) {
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
                        if (mMetaDataScanWait.get(0).first.isEmpty()) {
                            mMetaDataScanWait.get(0).second.countDown();
                        } else {
                            if (mMetaDataScanWait.get(0).first.equals(volumeId.getUuid())) {
                                mMetaDataScanWait.get(0).second.countDown();
                            }
                        }
                        if (0 == mMetaDataScanWait.get(0).second.getCount()) {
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
                        if (mCoverArtScanWait.get(0).first.isEmpty()) {
                            mCoverArtScanWait.get(0).second.countDown();
                        } else {
                            if (mCoverArtScanWait.get(0).first.equals(volumeId.getUuid())) {
                                mCoverArtScanWait.get(0).second.countDown();
                            }
                        }
                        if (0 == mCoverArtScanWait.get(0).second.getCount()) {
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
                        if (mScanCompleteWaits.get(0).first.isEmpty()) {
                            mScanCompleteWaits.get(0).second.countDown();
                        } else {
                            if (mScanCompleteWaits.get(0).first.equals(volumeId.getUuid())) {
                                mScanCompleteWaits.get(0).second.countDown();
                            }
                        }
                        if (0 == mScanCompleteWaits.get(0).second.getCount()) {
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
        mContentManager.subscribeContentListener(new ContentManager.ContentListener() {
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
                            if (mInitContentCounter.get(0).first.isEmpty()) {
                                mInitContentCounter.get(0).second.countDown();
                            } else {
                                if (mInitContentCounter.get(0).first.equals(volumeId.getUuid())) {
                                    mInitContentCounter.get(0).second.countDown();
                                }
                            }
                            if (0 == mInitContentCounter.get(0).second.getCount()) {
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
                            if (mFolderFileContentAvailableWaits.get(0).first.isEmpty()) {
                                mFolderFileContentAvailableWaits.get(0).second.countDown();
                            } else {
                                if (mFolderFileContentAvailableWaits.get(0).first.equals(volumeId.getUuid())) {
                                    mFolderFileContentAvailableWaits.get(0).second.countDown();
                                }
                            }
                            if (0 == mFolderFileContentAvailableWaits.get(0).second.getCount()) {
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
                            if (mFolderFileContentWait.get(0).first.isEmpty()) {
                                mFolderFileContentWait.get(0).second.countDown();
                            } else {
                                if (mFolderFileContentWait.get(0).first.equals(volumeId.getUuid())) {
                                    mFolderFileContentWait.get(0).second.countDown();
                                }
                            }
                            if (0 == mFolderFileContentWait.get(0).second.getCount()) {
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

                            if (mInitContentCounter.get(0).first.isEmpty()) {
                                mInitContentCounter.get(0).second.countDown();
                            } else {
                                if (mInitContentCounter.get(0).first.equals(volumeId.getUuid())) {
                                    mInitContentCounter.get(0).second.countDown();
                                }
                            }
                            if (0 == mInitContentCounter.get(0).second.getCount()) {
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
                            if (mMetaDataContentAvailableWait.get(0).first.isEmpty()) {
                                mMetaDataContentAvailableWait.get(0).second.countDown();
                            } else {
                                if (mMetaDataContentAvailableWait.get(0).first.equals(volumeId.getUuid())) {
                                    mMetaDataContentAvailableWait.get(0).second.countDown();
                                }
                            }
                            if (0 == mMetaDataContentAvailableWait.get(0).second.getCount()) {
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
                            if (mMetaDataContentWait.get(0).first.isEmpty()) {
                                mMetaDataContentWait.get(0).second.countDown();
                            } else {
                                if (mMetaDataContentWait.get(0).first.equals(volumeId.getUuid())) {
                                    mMetaDataContentWait.get(0).second.countDown();
                                }
                            }
                            if (0 == mMetaDataContentWait.get(0).second.getCount()) {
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
                            if (mInitContentCounter.get(0).first.isEmpty()) {
                                mInitContentCounter.get(0).second.countDown();
                            } else {
                                if (mInitContentCounter.get(0).first.equals(volumeId.getUuid())) {
                                    mInitContentCounter.get(0).second.countDown();
                                }
                            }
                            if (0 == mInitContentCounter.get(0).second.getCount()) {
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
                            if (mCoverArtContentAvailableWait.get(0).first.isEmpty()) {
                                mCoverArtContentAvailableWait.get(0).second.countDown();
                            } else {
                                if (mCoverArtContentAvailableWait.get(0).first.equals(volumeId.getUuid())) {
                                    mCoverArtContentAvailableWait.get(0).second.countDown();
                                }
                            }
                            if (0 == mCoverArtContentAvailableWait.get(0).second.getCount()) {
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
                            if (mCoverArtContentWait.get(0).first.isEmpty()) {
                                mCoverArtContentWait.get(0).second.countDown();
                            } else {
                                if (mCoverArtContentWait.get(0).first.equals(volumeId.getUuid())) {
                                    mCoverArtContentWait.get(0).second.countDown();
                                }
                            }
                            if (0 == mCoverArtContentWait.get(0).second.getCount()) {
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
