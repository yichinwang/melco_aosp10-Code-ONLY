/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_SC1;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.media.MediaMetadataRetriever;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentRegister;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FilePath;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.MetaDataContent;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.RegistResult;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * MetaDataスキャンを行うクラス.
 * このクラスはワーカースレッドで動作し、 ScanExecutorに対してはmainスレッド経由でメソッドコールする。
 */
public class MetaDataScanner {
    public static final int NUMBER_OF_REGISTER_PER_DB = 80; // MetaDataDao.insertTracksにこの値に影響する処理あり

    @NonNull private final ContentRegister mContentRegister;
    @NonNull private final String mUuid;

    @NonNull private MediaMetadataRetriever mMetadataRetriever = new MediaMetadataRetriever();
    @NonNull private List<Future<Integer>> mRegisterFutures = new LinkedList<>();
    @NonNull private ExecutorService mRegisterExecutor = Executors.newSingleThreadExecutor();

    /**
     * コンストラクタ.
     *
     * @param contentRegister DB登録用オブジェクト非{@code null}。
     * @param uuid            スキャン対象のデバイスのUUID非{@code null}。
     */
    MetaDataScanner(@NonNull ContentRegister contentRegister,
                    @NonNull String uuid) {
        mContentRegister = contentRegister;
        mUuid = uuid;
    }

    /**
     * MetaDataScan実行.
     */
    @ScanResult int execute() {
        MLogger.info(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][IF:IN] execute start @WorkerThread").s10(mUuid));

        mContentRegister.updateScanStatus(mUuid, ScanStatus.METADATA);
        @ScanResult int ret = scan();

        MLogger.info(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][IF:OUT] execute end @WorkerThread").i1((byte) ret));
        return ret;
    }

    private @ScanResult int scan() {
        int fileNum = mContentRegister.findFileNumForMetaDataScan(mUuid);
        int loopCnt = calculateAnalysisLoopCnt(fileNum);

        for (int cnt = 0; cnt < loopCnt; cnt++) {
            if (Thread.currentThread().isInterrupted()) {
                MLogger.debug(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Debug] metaDataScan Scan canceled"));
                shutdownRegisterAndWait();
                return ScanResult.SCAN_STOP;
            }

            List<MetaDataContent.Builder> builders = new ArrayList<>(NUMBER_OF_REGISTER_PER_DB);
            int offset = cnt * NUMBER_OF_REGISTER_PER_DB;
            List<FilePath> paths = mContentRegister.findFilePathsForMetaDataScan(
                mUuid, offset, NUMBER_OF_REGISTER_PER_DB);
            for (FilePath path : paths) {
                if (Thread.currentThread().isInterrupted()) {
                    MLogger.debug(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Debug] metaDataScan Scan canceled"));
                    shutdownRegisterAndWait();
                    return ScanResult.SCAN_STOP;
                }

                MetaDataContent.Builder builder = createMetaDataContentBuilder(path);
                if (builder == null) {
                    continue;
                }
                builders.add(builder);
            }

            Callable<Integer> task = new RegisterTask(builders);
            mRegisterFutures.add(mRegisterExecutor.submit(task));
        }
        return awaitDone();
    }

    private int calculateAnalysisLoopCnt(int fileNum) {
        return (fileNum + NUMBER_OF_REGISTER_PER_DB - 1) / NUMBER_OF_REGISTER_PER_DB;
    }

    private void shutdownRegisterAndWait() {
        try {
            mRegisterExecutor.shutdownNow();
            if (!mRegisterExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                MLogger.error(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Error] task didn't cancel in 5 sec."));
            }
        } catch (InterruptedException ie) {
            MLogger.error(log(LOG_KIND_PDB_SC1,
                "[MetaDataScanner][Error] Interrupted at RegisterExecutor shutdown."));
        }
    }

