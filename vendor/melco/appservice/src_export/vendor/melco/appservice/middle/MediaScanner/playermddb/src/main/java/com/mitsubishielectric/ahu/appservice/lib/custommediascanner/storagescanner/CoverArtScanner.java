/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_SC1;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ContentRegister;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FileAlbumPath;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.RegistResult;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.ScanStatus;

import java.io.File;
import java.util.List;

class CoverArtScanner {

    // タグから取得するアートワーク画像の最大サイズ(byte)
    private static final int MIN_ARTWORK_FILE_SIZE = 4;
    // タグから取得するアートワーク画像の最大サイズ(byte)
    private static final int MAX_ARTWORK_FILE_SIZE = 512 * 1024;
    // タグから取得するアートワーク画像の最大画素数(pixel)
    private static final int MAX_ARTWORK_PIXEL_SIZE = 1572864;
    // アルバムカバーアートの最大縦Pixel
    private static final int MAX_ALBUM_COVERART_HEIGHT = 256;
    // アルバムカバーアートの最大横Pixel
    private static final int MAX_ALBUM_COVERART_WIDTH = 256;
    // カバーアートスキャン一回当たりの件数
    private static final int ANALISYS_NUM_OF_ONCE = 50;
    @NonNull
    private final ContentRegister mContentRegister; // DB登録用インタフェース
    @NonNull
    private final String mUuid; // スキャン対象デバイスのUUID
    @NonNull
    private MediaMetadataRetriever mMetadataRetriever = new MediaMetadataRetriever();

    /**
     * コンストラクタ.
     *
     * @param contentRegister DB登録用オブジェクト非{@code null}。
     * @param uuid            スキャン対象のデバイスのUUID非{@code null}。
     */
    CoverArtScanner(@NonNull ContentRegister contentRegister,
                    @NonNull String uuid) {
        mContentRegister = contentRegister;
        mUuid = uuid;
    }

