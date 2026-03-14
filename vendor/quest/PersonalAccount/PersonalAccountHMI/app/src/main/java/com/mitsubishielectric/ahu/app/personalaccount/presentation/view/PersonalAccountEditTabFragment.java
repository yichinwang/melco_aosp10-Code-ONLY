/**
 * @file PersonalAccountEditTabFragment.java
 * @brief This Class loads of Edit Fragment class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 * ALL RIGHTS RESERVED.
 * @author Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_NAME;
import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_SECOND_NAME;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DEFAULT_STATUS_FALSE;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_CHANGE_AVATAR;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_CONNECT_CLOUD;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_DELETE_PROFILE;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_PROFILE_INFO;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_TUTORIAL;
import static com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager.TEXT_EDIT_PROFILE_LIST_ITEM_VEHICLE_SETTINGS;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountChangeMemorySeatPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountChangeWelcomePopupPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountEditTabPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.EditPersonalAccountListAdapter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuItem;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.editmenu.EditMenuManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;
import java.util.Objects;



/**
 * The type Personal account edit tab fragment.
 *
 * @brief PersonalAccountEditTabFragment loads the Fragment Edit-Profile.
 */
public class PersonalAccountEditTabFragment extends Fragment implements IBasePager,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IPersonalAccountEditTabView,
        View.OnClickListener, EditPersonalAccountListAdapter.OnItemClickListener, IRootUpdater,
        IPersonalAccountChangePopupSizeView, ScrollBarFragment.ScrollFragmentInteractionListener,
        IPopupDdDismissListener {

    /**
     * Variable to store vehicle package name
     */
    private static final String VEHICLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";

    /**
     * Variable to store vehicle settings bundle type
     */
    private static final String VEHICLE_SETTINGS_BUNDLE_TYPE = "extra_select_trip_or_settings_shortcut";

    /**
     * Variable to store vehicle settings bundle value
     */
    private static final int VEHICLE_SETTINGS_BUNDLE_VALUE = 5;

    /**
     * Instance of Profile Change Welcome Popup Presenter.
     */
    private final PersonalAccountChangeWelcomePopupPresenter mProfileProfileChangeWelcomePopupPresenter =
            new PersonalAccountChangeWelcomePopupPresenter(this);

    /**
     * Instance of Profile Change Welcome Popup Presenter.
     */
    private final PersonalAccountChangeMemorySeatPresenter mProfileProfileChangeMemorySeatPresenter =
            new PersonalAccountChangeMemorySeatPresenter(this);
    /**
     * Instance of Profile Edit Tab Presenter.
     */
    private final PersonalAccountEditTabPresenter mProfileEditTabPresenter =
            new PersonalAccountEditTabPresenter(this);

    /**
     * Application context.
     */
    private Context mContext;

    /**
     * Instance of PersonalAccountData class.
     */
    private PersonalAccountData mActiveAccountData;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = UiConstants.INVALID_POSITION;

    /**
     * Variable to track event time
     */
    private long mLastClickTime = 0;

    /**
     * Instance of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Instance of Recycler View.
     */
    private FastScrollRecyclerView mEditListRecyclerView;

    /**
     * RecyclerView layout manager.
     */
    private LinearLayoutManager mLayoutManager;

    /**
     * Instance of Edit Profile List adapter.
     */
    private EditPersonalAccountListAdapter mAdapter;

    /**
     * Instance of ScreenResolution class.
     */
    private ScreenResolution mScreenResolution;

    /**
     * Text View to hold profile name.
     */
    private TextView mEditName;

    /**
     * Image View to hold profile avatar.
     */
    private ImageView mAvatar;

    /**
     * Image View to hold profile avatar cloud icon.
     */
    private ImageView mAvatarCloud;

    /**
     * View to hold profile info icon
     */
    private View mProfileInfoIcon;

    /**
     * variable for disabling initial highlight.
     */
    private boolean mEnableHighLight = false;

    /**
     * boolean for denoting the edit name fragment.
     */
    private boolean mIsShowing = false;

    /**
     * boolean for denoting the delete popup showing.
     */
    private boolean mIsDeletePopupShowing = false;

    /**
     * boolean for denoting welcome popup visible status
     */
    private boolean mWelcomePopupVisibleStatus = false;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement;

    /**
     * On Account switch context availability flag
     */
    private boolean mIsContextAvailable = false;

    /**
     * Instance of FragmentLog
     */
    private FragmentLog mFragmentLog = new FragmentLog(LogUtility.PA_HMI_FUNCTION_ID,
            PersonalAccountEditTabFragment.class.getName());

    /**
     * @brief Method invokes when view is created.
     * @param inflater           :  LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          :  Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Profile edit profile fragment view.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        mFragmentLog.logOnCreateView();
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ON_CREATE);
        View view = inflater.inflate(R.layout.fragment_edit_profile_tab, container,
                false);
        mEditListRecyclerView = view.findViewById(R.id.frame_lyt_recycler_view_holder_holder);
        // Set application context
        mContext = getActivity().getApplicationContext();
        mEditName = view.findViewById(R.id.profile_name);
        mAvatar = view.findViewById(R.id.profile_image);
        mAvatarCloud = view.findViewById(R.id.img_cloud);

        mScreenResolution = ScreenResolution.getInstance(mContext);
        mProfileInfoIcon = view.findViewById(R.id.linear_layout_info_button_container);
        setmContextAvailable(true);
        if (isCustomScrollBarEnabled()) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.edit_profile_scroll_bar, mScroll).commit();
            mScroll.addScrollFragmentInteractionListener(this);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.edit_profile_scroll_bar, mListPageScrollerFragment).commit();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }
        // Method for Listening to Text View Click
        mEditName.setOnClickListener(this);
        // Method for Listening to Image View Click
        mAvatar.setOnClickListener(this);
        //Method for Listening to Profile info image view click
        mProfileInfoIcon.setOnClickListener(this);
        mAdapter = null;
        editListSelection();
        updatedEditProfileView(true);

        View profileImageLayout = view.findViewById(R.id.constraintLayout_profile_image);
        if (profileImageLayout != null) {
            profileImageLayout.setClickable(true);
            profileImageLayout.setFocusable(true);
            profileImageLayout.setOnClickListener(this);
        }

        initialiseScrollBar();
        // Start observing the properties for edit profile screen.
        mProfileEditTabPresenter.startObserving();
        mProfileEditTabPresenter.getDriverDistractionStatus();
        mLayoutManager = new LinearLayoutManager(mContext);
        mEditListRecyclerView.setLayoutManager(mLayoutManager);
        mEditListRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                int itemsCount = mAdapter.getItemCount();
                if (isCustomScrollBarEnabled()) {
                    mDisplacement = mScroll.onScrollComplete(mEditListRecyclerView);
                    mScroll.updateUpDownVisibility(mLayoutManager, itemsCount);
                } else {
                    mListPageScrollerFragment.updateUpDownVisibility(mLayoutManager, itemsCount);
                }
            }
        });

        mEditListRecyclerView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (mScroll != null) {
                    mScroll.updateUpDownVisibility(mLayoutManager, mAdapter.getItemCount());
                }
            }
        });
        BounceViewHelper.addRecyclerView(mEditListRecyclerView);
        return view;
    }

    /**
     * @brief : method to check and start the new proile setup
     */
    private void checkNewProfileSetup() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_CHECK_NEW_PROFILE_SETUP,
                PersonalAccountUtilities.isNewProfileSetupValue());
        if (PersonalAccountUtilities.isNewProfileSetupValue()
                == UiConstants.PROFILE_SETUP_START_EDIT_USERNAME) {
            openEditProfileName();
        }
    }

    /**
     * Method to move scrollbar up and down for cantool
     */
    private void upDownScrollBarMove() {
        int itemsCount = mAdapter.getItemCount();
        if (isCustomScrollBarEnabled()) {
            mDisplacement = mScroll.onScrollComplete(mEditListRecyclerView);
            mScroll.updateUpDownVisibility(mLayoutManager, itemsCount);
        } else {
            mListPageScrollerFragment.updateUpDownVisibility(mLayoutManager, itemsCount);
        }
    }

    /**
     * Method to check whether scrollbar enabled for the current screen variant.
     *
     * @return Is scroll enabled fragment boolean
     */
    private boolean isCustomScrollBarEnabled() {
        boolean isScrollEnabled;
        int screenSize = mScreenResolution.getScreenSize();
        switch (screenSize) {
            case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
            case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                isScrollEnabled = true;
                break;
            default:
                isScrollEnabled = false;
                break;
        }
        return isScrollEnabled;
    }

    /**
     * @brief Click listener for view.
     * @param view : View clicked.
     */
    @Override
    public void onClick(View view) {
        PersonalAccountUtilities.setTuneKnobSelection(false);
        int driverDistractionStatus = mProfileEditTabPresenter.getDriverDistractionStatus();
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_DD_STATUS, driverDistractionStatus);
        if (view != null) {
            int viewId = view.getId();
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_CLICK_ID, viewId);
            if (driverDistractionStatus == PersonalAccountConstants.JudgmentState.RESTRICTED) {
                switch (viewId) {
                    case R.id.profile_name:
                    case R.id.profile_image:
                    case R.id.linear_layout_info_button_container:
                    case R.id.constraintLayout_profile_image:
                        showDistractionPopupWithTone();
                        break;

                    default:
                        mLogUtility.info(LogUtilityConstants.PA_EDIT_TAB_FRAGMENT_ONCLICK_UNKNOWN_VIEW, viewId);
                        break;
                }
            } else {
                switch (viewId) {
                    case R.id.profile_name:
                        view.playSoundEffect(android.view.SoundEffectConstants.CLICK);
                        openEditProfileName();
                        break;

                    case R.id.profile_image:
                        view.playSoundEffect(android.view.SoundEffectConstants.CLICK);
                        openEditAvatar();
                        break;

                    case R.id.linear_layout_info_button_container:
                        view.playSoundEffect(android.view.SoundEffectConstants.CLICK);
                        openProfileInfo();
                        break;

                    default:
                        mLogUtility.info(LogUtilityConstants.PA_EDIT_TAB_FRAGMENT_ONCLICK_INVALID_VIEW, viewId);
                        break;
                }
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_TAB_FRAGMENT_ONCLICK_NULL_EVENT);
        }
    }

    /**
     * @brief Overridden function called when the current tab is selected.
     */
    @Override
    public void onPageSelected() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_PAGE_SELECTED);
        mProfileEditTabPresenter.startObserving();
        mProfileEditTabPresenter.getDriverDistractionStatus();
        mProfileEditTabPresenter.tuneKnobRegisterService();
        mProfileEditTabPresenter.setLastActiveProfileScreen(UiConstants.LAST_ACTIVE_EDIT_PROFILE_SCREEN);
    }

    /**
     * @brief Overridden function called when the current tab is not selected.
     */
    @Override
    public void onPageUnSelected() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_PAGE_UNSELECTED);
        mProfileEditTabPresenter.stopObserving();
        mProfileEditTabPresenter.tuneKnobUnRegisterService();
    }

    /**
     * @brief Overridden function called on scroll completed
     */
    @Override
    public void onScrollDone(int position) {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCROLL_DONE);
        if (isCustomScrollBarEnabled()) {
            int lastItemPosition = mLayoutManager.findLastVisibleItemPosition();
            int fistItemPosition = mLayoutManager.findFirstVisibleItemPosition();
            int itemsCount = mEditListRecyclerView.getAdapter().getItemCount() - 1;
            if (lastItemPosition - fistItemPosition == itemsCount) {
                mEditListRecyclerView.smoothScrollToPosition(position);
            } else {
                mEditListRecyclerView.scrollToPosition(position);
            }
        } else {
            mEditListRecyclerView.stopScroll();
            mEditListRecyclerView.scrollBy(0, position);
        }
    }

    /**
     * @brief Method to Update Active Profile
     * @param accountData : Instance of PersonalAccountData
     */
    @Override
    public void onUpdateActiveProfile(PersonalAccountData accountData) {
        onClearHighLightSelection();
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_UPDATE_ACTIVE_PROFILE);
        if (accountData != null) {
            mActiveAccountData = accountData;
            updateAccountName();
            updateAvatar();
            cloudIconVisibility();
            editListSelection();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_UPDATE_ACTIVE_PROFILE_NULL_DATA);
        }
    }

    private void cloudIconVisibility() {
        if (mAvatarCloud != null) {
            if (PersonalAccountServiceInterfaceManager.getInstance().getCloudConnectionStatus()
                    && mActiveAccountData.getCpaConnect() == PersonalAccountConstants.CONNECTED_ACCOUNT) {
                mAvatarCloud.setVisibility(View.VISIBLE);
            } else {
                mAvatarCloud.setVisibility(View.GONE);
            }
        }
    }

    /**
     * @breif Method for reload edit tab profile items
     */
    public void reloadContents() {
        int mVehicleModel = mProfileEditTabPresenter.getVehicleModel();
        if (mAdapter != null) {
            List<EditMenuItem> menuItems = EditMenuManager.getEditItemList(mVehicleModel,
                    mScreenResolution.getScreenSize(), getContext(),
                    isMemorySeatAvailable(mVehicleModel));
            mAdapter.reloadContents(menuItems);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_PA_ADAPTER_NULL);
        }
    }

    /**
     * @breif Method for clear highlights
     */
    public void onClearHighLightSelection() {
        if(!PersonalAccountUtilities.isTuneKnobSelection()){
            if (mAdapter != null) {
                mAdapter.onClearHighLightSelection();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_PA_ADAPTER_NULL);
            }
        }
    }

    /**
     * @brief Method to enable restriction mode in Edit Tab.
     */
    @Override
    public void enableRestrictionMode() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ENABLE_RESTRICTION);
        if (mAdapter != null) {
            mAdapter.setDistractionStatus(true);
            mAdapter.notifyDataSetChanged();
            mEditName.setSoundEffectsEnabled(false);
            mAvatar.setSoundEffectsEnabled(false);
            mProfileInfoIcon.setSoundEffectsEnabled(false);
            showDdPopupWhenDeletePopUpIsShowing();
        }
        mIsShowing = false;
    }

    /**
     * @brief Method to show dd popup when delete profile popup is showing
     */
    private void showDdPopupWhenDeletePopUpIsShowing() {
        boolean isDeletePopupShowing = PersonalAccountPopupPresenter.getInstance(mContext)
                .getPopupDisplayStatus(UiConstants.POPUP_DELETE_PROFILE);
        if (isDeletePopupShowing && mIsDeletePopupShowing) {
            PersonalAccountPopupPresenter.getInstance(mContext)
                    .dismissWithType(UiConstants.POPUP_DELETE_PROFILE);
            showDistractionPopupWithTone();
        }
    }

    /**
     * @brief Method for call distraction popup
     */
    public void showDdPopUp() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_RESTRICTION_SHOW_DRIVER_DISTRACTION_POP_ENTRY);
        if (!mWelcomePopupVisibleStatus) {
            String topActivity = mProfileEditTabPresenter.getTopActivity();
            int fragmentCount = PersonalAccountUtilities.dismissAllDialogs(getFragmentManager());
            if (Objects.equals(topActivity, UiConstants.PA_ACTIVITY_NAME)) {
                if (fragmentCount > UiConstants.INITIAL_FRAGMENT_COUNT) {
                    showDistractionPopupWithTone();
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SHOW_DD_POPUP_INVALID);
            }
        }
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_RESTRICTION_SHOW_DRIVER_DISTRACTION_POP_EXIT);
    }

    /**
     * @brief Method to disable restriction mode in Edit Tab.
     */
    @Override
    public void disableRestrictionMode() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_DISABLE_RESTRICTION);
        if (mAdapter != null) {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_DISABLE_RESTRICTION_MODE);
            mAdapter.setDistractionStatus(false);
            mAdapter.notifyDataSetChanged();
            mEditName.setSoundEffectsEnabled(true);
            mAvatar.setSoundEffectsEnabled(true);
            mProfileInfoIcon.setSoundEffectsEnabled(true);
        }
        PersonalAccountPopupPresenter.getInstance(mContext)
                .dismissWithType(UiConstants.POPUP_DRIVER_DISTRACTION);
        if (PersonalAccountUtilities.isChangeNameKeyboardShowing()
                && PersonalAccountUtilities.isNewProfileSetupValue() == UiConstants.FINISH_PROFILE_SETUP) {
            openEditProfileName();
        }
    }

    /**
     * @brief Tune method to change the selected list item selection.
     */
    @Override
    public void onScrollEnter() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCROLL_ENTER);
        if (isAdded() && isVisible() && getUserVisibleHint() && !mIsShowing) {
            if (mSelectedItemPosition == UiConstants.INVALID_POSITION) {
                mSelectedItemPosition = UiConstants.SCROLL_INDEX_ZERO;
            }
            PersonalAccountUtilities.setTuneKnobSelection(true);
            onItemClickEditListIem(mSelectedItemPosition);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCROLL_ENTER_NOT_IN_PROFILE_EDITTAB);
        }
    }

    /**
     * @brief Method to update account name
     */
    private void updateAccountName() {
        String accountName = mActiveAccountData.getName();
        if (accountName != null && mContext != null) {
            if (accountName.equalsIgnoreCase(DEFAULT_NAME)) {
                accountName = mContext.getString(
                        hmi.common.resources.R.string.pa_default_account_name);
            } else if (accountName.equalsIgnoreCase(DEFAULT_SECOND_NAME)) {
                accountName = mContext.getString(
                        hmi.common.resources.R.string.pa_default_second_account_name);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_UPDATE_ACCOUNT_NAME_CUSTOM);
            }
            if (mEditName != null) {
                mEditName.setText(PersonalAccountUtilities.unicodeWrap(accountName));
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_UPDATE_ACCOUNT_NAME_NULL);
        }
    }

    /**
     * @brief Method to update avatar
     */
    private void updateAvatar() {
        PersonalAvatarData personalAvatarData = mActiveAccountData.getAvatarData();
        if (personalAvatarData != null) {
            int avatarType = personalAvatarData.getAvatarType();
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_UPDATE_AVATAR_TYPE, avatarType);
            switch (avatarType) {
                case UiConstants.AVATAR_TYPE_IMAGE:
                    String imageResourceId = personalAvatarData.getFirstResourceId();
                    loadAvatarImage(imageResourceId);
                    break;

                case UiConstants.AVATAR_TYPE_COLOR:
                    String activeName = mActiveAccountData.getName();
                    String textColor = personalAvatarData.getFirstResourceId();
                    String textBackgroundColor = personalAvatarData.getSecondResourceId();
                    loadAvatarColor(activeName, textColor, textBackgroundColor);
                    break;

                default:
                    mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_UPDATE_AVATAR_INVALID);
                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_UPDATE_AVATAR_NULL_DATA);
        }
    }

    /**
     * @brief Method to load avatar image
     * @param imageResourceId : id of image resource
     */
    private void loadAvatarImage(String imageResourceId) {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LOAD_RESOURCE_ID, imageResourceId);
        Drawable drawable;
        if (imageResourceId != null && mContext != null) {
            drawable = PersonalAccountUtilities.getDrawableResource(mContext, imageResourceId);
            if (drawable != null) {
                mAvatar.setImageDrawable(drawable);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LOAD_RESOURCE_DRAWABLE_ISNULL);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LOAD_RESOURCE_ID_NULL);
        }
    }

    /**
     * @brief Method to load avatar color
     * @param activeAccountName   : name of active account
     * @param textColor           : color of text
     * @param textBackgroundColor : background color of text
     */
    private void loadAvatarColor(String activeAccountName, String textColor, String textBackgroundColor) {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LOAD_TEXT_COLOR, textColor);
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LOAD_TEXT_BG_COLOR, textBackgroundColor);
        if (activeAccountName != null && textColor != null
                && textBackgroundColor != null && mContext != null) {
            if (activeAccountName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
                activeAccountName = mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
            } else if (activeAccountName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
                activeAccountName = mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LOAD_AVATAR_COLOR_NO_DEFAULT_PROFILE);
            }
            String text = activeAccountName.substring(UiConstants.ACCOUNT_NAME_BEGIN_INDEX,
                    UiConstants.ACCOUNT_NAME_FIRST_INDEX);
            Bitmap colorBitmap = PersonalAccountUtilities
                    .getColorBasedBitmap(text, textColor, textBackgroundColor);
            mProfileEditTabPresenter.isColorAvatarShapeSquare(colorBitmap);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LOAD_AVATAR_COLOR_ACCNT_NAME_TEXTCOLOR_TEXTBG_NULL);
        }
    }

    /**
     * @brief Method to show driver distraction popup with bonk tone
     */
    private void showDistractionPopupWithTone() {
        if (SystemClock.elapsedRealtime() - mLastClickTime < UiConstants.ONE_SECOND) {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_DISTRACTION_POPUP_WITH_TONE_MULTIPLE_ONCLICK);
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_POPUP_WITH_BONK_TONE);
        mProfileEditTabPresenter.playBonkTone();
        PersonalAccountDriverDistractionPopup personalAccountDriverDistractionPopup =
                new PersonalAccountDriverDistractionPopup(mContext);
        String popupText =
                mContext.getString(hmi.common.resources.R.string.pa_title_feature_not_available);
        personalAccountDriverDistractionPopup.setDismissListener(this);
        personalAccountDriverDistractionPopup.setPopupText(popupText);
        personalAccountDriverDistractionPopup.showPopup(null);
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : steps according to the scroll.
     */
    @Override
    public void onScrollLeft(int stepSize) {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCROLL_LEFT_STEP_SIZE, stepSize);
        if (!mIsShowing) {
            mSelectedItemPosition = mSelectedItemPosition - UiConstants.DATA_VALUE_ONE;
            mEnableHighLight = true;
            if (isAdded() && isVisible() && getUserVisibleHint()) {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCROLL_LEFT_IN_BROWSE_SCAN);
                if (mSelectedItemPosition < UiConstants.SCROLL_INDEX_ZERO) {
                    mSelectedItemPosition = UiConstants.SCROLL_INDEX_ZERO;
                }
                changeListItemPositionUp();
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCROLL_LEFT_NOT_SCROLLED, stepSize);
        }
    }

    /**
     * @brief Tune method to change the selected list item position down.
     * @param stepSize : steps according to the scroll.
     */
    @Override
    public void onScrollRight(int stepSize) {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCROLL_RIGHT_STEP_SIZE, stepSize);
        if (!mIsShowing) {
            mSelectedItemPosition = mSelectedItemPosition + UiConstants.DATA_VALUE_ONE;
            mEnableHighLight = true;
            if (isAdded() && isVisible() && getUserVisibleHint() && mAdapter != null) {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCROLL_RIGHT_IN_BROWSE_SCAN);
                int selectedPosition = mAdapter.getItemCount() + UiConstants.INVALID_POSITION;
                // Change the selected list item position down.
                if (mSelectedItemPosition > selectedPosition) {
                    mSelectedItemPosition = selectedPosition;
                }
            }
            changeListItemPositionDown();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCROLL_RIGHT_NOT_SCROLLED);
        }
    }

    /**
     * @brief Interface to notify screen off status to fragment.
     */
    @Override
    public void onScreenOffEvent() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SCREEN_OFF_EVENT);
        // when platform is ready future implementation could be done.
    }

    /**
     * @brief Method to update Edit Profile and All Profile fragments and show memory seat save popup
     */
    @Override
    public void updateAccountScreen() {
        updateAccountScreens();
        openMemorySeatSavePopup(false);
    }

    /**
     * @brief Method to set circle avatar to the image view element
     * @param isAvatarShapeSquare : identify square avatar
     * @param colorBitmap : avatar image
     */
    @Override
    public void isColorAvatarShapeSquare(boolean isAvatarShapeSquare, Bitmap colorBitmap) {
        if (!isAvatarShapeSquare) {
            mAvatar.setImageDrawable(PersonalAccountUtilities.createRoundedBitmapDrawable(
                    mContext.getResources(), colorBitmap));
        } else {
            mAvatar.setImageBitmap(colorBitmap);
        }
    }

    /**
     * @brief Tune method to change the selected list item position down.
     */
    private void changeListItemPositionDown() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LIST_ITEM_POS_DWN);
        if (mAdapter != null) {
            int selectedPosition = mAdapter.getItemCount() + UiConstants.INVALID_POSITION;
            if (mSelectedItemPosition <= selectedPosition) {
                mEditListRecyclerView.post(new Runnable() {
                    @Override
                    public void run() {
                        PersonalAccountUtilities.setTuneKnobSelection(true);
                        mEditListRecyclerView.scrollToPosition(mSelectedItemPosition);
                        mAdapter.updateSelectedListItem(mSelectedItemPosition, mEnableHighLight);
                    }
                });
                upDownScrollBarMove();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LIST_ITEM_POS_DWN_ITEM_SELECTION_NOT_UPDATED);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LIST_ITEM_POS_DWN_ITEM_NULL_ADAPTER);
        }
    }

    /**
     * @brief Tune method to change the selected list item position up.
     */
    private void changeListItemPositionUp() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LIST_ITEM_POS_UP);
        if (mSelectedItemPosition >= UiConstants
                .SCROLL_INDEX_ZERO && mAdapter != null) {
            mEditListRecyclerView.post(new Runnable() {
                @Override
                public void run() {
                    PersonalAccountUtilities.setTuneKnobSelection(true);
                    mEditListRecyclerView.scrollToPosition(mSelectedItemPosition);
                    mAdapter.updateSelectedListItem(mSelectedItemPosition, mEnableHighLight);
                }
            });
            upDownScrollBarMove();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_LIST_ITEM_POS_UP_SELCTD_ITEM_NOT_UPDATED);
        }
    }

    /**
     * @brief Method to handle click of list item.
     * @param position : Position of the list item clicked.
     */
    @Override
    public void onItemClick(int position) {
        if (PersonalAccountUtilities.isTuneKnobSelection()) {
            mAdapter.onClearHighLightSelection();
            PersonalAccountUtilities.setTuneKnobSelection(false);
        }
        onItemClickEditListIem(position);
    }

    /**
     * @param position : Position of the list item clicked.
     * @brief Method to handle click of list item.
     */
    public void onItemClickEditListIem(int position) {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ITEM_CLICK_POSITION, position);
        if (mAdapter != null && position >= UiConstants.DATA_VALUE_ZERO) {
            EditMenuItem item = mAdapter.getEditProfileListItem(position);
            int ddStatus = mProfileEditTabPresenter.getDriverDistractionStatus();
            if (item.isAffectedByDd() && (ddStatus == PersonalAccountConstants.JudgmentState.RESTRICTED)) {
                showDistractionPopupWithTone();
            } else {
                selectItem(item);
            }
        }
    }

    /**
     * On radio items click.
     *
     * @param position the position
     * @param value    the value
     */
    @Override
    public void onRadioItemClick(int position, int value) {
        if (mAdapter != null && position >= UiConstants.DATA_VALUE_ZERO) {
            EditMenuItem item = mAdapter.getEditProfileListItem(position);
            if (item.getListItemType() != EditMenuItem.TYPE_RADIO) {
                return;
            }
            int ddStatus = mProfileEditTabPresenter.getDriverDistractionStatus();
            if (item.isAffectedByDd() && (ddStatus == PersonalAccountConstants.JudgmentState.RESTRICTED)) {
                showDistractionPopupWithTone();
            } else {
                switch (item.getMenuHint()) {
                    case TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE:
                        mProfileProfileChangeWelcomePopupPresenter
                                .setAccountPopupSize(mActiveAccountData.getId(), value);
                        break;
                    case TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT:
                        mProfileProfileChangeMemorySeatPresenter
                                .saveMemorySeatAccount(mActiveAccountData.getId(), value);
                        break;
                    default:
                        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ONRADIO_ITEM_CLICK_NO_ACTON_FOR_MENU);
                        break;
                }
            }
        }
    }

    /**
     * @breif Method called when info icon cloud is clicked
     * @param position the position
     */
    @Override
    public void onCloudInfoClick(int position) {
        if (mAdapter != null) {
            EditMenuItem item = mAdapter.getEditProfileListItem(position);
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ON_CLOUD_INFO_CLICK_POSITION, position);
            int ddStatus = mProfileEditTabPresenter.getDriverDistractionStatus();
            if (item.isAffectedByDd() && (ddStatus == PersonalAccountConstants.JudgmentState.RESTRICTED)) {
                showDistractionPopupWithTone();
            } else {
                openCloudInfoDialogFragment();
            }
        }
    }

    /**
     * @breif Method for playing reject tone
     */
    @Override
    public void onClickRejectTone() {
        int ddStatus = mProfileEditTabPresenter.getDriverDistractionStatus();
        if (ddStatus == PersonalAccountConstants.JudgmentState.RESTRICTED) {
            showDistractionPopupWithTone();
        } else {
            mProfileEditTabPresenter.playBonkTone();
        }
    }

    /**
     * @breif Method for opening cloud info dialog fragment
     */
    private void openCloudInfoDialogFragment() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_CLOUD_INFO);
        if (!mIsShowing) {
            FragmentTransaction cloudInfoTransaction;
            if (getFragmentManager() != null) {
                mIsShowing = true;
                unregisterTuneKnobEvents();
                cloudInfoTransaction = getFragmentManager().beginTransaction();
                PersonalAccountCloudInfoDialogFragment newFragment = new PersonalAccountCloudInfoDialogFragment();
                newFragment.show(cloudInfoTransaction, UiConstants.PA_CLOUD_INFO_FRAGMENT);
                newFragment.setOnDismissListener(new PersonalAccountDialogFragment.OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        mIsShowing = false;
                        registerTuneKnobEventsOnPopUpDismiss();
                    }
                });
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_CLOUD_INFO_NULL_FRAGMENT_MANAGER);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_CLOUD_INFO_NULL_FRAGMENT);
        }
    }

    /**
     * @brief method to get Profile list
     * @return List of Profiles
     */
    public List<PersonalAccountData> getProfileDetails() {
        return mProfileEditTabPresenter.getAllDriverDetails();
    }

    /**
     * @brief method to get memory seat feature availability
     * @param vehicleModel The Vehicle Model
     * @return boolean : memory seat availability
     */
    public boolean isMemorySeatAvailable(int vehicleModel) {
        return mProfileEditTabPresenter.isMemorySeatAvailable(vehicleModel);
    }

    /**
     * Method to Select item from edit list.
     *
     * @param item the item
     */
    private void selectItem(EditMenuItem item) {
        mEditListRecyclerView.playSoundEffect(android.view.SoundEffectConstants.CLICK);
        switch (item.getMenuHint()) {
            case TEXT_EDIT_PROFILE_LIST_ITEM_EDIT_NAME:
                openEditProfileName();
                break;
            case TEXT_EDIT_PROFILE_LIST_ITEM_CHANGE_AVATAR:
                openEditAvatar();
                break;
            case TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE:
                if (item.getListItemType() == EditMenuItem.TYPE_LIST) {
                    openEditWelcomePopup();
                } else {
                    if (mAdapter != null && PersonalAccountUtilities.isTuneKnobSelection()) {
                        mAdapter.onSelectRadioButton(mSelectedItemPosition,TEXT_EDIT_PROFILE_LIST_ITEM_POPUP_SIZE);
                    }
                    mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SELECTED_ITEM_INVALID);
                }
                break;
            case TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT:
                if (item.getListItemType() == EditMenuItem.TYPE_LIST) {
                    openMemorySeatSelectionPopup();
                } else {
                    if (mAdapter != null && PersonalAccountUtilities.isTuneKnobSelection()) {
                        mAdapter.onSelectRadioButton(mSelectedItemPosition,TEXT_EDIT_PROFILE_LIST_ITEM_MEMORY_SEAT);
                    }
                    mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SELECTED_ITEM_INVALID);
                }
                break;
            case TEXT_EDIT_PROFILE_LIST_ITEM_DELETE_PROFILE:
                openDeleteProfile();
                break;
            case TEXT_EDIT_PROFILE_LIST_ITEM_PROFILE_INFO:
                openProfileInfo();
                break;
            case TEXT_EDIT_PROFILE_LIST_ITEM_VEHICLE_SETTINGS:
                openVehicleSettings();
                break;
            case TEXT_EDIT_PROFILE_LIST_ITEM_CONNECT_CLOUD:
                // Implementation of connected Profile App to be done here.
                openFcaAccount();
                break;
            case TEXT_EDIT_PROFILE_LIST_ITEM_TUTORIAL:
                openTutorialRequest();
                break;
            default:
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_SELECTED_ITEM_NO_ACTION_FOR_MENU);
                break;
        }
    }

    /**
     * @brief method to open the vehicle settings module.
     */
    private void openVehicleSettings() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_VEHICLE_SETTINGS);
        if (mContext != null) {
            Intent intent = mContext.getPackageManager().getLaunchIntentForPackage(VEHICLE_PACKAGE_NAME);
            if (intent != null) {
                intent.putExtra(VEHICLE_SETTINGS_BUNDLE_TYPE, VEHICLE_SETTINGS_BUNDLE_VALUE);
            }
            startActivity(intent);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_VEHICLE_SETTINGS_NULL_CONTEXT);
        }
    }

    /**
     * @brief Method to open Tutorial.
     */
    private void openTutorialRequest() {
        mProfileEditTabPresenter.notifyAppEvent(PersonalAccountConstants
                .AppEventType.TUTORIAL_REQUEST);
    }

    /**
     * @brief Method to open FCA account.
     */
    private void openFcaAccount() {
        mProfileEditTabPresenter.notifyAppEvent(PersonalAccountConstants
                .AppEventType.FCA_BUTTON_PRESS);
    }

    /**
     * @brief method to delete the selected profile.
     */
    private void openDeleteProfile() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_DELETE_PROFILE);
        if (!mIsShowing) {
            Fragment parentFragment = getParentFragment();
            if (getFragmentManager() != null) {
                mIsShowing = true;
                unregisterTuneKnobEvents();
                mIsDeletePopupShowing = true;
                PersonalAccountDeletePopup profileDeletePopup =
                        new PersonalAccountDeletePopup(mContext.getApplicationContext());
                profileDeletePopup.setmDeleteCompleteListener(() -> {
                    mLogUtility.info(LogUtilityConstants.PA_DELETE_FRAGMENT_DELETE_SUCCESS);
                    if (parentFragment instanceof PersonalAccountBaseFragment) {
                        ((PersonalAccountBaseFragment) parentFragment).switchTabView(UiConstants
                                .ALL_PROFILE_TAB_INDEX, DEFAULT_STATUS_FALSE);
                        if (mContext != null) {
                            PersonalAccountPopupPresenter.getInstance(mContext).dismissAllPopup();
                        }
                        ((PersonalAccountBaseFragment) parentFragment).onSwitchToLastAccount();
                    } else {
                        mLogUtility.info(LogUtilityConstants.PA_DELETE_POPUP_ON_DELETE_SUCCESS_ERROR);
                    }
                });
                profileDeletePopup.showPopup(mActiveAccountData);
                profileDeletePopup.setDismissListener(new PersonalAccountDeletePopup.OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        mIsShowing = false;
                        mIsDeletePopupShowing = false;
                        registerTuneKnobEventsOnPopUpDismiss();
                    }
                });
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_DELETE_PROFILE_NULL_FRAGMENT_MANAGER);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_DELETE_PROFILE_NULL_FRAGMENT);
        }
    }

    /**
     * @brief method to show memory seat saved popup.
     */
    private void openMemorySeatSavePopup(boolean hardKeyClickStatus) {
        if (!mIsShowing) {
            FragmentTransaction memorySeatSaveTransaction;
            if (getFragmentManager() != null) {
                mIsShowing = true;
                unregisterTuneKnobEvents();
                memorySeatSaveTransaction = getFragmentManager().beginTransaction();
                Bundle bundle = new Bundle();
                MemorySeatSavePopupFragment memorySeatSavePopupFragment = new MemorySeatSavePopupFragment();
                bundle.putString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY, mActiveAccountData.getName());
                bundle.putBoolean(UiConstants.HARD_KEY_CLICK_BUNDLE_KEY, hardKeyClickStatus);
                memorySeatSavePopupFragment.setArguments(bundle);
                memorySeatSavePopupFragment.setOnDismissListener(new PersonalAccountDialogFragment
                        .OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        mIsShowing = false;
                        registerTuneKnobEventsOnPopUpDismiss();
                    }
                });
                memorySeatSavePopupFragment.show(memorySeatSaveTransaction,
                        UiConstants.PA_MEMORY_SEAT_SAVE_POPUP_FRAGMENT);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_MEMORYSEAT_SAVE_POPUP_NULL_FRAGMENT_MANAGER);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_MEMORYSEAT_SAVE_POPUP_NULL_FRAGMENT);
        }
    }


    /**
     * @brief method to display profile info
     */
    private void openProfileInfo() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_PROFILE_INFO);
        if (!mIsShowing) {
            FragmentTransaction infoProfileTransaction;
            if (getFragmentManager() != null) {
                mIsShowing = true;
                unregisterTuneKnobEvents();
                infoProfileTransaction = getFragmentManager().beginTransaction();
                PersonalAccountInfoDialogFragment newFragment = new PersonalAccountInfoDialogFragment();
                int vehicleModel = mProfileEditTabPresenter.getVehicleModel();
                newFragment.setVehicleModel(vehicleModel);
                newFragment.show(infoProfileTransaction, UiConstants.PA_INFO_FRAGMENT);
                newFragment.setOnDismissListener(new PersonalAccountDialogFragment.OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        mIsShowing = false;
                        registerTuneKnobEventsOnPopUpDismiss();
                    }
                });
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_PROFILE_INFO_NULL_FRAGMENT_MANAGER);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_PROFILE_INFO_NULL_FRAGMENT);
        }
    }

    /**
     * @brief Method to initialise scroll bar position
     */
    private void initialiseScrollBar() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_INITIALISE_SCROLL_BAR);
        // Vertical ScrollBar initialization.
        mEditListRecyclerView.getViewTreeObserver()
                .addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (isCustomScrollBarEnabled()) {
                            int initialPosition = 0;
                            int max = mEditListRecyclerView.computeVerticalScrollRange()
                                    - mEditListRecyclerView.computeVerticalScrollExtent();
                            if (mDisplacement > 0) {
                                mScroll.initialize(max, mDisplacement, mEditListRecyclerView);
                            } else {
                                mScroll.initialize(max, initialPosition, mEditListRecyclerView);
                                mDisplacement = initialPosition;
                            }
                            mEditListRecyclerView.getViewTreeObserver()
                                    .removeOnGlobalLayoutListener(this);
                            mEditListRecyclerView.setVerticalScrollBarEnabled(false);
                            mEditListRecyclerView.setFastScrollEnabled(false);
                        } else {
                            mListPageScrollerFragment.initialize(mEditListRecyclerView.getHeight());
                            mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
                            mEditListRecyclerView.setFastScrollEnabled(true);
                        }
                    }
                });
    }

    /**
     * @brief Method for edit list in Edit Profile
     */
    private void editListSelection() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_EDIT_LIST_SELECTION);
        if (mActiveAccountData != null) {
            int mVehicleModel = mProfileEditTabPresenter.getVehicleModel();
            int popUpSize = mActiveAccountData.getPopUpSize();
            int memorySeat = mActiveAccountData.getMemorySeat();
            List<EditMenuItem> menuItems = EditMenuManager
                    .getEditItemList(mVehicleModel, mScreenResolution.getScreenSize(),
                            getContext(),
                            isMemorySeatAvailable(mVehicleModel));
            int ddStatus = mProfileEditTabPresenter.getDriverDistractionStatus();

            if (mAdapter == null) {
                mAdapter = new EditPersonalAccountListAdapter(getContext(), menuItems,
                        popUpSize, memorySeat, mActiveAccountData.getName(), isEnableMemorySeatNone(), this);
                mAdapter.setDistractionStatus(ddStatus == PersonalAccountConstants.JudgmentState.RESTRICTED);
                mEditListRecyclerView.setAdapter(mAdapter);
            } else {
                mAdapter.setDistractionStatus(ddStatus == PersonalAccountConstants.JudgmentState.RESTRICTED);
                mAdapter.setAccountName(mActiveAccountData.getName());
                mAdapter.setProfilePopupSize(popUpSize);
                mAdapter.setProfileMemorySeat(memorySeat);
                mAdapter.setProfileMemorySeatNoneEnable(isEnableMemorySeatNone());
                mAdapter.notifyDataSetChanged();
            }
        }
    }

    /**
     * @brief Method to update the Edit Profile View.
     */
    public void updatedEditProfileView(boolean isScrollToTop) {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_UPDATE_EDIT_VIEW);
        mProfileEditTabPresenter.getActiveProfile();
        if (!PersonalAccountUtilities.isTuneKnobSelection()) {
            mSelectedItemPosition = UiConstants.INVALID_POSITION;
        }
        mEditListRecyclerView.post(new Runnable() {
            @Override
            public void run() {
                if (!PersonalAccountUtilities.isTuneKnobSelection() && isScrollToTop) {
                    mEditListRecyclerView.scrollToPosition(UiConstants.SCROLL_INDEX_ZERO);
                }
                if (mAdapter != null) {
                    mAdapter.updateSelectedListItem(mSelectedItemPosition,
                            PersonalAccountUtilities.isTuneKnobSelection());
                }
            }
        });
    }

    /**
     * @brief Method is called when edit fragment is resumed.
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ON_RESUME);
        checkNewProfileSetup();
        updatedEditProfileView(true);
    }

    /**
     * @brief Method is called when edit fragment is stopped.
     */
    @Override
    public void onStop() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ON_STOP);
        super.onStop();
    }

    /**
     * @brief Method is called when edit tab fragment is destroyed.
     */
    @Override
    public void onDestroyView() {
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext()).removeRootUpdate(UiConstants.PA_EDIT_TAB_FRAGMENT);
        }
        if (mAdapter != null) {
            mAdapter.nullifyCalBackInstance();
            mAdapter = null;
        }
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ON_DESTROY_VIEW);
        setmContextAvailable(false);
        mContext = null;
        super.onDestroyView();
    }

    /**
     * @brief Method to launch Edit Avatar fragment
     */
    private void openEditAvatar() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_EDIT_AVATAR);
        if (!mIsShowing) {
            FragmentTransaction editAvatarTransaction;
            if (getFragmentManager() != null) {
                mIsShowing = true;
                unregisterTuneKnobEvents();
                PersonalAccountUtilities.setAvatarPageMode(UiConstants.CHANGE_AVATAR_MODE);

                int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
                if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    PersonalAccountAvatarCategoryFragment newFragment = new PersonalAccountAvatarCategoryFragment();
                    newFragment.setFullScreen(false);
                    Bundle bundle = new Bundle();
                    bundle.putInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY, mActiveAccountData.getId());
                    bundle.putParcelable(UiConstants.ACCOUNT_AVATAR_BUNDLE_KEY, mActiveAccountData.getAvatarData());
                    bundle.putString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY, mActiveAccountData.getName());
                    bundle.putString(UiConstants.MODE, UiConstants.CHANGE_AVATAR_MODE);
                    newFragment.setArguments(bundle);
                    PersonalAccountUtilities.setEditAvatar(true);
                    newFragment.setOnDismissListener(new PersonalAccountDialogFragment.OnDismissListener() {
                        @Override
                        public void onDismiss() {
                            mIsShowing = false;
                            registerTuneKnobEventsOnPopUpDismiss();
                        }
                    });
                    newFragment.setOnSaveAvatarListener(new PersonalAccountChangeAvatarFragment.OnSaveAvatarListener() {
                        @Override
                        public void onSaveAvatar() {
                            mIsShowing = false;
                        }
                    });
                    FragmentTransaction chooseAvatarTransaction = getFragmentManager().beginTransaction();
                    newFragment.show(chooseAvatarTransaction, UiConstants.PA_AVATAR_CATEGORY_FRAGMENT);

                } else {
                    editAvatarTransaction = getFragmentManager().beginTransaction();
                    Bundle bundle = new Bundle();
                    bundle.putInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY, mActiveAccountData.getId());
                    bundle.putParcelable(UiConstants.ACCOUNT_AVATAR_BUNDLE_KEY, mActiveAccountData.getAvatarData());
                    bundle.putString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY, mActiveAccountData.getName());
                    PersonalAccountUtilities.setEditAvatar(true);
                    PersonalAccountChangeAvatarFragment profileChangeAvatarFragment
                            = new PersonalAccountChangeAvatarFragment();
                    profileChangeAvatarFragment.setFullScreen(false);
                    profileChangeAvatarFragment.setArguments(bundle);
                    profileChangeAvatarFragment.setOnDismissListener(new PersonalAccountDialogFragment
                            .OnDismissListener() {
                        @Override
                        public void onDismiss() {
                            mIsShowing = false;
                            registerTuneKnobEventsOnPopUpDismiss();
                        }
                    });
                    profileChangeAvatarFragment.show(editAvatarTransaction, UiConstants
                            .PA_CHANGE_AVATAR_FRAGMENT);
                }

            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_EDIT_AVATAR_NULL_FRAGMENT_MANAGER);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_EDIT_AVATAR_NULL_FRAGMENT);
        }
    }

    /**
     * @brief Method to launch Edit Profile name fragment
     */
    private void openEditProfileName() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_EDIT_NAME);
        if (!mIsShowing) {
            if (getFragmentManager() != null) {
                mIsShowing = true;
                unregisterTuneKnobEvents();
                FragmentTransaction changeNameTransaction;
                changeNameTransaction = getFragmentManager().beginTransaction();
                PersonalAccountChangeNameFragment profileChangeNameFragment = new
                        PersonalAccountChangeNameFragment();
                profileChangeNameFragment.setFullScreen(false);
                Bundle bundle = new Bundle();
                bundle.putInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY, mActiveAccountData.getId());
                bundle.putString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY, mActiveAccountData.getName());
                profileChangeNameFragment.setArguments(bundle);
                profileChangeNameFragment.setOnDismissListener(new PersonalAccountDialogFragment
                        .OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        mIsShowing = false;
                        registerTuneKnobEventsOnPopUpDismiss();
                    }
                });
                profileChangeNameFragment.show(changeNameTransaction, UiConstants
                        .PA_CHANGE_NAME_FRAGMENT);

            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_EDIT_PROFILE_NAME_NULL_FRAGMENT_MANAGER);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_EDIT_PROFILE_NAME_NULL_FRAGMENT);
        }
    }

    /**
     * @brief Method to launch Edit Welcome Popup fragment
     */
    private void openEditWelcomePopup() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_EDIT_POPUP);
        PersonalAccountData activeAccountData = mProfileEditTabPresenter.getProfileData();
        mWelcomePopupVisibleStatus = true;
        if (!mIsShowing) {
            FragmentTransaction popupSizeTransaction;
            if (getFragmentManager() != null) {
                mIsShowing = true;
                unregisterTuneKnobEvents();
                popupSizeTransaction = getFragmentManager().beginTransaction();
                PersonalAccountChangePopupSizeFragment profileChangePopupSizeFragment = new
                        PersonalAccountChangePopupSizeFragment();
                Bundle bundle = new Bundle();
                bundle.putInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY, activeAccountData.getId());
                bundle.putInt(UiConstants.ACCOUNT_POPUP_SIZE_BUNDLE_KEY, activeAccountData.getPopUpSize());
                profileChangePopupSizeFragment.setArguments(bundle);
                profileChangePopupSizeFragment.setOnDismissListener(new PersonalAccountDialogFragment
                        .OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        mIsShowing = false;
                        mWelcomePopupVisibleStatus = false;
                        registerTuneKnobEventsOnPopUpDismiss();
                    }
                });
                profileChangePopupSizeFragment.show(popupSizeTransaction, UiConstants
                        .PA_POPUP_SIZE_FRAGMENT);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_EDIT_WELCOME_POPUP_NULL_FRAGMENT_MANAGER);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_EDIT_WELCOME_POPUP_NULL_FRAGMENT);
        }
    }

    /**
     * @brief Method to enable Memory seat none available
     * @return boolean enable Memory seat none
     */
    private boolean isEnableMemorySeatNone() {
        boolean isEnable = false;
        List<PersonalAccountData> personalAccountDataList = getProfileDetails();
        if (!personalAccountDataList.isEmpty()) {
            if (personalAccountDataList.size() > 2) {
                isEnable = true;
            }
        }
        return isEnable;
    }

    /**
     * @brief Method to launch Memory seat selection popup
     */
    private void openMemorySeatSelectionPopup() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_OPEN_MEMORY_SEAT_POPUP);
        mWelcomePopupVisibleStatus = true;
        if (!mIsShowing) {
            FragmentTransaction memorySeatSelectionTransaction;
            if (getFragmentManager() != null) {
                mIsShowing = true;
                unregisterTuneKnobEvents();
                memorySeatSelectionTransaction = getFragmentManager().beginTransaction();
                Bundle bundle = new Bundle();
                bundle.putInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY, mActiveAccountData.getId());
                bundle.putInt(UiConstants.ACCOUNT_MEMORY_SEAT_BUNDLE_KEY, mActiveAccountData.getMemorySeat());
                bundle.putBoolean(UiConstants.ACCOUNT_MEMORY_SEAT_ENABLE_NONE_BUNDLE_KEY, isEnableMemorySeatNone());
                PersonalAccountChangeMemorySeatFragment profileChangeMemorySeatFragment = new
                        PersonalAccountChangeMemorySeatFragment();
                profileChangeMemorySeatFragment.setArguments(bundle);
                profileChangeMemorySeatFragment.setOnDismissListener(new PersonalAccountDialogFragment
                        .OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        mIsShowing = false;
                        mWelcomePopupVisibleStatus = false;
                        registerTuneKnobEventsOnPopUpDismiss();
                    }
                });
                profileChangeMemorySeatFragment.show(memorySeatSelectionTransaction, UiConstants
                        .PA_MEMORY_SEAT_FRAGMENT);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_EDIT_FRAGMENT_OPEN_MEMORY_SEAT_SELECTION_POPUP_NULL_FRAGMENT_MANAGER);
            }
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_EDIT_FRAGMENT_OPEN_MEMORY_SEAT_SELECTION_POPUP_NULL_FRAGMENT);
        }
    }

    /**
     * @brief Method used to unregister tuneKnob events.
     */
    public void unregisterTuneKnobEvents() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_UNREGISTER_TUNE_KNOB);
        mProfileEditTabPresenter.tuneKnobUnRegisterService();
    }

    /**
     * @brief Method used to register tuneKnob events.
     */
    public void registerTuneKnobEvents() {
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_REGISTER_TUNE_KNOB);
        mProfileEditTabPresenter.tuneKnobRegisterService();
    }

    /**
     * @brief Method used to register tuneKnob events after tune knob dismiss.
     */
    public void registerTuneKnobEventsOnPopUpDismiss() {
        if (!PersonalAccountUtilities.ismModuleSwitchStatus()) {
            registerTuneKnobEvents();
        }
    }

    /**
     * @brief Method used to update root view changes
     */
    @Override
    public void onRootViewUpdate() {
        editListSelection();
    }

    /**
     * @brief Method is called when fragment is first attached to its context
     * @param context : Instance of context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ON_ATTACH);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context).setRootUpdater(UiConstants.PA_EDIT_TAB_FRAGMENT, this);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_FRAGMENT_ON_ATTACH_NOT_PA_THEMEBASE_ACTIVITY);
        }
    }

    /**
     * @brief Method to update Edit Profile and All Profile fragments
     */
    @Override
    public void updateEditTabView() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_UPDATE_EDIT_VIEW);
        updateAccountScreens();
    }

    /**
     * @brief Method to update account screens.
     */
    public void updateAccountScreens() {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_UPDATE_SCREENS);
        if (getParentFragment() instanceof PersonalAccountBaseFragment) {
            ((PersonalAccountBaseFragment) getParentFragment()).updateEditTabView();
            ((PersonalAccountBaseFragment) getParentFragment()).updateAllTabView();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_EDIT_TAB_FRAGMENT_UPDATE_ACCOUNT_SCREENS_NULL_FRAGMENT);
        }
    }

    /**
     * @brief method to change avatar for profile setup
     */
    public void nweProfileSetupAvatarChange() {
        mIsShowing = false;
        openEditAvatar();
    }

    /**
     * @brief fetch Context Available status
     * @return isContextAvailable
     */
    public boolean ismContextAvailable() {
        return mIsContextAvailable;
    }

    /**
     * @brief set context status availabiity
     * @param contextAvailable : value to set context available
     */
    public void setmContextAvailable(boolean contextAvailable) {
        mIsContextAvailable = contextAvailable;
    }

    /**
     * @param status : true for visible; false for not visible
     * @brief DD popup visibility status.
     */
    @Override
    public void onDdPopupShowStatus(boolean status) {
        if (status) {
            unregisterTuneKnobEvents();
        } else {
            registerTuneKnobEvents();
        }
    }
}