    private @ScanResult int awaitDone() {
        int ret = ScanResult.SUCCEED;
        for (Future<Integer> future : mRegisterFutures) {
            try {
                Integer result = future.get();
                if (result == null || result == RegistResult.FAILED) {
                    MLogger.debug(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Debug] metaDataScan DB error."));
                    shutdownRegisterAndWait();
                    return ScanResult.DB_ERROR;
                } else if (result == RegistResult.MAX_MDDB_DATA) {
                    MLogger.debug(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Debug] metaDataScan max MDDB Data"));
                    shutdownRegisterAndWait();
                    return ScanResult.MAX_MDDB_DATA;
                }
            } catch (InterruptedException | CancellationException ignored) {
                MLogger.debug(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Debug] metaDataScan Cancelled."));
                shutdownRegisterAndWait();
                return ScanResult.SCAN_STOP;
            } catch (ExecutionException e) {
                MLogger.error(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Error] task throw error." + e.toString()));
                shutdownRegisterAndWait();
                return ScanResult.DB_ERROR;
            }
        }
        return ret;
    }

    private @Nullable MetaDataContent.Builder createMetaDataContentBuilder(@NonNull FilePath filePath) {

        try {
            //ファイルパス設定
            mMetadataRetriever.setDataSource(filePath.getPath());
        } catch (IllegalArgumentException e) {
            MLogger.error(log(LOG_KIND_PDB_SC1,
                "[MetaDataScanner][ERROR] setDataSource IllegalArgumentException error.")
                .s10(getFileName(filePath.getPath())));
            return null;
        } catch (Exception e) {
            MLogger.error(log(LOG_KIND_PDB_SC1,
                "[MetaDataScanner][ERROR] setDataSource Exception error.")
                .s10(getFileName(filePath.getPath())));
            return null;
        }

        MetaDataContent.Builder builder = new MetaDataContent.Builder();

        //ID設定
        builder.folderFileListItemId(filePath.getId());
        //アルバム設定
        String album = mMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM);
        if (null != album) {
            builder.albumName(album);
        } else {
            builder.albumName("");
        }
        //アーティスト設定
        String artist = mMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);
        if (null != artist) {
            builder.artistName(artist);
        } else {
            builder.artistName("");
        }
        //ジャンル設定
        String genre = mMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE);
        if (null != genre) {
            builder.genreName(genre);
        } else {
            builder.genreName("");
        }
        //アルバムアーティスト設定
        String albumArtist = mMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST);
        if (null != albumArtist) {
            builder.albumArtistName(albumArtist);
        } else {
            builder.albumArtistName("");
        }
        //トラック番号設定
        String trackNo = mMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER);
        if (null != trackNo) {
            int convTrackNo = ScanUtility.convertTrackNumberToInt(trackNo);
            builder.trackNumber(convTrackNo);
        } else {
            builder.trackNumber(0);
        }

        //タイトルの補正
        //タイトルが空の場合はファイル名拡張子なし、拡張子のみの場合はファイル名全体
        String titleName = mMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE);
        if (null == titleName || 0 == titleName.length()) {
            titleName = getFileNameWithoutExtension(filePath.getPath());
            MLogger.info(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][INFO] title name is null.").s10(titleName));
        }
        builder.trackName(titleName);

        //差分Scan状態
        builder.diffScanStatus(filePath.getDiffScanStatus());
        return builder;
    }

    private @NonNull String getFileName(@NonNull String filePath) {
        File tempFile = new File(filePath);
        return tempFile.getName();
    }

    @NonNull private String getFileNameWithoutExtension(@NonNull String filePath) {
        File tempFile = new File(filePath);
        String fileName = tempFile.getName();

        int point = fileName.lastIndexOf(".");
        if (point != -1 && point != 0) {
            return fileName.substring(0, point);
        }
        return fileName;
    }

    private class RegisterTask implements Callable<Integer> {
        private final @NonNull List<MetaDataContent.Builder> mBuilders;

        private RegisterTask(@NonNull List<MetaDataContent.Builder> builders) {
            mBuilders = builders;
        }

        @Override public Integer call() {
            List<MetaDataContent> contents = new LinkedList<>();
            for (MetaDataContent.Builder builder : mBuilders) {
                MetaDataContent content = builder.build();
                contents.add(content);

                MLogger.verbose(log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Verbose] Content info.")
                    .s10(content.getTrackName())
                    .s10(content.getAlbumName())
                    .s10(content.getArtistName())
                    .s10(content.getAlbumArtistName())
                    .s10(content.getGenreName())
                    .i4(content.getTrackNumber()));
            }
            return mContentRegister.addMetaDataContents(mUuid, contents);
        }
    }
}
