package com.mitsubishielectric.ahu.efw.cms.representation.hardware;

import static com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubType.MICRON;

import static java.util.Collections.singleton;

import com.mitsubishielectric.ahu.efw.cms.BaseIntegrationTest;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

public class PortStateRepr {
    private final Timer mTimer = new Timer();
    private long mDelay;

    public PortStateRepr() {
    }

    public void setDelay(long mDelay) {
        this.mDelay = mDelay;
    }

    public void cancel() throws IOException {
        this.mTimer.cancel();
        String stateInterfacePath = Objects.requireNonNull(
                BaseIntegrationTest.class.getResource("/")).getPath();
        Files.deleteIfExists(Paths.get(stateInterfacePath + "state"));
    }

    public void onCall(UsbDeviceProto proto) {
        if (!MICRON.equals(MediaHubType.getHubType(proto.getIdVendor()))) {
            mTimer.schedule(new PortStateRepr.TmpInterfaceTask(), mDelay);
        }
    }

    private class TmpInterfaceTask extends TimerTask {
        @Override
        public void run() {
            createStateInterface();
            mTimer.cancel();
        }

        private void createStateInterface() {
            System.out.println("Create state interface");
            String stateInterfacePath = Objects.requireNonNull(
                    BaseIntegrationTest.class.getResource("/")).getPath();
            try {
                Files.deleteIfExists(Paths.get(stateInterfacePath + "state"));
                Files.createFile(Paths.get(stateInterfacePath + "state"));
                Files.write(Paths.get(stateInterfacePath + "state"), singleton("CONFIGURED"));
            } catch (IOException exception) {
                exception.printStackTrace();
            }
        }
    }
}
