/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.concurrent.atomic.AtomicLong;

/**
 * File操作用のUtilityクラス.
 */
class FileUtility {
    /**
     * 指定ディレクトリを中身ごと再帰的に削除する.
     *
     * @param dir 削除するディレクトリ
     */
    static void deleteRecursively(File dir) {
        //ディレクトリ配下のファイルを削除する
        if (dir.exists()) {
            if (dir.isFile()) {
                if (!dir.delete()) {
                    MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,"[FileUtility][ERROR] "
                            + "deleteRecursively delete failed"));
                }
            } else if (dir.isDirectory()) {
                File[] files = dir.listFiles();

                if (files == null) {
                    return;
                }
                //for文でファイルリスト分ループする
                for (File file : files) {
                    //ファイルの存在確認
                    if (file.exists()) {
                        deleteRecursively(file);
                    }
                }
                if (!dir.delete()) {
                    MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,"[FileUtility][ERROR] "
                            + "deleteRecursively delete failed"));
                }
            }
        } else {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,"[FileUtility][ERROR] "
                    + "deleteRecursively Dir is not exist"));
        }
    }

    /**
     * 指定ディレクトリの容量を計算する.
     *
     * @param directory 対象ディレクトリパス
     * @return 容量[byte]
     */
    static long calculateDirectorySize(Path directory) {
        if (!directory.toFile().exists()) {
            return 0;
        }
        final AtomicLong size = new AtomicLong(0);

        try {
            Files.walkFileTree(directory, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                        throws IOException {
                    size.addAndGet(attrs.size());
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            MLogger.error(MLogger.log(LOG_KIND_PDB_CMG,"[FileUtility][ERROR] "
                    + "calculateDirectorySize").s10(e.getMessage()));
            return 0L;
        }
        return size.longValue();
    }
}
