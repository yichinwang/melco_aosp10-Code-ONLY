package com.mitsubishielectric.ahu.appservice.smartprojection.common;

public class DeviceMirrorConst {

    /** HU reqeust start connect wireless AA */
    public static final int HU_REQUEST_CONNECT_WIRELESSAA = 0;

    /** MD reqeust start connect wireless AA. */
    public static final int MD_REQUEST_CONNECT_WIRELESSAA = 1;

    public enum DeviceMirrorStatus {
        LINK_STATUS_INIT,
        LINK_STATUS_AVAILABLE,
        LINK_STATUS_ACTIVATING,
        LINK_STATUS_ACTIVATED,
        LINK_STATUS_DEACTIVATING,
        LINK_STATUS_DEACTIVATED,
        LINK_STATUS_CONNECT_FAILED,
        LINK_STATUS_SHOW_VIDEO,
        LINK_STATUS_AAP_FRX,
        LINK_STATUS_AAP_USERSWITCH,
        LINK_STATUS_CONNECT_ERROR;

        DeviceMirrorStatus() {}
    }

    public enum DeviceMirrorMode {
        DEVICE_MIRROR_MODE_NULL(0),
        DEVICE_MIRROR_MODE_IPOD(1),
        DEVICE_MIRROR_MODE_CARPLAY(2),
        DEVICE_MIRROR_MODE_ANDROIDAUTO(4),
        DEVICE_MIRROR_MODE_CARLIFE(8);

        private int mVal = -1;

        DeviceMirrorMode(int val) {
            this.mVal = val;
        }

        public int toNumber() {
            return this.mVal;
        }
    }

    public enum DeviceMirrorType {
        DEVICE_MIRROR_TYPE_NULL,
        DEVICE_MIRROR_TYPE_WIRE,
        DEVICE_MIRROR_TYPE_WIRELESS;

        DeviceMirrorType() {}
    }

    public enum ConnMode {
        MODE_DEFAULT_CONN,
        MODE_AUTO_CONN;

        ConnMode() {}
    }

    /** link device event. */
    public enum LinkDeviceEvent {
        /** device available. */
        PROJECTION_EVENT_DEVICE_AVAILABLE,

        /** device lost. */
        PROJECTION_EVENT_DEVICE_LOST,
    }
}
