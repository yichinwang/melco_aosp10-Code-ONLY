/**
 * @file        PersonalAccountChangePopupSizeFragment.java
 * @brief       This Class loads of Profile Change Welcome Popup Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountChangeWelcomePopupPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Objects;


/**
 * @brief PersonalAccountChangePopupSizeFragment loads the Fragment Change Welcome Popup.
 */
public class PersonalAccountChangePopupSizeFragment extends PersonalAccountDialogFragment implements
        IPersonalAccountChangePopupSizeView, View.OnClickListener, IRootUpdater {
    /**
     * Instance of Profile Change Welcome Popup Presenter.
     */
    private final PersonalAccountChangeWelcomePopupPresenter mProfileProfileChangeWelcomePopupPresenter =
            new PersonalAccountChangeWelcomePopupPresenter(this);

    /**
     * Info heading textview
     */
    private TextView mPopupSizeHeading;

    /**
     * Button save
     */
    private Button mButtonSave;

    /**
     * Instant of root view
     */
    private LinearLayout mRootView;

    /**
     * Variable to hold Current active account.
     */
    private int mAccountId;

    /**
     * variable to hold current active profile pop up size.
     */
    private int mProfilePopupSize;

    /**
     * Radio button for Small popup.
     */
    private RadioButton mRadioBtnSmall;

    /**
     * Radio button for Large popup.
     */
    private RadioButton mRadioBtnLarge;

    /**
     * Radio button for popup off.
     */
    private RadioButton mRadioBtnOff;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Decor View for dialog.
     */
    private View mDialogDecorView;

    /**
     * Constructor of PersonalAccountChangePopupSizeFragment class
     */

    public PersonalAccountChangePopupSizeFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_CONSTRUCTOR);
        super.setCancelable(false);
    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Profile Change Welcome Popup size fragment view.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_ON_CREATE_VIEW);
        mDialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
                .MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        return inflater.inflate(R.layout.fragment_dialog_popup_size, container, false);
    }

    /**
     * @brief Method invokes when view is created.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @param view               : Profile Change Welcome Popup size fragment view.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_ON_VIEW_CREATED);
        loadComponents(view);
        if (getArguments() != null) {
            mAccountId = getArguments().getInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY);
            mProfilePopupSize = getArguments().getInt(UiConstants
                    .ACCOUNT_POPUP_SIZE_BUNDLE_KEY);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_ONVIEW_CREATED_ARGUMENTS_NULL);
        }
        mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        setupButtons(mProfilePopupSize);
    }

    /**
     * @brief Method is called on start
     */
    @Override
    public void onStart() {
        super.onStart();
        mDialogDecorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        Objects.requireNonNull(getDialog().getWindow())
                .setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /**
     * @brief Method to handle click events.
     * @param view : view of click events.
     */
    @Override
    public void onClick(View view) {
        if (view != null) {
            mRadioBtnOff.setSelected(false);
            mRadioBtnSmall.setSelected(false);
            mRadioBtnLarge.setSelected(false);
            int viewId = view.getId();
            switch (viewId) {
                case R.id.radio_btn_small:
                    mProfilePopupSize = UiConstants.POPUP_SIZE_SMALL;
                    mRadioBtnSmall.setSelected(true);
                    break;
                case R.id.radio_btn_large:
                    mProfilePopupSize = UiConstants.POPUP_SIZE_LARGE;
                    mRadioBtnLarge.setSelected(true);
                    break;
                case R.id.radio_btn_off:
                    mProfilePopupSize = UiConstants.POPUP_SIZE_OFF;
                    mRadioBtnOff.setSelected(true);
                    break;
                case R.id.button_save:
                    onSaveButtonClick();
                    break;
                case R.id.image_back_btn_layout:
                    dismiss();
                    break;
                default:
                    mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_ONCLICK_INVALID);

                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_ONCLICK_VIEW_NULL);
        }
    }

    /**
     * @brief : Method used to handle save button press event.
     */
    private void onSaveButtonClick() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_SAVE_BTN_CLICK);
        mProfileProfileChangeWelcomePopupPresenter
                .setAccountPopupSize(mAccountId, mProfilePopupSize);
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
     * @brief Method to set up button click listener.
     * @param accountPopupSize : Popup size.
     */
    private void setupButtons(int accountPopupSize) {
        mRadioBtnOff.setSelected(false);
        mRadioBtnSmall.setSelected(false);
        mRadioBtnLarge.setSelected(false);

        mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_SET_BTN_POPUP_SIZE, accountPopupSize);
        switch (accountPopupSize) {
            case UiConstants.POPUP_SIZE_SMALL:
                mRadioBtnSmall.setChecked(true);
                mRadioBtnSmall.setSelected(true);
                break;
            case UiConstants.POPUP_SIZE_LARGE:
                mRadioBtnLarge.setChecked(true);
                mRadioBtnLarge.setSelected(true);
                break;
            case UiConstants.POPUP_SIZE_OFF:
                mRadioBtnOff.setChecked(true);
                mRadioBtnOff.setSelected(true);
                break;
            default:
                break;
        }
    }

    /**
     * @brief Method to load screen components.
     * @param view : Current View.
     */
    private void loadComponents(@NonNull View view) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_LOAD_COMPONENTS);
        mRootView = view.findViewById(R.id.linear_layout_profile_activity);
        mPopupSizeHeading = view.findViewById(R.id.text_change_popup_size);
        // Display image from external apk
        mRadioBtnOff = view.findViewById(R.id.radio_btn_off);

        // Display image from external apk
        mRadioBtnSmall = view.findViewById(R.id.radio_btn_small);

        // Display image from external apk
        mRadioBtnLarge = view.findViewById(R.id.radio_btn_large);

        // Set click listeners
        mRadioBtnOff.setOnClickListener(this);
        mRadioBtnSmall.setOnClickListener(this);
        mRadioBtnLarge.setOnClickListener(this);
        // Display image from external apk
        LinearLayout imageBackLayout = view.findViewById(R.id.image_back_btn_layout);
        imageBackLayout.setOnClickListener(this);

        // Display image from external apk
        mButtonSave = view.findViewById(R.id.button_save);
        mButtonSave.setOnClickListener(this);
    }

    /**
     * @brief Method is called when fragment is first attached to its context
     * @param context : Instance of context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context)
                    .setRootUpdater(UiConstants.PA_CHANGE_POPUP_SIZE_FRAGMENT, this);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_ONATTACH_CONTEXT_ISNOT_INSTANCE);
        }
    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext())
                    .removeRootUpdate(UiConstants.PA_CHANGE_POPUP_SIZE_FRAGMENT);
        }
        mProfileProfileChangeWelcomePopupPresenter.nullifyInstance();
        super.onDestroyView();
    }

    /**
     * @breif Method to update root view
     */
    @Override
    public void onRootViewUpdate() {
        if (getActivity() != null) {
            Context mContext = getActivity().getApplicationContext();
            if (mContext != null) {
                if (mPopupSizeHeading != null) {
                    mPopupSizeHeading.setText(mContext.getString(hmi.common.resources
                            .R.string.pa_title_dialog_popup_size_change));
                }
                if (mButtonSave != null) {
                    mButtonSave.setText(mContext.getString(hmi.common.resources
                            .R.string.pa_action_btn_save));
                }
                if (mRadioBtnOff != null) {
                    mRadioBtnOff.setText(mContext.getString(hmi.common.resources
                            .R.string.pa_action_dialog_popup_size_off));
                }
                if (mRadioBtnSmall != null) {
                    mRadioBtnSmall.setText(mContext.getString(hmi.common.resources
                            .R.string.pa_action_dialog_popup_size_small));
                }
                if (mRadioBtnLarge != null) {
                    mRadioBtnLarge.setText(mContext.getString(hmi.common.resources
                            .R.string.pa_action_dialog_popup_size_large));
                }
            }
        }
    }

    /**
     * @breif Lifecycle method which is invoked during fragment onPause
     */
    @Override
    public void onPause() {
        super.onPause();
        dismiss();
    }
}
