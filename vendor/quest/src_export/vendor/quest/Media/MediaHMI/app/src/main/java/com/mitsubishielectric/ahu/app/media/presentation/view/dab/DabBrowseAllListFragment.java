/**
 * @file        DabBrowseAllListFragment.java
 * @brief       This file contains the implementation
 *              of the Dab fetching data and progress display fragment
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Harish Kumar K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabUtilities;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseScanPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowseScanPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.IThemeRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.KeyboardDialogFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabBrowseAllListAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseScanView;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


/**
 * @brief Implementation for DabBrowseAllListFragment class.
 *        It contains the implementation RadioBrowseScanView
 *        required to fulfill the fragment.
 */
public class DabBrowseAllListFragment extends MediaBaseFragment
        implements IRadioBrowseScanView, View.OnClickListener, ListPageScrollerFragment
        .ScrollFragmentInteractionListener, IRecyclerViewClickListener,
        KeyboardDialogFragment.KeyboardChangeListener, KeyboardDialogFragment.KeyboardHideListener, IRootUpdater,
        ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * Variable to store the constant value one
     */
    private static final int CONST_ONE = 1;

    /**
     * Variable to store the constant value for arabic language.
     */
    private static final String ARABIC_LANGUAGE = "ar";

    /**
     * Variable to store the constant value zero
     */
    private static final int CONSTANT_ZERO = 0;

    /**
     * Constant for keeping dab preset index.
     */
    private static final int DAB_PRESET_INDEX = MediaConstants.DAB_BROWSE_PRESET;

    /**
     * Variable to store the list of station info.
     */
    private final ArrayList<StationInfo> mStationInfoArrayList = new ArrayList<>();

    /**
     * Variable to store object of ListPageScrollerFragment for scrolling.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store object of RecyclerView to show the Dab list.
     */
    private FastScrollRecyclerView mRecyclerViewDabList;

    /**
     * Variable to store object of ConstraintLayout for fragment container.
     */
    private ConstraintLayout mConstraintLayoutDabContainer;

    /**
     * Variable to store object of LinearLayout for scan label.
     */
    private LinearLayout mLinearLayoutScanning;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable to store object of IRadioBrowseScanPresenter.
     */
    private IRadioBrowseScanPresenter mRadioBrowseScanPresenter;

    /**
     * Variable mCurrentBand to store the current band value.
     */
    private int mCurrentBand;

    /**
     * Variable to store station info.
     */
    private StationInfo mStationInfo;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store IRadioBrowseStateChangeNotification.
     */
    private IRadioBrowseStateChangeNotification mDabBrowseStateChangeNotification;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of DabBrowseAllListAdapter.
     */
    private DabBrowseAllListAdapter mAdapter;

    /**
     * Keep the abcChar list returned from service.
     */
    private List<AbcSectionIndex> mAbcSectionIndexList = new ArrayList<>();

    /**
     * Variable to store inflated view instance of Abc Keyboard Fragment.
     */
    private KeyboardDialogFragment mKeyboardDialog;

    /**
     * Variable to store the StationInfo list.
     */
    private List<StationInfo> mStationList = new ArrayList<>();

    /**
     * Variable to store temporary all list stations.
     */
    private List<StationInfo> mTempAllList = new ArrayList<>();

    /**
     * Instance of Abc jump button layout for 8.4 and 10.1 inches.
     */
    private ConstraintLayout mConstraintLayoutAbcJump;

    /**
     * Instance of Abc jump button for 7 and 10.25 inches.
     */
    private Button mButtonAbcJump;

    /**
     * Variable to store Scroll view layout.
     */
    private FrameLayout mScrollBarFrameLayout;

    /**
     * Variable to keep retry container layout.
     */
    private ConstraintLayout mConstraintLayoutRetryContainer;

    /**
     * Variable to keep refresh list button object.
     */
    private Button mRefreshListButton;

    /**
     * Variable to keep loading text.
     */
    private TextView mLoadingText;

    /**
     * Variable to keep Context object.
     */
    private Context mContext;

    /**
     * Variable to store status of station list update.
     */
    private boolean mIsStationListUpdated = false;

    /**
     * Variable to keep the IDabSetBankScrollButtonSelected instance.
     */
    private IDabSetBankScrollButtonSelected mIDabSetBankScrollButtonSelected;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Variable to store status of activity state
     */
    private boolean mIsResumed = false;

    /**
     * Variable to store ABC button layout
     */
    private ConstraintLayout mAbcbuttonLayout;

    /**
     * Variable to store screen resolution for 7 screen
     */
    private boolean mScreenDensitySeven = false;

    /**
     * Variable to store screen resolution for 10.25 screen
     */
    private boolean mScreenDensityTptf = false;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 10.1L screen
     */
    private boolean mScreenDensityTpoL = false;

    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mScreenDensityTpoP = false;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Variable holds the current step size.
     */
    private int mCurrentStepSize;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();

    /**
     * Boolean to check Keyboard is active.
     */
    private boolean mIsKeyboardActive = false;

    /**
     * Variable to store the list for abc keyboard.
     */
    private ArrayList<String> mAbcList = new ArrayList<>();


    /**
     * Variable to store ABC button layout
     */
    private LinearLayout mAbcbuttonContainer;

    /**
     * Variable to store cursor Move Runnable.
     */
    private Runnable mCursorMoveRunnable = new Runnable() {
        @Override
        public void run() {
            int prevCursorPosition = mAdapter.getCursorItemPosition();
            int nextCursorPosition = getNextCursorPosition(prevCursorPosition);
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mRecyclerViewDabList.getLayoutManager();
            int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
            int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
            boolean isHighlightedItemVisible = (nextCursorPosition >= firstVisiblePosition
                    && nextCursorPosition <= lastVisiblePosition);
            if (!isHighlightedItemVisible) {
                layoutManager.scrollToPosition(nextCursorPosition);
            }
            updateSelectedListItem(nextCursorPosition);
            mAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        }
    };

    /**
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener = () -> {
        if ((mScreenDensityTpoL || mScreenDensityEpf) && (getContext() != null && mRecyclerViewDabList != null)) {
            int itemHeight = (int) getContext().getResources().getDimension(
                    R.dimen.dab_list_item_layout_height);
            mScroll.initialize(itemHeight, mScrollDisplacement, mRecyclerViewDabList);
        } else {
            if (getContext() != null && mRecyclerViewDabList != null && mListPageScrollerFragment != null) {
                mListPageScrollerFragment.initialize(mRecyclerViewDabList.getHeight());
            }
        }
    };

    /**
     * @brief constructor of DabBrowseAllListFragment.
     */
    public DabBrowseAllListFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioBrowseScanPresenter = new RadioBrowseScanPresenterImpl(this);
        initBaseFragment(mRadioBrowseScanPresenter);
    }

    /**
     * @brief Method to set the value for mIDabSetBankScrollButtonSelected
     * @param mIDabSetBankScrollButtonSelected : instance of IDabSetBankScrollButtonSelected.
     */
    public void setIDabSetBankScrollButtonSelectedInstance(
            IDabSetBankScrollButtonSelected mIDabSetBankScrollButtonSelected) {
        this.mIDabSetBankScrollButtonSelected = mIDabSetBankScrollButtonSelected;
    }

    /**
     * @param inflater           : object of LayoutInflater.
     * @param container          : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View               : return the View.
     * @brief Fragment life cycle method onCreateView.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_dab_browse_all_list,
                container, false);
        mContext = view.getContext();
        mScreenDensitySeven = MediaUtils.isSeven(mContext);
        mScreenDensityTptf  = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityEpf   = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpoL  = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTpoP  = MediaUtils.isTenPointOneP(mContext);

        initializeUi(view);
        mIsStationListUpdated = MediaConstants.CONST_FALSE;
        mCurrentBand = mRadioBrowseScanPresenter.getCurrentSourceState().getSourceType();
        mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
        TraceLog.log(Log.INFO, TAG, "mCurrentBand in DAB All List Fragment : " + mCurrentBand);
        int response = mRadioBrowseScanPresenter.clearFilteredStationList(RadioConstants.Band.BAND_DAB);
        TraceLog.log(Log.INFO, TAG, "Response : " + response);
        mAdapter = new DabBrowseAllListAdapter(getContext(), mStationList, this, mStationInfo);
        mRecyclerViewDabList.setAdapter(mAdapter);

        if (mScreenDensityTpoL || mScreenDensityEpf) {
            ((SimpleItemAnimator) mRecyclerViewDabList.getItemAnimator()).setSupportsChangeAnimations(false);
            mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerViewDabList, false);
            mScroll = new ScrollBarFragment();

            mScrollListener =  new RecyclerView.OnScrollListener()   {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mScrollDisplacement = mScroll.onScrollComplete(mRecyclerViewDabList);

                }

            };
            mRecyclerViewDabList.addOnScrollListener(mScrollListener);
            mRecyclerViewDabList.setOnTouchListener(new View.OnTouchListener() {

                /**
                 * @brief Method notifies the touch event of recycler view.
                 * @param recyclerView : Object of the recycler view.
                 * @param event        : object of MotionEvent.
                 */
                @Override
                public boolean onTouch(View recyclerView, MotionEvent event) {
                    int action = event.getAction();
                    if (isAdded() && mAdapter != null && action == MotionEvent.ACTION_DOWN
                            && mAdapter.getCursorVisibility()) {
                        mAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                    }
                    return mBounceViewListener.onTouchView(recyclerView, event);
                }
            });

            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);

            mRecyclerViewDabList.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                        /**
                         * @brief Method initializes the Common Control scroll bar component.
                         */
                        @Override
                        public void onGlobalLayout() {
                            if (mRecyclerViewDabList != null) {
                                int initialPosition = mRecyclerViewDabList.computeVerticalScrollOffset();
                                if (mAdapter != null) {
                                    if (mScrollDisplacement > 0) {
                                        mScroll.initialize((int) getActivity().getResources().getDimension(
                                                R.dimen.dab_list_item_layout_height), mScrollDisplacement,
                                                          mRecyclerViewDabList);
                                    } else {
                                        mScroll.initialize(
                                                (int) getActivity().getResources().getDimension(
                                                        R.dimen.dab_list_item_layout_height), mScrollDisplacement,
                                                               mRecyclerViewDabList);
                                        mScrollDisplacement = initialPosition;
                                    }
                                    mRecyclerViewDabList.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                }
                            }
                        }
                    });

            mRecyclerViewDabList.setVerticalScrollBarEnabled(false);
            mRecyclerViewDabList.setFastScrollEnabled(false);
            mRecyclerViewDabList.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                TraceLog.entryLog();
                if (mScroll != null) {
                    mScroll.updateUpDownVisibility(mLinearLayoutManager, mAdapter.getItemCount());
                }
                TraceLog.exitLog();
            });

        } else {

            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment)
                    .commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);

            mRecyclerViewDabList.setOnScrollChangeListener(new View.OnScrollChangeListener() {

                /**
                 * @brief Method notifies the Scroll Bar that the scroll view has changed.
                 * @param view : Object of the recycler view.
                 * @param scrollX : new Horizontal displacement.
                 * @param scrollY : new Vertical displacement.
                 * @param oldScrollX : old Horizontal displacement.
                 * @param oldScrollY : old Vertical displacement.
                 */
                @Override
                public void onScrollChange(View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    TraceLog.entryLog();
                    if (isAdded() && isVisible() && mAdapter != null) {
                        mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                mAdapter.getItemCount());
                    }
                    TraceLog.exitLog();
                }
            });

            Locale locale = getResources().getConfiguration().getLocales().get(RadioConstants.CONST_ZERO);
            if (locale.getLanguage().equals(ARABIC_LANGUAGE) && mScreenDensitySeven) {
                ConstraintLayout.LayoutParams layoutParams = new ConstraintLayout.LayoutParams(
                        (int) mContext.getResources().getDimension(R.dimen.dab_abc_container_width),
                        (int) mContext.getResources().getDimension(R.dimen.dab_abc_container_height));
                mAbcbuttonContainer.setLayoutParams(layoutParams);
            }
        }
        BounceViewHelper.addRecyclerView(mRecyclerViewDabList);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @param view : object of View.
     * @brief View click events.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        int state = mRadioBrowseScanPresenter.getJudgementState(Constants.JudgmentType.TYPE_3);
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_DAB_ALL_LIST_DISTRACTION_STATE, state);
        if (viewId == R.id.linear_layout_back_press) {
            int cancel = mRadioBrowseScanPresenter.cancelRequestScanStationList();
            TraceLog.log(Log.INFO, TAG, "cancel status on back button click: " + cancel);
            if (getFragmentManager() != null) {
                // Assigning current selected fragment as browse fragment
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                getFragmentManager().popBackStack();
                mDabBrowseStateChangeNotification.popFragment(
                        RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT, RadioConstants.INVALID_VALUE);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "fragment manager is null");
            }
        } else if (viewId == R.id.button_abc_jump || viewId == R.id.constraint_layout_abc_jump) {
            TraceLog.log(Log.INFO, TAG, "Clicked the abc button");
            if (state == Constants.JudgmentState.NOT_RESTRICTED) {
                TraceLog.log(Log.INFO, TAG, "Called  getAbcKeyboard()");
                if (!mIsKeyboardActive && mKeyboardDialog == null) {
                    mIsKeyboardActive = true;
                    getAbcKeyboard();
                }
            } else {
                if (state == Constants.JudgmentState.RESTRICTED) {
                    showDdPopup(MediaUtils.getStringResource(getContext(),
                            MediaStringConstants.CONST_MEDIA_POPUP_VEHICLE_IN_MOTION_FUNCTION),
                            MediaConstants.MediaPopupTimeout.THREE_SEC_TIMEOUT);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Error!! State not recognised");
                    mLogUtility.warn(DabHmiLogIds.MEDIA_HMI_DAB_BROWSE_LIST_FRAG_ON_CLICK_ABC_STATE_NOT_RECOGNISED);
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
                }
            }
        } else if (viewId == R.id.text_view_retry) {
            mRadioBrowseScanPresenter.clearFilteredStationList(RadioConstants.Band.BAND_DAB);
        } else if (viewId == R.id.text_view_cancel) {
            if (mScreenDensitySeven || mScreenDensityTpoP) {
                // Assigning current selected fragment as browse fragment
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                if (getFragmentManager() != null) {
                    getFragmentManager().popBackStack();
                }
                mDabBrowseStateChangeNotification.popFragment(RadioConstants.LastModeBrowseFragment
                        .RADIO_BROWSE_FRAGMENT, RadioConstants.INVALID_VALUE);
                if (getActivity() != null) {
                    ((MediaMainActivity) getActivity())
                            .enableOrDisableMultipagerTab(true);
                }
            } else if (mScreenDensityTptf) {
                mIDabSetBankScrollButtonSelected.setBankScrollButtonSelected(DAB_PRESET_INDEX);
            } else {
                mIDabSetBankScrollButtonSelected.setBankScrollButtonSelected(MediaConstants.INDEX_ONE);
            }
        } else if (viewId == R.id.button_dab_all_refresh_list) {
            mRefreshListButton.setVisibility(View.INVISIBLE);
            mLinearLayoutScanning.setVisibility(View.VISIBLE);
            mConstraintLayoutDabContainer.setVisibility(View.GONE);
            new Handler().postDelayed(() -> {
                mIsStationListUpdated = MediaConstants.CONST_FALSE;
                mRadioBrowseScanPresenter.clearFilteredStationList(RadioConstants.Band.BAND_DAB);
            }, MediaConstants.REFRESH_LIST_HANDLER_DELAY);
        } else {
            TraceLog.log(Log.INFO, TAG, "Default method invoked");
        }
        TraceLog.exitLog();
    }

    /**
     * @param view     : object of View.
     * @param position : Item position.
     * @brief Click event of recycler view item.
     */
    @Override
    public void onClick(View view, int position) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_CLICK_POS, position);
        // Tune method to play the selected station.
        tuneStation(position);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method called when a fragment is destroyed.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mStationList.clear();
        mAdapter = null;
        mRecyclerViewDabList = null;
        if (mKeyboardDialog != null && mKeyboardDialog.isAdded()) {
            TraceLog.log(Log.INFO, TAG,
                    "Inside OnDestroy of DabAllListFragment called hidekeyboard");
            mKeyboardDialog.hideKeyboard();
            mKeyboardDialog = null;
        }
    }

    /**
     * @brief Fragment life cycle method onAttach
     * @param context : object of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.entryLog();
        if (context instanceof IThemeRootUpdater) {
            TraceLog.log(Log.INFO, TAG, "Registered theme listener");
            ((IThemeRootUpdater) context).setRootUpdater(this);
        }
        TraceLog.entryLog();
    }

    /**
     * @param view : object of View.
     * @brief Initialize the widgets.
     */
    private void initializeUi(View view) {
        TraceLog.entryLog();
        mConstraintLayoutDabContainer = view.findViewById(R.id.constraint_layout_dab_list_container);
        mConstraintLayoutRetryContainer = view.findViewById(R.id.constraint_layout_retry);
        LinearLayout linearLayoutBackPress = view.findViewById(R.id.linear_layout_back_press);
        linearLayoutBackPress.setOnClickListener(this);
        TextView textDabTitle = view.findViewById(R.id.text_ensamble_title);
        textDabTitle.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.media_textview_browse_category_all));
        TextView textNoStationsFound = view.findViewById(R.id.text_view_no_station_found);
        textNoStationsFound.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_no_stations_found));
        TextView textRetry = view.findViewById(R.id.text_view_retry);
        textRetry.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.media_dab_button_text_retry));
        TextView textCancel = view.findViewById(R.id.text_view_cancel);
        textCancel.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.cancel));
        mRecyclerViewDabList = view.findViewById(R.id.recycler_dab_station_list);
        mScrollBarFrameLayout = view.findViewById(R.id.frame_layout_scroll_bar);
        mRefreshListButton = view.findViewById(R.id.button_dab_all_refresh_list);
        mLinearLayoutScanning = view.findViewById(R.id.linear_layout_scanning);
        mLinearLayoutScanning.setVisibility(View.GONE);
        mLoadingText = view.findViewById(R.id.text_scan_msg);
        mRefreshListButton.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.media_dab_refresh_list));
        mLoadingText.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_scanning_msg));
        mRefreshListButton.setOnClickListener(this);
        textRetry.setOnClickListener(this);
        textCancel.setOnClickListener(this);
        mConstraintLayoutRetryContainer.setVisibility(View.GONE);
        mAbcbuttonLayout = view.findViewById(R.id.constraint_layout_abc_jump_container);
        mAbcbuttonLayout.setVisibility(View.INVISIBLE);
        if (mScreenDensityTpoL || mScreenDensityEpf) {
            TextView textAbcJump = view.findViewById(R.id.textview_abc_jump);
            textAbcJump.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.media_textview_abc_jump_text));
            mConstraintLayoutAbcJump  = view.findViewById(R.id.constraint_layout_abc_jump);
            mConstraintLayoutAbcJump.setOnClickListener(this);
        } else {
            mAbcbuttonContainer = view.findViewById(R.id.linear_layout_abc_jump_container);
            mAbcbuttonContainer.setVisibility(View.INVISIBLE);
            mButtonAbcJump = view.findViewById(R.id.button_abc_jump);
            mButtonAbcJump.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.media_textview_abc_jump_text));
            mButtonAbcJump.setVisibility(View.INVISIBLE);
            mButtonAbcJump.setOnClickListener(this);
        }
        mLinearLayoutManager = new LinearLayoutManager(getActivity());
        mRecyclerViewDabList.setLayoutManager(mLinearLayoutManager);
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel scan while tab switching.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SCAN_FRAGMENT);
        if (mRadioBrowseScanPresenter.getRadioStationInfo() != null) {
            mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
            setPlayingStationIndex(mStationInfo);
        }
        //Refresh the list
        mIsStationListUpdated = MediaConstants.CONST_FALSE;
        mRadioBrowseScanPresenter.clearFilteredStationList(RadioConstants.Band.BAND_DAB);
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        mAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
        // Disable the tab view

        if (mContext != null && mScreenDensitySeven) {
            // Disable the tab view
            setMediaTabVisibility(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get next cursor position.
     * @param prevCursorPosition : previous cursor position
     * @return int : next cursor position
     */
    private int getNextCursorPosition(int prevCursorPosition) {
        TraceLog.entryLog();
        int nextCursorPosition = prevCursorPosition + mCurrentStepSize;
        if (mCurrentStepSize == MediaConstants.CONST_ONE) {
            if (nextCursorPosition >= mStationList.size()) {
                nextCursorPosition = mStationList.size() - MediaConstants.CONST_ONE;
            }
        } else {
            if (mCurrentStepSize == MediaConstants.CONST_MINUS_ONE) {
                if (nextCursorPosition < MediaConstants.CONST_ZERO) {
                    nextCursorPosition = MediaConstants.CONST_ZERO;
                }
            }
        }
        TraceLog.exitLog();
        mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_NEXT_POS, nextCursorPosition);
        return nextCursorPosition;
    }

    /**
     * @brief Method used to notify dab station list request.
     * @param stationList : station info list.
     */
    @Override
    public void onNotifyRequestStationList(List<StationInfo> stationList) {
        TraceLog.entryLog();
        synchronized (this) {
            if (mTempAllList != null && stationList != null
                    && !stationList.isEmpty()) {
                mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_NOTIFY, stationList.size());
                if (!stationList.equals(mTempAllList)) {
                    mTempAllList.addAll(stationList);
                } else {
                    TraceLog.log(Log.INFO, TAG, "StationList and TempList are same");
                }
                mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_NOTIFY_TEMP, mTempAllList.size());
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_NOTIFY_LIST_EMPTY);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify request station list complete.
     * @param stationListScanStatus : Status of station list completion.
     */
    @Override
    public void onNotifyRequestStationListComplete(int stationListScanStatus) {
        TraceLog.entryLog();
        if (stationListScanStatus == RadioConstants.RequestResult.REQUEST_RESULT_COMPLETE) {
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_NOTIFY_STATION_LIST_COMPLETE,
                    new Integer[]{mTempAllList.size(), mStationList.size()});
            boolean buttonVisibilityStatus;
            if (!mIsStationListUpdated) {
                TraceLog.log(Log.INFO, TAG, "Temp list to be updated"
                        + mTempAllList.size());
                mLinearLayoutScanning.setVisibility(View.GONE);
                mRefreshListButton.setVisibility(View.VISIBLE);
                if (!mStationList.isEmpty()) {
                    mStationList.clear();
                }
                mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_ON_NOTIFY_STATION_LIST_SIZE, mTempAllList.size());
                if (!mTempAllList.isEmpty() && mTempAllList.get(RadioConstants.ZERO_VALUE) != null
                        && mTempAllList.get(RadioConstants.ZERO_VALUE).getBandMode() == RadioConstants.Band.BAND_DAB) {
                    mStationList.addAll(mTempAllList);
                    mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_NOTIFY_COMPLETE, mStationList.size());
                    mTempAllList.clear();
                }
                mIsStationListUpdated = true;
                if (mAdapter != null) {
                    mAdapter.setStationListData(mStationList);
                }
                //Hiding the list container and Abc jump button if list is empty.
                if (mStationList.isEmpty()) {
                    mAbcbuttonLayout.setVisibility(View.INVISIBLE);
                    if (mScreenDensityTpoL || mScreenDensityEpf) {
                        TraceLog.log(Log.INFO, TAG,
                                "Inside If Condition for eight and 10.1L empty case");
                    } else {
                        mAbcbuttonContainer.setVisibility(View.INVISIBLE);
                        mButtonAbcJump.setVisibility(View.INVISIBLE);
                        TraceLog.log(Log.INFO, TAG,
                                "Inside else Condition for eight and 10.1L empty case");
                    }
                    TraceLog.log(Log.INFO, TAG, "Button InVisible");
                    mConstraintLayoutDabContainer.setVisibility(View.GONE);
                } else {
                    mConstraintLayoutDabContainer.setVisibility(View.VISIBLE);
                    mAbcbuttonLayout.setVisibility(View.VISIBLE);
                    if (mScreenDensityTpoL || mScreenDensityEpf) {
                        mConstraintLayoutAbcJump.setVisibility(View.VISIBLE);
                        TraceLog.log(Log.INFO, TAG,
                                "Inside if Condition for eight and 10.1L not empty case");
                    } else {
                        mAbcbuttonContainer.setVisibility(View.VISIBLE);
                        mButtonAbcJump.setVisibility(View.VISIBLE);
                        TraceLog.log(Log.INFO, TAG,
                                "Inside else Condition for eight and 10.1L not empty case");
                    }
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Button Visible");
                }
                mRefreshListButton.setVisibility(View.VISIBLE);

                TraceLog.log(Log.INFO, TAG, "List size = " + mStationList.size());
                //Hiding the scroll Up/Down arrow button ,If station list size below 4.
                if (mStationList.size() < MediaConstants.STATION_LIST_FOUR_ITEM_COUNT) {
                    buttonVisibilityStatus = false;
                    mScrollBarFrameLayout.setVisibility(View.INVISIBLE);
                } else {
                    buttonVisibilityStatus = true;
                    mScrollBarFrameLayout.setVisibility(View.VISIBLE);
                }
                if (mScreenDensitySeven || mScreenDensityTptf) {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(buttonVisibilityStatus);
                } else {
                    mScroll.changeScrollUpAndDownButtonsVisibility(buttonVisibilityStatus);
                }

                if (mRadioBrowseScanPresenter.getRadioStationInfo() != null) {
                    mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
                    setPlayingStationIndex(mStationInfo);
                }

            } else {
                mTempAllList.clear();
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationList");
                // Assigning current selected fragment as browse fragment
                if (mScreenDensitySeven && getFragmentManager() != null
                        && mIsResumed) {
                    getFragmentManager().popBackStack();
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "station list scan is not complete");
        }
        TraceLog.exitLog();
    }

    /**
     * @param sourceStateInfo : Object of SourceStateInfo class.
     * @brief Method for notify source change from dab service.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (sourceStateInfo != null) {
            if (!MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                handleSourceChange(sourceStateInfo);
            } else {
                TraceLog.log(Log.INFO, TAG, "Active source is not Radio");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param sourceStateInfo : source state info.
     * @brief Method for handling the source update.
     */
    private void handleSourceChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        int activeSourceType = sourceStateInfo.getSourceType();
        if (getFragmentManager() != null) {
            int response = mRadioBrowseScanPresenter.clearFilteredStationList(activeSourceType);
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_ACTIVE_SOURCE_TYPE, activeSourceType);
            TraceLog.log(Log.INFO, TAG, "Response : " + response);
        }
        TraceLog.exitLog();
    }

    /**
     * @param stationInfo : Object of StationInfo class.
     * @brief Method is used to notify radio station change.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            mStationInfo = stationInfo;
        }
        TraceLog.exitLog();
    }

    /**
     * @param position : scroll the bar based on this value.
     * @brief Method to scroll list item  using common control.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (mScreenDensitySeven || mScreenDensityTptf) {
            mRecyclerViewDabList.stopScroll();
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_SCROLL_DONE, position);
            mRecyclerViewDabList.scrollBy(CONSTANT_ZERO, position);
            if (mAdapter != null && mAdapter.getCursorVisibility()) {
                mAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll common control.
     * @param position : scroll is done base on this value
     * @param isLongPress : boolean value to indicate the up/down button press
     * @param isThumbDragging : boolean value to indicate thumb thumb scroll
     */
    @Override
    public void onScrollDone(int position, boolean isLongPress, boolean isThumbDragging) {
        TraceLog.entryLog();
        if (mScreenDensityEpf || mScreenDensityTpoL) {
            if (mLinearLayoutManager.findLastVisibleItemPosition()
                    == mRecyclerViewDabList.getAdapter().getItemCount() - 1) {
                mRecyclerViewDabList.smoothScrollToPosition(position);
            } else {
                mLinearLayoutManager.scrollToPositionWithOffset(position, 0);
            }
            if (mAdapter != null && mAdapter.getCursorVisibility()) {
                mAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        mLogUtility.warn(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_BROWSE_KNOB_EVENT_ENTER_KEY_PRESS);
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowseScanPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SCAN_FRAGMENT && mAdapter != null
                && mAdapter.getCursorVisibility()) {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in browse scan");
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
            int cursorItemPosition = mAdapter.getCursorItemPosition();
            // Tune method to play the selected station.
            tuneStation(cursorItemPosition);
        } else {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action not required:"
                    + mRadioBrowseScanPresenter.getCurrentFragment());
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ);
        }
    }

    /**
     * @param stepSize : Rotated step size of tune knob.
     * @brief Method to get the listener of tune knob scrolled right.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_SCROLL_RIGHT_POS, stepSize);
        // Checking whether the current fragment is visible or not.
        TraceLog.log(Log.INFO, TAG, "DAB TuneKnob right Current Fragment : "
                + mRadioBrowseScanPresenter.getCurrentFragment());
        if (mRadioBrowseScanPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.SCAN_FRAGMENT) {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in browse scan");
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            // Change the selected list item position up.
            cursorMoveDownList(stepSize);
        } else {
            // Event of scroll right.
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ);
        }
    }

    /**
     * @param stepSize : Rotated step size of tune knob.
     * @brief Method to get the listener of tune knob scrolled left.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_SCROLL_LEFT_POS, stepSize);
        // Checking whether the current fragment is visible or not.
        TraceLog.log(Log.INFO, TAG, "DAB TuneKnob left Current Fragment : "
                + mRadioBrowseScanPresenter.getCurrentFragment());
        if (mRadioBrowseScanPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.SCAN_FRAGMENT) {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in browse scan");
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            // Change the selected list item position down.
            cursorMoveUpList(stepSize);
        } else {
            // Event of scroll left.
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
        }
    }

    /**
     * @brief handling hide keyboard event
     */
    @Override
    public void onHideKeyboard() {
        TraceLog.entryLog();
        mIsKeyboardActive = false;
        mKeyboardDialog = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Get Text from ABC keyboard
     * @param textData : key pressed from ABC keyboard
     */
    @Override
    public void onTextChange(String textData) {
        String abcChar = textData;
        mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_ON_TXT_CHNG_PRESSED_KEY, abcChar);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                int abcSearchItemIndex = MediaConstants.ITEM_INVALID;
                if (mAbcSectionIndexList != null) {
                    for (AbcSectionIndex abcSectionIndex : mAbcSectionIndexList) {
                        if (abcChar.equalsIgnoreCase(abcSectionIndex.getCharacter())) {
                            abcSearchItemIndex = abcSectionIndex.getIndex();
                            break;
                        }
                    }
                }
                int finalAbcSearchItemIndex = abcSearchItemIndex;
                if (getActivity() != null && isAdded()) {
                    if (finalAbcSearchItemIndex <= mStationList.size()
                            && finalAbcSearchItemIndex != MediaConstants.ITEM_INVALID) {
                        LinearLayoutManager layoutManager = (LinearLayoutManager)
                                mRecyclerViewDabList.getLayoutManager();

                        if (layoutManager != null) {
                            layoutManager.scrollToPositionWithOffset(
                                    finalAbcSearchItemIndex, MediaConstants.CONST_ZERO);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "layoutManager is null");
                            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "MediaBrowseListFragment onTextChange layoutManager");
                        }
                    }
                }
            }
        }, MediaConstants.CONST_TEN);
        mKeyboardDialog = null;
    }

    /**
     * @brief Tune method to play the selected station.
     * @param position : selected list item position.
     * @brief Tune method to play the selected station.
     */
    private void  tuneStation(int position) {
        mLogUtility.warn(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_TUNE_STATION_POSITION);
        mRadioBrowseScanPresenter.requestRadioMuteState();
        if (!mStationList.isEmpty() && position != MediaConstants.INVALID_POSITION) {
            mRadioBrowseScanPresenter.setSelectedSource(mStationList
                    .get(position).getId().getBand());
            int tuneStatus = mRadioBrowseScanPresenter.tuneService(
                    mStationList.get(position).getId());
            TraceLog.log(Log.INFO, TAG, "tune station status " + tuneStatus);
            mRadioBrowseScanPresenter.setLowestIndexPreset(true);
            mRadioBrowseScanPresenter.setStationSelectFromBrowse(true);
            if (tuneStatus == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                if (getFragmentManager() != null && mDabBrowseStateChangeNotification != null) {
                    // For switching to now playing screen on back press.
                    mDabBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "getting frequency status is failed");
                mLogUtility.warn(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_GETING_FREQUENCY_STATUS_FAILED);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "tune list is empty ");
            mLogUtility.warn(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_STATION_INFO_ARRAY_LIST_EMPTY);

        }
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    private void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof DabBrowseFragment) {
                ((DabBrowseFragment) fragment).setMediaTabVisibility(visibility);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param stationInfo : Object of stationInfo class.
     * @brief Method to check if current playing station is in station scan list and
     *        set highlighted index in DabBrowseAllListAdapter to that position.
     */
    private void setPlayingStationIndex(StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Station INFO " + stationInfo
                + "Total list SIZE " + mStationInfoArrayList.size());
        if (mAdapter != null) {
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_PLAYING_FREQUENCY, stationInfo.toString());
            mAdapter.setCurrentStationInfo(stationInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @param stepSize : Rotated step size of tune knob.
     * @brief Tune method to change the selected list item position up.
     */
    private void cursorMoveDownList(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_ITEM_POS_UP_STEP, stepSize);
        if (!mStationList.isEmpty() && mAdapter != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_CURSOR_DOWN,
                    new Integer[]{stepSize, MediaUtils.booleanToInt(mAdapter.getCursorVisibility())});
            if (!mAdapter.getCursorVisibility()) {
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mRecyclerViewDabList.getLayoutManager();
                int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
                updateSelectedListItem(firstVisiblePosition);
                mAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
                stepSize = stepSize - MediaConstants.CONST_ONE;
            }

            for (int index = MediaConstants.INDEX_ZERO; index < stepSize; index++) {
                int delayMillis = index * MediaConstants.CONST_TEN;
                mCurrentStepSize = MediaConstants.CONST_ONE;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationList or adapter");
        }
        TraceLog.exitLog();
    }

    /**
     * @param stepSize : Rotated step size of tune knob.
     * @brief Method to change the selected list item position down.
     */
    private void cursorMoveUpList(int stepSize) {
        mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_ITEM_POS_DOWN_STEP, stepSize);
        if (!mStationList.isEmpty() && mAdapter != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_CURSOR_UP,
                    new Integer[]{stepSize, MediaUtils.booleanToInt(mAdapter.getCursorVisibility())});
            if (!mAdapter.getCursorVisibility()) {
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mRecyclerViewDabList.getLayoutManager();
                int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
                updateSelectedListItem(lastVisiblePosition);
                mAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
                stepSize = stepSize - MediaConstants.CONST_ONE;
            }

            for (int index = MediaConstants.INDEX_ZERO; index < stepSize; index++) {
                int delayMillis = index * MediaConstants.CONST_TEN;
                mCurrentStepSize = MediaConstants.CONST_MINUS_ONE;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationList or adapter");
        }
    }

    /**
     * @param position : position of selected item.
     * @brief Method to highlight preset list item in browse preset manager.
     */
    public void updateSelectedListItem(int position) {
        mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_FRAGMENT_UPDATE_SELECTED_LIST_ITEM_POS,
                position);
        if (mAdapter != null) {
            mAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @param stateChangeNotification : Instance of IDabBrowseStateChangeNotification.
     * @brief Method to set IDabBrowseStateChangeNotification.
     */
    public void setDabSwitchTabListener(IRadioBrowseStateChangeNotification
                                                stateChangeNotification) {
        mDabBrowseStateChangeNotification = stateChangeNotification;
    }

    /**
     * @brief to get ABC keyboard
     */
    private void getAbcKeyboard() {
        TraceLog.entryLog();
        if (mStationList != null && !mStationList.isEmpty() && mAbcSectionIndexList != null) {
            mAbcSectionIndexList.clear();
            mAbcList.clear();
            for (int index = RadioConstants.CONST_ZERO; index < mStationList.size(); index++) {
                if (mStationList.get(index).getStationName() != null && !mStationList
                        .get(index).getStationName().isEmpty()) {
                    String firstLetter = DabUtilities.normalisedChar(mStationList.get(index)
                            .getStationName().charAt(RadioConstants.CONST_ZERO));
                    if (!mAbcList.contains(firstLetter)) {
                        mAbcList.add(firstLetter);
                        AbcSectionIndex abcSectionIndex = new AbcSectionIndex(firstLetter, index);
                        mAbcSectionIndexList.add(abcSectionIndex);
                    }
                }
            }
            mKeyboardDialog = new KeyboardDialogFragment();
            mKeyboardDialog.setBandType(ServiceInterfaceManager.getInstance()
                    .getRadioHmiServiceInterface().getCurrentBand());
            mKeyboardDialog.setKeyboardChangeListener(this);
            mKeyboardDialog.setKeyboardHideListener(this);
            Bundle args = new Bundle();
            args.putStringArrayList(MediaStringConstants.MEDIA_TEXTVIEW_ABC_CHAR_LIST_NAME, mAbcList);
            mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_ABC_ARRAY, mAbcList.toString());
            TraceLog.log(Log.INFO, TAG, "ABC_List_Array : " + mAbcList.toString());
            mKeyboardDialog.setArguments(args);
            getChildFragmentManager().beginTransaction().add(mKeyboardDialog,
                    "dab_all_list_keyboard_dialog_fragment").commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.INFO, TAG, "mAbcCharList is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabAllListFragment getAbcKeyboard mAbcSectionIndexList");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method show popup when user tries to interact with driver distraction locked items.
     * @param message : message for popup.
     * @param displayTime : popup display time.
     */
    private void showDdPopup(String message, int displayTime) {
        TraceLog.entryLog();
        mRadioBrowseScanPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                .CONFIRMATION_TONE_2);
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.BUTTONLESS);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringResource(mContext, MediaStringConstants
                .CONST_MEDIA_POPUP_DEFAULT_TITLE));
        mediaPopupInfo.setPopupMessage(message);
        mediaPopupInfo.setTimeout(displayTime);
        mediaPopupInfo.setButtonText(new String[]{});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_DAB_ALL_LIST_FRAG_SHOW_DD_ON_POPUP_TIME_OUT_ID, popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id
             * @param buttonId : button Id
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_DAB_ALL_LIST_FRAG_SHOW_DD_ON_BTN_SELECTED_POPUP_ID_BTN_ID,
                        new Integer[]{popupId, buttonId});
                TraceLog.exitLog();
            }
        });
        int stateValue = mRadioBrowseScanPresenter.getJudgementState(
                Constants.JudgmentType.TYPE_3);
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_DAB_ALL_LIST_FRAG_SHOW_DD_STATE_VALUE, stateValue);
        if (stateValue == Constants.JudgmentState.RESTRICTED) {

            if (mKeyboardDialog != null && mKeyboardDialog.isAdded()) {
                mKeyboardDialog.dismiss();
                mKeyboardDialog = null;
            }
        } else {
            if (stateValue != Constants.JudgmentState.NOT_RESTRICTED) {
                TraceLog.log(Log.INFO, TAG, "Error!! State not recognised");
                mLogUtility.warn(DabHmiLogIds.MEDIA_HMI_DAB_ALL_LIST_FRAG_SHOW_DD_STATE_NOT_RECOGNISED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified to call station list
     * @param listSize : Station list size.
     */
    @Override
    public void onUpdateStationList(int listSize) {
        TraceLog.entryLog();
        //Fetching Dab station list
        int sortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_DAB_ALL_LIST_UPDATE_STATION_LIST_SIZE, listSize);
        mRadioBrowseScanPresenter.requestGetStationList(mCurrentBand, RadioConstants.DEFAULT_VALUE,
                listSize, sortMode);
        TraceLog.exitLog();
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        if (mRecyclerViewDabList != null) {
            if (mScrollListener != null) {
                mRecyclerViewDabList.removeOnScrollListener(mScrollListener);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabBrowseAllList onDestroyView mRecyclerViewDabList");
        }
        super.onDestroyView();
        TraceLog.exitLog();
    }


    /**
     * @brief  Method to notify value from DabBrowseAllListAdapter.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded() && mAdapter != null) {
            mAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mIsResumed = true;
        TraceLog.entryLog();
        registerGlobalLayoutListener();
        //for highlighting the current playing station.
        if (mRadioBrowseScanPresenter.getRadioStationInfo() != null) {
            mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
            setPlayingStationIndex(mStationInfo);
        }
        if (mScreenDensitySeven) {
            // Disable the tab view
            setMediaTabVisibility(false);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid density");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mIsResumed = false;
        super.onPause();
        unRegisterGlobalLayoutListener();
        mIsKeyboardActive = false;
        mKeyboardDialog = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerViewDabList != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_ALIVE, "DabBrowseAllListFragment");
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW, "DabBrowseAllListFragment");
                mViewTreeObserver = mRecyclerViewDabList.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabBrowseAllListFragment SrcSltFrag:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globalLayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_RGTR_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerViewDabList != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "DabBrowseAllListFragment");
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW,
                        "DabBrowseAllListFragment");
                mViewTreeObserver = mRecyclerViewDabList.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabBrowseAllListFragment SrcSltFrag:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }
}
