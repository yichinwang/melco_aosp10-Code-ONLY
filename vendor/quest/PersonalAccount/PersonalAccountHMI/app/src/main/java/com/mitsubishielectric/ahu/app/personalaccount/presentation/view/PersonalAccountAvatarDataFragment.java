/**
 * @file PersonalAccountAllTabFragment.java
 * @brief PersonalAccountAllTabFragment class loads All-Profile fragment.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Fayaz Nizar
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.PersonalAccountUtilities;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.ChangeAvatarAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * @brief PersonalAccountAllTabFragment loads the Fragment All-Profile.
 */
public class PersonalAccountAvatarDataFragment extends Fragment
        implements IRootUpdater {

    /**
     * Constant to denote column/span count.
     */
    private static final int AVATAR_VIEW_SPAN_COUNT_FOUR = 4;

    /**
     * Constant to denote column/span count.
     */
    private static final int AVATAR_VIEW_SPAN_COUNT = 5;

    private  IPersonalAccountAvatarDataSelected mPersonalAccountAvatarDataSelectedListener;

    private ChangeAvatarAdapter mAvatarAdapter;

    /**
     * Variable for Fragment View
     */
    private View mView;

    /**
     * Variable for recycler view
     */
    private RecyclerView mRecyclerView;

    /**
     * Variable for TextView
     */
    private TextView mEmptyTextView;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Variable to hold screen size
     */
    private int mSpanCount;

    private int mPage;
    private int mSelectedImage;
    private String mSelectedName;

    /**
     * @brief Method for creating newinstance for PersonalAccountDataFragment
     * @param page page number
     * @param sPersonalAvatarData HashMap of all list of avatar
     * @param selectedImage selected Image
     * @param selectedName selected Name
     * @param mPersonalAccountAvatarDataSelected listner for PersonalAccountAvatarDataSelected
     * @return PersonalAccountAvatarDataFragment
     */
    public static PersonalAccountAvatarDataFragment newInstance(
            int page, HashMap<Integer, ArrayList<PersonalAvatarData>> sPersonalAvatarData, int selectedImage,
            String selectedName, IPersonalAccountAvatarDataSelected mPersonalAccountAvatarDataSelected) {
        Bundle args = new Bundle();
        args.putInt("page", page);
        args.putSerializable("sPersonalAvatarData", sPersonalAvatarData);
        args.putInt("selectedImage", selectedImage);
        args.putString("selectedName", selectedName);
        PersonalAccountAvatarDataFragment personalAccountAvatarDataFragment =
                new PersonalAccountAvatarDataFragment();
        personalAccountAvatarDataFragment.setArguments(args);
        return personalAccountAvatarDataFragment;
    }

    // Store instance variables based on arguments passed
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mPage = getArguments().getInt("page", 0);
        mSelectedImage = getArguments().getInt("selectedImage");
        mSelectedName = getArguments().getString("selectedName");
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
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle
            savedInstanceState) {
        mView = inflater.inflate(R.layout.fragment_profile_avatar_data, container, false);
        mEmptyTextView = mView.findViewById(R.id.empty_textview);
        mRecyclerView = mView.findViewById(R.id.recycler_view_change_avatar);
        List<PersonalAvatarData> sPersonalAvatarData = mPersonalAccountAvatarDataSelectedListener.getAvatarList(mPage);
        if (sPersonalAvatarData != null && !sPersonalAvatarData.isEmpty()) {
            mEmptyTextView.setVisibility(View.GONE);
            mRecyclerView.setVisibility(View.VISIBLE);

            int mScreenSize = ScreenResolution.getInstance(getContext()).getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mSpanCount = AVATAR_VIEW_SPAN_COUNT_FOUR;
            } else {
                mSpanCount = AVATAR_VIEW_SPAN_COUNT;
            }
            mRecyclerView.setHasFixedSize(true);
            mAvatarAdapter = new ChangeAvatarAdapter(getContext(), sPersonalAvatarData,
                    mSelectedImage, mSelectedName, mPage, mPersonalAccountAvatarDataSelectedListener);
            mRecyclerView.setAdapter(mAvatarAdapter);
            PersonalAccountUtilities.addAvatarAdapter(mAvatarAdapter);

            mRecyclerView.setLayoutManager(new GridLayoutManager(getContext(),
                    mSpanCount));
            BounceViewHelper.addRecyclerView(mRecyclerView);
        } else {
            mEmptyTextView.setVisibility(View.VISIBLE);
            mRecyclerView.setVisibility(View.GONE);
        }
        return mView;
    }

    /**
     * method to get avatar adapter
     * @return avatar adapter
     */
    public ChangeAvatarAdapter getAvatarAdapter() {
        return mAvatarAdapter;
    }

    /**
     * @brief Method is called when fragment is first attached to its context
     * @param context : Instance of context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context).setRootUpdater(UiConstants.PA_AVATAR_DATA_FRAGMENT, this);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_AVATAR_DATA_FRAGMNT_ON_ONATTACH_INVALID_CONTEXT);

        }
    }

    /**
     * @brief Method to update the root view
     */
    @Override
    public void onRootViewUpdate() {

    }

    /**
     * @brief: Method to update the selection on each adapter
     * @param position position
     * @param mSelectedPersonalAvatarData SelectedPersonalAvatarData
     */
    public static void updateSelectedData(int position,
                                          PersonalAvatarData mSelectedPersonalAvatarData,
                                          List<PersonalAvatarData> sPersonalAvatarData) {

        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);
        if (mSelectedPersonalAvatarData != null && sPersonalAvatarData != null) {
            for (int i = 0; i < sPersonalAvatarData.size(); i++) {
                if (mSelectedPersonalAvatarData.getAvatarId()
                        == sPersonalAvatarData.get(i).getAvatarId()) {
                    sPersonalAvatarData.get(i).setAvatarSelected(UiConstants.DATA_VALUE_ONE);
                } else {
                    sPersonalAvatarData.get(i).setAvatarSelected(UiConstants.DATA_VALUE_ZERO);
                }
                mLogUtility.info(LogUtilityConstants.PA_AVATAR_DATA_FRAGMNT_UPDATE_SELECTD_DATA_ID,
                        mSelectedPersonalAvatarData.getAvatarId());

            }
            PersonalAccountUtilities.getAvatarAdapter().get(position).notifyDataSetChanged();
        }
    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext()).removeRootUpdate(UiConstants.PA_AVATAR_DATA_FRAGMENT);
        }
        mView = null;
        mEmptyTextView = null;
        mRecyclerView = null;
    }

    /**
     * Method to set instance of IPersonalAccountAvatarDataSelected
     */
    public void setListener(IPersonalAccountAvatarDataSelected mPersonalAccountAvatarDataSelected) {
        this.mPersonalAccountAvatarDataSelectedListener = mPersonalAccountAvatarDataSelected;
    }
}