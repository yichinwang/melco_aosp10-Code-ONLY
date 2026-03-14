/**
 * @file        PersonalAccountChooseAvatarFragment.java
 * @brief       This Class loads of Profile Choose Avatar Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.INVALID_DATA_VALUE;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountChooseAvatarPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;
import java.util.Objects;


/**
 * @brief PersonalAccountChooseAvatarFragment loads the Fragment Choose Avatar.
 */
public class PersonalAccountChooseAvatarFragment extends PersonalAccountChangeAvatarFragment implements
        IPersonalAccountChooseAvatarView, PersonalAccountDialogFragment.OnDismissListener, View.OnClickListener {

    /**
     * New profile data instance.
     */
    private PersonalAccountData mNewPersonalAccountData;

    /**
     * active account name
     */
    private String mAccountName;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * selectedCategory
     */
    private String mSelectedAvatarCategory;

    /**
     * Instance of PersonalAccountChooseAvatarPresenter.
     */
    private final PersonalAccountChooseAvatarPresenter mProfileAvatarPresenter =
            new PersonalAccountChooseAvatarPresenter(this);

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of OnBackListener.
     */
    private IBackDismissListener mOnBackListener;

    /**
     * @brief Constructor of PersonalAccountChooseAvatarFragment.
     */
    public PersonalAccountChooseAvatarFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_CONSTRUCTOR);
        // Set cancelable as false.
        super.setCancelable(false);
    }

    /**
     * @brief Method invokes when view is created.
     * @param view : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mContext = getActivity().getApplicationContext();
        View dialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_ON_CREATE_VIEW);
        if (getArguments() != null) {
            mNewPersonalAccountData = getArguments().getParcelable(UiConstants.PA_DATA_BUNDLE_KEY);
            mAccountName = getArguments().getString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY);

            int screenSize = ScreenResolution.getInstance(getContext()).getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mSelectedAvatarCategory = getArguments().getString(UiConstants.AVATAR_SELECTED_CATEGORY);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_ONVIEW_CREATED_NULL_ACC_DATA);
        }

        // Fetch and display textHeading value from external apk
        TextView textHeading = view.findViewById(R.id.text_change_avatar_title);
        textHeading.setText(getString(hmi.common.resources.R.string.pa_title_choose_avatar));

        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            mProfileAvatarPresenter.getAvatarByCategory(mSelectedAvatarCategory);
        } else {
            mProfileAvatarPresenter.getAvailableAvatarCategory(PersonalAccountUtilities.isEditAvatar(),
                    INVALID_DATA_VALUE);
        }

        LinearLayout mCancelLinearLayout = view.findViewById(R.id.image_cancel_btn_container);
        mCancelLinearLayout.setOnClickListener(this);

        LinearLayout backLinearLayout = view.findViewById(R.id.image_back_btn_container);
        backLinearLayout.setOnClickListener(this);

        mCancelLinearLayout.setVisibility(View.VISIBLE);

        // Fetch and display button text from external apk
        Button buttonChoose = view.findViewById(R.id.button_change_avatar);
        Button buttonCancel = view.findViewById(R.id.button_cancel_avatar);
        // Click listener for next button.
        buttonChoose.setOnClickListener(this);
        buttonCancel.setOnClickListener(this);
    }

    /**
     * @brief Method to update all the avatar.
     * @param availableAvatars : List of avatar.
     */
    @Override
    public void updateAvatarView(List<PersonalAvatarData> availableAvatars) {
        mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_UPDATE_AVATAR_VIEW);
        updateAllAvatarView(availableAvatars, UiConstants.CHOOSE_AVATAR_MODE);
    }

    /**
     * @brief Method to notify profile creation success.
     * @param accountId : account id
     */
    @Override
    public void profileCreationSuccess(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_PROFILE_CREATION_SUCCESS);
        openPreferencePopUp(accountId);
        // Clear all dialogs.
        clearDialogs();
    }


    /**
     * @brief Method to notify profile creation failed.
     */
    @Override
    public void profileCreationFailed() {
        mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_PROFILE_CREATION_FAIL);
        clearDialogs();
    }

    @Override
    public void updateAvatarCategoryView(List<PersonalAvatarData> availableAvatars) {
        updateAllAvatarCategoryView(availableAvatars);
        mProfileAvatarPresenter.getAvatarByCategory(availableAvatars.get(0).getCategoryName());
    }

    /**
     * @brief Method to notify dialog dismissed.
     */
    @Override
    public void onDismiss() {
        mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_ON_DISMISS);
        // Hide the menu bar.
        hideMenuBar();
    }

    /**
     * @brief Method to handle avatar click events
     * @param view : Clicked View.
     */
    @Override
    public void onClick(View view) {
        super.onClick(view);
        int viewId = view.getId();
        mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_CLICK_ID, viewId);
        if (viewId == R.id.button_change_avatar) {
            PersonalAvatarData selectedImage = PersonalAccountChooseAvatarFragment.super.getSelectedImage();
            if (selectedImage != null) {
                mNewPersonalAccountData.setAvatarData(selectedImage);
                mProfileAvatarPresenter.addProfile(mNewPersonalAccountData.getName(),
                        mNewPersonalAccountData.getAvatarData().getAvatarId(),
                        mNewPersonalAccountData.getCpaConnect());
            } else {
                mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_ONCLICK_NULL_IMAGE_SELECTED);
            }
        } else if (viewId == R.id.image_back_btn_container) {
            dismiss();
            mOnBackListener.onBack();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_ONCLICK_VIEW_ID_INVALID);
        }
    }

    /**
     * @brief Method is called on on start
     */
    @Override
    public void onStart() {
        super.onStart();
        showMenuAndStatusBar();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
                .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

    }

    /**
     * @brief Method to set back listener from screen.
     * @param onBackListener : Object of IBackDismissListener.
     */
    public void setOnBackListener(IBackDismissListener onBackListener) {
        mOnBackListener = onBackListener;
    }


    /**
     * @brief Method to open profile preference dialog fragment.
     * @param accountId : account id
     */
    private void openPreferencePopUp(int accountId) {
        mNewPersonalAccountData.setId(accountId);
        mLogUtility.info(LogUtilityConstants.PA_CHOOSE_AVATAR_FRAGMENT_OPEN_PREFERENCE_ACCOUNT_ID, accountId);
        if (getFragmentManager() != null) {
            PersonalAccountPreferencePopup preferencePopup = new PersonalAccountPreferencePopup(mContext);
            preferencePopup.setOnProfileCreationCompleteListener(() -> {
                mLogUtility.info(LogUtilityConstants.PA_PREFERENCE_POP_UP_PROFILE_CREATION_SUCCESS);
                Fragment parentFragment = getParentFragment();
                if (parentFragment != null && parentFragment instanceof PersonalAccountBaseFragment) {
                    mLogUtility.info(LogUtilityConstants
                            .PA_PREFERENCE_POP_UP_PROFILE_CREATION_SUCCESS_ENTRY);
                    PersonalAccountPopupPresenter.getInstance(mContext).dismissAllPopup();
                    ((PersonalAccountBaseFragment) parentFragment).onAccountLoading(mNewPersonalAccountData);
                } else {
                    mLogUtility.info(LogUtilityConstants
                            .PA_PREFERENCE_POP_UP_PROFILE_CREATION_SUCCESS_UNKNOWN_PPARENT_FRAGMENT);

                }
            });
            preferencePopup.showPopup(mNewPersonalAccountData);
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_CHOOSE_AVATAR_FRAGMENT_OPEN_PREFERENCE_POPUP_CHOOSE_PREFERENCETC_NULL);
        }
    }
}