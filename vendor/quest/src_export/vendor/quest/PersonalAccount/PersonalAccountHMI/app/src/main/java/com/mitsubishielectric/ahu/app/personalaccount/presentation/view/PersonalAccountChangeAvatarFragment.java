/**
 * @file        PersonalAccountChangeAvatarFragment.java
 * @brief       This Class loads of Profile Change AvatarFragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager.widget.ViewPager;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountChangeAvatarPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.AvatarCategoryAdapter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.ChangeAvatarAdapter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.ChangeAvatarViewPagerAdapter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.avatar.CustomMultiPagerAvatar;
import com.mitsubishielectric.ahu.lib.commoncomponents.bankscroller.BankScroller;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;



/**
 * @brief PersonalAccountChangeAvatarFragment loads the Fragment Change Avatar.
 */
public class PersonalAccountChangeAvatarFragment extends PersonalAccountDialogFragment
        implements AvatarCategoryAdapter.OnItemSelectListener, IPersonalAccountChangeAvatarView,
        View.OnClickListener, PersonalAccountDialogFragment.OnDismissListener,
        IRootUpdater {


    /**
     * Constant to denote color resource type
     */
    private static final int AVATAR_RESOURCE_TYPE_COLOR = 2;

    /**
     * Variable to store screen size
     */
    protected int mScreenSize;

    /**
     * Instance of OnDismissListener.
     */
    protected OnSaveAvatarListener mOnSaveAvatarListener;

    /**
     * Instance of OnDismissListener.
     */
    protected OnSelectNewAvatarListener mOnSelectNewAvatarListener;

    /**
     * Textview for heading
     */
    private TextView mTextHeading;

    /**
     * Save Button
     */
    private Button mSaveButton;

    /**
     * Instance of mContext class
     */
    private Context mContext;

    /**
     * Variable for active account id.
     */
    private int mAccountId;

    /**
     * Variable for active account name.
     */
    private String mAccountName;

    /**
     * Variable for active avatar id.
     */
    private PersonalAvatarData mActiveAvatar;

    private int mSelectedAvatarId;

    /**
     * selectedCategory
     */
    private String mSelectedAvatarCategory;

    private List<PersonalAvatarData> mAvailableAvatarCategories;


    /**
     * Variable for active avatar id.
     */
    private PersonalAvatarData mSelectedPersonalAvatarData;

    private BankScroller mBankScroller;

    /**
     * Instance of Profile Change Avatar Presenter
     */
    private PersonalAccountChangeAvatarPresenter mProfileAvatarPresenter =
            new PersonalAccountChangeAvatarPresenter(this);

    /**
     * Instance of ChangeAvatarAdapter.
     */
    private ChangeAvatarAdapter mAvatarAdapter;

    private int mSelectedCategoryPosition = 0;

    /**
     * Array to keep the fragments for Pager.
     */
    private final ArrayList<Fragment> mPagerFragments = new ArrayList<>();

    private ChangeAvatarViewPagerAdapter mAdapterViewPager;

    private TabLayout mTabLayout;

    private TextView mCategoryNameTextview;

    /**
     * Selected avatar image to show near save button
     */
    private ImageView mImageView;


    private HashMap<Integer, ArrayList<PersonalAvatarData>> mAvatarPageList = new HashMap<>();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of IPersonalAccountAvatarDataSelected.
     */
    private IPersonalAccountAvatarDataSelected mPersonalAccountAvatarDataSelected;

    /**
     * Constructor for PersonalAccountChangeAvatarFragment class
     */
    public PersonalAccountChangeAvatarFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_CONSTRUCTOR);
        super.setCancelable(false);
    }

    /**
     * @brief Method to create and returns the mView hierarchy associated with the fragment.
     * @param inflater :            The LayoutInflater object that can be used to
     *                              inflate any views in the fragment,
     * @param container :            Parent mView that the fragment's UI should be attached to.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable
                                     Bundle savedInstanceState) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_ON_CREATE_VIEW);
        View dialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        dialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        return inflater.inflate(R.layout.fragment_dialog_change_avatar, container, false);
    }

    /**
     * @brief Method invokes when mView is created.
     * @param view :                Contains the mView to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED);
        mContext = view.getContext();
        if (getArguments() != null) {
            mAccountId = getArguments().getInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY);
            mActiveAvatar = getArguments().getParcelable(UiConstants.ACCOUNT_AVATAR_BUNDLE_KEY);
            mSelectedPersonalAvatarData = mActiveAvatar;
            mAccountName = getArguments().getString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY);
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_ACC_ID, mAccountId);
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_ACTIVE_AVATAR);
            mScreenSize = ScreenResolution.getInstance(getContext()).getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mSelectedAvatarCategory = getArguments().getString(UiConstants.AVATAR_SELECTED_CATEGORY);
            }
            mLogUtility.info(LogUtilityConstants
                    .PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_SELECTED_AVATAR_CATEGORY, mSelectedAvatarCategory);

        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_GET_ARGUMENTS_NULL);
        }

        mTextHeading = view.findViewById(R.id.text_change_avatar_title);
        View imageViewClose = view.findViewById(R.id.image_cancel_btn_container);
        mImageView = view.findViewById(R.id.image_selected_avatar);
        imageViewClose.setVisibility(View.VISIBLE);
        imageViewClose.setOnClickListener(this);
        setupButtons(view);

        if (PersonalAccountUtilities.isEditAvatar()) {
            onUpdateSelectedAvatarDataOnImageView(mSelectedPersonalAvatarData, mAccountName);
        }

        CustomMultiPagerAvatar vpPager = view.findViewById(R.id.multi_pager_custom);
        mCategoryNameTextview = view.findViewById(R.id.category_name_textview);
        mAdapterViewPager = new ChangeAvatarViewPagerAdapter(getChildFragmentManager());
        mTabLayout = view.findViewById(R.id.tab_layout);

        if (savedInstanceState == null) {
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mLogUtility.info(LogUtilityConstants
                                .PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_SELECTED_AVATAR_CATEGORY,
                        mSelectedAvatarCategory);
                if (mSelectedAvatarCategory != null) {
                    String avatarCategoryName = PersonalAccountUtilities.getResourceString(mContext,
                            mSelectedAvatarCategory);
                    mCategoryNameTextview.setText(avatarCategoryName);
                    mProfileAvatarPresenter.getAvatarByCategory(mSelectedAvatarCategory, UiConstants.DEFAULT_SELECTION);
                } else {
                    mLogUtility.info(LogUtilityConstants
                            .PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_SELECTED_AVATAR_CATEGORY_NULL);
                }
            } else {
                if (PersonalAccountUtilities.isEditAvatar()) {
                    mSelectedAvatarId = mActiveAvatar.getAvatarId();
                } else {
                    mSelectedAvatarId = UiConstants.INVALID_DATA_VALUE;
                }
                mLogUtility.info(LogUtilityConstants
                        .PA_CHANGE_AVATAR_FRAGMENT_ON_VIEW_CREATED_AVATAR_ID, mSelectedAvatarId);
                mProfileAvatarPresenter.getAvailableAvatarCategory(PersonalAccountUtilities.isEditAvatar(),
                        mSelectedAvatarId);
            }
        }
        if (!mPagerFragments.isEmpty()) {
            for (int i = CommonControlConstants.FIRST_PAGE; i < mPagerFragments.size(); i++) {
                mAdapterViewPager.addFragment(i, mPagerFragments.get(i));
            }
            PersonalAccountChangeAvatarFragment.MultiPagerOnPageChangeListener multiPagerOnPageChangeListener =
                    new PersonalAccountChangeAvatarFragment.MultiPagerOnPageChangeListener();
            vpPager.setOffscreenPageLimit(mAdapterViewPager.getCount());
            vpPager.setAdapter(mAdapterViewPager);
            vpPager.addOnPageChangeListener(multiPagerOnPageChangeListener);
        }
        mTabLayout.setupWithViewPager(vpPager, true);

        Button buttonCancel = view.findViewById(R.id.button_cancel_avatar);

        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            buttonCancel.setVisibility(View.GONE);
        } else {
            buttonCancel.setVisibility(View.VISIBLE);
        }
        buttonCancel.setOnClickListener(this);
    }

    /**
     * @brief Method is called on start
     */
    @Override
    public void onStart() {
        super.onStart();
        showMenuAndStatusBar();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(ViewGroup.LayoutParams
                .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /**
     * @brief Method is called on resume
     */
    @Override
    public void onResume() {
        super.onResume();
        mSaveButton.setEnabled(true);
    }

    /**
     * @brief Method when mView clicked.
     * @param view : Clicked mView.
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_CLICK_ID, viewId);
        switch (viewId) {
            case R.id.button_change_avatar:
                mSaveButton.setEnabled(false);
                PersonalAccountUtilities.setAvatarIdPosition(UiConstants.ACCOUNT_DEFAULT_SELECTED_IMAGE);
                PersonalAvatarData selectedAvatarData = getSelectedImage();
                if (selectedAvatarData != null) {
                    int avatarId = selectedAvatarData.getAvatarId();
                    mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_CLICK_AVATAR_ID, avatarId);
                    mProfileAvatarPresenter.setAccountAvatar(mAccountId, avatarId);
                } else {
                    mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_CLICK_NULL_AVATAR_DATA);
                }
                break;

            case R.id.image_back_btn_container:
                checkCancelNewProfileSetup();
                dismiss();
                break;

            case R.id.image_cancel_btn_container:
                checkCancelNewProfileSetup();
                PersonalAccountUtilities.setAvatarIdPosition(UiConstants.ACCOUNT_DEFAULT_SELECTED_IMAGE);
                mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_CLICK_IMAGE_CANCEL_BTN_CLICKED, viewId);
                if (PersonalAccountUtilities.isEditAvatar()) {
                    dismiss();
                } else {
                    openCancelConfirm();
                }
                break;

            case R.id.button_cancel_avatar:
                checkCancelNewProfileSetup();
                PersonalAccountUtilities.setAvatarIdPosition(UiConstants.ACCOUNT_DEFAULT_SELECTED_IMAGE);
                mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_CLICK_CANCEL_AVATAR_BTN_CLICKED, viewId);
                if (PersonalAccountUtilities.isEditAvatar()) {
                    dismiss();
                } else {
                    openCancelConfirm();
                }
                break;

            default:
                mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_CLICK_INVALID);
                break;
        }
    }

    /**
     * @brief method to check profile setup is cancelled
     */
    private void checkCancelNewProfileSetup() {
        if (PersonalAccountUtilities.isNewProfileSetupValue() != UiConstants.FINISH_PROFILE_SETUP) {
            PersonalAccountUtilities.setNewProfileSetupValue(UiConstants.FINISH_PROFILE_SETUP);
            updateAccountScreens();
        }
    }

    /**
     * @brief Method to update Edit Profile and All Profile fragments
     */
    @Override
    public void updateEditTabView() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_UPDATE_EDIT_VIEW);
        updateAccountScreens();
        if (mOnSaveAvatarListener != null) {
            mOnSaveAvatarListener.onSaveAvatar();
        }
        clearDialogs();
    }

    /**
     * @brief Method to update avatar selection view.
     * @param availableAvatars : List of avatar.
     */
    @Override
    public void updateAvatarView(List<PersonalAvatarData> availableAvatars) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_UPDATE_AVATAR_VIEW);
        List<PersonalAvatarData> avatarDataList = new ArrayList<>();
        if (mActiveAvatar.getCategoryName().equals(PersonalAccountUtilities.getSelectedCategory())) {
            avatarDataList.add(mActiveAvatar);
        }
        for (PersonalAvatarData avatarData : availableAvatars) {
            if (avatarData.getAvatarType() == AVATAR_RESOURCE_TYPE_COLOR && avatarData.getSecondResourceId()
                    .equalsIgnoreCase(mActiveAvatar.getSecondResourceId())) {
                mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_UPDATE_AVATAR_VIEW_SAME_RESOURCE_COLOR);
            } else {
                avatarDataList.add(avatarData);
            }
        }
    }

    @Override
    public void updateAllAvatarViewFiltering(List<PersonalAvatarData> availableAvatars, String mode) {
        mPagerFragments.clear();
        mAvatarPageList.clear();
        updateAllAvatarView(availableAvatars, mode);
        if (!mPagerFragments.isEmpty()) {
            mAdapterViewPager.clearFragments();
            for (int i = CommonControlConstants.FIRST_PAGE; i < mPagerFragments.size(); i++) {
                mAdapterViewPager.addFragment(i, mPagerFragments.get(i));
            }
            if (mAdapterViewPager.getCount() > 1) {
                mTabLayout.setVisibility(View.VISIBLE);
            } else {
                mTabLayout.setVisibility(View.INVISIBLE);
            }
        }
        mAdapterViewPager.notifyDataSetChanged();
    }

    @Override
    public void updateAllAvatarView(List<PersonalAvatarData> availableAvatars, String mode) {
        List<PersonalAvatarData> avatarDataList = new ArrayList<>();
        if (mActiveAvatar != null) {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_ALL_CATEGORY);
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                if (mActiveAvatar.getCategoryName().equals(mSelectedAvatarCategory)) {
                    mActiveAvatar.setAvatarSelected(UiConstants.DATA_VALUE_ONE);
                    avatarDataList.add(mActiveAvatar);
                }
            } else {
                if (PersonalAccountUtilities.getAvatarPageMode().equals(UiConstants.CHANGE_AVATAR_MODE)
                        && 0 == availableAvatars.size() && mActiveAvatar.getCategoryName()
                        .equals(mAvailableAvatarCategories.get(mSelectedCategoryPosition).getCategoryName())) {
                    mActiveAvatar.setAvatarSelected(UiConstants.DATA_VALUE_ONE);
                    avatarDataList.add(mActiveAvatar);
                }
            }
        }

        for (int i = 0; i < availableAvatars.size(); i++) {

            if (PersonalAccountUtilities.getAvatarPageMode().equals(UiConstants.CHANGE_AVATAR_MODE)) {
                if (mActiveAvatar != null) {
                    if (mActiveAvatar.getCategoryName().equals(availableAvatars.get(i).getCategoryName()) && i == 0) {
                        if (mScreenSize != CommonControlConstants.ScreenSize.SEVEN_INCH
                                && mScreenSize != CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                            if (mSelectedPersonalAvatarData == null) {
                                mActiveAvatar.setAvatarSelected(UiConstants.DATA_VALUE_ONE);
                            } else {
                                mActiveAvatar.setAvatarSelected(UiConstants.DATA_VALUE_ZERO);
                            }
                            avatarDataList.add(mActiveAvatar);
                        }
                    }

                }

                if ((availableAvatars.get(i).getAvatarType() == AVATAR_RESOURCE_TYPE_COLOR
                        && availableAvatars.get(i).getSecondResourceId()
                        .equalsIgnoreCase(mActiveAvatar.getSecondResourceId()))
                        || mActiveAvatar.getAvatarId() == availableAvatars.get(i).getAvatarId()) {
                    mLogUtility.info(LogUtilityConstants
                            .PA_CHANGE_AVATAR_FRAGMNT_UPDATE_ALL_AVATAR_VIEW_SAME_RESOURCE_COLOR);
                } else {
                    availableAvatars.get(i).setAvatarSelected(UiConstants.DATA_VALUE_ZERO);
                    avatarDataList.add(availableAvatars.get(i));
                }
            } else {
                if (mActiveAvatar == null && i == 0) {
                    availableAvatars.get(i).setAvatarSelected(UiConstants.DATA_VALUE_ONE);
                    avatarDataList.add(availableAvatars.get(i));

                } else {
                    availableAvatars.get(i).setAvatarSelected(UiConstants.DATA_VALUE_ZERO);
                    avatarDataList.add(availableAvatars.get(i));
                }
            }

        }

        int pageCountInt = (avatarDataList.size() != 0)
                ? (avatarDataList.size() / UiConstants.AVATAR_COUNT_PER_PAGE) : UiConstants.DATA_VALUE_ONE;
        int pageCount = (avatarDataList.size() % UiConstants.AVATAR_COUNT_PER_PAGE == 0)
                ? pageCountInt : (pageCountInt + 1);
        if (pageCount > 1) {
            mTabLayout.setVisibility(View.VISIBLE);
        } else {
            mTabLayout.setVisibility(View.INVISIBLE);
        }

        if (avatarDataList.size() != 0) {
            if (mScreenSize != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                mImageView.setVisibility(View.VISIBLE);
            }
            mSaveButton.setVisibility(View.VISIBLE);
            int avatarLimit = 0;
            for (int x = 0; x < pageCount; x++) {
                List<PersonalAvatarData> eachAvatarDataList = new ArrayList<>();
                int avatarLimitCounter = 0;
                for (int y = avatarLimit; y < avatarDataList.size(); y++) {
                    if (avatarLimitCounter < UiConstants.AVATAR_COUNT_PER_PAGE) {
                        avatarDataList.get(y).setmListedPage(x);
                        eachAvatarDataList.add(avatarDataList.get(y));
                        avatarLimitCounter++;
                    } else {
                        avatarLimit = avatarLimit + UiConstants.AVATAR_COUNT_PER_PAGE;
                        break;
                    }
                }
                mAvatarPageList.put(x, (ArrayList<PersonalAvatarData>) eachAvatarDataList);
            }
        } else {
            mImageView.setVisibility(View.GONE);
            mSaveButton.setVisibility(View.GONE);
            ArrayList<PersonalAvatarData> eachAvatarDataList = new ArrayList<>();
            mAvatarPageList.put(0, eachAvatarDataList);
        }
        PersonalAccountUtilities.clearAvatarAdapter();
        initSelectListener();

        for (int i = 0; i < pageCount; i++) {
            PersonalAccountAvatarDataFragment personalAccountAvatarDataFragment =
                    PersonalAccountAvatarDataFragment.newInstance(i, mAvatarPageList,
                    0, mAccountName, mPersonalAccountAvatarDataSelected);
            personalAccountAvatarDataFragment.setListener(mPersonalAccountAvatarDataSelected);
            mPagerFragments.add(personalAccountAvatarDataFragment);
        }

    }

    /**
     * method to initialize IPersonalAccountAvatarDataSelected
     */
    private void initSelectListener() {
        mPersonalAccountAvatarDataSelected = new IPersonalAccountAvatarDataSelected() {
            @Override
            public void updateSelectedAvatarData(PersonalAvatarData mPersonalAvatarData) {
                onUpdateSelectedAvatarData(mPersonalAvatarData);
            }

            @Override
            public void updateSelectedAvatarDataOnImageView(PersonalAvatarData mPersonalAvatarData,
                                                            String mAccountName) {
                onUpdateSelectedAvatarDataOnImageView(mPersonalAvatarData, mAccountName);
            }

            @Override
            public List<PersonalAvatarData> getAvatarList(int mPage) {
                return mAvatarPageList == null || mAvatarPageList.isEmpty()
                        ? new ArrayList<>() : mAvatarPageList.get(mPage);
            }
        };

    }

    @Override
    public void updateAllAvatarCategoryView(List<PersonalAvatarData> availableAvatarCategories) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_UPDATE_ALL_AVATAR_CATGRY_VIEW_LISTED);
        ArrayList<String> categoryList = new ArrayList<>();
        if (!availableAvatarCategories.isEmpty()) {
            for (int i = 0; i < availableAvatarCategories.size(); i++) {
                categoryList.add(availableAvatarCategories.get(i).getCategoryName());
                if (mActiveAvatar != null) {
                    if (mActiveAvatar.getCategoryName().equals(availableAvatarCategories.get(i).getCategoryName())) {
                        mSelectedCategoryPosition = i;
                    }
                }
            }
            String avatarCategoryName = PersonalAccountUtilities.getResourceString(mContext,
                    availableAvatarCategories.get(mSelectedCategoryPosition).getCategoryName());
            mCategoryNameTextview.setText(avatarCategoryName);
            int count = 0;
            for (String categoryName : categoryList) {
                String name = PersonalAccountUtilities.getResourceString(mContext, categoryName);
                categoryList.set(count, name);
                count++;
            }
            mBankScroller = BankScroller.getInstance(categoryList, "app_grp_vtl_arr_bt_bg",
                    "app_grp_vtl_arr_start_bt_bg", "app_grp_vtl_arr_end_bt_bg",
                    mSelectedCategoryPosition);
            mBankScroller.setIsStringId(false);
            mBankScroller.setClickListener(new BankScroller.ItemClickListener() {
                @Override
                public void onItemClick(String item) {

                }

                @Override
                public void onItemClick(String item, int position) {
                    mSelectedCategoryPosition = position;
                    String avatarCategoryName = PersonalAccountUtilities.getResourceString(mContext,
                            mAvailableAvatarCategories.get(position).getCategoryName());
                    mCategoryNameTextview.setText(avatarCategoryName);
                    PersonalAccountUtilities.setSelectedCategory(mAvailableAvatarCategories
                            .get(position).getCategoryName());
                    mProfileAvatarPresenter.getAvatarByCategory(mAvailableAvatarCategories
                            .get(position).getCategoryName(), UiConstants.ITEM_SELECTION);

                }

                @Override
                public void onItemClick(String item, int index, boolean isDisabled) {

                }
            });
            getChildFragmentManager().beginTransaction().replace(R.id.bank_scroll_container, mBankScroller).commit();


            mAvailableAvatarCategories = availableAvatarCategories;
            PersonalAccountUtilities.setSelectedCategory(mAvailableAvatarCategories
                    .get(mSelectedCategoryPosition).getCategoryName());
            mProfileAvatarPresenter.getAvatarByCategory(mAvailableAvatarCategories.get(mSelectedCategoryPosition)
                    .getCategoryName(), UiConstants.DEFAULT_SELECTION);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_AVAILABLE_AVATAR_CATEGORY_EMPTY);
        }
    }

    /**
     * @brief Method to notify dialog dismissed.
     */
    @Override
    public void onDismiss() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_ON_DISMISS);
        hideMenuBar();
    }

    /**
     * @brief Method to open cancel confirmation screen.
     */
    public void openCancelConfirm() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_OPEN_CANCEL_CONFIRM);
        // Action on close button click.
        if (getFragmentManager() != null) {
            FragmentTransaction cancelTransaction = getFragmentManager().beginTransaction();
            PersonalAccountConfirmDialogFragment cancelFragment = new PersonalAccountConfirmDialogFragment();
            cancelFragment.setOnDismissListener(this);
            cancelFragment.show(cancelTransaction, UiConstants
                    .PA_CANCEL_EDIT_FRAGMENT);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_OPEN_CANCEL_CONFIRM_CNCL_TRANSCTN_NULL);
        }
    }

    /**
     * @brief Method for click mView listening
     * @param view : Clicked mView.
     */
    private void setupButtons(View view) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_SETUP_BTN);
        if (view != null) {
            mSaveButton = view.findViewById(R.id.button_change_avatar);
            LinearLayout mCloSeLinearLayout = view.findViewById(R.id.image_back_btn_container);
            mCloSeLinearLayout.setOnClickListener(this);
            mSaveButton.setOnClickListener(this);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_SETUP_BTN_CLICKED_VIEW_NULL);
        }
    }

    /**
     * @brief Method to update Profile Avatar mView.
     * @return int : Selected Image.
     */
    public PersonalAvatarData getSelectedImage() {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_GET_SELECTED_IMAGE_ENTRY);
        PersonalAvatarData selectedAvatarId = null;
        if (mSelectedPersonalAvatarData != null) {
            selectedAvatarId = mSelectedPersonalAvatarData;
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_GET_SELECTED_IMAGE_ID,
                    selectedAvatarId.toString());
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_GET_SELECTED_IMAGE_AVATARDATA_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMENT_GET_SELECTED_IMAGE_EXIT);
        return selectedAvatarId;
    }

    /**
     * @param context : Instance of context
     * @brief Method is called when fragment is first attached to its context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context).setRootUpdater(UiConstants.PA_CHANGE_AVATAR_FRAGMENT, this);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMNT_ONATTACH_INVALID_INSTANCE);
        }
    }

    /**
     * @breif Method to update root view
     */
    @Override
    public void onRootViewUpdate() {
        if (mTextHeading != null && mContext != null) {
            mTextHeading.setText(mContext.getString(hmi.common.resources.R.string.pa_dialog_change_avatar_heading));
        }
        if (mAvatarAdapter != null) {
            mAvatarAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_FRAGMNT_ONROOT_VIEW_UPDATE_NULL);
        }
    }

    /**
     * @brief Method to update selected data.
     */
    private void onUpdateSelectedAvatarData(PersonalAvatarData mPersonalAvatarData) {
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_AVATAR_UPDATE_SELECTED);
        mSelectedPersonalAvatarData = mPersonalAvatarData;
        if (mOnSelectNewAvatarListener != null) {
            PersonalAccountUtilities.setSelectedCategory(mPersonalAvatarData.getCategoryName());
            mOnSelectNewAvatarListener.onSelectNewAvatar(mPersonalAvatarData);
        }
    }

    /**
     * @brief Method to set selected avatar near to save button
     * @param mPersonalAvatarData avatar details
     * @param mName account name
     */
    private void onUpdateSelectedAvatarDataOnImageView(PersonalAvatarData mPersonalAvatarData, String mName) {
        String imageResourceId = "";
        if (mPersonalAvatarData.getAvatarType() == UiConstants.AVATAR_TYPE_COLOR) {
            if (mName.equalsIgnoreCase(UiConstants.DEFAULT_NAME)) {
                mName = mContext.getString(
                        hmi.common.resources.R.string.pa_default_account_name);
            } else if (mName.equalsIgnoreCase(UiConstants.DEFAULT_SECOND_NAME)) {
                mName = mContext.getString(
                        hmi.common.resources.R.string.pa_default_second_account_name);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_CHNG_AVATAR_FRAGMENT_UPDTE_SELCTD_AVATAR_ONIMAG_VIEW_DEFAULT_NAME_NULL);
            }

            String text = mName.substring(UiConstants.ACCOUNT_NAME_BEGIN_INDEX,
                    UiConstants.ACCOUNT_NAME_FIRST_INDEX);
            String textColor = mPersonalAvatarData.getFirstResourceId();
            String textBackgroundColor = mPersonalAvatarData.getSecondResourceId();
            Bitmap colorBitmap = PersonalAccountUtilities
                    .getColorBasedBitmap(text, textColor, textBackgroundColor);
            mImageView.setImageDrawable(PersonalAccountUtilities.createRoundedBitmapDrawable(
                    mContext.getResources(), colorBitmap));
        } else {
            imageResourceId = mPersonalAvatarData.getFirstResourceId();
            Bitmap cBitmap = PersonalAccountUtilities.getAvatarBitmap(PersonalAccountUtilities
                    .getDrawableResource(mContext, imageResourceId));
            mImageView.setImageDrawable(PersonalAccountUtilities.createRoundedBitmapDrawable(
                    mContext.getResources(), cBitmap));
        }
    }

    @Override
    public void onItemSelect(int position) {
        /*TraceLog.log(Log.INFO, UiConstants.TAG, "  selected position : " + position);
        mSelectedCategoryPosition = position;
        //sAvatarCategoryAdapter.notifyDataSetChanged();
        PersonalAccountUtilities.setSelectedCategory(mAvailableAvatarCategories.get(position).getCategoryName());
        mProfileAvatarPresenter.getAvatarByCategory(mAvailableAvatarCategories.get(position).getCategoryName(),
                UiConstants.ITEM_SELECTION);*/

    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext())
                    .removeRootUpdate(UiConstants.PA_CHANGE_AVATAR_FRAGMENT);
        }
        mPersonalAccountAvatarDataSelected = null;
        mAvatarPageList.clear();
        mOnSaveAvatarListener = null;
        mOnSelectNewAvatarListener = null;
        mProfileAvatarPresenter.nullifyInstance();
        PersonalAccountUtilities.clearAvatarAdapter();
    }

    /**
     * @brief Method to set OnsaveAvatarListener
     * @param onSaveAvatarListener listener
     */
    public void setOnSaveAvatarListener(OnSaveAvatarListener onSaveAvatarListener) {
        mLogUtility.info(LogUtilityConstants.PA_DIALOG_FRAGMENT_DISMISS_LISTENER);
        mOnSaveAvatarListener = onSaveAvatarListener;
    }

    /**
     * @breif Method to set OnSelectNewAvatarListener
     */
    public void setOnSelectNewAvatarListener(OnSelectNewAvatarListener onSelectNewAvatarListener) {
        mOnSelectNewAvatarListener = onSelectNewAvatarListener;
    }


    public class MultiPagerOnPageChangeListener implements ViewPager.OnPageChangeListener {

        /**
         * @brief This method will be invoked when a new page becomes selected.
         * @param position : Position index of the new selected page.
         */
        @Override
        public void onPageSelected(int position) {
            PersonalAccountAvatarDataFragment.updateSelectedData(position, mSelectedPersonalAvatarData,
                    mPersonalAccountAvatarDataSelected.getAvatarList(position));
        }


        /**
         * @brief This method will be invoked when the current page is scrolled, either as part
         *        of a programmatically initiated smooth scroll or a user initiated touch scroll.
         * @param position : Position index of the first page currently being displayed.
         *                 Page position+1 will be visible if positionOffset is nonzero.
         * @param positionOffset : Value from [0, 1) indicating the offset from the page at position.
         * @param positionOffsetPixels : Value in pixels indicating the offset from position.
         */
        @Override
        public void onPageScrolled(int position, float positionOffset,
                                   int positionOffsetPixels) {
            // Overridden method. No functionality as per current scope
        }

        /**
         * @brief Called when the scroll state changes. Useful for discovering when the user
         *        begins dragging, when the pager is automatically settling to the current page,
         *        or when it is fully stopped/idle.
         * @param state : The new scroll state which can be.
         *        ViewPager.SCROLL_STATE_IDLE: Indicates that the pager is in an idle, settled state.
         *        The current page is fully in view and no animation is in progress.
         *        SCROLL_STATE_DRAGGING: Indicates that the pager is currently being dragged by the user.
         *        SCROLL_STATE_SETTLING: Indicates that the pager is in the process of settling to a final
         *        position.
         */
        @Override
        public void onPageScrollStateChanged(int state) {
            // Overridden method. No functionality as per current scope
        }
    }

    /**
     * @brief Interface for save avatar
     */
    public interface OnSaveAvatarListener {
        /**
         * @brief Method to notify avatar is saved.
         */
        void onSaveAvatar();
    }

    public interface OnSelectNewAvatarListener {
        /**
         * @brief Method to notify avatar is selected.
         */
        void onSelectNewAvatar(PersonalAvatarData mActiveAvatar);
    }
}


