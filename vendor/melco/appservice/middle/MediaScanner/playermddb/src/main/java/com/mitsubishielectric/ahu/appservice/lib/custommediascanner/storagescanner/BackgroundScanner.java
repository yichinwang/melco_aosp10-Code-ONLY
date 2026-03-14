/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_SC1;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.CoverArtScanConfig;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentKind;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentRegister;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;

import java.nio.charset.Charset;


class BackgroundScanner {
    @NonNull
    private final ContentRegister mContentRegister;
    @NonNull
    private Charset mCharset = Charset.defaultCharset();
    private @Nullable Context mContext = null;

    BackgroundScanner(@NonNull ContentRegister contentRegister) {
        this.mContentRegister = contentRegister;
    }

    /**
     * Charset取得.
     *
     * @return charset
     */
    @NonNull
    private synchronized Charset getCharset() {
        return mCharset;
    }

    /**
     * Charset設定.
     *
     * @param charset ライブラリに設定されたcharset
     */
    synchronized void setCharset(@NonNull Charset charset) {
        mCharset = charset;
    }

    /**
     * Context設定.
     *
     * @param context ライブラリに設定されたContext
     */
    synchronized void setContext(@NonNull Context context) {
        mContext = context;
    }

    /**
     * ThreadPriority設定.
     */
    void adjustThreadPriority() {
        //        MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][IF:IN] adjustThreadPriority."));
        //        android.os.Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
    }

    /**
     * ワーカスレッド上でスキャン実施.
     *
     * @param uuid      対象ストレージ
     * @param mountPath 対象マウントパス
     */
    void scan(@NonNull String uuid, @NonNull String mountPath) {
        MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][IF:IN] scan.").s10(uuid));

        if (mContentRegister.getScanStatus(uuid) == ScanStatus.COMPLETE) {
            MLogger.error(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][ERROR] ScanComplete already completed."));
            return;
        }

        // 自前のスキャンを行う前に、MediaScannerのスキャンを停止させる。
        // 再開はScanSchedulerが全ての自前スキャン完了後に行っている。
        broadcastMediaScannerIntent("CancelScan");

        if (doFolderFileScan(uuid, mountPath)) {
            return;
        }
        mContentRegister.deleteContentInfoAfterFolderFileScan(uuid);

        if (doMetaDataScan(uuid)) {
            return;
        }
        if (doPlaylistScan(uuid, mountPath)) {
            return;
        }
        mContentRegister.deleteContentInfoAfterMetaDataScan(uuid);

        if (doCoverArtScan(uuid)) {
            return;
        }
        mContentRegister.updateScanStatus(uuid, ScanStatus.COMPLETE);

        MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][IF:OUT] scan."));
    }

    private boolean doFolderFileScan(@NonNull String uuid, @NonNull String mountPath) {
        mContentRegister.updateScanStatus(uuid, ScanStatus.FOLDEFFILE);
        FolderFileScanner folderFileScanner = new FolderFileScanner(mContentRegister, uuid, mountPath);
        @ScanResult int result = folderFileScanner.execute();
        mContentRegister.updateUnScannedContentToNotExist(uuid, ContentKind.FOLDERFILE);

        if (result == ScanResult.DB_ERROR) {
            MLogger.error(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][ERROR] FolderFileScan DB Error."));
            mContentRegister.updateScanStatus(uuid, ScanStatus.COMPLETE);
            return true;
        }
        if (result == ScanResult.SCAN_STOP) {
            MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][INFO] FolderFileScan stop."));
            mContentRegister.updateScanStatus(uuid, ScanStatus.PENDING);
            return true;
        }
        if (result == ScanResult.MAX_MDDB_DATA) {
            MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][ERROR] FolderFileScan Max Mddb Data."));
            mContentRegister.updateScanStatus(uuid, ScanStatus.COMPLETE);
            return true;
        }
        return false;
    }

    private boolean doMetaDataScan(@NonNull String uuid) {
        mContentRegister.updateScanStatus(uuid, ScanStatus.METADATA);
        MetaDataScanner metaDataScanner = new MetaDataScanner(mContentRegister, uuid);
        @ScanResult int result = metaDataScanner.execute();
        if (result == ScanResult.DB_ERROR) {
            MLogger.error(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][ERROR] MetaDataScan DB Error."));
            mContentRegister.updateScanStatus(uuid, ScanStatus.COMPLETE);
            return true;
        }
        if (result == ScanResult.SCAN_STOP) {
            MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][INFO] MetaDataScan stop."));
            mContentRegister.updateScanStatus(uuid, ScanStatus.PENDING);
            return true;
        }
        if (result == ScanResult.MAX_MDDB_DATA) {
            MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][ERROR] MetaDataScan Max Mddb Data."));
            mContentRegister.updateScanStatus(uuid, ScanStatus.COMPLETE);
            return true;
        }
        return false;
    }

    private boolean doPlaylistScan(@NonNull String uuid, @NonNull String mountPath) {
        PlaylistScanner playlistScanner = new PlaylistScanner(mContentRegister, uuid, mCharset, mountPath);
        @ScanResult int result = playlistScanner.execute();
        mContentRegister.updateUnScannedContentToNotExist(uuid, ContentKind.METADATA);
        if (result == ScanResult.DB_ERROR) {
            MLogger.error(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][ERROR] PlaylistScan DB Error."));
            mContentRegister.updateScanStatus(uuid, ScanStatus.COMPLETE);
            return true;
        }
        if (result == ScanResult.SCAN_STOP) {
            MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][INFO] PlaylistScan stop."));
            mContentRegister.updateScanStatus(uuid, ScanStatus.PENDING);
            return true;
        }
        if (result == ScanResult.MAX_MDDB_DATA) {
            MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][ERROR] PlaylistScan Max Mddb Data."));
            mContentRegister.updateScanStatus(uuid, ScanStatus.COMPLETE);
            return true;
        }
        return false;
    }

    private boolean doCoverArtScan(@NonNull String uuid) {
        if (CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            mContentRegister.updateScanStatus(uuid, ScanStatus.COVERART);
            CoverArtScanner coverArtScanner = new CoverArtScanner(mContentRegister, uuid);
            @ScanResult int result = coverArtScanner.execute();
            mContentRegister.updateUnScannedContentToNotExist(uuid, ContentKind.COVERART);

            if (result == ScanResult.DB_ERROR) {
                MLogger.error(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][ERROR] CoverArtScan DB Error."));
                mContentRegister.updateScanStatus(uuid, ScanStatus.COMPLETE);
                return true;
            }
            if (result == ScanResult.SCAN_STOP) {
                MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][INFO] CoverArtScan stop."));
                mContentRegister.updateScanStatus(uuid, ScanStatus.PENDING);
                return true;
            }
            if (result == ScanResult.MAX_MDDB_DATA) {
                MLogger.info(log(LOG_KIND_PDB_SC1, "[BackgroundScanner][ERROR] CoverArtScan Max Mddb Data."));
                mContentRegister.updateScanStatus(uuid, ScanStatus.COMPLETE);
                return true;
            }
        }
        return false;
    }

    /**
     * ワーカスレッド上でMediaScannerのスキャン開始を要求.
     */
    void requestMediaScannerScan() {
        MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[BackgroundScanner][Debug] requestMediaScannerScan"));
        broadcastMediaScannerIntent("DoScan");
    }

    /**
     * ワーカスレッド上でMediaScannerのスキャン停止を要求.
     */
    void cancelMediaScannerScan() {
        MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[BackgroundScanner][Debug] cancelMediaScannerScan"));
        broadcastMediaScannerIntent("CancelScan");
    }

    private void broadcastMediaScannerIntent(@NonNull String name) {
        if (mContext != null) {
            Uri data = new Uri.Builder().scheme("file").build();
            Intent intent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            intent.putExtra(name, true);
            intent.setData(data);
            mContext.getApplicationContext().sendBroadcast(intent);

            MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1,
                "[BackgroundScanner][Debug] ACTION_MEDIA_SCANNER_SCAN_FILE " + name));
        }
    }
}