    /**
     * MetaDataのスキャンを行う.
     *
     * @return 成否
     */
    @ScanResult
    private int coverArtScan() {

        List<FileAlbumPath> filePathLists =
            mContentRegister.findFilePathListOfFirstTrackInAlbum(mUuid);

        //解析ループ回数算出
        int analysisLoopCnt;
        if (0 == filePathLists.size() % ANALISYS_NUM_OF_ONCE) {
            analysisLoopCnt = (filePathLists.size() / ANALISYS_NUM_OF_ONCE);
        } else {
            analysisLoopCnt = (filePathLists.size() / ANALISYS_NUM_OF_ONCE) + 1;
        }

        for (int analyzeLoop = 0; analyzeLoop < analysisLoopCnt; analyzeLoop++) {
            //中断チェック
            if (Thread.currentThread().isInterrupted()) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][Debug] "
                    + "CoverArtScanner#CoverArtScan Scan canceled"));
                return ScanResult.SCAN_STOP;
            }

            //ファイル取得のオフセット位置
            int fromIndex = analyzeLoop * ANALISYS_NUM_OF_ONCE;

            int toIndex = fromIndex + ANALISYS_NUM_OF_ONCE;
            if (toIndex >= filePathLists.size()) {
                toIndex = filePathLists.size();
            }

            int ret = addAlbumCoverArtContents(mUuid, filePathLists.subList(fromIndex, toIndex));

            if (RegistResult.FAILED == ret) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Error] "
                    + "MetaDataScanner#metaDataScan Failed"));
                return ScanResult.SCAN_STOP;
            } else if (RegistResult.MAX_MDDB_DATA == ret) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[MetaDataScanner][Debug] "
                    + "MetaDataScanner#metaDataScan max MDDB Data"));
                return ScanResult.MAX_MDDB_DATA;
            }
        }
        return ScanResult.SUCCEED;
    }

    /**
     * AlbumCoverArtを登録する.
     *
     * @param volumeId      CoverArtスキャン対象Fileを持つVolumeのID
     * @param filePathLists 登録するカバーアートのファイルパスの一覧
     * @return Success/Failure/MaxMddbData
     */
    private int addAlbumCoverArtContents(@NonNull String volumeId,
                                         @NonNull List<FileAlbumPath> filePathLists) {

        for (FileAlbumPath filePath : filePathLists) {
            //中断チェック
            if (Thread.currentThread().isInterrupted()) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][Debug] "
                    + "addAlbumCoverArtContents Scan canceled"));
                return RegistResult.CANCEL;
            }

            File tempFile = new File(filePath.getPath());
            String fileName = tempFile.getName();
            try {
                //ファイルパス設定
                mMetadataRetriever.setDataSource(filePath.getPath());
            } catch (IllegalArgumentException e) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                    "[CoverArtScanner][ERROR] setDataSource IllegalArgumentException error.")
                    .s10(fileName));
                continue;
            } catch (Exception e) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1,
                    "[CoverArtScanner][ERROR] setDataSource Exception error.")
                    .s10(fileName));
                continue;
            }

            byte[] picture = mMetadataRetriever.getEmbeddedPicture();
            if (null == picture) {
                continue;
            }

            /// 容量確認
            /// 最小サイズ確認
            if (MIN_ARTWORK_FILE_SIZE > picture.length) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][Debug] "
                    + "addAlbumCoverArtContents File size is less.").i4(picture.length));
                continue;
            }
            /// 最大サイズ確認
            if (MAX_ARTWORK_FILE_SIZE < picture.length) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][Debug] "
                    + "addAlbumCoverArtContents File size is over.").i4(picture.length));
                continue;
            }

            /// ファイルフォーマット確認
            if (!isSupportFileFormat(picture)) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][Debug] "
                    + "addAlbumCoverArtContents Format is not support."));
                continue;
            }
            Bitmap changeBitmap = null;
            try {
                changeBitmap = createBitmap(picture);
                if (null == changeBitmap) {
                    MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][Debug] "
                        + "addAlbumCoverArtContents processingBitmap Fault."));
                    continue;
                }

                //キャンセルチェック
                if (Thread.currentThread().isInterrupted()) {
                    MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][Debug] "
                        + "addAlbumCoverArtContents Scan canceled."));
                    return RegistResult.CANCEL;
                }

                /// ファイル形式をjpegに変換
                /// カバーアートを保存
                /// DBに登録
                int ret = mContentRegister.updateAlbumCoverArt(
                    volumeId, filePath.getAlbumId(), filePath.getFileId().getId(), changeBitmap);
                if (RegistResult.FAILED == ret) {
                    MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][Debug] "
                        + "addAlbumCoverArtContents Fault"));
                } else if (RegistResult.MAX_MDDB_DATA == ret) {
                    MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][Error] "
                        + "addAlbumCoverArtContents MaxMddbData"));
                    return RegistResult.MAX_MDDB_DATA;
                }
            } finally {
                if (null != changeBitmap) {
                    changeBitmap.recycle();
                }
            }

        }

        return RegistResult.SUCCESS;
    }


    /**
     * サポートファイルのチェック.
     *
     * @param picture DB登録用オブジェクト非{@code null}。
     * @return サポートしているファイルタイプか否か。
     */
    private boolean isSupportFileFormat(byte[] picture) {
        /// 型確認
        boolean isType = false;
        /// JPEG
        if ((picture[0] == (byte) 0xFF)
            && (picture[1] == (byte) 0xD8)) {
            isType = true;
        }
        /// PNG
        if ((picture[0] == (byte) 0x89)
            && (picture[1] == (byte) 0x50)
            && (picture[2] == (byte) 0x4E)
            && (picture[3] == (byte) 0x47)) {
            isType = true;
        }
        /// GIF
        if ((picture[0] == (byte) 0x47)
            && (picture[1] == (byte) 0x49)
            && (picture[2] == (byte) 0x46)
            && (picture[3] == (byte) 0x38)) {
            isType = true;
        }
        /// BMP
        if ((picture[0] == (byte) 0x42)
            && (picture[1] == (byte) 0x4D)) {
            isType = true;
        }

        return isType;
    }

    /**
     * ビットマップ生成.
     *
     * @param picture DB登録用オブジェクト非{@code null}。
     * @return ビットマップ
     */
    private Bitmap createBitmap(byte[] picture) {
        @Nullable Bitmap changeBitmap = null;
        @Nullable Bitmap picBitmap = null;
        try {
            /// Bitmap変換
            try {
                picBitmap = BitmapFactory.decodeByteArray(picture, 0, picture.length);
            } catch (OutOfMemoryError e) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][ERROR] "
                    + "createBitmap OutOfMemoryError occur."));
                return null;
            } catch (IllegalArgumentException e) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][ERROR] "
                    + "createBitmap decodeByteArray IllegalArgumentException occur."));
                return null;
            }
            if (null == picBitmap) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][ERROR] "
                    + "createBitmap decodeByteArray is null."));
                return null;
            }
            //キャンセルチェック
            if (Thread.currentThread().isInterrupted()) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][ERROR] "
                    + "createBitmap Scan canceled."));
                return null;
            }

            /// 画素数確認
            int width = picBitmap.getWidth();
            int height = picBitmap.getHeight();
            if ((0 == width) || (0 == height)) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][ERROR] "
                    + "createBitmap Pixel size is zero.").i4(width * height));
                return null;
            }
            if (MAX_ARTWORK_PIXEL_SIZE < (width * height)) {
                MLogger.error(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][ERROR] "
                    + "createBitmap Pixel size is over.").i4(width * height));
                return null;
            }

            /// 縮尺変更
            int dstWidth = width;
            int dstHeight = height;

            if (height > MAX_ALBUM_COVERART_HEIGHT || width > MAX_ALBUM_COVERART_WIDTH) {
                if (height > width) {
                    dstWidth = Math.round(MAX_ALBUM_COVERART_WIDTH * (float) width / height);
                    dstHeight = MAX_ALBUM_COVERART_HEIGHT;
                } else {
                    dstWidth = MAX_ALBUM_COVERART_WIDTH;
                    dstHeight = Math.round(MAX_ALBUM_COVERART_HEIGHT * (float) height / width);
                }
            }

            try {
                changeBitmap = Bitmap.createScaledBitmap(picBitmap, dstWidth, dstHeight, true);
            } catch (IllegalArgumentException e) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][ERROR] "
                    + "createBitmap createScaledBitmap IllegalArgumentException occur."));
                return null;
            }
            if (null == changeBitmap) {
                MLogger.debug(MLogger.log(LOG_KIND_PDB_SC1, "[CoverArtScanner][ERROR] "
                    + "createBitmap createScaledBitmap is null."));
                return null;
            }

        } finally {
            if ((picBitmap != null) && (picBitmap != changeBitmap)) {
                picBitmap.recycle();
            }
        }

        return changeBitmap;
    }

    /**
     * CoverArtScan実行.
     */
    @ScanResult
    int execute() {
        MLogger.info(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][IF:IN] execute start @WorkerThread").s10(mUuid));

        mContentRegister.updateScanStatus(mUuid, ScanStatus.COVERART);

        // CoverArtスキャンの実施
        @ScanResult int ret = coverArtScan();

        MLogger.info(MLogger.log(LOG_KIND_PDB_SC1, "[StorageScanner][IF:OUT] execute end @WorkerThread")
            .i1((byte) ret));

        return ret;
    }
}
