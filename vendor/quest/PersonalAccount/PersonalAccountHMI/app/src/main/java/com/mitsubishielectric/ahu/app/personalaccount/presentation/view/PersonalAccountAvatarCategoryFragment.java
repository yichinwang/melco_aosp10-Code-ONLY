/**
 * @file        PersonalAccountChangeNameFragment.java
 * @brief       PersonalAccountChangeNameFragment is used to show change name screen.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Fayaz Nizar
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountAvatarCategoryPresenter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.AvatarCategoryAdapter;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;



/**
 * @brief PersonalAccountChangeNameFragment is used to show change name screen..
 */
public class PersonalAccountAvatarCategoryFragment extends PersonalAccountDialogFragment
        implements View.OnClickListener, IPersonalAccountAvatarCategoryView,
        AvatarCategoryAdapter.OnItemSelectListener, IBackDismissListener,
        PersonalAccountDialogFragment.OnDismissListener, PersonalAccountChangeAvatarFragment.OnSelectNewAvatarListener {

    List<PersonalAvatarData> mSelectedAvatarCategory;

    /**
     * Instance of OnSaveAvatarListener.
     */
    private PersonalAccountChangeAvatarFragment.OnSaveAvatarListener mOnSaveAvatarListener;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of Context.
     */
    private AvatarCategoryAdapter mAvatarCategoryAdapter;


    /**
     * New profile data instance.
     */
    private PersonalAccountData mNewPersonalAccountData;

    /**
     * Variable for active account id.
     */
    private int mAccountId;

    /**
     * Variable for active account id.
     */
    private int mSelectedAvatarId;

    /**
     * active account name
     */
    private String mAccountName;

    /**
     * active mode
     */
    private String mMode;

    /**
     * Instance of OnBackListener.
     */
    private IBackDismissListener mOnBackListener;

    /**
     * Instance of PersonalAccountChangeNamePresenter.
     */
    private PersonalAccountAvatarCategoryPresenter mPersonalAccountAvatarCategoryPresenter =
            new PersonalAccountAvatarCategoryPresenter(this);

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of the StatusBarSupport
     */
    private StatusBarSupport mStatusBarSupport;

    /**
     * Instance of the RecyclerView
     */
    private FastScrollRecyclerView mCategoryRecyclerView;

    /**
     * Variable for active avatar id.
     */
    private PersonalAvatarData mActiveAvatar;

    /**
     * @brief Default constructor for PersonalAccountChangeNameFragment.
     */
    public PersonalAccountAvatarCategoryFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_CONSTRUCTOR);
        super.setCancelable(false);
    }

    /**
     * @param inflater           : The LayoutInflater object that can be used to inflate any views
     *                           in the fragment,
     * @param container          : Parent view that the fragment's UI should be attached to.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @brief Method to create and returns the view hierarchy associated with the fragment.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = null;
        if (savedInstanceState == null) {
            mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_ON_CREATE_VIEW);
            view = inflater.inflate(R.layout.fragment_dialog_avatar_category, container, false);
            mContext = view.getContext();
            mCategoryRecyclerView = view.findViewById(R.id.frame_lyt_recycler_view_holder_holder);
            mCategoryRecyclerView.setHasFixedSize(true);
            mCategoryRecyclerView.setLayoutManager(new LinearLayoutManager(mContext,
                    LinearLayoutManager.VERTICAL, false));
            BounceViewHelper.addRecyclerView(mCategoryRecyclerView);
            LinearLayout backButtonLayout = view.findViewById(R.id.image_back_btn_container);
            backButtonLayout.setOnClickListener(this);
        }
        return view;
    }

    /**
     * @param view               : Contains the view to be attached.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @brief Method invokes when view is created.
     */
    @Override
    public void onViewCreated(@NonNull final View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mLogUtility.info(LogUtilityConstants.PA_CHANGE_NAME_FRAGMENT_ON_VIEW_CREATED);
        if (getArguments() != null) {
            mMode = getArguments().getString(UiConstants.MODE);
            if (mMode.equals(UiConstants.CHANGE_AVATAR_MODE)) {
                mAccountId = getArguments().getInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY);
                mActiveAvatar = getArguments().getParcelable(UiConstants.ACCOUNT_AVATAR_BUNDLE_KEY);
                mSelectedAvatarId = mActiveAvatar.getAvatarId();
                mAccountName = getArguments().getString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY);
            } else {
                mNewPersonalAccountData = getArguments().getParcelable(UiConstants.PA_DATA_BUNDLE_KEY);
                mAccountName = getArguments().getString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY);
                mSelectedAvatarId = UiConstants.INVALID_DATA_VALUE;
            }
            mPersonalAccountAvatarCategoryPresenter.getAvailableAvatarCategory(PersonalAccountUtilities.isEditAvatar(),
                    mSelectedAvatarId);
        } else {
            mLogUtility.warn(LogUtilityConstants.PA_AVATAR_CATEGRY_FRAGMNT_ON_VIEW_CREATED_PA_DATA_NULL);
        }

    }


    /**
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return dialog : returns the instance of the currently shown dialog.
     * @brief method invoked when the dialog is created
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        setStyle(STYLE_NORMAL, R.style.DialogTheme);
        if (getContext() != null) {
            StatusBarSupport.init(getContext().getApplicationContext());
            StatusBarSupport.getInstance(statusBarSupport -> mStatusBarSupport = statusBarSupport);
            if (mStatusBarSupport != null) {
                mStatusBarSupport.setStatusBarStyle(StatusBarSupport.THEME_DEFAULT);
            }
        }
        return super.onCreateDialog(savedInstanceState);
    }

    /**
     * @brief Method called when destroying view.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mAvatarCategoryAdapter != null) {
            mAvatarCategoryAdapter.nullifyCalBackInstance();
        }
        mPersonalAccountAvatarCategoryPresenter.nullifyInstance();
        mPersonalAccountAvatarCategoryPresenter = null;
    }

    /**
     * @brief Method to listen click from screen.
     */
    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.image_back_btn_container) {
            dismiss();
        }
    }

    /**
     * @brief Method to update category
     */
    @Override
    public void updateAllAvatarCategoryView(List<PersonalAvatarData> availableAvatarCategories) {
        mLogUtility.info(LogUtilityConstants.PA_AVATAR_CATEGORY_UPDATE_ALL_CATEGORY);
        mSelectedAvatarCategory = availableAvatarCategories;
        mCategoryRecyclerView.setHasFixedSize(true);
        mAvatarCategoryAdapter = new AvatarCategoryAdapter(getContext(), availableAvatarCategories, this);
        mCategoryRecyclerView.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.VERTICAL, false));
        mCategoryRecyclerView.setAdapter(mAvatarCategoryAdapter);
        if (mMode.equals(UiConstants.CHANGE_AVATAR_MODE)) {
            PersonalAccountUtilities.setSelectedCategory(mActiveAvatar.getCategoryName());
        } else {
            PersonalAccountUtilities.setSelectedCategory(availableAvatarCategories.get(0).getCategoryName());
        }
        BounceViewHelper.addRecyclerView(mCategoryRecyclerView);
    }

    /**
     * @brief Method for item click
     * @param position the position
     */
    @Override
    public void onItemSelect(int position) {
        if (mMode.equals(UiConstants.CHANGE_AVATAR_MODE)) {
            Bundle bundle = new Bundle();
            bundle.putInt(UiConstants.ACCOUNT_ID_BUNDLE_KEY, mAccountId);
            bundle.putParcelable(UiConstants.ACCOUNT_AVATAR_BUNDLE_KEY, mActiveAvatar);
            bundle.putString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY, mAccountName);
            bundle.putString(UiConstants.AVATAR_SELECTED_CATEGORY,
                    mSelectedAvatarCategory.get(position).getCategoryName());
            PersonalAccountUtilities.setEditAvatar(true);
            FragmentTransaction editAvatarTransaction = getFragmentManager().beginTransaction();
            PersonalAccountChangeAvatarFragment profileChangeAvatarFragment
                    = new PersonalAccountChangeAvatarFragment();
            profileChangeAvatarFragment.setFullScreen(false);
            profileChangeAvatarFragment.setArguments(bundle);
            profileChangeAvatarFragment.setOnSaveAvatarListener(mOnSaveAvatarListener);
            profileChangeAvatarFragment.setOnSelectNewAvatarListener(PersonalAccountAvatarCategoryFragment.this);
            profileChangeAvatarFragment.show(editAvatarTransaction, UiConstants
                    .PA_CHANGE_AVATAR_FRAGMENT);

        } else {
            PersonalAccountChooseAvatarFragment newFragment = new PersonalAccountChooseAvatarFragment();
            newFragment.setOnBackListener(PersonalAccountAvatarCategoryFragment.this);
            newFragment.setFullScreen(false);
            Bundle bundle = new Bundle();
            bundle.putParcelable(UiConstants.PA_DATA_BUNDLE_KEY, mNewPersonalAccountData);
            bundle.putString(UiConstants.ACCOUNT_NAME_BUNDLE_KEY, mAccountName);
            bundle.putString(UiConstants.AVATAR_SELECTED_CATEGORY,
                    mSelectedAvatarCategory.get(position).getCategoryName());
            newFragment.setArguments(bundle);
            newFragment.setOnSelectNewAvatarListener(PersonalAccountAvatarCategoryFragment.this);
            FragmentTransaction chooseAvatarTransaction = getFragmentManager().beginTransaction();
            newFragment.show(chooseAvatarTransaction, UiConstants.PA_CHOOSE_AVATAR_FRAGMENT);

        }

    }

    /**
     * @brief Method to set listener
     * @param onSaveAvatarListener listener
     */
    public void setOnSaveAvatarListener(PersonalAccountChangeAvatarFragment.OnSaveAvatarListener onSaveAvatarListener) {
        mOnSaveAvatarListener = onSaveAvatarListener;
    }

    /**
     * @brief Method to back listener from screen.
     */
    @Override
    public void onBack() {
    }

    /**
     * @brief Method to dismiss from screen.
     */
    @Override
    public void onDismiss() {
        hideMenuBar();
    }

    /**
     * @brief Method to set back listener from screen.
     * @param onBackListener : Object of IBackDismissListener.
     */
    public void setOnBackListener(IBackDismissListener onBackListener) {
        mOnBackListener = onBackListener;
    }

    /**
     * @brief Method to update dataset
     */
    @Override
    public void onSelectNewAvatar(PersonalAvatarData selectedAvatar) {
        mAvatarCategoryAdapter.notifyDataSetChanged();
        mActiveAvatar = selectedAvatar;
    }
}
