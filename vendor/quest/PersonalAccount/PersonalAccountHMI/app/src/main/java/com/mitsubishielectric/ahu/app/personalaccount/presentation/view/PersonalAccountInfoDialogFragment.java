/**
 * @file        PersonalAccountInfoDialogFragment.java
 * @brief       This Class loads of Profile Info Dialog Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION .
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.RemoteException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.personalaccount.IRootUpdater;
import com.mitsubishielectric.ahu.app.personalaccount.PersonalAccountThemeBaseActivity;
import com.mitsubishielectric.ahu.app.personalaccount.R;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.IPersonalAccountPropertyObserver;
import com.mitsubishielectric.ahu.app.personalaccount.common.components.PersonalAccountProperty;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountPropertyPool;
import com.mitsubishielectric.ahu.app.personalaccount.domain.model.PersonalAccountServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.PersonalAccountInfoAdapter;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.infomenu.InfoModel;
import com.mitsubishielectric.ahu.app.personalaccount.presentation.view.adapter.infomenu.InfoModelManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;
import java.util.Objects;


/**
 * @brief PersonalAccountInfoDialogFragment loads the Fragment Profile Info
 */
public class PersonalAccountInfoDialogFragment extends PersonalAccountDialogFragment
        implements View.OnClickListener, IRootUpdater, PersonalAccountInfoAdapter.InfoListener,
        ScrollBarFragment.ScrollFragmentInteractionListener, IPersonalAccountPropertyObserver {

    /**
     * Instance of PersonalAccountServiceInterfaceManager.
     */
    private final PersonalAccountServiceInterfaceManager mProfileServiceManager =
            PersonalAccountServiceInterfaceManager.getInstance();

    /**
     * Info heading textview
     */
    private TextView mInfoHeading;
    /**
     * RecyclerView for profile item display.
     */
    private RecyclerView mProfileInfoRecyclerView;

    /**
     * Variable to store vehicle model
     */
    private int mVehicleModel;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Instance of PersonalAccountInfoAdapter
     */
    private PersonalAccountInfoAdapter mPersonalAccountInfoAdapter;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;
    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement = UiConstants.DATA_VALUE_ZERO;

    /**
     * GridLayoutManager
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * Profile property denoting back button action.
     */
    private PersonalAccountProperty mBackPress;

    /**
     * Object to Instance of  SpacesItemDecoration.
     */
    private SpacesItemDecoration mSpacesItemDecoration;


    /**
     * Constructor of PersonalAccountInfoDialogFragment.
     */
    public PersonalAccountInfoDialogFragment() {
        super();
        mLogUtility.info(LogUtilityConstants.PA_INFO_CONSTRUCTOR);
        mScreenResolution = ScreenResolution.getInstance(mContext);
        PersonalAccountPropertyPool personalAccountPropertyPool = PersonalAccountPropertyPool
                .getInstance();
        mBackPress = personalAccountPropertyPool
                .getObservable(PersonalAccountConstants.Property.BACK_BUTTON);
        super.setCancelable(false);
    }

    /**
     * @brief Method to create and returns the view hierarchy associated with the fragment.
     * @param inflater           :  The LayoutInflater object that can be used to inflate any views
     *                           in the fragment,
     * @param container          : Parent view that the fragment's UI should be attached to.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable
                                     Bundle savedInstanceState) {
        mLogUtility.info(LogUtilityConstants.PA_INFO_ON_CREATE_VIEW);
        View view = inflater.inflate(R.layout.fragment_dialog_profile_info, container, false);

        View dialogDecorView = Objects.requireNonNull(getDialog().getWindow()).getDecorView();
        dialogDecorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

        mInfoHeading = view.findViewById(R.id.text_profile_info_heading);
        LinearLayout imageBackLayout = view.findViewById(R.id.image_back_btn_layout);
        imageBackLayout.setOnClickListener(this);
        mProfileInfoRecyclerView = view.findViewById(R.id.grid_layout_profile_info);
        if (mScreenResolution != null) {
            int screenSie = mScreenResolution.getScreenSize();
            if (screenSie == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                mGridLayoutManager = new GridLayoutManager(getContext(), 2);
            } else {
                mGridLayoutManager = new GridLayoutManager(getContext(), 3);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_INFO_DIALOG_FRAGMNT_ON_CREATE_VIEW_SCREEN_RESOLUTION_NULL);
        }

        mProfileInfoRecyclerView.setLayoutManager(mGridLayoutManager);
        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.spacing);
        int bottomSpacingInPixels = getResources().getDimensionPixelSize(R.dimen.bottomspacing);
        if (mSpacesItemDecoration == null) {
            mSpacesItemDecoration = new SpacesItemDecoration(spacingInPixels, bottomSpacingInPixels);
        }
        mProfileInfoRecyclerView.addItemDecoration(mSpacesItemDecoration);
        setFullScreen(false);
        mScreenResolution = ScreenResolution.getInstance(getContext());
        mScroll = new ScrollBarFragment();
        getChildFragmentManager().beginTransaction().replace(R.id.info_scroll_bar, mScroll).commit();
        mScroll.addScrollFragmentInteractionListener(this);
        initialiseScrollBar();

        loadInfoList();
        mProfileInfoRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                mDisplacement += dy;
                mScroll.onScrollComplete(mProfileInfoRecyclerView);
                mScroll.updateUpDownVisibility(mGridLayoutManager,
                        mPersonalAccountInfoAdapter.getItemCount());
            }
        });
        return view;
    }

    /**
     * Load info list.
     */
    private void loadInfoList() {
        InfoModelManager modelManager =
                new InfoModelManager(mVehicleModel, mScreenResolution.getScreenSize());
        List<InfoModel> profileInfoList = modelManager.getModels();
        mPersonalAccountInfoAdapter = new PersonalAccountInfoAdapter(getContext(),
                profileInfoList, this);
        mProfileInfoRecyclerView.setAdapter(mPersonalAccountInfoAdapter);
        mPersonalAccountInfoAdapter.notifyDataSetChanged();
    }

    /**
     * @brief Method to initialise scroll bar position
     */
    private void initialiseScrollBar() {
        mLogUtility.info(LogUtilityConstants.PA_INFO_INITIALISE_SCROLL_BAR);
        // Vertical ScrollBar initialization.
        mProfileInfoRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver
                .OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                int initialPosition = 0;
                int max = mProfileInfoRecyclerView.computeVerticalScrollRange()
                        - mProfileInfoRecyclerView.computeVerticalScrollExtent();
                if (mDisplacement > 0) {
                    mScroll.initialize(max, mDisplacement, mProfileInfoRecyclerView);
                } else {
                    mScroll.initialize(max, initialPosition, mProfileInfoRecyclerView);
                    mDisplacement = initialPosition;
                }
                mProfileInfoRecyclerView.getViewTreeObserver()
                        .removeOnGlobalLayoutListener(this);
                mPersonalAccountInfoAdapter.onLayoutReady();
            }
        });
        mProfileInfoRecyclerView.setVerticalScrollBarEnabled(false);
    }

    /**
     * @brief Method to set the grid height
     */
    @Override
    public void infoListSetHeight(int height) {
        mPersonalAccountInfoAdapter.setGridHeightParam(height);
        mPersonalAccountInfoAdapter.notifyDataSetChanged();
    }

    /**
     * @brief Overridden function called on scroll completed
     */
    @Override
    public void onScrollDone(int position) {
        mLogUtility.info(LogUtilityConstants.PA_INFO_SCROLL_DOWN_COMPONENTS);
        int lastItemPosition = mGridLayoutManager.findLastVisibleItemPosition();
        int fistItemPosition = mGridLayoutManager.findFirstVisibleItemPosition();
        int itemsCount = mProfileInfoRecyclerView.getAdapter().getItemCount() - 1;
        if (lastItemPosition - fistItemPosition == itemsCount) {
            mProfileInfoRecyclerView.smoothScrollToPosition(position);
        } else {
            mProfileInfoRecyclerView.scrollToPosition(position);
        }
    }

    /**
     * @brief Method is called on start
     */
    @Override
    public void onStart() {
        super.onStart();
        showMenuAndStatusBar();
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    /**
     * @brief Method to set vehicle model
     * @param vehicleModel : vehicle model
     */
    public void setVehicleModel(int vehicleModel) {
        mLogUtility.info(LogUtilityConstants.PA_INFO_VEHICLE_MODEL, vehicleModel);
        mVehicleModel = vehicleModel;
    }

    /**
     * @brief Method when view clicked.
     * @param view : Clicked view.
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        mLogUtility.info(LogUtilityConstants.PA_INFO_ON_CLICK_ID, viewId);
        if (viewId == R.id.image_back_btn_layout) {
            dismiss();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_INFO_DIALOG_FRAGMNT_ONCLICK_INVALID);
        }
    }

    /**
     * @brief Method is called when fragment is first attached to its context
     * @param context : Instance of context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mLogUtility.info(LogUtilityConstants.PA_INFO_DIALOG_FRAGMNT_ONATTACH_INFO_FRAGMNT_ENTRY);
        if (context instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) context).setRootUpdater(UiConstants.PA_INFO_FRAGMENT, this);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_INFO_DIA_FRGMT_ONATTACH_CNTXT_IS_NOT_AN_INSTNC_OF_PATHEME);
        }
    }

    /**
     * @breif Method to update root view
     */
    @Override
    public void onRootViewUpdate() {
        if (getActivity() != null && mInfoHeading != null) {
            mInfoHeading.setText(getActivity().getApplicationContext()
                    .getString(hmi.common.resources.R.string.pa_title_profile_info));
        }
        if (mPersonalAccountInfoAdapter != null) {
            mPersonalAccountInfoAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_INFO_DIA_FRGMT_ONROOT_VIEW_UPDT_PA_INFO_ADPTR_NULL);
        }
    }

    /**
     * @brief Method to notify property change.
     * @param propertyType : Profile property type.
     * @param data         : Profile property value.
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        mLogUtility.info(LogUtilityConstants.PA_INFO_MODEL_NOTIFY_PROPERTY_CHANGE_PROPERTY_TYPE, propertyType);
        mLogUtility.info(LogUtilityConstants.PA_INFO_MODEL_NOTIFY_PROPERTY_CHANGE_DATA, data);
        if (propertyType == PersonalAccountConstants.Property.BACK_BUTTON) {
            dismiss();
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_INFO_DIA_FRGMT_NOTFY_PROPRTY_CHNG_PROPTY_TYPE_INVALID, propertyType);
        }
    }

    /**
     * @brief Method to call when fragment is active and ready for user interaction.
     */
    @Override
    public void onResume() {
        mLogUtility.info(LogUtilityConstants.PA_INFO_ON_RESUME);
        super.onResume();
        if (mVehicleModel == PersonalAccountConstants.VehicleModel.DS
                && mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            if (mProfileServiceManager != null) {
                try {
                    mProfileServiceManager.backKeyRegisterService();
                    mBackPress.registerObserver(this);
                } catch (RemoteException exception) {
                    mLogUtility.warn(LogUtilityConstants.PA_INFO_DIALOG_FRAGMNT_ON_RESUME_REMOTE_EXCEPTION);
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_INFO_DIALOG_FRAGMNT_ON_RESUME_SERVICE_MANAGER_NULL);
            }
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_INFO_DIALOG_FRAGMNT_ON_RESUME_VEHICLE_MODEL, mVehicleModel);
            mLogUtility.info(LogUtilityConstants
                    .PA_INFO_DIALOG_FRAGMNT_ON_RESUME_SCREEN_RESOLUTION, mScreenResolution.getScreenSize());
        }
    }

    /**
     * @brief Method to call when fragment is paused.
     */
    @Override
    public void onPause() {
        mLogUtility.info(LogUtilityConstants.PA_INFO_ON_PAUSE);
        super.onPause();
        if (mVehicleModel == PersonalAccountConstants.VehicleModel.DS
                && mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            if (mProfileServiceManager != null) {
                try {
                    mProfileServiceManager.backKeyUnRegisterService();
                    mBackPress.unRegisterObserver(this);
                } catch (RemoteException exception) {
                    mLogUtility.warn(LogUtilityConstants
                            .PA_INFO_DIALOG_FRAGMNT_ON_PAUSE_REMOTE_EXCEPTION, exception.getMessage());
                }
            } else {
                mLogUtility.info(LogUtilityConstants.PA_INFO_DIALOG_FRAGMNT_ON_PAUSE_PROFILE_SERVICE_MNGR_NULL);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_INFO_DIALOG_FRAGMNT_ON_PAUSE_VEHICLE_MODEL, mVehicleModel);
            mLogUtility.info(LogUtilityConstants
                    .PA_INFO_DIALOG_FRAGMNT_ON_PAUSE_SCREEN_RESOLUTN, mScreenResolution.getScreenSize());
        }
    }

    /**
     * @brief Method is called when destroying a view.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (requireContext() instanceof PersonalAccountThemeBaseActivity) {
            ((PersonalAccountThemeBaseActivity) requireContext()).removeRootUpdate(UiConstants.PA_INFO_FRAGMENT);
        }
        mSpacesItemDecoration = null;
        mInfoHeading = null;
        mProfileInfoRecyclerView.setAdapter(null);
        mProfileInfoRecyclerView = null;
        mLogUtility = null;
        mPersonalAccountInfoAdapter = null;
        mScreenResolution = null;
        mScroll = null;
        mGridLayoutManager = null;
        mBackPress = null;
    }

    /**
     * @breif Method for add space between grid layout
     */
    public class SpacesItemDecoration extends RecyclerView.ItemDecoration {

        private int mSpace;
        private int mBottomSpace;

        public SpacesItemDecoration(int space, int bottomSpace) {
            this.mSpace = space;
            this.mBottomSpace = bottomSpace;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view,
                                   RecyclerView parent, RecyclerView.State state) {
            outRect.left = mSpace;
            outRect.right = mSpace;
            outRect.bottom = mBottomSpace;
        }
    }
}
