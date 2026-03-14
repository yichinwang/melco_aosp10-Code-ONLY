/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.content.res.AssetManager;
import androidx.annotation.NonNull;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class MediaCsvReader {
    private static final String TAG = MediaCsvReader.class.getSimpleName();
    public static List<String> reader(@NonNull Context context, @NonNull String fileName) {
        AssetManager assetManager = context.getResources().getAssets();

        try (InputStream inputStream = assetManager.open(fileName);
             InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
             BufferedReader bufferReader = new BufferedReader(inputStreamReader)) {

            List<String> filePaths = new ArrayList<>();
            String line;
            while ((line = bufferReader.readLine()) != null) {

                //カンマ区切りで１つづつ配列に入れる
                String[] RowData = line.split(",");
                StringBuffer stringBuffer = new StringBuffer();
                for (String data : RowData) {
                    stringBuffer.append("/");
                    stringBuffer.append(data);
                }

                filePaths.add(stringBuffer.toString());
            }
            return filePaths;
        } catch (IOException e) {
            return null;
        }
    }

    public static void read(@NonNull Context context,
                     @NonNull String fileName,
                     @NonNull List<Pair<Path, MetaData>> mediaFilePathsWithMetaData,
                     @NonNull List<Pair<Path, List<Path>>> playlistFilePathsWithContentPaths,
                     @NonNull List<Path> folderPaths,
                     @NonNull List<Path> otherFilePaths) {
        AssetManager assetManager = context.getResources().getAssets();

        try (InputStream inputStream = assetManager.open(fileName);
             InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
             BufferedReader bufferReader = new BufferedReader(inputStreamReader)) {

            String line;
            while ((line = bufferReader.readLine()) != null) {
                String[] splitData = line.split("\\|");

                //カンマ区切りで１つづつ配列に入れる
                String[] RowData = splitData[0].split(",");
                StringBuilder stringBuffer = new StringBuilder();
                String delim = "";
                for (String data : RowData) {
                    if (!data.equals("")) {
                        stringBuffer.append(delim).append(data);
                        delim = "/";
                    }
                }

                // 作成するFolder/Fileパスを生成
                Path filePath = Paths.get(stringBuffer.toString());

                String suffix = ScanUtility.getSuffix(filePath.toString());
                // 拡張子の有無でFolder or Fileを判定する
                if (null == suffix) {
                    // Folderリストにパス追加
                    folderPaths.add(filePath);
                } else {
                    File file = Paths.get(stringBuffer.toString()).toFile();

                    // 楽曲ファイル判定
                    if (ScanUtility.isTargetOfAudioFileScan(file)) {
                        String[] data = splitData[1].split(",");
                        MetaData metaData = new MetaData.Builder()
                                .trackName(data[1])
                                .trackNumber(data[2])
                                .albumName(data[3])
                                .artistName(data[4])
                                .genreName(data[5])
                                .folderFileListItemId(new FolderFileListItem.Id(1))
                                .albumArtistName(data[6])
//                                .composerName(data[7])
//                                .year(Long.parseLong(data[8]))
//                                .mimeType("")
                                .coverArtName(data[9])
                                .build();
                        mediaFilePathsWithMetaData.add(new Pair<>(filePath, metaData));
                        continue;
                    }

                    // Playlistファイル判定
                    if (ScanUtility.isTargetOfPlaylistScan(file)) {
                        String[] data = splitData[1].split(",");
                        if (TextUtils.isDigitsOnly(data[1])) {

                            List<Path> contentPaths = new ArrayList<>();
                            int contentNum = Integer.parseInt(data[1]);
                            for (int i = 0; i < contentNum; i++) {
                                String contentLine = bufferReader.readLine();
                                String[] contentData = contentLine.split(",");
                                Path contentPath = Paths.get(contentData[0]);
                                contentPaths.add(contentPath);
                            }

                            Pair<Path, List<Path>> playlistPathWithContentPaths = new Pair<>(filePath, contentPaths);
                            playlistFilePathsWithContentPaths.add(playlistPathWithContentPaths);
                        }
                        continue;
                    }

                    // その他ファイル
                    otherFilePaths.add(filePath);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, e.getMessage());
        }
    }
}