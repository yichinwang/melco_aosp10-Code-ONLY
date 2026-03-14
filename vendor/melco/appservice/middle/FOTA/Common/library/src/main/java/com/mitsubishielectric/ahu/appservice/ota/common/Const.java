/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common;

public final class Const {
    /**
     * Intent category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_USB_UPDATE}
     *
     * Value of the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field
     * Must be used if user accepted update installation
     */
    public static final int ACCEPTED_BY_USER = 0;

    /**
     * Intent category {@link #CATEGORY_WIFI_UPDATE}, {@link #CATEGORY_USB_UPDATE}
     *
     * Value of the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field
     * Must be used if user prefer to cancel update installation
     *
     * Intent category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     */
    public static final int CANCELED_BY_USER = 1;

    /**
     * Intent category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Value of the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field
     * Must be used if user prefer to postpone update installation
     *
     * Intent category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     */
    public static final int POSTPONED_BY_USER = 2;

    /**
     * Intent category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Value of the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field
     * Must be used if user prefer to reschedule update installation
     *
     * Intent category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     */
    public static final int RESCHEDULED_BY_USER = 3;

    /**
     * Intent category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Any intent headed to HMI from the OTA framework has category.
     * Current category corresponds to the USB OTA update messages only
     *
     * Intent category {@link #CATEGORY_USB_UPDATE}
     *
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
     *
     * This intent will be broadcasted if and only if USB flash drive inserted in the board's USB host port
     * and it contains OTA update files. HMI module must response with the {@link #ACTION_OTA_UPDATE_INTERMEDIATE_RESPONSE}
     * if user tap the 'Update Now' button or with the {@link #ACTION_OTA_UPDATE_RESPONSE}
     * using {@link #CANCELED_BY_USER} as a {@link #EXTRA_OTA_UPDATE_RESPONSE} field value
     *
     * Intent category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Intent will be sent by RB client in case of an update was downloaded via WiFi and is ready to install.
     * HMI should displays a screen to prompt the end-user to confirm the installation.
     * Response intent {@link #ACTION_OTA_UPDATE_RESPONSE} must be sent back
     * to the system with the {@link #EXTRA_OTA_UPDATE_RESPONSE} extra field as an user feedback
     */
    public static final String ACTION_OTA_UPDATE_REQUEST = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_UPDATE_REQUEST";

    /**
     * Intent category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Intent category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Forced update request. Screen (PU0413)
     * HMI service has to respond to this action with {@link #RESCHEDULED_BY_USER} flag only with no other options.
     */
    public static final String ACTION_OTA_FORCED_UPDATE_REQUEST = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_FORCED_UPDATE_REQUEST";

    /**
     * Actually it is a positive response on PU0154 screen
     *
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * OTA HMI service must broadcast current intent if user tap 'Update Now' button
     * at the PU0154 screen
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * Not applicable
     */
    public static final String ACTION_OTA_UPDATE_NOW_ACCEPTED = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_UPDATE_NOW_ACCEPTED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * Notification to the HMI module that update process was interrupted.
     * All active popups should be removed
     */
    public static final String ACTION_OTA_UPDATE_HAS_INTERRUPTED = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_HAS_INTERRUPTED";

    /**
     * Actually it is a response for the {@link #ACTION_OTA_UPDATE_REQUEST}
     *
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * OTA HMI client must broadcast current intent if user confirmed to start installation
     * of the updates which is USB flash drive contains
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Use {@link #EXTRA_OTA_UPDATE_RESPONSE} extra integer field in order to pass back to the system
     * user's feedback related to the downloaded update
     */
    public static final String ACTION_OTA_UPDATE_RESPONSE = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_UPDATE_RESPONSE";

    /**
     * Used as an extra integer field for the {@link #ACTION_OTA_UPDATE_RESPONSE}.
     * Makes sense for values below only:
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     * {@link #ACCEPTED_BY_USER} - user accepted update for the installation
     * {@link #CANCELED_BY_USER} - user prefer to cancel current update installation
     * {@link #POSTPONED_BY_USER} - user preferred to postpone the current update installation
     * {@link #RESCHEDULED_BY_USER} - user preferred to reschedule current update for the different time slot
     *
     * If it is a silent update, {@link #ACCEPTED_BY_USER} must be used
     *
     * This extra is a mandatory
     *
     * Category {@link #CATEGORY_USB_UPDATE}}
     * {@link #ACCEPTED_BY_USER} - user accepted update for the installation
     * {@link #CANCELED_BY_USER} - user prefer to cancel current update installation
     */
    public static final String EXTRA_OTA_UPDATE_RESPONSE = "com.mitsubishielectric.ahu.appservice.ota.action.EXTRA_OTA_UPDATE_RESPONSE";

