package com.mitsubishielectric.ahu.hmi.common.bind;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public final class HMI {

    private HMI() {
    }

    public interface Message {
        int REGISTER_CLIENT = 101;
        int UNREGISTER_CLIENT = 102;

        int TOP_TASK_CHANGED = 401;
        int APP_ICON_CHANGED = 501;

        int OVERLAY_PLUG_IN = 402;
        int OVERLAY_CHANGED = 403;

        int NOTIFICATIONS = 703;
    }

    public interface Data {
        String EXTRA_RUNNING_TASK_INFO = "running_task_info";
        String EXTRA_APPLICATION_PACKAGE_NAME = "application_package_name";
        String EXTRA_APPLICATION_ICON_NAME = "application_icon_name";
        String EXTRA_APPLICATION_ICON_SOURCE = "application_icon_source";
        String EXTRA_OVERLAY_PACKAGE_NAME = "com.mitsubishielectric.ahu.overlay.extra.PACKAGE";
        String EXTRA_OVERLAYS_PACKAGE_NAME = "com.mitsubishielectric.ahu.overlay.extra.PACKAGES";
        String EXTRA_OVERLAY_ENABLE = "com.mitsubishielectric.ahu.overlay.extra.ENABLE";
        String EXTRA_NOTIFICATION_QUANTITY = "com.mitsubishielectric.ahu.notification.QUANTITY";
    }

}