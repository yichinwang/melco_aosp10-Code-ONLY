/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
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
     * Use with {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.cpucomservice.CpuComService CpuComService}
     *
     * @see com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager
     */
    public static final String CPU_COM_SERVICE = "com.mitsubishielectric.ahu.efw.cpucomservice.CpuComService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService DdControlService}
     *
     * @see com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlManager
     */
    public static final String DRIVER_DISTRACTION_CONTROL_SERVICE =
                               "com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService";
    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.logdogservice.LogdogService LogdogService}
     *
     * @see com.mitsubishielectric.ahu.efw.logdogviewservice.LogdogSrvManager
     */
    public static final String LOGDOG_SERVICE = FW_SERVICE_PREFIX + ".logdogservice.LogdogService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.logdogservice.LogdogDiagService LogdogDiagService}
     *
     * @see com.mitsubishielectric.ahu.efw.logdogviewservice.LogdogDiageManager
     */
    public static final String LOGDOG_DIAG_SERVICE = FW_SERVICE_PREFIX + ".logdogservice.LogdogDiagService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.logdogservice.LogdogLogRequestService LogdogLogRequestService}
     *
     * @see com.mitsubishielectric.ahu.efw.logdogviewservice.LogdogLogRequestManager
     */
    public static final String LOGDOG_LOG_REQUEST_SERVICE = FW_SERVICE_PREFIX + ".logdogservice.LogdogLogRequestService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.logdogservice.LogdogFileCollectionService LogdogFileCollectionService}
     *
     * @see com.mitsubishielectric.ahu.efw.logdogviewservice.LogdogFileCollectionManager
     */
    public static final String LOGDOG_FILE_COLLECTION_SERVICE = FW_SERVICE_PREFIX + ".logdogservice.LogdogFileCollectionService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.popupservice.PopupService PopupService}
     *
     * @see com.mitsubishielectric.ahu.efw.popupservice.PopupSrvManager
     */
    public static final String POPUP_SERVICE = "com.mitsubishielectric.ahu.efw.popupservice.PopupService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.common.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService AudioModeService}
     *
     * @see com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeManager
     */
    public static final String AUDIO_MODE_MANAGER = "com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeManager";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.common.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService AudioModeService}
     *
     * @see com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService
     */
    public static final String AUDIO_MODE_SERVICE = "com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.common.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.audiomanagement.AudioMicService AudioMicService}
     *
     * @see com.mitsubishielectric.ahu.efw.audiomanagement.AudioMicService
     */
    public static final String AUDIO_MIC_SERVICE = "com.mitsubishielectric.ahu.efw.audiomanagement.AudioMicService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.common.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.audiomanagement.AudioSignalProcessingService}
     *
     * @see com.mitsubishielectric.ahu.efw.audiomanagement.AudioSignalProcessingServiceImpl
     */
    public static final String AUDIO_SIGNAL_PROCESSING_SERVICE = "com.mitsubishielectric.ahu.efw.audiomanagement.AudioSignalProcessingServiceImpl";

    /**
     * A permission that a receiver must hold in order to be able to receive specific Melco intents
     */
    public static final String ACCESS_MELCO_SERVICES = "com.mitsubishielectric.ahu.efw.common.permission.ACCESS_MELCO_EFW";

    /**
     * A reboot action intent for Extended Service Manager. Should be used for
     * registration broadcast receiver of Extended Service Manager reboot event
     */
    public static final String ESM_REBOOT_ACTION_INTENT =
                               "com.mitsubishielectric.ahu.efw.extendedservicemanager.action.ESM_REBOOT";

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
     * Use this package for binding to {@link FeatureSetService}
     *
     * @see om.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService
     */
    public static final String FEATURE_SET_SERVICE_PACKAGE = "com.mitsubishielectric.ahu.appservice.featuresetservice";

    /**
     * Use this classname for binding to {@link FeatureSetService}
     *
     * @see om.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService
     */
    public static final String FEATURE_SET_SERVICE_CLASS_NAME = "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyService ExternalInputKeyService}
     *
     * @see com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager
     */
    public static final String EXTERNAL_INPUT_KEY_SERVICE = "com.mitsubishielectric.ahu.efw.externalinputkeyservice.ExternalInputKeyService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.vehicleconfigservice.VehicleConfigServiceReader VehicleConfigServiceReader}
     *
     * @see com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager
     */
    public static final String VEHICLE_CONFIG_READER_SERVICE = "com.mitsubishielectric.ahu.efw.vehicleconfigservice.VehicleConfigServiceReader";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.vehicleconfigservice.VehicleConfigServiceWriter VehicleConfigServiceWriter}
     *
     * @see com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager
     */
    public static final String VEHICLE_CONFIG_WRITER_SERVICE = "com.mitsubishielectric.ahu.efw.vehicleconfigservice.VehicleConfigServiceWriter";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.cms.IConnectionManagementService IConnectionManagementService}  implementation
     *
     * @see com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceManager
     */
    public static final String CMS_SERVICE = "com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService";

   /**
     * A restart action intent for Connection Management Service. Should be used for
     * registration broadcast receiver of Connection Management Service restart event
     */
    public static final String CMS_RESTART_ACTION_INTENT =
            "com.mitsubishielectric.ahu.efw.cms.ConnectionManagementServiceRestart";

    /**
     * An action intent for Connection Management Service regarding MTP events. Should be used for
     * a broadcast receiver registration for MTP attach event
     */
    public static final String CMS_START_MTP_ACTION_INTENT = "com.mitsubishielectric.ahu.efw.cms.StartMTP";

    /**
     * An action intent for Connection Management Service regarding MTP events. Should be used for
     * a broadcast receiver registration for MTP detach event
     */
    public static final String CMS_STOP_MTP_ACTION_INTENT = "com.mitsubishielectric.ahu.efw.cms.StopMTP";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.extendedservicemanager.getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService IDeviceManagerService} implementation
     *
     * @see com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService
     */
    public static final String DMS_SERVICE = "com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerService IVehiclePowerService}
     *
     * @see com.mitsubishielectric.ahu.efw.vehiclepwrmgr.VehiclePowerServiceManager
     */
    public static final String VEHICLE_POWER_SERVICE = "com.mitsubishielectric.ahu.efw.vehiclepwrmgr.VehiclePowerService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.ts.smartprojection.projectionservice.LinkService LinkService} implementation
     *
     * @see com.ts.smartprojection.projectionservice.LinkService
     */
    public static final String SMART_PROJECTION_SERVICE = "SmartProjectionService";

    /**
     * Use this package to bind to service:
     * {@link com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService InfotainmentStateService}
     *
     * @see com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService
     */
    public static final String ISM_PACKAGE = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Use this constant to bind to service:
     * {@link com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService InfotainmentStateService}
     *
     * @see com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService
     */
    public static final String ISM_SERVICE = ISM_PACKAGE + ".InfotainmentStateService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.firewallmgr.FirewallService FirewallService} implementation
     *
     * @see com.mitsubishielectric.ahu.efw.firewallmgr.FirewallService
     */
    public static final String FIREWALL_SERVICE = "com.mitsubishielectric.ahu.efw.firewallmgr.FirewallService";

     /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallDiagService KeyInstallDiagService} implementation
     *
     * @see com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallDiagService
     */
    public static final String KEYINSTALLDIAG_SERVICE = "com.mitsubishielectric.ahu.efw.keyinstall.KeyInstallDiagService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.keyinstall.KeyMasterWrapperService KeyMasterWrapperService} implementation
     *
     * @see com.mitsubishielectric.ahu.efw.keyinstall.KeyMasterWrapperService
     */
    public static final String KEYMASTERWRAPPER_SERVICE = "com.mitsubishielectric.ahu.efw.keyinstall.KeyMasterWrapperService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.keyinstall.CertProviderService CertProviderService} implementation
     *
     * @see com.mitsubishielectric.ahu.efw.keyinstall.CertProviderService
     */
    public static final String CERTPROVIDER_SERVICE = "com.mitsubishielectric.ahu.efw.keyinstall.CertProviderService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.sam.SamService SamService} implementation
     *
     * @see com.mitsubishielectric.ahu.efw.sam.SamService
     */
    public static final String SAM_SERVICE = "com.mitsubishielectric.ahu.efw.sam.SamService";

    /**
     * Use this package to bind to the service:
     * {@link com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService ExtNetworkService}
     *
     * @see com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService
     */
    public static final String EXTNETWORK_PACKAGE = "com.mitsubishielectric.ahu.efw.extnetservice";

    /**
    * Use with {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService ExtNetworkService} implementation
     *
     * @see com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService
     */
    public static final String EXTNETWORK_SERVICE = EXTNETWORK_PACKAGE + ".ExtNetworkService";

    /**
     * Start action intent of the ExtNetworkService. Should be used by ENS plugins for
     * registering the broadcast receiver of ExtNetworkService start event
     */
    public static final String ENS_START_ACTION_INTENT =
            EXTNETWORK_PACKAGE + ".svcStart";

    /**
     * Restart action intent of the ExtNetworkService. Should be used by ENS plugins for
     * registering the broadcast receiver of ExtNetworkService restart event
     */
    public static final String ENS_RESTART_ACTION_INTENT =
            EXTNETWORK_PACKAGE + ".svcRestart";

    /**
     * Resume action intent of the ExtNetworkService. Should be used by ENS plugins for
     * registering the broadcast receiver of ExtNetworkService resume event
     */
    public static final String ENS_RESUME_ACTION_INTENT =
            EXTNETWORK_PACKAGE + ".svcResume";

    /**
     * Stop action intent of the ExtNetworkService. Should be used by ENS plugins for
     * registering the broadcast receiver of ExtNetworkService stop event
     */
    public static final String ENS_STOP_ACTION_INTENT =
            EXTNETWORK_PACKAGE + ".svcStop";

    /**
     * Action for {@link com.mitsubishielectric.ahu.efw.vehiclepwrmgr.VehiclePowerService}
     * about boot complete
     */
    public static final String MELCO_BOOT_COMPLETE = "com.mitsubishielectric.ahu.efw" +
            ".vehiclepwrmgr.action.SHOW_HMI";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.lastscreenservice.lastscreenserverservice.LastScreenServerService LastScreenServerService}
     *
     * @see com.mitsubishielectric.ahu.efw.lastscreenservice.lastscreenserverservice.LastScreenServerService
     */
    public static final String LAST_SCREEN_SERVER_SERVICE = "com.mitsubishielectric.ahu.efw.lastscreenservice.lastscreenserverservice.LastScreenServerService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.viomanagement.VioService VioService}
     *
     * @see com.mitsubishielectric.ahu.efw.viomanagement.VioService
     */
    public static final String VIO_SERVICE = "com.mitsubishielectric.ahu.efw.viomanagement.VioService";

    /**
     * Use this className to bind to service:
     * {@link com.mitsubishielectric.ahu.efw.usbcomplianceservice.UsbComplianceService UsbComplianceService}
     *
     * @see com.mitsubishielectric.ahu.efw.usbcomplianceservice.UsbComplianceService
     */
    public static final String USB_COMPLIANCE_SERVICE = FW_SERVICE_PREFIX + ".usbcomplianceservice.UsbComplianceService";

    /**
     * Use this package to bind to the service:
     * {@link com.mitsubishielectric.ahu.efw.ecucertservice ECUCertService}
     *
     * @see com.mitsubishielectric.ahu.efw.ecucertservice.ECUCertService
     */
    public static final String ECUCERT_PACKAGE = "com.mitsubishielectric.ahu.efw.ecucertservice";

    /**
    * Use with {@link com.mitsubishielectric.ahu.efw.ecucertservice.ECUCertAliasServiceManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.ecucertservice.ECUCertService ECUCertService} implementation
     *
     * @see com.mitsubishielectric.ahu.efw.ecucertservice.ECUCertService
     */
    public static final String ECUCERT_SERVICE = ECUCERT_PACKAGE + ".ECUCertService";

    /**
     * Use this package to bind to service:
     * {@link com.mitsubishielectric.ahu.appservice.tbm.TbmService TbmService}
     *
     * @see com.mitsubishielectric.ahu.appservice.tbm.TbmService
     */
    public static final String TBM_PACKAGE = "com.mitsubishielectric.ahu.appservice.tbm";

    /**
     * Use this className to bind to service:
     * {@link com.mitsubishielectric.ahu.appservice.tbm.TbmService TbmService}
     *
     * @see com.mitsubishielectric.ahu.appservice.tbm.TbmService
     */
    public static final String TBM_SERVICE = TBM_PACKAGE + ".TbmService";

    /**
     * Use this package to bind to service:
     * {@link com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager EngModeServiceManager}
     *
     * @see com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager
     */
    public static final String WIFI_PACKAGE = "com.mitsubishielectric.ahu.appservice.ota.rb";

     /**
     * Use this className to bind to service:
     * {@link com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager EngModeServiceManager}
     *
     * @see com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeServiceManager
     */
    public static final String FOTA_ENG_MODE_SERVICE = WIFI_PACKAGE + ".engmode.EngModeServiceManager";
}
