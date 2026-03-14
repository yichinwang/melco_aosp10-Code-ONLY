/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.os;

import java.io.FileOutputStream;

/**
 * Mock of FileUtils class from android.os SDK
 */
public class FileUtils {
    public static boolean sync(FileOutputStream stream) {
        return true;
    }
}
