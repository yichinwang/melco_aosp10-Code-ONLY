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
     * @see com.mitsubishielectric.ahu.efw.cpucomservice.CpuComManager
     */
    public static final String CPU_COM_SERVICE = "com.mitsubishielectric.ahu.efw.cpucomservice.CpuComService";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService DdControlService}
     *
     * @see com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlManager
     */
    public static final String DRIVER_DISTRACTION_CONTROL_SERVICE =
            "com.mitsubishielectric.ahu.efw.ddcontrol";
    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.logdogservice.LogdogService LogdogService}
     *
     * @see com.mitsubishielectric.ahu.efw.logdogviewservice.LogdogSrvManager
     */
    public static final String LOGDOG_SERVICE = "com.mitsubishielectric.ahu.efw.logdogservice.LogdogService";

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
    public static final String POPUP_SERVICE = "com.mitsubishielectric.ahu.efw.popupservice";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.common.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService AudioModeService}
     *
     * @see com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeManager
     */
    public static final String AUDIO_MODE_MANAGER = "com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeManager";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.common.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.audiomanagement.AudioMicService AudioMicService}
     *
     * @see com.mitsubishielectric.ahu.efw.audiomanagement.AudioMicManager
     */
    public static final String AUDIO_MIC_MANAGER = "com.mitsubishielectric.ahu.efw.audiomanagement.AudioMicManager";

    /**
     * Use with {@link #com.mitsubishielectric.ahu.efw.common.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.audiomanagement.AudioSignalProcessingServiceImpl}
     *
     * @see com.mitsubishielectric.ahu.efw.audiomanagement.AudioSignalProcessingService
     */
    public static final String AUDIO_SIGNAL_PROCESSING_SERVICE = "com.mitsubishielectric.ahu.efw.audiomanagement.AudioSignalProcessingService";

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
     * Use with {@link #com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.getService} to retrieve a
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
     * Use with {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager#getService(String) getService} to retrieve a
     * IBinder object of the {@link com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService ExtNetworkService} implementation
     *
     * @see com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService
     */
    public static final String EXTNETWORK_SERVICE = "com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService";

    /**
     * Intent category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Value of the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field
     * Must be used if user accepted update installation
     */
    public static final int ACCEPTED_BY_USER = 0;

    /**
     * Intent category {@link #CATEGORY_WIFI_UPDATE}, {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Value of the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field
     * Must be used if user prefer to cancel update installation
     * <p>
     * Intent category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     */
    public static final int CANCELED_BY_USER = 1;

    /**
     * Intent category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Value of the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field
     * Must be used if user prefer to postpone update installation
     * <p>
     * Intent category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     */
    public static final int POSTPONED_BY_USER = 2;

    /**
     * Intent category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Value of the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field
     * Must be used if user prefer to reschedule update installation
     * <p>
     * Intent category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     */
    public static final int RESCHEDULED_BY_USER = 3;

    /**
     * Intent category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Any intent headed to HMI from the OTA framework has category.
     * Current category corresponds to the USB OTA update messages only
     * <p>
     * Intent category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     */
    public static final String CATEGORY_USB_UPDATE = "com.mitsubishielectric.ahu.appservice.ota.category.USB";

    /**
     * Any intent headed to HMI from the OTA framework has category.
     * Current category corresponds to the WIFI OTA update messages only
     */
    public static final String CATEGORY_WIFI_UPDATE = "com.mitsubishielectric.ahu.appservice.ota.category.WIFI";

    /**
     * Intent category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * This intent will be broadcasted if and only if USB flash drive inserted in the board's USB host port
     * and it contains OTA update files. HMI module must response with the {@link #ACTION_OTA_UPDATE_INTERMEDIATE_RESPONSE}
     * if user tap the 'Update Now' button or with the {@link #ACTION_OTA_UPDATE_RESPONSE}
     * using {@link #CANCELED_BY_USER} as a {@link #EXTRA_OTA_UPDATE_RESPONSE} field value
     * <p>
     * Intent category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Intent will be sent by RB client in case of an update was downloaded via WiFi and is ready to install.
     * HMI should displays a screen to prompt the end-user to confirm the installation.
     * Response intent {@link #ACTION_OTA_UPDATE_RESPONSE} must be sent back
     * to the system with the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field as an user feedback
     */
    public static final String ACTION_OTA_UPDATE_REQUEST = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_UPDATE_REQUEST";

    /**
     * Actually it is a positive response on PU0154 screen
     * <p>
     * Category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * OTA HMI client must broadcast current intent if user tap 'Update Now' button
     * at the PU0154 screen
     * <p>
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * Not applicable
     */
    public static final String ACTION_OTA_UPDATE_NOW_ACCEPTED = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_UPDATE_NOW_ACCEPTED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Notification to the HMI module that update process was interrupted.
     * All active popups should be removed
     */
    public static final String ACTION_OTA_UPDATE_HAS_INTERRUPTED = "com.mitsubishielectric.ahu.efw.appservice.action.ACTION_OTA_UPDATE_HAS_INTERRUPTED";

    /**
     * Actually it is a response for the {@link #ACTION_OTA_UPDATE_REQUEST}
     * <p>
     * Category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * OTA HMI client must broadcast current intent if user confirmed to start installation
     * of the updates which is USB flash drive contains
     * <p>
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Use {@link #EXTRA_OTA_UPDATE_RESPONSE} extra integer field in order to pass back to the system
     * user's feedback related to the downloaded update
     */
    public static final String ACTION_OTA_UPDATE_RESPONSE = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_UPDATE_RESPONSE";

    /**
     * Used as an extra integer field for the {@link #ACTION_OTA_UPDATE_RESPONSE}.
     * Makes sense for values below only:
     * <p>
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * {@link #ACCEPTED_BY_USER} - user accepted update for the installation
     * {@link #CANCELED_BY_USER} - user prefer to cancel current update installation
     * {@link #POSTPONED_BY_USER} - user preferred to postpone the current update installation
     * {@link #RESCHEDULED_BY_USER} - user preferred to reschedule current update for the different time slot
     * <p>
     * If it is a silent update, {@link #ACCEPTED_BY_USER} must be used
     * <p>
     * This extra is a mandatory
     * <p>
     * Category {@link #CATEGORY_USB_UPDATE}}
     * {@link #ACCEPTED_BY_USER} - user accepted update for the installation
     * {@link #CANCELED_BY_USER} - user prefer to cancel current update installation
     */
    public static final String EXTRA_OTA_UPDATE_RESPONSE = "com.mitsubishielectric.ahu.appservice.ota.action.EXTRA_OTA_UPDATE_RESPONSE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * Provides progress update of the OTA process
     *
     * @see #EXTRA_OTA_PHASE_INT
     * @see #EXTRA_OTA_PROGRESS_INT
     */
    public static final String ACTION_OTA_PROGRESS_MSG = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_PROGRESS_MSG";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Used as an extra integer field for the {@link #ACTION_OTA_PROGRESS_MSG}
     * intent in order to provide current phase of the OTA process.
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_PHASE_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_PHASE_INT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Used as an extra integer field for the {@link #ACTION_OTA_PROGRESS_MSG}
     * intents in order to provide current progress of the update process. Values range is 0..100.
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_PROGRESS_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_PROGRESS_INT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Used as an extra integer field for the {@link #ACTION_OTA_PROGRESS_MSG}
     * intents in order to provide remaining time in minutes to complete the update process.
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_PROGRESS_MIN_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_PROGRESS_MIN_INT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Provides information about update process error
     *
     * @see #EXTRA_OTA_ERROR_STRING
     * @see #EXTRA_OTA_ERROR_INT
     */
    public static final String ACTION_OTA_ERROR_MSG = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_ERROR_MSG";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * Used as an extra String field in the {@link #ACTION_OTA_ERROR_MSG}
     * intents to provide OTA process error in human readable format
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_ERROR_STRING = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_ERROR_STRING";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Used as an extra integer field for the {@link #ACTION_OTA_ERROR_MSG}
     * intents and contains update process error number.
     * Could be ERROR_OTA_... error or any other error number
     * <p>
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_ERROR_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_ERROR_INT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Current intent will be broadcasted in order to request user to remove usb drive and confirm board reboot.
     * If user confirms reboot during  {@link #EXTRA_OTA_TIMEOUT_INT} seconds
     * then {@link #ACTION_OTA_REBOOT_RESPONSE} intent must be broadcasted
     * in order to initialize reboot process.
     * If user didn't make his selection during {@link #EXTRA_OTA_TIMEOUT_INT} seconds
     * then board will be immediately rebooted.
     *
     * @see #ACTION_OTA_REBOOT_RESPONSE
     */
    public static final String ACTION_OTA_REBOOT_REQUEST = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_REBOOT_REQUEST";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Used as an extra integer field for the {@link #ACTION_OTA_REBOOT_REQUEST}
     * intents and contains timeout value for the user decision (seconds)
     * This a mandatory extra field
     */
    public static final String EXTRA_OTA_TIMEOUT_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_TIMEOUT_INT";

    /**
     * Actually it is a response for the {@link #ACTION_OTA_REBOOT_REQUEST}
     * <p>
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * HMI must broadcast that intent in order to confirm reboot
     *
     * @see #ACTION_OTA_REBOOT_REQUEST
     */
    public static final String ACTION_OTA_REBOOT_RESPONSE = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_REBOOT_RESPONSE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     * <p>
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * HMI must broadcast that intent in order to update server and check for new updates.
     * Current intent could be tied to the "Check for update" HMI button
     */
    public static final String ACTION_OTA_CHECK_FOR_UPDATE_NOW = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_CHECK_FOR_UPDATE_NOW";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     * <p>
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Current intent will be broadcasted by OTA framework to notify HMI
     * that the check for update session has started
     */
    public static final String ACTION_OTA_DM_SESSION_STARTED = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_DM_SESSION_STARTED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     * <p>
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Current intent will be broadcasted by OTA framework to notify HMI that server has new updates
     * and user confirmation is required to start downloading updates
     */
    public static final String ACTION_OTA_DM_START_DOWNLOAD_REQUEST = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_DM_START_DOWNLOAD_REQUEST";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     * <p>
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * HMI must broadcast that intent in order to confirm that user has accepted
     * or declined new update  package download. Use {@link #EXTRA_OTA_DM_DOWNLOAD_ACCEPTED_BOOL}
     * extra field in order to provide user feedback
     */
    public static final String ACTION_OTA_DM_START_DOWNLOAD_RESPONSE = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_DM_START_DOWNLOAD_RESPONSE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     * <p>
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Used as an extra Boolean field for the {@link #ACTION_OTA_WIFI_DM_START_DOWNLOAD_RESPONSE}
     * intent and contains <code>true</code> if update download has been accepted by user,
     * <code>false</code> otherwise.
     * This a mandatory extra field
     */
    public static final String EXTRA_OTA_DM_DOWNLOAD_ACCEPTED_BOOL = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_DM_DOWNLOAD_ACCEPTED_BOOL";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     * <p>
     * Not applicable
     * <p>
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * HMI must broadcast that intent to the system if user has canceled update download during
     * downloading update package process
     */
    public static final String ACTION_OTA_DM_USER_CANCELED = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_DM_USER_CANCELED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * OTA service will broadcast that action on first reboot after the new update installation completion
     */
    public static final String ACTION_OTA_UPDATE_COMPLETE = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_COMPLETE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * Used as an extra String field for the {@link #ACTION_OTA_UPDATE_COMPLETE}
     * intent and contains full description of the applied update
     * <p>
     * This is a mandatory extra field
     */
    public static final String EXTRA_OTA_UPDATE_DESCRIPTION = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_UPDATE_DESCRIPTION";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * OTA error code.
     * Current HU package version and downloaded package version are same.
     * <p>
     * Can be used as value for the {@link EXTRA_OTA_ERROR_INT}
     */
    public static final int ERROR_OTA_SAME_PACKAGE_VERSION = 153;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * OTA error code.
     * Downloaded package version is lower than current HU package version.
     * <p>
     * If used as value for the {@link EXTRA_OTA_ERROR_INT} then
     * {@link EXTRA_OTA_ERROR_STRING} extra field must contain downloaded and current
     * versions split by comma, e.g., "00.06.00.00,00.06.00.01"
     */
    public static final int ERROR_OTA_LOWER_PACKAGE_VERSION = 1530;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * OTA error code.
     * Downloaded package is invalid
     * <p>
     * Can be used as value for the {@link EXTRA_OTA_ERROR_INT}
     */
    public static final int ERROR_OTA_INVALID_PACKAGE = 152;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}.
     * <p>
     * Not enough free storage space on device
     */
    public static final int ERROR_OTA_NOT_ENOUGH_FREE_SPACE = 196;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}
     * <p>
     * Error during unpack process. Error code value will be passed via
     * {@link EXTRA_OTA_ERROR_STRING} extra field
     */
    public static final int ERROR_OTA_UPDATE_FAILED = 276;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}
     * <p>
     * Error during copy process. Error code value may be passed via
     * {@link EXTRA_OTA_ERROR_STRING} extra field
     */
    public static final int ERROR_OTA_USB_REMOVED = 157;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}
     * <p>
     * 'Bricked' device popup. Error code value may be passed via
     * {@link EXTRA_OTA_ERROR_STRING} extra field
     */
    public static final int ERROR_OTA_BRICKED_DEVICE = 301;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * <p>
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}
     * <p>
     * VCPU update error. Error code value may be passed via
     * {@link EXTRA_OTA_ERROR_STRING} extra field
     */
    public static final int ERROR_OTA_VCPU_UPDATE_ERROR = 3010;
}
