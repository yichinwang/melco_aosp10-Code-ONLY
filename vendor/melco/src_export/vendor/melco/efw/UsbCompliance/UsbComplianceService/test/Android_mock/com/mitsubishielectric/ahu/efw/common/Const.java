/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.common;

public final class Const {
    /**
     * Only FW service names starting with this prefix
     * can be passed to the {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#addService(String, IBinder) addService}
     *
     * @see com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager
     * @see com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService
     */
    public static final String FW_SERVICE_PREFIX = "com.mitsubishielectric.ahu.efw";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.popupservice.PopupService PopupService}
     *
     * @see com.mitsubishielectric.ahu.efw.popupservice.PopupSrvManager
     */
    public static final String POPUP_SERVICE = "com.mitsubishielectric.ahu.efw.popupservice.PopupService";

    /**
     * A permission that a receiver must hold in order to be able to receive specific Melco intents
     */
    public static final String ACCESS_MELCO_SERVICES = "com.mitsubishielectric.ahu.efw.common.permission.ACCESS_MELCO_EFW";

    /**
     * A reboot action intent for Extended Service Manager. Should be used for
     * registration broadcast receiver of Extended Service Manager reboot event
     */
    public static final String ESM_REBOOT_ACTION_INTENT =
                               "com.mitsubishielectric.ahu.efw.ExtSrvMngService.ExtSrvMngServiceReboot";

    /**
     * An action intent for Extended Service Manager. Should be used for
     * notify F/W service about re-registered service
     */
    public static final String ESM_FW_SERVICE_REBOOT_ACTION_INTENT =
                               "com.mitsubishielectric.ahu.efw.extendedservicemanager.action.EFW_REBOOT";

    /**
     * Use this package for binding to {@link ESM_SERVICE}
     *
     * @see com.mitsubishielectric.ahu.efw.extendedservicesmanager.ExtSrvManager
     */
    public static final String ESM_PACKAGE = "com.mitsubishielectric.ahu.efw.extendedservicemanager";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#setBinder(IBinder) setBinder} to retrieve a
     * IBinder object of the Extended Service Manager from incoming intent
     *
     * @see com.mitsubishielectric.ahu.efw.extendedservicesmanager.ExtSrvManager
     */
    public static final String ESM_SERVICE = ESM_PACKAGE + ".ExtSrvMngService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerService IVehiclePowerService}
     *
     * @see com.mitsubishielectric.ahu.efw.vehiclepwrmgr.VehiclePowerServiceManager
     */
    public static final String VEHICLE_POWER_SERVICE = "com.mitsubishielectric.ahu.efw.vehiclepwrmgr.VehiclePowerService";

    /**
     * Use this className to bind to service:
     * {@link com.mitsubishielectric.ahu.efw.usbcomplianceservice.UsbComplianceService UsbComplianceService}
     *
     * @see com.mitsubishielectric.ahu.efw.usbcomplianceservice.UsbComplianceService
     */
    public static final String USB_COMPLIANCE_SERVICE = FW_SERVICE_PREFIX + ".usbcomplianceservice.UsbComplianceService";
}
