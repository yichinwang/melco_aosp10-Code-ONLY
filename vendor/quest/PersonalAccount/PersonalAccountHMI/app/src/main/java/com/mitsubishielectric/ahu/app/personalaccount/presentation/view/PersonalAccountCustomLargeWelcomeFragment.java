/**
 @file          PersonalAccountCustomLargeWelcomeFragment.java
  * @brief       This file contains the account all tab presenter implementation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Binil S
 */


package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountCustomLargeWelcomePresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.PersonalAccountWelcomeListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;



public class PersonalAccountCustomLargeWelcomeFragment extends PersonalAccountDialogFragment implements IBasePager,
        AdapterView.OnItemClickListener, IRootUpdater, IPersonalAccountCustomLargeWelcomeView,
        View.OnClickListener, IWelcomePopupListListener {

    /**
     * Instance of PersonalAccountCustomLargeWelcomePresenter.
     */
    private final PersonalAccountCustomLargeWelcomePresenter mProfileLargeWelcomePresenter =
            new PersonalAccountCustomLargeWelcomePresenter(this);

    /**
     * Instance of LogUtility
     */
    private final LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);
    /**
     * Instance of FragmentLog
     */
    private final FragmentLog mFragmentLog = new FragmentLog(LogUtility.PA_HMI_FUNCTION_ID,
            PersonalAccountCustomLargeWelcomeFragment.class.getName());

    /**
     * The order of the source items currently in View.
     */
    private ArrayList<PersonalAccountData> mAllProfiles = new ArrayList<>();

    /**
     * Integer Variable to convert to millisecond
     */
    private int mMillisecondLong = 1000;

    /**
     * Application context.
     */
    private Context mContext;

    /**
     * Text view for current profile name display.
     */
    private TextView mProfileName;

    /**
     * Grid view for profile item display.
     */
    private GridView mProfileGridView;

    /**
     * Adapter for profile  account item.
     */
    private PersonalAccountWelcomeListAdapter mProfileItemAdapter;

    /*
     * Instance of Handler
     */
    private Handler mHandler = null;

    /**
     * @brief Method to to dismiss dialog after time out.
     */
    private Runnable mTimeOut = () -> dismissWelcomeWithBack();

    /**
     @brief method to get Instance
     */
    public static PersonalAccountCustomLargeWelcomeFragment getInstance() {
        PersonalAccountCustomLargeWelcomeFragment fragment = new PersonalAccountCustomLargeWelcomeFragment();
        return fragment;
    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater           : LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : View of profile all tab fragment.
     */

    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = null;
        if (savedInstanceState == null) {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ON_CREATE_VIEW);
            view = inflater.inflate(R.layout.fragment_profile_custom_large_welcome, container,
                    false);
            mContext = view.getContext();
            View dialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
            dialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            setFullScreen(false);
            LinearLayout sCloseButton = view.findViewById(R.id.layout_close_button);
            sCloseButton.setOnClickListener(this);
            Button sMoreOptions = view.findViewById(R.id.more_options);
            sMoreOptions.setOnClickListener(this);
            mProfileName = view.findViewById(R.id.welcome_name);
            mProfileGridView = view.findViewById(R.id.grid_view_dynamic_profile);
            mProfileGridView.setOnItemClickListener(this);
            setCancelable(true);
        }
        return view;
    }

    /**
     * @brief Method when view Created.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ON_VIEW_CREATED);
        // Load all profile tab view contents.
        loadAllProfileView();
        welcomePopupTimeOutStart();
    }

    /**
     * @brief Method to set active account name
     * @param accountName name of the active account
     */
    @Override
    public void setActiveAccount(String accountName) {
        String content = mContext.getString(hmi.common.resources.R.string.pa_title_welcome_popup);
        if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
            accountName = mContext.getString(hmi.common.resources.R.string.pa_default_account_name);
        } else if (accountName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
            accountName = mContext.getString(hmi.common.resources.R.string.pa_default_second_account_name);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_LARG_WEL_FRAG_SET_ACTV_ACC_CUSTOM);
        }
        String setText = String.format(content, accountName);
        mProfileName.setText(setText);
    }

    /**
     * @brief Method to update the custom large welcome popup title
     * @param personalAccountDataList list of personal account data
     */
    private void setCustomLargeWelcomePopUpTile(List<PersonalAccountData> personalAccountDataList) {
        String name = UiConstants.DEFAULT_NAME;
        Optional<PersonalAccountData> personalAccountData = personalAccountDataList.stream()
                .filter(x -> x.isSelected() == UiConstants.ACTIVE_ACCOUNT)
                .findFirst();
        if (personalAccountData.isPresent()) {
            name = personalAccountData.get().getName();
        }
        setActiveAccount(name);
    }

    /**
     * @brief Method when view clicked.
     * @param view : Clicked view.
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        switch (viewId) {
            case R.id.layout_close_button:
                dismissWelcomeWithBack();
                break;
            case R.id.more_options:
                moreOptions();
                break;
            default:
                mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_DISMISS_INVALID);
        }
    }

    /*
     * @brief Method to dismiss dialog and show home.
     */
    private void dismissWelcome() {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_DISMISS);
        if (mHandler != null) {
            welcomePopupTimeOutStop();
        }
        dismiss();
    }

    /*
     * @brief Method for module switch.
     */
    public void moduleSwitch() {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_DISMISS_MODULE_SWITCH);
        dismissWelcome();
    }

    /*
     * @brief Method to dismiss dialog when module switch.
     */
    private void dismissWelcomeWithBack() {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_DISMISS_BACK);
        if (mHandler != null) {
            welcomePopupTimeOutStop();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_LARG_WEL_FRAGMNT_DISMISS_WEL_BACK_HANDLER_NULL);
        }
        if (getActivity() != null) {
            getActivity().onBackPressed();
        }
    }

    /**
     * @brief Method to navigate to edit tab.
     */
    private void moreOptions() {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_MORE_OPTIONS);
        PersonalAccountPopupPresenter.getInstance(mContext).dismissAllPopup();
        dismissWelcome();
        getTargetFragment().onActivityResult(getTargetRequestCode(), UiConstants.RESULT_CODE_MORE_OPTIONS,
                getActivity().getIntent());
    }

    /**
     * @brief Method to start timer.
     */
    public void welcomePopupTimeOutStart() {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_TIME_START);
        mHandler = new Handler();
        mHandler.postDelayed(mTimeOut, UiConstants.POPUP_DISPLAY_TIMEOUT_ON_START * mMillisecondLong);

    }

    /**
     * @brief Method to stop timer.
     */
    public void welcomePopupTimeOutStop() {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_TIME_STOP);
        if (mHandler != null) {
            mHandler.removeCallbacks(mTimeOut);
            mHandler = null;
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_LARG_WEL_FRAGMNTWELPOPUP_TIME_STOP_HANDLER_NULL);
        }
    }


    /**
     * @param profileList : List of the currently available profiles.
     * @brief Method to update all profile view with available profiles.
     */
    @Override
    public void updatedAllProfileView(List<PersonalAccountData> profileList) {
        setCustomLargeWelcomePopUpTile(profileList);
        if (isAdded()) {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_LIST_ALL_PROFILES);
            mAllProfiles = (ArrayList<PersonalAccountData>) profileList;
            int profileSize = mAllProfiles.size();
            if (profileSize > UiConstants.MAX_PROFILE) {
                profileSize = UiConstants.MAX_PROFILE;
            }
            mProfileGridView.setNumColumns(profileSize);
            mProfileGridView.getLayoutParams()
                    .width = profileSize * getResources().getInteger(R.integer.welcome_profile_grid_width);
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_LIST_ALL_PROFILES_LIST_SIZE, profileSize);
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_LIST_MALL_PROFILES_SIZE, mAllProfiles.size());
            // Populate the adapter using the new profile list.
            if (mProfileItemAdapter == null) {
                mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_LIST_ADAPTER_NULL);
                mProfileItemAdapter = new PersonalAccountWelcomeListAdapter(getContext(),
                        mAllProfiles, this,
                        mProfileLargeWelcomePresenter.isMemorySeatApplicable());
                mProfileGridView.setAdapter(mProfileItemAdapter);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_LIST_ADAPTER_NOT_NULL);
                mProfileItemAdapter.reloadContents(profileList);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_LIST_ALL_PROFILES_LIST_NULL);
        }
    }

    /**
     * @brief Method to showDialog.
     */
    public void showDialog(PersonalAccountData accountData) {
        if (accountData != null) {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_SHOW_DIALOG);
        }
    }

    /**
     * @brief Overridden function called when the current tab is selected.
     */
    @Override
    public void onPageSelected() {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_PAGE_SELECTED);
    }

    /**
     * @brief Overridden function called when the current tab is not selected.
     */
    @Override
    public void onPageUnSelected() {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_PAGE_UNSELECTED);
    }

    /**
     * @brief Method is called when all tab fragment is resumed.
     */
    @Override
    public void onResume() {
        super.onResume();
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ON_RESUME);
        mFragmentLog.logOnResume();
    }


    /**
     * @param parent   : The AdapterView where the click happened.
     * @param view     : The view within the AdapterView that was clicked (this
     *                 will be a view provided by the adapter)
     * @param position : The position of the view in the adapter.
     * @param id       : The row id of the item that was clicked.
     * @brief Method to handle click event of grid view adapter item.
     */
    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ITEM_CLICK_POSITION, position);
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ITEM_CLICK_ID, (int) id);
        if (mAllProfiles != null) {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ITEM_CLICK_LIST_NOT_NULL);
            PersonalAccountData selectedAccount = mAllProfiles.get(position);
            int activeStatus = selectedAccount.isSelected();
            // Check whether the account is active to switch tab or switch account accordingly.
            if (activeStatus == UiConstants.ACTIVE_ACCOUNT) {
                mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ITEM_CLICK_ACTIVE_ACCOUNT);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ITEM_CLICK_SWITCH_ACCOUNT);
                mProfileLargeWelcomePresenter.switchAccount(selectedAccount.getId());
                dismissWelcomeWithBack();
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ITEM_CLICK_ALL_LIST_NULL);
        }
    }

    /**
     * @brief Method to load and reload All profile view.
     */
    public void loadAllProfileView() {
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_LOAD_VIEW);
        mProfileLargeWelcomePresenter.loadAllProfileView();
    }

    @Override
    public void enableRestrictionMode() {
        super.enableRestrictionMode();
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_DISTRACTION);
        dismissWelcomeWithBack();
    }

    /**
     * @param context : Instance of context
     * @brief Method is called when fragment is first attached to its context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ON_ATTACH_ENTRY);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context).setRootUpdater(UiConstants.PA_CUSTOM_WELCOME_FRAGMENT, this);
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_CUSTOM_LARG_WEL_FRAGMNT_ON_ATTACH_INVALID_CONTEXT);
        }
        mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ON_ATTACH_EXIT);
    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mProfileLargeWelcomePresenter.nullifyInstance();
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext())
                    .removeRootUpdate(UiConstants.PA_CUSTOM_WELCOME_FRAGMENT);
        }
    }

    /**
     * @brief Method used to update root view changes
     */
    @Override
    public void onRootViewUpdate() {
        if (mProfileItemAdapter != null) {
            mLogUtility.info(LogUtilityConstants.PA_CUSTOM_WELCOME_ON_ROOT_VIEW_UPDATE);
            mProfileItemAdapter.notifyDataSetChanged();
        }
    }
}
