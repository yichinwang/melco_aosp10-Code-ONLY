/**
 * @file        PhoneShortcutManager.java
 * @brief       Common class used to manage shortcuts of PhoneHmi application
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      SAJI S A
 */


package com.mitsubishielectric.ahu.app.phone;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PersonalAccountServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ShortcutNoPhoneConnectedPopupHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.ShortcutPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPersonalAccountPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PersonalAccountPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * @brief Common class used to manage shortcuts of PhoneHmi application
 */
public class PhoneShortcutManager implements IDriverDistractionView {

    /**
     * variable to store trace log message
     */
    private static final String LOG_MSG_EXCEPTION = "Exception occurred!!";

    /**
     * String constants for shortcut manager thread.
     */
    private static final String THREAD_SHORTCUT_MANAGER = "shortcutManager";

    /**
     * This value is used to update Shortcut providers internal logic based on the WidgetSize where
     * the shortcuts should be placed.
     */
    private static final String EXTRA_WIDGET_SIZE = "widget_size";

    /**
     * Constant represnts the widget size Height 50 * Width 50
     * the shortcuts should be placed.
     */
    private static final String WIDGET_SIZE_H50_W50 = "H50_W50";

    /**
     * Variable used to store the ProcessId
     */
    private static int sProcessId = PhoneHmiConstants.INVALID_POSITION;

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * variable to store the instance of PhoneShortcutManager
     */
    private static PhoneShortcutManager sPhoneShortcutManager = null;

    /**
     * LinkedHashSet used to store the widgetIds for the recreation purpose
     */
    private LinkedHashSet<Integer> mWidgetIdForRecreation = new LinkedHashSet<>();

    /**
     * ArrayList used to store the widgetIds for deletion on decryption failure
     */
    private ArrayList<String> mWidgetIdForDeletionOnFailure = new ArrayList<>();

    /**
     * LinkedHashSet used to store the widgetIds for the deletion purpose
     */
    private LinkedHashSet<Integer> mWidgetIdForDeletion = new LinkedHashSet<>();

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Variable to store country code
     */
    private String mContactName;

    /**
     * variable used to store the status of service up request send to the PhoneBroadcastReceiver
     */
    private boolean mRecreationPending = false;

    /**
     * variable used to store corrupted shortcuts deletion is pending or not
     */
    private boolean mDeletionPending = false;

    /**
     * variable used to store the status update all shortcuts pending task
     */
    private boolean mUpdateAllShortcutPending = false;

    /**
     * variable to store the driver distraction status
     */
    private int mDriverDistractionState = PhoneHmiConstants.DRIVER_DISTRACTION_STATE_NOT_RESTRICTED;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Handler to perform shortcut manager logic
     */
    private Handler mWorkerThreadHandler;

    /**
     * Handler thread to perform shortcut manager logic
     */
    private HandlerThread mHandlerLogicThread;

    /**
     * Instance of Loadingview.
     */
    private RemoteViews mLoadingView;

    /**
     * Variable to store the package name
     */
    private String mPackageName = "com.mitsubishielectric.ahu.app.phone";

    /**
     * Instance of AppWidgetManager.
     */
    private AppWidgetManager mAppWidgetManager;

    /**
     * Presenter class of PersonalAccountPresenter
     */
    private IPersonalAccountPresenter mPersonalAccountPresenter;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * variable to store object of PersonalAccountServiceInterface
     */
    private PersonalAccountServiceInterface mPersonalAccountServiceInterface;


    /**
     * variable used to store the peronal account sync status
     */
    private boolean mPersonalAccountSyncStatus = false;

    /**
     * variable used to store the peronal account data downlaoded status
     */
    private boolean mPersonalAccountDataDownloaded = false;

    /**
     * Constructor of PhoneShortcutManager.
     */
    private PhoneShortcutManager() {
        TraceLog.entryLog();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        mLoadingView = new RemoteViews(mPackageName, R.layout.shortcut_loading_layout);
        mHandlerLogicThread = new HandlerThread(THREAD_SHORTCUT_MANAGER);
        mHandlerLogicThread.start();
        mWorkerThreadHandler = new Handler(mHandlerLogicThread.getLooper());
        mPersonalAccountPresenter = PersonalAccountPresenter.getInstance(getContext());
        mPersonalAccountServiceInterface = PersonalAccountServiceInterface.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mDriverDistractionPresenter.addDdStateChangeListener(this::onDdStateChanged);
        TraceLog.exitLog();
    }

    /**
     * @brief method will return the instance of PhoneShortcutManager class
     * @return PhoneShortcutManager : Instance of PhoneShortcutManager
     */
    public static synchronized PhoneShortcutManager getInstance() {
        TraceLog.entryLog();
        if (sPhoneShortcutManager == null) {
            synchronized (PhoneShortcutManager.class) {
                if (sPhoneShortcutManager == null) {
                    sPhoneShortcutManager = new PhoneShortcutManager();
                }
            }
            sLogUtility.info(PhoneHmiLogIds.PHONE_SHORTCUT_MANAGER_INSTANCE_CREATED);
        }
        TraceLog.exitLog();
        return sPhoneShortcutManager;
    }

