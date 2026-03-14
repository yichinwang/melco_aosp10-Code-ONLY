/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.hardware;

import com.mitsubishielectric.ahu.efw.cms.BaseIntegrationTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

public class NcmDeviceRepr {

    private final Timer mTimer = new Timer();
    private long mDelay;

    public NcmDeviceRepr() {
    }

    public void setDelay(long mDelay) {
        this.mDelay = mDelay;
    }

    public void cancel() throws IOException {
        this.mTimer.cancel();
        String ncmInterfacePath = Objects.requireNonNull(
                BaseIntegrationTest.class.getResource("/")).getPath();
        Files.deleteIfExists(Paths.get(ncmInterfacePath + "dev/usb491x"));
        Files.deleteIfExists(Paths.get(ncmInterfacePath + "dev"));
    }

    public void onCall() {
        mTimer.schedule(new NcmInterfaceTask(), mDelay);
    }

    private class NcmInterfaceTask extends TimerTask {
        @Override
        public void run() {
            createNcmInterface();
            mTimer.cancel();
        }

        private void createNcmInterface() {
            String ncmInterfacePath = Objects.requireNonNull(
                    BaseIntegrationTest.class.getResource("/")).getPath();
            try {
                Files.deleteIfExists(Paths.get(ncmInterfacePath + "usb491x"));
                Files.createFile(Paths.get(ncmInterfacePath + "usb491x"));
            } catch (IOException exception) {
                exception.printStackTrace();
            }
        }
    }
}