    /**
     * Additional extra field that supposed to be filled with update's rescheduled date
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * That field must be set by HMI service with {@link #ACTION_OTA_UPDATE_RESPONSE} action
     * additionally to {@link #RESCHEDULED_BY_USER} flag.
     * Or, in other words, {@link #RESCHEDULED_BY_USER} and {@link #EXTRA_OTA_UPDATE_SCHEDULED_DATE} extra fields
     * must be always used together.
     * Object passed to that field has to implement java.util.Calendar class interface (i.g., GregorianCalendar)
     *
     * Category {@link #CATEGORY_USB_UPDATE}}
     *
     * Not applicable
     */
    public static final String EXTRA_OTA_UPDATE_SCHEDULED_DATE = "com.mitsubishielectric.ahu.appservice.ota.action.EXTRA_OTA_UPDATE_SCHEDULED_DATE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Request to HMI to show rollback attempt screen PU0417.
     *
     * Mandatory extra field {@link #EXTRA_OTA_PROGRESS_INT} should be used in order to show rollback
     * process progress percents. Values range is 1..100.
     * Mandatory extra field {@link #EXTRA_OTA_ERROR_INT} should be used in order to show FOTA failure code to user
     */
    public static final String ACTION_OTA_ROLLBACK_ATTEMPT = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_ROLLBACK_ATTEMPT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     * Provides progress update of the OTA update process
     *
     * @see #EXTRA_OTA_PHASE_INT
     * @see #EXTRA_OTA_PROGRESS_INT
     */
    public static final String ACTION_OTA_PROGRESS_MSG = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_PROGRESS_MSG";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * Used as an extra integer field for the {@link #ACTION_OTA_PROGRESS_MSG}
     * intent in order to provide current phase of the OTA process.
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_PHASE_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_PHASE_INT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * Used as an extra integer field for the {@link #ACTION_OTA_PROGRESS_MSG} or {@link #ACTION_OTA_ROLLBACK_ATTEMPT}
     * intents in order to provide current progress of the update process. Values range is 0..100.
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_PROGRESS_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_PROGRESS_INT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * Used as an extra integer field for the {@link #ACTION_OTA_PROGRESS_MSG}
     * intents in order to provide remaining time in minutes to complete the update process.
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_PROGRESS_MIN_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_PROGRESS_MIN_INT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * Used as an extra integer field for the {@link #ACTION_OTA_PROGRESS_MSG}
     * intent in order to provide attempt number of the current update
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_ATTEMPT_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_ATTEMPT_INT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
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
     *
     * Used as an extra integer field for the {@link #ACTION_OTA_ERROR_MSG} and {@link #ACTION_OTA_ROLLBACK_ATTEMPT}
     * action intents and contains update process error number.
     * Could be one of the ERROR_OTA_... errors or any other error number.
     *
     * This extra is an optional.
     */
    public static final String EXTRA_OTA_ERROR_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_ERROR_INT";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * Current intent will be broadcasted in order to request user to remove usb drive and confirm board reboot.
     * If user confirms reboot during  {@link #EXTRA_OTA_TIMEOUT_INT} seconds
     * then {@link #ACTION_OTA_REBOOT_RESPONSE} intent must be broadcasted
     * in order to initialize reboot process.
     * If user didn't make his selection during {@link #EXTRA_OTA_TIMEOUT_INT} seconds
     * then board will be immediately rebooted.
     *
     * @see #ACTION_OTA_REBOOT_RESPONSE
     */
    public static final String ACTION_OTA_REBOOT_REQUEST  = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_REBOOT_REQUEST";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * Used as an extra integer field for the {@link #ACTION_OTA_REBOOT_REQUEST}
     * intents and contains timeout value for the user decision (seconds)
     * This a mandatory extra field
     */
    public static final String EXTRA_OTA_TIMEOUT_INT = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_TIMEOUT_INT";

    /**
     * Actually it is a response for the {@link #ACTION_OTA_REBOOT_REQUEST}
     *
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must broadcast that intent in order to confirm reboot
     *
     * @see #ACTION_OTA_REBOOT_REQUEST
     */
    public static final String ACTION_OTA_REBOOT_RESPONSE  = "com.mitsubishielectric.ahu.appservice.ota.action.OTA_REBOOT_RESPONSE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must broadcast that intent in order to update server and check for new updates.
     * Current intent could be tied to the "Check for update" HMI button
     */
    public static final String ACTION_OTA_CHECK_FOR_UPDATE_NOW  = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_CHECK_FOR_UPDATE_NOW";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Current intent will be broadcasted by OTA framework to notify HMI
     * that the check for update session has started
     */
    public static final String ACTION_OTA_DM_SESSION_STARTED  = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_DM_SESSION_STARTED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Current intent will be broadcasted by OTA framework to notify HMI that server has new updates
     * and user confirmation is required to start downloading updates
     */
    public static final String ACTION_OTA_DM_START_DOWNLOAD_REQUEST  = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_DM_START_DOWNLOAD_REQUEST";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must broadcast that intent in order to confirm that user has accepted
     * or declined new update  package download. Use {@link #EXTRA_OTA_DM_DOWNLOAD_ACCEPTED_BOOL}
     * extra field in order to provide user feedback
     */
    public static final String ACTION_OTA_DM_START_DOWNLOAD_RESPONSE  = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_DM_START_DOWNLOAD_RESPONSE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Used as an extra Boolean field for the {@link #ACTION_OTA_WIFI_DM_START_DOWNLOAD_RESPONSE}
     * intent and contains <code>true</code> if update download has been accepted by user,
     * <code>false</code> otherwise.
     * This a mandatory extra field
     */
    public static final String EXTRA_OTA_DM_DOWNLOAD_ACCEPTED_BOOL = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_DM_DOWNLOAD_ACCEPTED_BOOL";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must broadcast that intent to the system if user has canceled update download during
     * downloading update package process
     */
    public static final String ACTION_OTA_DM_USER_CANCELED  = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_DM_USER_CANCELED";
   /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI will receive that intent when the WIFI configuration triggering conditions are satisfied
     */
    public static final String ACTION_OTA_UPDATE_CONFIG = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_CONFIG";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must broadcast that intent to the system if user cancels WIFI update config at any stage
     * using screen close icon (cross) or tap any other button except 'YES' at 'WIFI configuration popup' screen
     */
    public static final String ACTION_OTA_UPDATE_CONFIG_CANCELED = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_CONFIG_CANCELED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must send that action if user disables WIFI configuration popup (using Settings page or WIFI configuration popup)
     */
    public static final String ACTION_OTA_UPDATE_CONFIG_DISABLE = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_CONFIG_DISABLE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must send that action if user enables WIFI configuration popup (e.g., using Settings page)
     */
    public static final String ACTION_OTA_UPDATE_CONFIG_ENABLE = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_CONFIG_ENABLE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must send that action if user choice "DO NOT SHOW AGAIN" on PU0492 popup (e.g., using Settings page)
     */
    public static final String ACTION_OTA_UPDATE_DO_NOT_SHOW_AGAIN = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_DO_NOT_SHOW_AGAIN";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * OTA service will broadcast that action on first reboot after the new update installation completion
     */
    public static final String ACTION_OTA_UPDATE_COMPLETE  = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_COMPLETE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must sent that action intent in order to notify Update service
     * that user closes "Whats New" screen in anyway (OK or X button)
     */
    public static final String ACTION_OTA_UPDATE_COMPLETE_RESPONSE  = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_COMPLETE_RESPONSE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * Used as an extra String field for the {@link #ACTION_OTA_UPDATE_COMPLETE}
     * intent and contains full description of the applied update
     *
     * This is a mandatory extra field
     */
    public static final String EXTRA_OTA_UPDATE_DESCRIPTION = "com.mitsubishielectric.ahu.appservice.ota.extra.EXTRA_OTA_UPDATE_DESCRIPTION";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must send that action once HU become connected to the WiFi network(e.g., using Settings page)
     */
    public static final String ACTION_OTA_UPDATE_WIFI_CONNECTION_ESTABLISHED = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_WIFI_CONNECTION_ESTABLISHED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * OTA error code.
     * Current HU package version and downloaded package version are same.
     *
     * Can be used as value for the {@link EXTRA_OTA_ERROR_INT}
     */
    public static final int ERROR_OTA_SAME_PACKAGE_VERSION = 153;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * OTA error code.
     * Downloaded package version is lower than current HU package version.
     *
     * If used as value for the {@link EXTRA_OTA_ERROR_INT} then
     * {@link EXTRA_OTA_ERROR_STRING} extra field must contain downloaded and current
     * versions split by comma, e.g., "00.06.00.00,00.06.00.01"
     */
    public static final int ERROR_OTA_LOWER_PACKAGE_VERSION = 1530;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * OTA error code.
     * Downloaded package is invalid
     *
     * Can be used as value for the {@link EXTRA_OTA_ERROR_INT}
     */
    public static final int ERROR_OTA_INVALID_PACKAGE = 152;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}.
     *
     * Not enough free storage space on device
     */
    public static final int ERROR_OTA_NOT_ENOUGH_FREE_SPACE = 196;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}
     *
     * Error during unpack process. Error code value will be passed via
     * {@link EXTRA_OTA_ERROR_STRING} extra field
     */
    public static final int ERROR_OTA_UPDATE_FAILED = 276;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}
     *
     * Error during copy process. Error code value may be passed via
     * {@link EXTRA_OTA_ERROR_STRING} extra field
     */
    public static final int ERROR_OTA_USB_REMOVED = 157;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}
     *
     * 'Bricked' device popup. Error code value may be passed via
     * {@link EXTRA_OTA_ERROR_STRING} extra field
     */
    public static final int ERROR_OTA_BRICKED_DEVICE = 301;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}, {@link #CATEGORY_WIFI_UPDATE}
     *
     * OTA error code. Used as value for the {@link EXTRA_OTA_ERROR_INT}
     *
     * VCPU update error. Error code value may be passed via
     * {@link EXTRA_OTA_ERROR_STRING} extra field
     */
    public static final int ERROR_OTA_VCPU_UPDATE_ERROR = 3010;

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Current intent will be broadcasted to trigger Update Reminder screen.
     * Applicable for HU which are not equipped with TBM only
     */
    public static final String ACTION_OTA_UPDATE_REMINDER = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_REMINDER";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Must be send by HMI if user closes Update reminder screen in any way
     * Applicable for HU which are not equipped with TBM only
     *
     * @see #ACTION_OTA_UPDATE_REMINDER
     */
    public static final String ACTION_OTA_UPDATE_REMINDER_CANCELLED = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_REMINDER_CANCELLED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Current intent will be broadcasted by OTA service in order to notify HMI service that update is available.
     * Intent contains extra double field {@link #EXTRA_OTA_UPDATE_SIZE_DOUBLE}
     * Applicable for HU which are not equipped with TBM only
     *
     * @see #ACTION_OTA_UPDATE_REMINDER
     */
    public static final String ACTION_OTA_UPDATE_REMINDER_UPDATE_AVAIL = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_REMINDER_UPDATE_AVAIL";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Current intent will be broadcasted by OTA service in order to notify HMI service that no update is available on server
     * Applicable for HU which are not equipped with TBM only
     *
     * @see #ACTION_OTA_UPDATE_REMINDER
     */
    public static final String ACTION_OTA_UPDATE_REMINDER_UPDATE_NOT_AVAIL = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_REMINDER_UPDATE_NOT_AVAIL";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI service must send current intent action if user accepted update downloading using Update reminder flow
     * Applicable for HU which are not equipped with TBM only
     *
     * @see #ACTION_OTA_UPDATE_REMINDER
     */
    public static final String ACTION_OTA_UPDATE_REMINDER_DOWNLOAD_ACCEPTED = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_REMINDER_DOWNLOAD_ACCEPTED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI service must send current intent action if user taps "Reminder" button at "Update not found" screen
     * Applicable for HU which are not equipped with TBM only
     *
     * @see #ACTION_OTA_UPDATE_REMINDER
     */
    public static final String ACTION_OTA_UPDATE_REMINDER_RETRY = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_REMINDER_RETRY";

    /**
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * Used as an extra double field for the {@link #ACTION_OTA_UPDATE_REMINDER_UPDATE_AVAIL}.
     * Contains size of the update package in MB
     *
     * This extra is a mandatory
     */
    public static final String EXTRA_OTA_UPDATE_SIZE_DOUBLE = "com.mitsubishielectric.ahu.appservice.ota.action.EXTRA_OTA_UPDATE_SIZE_DOUBLE";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI service must send current intent action if user dismisses the screen using tap outside the screen boundaries
     */
    public static final String ACTION_OTA_OPERATION_SUSPENDED = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_OPERATION_SUSPENDED";

    /**
     * Category {@link #CATEGORY_USB_UPDATE}
     *
     * Not applicable
     *
     * Category {@link #CATEGORY_WIFI_UPDATE}
     *
     * HMI must send that action once user inactivity timer expired and its required to switch to STADBY mode
     */
    public static final String ACTION_OTA_UPDATE_USER_INACTIVITY_TIMER_EXPIRED = "com.mitsubishielectric.ahu.appservice.ota.action.ACTION_OTA_UPDATE_USER_INACTIVITY_TIMER_EXPIRED";

    /**
     * Use this package to bind to service:
     * {@link com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeService EngModeService}
     *
     * @see com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeService
     */
    public static final String WIFI_PACKAGE = "com.mitsubishielectric.ahu.appservice.ota.rb";

    /**
     * Use this className to bind to service:
     * {@link com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeService EngModeService}
     *
     * @see com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeService
     */
    public static final String FOTA_ENG_MODE_SERVICE = WIFI_PACKAGE + ".engmode.EngModeService";
}
