/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.storagescanner;

import android.content.res.AssetManager;
import android.media.MediaMetadataRetriever;
import androidx.test.InstrumentationRegistry;

import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

public class TestFileManager {


    private static ArrayList<String >  mUpdateFileList = new ArrayList<>();
    private static long mUpdateTime = 0;


    static public void loadTestFile(String assetPath, String to) {
        try {
            deleteFolder(Paths.get(to));
            copyFolder(assetPath, to);
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalArgumentException();
        }
    }

    static public void deleteFolder(Path path) throws Exception {
        if (!Files.exists(path)) {
            return;
        }
        if (Files.isDirectory(path)) {
            String[] children = path.toFile().list();
            for (String child : children) {
                deleteFolder(Paths.get(path.toString(), child));
            }
        }
        Files.delete(path);
    }

    static private boolean isAssetDirectory(String path) throws Exception {
        // open成功したらファイル、失敗したらディレクトリ
        AssetManager assetManager = InstrumentationRegistry.getContext().getAssets();
        if (assetManager.list(path).length > 0) {
            return true;
        }
        try {
            InputStream stream = assetManager.open(path);
            return (stream == null);
        } catch (IOException e) {
            return true;
        }
    }

    static private void copyFolder(String assetPath, String to) throws Exception {
        AssetManager assetManager = InstrumentationRegistry.getContext().getAssets();
        String[] children = assetManager.list(assetPath);
        for (String child : children) {
            if (isAssetDirectory(assetPath + "/" + child)) {
                copyFolder(assetPath + "/" + child, to + "/" + child);
            } else {
                copyFile(assetPath + "/" + child, to + "/" + child);
            }
        }
    }

    static private void copyFile(String from, String to) throws Exception {
        Path path = Paths.get(to);
        if (!Files.exists(path.getParent())) {
            Files.createDirectories(path.getParent());
        }

        AssetManager assetManager = InstrumentationRegistry.getContext().getAssets();
        BufferedInputStream input = new BufferedInputStream(assetManager.open(from));
        Files.copy(input, Paths.get(to));

        //更新日時設定
        File toFile = new File(to);
        toFile.setLastModified(getLastModified(to));
    }


    public static void setUpdateFileList( ArrayList<String > strLists ) {
        mUpdateFileList.clear();
        mUpdateFileList.addAll(strLists);
    }
    public static void setUpdateTime( long time ) {
        mUpdateTime = time;
    }

    public static void clearUpdateFileList() {
        mUpdateFileList.clear();
    }

    private static long getLastModified(String filePath) {
        long ret = 0;
        File file = new File(filePath);
        String fileName = file.getName();

        if(mUpdateFileList.contains(fileName)) {
            if(0==mUpdateTime) {
                ret = System.currentTimeMillis();
            } else {
                ret = mUpdateTime;
            }
        }
        return ret;

    }

}