    /**
     * @brief method will trigger on following conditions  Restoration of shortcut,
     *        Recreation while HU restart, Recreation after service connected
     * @param shortcutIds : shortcut ids for recreation or restoration
     */
    public void updateShortCuts(int[] shortcutIds) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Recreation pending status " + mRecreationPending);
        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_RECREATION_STATUS, mRecreationPending);
        if (shortcutIds != null && shortcutIds.length > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            sLogUtility.info(PhoneHmiLogIds.UPDATE_SHORTCUTS_STATUS,
                    "getDbDecryptionStatus " + getDbDecryptionStatus()
                            + "  getPersonalAcoountServiceStatus() "
                            + getPersonalAccountServiceStatus() + " getPersonalAcoountSyncStatus () "
                            + getPersonalAccountSyncStatus());
            sLogUtility.info(PhoneHmiLogIds.UPDATE_SHORTCUTS_IDS, Arrays.toString(shortcutIds));
            if (getDbDecryptionStatus() && getPersonalAccountServiceStatus() && getPersonalAccountSyncStatus()) {
                for (int id : shortcutIds) {
                    //if shortcut data corrupted from platform ,then need to delete specific shorcut
                    //from local.
                    boolean isDataCorrupted = (mAppWidgetManager.getAppWidgetInfo(id) == null);
                    sLogUtility.info(PhoneHmiLogIds.ON_UPDATE_DATA_CORRUPTED, isDataCorrupted,
                            id + "" + isDataCorrupted);
                    if (isDataCorrupted) {
                        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_CORRUPTED, id);
                        deleteShortCuts(new int[]{id});
                    } else {
                        FavoriteContactData existingData = mPhoneBookPresenter.getShortcut(Integer.toString(id));
                        if (existingData.getDisplayName() != null) {
                            sLogUtility.info(PhoneHmiLogIds.RECREATE_SHORTCUT_VIEW, id);
                            //recreation of shortcut in HU restart or after service reconnection
                            reCreateShortCutView(id);
                        } else {
                            // The launcher has the specific logic of managing shortcuts when a user deletes a
                            // shortcut and tries to recover it later. When the user deletes the shortcut the
                            // launcher deletes this shortcut by its id from the system to make it enabled
                            // for adding again from the configure shortcut activity if the user wants to add
                            // this shortcut back. It's suggested that a client app after receiving onDelete
                            // callback deletes the id from its local storage. At this moment neither the
                            // system nor the client app knows nothing about the deleted widget. Then if the
                            // user cancels the changes, the launcher allocates a new id and tries to bind
                            // this id to the same widget provider but with an old remote view and bundle. In
                            // this case, the client app receives onUpdate callback when the widget id and
                            // the name could be saved locally to make the shortcut disabled again in the
                            // configure shortcut activity if the user opens it.
                            sLogUtility.info(PhoneHmiLogIds.RESTORE_SHORTCUT_VIEW, id);
                            restoreShortCutView(id);
                        }
                    }
                }
            } else {
                //show loading screen
                showLoadingShortcut(shortcutIds);
                mRecreationPending = true;
                //storing the widget ids for recreation after service connected
                for (int id : shortcutIds) {
                    mWidgetIdForRecreation.add(id);
                    mWidgetIdForDeletionOnFailure.add(String.valueOf(id));
                }

            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "shortcutIds null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to restore the deleted shortcut view
     * @param id : shortcut id
     */
    private void restoreShortCutView(int id) {
        TraceLog.entryLog();
        Bundle bundle = mAppWidgetManager.getAppWidgetOptions(id);
        if (bundle != null) {
            String contactName = bundle.getString(PhoneHmiConstants.ShortcutData.CONTACT_NAME);
            String oldShortcutId = bundle.getString(PhoneHmiConstants.ShortcutData.SHORTCUT_ID);
            int contactId = bundle.getInt(PhoneHmiConstants.ShortcutData.CONTACT_ID);
            String contactNumber = bundle.getString(PhoneHmiConstants.ShortcutData.CONTACT_NUMBER);
            int contactType = bundle.getInt(PhoneHmiConstants.ShortcutData.CONTACT_TYPE);
            String profileId = bundle.getString(PhoneHmiConstants.ShortcutData.PROFILE_ID);
            String deviceId = bundle.getString(PhoneHmiConstants.ShortcutData.DEVICE_ID);
            boolean needToRecover = bundle.getBoolean(PhoneHmiConstants.EXTRA_SHORTCUT_RECOVERY_MODE);
            sLogUtility.info(PhoneHmiLogIds.NEED_TO_RECOVER_STATUS, needToRecover);
            if (contactName != null && needToRecover) {
                FavoriteContactData favoriteContactData = new FavoriteContactData();
                favoriteContactData.setContactNumber(contactNumber);
                favoriteContactData.setContactType(contactType);
                favoriteContactData.setProfileId(profileId);
                favoriteContactData.setDeviceId(deviceId);
                favoriteContactData.setIsShortCut(true);
                favoriteContactData.setContactId(contactId);
                favoriteContactData.setDisplayName(contactName);
                //mapping with new shortcut id
                favoriteContactData.setShortcutId(Integer.toString(id));
                //delete old shortcut id if it exist in db. While create new profile using keep current
                //old shortcut id will be there in db
                deleteShortCuts(new int[]{Integer.parseInt(oldShortcutId)});
                //updating  profile account
                updateShortcutToProfile(id, true, favoriteContactData);
                //updating service
                mPhoneBookPresenter.addFavoriteContact(favoriteContactData);
                boolean isEnable = isDialFeatureEnabled() && isParentDeviceConnected(favoriteContactData.getDeviceId());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " Shortcut data restoration " + " new widget id : " + id + " old widget id : "
                                + oldShortcutId + " contact_name : " + contactName + " isEnable : "
                                + isEnable);
                sLogUtility.info(PhoneHmiLogIds.PHONE_SHORTCUT_DATA_RESTORED,
                        new Integer[]{id, Integer.parseInt(oldShortcutId)});
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.SHORTCUT_RESTORATION_NAME, " contact_name : "
                        + contactName, Log.INFO);
                sLogUtility.info(PhoneHmiLogIds.SHORTCUT_RESTORATION_IS_ENABLE, " isEnable : " + isEnable);
                //need to update the appWidget about restored shortcut.
                updateAppWidget(favoriteContactData, isEnable);
            } else {
                //do nothing
                sLogUtility.info(PhoneHmiLogIds.PHONE_SHORTCUT_NAME_NULL, id);
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_DATA_BUNDLE_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used enable or disable shortcut
     * @param isEnabled : Shortcut enable status
     * @param favoriteContactData : FavoriteContactData object containing shortcut data
     */
    private void enableOrDisableShortcut(boolean isEnabled, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        String shortcutId = favoriteContactData.getShortcutId();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " shortcutId : " + shortcutId);
        if (shortcutId != null && !shortcutId.isEmpty()) {
            FavoriteContactData existingData = mPhoneBookPresenter.getShortcut(shortcutId);
            runSetDisplayNameOnThread(existingData);
            shortcutId = existingData.getShortcutId();
            if (shortcutId != null && !shortcutId.isEmpty()) {
                setDisplayName(existingData);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.ENABLE_DISABLE_SHORTCUT_DATA_NAME,
                        " name : " + existingData.getDisplayName(), Log.INFO);
                sLogUtility.info(PhoneHmiLogIds.ENABLE_DISABLE_SHORTCUT_DATA, "is Enabled : " + isEnabled);
                updateAppWidget(existingData, isEnabled);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.EXISTING_SHORTCUT_DATA_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used run setDisplayName method on background thread
     * @param favoriteContactData : object of favoriteContactData
     */
    private void runSetDisplayNameOnThread(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        //Running in seperate thread to handle strictmode exception as part of CACDF-61953
        Thread displayNameFormatThread = new Thread(() -> {
            setDisplayName(favoriteContactData);
        });
        displayNameFormatThread.start();
        try {
            displayNameFormatThread.join();
        } catch (InterruptedException exception) {
            sLogUtility.error(PhoneHmiLogIds.PHONE_SHORTCUT_MNGR_SET_DISPLAY_NAME_EXCEPTION,
                    "runSetDisplayNameOnThread Exception " + exception);
            TraceLog.exceptionLog(LOG_MSG_EXCEPTION, exception);
            Thread.currentThread().interrupt();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used deleteShortCuts
     * @param shortcutIds : Shortcut ids for deletion
     */
    public void deleteShortCuts(int[] shortcutIds) {
        TraceLog.entryLog();
        if (shortcutIds != null) {
            if (getDbDecryptionStatus() && getPersonalAccountServiceStatus() && getPersonalAccountSyncStatus()) {
                for (int id : shortcutIds) {
                    //updating service
                    mPhoneBookPresenter.removeShortcut(Integer.toString(id));
                    sLogUtility.info(PhoneHmiLogIds.SHORTCUT_DELETED, id);
                    updateShortcutToProfile(id, false, null);
                }
            } else {
                //db decryption not yet completed ,need to wait fo the same and delete
                //shortcuts once it completed
                mDeletionPending = true;
                for (int id : shortcutIds) {
                    mWidgetIdForDeletion.add(id);
                }
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_IDS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used deleteShortCuts from AppWidget
     * @param shortcutIds : Shortcut ids for deletion
     * @param isDecryptionFailCase : is true for db decryption failed cases
     */
    public void deleteShortCutsFromAppWidget(ArrayList<String> shortcutIds, boolean isDecryptionFailCase) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PSM_DELETE_SHORTCUT_IDS, shortcutIds.toString());
        sLogUtility.info(PhoneHmiLogIds.PSM_DELETE_DB_DECRYPTION_STATUS, isDecryptionFailCase);
        //check if the parent call is from outside of Phone Application then no need to execute
        // isDecryptionFailCase is checked to skip the processid check in case of decryption failure
        if (!isDecryptionFailCase && sProcessId != android.os.Process.myPid()) {
            sLogUtility.info(PhoneHmiLogIds.DELETE_SHORTCUTS_PROCESS_ID_DIFFERENT,
                    "current process id : " + sProcessId + "new process id : "
                            + android.os.Process.myPid());
            return;
        }
        if (shortcutIds != null && !shortcutIds.isEmpty()) {
            int[] itemsArray = new int[shortcutIds.size()];
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < shortcutIds.size(); i++) {
                String shortCutId = shortcutIds.get(i);
                if (shortCutId != null && !shortCutId.isEmpty() && android.text.TextUtils.isDigitsOnly(shortCutId)) {
                    itemsArray[i] = Integer.parseInt(shortCutId);
                } else {
                    itemsArray[i] = PhoneHmiConstants.INVALID_POSITION;
                }
            }
            for (int id : itemsArray) {
                if (id != PhoneHmiConstants.INVALID_POSITION) {
                    boolean isDataCorrupted = (mAppWidgetManager.getAppWidgetInfo(id) == null);
                    sLogUtility.info(PhoneHmiLogIds.DSFAW_DATA_CORRUPTED_STATUS, isDataCorrupted,
                            id + "" + isDataCorrupted);
                    if (!isDataCorrupted) {
                        Bundle bundle = new Bundle();
                        bundle.putBoolean(PhoneHmiConstants.EXTRA_EXTERNAL_UPDATE, false);
                        bundle.putBoolean(PhoneHmiConstants.EXTRA_SHORTCUT_RECOVERY_MODE, false);
                        bundle.putBoolean(PhoneHmiConstants.ShortcutActions.DELETE_SHORTCUT, true);
                        mAppWidgetManager.updateAppWidgetOptions(id, bundle);
                        mAppWidgetManager.updateAppWidget(id, null);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Shortcut deleted: " + id);
                        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_DELETED_FROM_APPWIDGET_MANAGER, id);
                    }
                    updateShortcutToProfile(id, false, null);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will trigger while user click on shortcut
     * @param context : Context
     * @param intent : Recieved intent containing information about what to do with this click event
     */
    public void shortCutClicked(Context context, Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            String shortcutId = intent.getExtras().getString(PhoneHmiConstants.ShortcutData.SHORTCUT_ID);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Clicked ShortcutId: " + shortcutId);
            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_CLICKED, shortcutId);
            FavoriteContactData shortCutData = mPhoneBookPresenter.getShortcut(shortcutId);
            if ((shortCutData != null) && (shortCutData.getContactId() != PhoneHmiConstants.DEFAULT_INDEX_ZERO)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Contact Name : " + shortCutData.getDisplayName());
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.SHORTCUT_NAME, shortCutData.getDisplayName(), Log.INFO);
                String activeDeviceId = mDeviceDetailsPresenter.getActivePhone();
                String mDeviceId = shortCutData.getDeviceId();
                boolean isEnable = mCallDetailsPresenter.isDialFeatureEnable();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isEnable : "
                        + isEnable);
                sLogUtility.info(PhoneHmiLogIds.PSM_SHORTCUT_CLICKED_DIAL_FEATURE, isEnable);
                if (mDeviceId != null && activeDeviceId != null && mDeviceId.equals(activeDeviceId)) {
                    //make a call
                    if (isEnable) {
                        mDeviceDetailsPresenter.userConnectedDevices(mDeviceId, true);
                        mCallDetailsPresenter.dial(shortCutData.getContactNumber(), mDeviceId);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Dial feature not enabled");
                        sLogUtility.info(PhoneHmiLogIds.PSM_SHORTCUT_CLICKED_DIAL_FEATURE_NOT_AVAILABLE);
                    }
                } else {
                    //if there is an active call, we process the call and show call end popup
                    List<CallData> callDetails = mCallDetailsPresenter.getCurrentCalls();
                    if (callDetails != null && !callDetails.isEmpty()) {
                        mCallDetailsPresenter.processDial(context, mDeviceId,
                                (shortCutData.getContactNumber()));
                    } else {
                        //show popup
                        Bundle bundle = new Bundle();
                        bundle.putString(PhoneHmiConstants.KEY_SHORTCUT_ID, shortcutId);
                        ShortcutPopupHandler mShortcutPopupHandler
                                = new ShortcutPopupHandler(context);
                        mShortcutPopupHandler.showPopup(bundle);
                    }
                }
            }
            //CACDF-156621: To play bong tone on clicking the enabled contact shortcut
            AudioManager audioManager = context.getSystemService(AudioManager.class);
            if (audioManager != null) {
                audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "audioManager is null");
                sLogUtility.info(PhoneHmiLogIds.PSM_DEFAULT_KEY_CLICK_AUDIO_MGR_NULL);
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will trigger while user click on shortcut.
     * @param context : Context
     * @param intent : Received intent containing information about what to do with this click event.
     */
    public void showAlertPopup(Context context, Intent intent) {
        TraceLog.entryLog();
        if (intent != null) {
            String shortcutId = intent.getExtras().getString(PhoneHmiConstants.ShortcutData.SHORTCUT_ID);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Clicked ShortcutId: " + shortcutId);
            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_CLICKED_NO_PHONE_CONNECTED, shortcutId);
            int eCallIsInProgress = mDeviceDetailsPresenter.getECallStatus();
            //CACDF-99846:If ECALL is in progress, then show PU0551.
            if (eCallIsInProgress == DeviceConstants.EPhoneCallStatus.STARTED) {
                mDeviceDetailsPresenter.showFunctionNotAvailablePopup(DeviceConstants.ModuleType.SHORTCUT);
            } else {
                ShortcutNoPhoneConnectedPopupHandler shortcutNoPhoneConnectedPopupHandler
                        = new ShortcutNoPhoneConnectedPopupHandler(context);
                int receiptId = shortcutNoPhoneConnectedPopupHandler.showPopup(null);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "NoPhoneIsConnected Popup: Receipt No - " + receiptId);
                sLogUtility.info(PhoneHmiLogIds.PHONE_SHORTCUT_MNGR_SHOW_POPUP_FOR_NO_PHONE_CONNECTED_RECEIPT_ID,
                        receiptId, "NoPhoneIsConnected popup: Receipt No - " + receiptId);
            }

            //CACDF-156621: To play rejection tone on clicking the disabled contact shortcut
            mDeviceDetailsPresenter.playRejectionTone();
        } else {
            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_INTENT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will trigger while current phone not connected and user click on shortcut
     */
    public void shortcutRejectToneAction() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "playRejectionTone ");
        sLogUtility.info(PhoneHmiLogIds.SHORT_CUT_PLAY_REJECTION_TONE_ACTION);
        mDeviceDetailsPresenter.playRejectionTone();
        TraceLog.exitLog();
    }

    /**
     * @brief Method will trigger while user creating a shortcut to intimate the platform
     * @param favoriteContactData : FavoriteContactData object containing shortcut informations
     */
    public void createShortcut(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        boolean isEnable = isDialFeatureEnabled() && isParentDeviceConnected(favoriteContactData.getDeviceId());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                " Shortcut Id : " + favoriteContactData.getShortcutId()
                        + " Contact Name : " + favoriteContactData.getDisplayName() + " isEnabled : " + isEnable);
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.CREATE_SHORCUT_DATA, " Contact Name : "
                + favoriteContactData.getDisplayName() + " isEnabled : " + isEnable, Log.INFO);
        String shortcutId = favoriteContactData.getShortcutId();
        if (shortcutId != null && !shortcutId.isEmpty()) {
            updateShortcutToProfile(Integer.parseInt(shortcutId), true, favoriteContactData);
            updateAppWidget(favoriteContactData, isEnable);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "create shortcut failed");
            sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_CREATION_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update platform about the shortcut data informtions
     * @param favoriteContactData : FavoriteContactData object containing shortcut informations
     * @param isEnabled : Boolean represent the enables status of shortcut
     */
    private void updateAppWidget(FavoriteContactData favoriteContactData, boolean isEnabled) {
        TraceLog.entryLog();
        //CACDF-153636: Fix to avoid infinite loading in shortcut view after coldboot.
        //Here the key of the map is deviceID and value is device data. We use key to check
        //whether the device is paired or not.
        Map<String, DeviceData> pairedDeviceListMap = mDeviceDetailsPresenter.getPairedDevicesListMap();
        if (pairedDeviceListMap == null || pairedDeviceListMap.isEmpty()
                || !pairedDeviceListMap.containsKey(favoriteContactData.getDeviceId())) {
            sLogUtility.info(PhoneHmiLogIds.PSM_SHORTCUT_DEVICE_NOT_PRESENT_IN_PAIRED_DEVICE_LIST);
        } else {
            int makeCallResId = PhoneDrawableConstants.MAKE_CALL_SHORTCUT_ICON;
            final int contactId = favoriteContactData.getContactId();
            final String contactNumber = favoriteContactData.getContactNumber();
            final int contactType = favoriteContactData.getContactType();
            final String profileId = favoriteContactData.getProfileId();
            final String deviceId = favoriteContactData.getDeviceId();
            final String shortcutId = favoriteContactData.getShortcutId();
            mContactName = favoriteContactData.getDisplayName();
            /*if number comes in the name field,it */
            if (Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, mContactName)) {
                Thread numberFormatThread = new Thread(() -> {
                    //CACDF-151308: To fix the issue of contact name updating dynamically
                    // when the shortcut contact number is used as shortcut name. The issue
                    // occurred because the mCountryCode is always returned as -1 here.
                    if (mCountryCode == PhoneHmiConstants.CUSTOM_VARIANT_COUNTRY_CODE) {
                        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
                    }
                    mContactName = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                            mContactName);
                });
                numberFormatThread.start();
                try {
                    numberFormatThread.join();
                } catch (InterruptedException exception) {
                    sLogUtility.error(PhoneHmiLogIds.PH_PSM_UPDATEAPPWIDGET_CONTACT_NAME,
                            "PhoneShortcutManager updateAppWidget Exception " + exception);
                    TraceLog.exceptionLog("Exception occurred!!", exception);
                    Thread.currentThread().interrupt();
                }
            }
            if (shortcutId != null && !shortcutId.isEmpty()) {
                //check the shortcut is corrupted or not
                //if corrupted remove that shortcut
                boolean isDataCorrupted = (mAppWidgetManager.getAppWidgetInfo(Integer.parseInt(shortcutId)) == null);
                sLogUtility.info(PhoneHmiLogIds.ON_UPDATE_APP_WIDGET, isDataCorrupted,
                        shortcutId + "" + isDataCorrupted);
                if (isDataCorrupted) {
                    sLogUtility.info(PhoneHmiLogIds.ON_UPDATE_APP_WIDGET_SHORTCUT_CORRUPTED, shortcutId);
                    deleteShortCuts(new int[]{Integer.parseInt(shortcutId)});
                    return;
                }
                Bundle bundle = new Bundle();
                bundle.putString(PhoneHmiConstants.ShortcutData.CONTACT_NAME, mContactName);
                bundle.putInt(PhoneHmiConstants.ShortcutData.CONTACT_ID, contactId);
                bundle.putString(PhoneHmiConstants.ShortcutData.CONTACT_NUMBER, contactNumber);
                bundle.putInt(PhoneHmiConstants.ShortcutData.CONTACT_TYPE, contactType);
                bundle.putString(PhoneHmiConstants.ShortcutData.PROFILE_ID, profileId);
                bundle.putString(PhoneHmiConstants.ShortcutData.DEVICE_ID, deviceId);
                bundle.putString(PhoneHmiConstants.ShortcutData.SHORTCUT_ID, shortcutId);
                bundle.putBoolean(PhoneHmiConstants.EXTRA_EXTERNAL_UPDATE, false);
                bundle.putBoolean(PhoneHmiConstants.EXTRA_SHORTCUT_RECOVERY_MODE, false);
                // CACDF-79782 : Set "is_updated" flag to true when a provider updates a shortcut
                bundle.putBoolean(PhoneHmiConstants.EXTRA_SHORTCUT_IS_UPDATED, true);
                // It is the responsibility of the configuration activity to update the app widget
                int shortcutLayout = getShortcutLayoutResId(Integer.parseInt(shortcutId));
                mAppWidgetManager.updateAppWidgetOptions(Integer.parseInt(shortcutId), bundle);
                RemoteViews views = new RemoteViews(mPackageName, shortcutLayout);
                views.setTextViewText(R.id.text_view_shortcut_name, PhoneUtilities.unicodeWrap(mContactName));
                views.setImageViewResource(R.id.image_view_shortcut_icon, makeCallResId);
                boolean isAnyDeviceConnected = isAnyDeviceConnected();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "ShortcutId : " + shortcutId + " Name : " + mContactName + " isEnabled : " + isEnabled
                                + "isAnyDeviceConnected" + isAnyDeviceConnected);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.UPDATE_WIDGET_DATA_SHORTCT_NAME,
                        " Name : " + mContactName, Log.INFO);
                sLogUtility.info(PhoneHmiLogIds.UPDATE_WIDGET_DATA, "ShortcutId : " + shortcutId
                        + "isAnyDeviceConnected" + isAnyDeviceConnected + " isEnabled : " + isEnabled);
                Intent intent = new Intent(getContext(), ShortcutProvider.class);
                intent.putExtras(bundle);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "deviceConnected : " + isAnyDeviceConnected);
                //CACDF-147637: Fix for shortcut not greyed out while in vehicle in motion
                //Disable shortcut only for edit case
                boolean isInEditMode = isInEditMode(Integer.parseInt(shortcutId));
                int backgroundColor = isInEditMode ? hmi.common.resources.R.drawable.app_grp_bt_1_bg
                        : hmi.common.resources.R.drawable.widget_grp_bt_1_bg;
                int textColor = getContext()
                        .getColor(hmi.common.resources.R.color.color_widget_grp_bt_1_fg_text_color_1);

                boolean isEditMode = isInEditMode(Integer.parseInt(shortcutId));
                sLogUtility.info(PhoneHmiLogIds.SM_DD_STATE_STATUS, mDriverDistractionState);
                sLogUtility.info(PhoneHmiLogIds.SM_IS_IN_EDIT_MODE, isEditMode);
                if (isEditMode && mDriverDistractionState == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
                    //When DD status DRIVER_DISTRACTION_STATE_RESTRICTED then disable shortcut
                    if (isAnyDeviceConnected) {
                        intent.setAction(PhoneHmiConstants.ShortcutActions.ACTION_WIDGET_CLICKED);
                    } else {
                        intent.setAction(PhoneHmiConstants.ShortcutActions.ACTION_WIDGET_CLICKED_NO_PHONE_CONNECTED);
                    }
                    views.setBoolean(R.id.image_view_shortcut_icon,
                            PhoneHmiConstants.RemoteView.SET_ENABLED, false);
                    backgroundColor = hmi.common.resources.R.drawable.app_grp_bt_1_bg;
                    textColor = getContext()
                            .getColor(hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1);

                } else {
                    if (!isEnabled) {
                        backgroundColor = isInEditMode ? hmi.common.resources.R.drawable.app_grp_bt_1_bg
                                : hmi.common.resources.R.drawable.widget_grp_bt_1_bg;
                        textColor = getContext()
                                .getColor(hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1);
                    }
                    if (!isAnyDeviceConnected) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "PSM No phone connected");
                        sLogUtility.info(PhoneHmiLogIds.PSM_UPDATE_APP_WIDGET_NO_PHONE_CONNECTED);
                        intent.setAction(PhoneHmiConstants.ShortcutActions.ACTION_WIDGET_CLICKED_NO_PHONE_CONNECTED);
                        views.setBoolean(R.id.image_view_shortcut_icon,
                                PhoneHmiConstants.RemoteView.SET_ENABLED, false);
                    } else if (!(mDeviceDetailsPresenter.checkProfileIsConnected(deviceId,
                            PhoneHmiConstants.KEY_HFP_PROFILE))) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PSM current phone not connected");
                        sLogUtility.info(PhoneHmiLogIds.PSM_UPDATE_APP_WIDGET_CURRENT_PHONE_NOT_CONNECTED);
                        intent.setAction(PhoneHmiConstants.ShortcutActions.ACTION_WIDGET_CURRENT_PHONE_NOT_CONNECTED);
                        views.setBoolean(R.id.image_view_shortcut_icon,
                                PhoneHmiConstants.RemoteView.SET_ENABLED, false);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                " PSM Clickable");
                        sLogUtility.info(PhoneHmiLogIds.PSM_UPDATE_APP_WIDGET_CLICKABLE);
                        intent.setAction(PhoneHmiConstants.ShortcutActions.ACTION_WIDGET_CLICKED);
                        //CACDF-153146: Phone icon not updating issue fix
                        views.setBoolean(R.id.image_view_shortcut_icon,
                                PhoneHmiConstants.RemoteView.SET_ENABLED, isEnabled);
                    }
                }
                //CACDF-162040: Fix to play rejection tone on click of disabled shortcut.
                views.setBoolean(R.id.relative_layout_shortcut_container,
                        PhoneHmiConstants.RemoteView.SET_ENABLED, true);
                views.setTextColor(R.id.text_view_shortcut_name, textColor);
                views.setInt(R.id.relative_layout_shortcut_container,
                        PhoneHmiConstants.RemoteView.SET_BACKGROUND_RESOURCS, backgroundColor);

                PendingIntent pendingIntent = PendingIntent.getBroadcast(getContext(),
                        Integer.parseInt(shortcutId), intent, PhoneHmiConstants.DEFAULT_INDEX_ZERO);
                views.setOnClickPendingIntent(R.id.relative_layout_shortcut_container, pendingIntent);
                mAppWidgetManager.updateAppWidget(Integer.parseInt(shortcutId), views);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Shortcut update failed");
                sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_UPDATE_FAILED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used find the enabled  status of shortcut
     * @param deviceId : Device id
     * @param shortcutId : corresponding short_cut_id
     * @return boolean : Which indicate the status of shortcut
     */
    private boolean isShortCutEnabled(String deviceId, String shortcutId) {
        TraceLog.entryLog();
        boolean isEnable;
        boolean isShortCutParentContactAvailable = isParentContactAvailable(deviceId, shortcutId);
        boolean isDeviceConnected = isParentDeviceConnected(deviceId);
        boolean isDialFeatureEnabled = isDialFeatureEnabled();
        isEnable = (isDialFeatureEnabled && isDeviceConnected && isShortCutParentContactAvailable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ShortcutId : " + shortcutId + " isShortCutParentContactAvailable : "
                        + isShortCutParentContactAvailable + " isDeviceConnected : "
                        + isDeviceConnected + " isDialFeatureEnabled :" + isDialFeatureEnabled
                        + " isEnable : " + isEnable);
        sLogUtility.info(PhoneHmiLogIds.IS_SHORTCUT_ENABLED_DATA, "Deviceid : " + deviceId
                + " ShortcutId : " + shortcutId + " isEnable : " + isEnable);
        TraceLog.exitLog();
        return isEnable;
    }

    /**
     * @brief Method used recreate a single shortcut view
     * @param id : id of corresponding shortcut
     */
    private void reCreateShortCutView(int id) {
        TraceLog.entryLog();
        FavoriteContactData existingData = mPhoneBookPresenter.getShortcut(Integer.toString(id));
        runSetDisplayNameOnThread(existingData);
        String shortcutId = existingData.getShortcutId();
        if (shortcutId != null && !shortcutId.isEmpty()) {
            setDisplayName(existingData);
            boolean isEnable = isShortCutEnabled(existingData.getDeviceId(), Integer.toString(id));
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "reCreateShortCutView : " + id + " isEnabled : " + isEnable);
            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_RECREATE_DATA,
                    "ShortcutId : " + id + " isEnabled : " + isEnable);
            updateAppWidget(existingData, isEnable);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.RECREATE_SHORTCUT_DATA_NULL, id);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to format and update the dispay name
     * @param favoriteContactData : FavoriteContactData object containing shortcut informations
     */
    private void setDisplayName(FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        String name;
        //fetch contact entry directly from database.
        ContactEntry selectedContact = mPhoneBookPresenter
                .getContactEntryForShortcut(favoriteContactData.getDeviceId(), favoriteContactData.getContactNumber());
        if (selectedContact != null) {
            String contactName = selectedContact.getContactName().getDisplayName();
            if (contactName != null && contactName.isEmpty()) {
                contactName = selectedContact.getContactName().getGivenName() + " "
                        + selectedContact.getContactName().getFamilyName();
            } else {
                //Do Nothing
            }
            name = PhoneUtilities.getContactNameFromRegion(
                    mPhoneBookPresenter.getMarketArea(), contactName);
            //CACDF-151308: To fix the issue of contact name updating dynamically
            // when the shortcut contact number is used as shortcut name. The issue
            // occurred because the mCountryCode is always returned as -1 here.
            if (mCountryCode == PhoneHmiConstants.CUSTOM_VARIANT_COUNTRY_CODE) {
                mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
            }
            if (name != null && name.trim().length() == PhoneHmiConstants.START_POSITION
                    && favoriteContactData.getContactNumber() != null) {
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                        favoriteContactData.getContactNumber());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Name not found for " + name);
            } else if (name != null && Pattern.matches(PhoneHmiConstants.REGX_VALID_PHONE_NUMBER, name)) {
                /*To handle device specific number formatting issue regarding CACDF-61953
                 * if a number comes in name field of ContactEntry is formatted here*/
                name = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, name);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_HMI_PH_SHORTCUT_MANAGER_CONTACT_NAME,
                        name, Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setDisplayName "
                        + "name formatted" + name);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DisplayName" + name);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DisplayName updated" + name);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.SHORTCUT_DISPLAY_NAME_UPDATED,
                    "DisplayName : " + name, Log.INFO);
            favoriteContactData.setDisplayName(name);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used find dial Feature enable or not,if there is two active calls dial feature is disabled
     * @return boolean : Which indicate the status of dial feature
     */
    private boolean isDialFeatureEnabled() {
        TraceLog.entryLog();
        boolean isDialFeatureEnabled = mCallDetailsPresenter.isDialFeatureEnable();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "isDialFeatureEnabled : " + isDialFeatureEnabled);
        sLogUtility.info(PhoneHmiLogIds.DIAL_FEATURE_STATUS,
                isDialFeatureEnabled);
        return isDialFeatureEnabled;
    }

    /**
     * @brief Method used find the specific device connected or not
     * @return boolean : which indicate the status of device connected
     */
    private boolean isParentDeviceConnected(String deviceId) {
        boolean isDeviceConnected = false;
        List<DeviceData> deviceList = mDeviceDetailsPresenter
                .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        for (DeviceData devicedata : deviceList) {
            if (devicedata != null && devicedata.getDeviceId() != null
                    && devicedata.getDeviceId().equals(deviceId)) {
                isDeviceConnected = true;
                break;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DeviceId : " + deviceId + " Connected : " + isDeviceConnected);
        sLogUtility.info(PhoneHmiLogIds.PARENT_DEVICE_CONNECTED,
                "DeviceId : " + deviceId + " Connected : " + isDeviceConnected);
        return isDeviceConnected;
    }

    /**
     * @brief Method used to find the specific shortcut is available in db or not
     * @return boolean : Which indicate the status of device connected
     */
    private boolean isParentContactAvailable(String deviceId, String shortcutId) {
        TraceLog.entryLog();
        boolean isShortCutParentContactAvailable = false;
        List<FavoriteContactData> shortcutList = mPhoneBookPresenter
                .getShortcutContacts(deviceId);
        for (FavoriteContactData favoriteContactData : shortcutList) {
            if (favoriteContactData.getShortcutId().equals(shortcutId)) {
                isShortCutParentContactAvailable = true;
                break;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "DeviceId : " + deviceId + " short_cut_id : "
                        + shortcutId + " isShortCutParentContactAvailable : " + isShortCutParentContactAvailable);
        sLogUtility.info(PhoneHmiLogIds.PARENT_CONTACT_AVAILABLE_STATUS,
                "DeviceId : " + deviceId + " short_cut_id : "
                        + shortcutId + " isShortCutParentContactAvailable : " + isShortCutParentContactAvailable);
        TraceLog.exitLog();
        return isShortCutParentContactAvailable;
    }

    /**
     * @brief Method will trigger when device connected
     * @param deviceId : specific device Id
     */
    public void onDeviceConnected(String deviceId) {
        TraceLog.entryLog();
        //A single handler thread is used to call the database handling method
        // to avoid exception created by multiple threads trying to access a method at the same time.
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                //check if the parent call is from outside of Phone Application then no need to execute
                if (sProcessId != android.os.Process.myPid()) {
                    sLogUtility.info(PhoneHmiLogIds.DEVICE_CONNECTED_PROCESS_ID_DIFFERENT,
                            "current process id : " + sProcessId + "new process id : "
                                    + android.os.Process.myPid());
                    return;
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceId :" + deviceId + " Connected");
                sLogUtility.info(PhoneHmiLogIds.SHORTCUT_MANAGER_DEVICE_CONNECTED, deviceId);
                if (getDbDecryptionStatus() && getPersonalAccountServiceStatus() && getPersonalAccountSyncStatus()) {
                    boolean isFirstDeviceConnected = isFirstDeviceConnected();
                    List<FavoriteContactData> shortcutList = new ArrayList<>();
                    if (isFirstDeviceConnected) {
                        //if the first device is connected update all shortcut data
                        List<DeviceData> pairedDeviceList = getPairedDeviceList();
                        if (pairedDeviceList != null && pairedDeviceList.size() != PhoneHmiConstants.CONSTANT_ZERO) {
                            for (int i = PhoneHmiConstants.CONSTANT_ZERO; i < pairedDeviceList.size(); i++) {
                                List<FavoriteContactData> shortcutListTemp = mPhoneBookPresenter
                                        .getShortcutContacts(pairedDeviceList.get(i).getDeviceId());
                                if (shortcutListTemp != null && shortcutListTemp.size() > PhoneHmiConstants
                                        .CONSTANT_ZERO) {
                                    shortcutList.addAll(shortcutListTemp);
                                }

                            }
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "Shortcut for all connected devices(onDeviceConnected) :" + shortcutList);
                        } else {
                            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_MGR_DEVICE_CONNECTED_PAIRED_DEVICE_LIST_NULL);
                        }
                    } else {
                        shortcutList = mPhoneBookPresenter
                                .getShortcutContacts(deviceId);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Shortcut for active device(onDeviceConnected) :" + shortcutList);
                        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_MGR_DEVICE_CONNECTED_ACTIVE_DEVICE_SHORTCUT_LIST);
                    }
                    if (shortcutList != null && !shortcutList.isEmpty()) {
                        for (FavoriteContactData favoriteContactData : shortcutList) {
                            if (getContext() != null) {
                                enableOrDisableShortcut(false, favoriteContactData);
                            } else {
                                sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_MANAGER_CONTEXT_NULL);
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "shortcutList is null");
                    }
                }
            }
        };
        mWorkerThreadHandler.post(runnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method will trigger when device disconnected
     * @param deviceId : specific device Id
     */
    public void onDeviceDisconnected(String deviceId) {
        TraceLog.entryLog();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                //check if the parent call is from outside of Phone Application then no need to execute
                if (sProcessId != android.os.Process.myPid()) {
                    sLogUtility.info(PhoneHmiLogIds.DEVICE_DISCONNECTED_PROCESS_ID_DIFFERENT,
                            "current process id : " + sProcessId + "new process id : "
                                    + android.os.Process.myPid());
                    return;
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DeviceId :" + deviceId + " Disconnected");
                sLogUtility.info(PhoneHmiLogIds.SHORTCUT_MANAGER_DEVICE_DISCONNECTED, deviceId);
                if (getDbDecryptionStatus() && getPersonalAccountServiceStatus() && getPersonalAccountSyncStatus()) {
                    boolean isLastDeviceDisconnected = isLastDeviceDisconnected();
                    List<FavoriteContactData> shortcutList = new ArrayList<>();
                    if (isLastDeviceDisconnected) {
                        List<DeviceData> pairedDeviceList = getPairedDeviceList();
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Paired list " + pairedDeviceList);
                        for (int i = PhoneHmiConstants.CONSTANT_ZERO; i < pairedDeviceList.size(); i++) {
                            List<FavoriteContactData> shortcutListTemp = mPhoneBookPresenter
                                    .getShortcutContacts(pairedDeviceList.get(i).getDeviceId());
                            if (shortcutListTemp != null && shortcutListTemp.size() > PhoneHmiConstants.CONSTANT_ZERO) {
                                shortcutList.addAll(shortcutListTemp);
                            } else {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "Shortcut list empty for " + deviceId);
                            }

                        }
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Shortcut for all connected devices :" + shortcutList);
                    } else {
                        shortcutList = mPhoneBookPresenter
                                .getShortcutContacts(deviceId);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Shortcut for active device :" + shortcutList);
                        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_MGR_DEVICE_DISCONNECTED_ACTIVE_DEVICE_SHORTCUT_LIST);
                    }
                    if (shortcutList != null && !shortcutList.isEmpty()) {
                        for (FavoriteContactData favoriteContactData : shortcutList) {
                            if (getContext() != null) {
                                enableOrDisableShortcut(false, favoriteContactData);
                            } else {
                                sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_MANAGER_CONTEXT_NULL);
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "shortcutList is null");
                    }
                }
            }
        };
        mWorkerThreadHandler.post(runnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get whether first device connected to HU
     * @return boolean which indicates whwther the first device connected
     */
    private boolean isFirstDeviceConnected() {
        TraceLog.entryLog();
        List<DeviceData> connectedDeviceList = mDeviceDetailsPresenter.getConnectedDevices(DeviceConstants
                .PROFILE_HFP);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "FirstDevice_ConnectedDeviceList" + connectedDeviceList);
        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_MGR_FIRST_DEVICE_CONNECTED);
        boolean isConnected;
        if (connectedDeviceList != null && connectedDeviceList.size() == PhoneHmiConstants.CONSTANT_ONE) {
            isConnected = true;
        } else {
            isConnected = false;
        }
        TraceLog.exitLog();
        return isConnected;
    }

    /**
     * @brief Method used to get whether last device disconnected from HU
     * @return boolean which indicates whwther the last device disconnected
     */
    private boolean isLastDeviceDisconnected() {
        TraceLog.entryLog();
        List<DeviceData> connectedDeviceList = mDeviceDetailsPresenter.getConnectedDevices(DeviceConstants.PROFILE_HFP);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Last_Device_ConnectedDeviceList" + connectedDeviceList);
        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_MGR_FIRST_DEVICE_DISCONNECTED);
        boolean isDisconnected;
        if (connectedDeviceList == null || connectedDeviceList.size() == PhoneHmiConstants.CONSTANT_ZERO) {
            isDisconnected = true;
        } else {
            isDisconnected = false;
        }
        TraceLog.exitLog();
        return isDisconnected;
    }

    /**
     * @brief Method will trigger when PhoneBook Downloaded
     * @param deviceId : specific device Id
     */
    public void onContactListDownloadComplete(String deviceId) {
        TraceLog.entryLog();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                //check if the parent call is from outside of Phone Application then no need to execute
                if (sProcessId != android.os.Process.myPid()) {
                    sLogUtility.info(PhoneHmiLogIds.CONTACT_DOWNLOADED_PROCESS_ID_DIFFERENT,
                            "current process id : " + sProcessId + "new process id : "
                                    + android.os.Process.myPid());
                    return;
                }
                if (getDbDecryptionStatus() && getPersonalAccountServiceStatus() && getPersonalAccountSyncStatus()) {
                    List<FavoriteContactData> shortcutList = mPhoneBookPresenter
                            .getShortcutContacts(deviceId);
                    if (getContext() != null) {
                        if (shortcutList != null && shortcutList.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                            for (FavoriteContactData favoriteContactData : shortcutList) {
                                String shortcutId = favoriteContactData.getShortcutId();
                                if (shortcutId != null && !shortcutId.isEmpty()) {
                                    runSetDisplayNameOnThread(favoriteContactData);
                                    setDisplayName(favoriteContactData);
                                    boolean isEnable = isShortCutEnabled(deviceId, favoriteContactData.getShortcutId());
                                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Name : "
                                            + favoriteContactData.getDisplayName());
                                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isEnable : " + isEnable);
                                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.CONTACTS_DOWNLOADED_SHORTCUT_DATA,
                                            "Name : " + favoriteContactData.getDisplayName()
                                                    + " isEnable : " + isEnable, Log.INFO);
                                    updateAppWidget(favoriteContactData, isEnable);
                                } else {
                                    sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_DATA_NULL);
                                }
                            }
                        }
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_MANAGER_CONTEXT_NULL);
                    }
                }
            }
        };
        mWorkerThreadHandler.post(runnable);
    }

    /**
     * @brief Method will trigger while call status changed
     * @param allCallsList : List of call data
     */
    public void onCallStatusChanged(List<CallData> allCallsList) {
        TraceLog.entryLog();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                //check if the parent call is from outside of Phone Application then no need to execute
                if (sProcessId != android.os.Process.myPid()) {
                    sLogUtility.info(PhoneHmiLogIds.CALL_STATUS_PROCESS_ID_DIFFERENT,
                            "current process id : " + sProcessId + "new process id : "
                                    + android.os.Process.myPid());
                    return;
                }
                boolean conferenceCallTerminated = false;
                if (allCallsList != null && !allCallsList.isEmpty()) {
                    for (CallData callData : allCallsList) {
                        if (callData != null) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "onCallStatusChanged :" + callData.toString());
                            //CACDF-159031: CALL_STATE_INCOMING is also added, to the switch
                            //  for disabling the shortcut on incoming call
                            switch (callData.getCallStatus()) {
                                case CallData.CALL_STATE_ACTIVE:
                                case CallData.CALL_STATE_INCOMING:
                                case CallData.CALL_STATE_DIALING:
                                case CallData.CALL_STATE_HOLD:
                                case CallData.CALL_STATE_TERMINATED:
                                    if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                                            && callData.getIsConference()) {
                                        conferenceCallTerminated = true;
                                    }
                                    if (getDbDecryptionStatus() && getPersonalAccountServiceStatus()
                                            && getPersonalAccountSyncStatus()) {
                                        //if conference call terminated we need to update the
                                        //shortcuts of pbap connected device with enabled status as true.
                                        enableOrDisableAllShortcuts(conferenceCallTerminated);
                                    }
                                    break;
                                default:
                                    break;
                            }
                        }
                    }
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_MANAGER_CALL_LIST_NULL);
                }
            }
        };
        mWorkerThreadHandler.post(runnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check whether any device is connected
     * @return boolean which indicates if any device is connected.
     */
    private boolean isAnyDeviceConnected() {
        TraceLog.entryLog();
        List<DeviceData> connectedDeviceList = mDeviceDetailsPresenter.getConnectedDevices(DeviceConstants
                .PROFILE_HFP);
        boolean isDeviceConnected;
        if (connectedDeviceList != null && connectedDeviceList.size() > PhoneHmiConstants.CONSTANT_ZERO) {
            isDeviceConnected = true;
        } else {
            isDeviceConnected = false;
        }
        TraceLog.exitLog();
        return isDeviceConnected;
    }

    /**
     * @brief Method used to check whether any device is paired
     * @return list which has paired device details
     */
    private List<DeviceData> getPairedDeviceList() {
        return mDeviceDetailsPresenter.getPairedDeviceList();
    }

    /**
     * @brief Method used to Enable or Disable all shortcuts
     * @param isConferenceCallTerminated : conference call terminatted status
     */
    private void enableOrDisableAllShortcuts(boolean isConferenceCallTerminated) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.CONFERENCE_CALL_TERMINATTED_STATUS,
                isConferenceCallTerminated);
        List<DeviceData> deviceList = mDeviceDetailsPresenter
                .getConnectedDevices(PhoneHmiConstants.KEY_PBAP_PROFILE);
        if (deviceList != null) {
            for (DeviceData deviceData : deviceList) {
                if (deviceData != null) {
                    List<FavoriteContactData> shortcutList = mPhoneBookPresenter
                            .getShortcutContacts(deviceData.getDeviceId());
                    if (shortcutList != null && !shortcutList.isEmpty()) {
                        for (FavoriteContactData favoriteContactData : shortcutList) {
                            boolean isEnable = isConferenceCallTerminated
                                    || mCallDetailsPresenter.isDialFeatureEnable();
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "Name :" + favoriteContactData.getDisplayName()
                                            + " isEnable : " + isEnable);
                            PhoneUtilities.logPrivateData(PhoneHmiLogIds.ENABLE_OR_DISABLE_SHORTCUT,
                                    "Name :" + favoriteContactData.getDisplayName()
                                            + " isEnable : " + isEnable, Log.INFO);
                            if (getContext() != null) {
                                enableOrDisableShortcut(isEnable, favoriteContactData);
                            } else {
                                sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_MANAGER_CONTEXT_NULL);
                            }
                        }
                    }
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_MANAGER_DEVICE_LIST_NULL);
        }
    }

    /**
     * @brief method will show the loading view for specific shortcut.
     * @param shortcutIds : shortcut ids for showing load screen
     */
    private void showLoadingShortcut(int[] shortcutIds) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "showLoadingShortcut for :"
                + Arrays.toString(shortcutIds));
        sLogUtility.info(PhoneHmiLogIds.SHOW_LOADING_VIEW, Arrays.toString(shortcutIds));
        for (int id : shortcutIds) {
            //if data corrupted for specific shortcut then no need to update loading view.
            //Once dbdecryption completed it will be deleted from local by processPendingRecreation
            boolean isDataCorrupted = (mAppWidgetManager.getAppWidgetInfo(id) == null);
            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_DATA_CORRUPTED, id);
            if (!isDataCorrupted) {
                Bundle bundle = new Bundle();
                bundle.putBoolean(PhoneHmiConstants.EXTRA_EXTERNAL_UPDATE, false);
                // CACDF-79782 : Set "is_updated" flag to true when a provider updates a shortcut.
                bundle.putBoolean(PhoneHmiConstants.EXTRA_SHORTCUT_IS_UPDATED, true);
                mAppWidgetManager.updateAppWidgetOptions(id, bundle);
                mAppWidgetManager.updateAppWidget(id, mLoadingView);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "loading view updated :" + id);
                sLogUtility.info(PhoneHmiLogIds.SHOW_LOADING_VIEW_FOR_SHORTCUT, id);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method will trigger while db decryption completed (after ignition cycle).
     * @param decryptionStatus : Represents the decryption status. (TRUE -> success FALSE -> failed)
     */
    public void onDbDecryptionCompleted(boolean decryptionStatus) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PSM_DB_DECRYPTION_STATUS, decryptionStatus);
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                //CACDF-143373: To delete shortcut on dbdecryption fail
                if (!decryptionStatus) {
                    //This will execute when the db decryption is failed due to key exception
                    //If decryption fails due to exception then the request to remove shortcuts
                    //from the platform will be executed
                    //and is not executed after the processId check because sometimes the
                    // processId will remain as -1
                    sLogUtility.warn(PhoneHmiLogIds.PSM_DB_DECRYPTION_FAILURE);
                    deleteShortcutsOnDecryptionFailure();
                    return;
                } else {
                    if (mWidgetIdForDeletionOnFailure.size() > PhoneHmiConstants.CONSTANT_ZERO) {
                        mWidgetIdForDeletionOnFailure.clear();
                    }
                    sLogUtility.warn(PhoneHmiLogIds.PSM_DB_DECRYPTION_SUCCESS);
                }

                //check if the parent call is from outside of Phone Application then no need to execute
                if (sProcessId != android.os.Process.myPid()) {
                    sLogUtility.info(PhoneHmiLogIds.DB_DECRYPTION_PROCESS_ID_DIFFERENT,
                            "current process id : " + sProcessId + "new process id : "
                                    + android.os.Process.myPid());
                    return;
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Db decryption completed");
                sLogUtility.info(PhoneHmiLogIds.DB_DECRYPTION_COMPLETED);
                //After db decryption sync the db with personal data
                if (getPersonalAccountServiceStatus() && mPersonalAccountDataDownloaded
                        && getDbDecryptionStatus()) {
                    syncPersonalAccountData();
                    //if there is any recreation of shortcuts are pending due to
                    //non completion of DB decryption, process the same
                    processPendingRecreation();
                    processPendingDeletion();
                    processPendingUpdation();
                    refreshShortcuts();
                }
            }
        };
        mWorkerThreadHandler.post(runnable);
        TraceLog.exitLog();
    }

    /**
     * @brief method to delete the shortcut from platform on decryption fail
     */
    private void deleteShortcutsOnDecryptionFailure() {
        if (mWidgetIdForDeletionOnFailure.size() > PhoneHmiConstants.CONSTANT_ZERO) {
            sLogUtility.info(PhoneHmiLogIds.SC_FOR_DELETION_ON_DECRYPT_FAIL, mWidgetIdForDeletionOnFailure.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "deleting widget ids : " + mWidgetIdForDeletionOnFailure.toString());
            deleteShortCutsFromAppWidget(mWidgetIdForDeletionOnFailure, true);
            if (mWidgetIdForRecreation.size() > PhoneHmiConstants.CONSTANT_ZERO) {
                mWidgetIdForRecreation.clear();
            }
            mWidgetIdForDeletionOnFailure.clear();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.WIDGET_ID_FOR_RECREATION_EMPTY);
        }
    }

    /**
     * @brief method used to refresh all shortcuts after db sync.
     */
    private void refreshShortcuts() {
        TraceLog.entryLog();
        ArrayList<FavoriteContactData> personalAccountData
                = mPersonalAccountPresenter.getPersonalAccountShortcutData();
        ArrayList<Integer> shortcutsForRefresh = new ArrayList<>();
        for (FavoriteContactData favoriteContactData : personalAccountData) {
            shortcutsForRefresh.add(Integer.parseInt(favoriteContactData.getShortcutId()));
        }
        if (shortcutsForRefresh.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            sLogUtility.info(PhoneHmiLogIds.REFRESH_SHORTCUTS, shortcutsForRefresh.toString());
            updateShortCuts(shortcutsForRefresh.stream().mapToInt(Integer::intValue).toArray());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to update all shortcuts part of paired list changed if any pending .
     */
    private void processPendingUpdation() {
        TraceLog.entryLog();
        if (mUpdateAllShortcutPending) {
            mUpdateAllShortcutPending = false;
            updateAllShortcuts();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method will process the recreation of shortcuts if there is any.
     */
    private void processPendingRecreation() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mRecreationPending : " + mRecreationPending);
        sLogUtility.info(PhoneHmiLogIds.RECREATION_PENDING_STATUS, mRecreationPending);
        List<Integer> widgetIds = new ArrayList<>();
        //check if recreation of shortcut is pending,
        //then need to process the same
        if (mRecreationPending) {
            if (mWidgetIdForRecreation != null
                    && mWidgetIdForRecreation.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (getContext() != null) {
                    //avoid data duplication
                    widgetIds = new ArrayList<>(mWidgetIdForRecreation);
                    sLogUtility.info(PhoneHmiLogIds.WIDGET_IDS_FOR_RECREATION, widgetIds.toString());
                    updateShortCuts(widgetIds.stream().mapToInt(Integer::intValue).toArray());
                    mRecreationPending = false;
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_MANAGER_CONTEXT_NULL);
                }
                //check all pending recreation completed or not.
                // Because due to timing shortcut may be added in mWidgetIdForRecreation after generating widgetIds
                if (widgetIds.size() > PhoneHmiConstants.CONSTANT_ZERO) {
                    ArrayList<Integer> recreationIds = new ArrayList<>(mWidgetIdForRecreation);
                    ArrayList<Integer> recreationPendingIds = new ArrayList<>();
                    for (int i = PhoneHmiConstants.CONSTANT_ZERO; i < recreationIds.size(); i++) {
                        if (!widgetIds.contains(recreationIds.get(i))) {
                            recreationPendingIds.add(recreationIds.get(i));
                        }
                    }
                    if (recreationPendingIds.size() > PhoneHmiConstants.CONSTANT_ZERO) {
                        sLogUtility.info(PhoneHmiLogIds.PROCESS_PENDING_RECREATION_FINAL,
                                recreationPendingIds.toString());
                        updateShortCuts(recreationPendingIds.stream().mapToInt(Integer::intValue).toArray());
                    }
                }
                mWidgetIdForRecreation = new LinkedHashSet<>();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method will process the deletion of shortcuts if there is any.
     */
    private void processPendingDeletion() {
        TraceLog.entryLog();
        //check if deletion of shortcut is pending,
        //then need to process the same
        if (mDeletionPending) {
            if (mWidgetIdForDeletion != null
                    && mWidgetIdForDeletion.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
                if (getContext() != null) {
                    //avoid data duplication
                    List<Integer> widgetIds = new ArrayList<>(mWidgetIdForDeletion);
                    sLogUtility.info(PhoneHmiLogIds.WIDGET_ITDS_FOR_DELETION, widgetIds.toString());
                    deleteShortCuts(widgetIds.stream().mapToInt(Integer::intValue).toArray());
                    mDeletionPending = false;
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_MANAGER_CONTEXT_NULL);
                }
                mWidgetIdForDeletion = new LinkedHashSet<>();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the DB decryption completetion status
     * @return boolean : return true if DB decryption completed
     */
    private boolean getDbDecryptionStatus() {
        TraceLog.entryLog();
        boolean dbDecryptionCompleted = mPhoneBookPresenter.getDbDecryptionStatus();
        sLogUtility.info(PhoneHmiLogIds.DB_DECRYPTION_STATUS, dbDecryptionCompleted);
        TraceLog.exitLog();
        return dbDecryptionCompleted;
    }

    /**
     * @brief Method to check if edit mode is enabled.
     * @param shortcutId : reperesent the shortcut id
     * @return boolean : return true if it is edit mode.
     */
    private boolean isInEditMode(int shortcutId) {
        TraceLog.entryLog();
        Bundle bundle = mAppWidgetManager.getAppWidgetOptions(shortcutId);
        boolean isEditMode = false;
        if (bundle != null) {
            isEditMode = bundle.getBoolean(PhoneHmiConstants.EXTRA_EDIT_MODE);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isInEditMode: " + isEditMode);
        sLogUtility.info(PhoneHmiLogIds.PHONE_SHORTCUT_MANAGER_IS_EDITMODE, isEditMode);
        TraceLog.exitLog();
        return isEditMode;
    }

    /**
     * @brief Method used to initialize context.
     * @param context : Application context.
     */
    public void initialize(Context context) {
        TraceLog.entryLog();
        if (context != null) {
            mAppWidgetManager = AppWidgetManager.getInstance(context);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform edit mode shortcut updates.
     * @param appWidgetIds : appwidgetIds.
     */
    public void onAppWidgetOptionsChanged(int[] appWidgetIds) {
        TraceLog.entryLog();
        updateShortCuts(appWidgetIds);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify paired device details change.
     */
    public void onPairedListChanged() {
        TraceLog.entryLog();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                //check if the parent call is from outside of Phone Application then no need to execute
                if (sProcessId != android.os.Process.myPid()) {
                    sLogUtility.info(PhoneHmiLogIds.PAIRED_LIST_CHANGED_PROCESS_ID_DIFFERENT,
                            "current process id : " + sProcessId + "new process id : "
                                    + android.os.Process.myPid());
                    return;
                }
                if (getDbDecryptionStatus() && getPersonalAccountServiceStatus() && getPersonalAccountSyncStatus()) {
                    updateAllShortcuts();
                } else {
                    mUpdateAllShortcutPending = true;
                }
            }
        };
        mWorkerThreadHandler.post(runnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update all shortcuts of specific provider.
     */
    private synchronized void updateAllShortcuts() {
        TraceLog.entryLog();
        if (getContext() != null && mAppWidgetManager != null) {
            ArrayList<FavoriteContactData> personalAccountData
                    = mPersonalAccountPresenter.getPersonalAccountShortcutData();
            ArrayList<Integer> availableShortcutData = new ArrayList<>();
            Map<String, DeviceData> pairedDeviceListMap = mDeviceDetailsPresenter.getPairedDevicesListMap();
            List<DeviceData> pairedDeviceList = new ArrayList<>();
            if (pairedDeviceListMap != null) {
                pairedDeviceList = new ArrayList<>(pairedDeviceListMap.values());
            }
            if (pairedDeviceList.size() != PhoneHmiConstants.CONSTANT_ZERO) {
                ArrayList<String> deviceIds = new ArrayList<>();
                for (DeviceData deviceData : pairedDeviceList) {
                    deviceIds.add(deviceData.getDeviceId());
                }
                for (FavoriteContactData favoriteContactData : new ArrayList<>(personalAccountData)) {
                    //Update to shortcut based on personal account data comparison
                    if (deviceIds.contains(favoriteContactData.getDeviceId())) {
                        availableShortcutData.add(Integer.parseInt(favoriteContactData.getShortcutId()));
                    } else {
                        updateShortcutToProfile(Integer.parseInt(favoriteContactData.getShortcutId()), false, null);
                    }
                }
            }
            sLogUtility.info(PhoneHmiLogIds.SHORTCUT_MANAGER_UPDATE_ALL_SHORTCUTS, availableShortcutData.toString());
            updateShortCuts(availableShortcutData.stream().mapToInt(Integer::intValue).toArray());
        } else {
            sLogUtility.warn(PhoneHmiLogIds.SHORTCUT_MANAGER_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to provide  context.
     * @return Context : Application context
     */
    private Context getContext() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return PhoneHmiApplication.getInstance();
    }

    /**
     * @brief Method used update the processId.
     */
    public void initialiseProcessId() {
        TraceLog.entryLog();
        sProcessId = android.os.Process.myPid();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for updating edited shortcut data to profile.
     * @param favoriteContactDataList : represents list the shortcut data to update
     */
    public void updateEditedShortcutsToProfile(ArrayList<FavoriteContactData> favoriteContactDataList) {
        TraceLog.entryLog();
        if (mPersonalAccountPresenter != null) {
            favoriteContactDataList.forEach(shortcut -> {
                mPersonalAccountPresenter.updateShortcut(Integer.parseInt(shortcut.getShortcutId()), true, shortcut);
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used update shortcut data to profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @param isAdd : represents need to add/remove data from profile
     * @param favoriteContactData : represents the shortcut data
     */
    private void updateShortcutToProfile(int shortcutId, boolean isAdd,
                                         FavoriteContactData favoriteContactData) {
        if (mPersonalAccountPresenter != null) {
            mPersonalAccountPresenter.updateShortcut(shortcutId, isAdd, favoriteContactData);
        }
    }

    /**
     * @brief This method is used update shortcut widget size to profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @param isAdd : represents need to add/remove data from profile
     * @param size : represents the widget size
     */
    private void updateShortcutSizeToProfile(int shortcutId, boolean isAdd,
                                             String size) {
        if (mPersonalAccountPresenter != null) {
            mPersonalAccountPresenter.updateWidgetSize(shortcutId, isAdd, size);
        }
    }

    /**
     * @brief Method to getPersonalAccountServiceConnected status
     * @return boolean : Personal account service connected status
     */
    private boolean getPersonalAccountServiceStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPersonalAccountServiceInterface.getPersonalAccountServiceConnected();
    }

    /**
     * @brief Method will trigger once profile account connected
     */
    public void onPersonalAccountConnected() {
        TraceLog.entryLog();
        Runnable runnable = () -> {
            //check if the parent call is from outside of Phone Application then no need to execute
            if (sProcessId != android.os.Process.myPid()) {
                return;
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Personal account connected");
            //sync data if db decryption status completed
            if (getDbDecryptionStatus() && getPersonalAccountSyncStatus()) {
                //if there is any recreation of shortcuts are pending due to
                //non completion personal account up, process the same
                processPendingRecreation();
                processPendingDeletion();
                processPendingUpdation();
                refreshShortcuts();
            }
        };
        mWorkerThreadHandler.post(runnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method will trigger once profile account changed
     */
    public void onPersonalAccountChanged() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PROFILE_ACCOUNT_CHANGED);
        //check if the parent call is from outside of Phone Application then no need to execute
        if (sProcessId != android.os.Process.myPid()) {
            return;
        }
        clearTasks();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to sync profile shortcut data to local db
     */
    private void syncPersonalAccountData() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.SYNC_PERSONAL_ACCOUNT_DATA);
        mPersonalAccountSyncStatus = false;
        ArrayList<FavoriteContactData> mPersonalAccountDatas =
                mPersonalAccountPresenter.getPersonalAccountShortcutData();
        dataSync(mPersonalAccountDatas);
        mPersonalAccountSyncStatus = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to sync profile shortcut data to local db
     * @param mPersonalAccountData : shortcut list retrieved from profile
     */
    private void dataSync(ArrayList<FavoriteContactData> mPersonalAccountData) {
        TraceLog.entryLog();
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.DATA_SYNC,
                "mPersonalAccountData: " + mPersonalAccountData.toString(), Log.INFO);
        mPhoneBookPresenter.removeAllShortcuts();
        ArrayList<String> shortcutIdsForDeletion = new ArrayList<>();
        ArrayList<FavoriteContactData> shortcutIdsForRecreation = new ArrayList<>();
        for (FavoriteContactData shortcutData : mPersonalAccountData) {
            //update with latest available datas
            boolean isValidContact = mPhoneBookPresenter.isValidShortcut(shortcutData.getDeviceId(),
                    shortcutData.getContactId());
            sLogUtility.info(PhoneHmiLogIds.VALID_CONTACT, isValidContact + " " + shortcutData.getDeviceId()
                    + " " + shortcutData.getContactId());
            if (!isValidContact) {
                //delete specific shortcut from platform and profile
                shortcutIdsForDeletion.add(shortcutData.getShortcutId());
            } else {
                shortcutIdsForRecreation.add(shortcutData);
            }
        }
        if (shortcutIdsForDeletion.size() > PhoneHmiConstants.CONSTANT_ZERO
                && getDbDecryptionStatus()) {
            sLogUtility.info(PhoneHmiLogIds.SC_FOR_DELETION, shortcutIdsForDeletion.toString());
            deleteShortCutsFromAppWidget(shortcutIdsForDeletion, false);
        }

        if (shortcutIdsForRecreation.size() > PhoneHmiConstants.CONSTANT_ZERO
                && getDbDecryptionStatus()) {
            sLogUtility.info(PhoneHmiLogIds.SC_FOR_RECREATION, shortcutIdsForRecreation.toString());
            mPhoneBookPresenter.addShortcuts(shortcutIdsForRecreation);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear all running task
     */
    private void clearTasks() {
        TraceLog.entryLog();
        mWorkerThreadHandler.removeCallbacksAndMessages(null);
        mDeletionPending = false;
        mRecreationPending = false;
        mUpdateAllShortcutPending = false;
        mWidgetIdForRecreation = new LinkedHashSet<>();
        mWidgetIdForDeletion = new LinkedHashSet<>();
        mPersonalAccountSyncStatus = false;
        mPersonalAccountDataDownloaded = false;
        if (mWidgetIdForDeletionOnFailure.size() > PhoneHmiConstants.CONSTANT_ZERO) {
            mWidgetIdForDeletionOnFailure = new ArrayList<>();
        }
        sLogUtility.info(PhoneHmiLogIds.CLEAR_TASK);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get personal account sync status
     * @return boolean : current sync status
     */
    private boolean getPersonalAccountSyncStatus() {
        TraceLog.entryLog();
        return mPersonalAccountSyncStatus;
    }

    /**
     * @brief Method will trigger once profile data downloaded to HMI
     */
    public void onPersonalAccountDataDownloaded(ArrayList<FavoriteContactData> shortcutData) {
        TraceLog.entryLog();
        PhoneUtilities.logPrivateData(PhoneHmiLogIds.PROFILE_DATA_DOWNLOADED,
                "shortcutData: " + shortcutData.toString(), Log.INFO);
        sLogUtility.info(PhoneHmiLogIds.PROFILE_DATA_DOWNLOADED);
        mPersonalAccountDataDownloaded = true;
        Runnable runnable = () -> {
            //check if the parent call is from outside of Phone Application then no need to execute
            if (sProcessId != android.os.Process.myPid()) {
                return;
            }
            if (getDbDecryptionStatus()) {
                mPersonalAccountSyncStatus = false;
                dataSync(shortcutData);
                mPersonalAccountSyncStatus = true;

                //if there is any recreation of shortcuts are pending perform the same
                processPendingRecreation();
                processPendingDeletion();
                processPendingUpdation();
                refreshShortcuts();

            }
        };
        mWorkerThreadHandler.post(runnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get current process id
     * @return int : current process id
     */
    public int getProcessId() {
        return sProcessId;
    }

    /**
     * @brief Provides the widgetSize information retrieved from AppWidgetOptions bundle.
     *         The bundle may be empty if Launcher didn't update and notify ShortcutProvider.
     *         Usually this happens at HU startup.
     *         In this case we read widgetSize from profile data.
     * @return String :return widget size of specific shortcutid
     */
    private String getWidgetSize(int shortcutId) {
        Bundle bundle = mAppWidgetManager.getAppWidgetOptions(shortcutId);
        return bundle.getString(EXTRA_WIDGET_SIZE, readWidgetSizeFromProfile(shortcutId));
    }

    /**
     * @brief Reads the saved state of widgetSize for a certain ShortcutId.
     *        This mechanism is required to restore WidgetSize after HU reboot.
     * @return String : represents the widget size
     */
    private String readWidgetSizeFromProfile(int shortcutId) {
        String widgetSize = PhoneHmiConstants.STRING_EMPTY;
        if (mPersonalAccountPresenter != null) {
            widgetSize = mPersonalAccountPresenter.readWidgetSizeFromProfile(shortcutId);
        }
        if (widgetSize == null || widgetSize.isEmpty()) {
            widgetSize = WIDGET_SIZE_H50_W50;
        }
        return widgetSize;
    }

    /**
     *  @brief To find the widgetSize for a certain ShortcutId.
     *         This mechanism is required to save WidgetSize before HU reboot
     * @param shortcutId : represents the shortcut id.
     * @return int : represents the layout id.
     */
    private int getShortcutLayoutResId(Integer shortcutId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        boolean isInEditMode = isInEditMode(shortcutId);
        int screenSize = PhoneUtilities.getScreenSize(getContext());
        switch (screenSize) {
            case CommonControlConstants.ScreenSize.SEVEN_INCH:
            case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE_P:
                return isInEditMode ? R.layout.shortcut_layout_edit_phone : R.layout.shortcut_layout_phone;
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                String widgetSize = getWidgetSize(shortcutId);
                updateShortcutSizeToProfile(shortcutId, true, widgetSize);
                //need to change layout here depends on  widget size
                if (widgetSize.equals(WIDGET_SIZE_H50_W50)) {
                    return isInEditMode ? R.layout.shortcut_layout_edit_phone : R.layout.shortcut_25_layout_phone;
                } else {
                    return isInEditMode ? R.layout.shortcut_layout_edit_phone : R.layout.shortcut_layout_phone;
                }
            default:
                return isInEditMode ? R.layout.shortcut_layout_edit : R.layout.shortcut_layout;
        }
    }

    /**
     * @brief Method invoked when driver distraction state changed.
     * @param judgementType : judgement type
     * @param state : judgement state
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        if (getDbDecryptionStatus() && getPersonalAccountServiceStatus() && getPersonalAccountSyncStatus()) {
            //Only shortcut contacts against active phone is fetched, since, other device shortcut
            //are already disabled
            List<FavoriteContactData> shortcutContactList = mPhoneBookPresenter.getShortcutContacts(
                    mDeviceDetailsPresenter.getActivePhone());
            if (shortcutContactList != null && !shortcutContactList.isEmpty()) {
                for (FavoriteContactData favoriteContactData: shortcutContactList) {
                    sLogUtility.info(PhoneHmiLogIds.SM_DD_STATE, state);
                    mDriverDistractionState = state;
                    sLogUtility.info(PhoneHmiLogIds.SM_DRIVER_DISTRACTION_STATUS, mDriverDistractionState);
                    runSetDisplayNameOnThread(favoriteContactData);
                    boolean isEnabled = isShortCutEnabled(favoriteContactData.getDeviceId(),
                            favoriteContactData.getShortcutId());
                    updateAppWidget(favoriteContactData, isEnabled);
                }
            } else {
                sLogUtility.info(PhoneHmiLogIds.SM_SHORTCUT_EMPTY);
            }
        } else {
            sLogUtility.info(PhoneHmiLogIds.SM_DECRYPION_NOT_COMPLETED);
        }
        TraceLog.exitLog();
    }
}
