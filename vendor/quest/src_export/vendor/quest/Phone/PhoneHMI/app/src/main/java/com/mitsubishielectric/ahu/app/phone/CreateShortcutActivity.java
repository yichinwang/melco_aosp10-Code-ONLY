/**
 * @file      CreateShortcutActivity.java
 * @brief     Activity to create phone shortcuts.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone;

import static android.app.Activity.RESULT_OK;

import android.appwidget.AppWidgetManager;
import android.bluetooth.BluetoothProfile;
import android.content.Intent;
import android.os.Bundle;

import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DriverDistractionLockPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.PhoneHMIManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactInfoFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactListFragment;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactListFragmentPortrait;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ContactListFragmentWithConstantSearch;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IPhoneBookView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProfileDetailsView;

import com.mitsubishielectric.ahu.app.phone.presentation.view.ITopActivityChangeListener;

import com.mitsubishielectric.ahu.app.phone.presentation.view.IWidgetEntryActionListener;
import com.mitsubishielectric.ahu.app.phone.presentation.view.SearchInProgressFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;



/**
 * @brief Activity to create phone shortcuts.
 */
public class CreateShortcutActivity extends FragmentActivity implements IPhoneBookView,
        IWidgetEntryActionListener, View.OnClickListener, IProfileDetailsView, ITopActivityChangeListener,
        IDriverDistractionView, IConfigurationChangedListener {

    /**
     * Tags for Fragments
     */
    private static final String TAG_CONTACT_LIST_FRAGMENT = "TAG_CONTACT_LIST_FRAGMENT";

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Presenter instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Presenter instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Instance of PhoneHMIManager.
     */
    private PhoneHMIManager mPhoneHmiManager;

    /**
     * Instance of ContactListFragment
     */
    private ContactListFragment mContactListFragment;

    /**
     * Instance of ContactListFragmentPortrait
     */
    private ContactListFragmentPortrait mContactListFragmentPortrait;


    /**
     * Instance of ContactListFragmentWithConstantSearch
     */
    private ContactListFragmentWithConstantSearch mContactListFragmentWithConstantSearch;

    /**
     *  variable to know the entry point(Shortcut/Widget)
     */
    private String mEntryType;

    /**
     * Instance of SearchInProgressFragment.
     */
    private SearchInProgressFragment mSearchInProgressFragment;

    /**
     * Variable to store the shortCutId
     */
    private int mShortcutId;

    /**
     * Variable to store the search status
     */
    private boolean mSearchStatus;

    /**
     * variable to store active device
     */
    private String mActiveDevice;

    /**
     * variable to store contact list device
     */
    private String mContactListDeviceId;

    /**
     * Instance of IDriverDistractionPresenter.
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    //CACDF-142516: To check prjection status
    /**
     * variable to check whether header click invoked from projection
     */
    private boolean mIsDismissScreenOnProjection;

    //CACDF-153922: To redirect to home page on close icon click
    /**
     * variable to check whether close icon clicked(only in 7 inch)
     */
    private boolean mIsShortcutCloseIconClicked = false;

    /**
     * @brief Default constructor
     */
    public CreateShortcutActivity() {
        mContactListFragment = new ContactListFragment();
        mContactListFragmentPortrait = new ContactListFragmentPortrait();
        mContactListFragmentWithConstantSearch = new ContactListFragmentWithConstantSearch();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Overridden method to handle activity create event
     * @param savedInstanceState : Bundle instance
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mLogUtility.info(PhoneHmiLogIds.PHONE_CREATE_SHORT_CUT_ACTIVITY_ONCREATE_ENTRY);
        setContentView(R.layout.activity_create_shortut);
        mDeviceDetailsPresenter.addTopActivityChangeListener(this);
        mDeviceDetailsPresenter.addConfigChangeListener(this);
        mPhoneBookPresenter.addView(this);
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        mActiveDevice = mDeviceDetailsPresenter.getActivePhone();
        mContactListDeviceId = mActiveDevice;
        //CACDF-142516:To set default value
        mIsDismissScreenOnProjection = false;
        mPhoneHmiManager = PhoneHMIManager.getInstance(getApplicationContext());
        setDefaultView(getIntent());
        //CACDF-142516: To set default value as RESULT_CANCELED
        setResult(RESULT_CANCELED);
        boolean isAppEarlyStarted = false;
        if (mPhoneHmiManager != null) {
            isAppEarlyStarted = mPhoneHmiManager.isAppEarlyStarted();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Shortcut mIsAppEarlyStarted in onStart "
                    + isAppEarlyStarted);
            mLogUtility.info(PhoneHmiLogIds.PHONE_CREATE_SHORT_CUT_ACTIVITY_APP_EARLY_STARTED_ON_START,
                    isAppEarlyStarted);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Shortcut mPhoneHmiManager null");
            mLogUtility.info(PhoneHmiLogIds.PHONE_CREATE_SHORT_CUT_PHONEHMIMANAGER_NULL);
        }
        if (isAppEarlyStarted && getApplicationContext() != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "create Shortcut initialize");
            mLogUtility.info(PhoneHmiLogIds.PHONE_CREATE_SHORT_CUT_INITIALIZE);
            mPhoneFragmentPresenter.initialize(getApplicationContext());
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Shortcut isAppEarlyStarted false or " +
                    "getApplicationContext null");
            mLogUtility.info(PhoneHmiLogIds.PHONE_CREATE_SHORTCUT_ISAPPEARLY_STARTED_FALSE_OR_CONTEXT_NULL);
        }
    }

    /**
     * @brief Life cycle method onResume.
     */
    @Override
    protected void onResume() {
        super.onResume();
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.registerForTuneKnobEvents(true);
        }
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setShortcutActivityStatus(true);
            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_ON_RESUME_REGISTER_TUNE_KNOB_SCROLL,
                    "CreateShortcutActivity registerTuneScrollKnobKey");
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CSA_OR_MPHN_FRGMNT_PRSNTR_NULL);
        }
        setDefaultView(getIntent());
        handleSystemMenuStatusBarVisibility();
        TraceLog.exitLog();
    }

    /**
     * @brief Life cycle method onStart.
     */
    @Override
    protected void onStart() {
        super.onStart();
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_START_ENTRY);
        // CACDF-126355 : Driver distartcion handled only for shortcut and not for favorite.
        // if vehicle comes to motion then we are preventing user from futher shortcut addition proceedure.
        if (mEntryType != null && mEntryType.equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY)) {
            if (mDriverDistractionPresenter != null && mDriverDistractionPresenter.getDdState()
                    != PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
                mDriverDistractionPresenter.addDdStateChangeListener(this);
            } else {
                mLogUtility.info(PhoneHmiLogIds.DRIVER_DISTRACTION_STATE_RESTRICTED);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DD state restricted");
                finish();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Life cycle method onStop.
     */
    @Override
    protected void onStop() {
        super.onStop();
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_STOP_ENTRY);
        if (mEntryType != null && mEntryType.equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY)) {
            mDriverDistractionPresenter.removeDdStateChangeListener(this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set default view based on connected devices
     * @param intent : Received intent.
     */
    private void setDefaultView(Intent intent) {
        FrameLayout frameLayout = findViewById(R.id.frame_layout_shortcut_content_parent);
        TextView textView = findViewById(R.id.text_view_no_devices);
        LinearLayout linearLayout = findViewById(R.id.linear_layout_no_devices_parent);
        ImageButton imageButtonBack = findViewById(R.id.image_button_activity_back);
        RelativeLayout relativeLayoutBack = findViewById(R.id.relative_layout_back_button);
        if (mDeviceDetailsPresenter != null && mDeviceDetailsPresenter
                .getConnectedDeviceCount(PhoneHmiConstants.KEY_HFP_PROFILE)
                > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            //Connected devices greater than 0
            frameLayout.setVisibility(View.VISIBLE);
            linearLayout.setVisibility(View.GONE);
            setEntryType(intent);

        } else {
            //No devices connected
            if (imageButtonBack != null) {
                imageButtonBack.setImageDrawable(PhoneUtilities.getDrawableResource(this,
                        PhoneDrawableConstants.NavigationKey.IC_BACK));
                if (relativeLayoutBack != null) {
                    relativeLayoutBack.setOnClickListener(this);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_RELATIVELAYOUTBACK_NULL);
                }
            }
            frameLayout.setVisibility(View.GONE);
            linearLayout.setVisibility(View.VISIBLE);
            textView.setText(PhoneUtilities.getResourceString(this,
                    PhoneStringConstants.MakeACallShortcut.NO_DEVICES_TEXT));
        }
    }

    /**
     * @brief Method to set Entry type
     * @param intent : Received intent.
     */
    private void setEntryType(Intent intent) {
        if (intent != null && intent.getAction() != null) {
            Bundle bundle = new Bundle();
            mActiveDevice = mDeviceDetailsPresenter.getActivePhone();
            switch (intent.getAction()) {
                case PhoneHmiConstants.ACTION_MAKE_A_CALL_SHORTCUT:
                    //Activity invoked from shortcut
                    mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY;
                    getWidgetIdOrFinish();
                    break;

                case PhoneHmiConstants.ACTION_ADD_WIDGET_FAVORITE:
                    //Activity invoked from widget
                    mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY;
                    break;

                case PhoneHmiConstants.ACTION_ADD_FAVORITE:
                    //Activity invoked from Favorites Tab
                    mEntryType = PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY;
                    String intentExtraDeviceId = intent.getStringExtra(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID);
                    if (intentExtraDeviceId != null && !intentExtraDeviceId.isEmpty()) {
                        mActiveDevice = intentExtraDeviceId;
                    }
                    break;

                default:
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Entry type is not set");
                    break;
            }
            bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE, mEntryType);
            bundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION, PhoneHmiConstants.TAB_ID_PHONE_BOOK);
            bundle.putString(PhoneHmiConstants.KEY_BUNDLE_DEVICE_ID, mActiveDevice);
            bundle.putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, mShortcutId);
            if (mEntryType != null) {
                if (mEntryType.equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY)
                        || isWidgetEntryFromEightPointFourOrTenPointOne()) {
                    showConstantSearchContactList(bundle);
                } else if (PhoneUtilities.isTenPointOnePortraitVariant(CreateShortcutActivity.this)) {
                    showNormalContactListForPortrait(bundle);
                } else {
                    /*show the contact list for others devices rather than 10.1P */
                    showNormalContactList(bundle);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_ENTRY_TYPE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Null intent or Action" + intent);
        }
    }

    /**
     * @brief Method to set close icon click status
     * @param closeIconClickStatus : Close icon click status
     */
    public void setShortcutCloseIconClickStatus(boolean closeIconClickStatus) {
        mIsShortcutCloseIconClicked = closeIconClickStatus;
    }

    /**
     * @brief Method to show the ContactListFragmentWithConstantSearch for selecting favorite contact
     * @param bundle Contains the data about the entry type, tab position and device id
     */
    private void showConstantSearchContactList(Bundle bundle) {
        TraceLog.entryLog();
        if (mContactListFragmentWithConstantSearch.isAdded()) {
            if (mContactListFragmentWithConstantSearch.getArguments() != null) {
                mContactListFragmentWithConstantSearch.getArguments().putAll(bundle);
            }
        } else {
            mContactListFragmentWithConstantSearch.setArguments(bundle);
        }
        mContactListFragmentWithConstantSearch.setWidgetEntryActionListener(this);
        mContactListFragmentWithConstantSearch.setScreenId(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_shortcut_content_parent, mContactListFragmentWithConstantSearch,
                TAG_CONTACT_LIST_FRAGMENT)
                .commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show the ContactListFragment for selecting favorite contact
     * @param bundle Contains the data about the entry type, tab position and device id
     */
    private void showNormalContactList(Bundle bundle) {
        TraceLog.entryLog();
        if (mContactListFragment.isAdded()) {
            if (mContactListFragment.getArguments() != null) {
                mContactListFragment.getArguments().putAll(bundle);
            }
        } else {
            mContactListFragment.setArguments(bundle);
        }
        mContactListFragment.setWidgetEntryActionListener(this);
        mContactListFragment.setScreenId(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_shortcut_content_parent, mContactListFragment,
                TAG_CONTACT_LIST_FRAGMENT)
                .commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show the ContactListFragmentPortrait for selecting favorite contact
     * @param bundle Contains the data about the entry type, tab position and device id
     */
    private void showNormalContactListForPortrait(Bundle bundle) {
        TraceLog.entryLog();
        if (mContactListFragmentPortrait.isAdded()) {
            if (mContactListFragmentPortrait.getArguments() != null) {
                mContactListFragmentPortrait.getArguments().putAll(bundle);
            }
        } else {
            mContactListFragmentPortrait.setArguments(bundle);
        }
        mContactListFragmentPortrait.setWidgetEntryActionListener(this);
        mContactListFragmentPortrait.setScreenId(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
        if (getSupportFragmentManager() != null) {
            FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_shortcut_content_parent, mContactListFragmentPortrait,
                    TAG_CONTACT_LIST_FRAGMENT)
                    .commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Life cycle method onPause.
     */
    @Override
    protected void onPause() {
        super.onPause();
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceDetailsPresenter.registerForTuneKnobEvents(false);
        }
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setShortcutActivityStatus(false);
            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_ON_PAUSE_REGISTER_TUNE_KNOB_SCROLL,
                    "CreateShortcutActivity unregisterTuneScrollKnobKey");
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CSA_OP_MPHN_FRGMNT_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Overridden method used for updating phonebook based on connection status.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        //Do Nothing.
        TraceLog.entryLog();
        if (mEntryType != null && deviceData != null) {
            int pbapConnectionStatus = deviceData.getProfileMap()
                    .get(PhoneHmiConstants.KEY_PBAP_PROFILE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mEntryType : " + mEntryType
                    + "pbapConnectionStatus " + pbapConnectionStatus);
            mLogUtility.info(PhoneHmiLogIds.CSA_PBAP_STATE_CHANGE_ENTRY_TYPE, mEntryType);
            if (mEntryType.equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY)
                    && deviceData.getDeviceId() != null && mContactListDeviceId != null
                    && deviceData.getDeviceId().equals(mContactListDeviceId)
                    && pbapConnectionStatus == BluetoothProfile.STATE_DISCONNECTED) {
                mLogUtility.info(PhoneHmiLogIds.CSA_ONPBAP_STATECHANGE_ONFINISH);
                setResult(RESULT_CANCELED);
                finish();
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mEntryType not shortcut");
            mLogUtility.warn(PhoneHmiLogIds.CSA_ENTRY_TYPE_IS_NOT_SHORTCUT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts list change event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId,
                                          int contactListSize) {
        if (deviceId != null) {
            mContactListDeviceId = deviceId;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "notifyContactsListChanged mContactListDeviceId "
                    + mContactListDeviceId);
            mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_NOTIFY_CON_LST_CHGD_CONTACTLIST_ID, mContactListDeviceId);
        }
        //CACDF-133119: To notify contact list fragments after contact download.
        mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_NOTIFY_CON_LST_CHGD_DEV_ID_COUNT,
                deviceId + PhoneHmiConstants.SSP_PAIRING_COLUMN + contactListSize);

        mActiveDevice = mDeviceDetailsPresenter.getActivePhone();

        mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_NOTIFY_CONTACTS_LIST_CHANGED_INITIATED, mActiveDevice);

        if (deviceId != null && deviceId.equals(mActiveDevice)) {

            if (isWidgetEntryFromEightPointFourOrTenPointOne()) {
                if (mContactListFragmentWithConstantSearch.getActiveStatus()) {
                    mContactListFragmentWithConstantSearch.loadorupdatePhonebook();
                }
            } else if (PhoneUtilities.isTenPointOnePortraitVariant(CreateShortcutActivity.this)) {
                if (mContactListFragmentPortrait.getActiveStatus()) {
                    mContactListFragmentPortrait.loadorupdatePhonebook();
                }
            } else {
                /*show the contact list for others devices rather than 10.1P */
                if (mContactListFragment.getActiveStatus()) {
                    mContactListFragment.loadorupdatePhonebook();
                }
            }

        } else {
            mLogUtility.warn(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_DEVICE_ID_NULL);
        }

    }


    /**
     * @brief This method is used for handling the contacts download complete events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId,
                                                   int contactListSize) {
        //Do Nothing.
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        mActiveDevice = deviceId;
        setDefaultView(getIntent());
        mLogUtility.info(PhoneHmiLogIds.SHORTCUT_ONACTIVE_CHANGED_DEVICE_ID, mActiveDevice);
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId,
                                          List<FavoriteContactData> favoriteContactDataList) {
        //Do Nothing.
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result display name.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName,
                                         String searchResultNumber,
                                         String searchText, int searchResultCount) {
        //Do Nothing.
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of contact.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        TraceLog.entryLog();
        Intent intent = getIntent();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "entry " + mEntryType);
        if (screenId == PhoneHmiConstants.SCREEN_ID_CONTACT_INFO) {
            if (intent != null && intent.getAction() != null
                    && (PhoneHmiConstants.ACTION_MAKE_A_CALL_SHORTCUT.equals(intent.getAction())
                    || PhoneHmiConstants.ACTION_ADD_WIDGET_FAVORITE.equals(intent.getAction())
                    || PhoneHmiConstants.ACTION_ADD_FAVORITE.equals(intent.getAction()))) {
                if (bundle != null
                        && bundle.containsKey(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE)) {
                    mEntryType = bundle.getString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_CHANGESCREEN_ENTRY_TYPE,
                            "CreateShotcutActivity ChangeScreeen Invalid entry type");
                }
                // if the entry type is equal to from shortcut or widget contactInfoFragment will display
                if (PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_WIDGET_ENTRY.equals(mEntryType)
                        || PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY.equals(mEntryType)) {
                    ContactInfoFragment contactInfoFragment = new ContactInfoFragment();
                    contactInfoFragment.setWidgetEntryActionListener(this);
                    contactInfoFragment.setArguments(bundle);
                    mLogUtility.warn(PhoneHmiLogIds
                                    .PHONE_HMI_CONTACT_INFO_POP_UP_STATUS,
                            mDeviceDetailsPresenter.getContactInfoPopupStatus());
                    if (getSupportFragmentManager() != null && !getSupportFragmentManager().isStateSaved()
                           && !mDeviceDetailsPresenter.getContactInfoPopupStatus()) {
                        mDeviceDetailsPresenter.setContactInfoPopupStatus(true);
                        contactInfoFragment.setStyle(DialogFragment.STYLE_NO_TITLE, R.style.dialogFragment);
                        contactInfoFragment.show(getSupportFragmentManager(),
                                PhoneHmiConstants.CONTACT_INFO_FRAGMENT);
                    }
                } else {
                    mLogUtility.warn(
                            PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_EXIT_CONTCAT_INFO_INVALID_ENTRY);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CSA_CS_SHORTCUT_INTENT_NULL);
            }

        } else if (screenId == PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT) {
            Bundle args = new Bundle();
            args.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                    mEntryType);
            args.putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, mShortcutId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SID " + mShortcutId);
            if (isWidgetEntryFromEightPointFourOrTenPointOne()) {
                if (mContactListFragmentWithConstantSearch != null) {
                    if (mContactListFragmentWithConstantSearch.isAdded()) {
                        if (mContactListFragmentWithConstantSearch.getArguments() != null) {
                            mContactListFragmentWithConstantSearch.getArguments().putAll(args);
                        }
                    } else {
                        mContactListFragmentWithConstantSearch.setArguments(args);
                    }
                    mContactListFragmentWithConstantSearch.setScreenId(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
                    if (mContactListFragmentWithConstantSearch.getActiveStatus()) {
                        mContactListFragmentWithConstantSearch.updateContactsList();
                    } else {
                        //Fix for CACDF-50241
                        //Removing scroll to avoid function call before fragment initialization
                    }
                    mContactListFragmentWithConstantSearch.setActiveStatus(true);
                    mContactListFragmentWithConstantSearch.setIsShowing(true);
                    mContactListFragmentWithConstantSearch.scrollToStart(PhoneHmiConstants.START_POSITION);
                }
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Unknown screen id");
            mLogUtility.warn(PhoneHmiLogIds.CSA_CS_UNKNOWN_SCREEN_ID_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                mEntryType);
        bundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                PhoneHmiConstants.TAB_ID_PHONE_BOOK);
        if (mEntryType.equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_FAVORITE_ENTRY)
                || isWidgetEntryFromEightPointFourOrTenPointOne()) {
            initialiseConstantSearchContactList(bundle, position);
        } else if (PhoneUtilities.isTenPointOnePortraitVariant(CreateShortcutActivity.this)) {
            initialiseNormalContactListForPortrait(bundle, position);
        } else {
            initialiseNormalContactList(bundle, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialise the ContactListFragment for selecting favorite contact
     * @param bundle : Contains the data about the entry type and tab position
     */
    private void initialiseNormalContactList(Bundle bundle, int position) {
        if (mContactListFragment == null) {
            mContactListFragment = new ContactListFragment();
            mContactListFragment.setArguments(bundle);
            mContactListFragment.setWidgetEntryActionListener(this);
            mContactListFragment.setScreenId(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
            FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_shortcut_content_parent, mContactListFragment,
                    TAG_CONTACT_LIST_FRAGMENT)
                    .commitAllowingStateLoss();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_EXIT_CONTCAT_INFO);
        }
        mContactListFragment.setActiveStatus(true);
        mContactListFragment.setIsShowing(true);
        mContactListFragment.scrollToStart(position);
    }

    /**
     * @brief Method to initialise the ContactListFragmentPortrait for selecting favorite contact
     * @param bundle : Contains the data about the entry type and tab position
     */
    private void initialiseNormalContactListForPortrait(Bundle bundle, int position) {
        if (mContactListFragmentPortrait == null) {
            mContactListFragmentPortrait = new ContactListFragmentPortrait();
            mContactListFragmentPortrait.setArguments(bundle);
            mContactListFragmentPortrait.setWidgetEntryActionListener(this);
            mContactListFragmentPortrait.setScreenId(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
            if (getSupportFragmentManager() != null) {
                FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
                fragmentTransaction.replace(R.id.frame_layout_shortcut_content_parent, mContactListFragmentPortrait,
                        TAG_CONTACT_LIST_FRAGMENT)
                        .commitAllowingStateLoss();
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_EXIT_CONTCAT_INFO);
        }
        mContactListFragmentPortrait.setActiveStatus(true);
        mContactListFragmentPortrait.setIsShowing(true);
        mContactListFragmentPortrait.scrollToStart(position);
    }

    /**
     * @brief Method to initialise the ContactListFragmentWithConstantSearch for selecting favorite contact
     * @param bundle : Contains the data about the entry type and tab position
     */
    private void initialiseConstantSearchContactList(Bundle bundle, int position) {
        TraceLog.entryLog();
        if (mContactListFragmentWithConstantSearch == null) {
            mContactListFragmentWithConstantSearch = new ContactListFragmentWithConstantSearch();
            mContactListFragmentWithConstantSearch.setArguments(bundle);
            mContactListFragmentWithConstantSearch.setWidgetEntryActionListener(this);
            mContactListFragmentWithConstantSearch.setScreenId(PhoneHmiConstants.SCREEN_ID_CONTACTS_LIST);
            FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_shortcut_content_parent,
                    mContactListFragmentWithConstantSearch,
                    TAG_CONTACT_LIST_FRAGMENT)
                    .commitAllowingStateLoss();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_ACTIVITY_EXIT_CONTCAT_INFO);
        }
        mContactListFragmentWithConstantSearch.setActiveStatus(true);
        mContactListFragmentWithConstantSearch.setIsShowing(true);
        mContactListFragmentWithConstantSearch.scrollToStart(position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for loading search in progress screen.
     */
    @Override
    public void loadSearchInProgress() {
        TraceLog.entryLog();
        //fix for Memory leak optimization
        if (mSearchInProgressFragment == null) {
            mSearchInProgressFragment = new SearchInProgressFragment();
        }
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        if (mSearchInProgressFragment.getIsActive()) {
            mSearchInProgressFragment.onPageSelected();
        } else {
            fragmentTransaction.replace(R.id.frame_layout_shortcut_content_parent,
                    mSearchInProgressFragment).commitNowAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "count " + searchResultCount + "text "
                + searchText + "entry " + mEntryType);
        Bundle bundle = new Bundle();
        bundle.putString(PhoneHmiConstants.KEY_BUNDLE_ENTRY_TYPE,
                mEntryType);
        bundle.putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, mShortcutId);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        if (mContactListFragmentWithConstantSearch != null) {
            if (mContactListFragmentWithConstantSearch.isAdded()) {
                if (mContactListFragmentWithConstantSearch.getArguments() != null) {
                    mContactListFragmentWithConstantSearch.getArguments().putAll(bundle);
                }
            } else {
                mContactListFragmentWithConstantSearch.setArguments(bundle);
            }
            mContactListFragmentWithConstantSearch.setScreenId(PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT);
            if (mContactListFragmentWithConstantSearch.getActiveStatus()) {
                mContactListFragmentWithConstantSearch.updateContactsList();
                mSearchStatus = true;
            } else {
                //Fix for CACDF-50241
                //Removing scroll to avoid function call before fragment initialization

            }
            fragmentTransaction.replace(R.id.frame_layout_shortcut_content_parent,
                    mContactListFragmentWithConstantSearch,
                    TAG_CONTACT_LIST_FRAGMENT)
                    .commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContactListFragmentWithConstantSearch is null ");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to transit to contacts list on search result item press.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position " + listPosition);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "entry " + mEntryType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        //Do Nothing.
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        // do nothing.

    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        // do nothing.
    }

    /**
     * @brief Method initiated when favorite is added.
     */
    @Override
    public void onFavoriteAdded() {
        TraceLog.entryLog();
        mPhoneBookPresenter.removeView(this);
        this.finish();
        TraceLog.exitLog();
    }

    /**
     * @brief Method initiated when header is clicked.
     */
    @Override
    public void onHeaderClicked() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_ON_HEADER_CLICKED);
        //CACDF-153922: mIsShortcutCloseIconClicked used to check to close and redirect
        // to home screen on close button click instead of Select Shortcut Screen
        if (!mIsDismissScreenOnProjection && mEntryType != null
                && mEntryType.equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY)
                && !mIsShortcutCloseIconClicked) {
            mLogUtility.warn(PhoneHmiLogIds.CS_HEADER_CLICK_SHORCUT_CASE);
            //CACDF-142516: To retain shortcut selection screen
            //mEntryType is checked because CreateShortcutActivity is called for favorite and shortcut cases
            //Also the click is triggered using the generic click handler from Contact list screen
            setResult(RESULT_OK);
        }
        this.finish();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden Method for view click.
     * @param view : Instance of view object
     */
    @Override
    public void onClick(View view) {
        if (view != null && view.getId() == R.id.relative_layout_back_button) {
            if (mSearchStatus && mContactListFragmentWithConstantSearch != null) {
                mContactListFragmentWithConstantSearch.resetEntryType();
                mContactListFragmentWithConstantSearch.setScreenId(PhoneHmiConstants
                        .SCREEN_ID_CONTACTS_LIST);
                mSearchStatus = false;
            }
            onHeaderClicked();
        }
    }

    /**
     * @brief Method to notify dnd status change.
     * @param status : represents the DND status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do nothing.
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do Nothing.
    }

    /**
     * @brief Method to handle menu bar and status bar visibility.
     */
    private void handleSystemMenuStatusBarVisibility() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_HANDLE_MENU_BAR_VISIBILITY,
                "handleMenuBarStatusBarVisibility invoked");
        if (getWindow() != null) {
            getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PHONE_HMI_CREATE_SHORT_CUT_GET_WINDOW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find the widget entry from 8.4 or 10.1
     * @return boolean: Returns true if screen size belongs to 8.4 or 10.1 and entry from widget.
     */
    private boolean isWidgetEntryFromEightPointFourOrTenPointOne() {
        TraceLog.entryLog();
        int screenSize = PhoneUtilities.getScreenSize(this);
        boolean widgetEntryFromEightPointFourOrTenPointOne;
        // CACDF-38595 - It is not possible to add a contact as a Home screen shortcut
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            widgetEntryFromEightPointFourOrTenPointOne = true;
        } else {
            widgetEntryFromEightPointFourOrTenPointOne = false;
        }
        TraceLog.exitLog();
        return widgetEntryFromEightPointFourOrTenPointOne;
    }

    /**
     * @brief Method to to get the widget Id
     */
    private void getWidgetIdOrFinish() {
        TraceLog.entryLog();
        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        if (extras != null) {
            mShortcutId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
        }
        mLogUtility.info(PhoneHmiLogIds.SHORTCUT_ID, mShortcutId);
        TraceLog.exitLog();
        if (mShortcutId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
        }
    }

    /**
     * @brief Invoked when activity is destroyed
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_ON_DESTROY_ENTRY);
        mDeviceDetailsPresenter.removeTopActivityChangeListener(this);
        mDeviceDetailsPresenter.removeConfigChangeListener(this);
        mPhoneBookPresenter.removeView(this);
        mDeviceDetailsPresenter.removeProfileDeviceView(this);
    }

    /**
     * @brief This method will be invoked when Hfp connection status change is received.
     * @param status : Hfp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.HFP_SHORTCUT_PAIRED_DEVICE_ID,
                mActiveDevice + PhoneHmiConstants.COMMA + deviceId);
        mLogUtility.info(PhoneHmiLogIds.HFP_SHORTCUT_CHANGED_STATUS, status);
        if (deviceId != null && mContactListDeviceId != null && deviceId.equals(mContactListDeviceId)
                && status == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT) {
            finish();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method will be invoked when A2DP connection status change is received.
     * @param status : A2dp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received.
     * @param status : Avrcp status.
     * @param deviceId : Paired device details.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received.
     * @param status :  Projection status.
     * @param deviceId :  Paired device details.
     * @param projectionType : Type of Projection.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_PROJECTION_STATUS_CHANGED,
                new Integer[]{status, projectionType});
        //Checking projection status to dismiss the screen
        if (status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
            mIsDismissScreenOnProjection = true;
            onHeaderClicked();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get package name on top activity changed.
     * @param packageName : package name
     */
    @Override
    public void notifyTopActivityChanged(String packageName) {
        TraceLog.entryLog();
        if (packageName != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Create_Shortcut_Activity packageName:" + packageName);
            mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_TAC_PACKAGE_NAME, packageName);
            if (!(packageName.equals(PhoneHmiConstants.CAMERA_PACKAGE)
                    || packageName.equals(PhoneHmiConstants.PHONE_PACKAGE))) {
                //To dismiss contact info screen when user navigates out of Phone module
                //Other than Camera module
                this.finish();
            } else {
                // Do nothing
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_TAC_PACKAGE_NAME_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: "
                + judgementType + "   JudgementState: " + state);
        mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_STATE, new Integer[]{judgementType, state});
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED && mDeviceDetailsPresenter != null) {
            String topActivityPkg = mDeviceDetailsPresenter.getTopActivity();
            // CACDF-142291 : Show DD popup only when current activity is Camera or Phone.
            // If camera is launched and DD state change is triggered,
            // we need to show the popup once camera is close. That's why considering camera package also.
            if (topActivityPkg != null
                    && (topActivityPkg.equals(PhoneHmiConstants.CAMERA_PACKAGE)
                    || topActivityPkg.equals(PhoneHmiConstants.PHONE_PACKAGE))) {
                if (mDriverDistractionPresenter != null) {
                    mDriverDistractionPresenter.playRejectionTone();
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "DriverDistractionLockPopupHandler showPopup");
                mLogUtility.info(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_DD_POPUP_SHOW);
                setResult(RESULT_CANCELED);
                DriverDistractionLockPopupHandler mDdlPopupHandler
                        = new DriverDistractionLockPopupHandler(getApplicationContext());
                mDdlPopupHandler.showPopup(null);
                finish();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CREATE_SHORTCUT_ACTIVITY_DD_STATE_CHNGE_TOP_ACTIVITY_PKG,
                        topActivityPkg == null ? PhoneHmiConstants.EMPTY_SPACE : topActivityPkg);
            }
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is triggered when a configuration change occurs
     */
    @Override
    public void onConfigChange() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PSM_CONFIG_CHANGE);
        //CACDF-163557: If the ui mode is changed then the screen is closed.
        if (mEntryType != null && mEntryType.equals(PhoneHmiConstants.BUNDLE_ENTRY_TYPE_SHORTCUT_ENTRY)) {
            mLogUtility.info(PhoneHmiLogIds.PSM_SHORTCUT_ENTRY_UI_MODE);
            setResult(RESULT_CANCELED);
            finish();
        }
        TraceLog.exitLog();
    }
}
