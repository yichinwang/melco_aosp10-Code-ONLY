/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.common;

public final class Const {
    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.cpucomservice.CpuComService}
     *
     * @see com.mitsubishielectric.ahu.fw.cpucomservice.CpuComManager
     */
    public static final String CPU_COM_SERVICE = "com.mitsubishielectric.ahu.fw.cpucomservice.CpuComService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.ddcontrol.DdControlService}
     *
     * @see com.mitsubishielectric.ahu.fw.ddcontrol.DdControlManager
     */
    public static final String DRIVER_DISTRACTION_CONTROL_SERVICE =
            "com.mitsubishielectric.ahu.fw.ddcontrol";
    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.logdogservice.LogdogService}
     *
     * @see com.mitsubishielectric.ahu.fw.logdogviewservice.LogdogSrvManager
     */
    public static final String LOGDOG_SERVICE = "com.mitsubishielectric.ahu.fw.logdogservice";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.popupservice.PopupService}
     *
     * @see com.mitsubishielectric.ahu.fw.popupservice.PopupSrvManager
     */
    public static final String POPUP_SERVICE = "com.mitsubishielectric.ahu.fw.popupservice";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.common.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.audiomanagement.AudioModeService}
     *
     * @see com.mitsubishielectric.ahu.fw.audiomanagement.AudioModeManager
     */
    public static final String AUDIO_MODE_MANAGER = "com.mitsubishielectric.ahu.fw.audiomanagement.AudioModeManager";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.common.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.audiomanagement.AudioMicService}
     *
     * @see com.mitsubishielectric.ahu.fw.audiomanagement.AudioMicManager
     */
    public static final String AUDIO_MIC_MANAGER = "com.mitsubishielectric.ahu.fw.audiomanagement.AudioMicManager";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.common.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.audiomanagement.AudioSignalProcessingServiceImpl}
     *
     * @see com.mitsubishielectric.ahu.fw.audiomanagement.AudioSignalProcessingService
     */
    public static final String AUDIO_SIGNAL_PROCESSING_SERVICE = "com.mitsubishielectric.ahu.fw.audiomanagement.AudioSignalProcessingService";

    /**
     * A permission that a receiver must hold in order to be able to receive specific Melco intents
     */
    public static final String ACCESS_MELCO_SERVICES = "com.mitsubishielectric.ahu.fw.ACCESS_MELCO_SERVICES";

    /**
     * A reboot action intent for Extended Service Manager. Should be used for
     * registration broadcast receiver of Extended Service Manager reboot event
     */
    public static final String ESM_REBOOT_ACTION_INTENT =
            "com.mitsubishielectric.ahu.fw.ExtSrvMngService.ExtSrvMngServiceReboot";

    /**
     * Use this package for binding to {@link ESM_SERVICE}
     *
     * @see com.mitsubishielectric.ahu.fw.extendedservicesmanager.ExtSrvManager
     */
    public static final String ESM_PACKAGE = "com.mitsubishielectric.ahu.fw.extendedservicemanager";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.setBinder} to retrieve a
     * IBinder object of the Extended Service Manager from incoming intent
     *
     * @see com.mitsubishielectric.ahu.fw.extendedservicesmanager.ExtSrvManager
     */
    public static final String ESM_SERVICE = ESM_PACKAGE + ".ExtSrvMngService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.externalinputkeyservice.ExternalInputKeyService}
     *
     * @see com.mitsubishielectric.ahu.fw.externalinputkeyservice.ExternalInputKeyManager
     */
    public static final String EXTERNAL_INPUT_KEY_SERVICE = "com.mitsubishielectric.ahu.fw.externalinputkeyservice.ExternalInputKeyService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.vehicleconfigservice.VehicleConfigServiceReader}
     *
     * @see com.mitsubishielectric.ahu.fw.vehicleconfigservice.VehicleConfigManager
     */
    public static final String VEHICLE_CONFIG_READER_SERVICE = "com.mitsubishielectric.ahu.fw.vehicleconfigservice.VehicleConfigServiceReader";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.vehicleconfigservice.VehicleConfigServiceWriter}
     *
     * @see com.mitsubishielectric.ahu.fw.vehicleconfigservice.VehicleConfigManager
     */
    public static final String VEHICLE_CONFIG_WRITER_SERVICE = "com.mitsubishielectric.ahu.fw.vehicleconfigservice.VehicleConfigServiceWriter";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.fw.cms.IConnectionManagementService implementation
     *
     * @see com.mitsubishielectric.ahu.fw.cms.ConnectionManagementServiceManager
     */
    public static final String CMS_SERVICE = "com.mitsubishielectric.ahu.fw.cms.ConnectionManagementService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.devicemanagerservice.devicemanagerserviceinterface.IDeviceService implementation
     *
     * @see com.mitsubishielectric.ahu.devicemanagerservice.DeviceService
     */
    public static final String DMS_SERVICE = "com.mitsubishielectric.ahu.devicemanagerservice.DeviceManagerService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.fw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link  implementation
     *
     * @see com.ts.smartprojection.projectionservice.LinkService
     */
    public static final String SMART_PROJECTION_SERVICE = "com.ts.smartprojection.projectionservice.LinkService";
    public static final String FW_SERVICE_PREFIX = "com.mitsubishielectric.ahu.fw";
}
