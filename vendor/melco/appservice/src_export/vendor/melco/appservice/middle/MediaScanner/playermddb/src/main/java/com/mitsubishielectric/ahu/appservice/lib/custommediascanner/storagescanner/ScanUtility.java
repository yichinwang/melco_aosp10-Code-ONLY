/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_MAIN;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.io.File;

final class ScanUtility {
    private static final int MAX_CHARACTER_OF_FILE = 510; // 最大ファイル文字数

    /**
     * ファイル名から拡張子を取得する.
     *
     * @param fileName ファイル名。非{@code null}。
     * @return ファイルの拡張子。拡張子が存在しない場合は、nullを返却する。
     */
    @Nullable
    static String getSuffix(@NonNull String fileName) {
        int point = fileName.lastIndexOf(".");
        if ((point != -1) && ((point + 1) < fileName.length())) {
            return fileName.substring(point + 1);
        } else {
            return null;
        }
    }

    /**
     * スキャン対象のAudioファイルか判定する.
     *
     * @param file 判定対象のfile
     * @return true(DB登録対象)/false(非DB登録対象)
     */
    static boolean isTargetOfAudioFileScan(@NonNull File file) {
        if (file.isHidden()) {
            return false;
        }

        String suffix = ScanUtility.getSuffix(file.getName());
        if (suffix == null) {
            return false;
        }

        if (!suffix.equalsIgnoreCase("mp3")
            && !suffix.equalsIgnoreCase("wav")
            && !suffix.equalsIgnoreCase("m4a")
            && !suffix.equalsIgnoreCase("aac")
            && !suffix.equalsIgnoreCase("3gp")
            && !suffix.equalsIgnoreCase("ts")
            && !suffix.equalsIgnoreCase("mp4")
            && !suffix.equalsIgnoreCase("flac")
            && !suffix.equalsIgnoreCase("wav")
            && !suffix.equalsIgnoreCase("ogg")) {
            return false;
        }

        return file.getName().length() <= MAX_CHARACTER_OF_FILE;
    }

    /**
     * スキャン対象のPlaylistファイルか判定する.
     *
     * @param file 判定対象のfile
     * @return true(DB登録対象)/false(非DB登録対象)
     */
    static boolean isTargetOfPlaylistScan(@NonNull File file) {
        if (file.isHidden()) {
            return false;
        }

        String suffix = ScanUtility.getSuffix(file.getName());
        if (suffix == null) {
            return false;
        }

        return suffix.equalsIgnoreCase("pls")
            || suffix.equalsIgnoreCase("m3u")
            || suffix.equalsIgnoreCase("m3u8")
            || suffix.equalsIgnoreCase("wpl")
            || suffix.equalsIgnoreCase("rmp");
    }

    /**
     * トラック番号を文字列から数値に変換する.
     *
     * @param trackNumber トラック番号(文字列)
     * @return トラック番号(数値)
     */
    static int convertTrackNumberToInt(@NonNull String trackNumber) {
        if (trackNumber.isEmpty()) {
            // 空文字の場合、Track番号を0とする
            return 0;
        }

        int index = 0;
        char ch = trackNumber.charAt(index++);
        if (ch < '0' || ch > '9') {
            // 先頭文字が数値以外の場合、Track番号を0とする
            return 0;
        }

        int result = ch - '0';
        while (index < trackNumber.length()) {
            ch = trackNumber.charAt(index++);
            if (ch < '0' || ch > '9') {
                // 数値以外の文字に到達した場合、そこまでの変換結果をTrack番号とする
                return result;
            }
            result = result * 10 + (ch - '0');
        }

        return result;
    }

    /**
     * AOSPのスキャン状態を制御するIntentを発行する.
     *
     * @param context   コンテキスト
     * @param extraName スキャン状態を制御する文字列."CancelScan" or "DoScan".
     */
    static void sendMediaScannerScanFileIntent(@NonNull Context context, @NonNull String extraName) {
        MLogger.info(log(LOG_KIND_PDB_MAIN, "[StorageScanner] sendMediaScannerScanFileIntent"));
        Intent intent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        intent.putExtra(extraName, true);

        Uri data = new Uri.Builder().scheme("file").build();
        intent.setData(data);

        context.getApplicationContext().sendBroadcast(intent);
    }

}
