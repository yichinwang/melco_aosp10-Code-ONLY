/**
 * @file        PersonalAccountChangeMemorySeatFragment.java
 * @brief       This Class loads of Profile Change Welcome Popup Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Senthilvadivu
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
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
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountChangeMemorySeatPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.Objects;



/**
 * @brief PersonalAccountChangeMemorySeatFragment loads the Fragment Change memory seat.
 */
public class PersonalAccountChangeMemorySeatFragment extends PersonalAccountDialogFragment implements
        IPersonalAccountChangePopupSizeView, View.OnClickListener, IRootUpdater {
    /**
     * Instance of Profile Change Welcome Popup Presenter.
     */
    private final PersonalAccountChangeMemorySeatPresenter mProfileProfileChangeMemorySeatPresenter =
            new PersonalAccountChangeMemorySeatPresenter(this);

    /**
     * Application context.
     */
    private Context mContext;

    /**
     * Instant of root view
     */
    private LinearLayout mRootView;

    /**
     * Info heading textview
     */
    private TextView mMemorySeatHeading;

    /**
     * Memory Seat none textview
     */
    private TextView mMemorySeatNone;

    /**
     * Button save
     */
    private Button mButtonMemorySeatSave;

    /**
     * Variable to hold Current active account.
     */
    private int mAccountId;

    /**
     * variable to hold current active memory seat.
     */
    private int mProfileMemorySeat;

    /**
     * Radio button for memory seat not available.
     */
    private RadioButton mRadioBtnNone;

    /**
     * Radio button for memory seat - one.
     */
    private RadioButton mRadioBtnOne;

    /**
     * Radio button for memory seat - two.
     */
    private RadioButton mRadioBtnTwo;

    /**
     * Framelayout for memory seat not available.
     */
    private FrameLayout mFramelayoutNone;

    /**
     * Framelayout for memory seat one.
     */
    private FrameLayout mFramelayoutOne;

    /**
     * Framelayout for memory seat two.
     */
    private FrameLayout mFramelayoutTwo;

    /**
     * Image for memory seat one.
     */
    private ImageView mImageviewOne;

    /**
     * Image for memory seat two.
     */
    private ImageView mImageviewTwo;

    /**
     * Image for memory seat two.
     */
    private LinearLayout mRejectToneLayout1;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Decor View for dialog.
     */
    private View mDialogDecorView;

    /**
     * variable to enable none option in memory seat preference.
     */
    private boolean mProfileMemorySeatEnableNone;

    /**
     * Constructor of PersonalAccountChangeMemorySeatFragment class
     */
    public PersonalAccountChangeMemorySeatFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_MEMORY_SEAT_FRAGMENT_CONSTRUCTOR);
        super.setCancelable(false);
    }

    /**
     * @brief Method invokes when view is created.
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View : Profile Change for memory seat fragment view.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_MEMORY_SEAT_FRAGMENT_ON_CREATE_VIEW);
        mDialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
                .MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        View view = null;
        view = inflater.inflate(R.layout.fragment_dialog_memoryseat, container, false);
        mContext = view.getContext();
        return view;
    }

    /**
     * @brief Method invokes when view is created.
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @param view               : Profile Change for memory seat fragment view.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_MEMORY_SEAT_FRAGMENT_ON_VIEW_CREATED);
        loadComponents(view);
        if (getArguments() != null) {
            mAccountId = getArguments().getInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY);
            mProfileMemorySeat = getArguments().getInt(UiConstants
                    .ACCOUNT_MEMORY_SEAT_BUNDLE_KEY);
            mProfileMemorySeatEnableNone =  getArguments().getBoolean(UiConstants
                    .ACCOUNT_MEMORY_SEAT_ENABLE_NONE_BUNDLE_KEY);
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_CHANGE_MEM_SEAT_FRGMNT_ON_VIEW_CREATED_GET_ARGUMNTS_NULL);
        }
        mDialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

        mFramelayoutNone.setEnabled(mProfileMemorySeatEnableNone);
        mFramelayoutNone.setClickable(mProfileMemorySeatEnableNone);
        mRadioBtnNone.setEnabled(mProfileMemorySeatEnableNone);
        mRadioBtnNone.setClickable(mProfileMemorySeatEnableNone);
        mRejectToneLayout1.setVisibility(mProfileMemorySeatEnableNone ? View.GONE : View.VISIBLE);

        setupButtons(mProfileMemorySeat);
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
            mFramelayoutNone.setSelected(false);
            mFramelayoutOne.setSelected(false);
            mFramelayoutTwo.setSelected(false);
            int viewId = view.getId();
            switch (viewId) {
                case R.id.radio_btn_none:
                    mProfileMemorySeat = UiConstants.MEMORY_SEAT_NONE;
                    mFramelayoutNone.setSelected(true);
                    mFramelayoutNone.setEnabled(true);
                    mMemorySeatNone.setSelected(true);
                    mLogUtility.info(LogUtilityConstants
                            .PA_CHANGE_MEMORY_SEAT_FRAGMENT_ONCLICK_INSIDE_ONCLICK_OF_MEMORYSEAT, mProfileMemorySeat);
                    break;
                case R.id.radio_btn_one:
                    mProfileMemorySeat = UiConstants.MEMORY_SEAT_ONE;
                    mFramelayoutOne.setSelected(true);
                    mFramelayoutOne.setEnabled(true);
                    mImageviewOne.setSelected(true);
                    mLogUtility.info(LogUtilityConstants
                            .PA_CHANGE_MEMORY_SEAT_FRAGMENT_ONCLICK_INSIDE_ONCLICK_OF_MEMORYSEAT, mProfileMemorySeat);
                    break;
                case R.id.radio_btn_two:
                    mProfileMemorySeat = UiConstants.MEMORY_SEAT_TWO;
                    mFramelayoutTwo.setSelected(true);
                    mFramelayoutTwo.setEnabled(true);
                    mImageviewTwo.setSelected(true);
                    mLogUtility.info(LogUtilityConstants
                            .PA_CHANGE_MEMORY_SEAT_FRAGMENT_ONCLICK_INSIDE_ONCLICK_OF_MEMORYSEAT, mProfileMemorySeat);
                    break;
                case R.id.button_memory_seat_save:
                    onSaveButtonClick();
                    break;
                case R.id.image_back_memory_seat_btn_layout:
                    dismiss();
                    break;
                case R.id.reject_tone_radio1:
                    onClickRejectToneLayout();
                    break;
                default:
                    mLogUtility.warn(LogUtilityConstants.PA_CHANGE_MEMORY_SEAT_FRAGMENT_ONCLICK_INVALID);
                    break;
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_MEMORY_SEAT_FRAGMENT_ONCLICK_VIEW_NULL);
        }
    }

    /**
     * @brief : Method used to handle save button press event.
     */
    private void onSaveButtonClick() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_SAVE_BTN_CLICK);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_POPUP_FRAGMENT_SAVE_BTN_CLICK_ACC_ID, mAccountId);
        mLogUtility.info(LogUtilityConstants
                .PA_CHANGE_POPUP_FRAGMENT_SAVE_BTN_CLICK_PROFILE_MEMORY_SEAT, mProfileMemorySeat);
        mProfileProfileChangeMemorySeatPresenter
                .saveMemorySeatAccount(mAccountId, mProfileMemorySeat);
    }

    /**
     * @brief : Method used to handle save button press event.
     */
    private void onClickRejectToneLayout() {
        mProfileProfileChangeMemorySeatPresenter.playBonkTone();
    }

    /**
     * @brief Method to set up button click listener.
     * @param memorySeat : Popup size.
     */
    private void setupButtons(int memorySeat) {
        mFramelayoutNone.setSelected(false);
        mFramelayoutOne.setSelected(false);
        mFramelayoutTwo.setSelected(false);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_MEMORY_SEAT_FRAGMENT_SET_BTN_POPUP_SIZE, memorySeat);
        switch (memorySeat) {
            case UiConstants.MEMORY_SEAT_NONE:
                mFramelayoutNone.setSelected(true);
                break;
            case UiConstants.MEMORY_SEAT_ONE:
                mFramelayoutOne.setSelected(true);
                break;
            case UiConstants.MEMORY_SEAT_TWO:
                mFramelayoutTwo.setSelected(true);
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
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_MEMORY_SEAT_FRAGMENT_LOAD_COMPONENTS);
        mRootView = view.findViewById(R.id.linear_layout_profile_activity);
        mMemorySeatHeading = view.findViewById(R.id.text_change_memory_seat);
        mMemorySeatNone = view.findViewById(R.id.edit_profile_list_item_mem_seat_0);

        mFramelayoutNone = view.findViewById(R.id.frameLayout_radio1);
        mFramelayoutOne = view.findViewById(R.id.frameLayout_radio2);
        mFramelayoutTwo = view.findViewById(R.id.frameLayout_radio3);

        mRadioBtnNone = view.findViewById(R.id.radio_btn_none);
        mRadioBtnOne = view.findViewById(R.id.radio_btn_one);
        mRadioBtnTwo = view.findViewById(R.id.radio_btn_two);

        mImageviewOne = view.findViewById(R.id.edit_profile_list_item_mem_seat_1);
        mImageviewTwo = view.findViewById(R.id.edit_profile_list_item_mem_seat_2);

        mRejectToneLayout1 = view.findViewById(R.id.reject_tone_radio1);
        mRejectToneLayout1.setOnClickListener(this);

        // Set click listeners
        mRadioBtnNone.setOnClickListener(this);
        mRadioBtnOne.setOnClickListener(this);
        mRadioBtnTwo.setOnClickListener(this);

        LinearLayout imageBackLayout = view.findViewById(R.id.image_back_memory_seat_btn_layout);
        imageBackLayout.setOnClickListener(this);

        mButtonMemorySeatSave = view.findViewById(R.id.button_memory_seat_save);
        mButtonMemorySeatSave.setOnClickListener(this);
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
                    .setRootUpdater(UiConstants.PA_MEMORY_SEAT_FRAGMENT, this);
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_CHNG_MEM_SEAT_FRGMNT_ONATTACH_CNTXT_IS_NOT_AN_INSTNC_OF_PATHEME);
        }
    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext()).removeRootUpdate(UiConstants.PA_MEMORY_SEAT_FRAGMENT);
        }
        mProfileProfileChangeMemorySeatPresenter.nullifyInstance();
        super.onDestroyView();
    }


    /**
     * @breif Method to update root view
     */
    @Override
    public void onRootViewUpdate() {
        if (getActivity() != null) {
            mContext = getActivity().getApplicationContext();
            if (mContext != null) {
                if (mMemorySeatHeading != null) {
                    mMemorySeatHeading.setText(mContext.getString(hmi.common.resources
                            .R.string.pa_text_edit_profile_list_item_memory_seat_new));
                }
                if (mButtonMemorySeatSave != null) {
                    mButtonMemorySeatSave.setText(mContext.getString(hmi.common.resources
                            .R.string.pa_action_btn_memory_seat_save));
                }
                if (mMemorySeatNone != null) {
                    mMemorySeatNone.setText(mContext.getString(hmi.common.resources
                            .R.string.pa_memory_seat_action_btn_none_text));
                }
            }
        }
    }

    @Override
    public void updateEditTabView() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_MEMORY_SEAT_FRAGMENT_UPDATE_EDIT_VIEW);
        updateAccountScreens();
    }
}
