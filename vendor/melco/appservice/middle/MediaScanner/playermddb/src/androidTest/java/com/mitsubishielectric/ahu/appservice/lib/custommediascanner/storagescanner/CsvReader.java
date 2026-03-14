/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.Context;
import android.content.res.AssetManager;
import androidx.annotation.NonNull;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager.FolderFileListItem;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class CsvReader {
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

    public static List<Pair<String, MetaData>> read(@NonNull Context context, @NonNull String fileName) {
        AssetManager assetManager = context.getResources().getAssets();

        try (InputStream inputStream = assetManager.open(fileName);
             InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
             BufferedReader bufferReader = new BufferedReader(inputStreamReader)) {

            List<Pair<String, MetaData>> pairs = new ArrayList<>();
            String line;
            while ((line = bufferReader.readLine()) != null) {
                String[] splitData = line.split("\\|");

                //カンマ区切りで１つづつ配列に入れる
                String[] RowData = splitData[0].split(",");
                StringBuilder stringBuffer = new StringBuilder();
                for (String data : RowData) {
                    stringBuffer.append("/");
                    stringBuffer.append(data);
                }

                String[] data = splitData[1].split(",");
                MetaData metaData = new MetaData.Builder()
                        .trackName(data[1])
                        .trackNumber(data[2])
                        .albumName(data[3])
                        .artistName(data[4])
                        .genreName(data[5])
                        .folderFileListItemId(new FolderFileListItem.Id(1))
                        .albumArtistName(data[6])
//                        .composerName(data[7])
//                        .year(Long.parseLong(data[8]))
//                        .mimeType("")
                        .coverArtName(data[9])
                        .build();
                pairs.add(new Pair<>(stringBuffer.toString(), metaData));
            }
            return pairs;
        } catch (IOException e) {
            return null;
        }
    }
}