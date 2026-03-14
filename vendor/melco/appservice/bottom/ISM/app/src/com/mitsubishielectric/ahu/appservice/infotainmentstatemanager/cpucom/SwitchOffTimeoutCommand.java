package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffTimeout;

/** This is a concrete class to create switch off timeout changed CpuCommand */
public class SwitchOffTimeoutCommand extends MainStatusNotificationCommand {
    private static final short SEC00 = 0;
    private static final short SEC1200 = 1200;
    private static final short SEC3600 = 3600;
    private static final short SEC10800 = 10800;
    private static final byte TYPE = 4;
    private static final byte COMMAND_SIZE_BYTE = 3;
    private static int MAX_TIMEOUT_VALUE = 65534;

    public SwitchOffTimeoutCommand(ESwitchOffTimeout swithOffTimeout) {
        data = new byte[COMMAND_SIZE_BYTE];
        data[0] = TYPE;
        switch (swithOffTimeout) {
            case MIN00:
                data[1] = 0;
                data[2] = SEC00;
                break;
            case MIN20:
                data[1] = (byte) (SEC1200 >> 8);
                data[2] = (byte) SEC1200;
                break;
            case MIN60:
                data[1] = (byte) (SEC3600 >> 8);
                data[2] = (byte) SEC3600;
                break;
            case MIN180:
                data[1] = (byte) (SEC10800 >> 8);
                data[2] = (byte) SEC10800;
                break;
            default:
                throw new IllegalArgumentException(
                        "Illegal switch off timeout: " + swithOffTimeout);
        }
    }

    public SwitchOffTimeoutCommand(int switchOffTimeout) {
        if (checkTimeoutValue(switchOffTimeout)) {
            data = new byte[COMMAND_SIZE_BYTE];
            data[0] = TYPE;
            data[1] = (byte) (switchOffTimeout >> 8);
            data[2] = (byte) (switchOffTimeout);
        } else {
            throw new IllegalArgumentException(
                    "Timeout value is out of range [0-65534]: " + switchOffTimeout);
        }
    }

    private boolean checkTimeoutValue(int timeout) {
        return (0 <= timeout) && (timeout <= MAX_TIMEOUT_VALUE);
    }
}
