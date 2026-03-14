package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation.INVALID_DEV_PROPERTY;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class FileUtils {

    private static final Logger mLog =
            new Logger(FileUtils.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    private FileUtils() {}

    static boolean exists(String path) {
        File file = new File(path);
        return file.exists();
    }

    static String readStringValue(String path) {
        String result = "";
        File file = new File(path);
        if (file.exists() && !file.isDirectory()) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                result = br.readLine();
            } catch (FileNotFoundException e) {
                mLog.e("File not found: " + path, e);
            } catch (IOException e) {
                mLog.e("File read IO error for " + path, e);
            }
        }
        return result;
    }

    static int readIntFromFile(String path, int radix) {
        String fileContent = readStringValue(path);
        int result = INVALID_DEV_PROPERTY;
        if (!fileContent.isEmpty()) {
            if (radix == 16) {
                fileContent = fileContent.toLowerCase().replace("0x", "");
            }
            try {
                result = Integer.parseInt(fileContent, radix);
            } catch (NumberFormatException e) {
                mLog.e("NumberFormatException error", e);
            }
        }
        return result;
    }

    static String getCanonicalPath(String path) throws IOException {
        File link = new File(path);
        return link.getCanonicalPath();
    }

    public static List<String> readFile(String path) {
        List<String> result = new ArrayList<>();
        try {
            result = Files.readAllLines(Paths.get(path));
        } catch (FileNotFoundException e) {
            mLog.e("readFile not found error for " + path + ": " + e.getMessage());
        } catch (IOException e) {
            mLog.e("readFile io error for " + path + ": " + e.getMessage());
        }
        return result;
    }
}
