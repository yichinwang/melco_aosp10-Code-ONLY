/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.ECU_ONLINE_SERVICE_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.READ_EXCEPTION;
import static com.mitsubishielectric.ahu.efw.ecuonlineservice.ECUOnlineServiceLogMsg.WRITE_EXCEPTION;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

final class FileOperationWrapper implements IFileOperationWrapper {

    private String mFileName;

    FileOperationWrapper(String fileFolder) {
        mFileName = fileFolder;
    }

    @Override
    public boolean exists() {
        return Files.exists(Paths.get(mFileName));
    }

    @Override
    public String readData() {
        String retVal = null;
        try (FileInputStream inputStream = new FileInputStream(Paths.get(mFileName).toFile()); ) {
            byte[] buffer = new byte[1024];
            int readBytes = inputStream.read(buffer);
            retVal = new String(buffer, 0, readBytes);
        } catch (IOException e) {
            MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, READ_EXCEPTION, e.toString());
        }
        return retVal;
    }

    @Override
    public int readInt() {
        int retVal = 0;
        try (DataInputStream dataInputStream =
                new DataInputStream(new FileInputStream(mFileName))) {
            retVal = dataInputStream.readInt();
        } catch (IOException e) {
            MLog.i(ECU_ONLINE_SERVICE_FUNCTION_ID, READ_EXCEPTION, e.toString());
        }
        return retVal;
    }

    @Override
    public boolean writeInt(int value) {
        boolean retVal = false;
        try (DataOutputStream dataOutputStream =
                new DataOutputStream(new FileOutputStream(mFileName))) {
            dataOutputStream.writeInt(value);
            dataOutputStream.flush();
            retVal = true;
        } catch (IOException e) {
            MLog.w(ECU_ONLINE_SERVICE_FUNCTION_ID, WRITE_EXCEPTION, e.toString());
        }
        return retVal;
    }
}
