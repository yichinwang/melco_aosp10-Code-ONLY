/**
 * @file        DabGenreManagerFragment.java
 * @brief       This file contains the implementation
 *              of the Dab fetching data and progress display fragment
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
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
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabGenrePtyData;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabUtilities;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseScanPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowseScanPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.DabBrowseGenreListPresenterImp;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.IDabBrowseGenreListPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.KeyboardDialogFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabGenreManagerListAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseScanView;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


/**
 * @brief Implementation for DabGenreManagerFragment class.
 *        It contains the implementation RadioBrowseScanView
 *        required to fulfill the fragment.
 */
public class DabGenreManagerFragment extends MediaBaseFragment
        implements IRadioBrowseScanView, View.OnClickListener, ListPageScrollerFragment
        .ScrollFragmentInteractionListener, IRecyclerViewClickListener,
        IDabBrowseGenreListView, IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener,
        KeyboardDialogFragment.KeyboardChangeListener, KeyboardDialogFragment.KeyboardHideListener {

    /**
     * Variable to store the constant value for full width.
     */
    private static final float FULL_WIDTH_PERCENTAGE = 0.9578F;

    /**
     * Variable to store the constant value for normal width.
     */
    private static final float NORMAL_WIDTH_PERCENTAGE = 0.8594F;

    /**
     * Move scroll thump to some delta position initially.
     */
    private static final int DELTA_OFFSET = 1;

    /**
     * Constant for keeping dab ensemble index.
     */
    private static final int DAB_ENSEMBLE_INDEX = MediaConstants.DAB_BROWSE_ENSAMBLE;

    /**
     * Variable to store the constant value for arabic language.
     */
    private static final String ARABIC_LANGUAGE = "ar";

    /**
     * Variable to store the array of genre list items from resource.
     */
    private String[] mGenreListFromResource;

    /**
     * Variable to store the list of DabGenrePtyData info.
     */
    private List<DabGenrePtyData> mGenreList;

    /**
     * Variable to store object of Guideline.
     */
    private Guideline mRecyclerWidthLayoutGuide;

    /**
     * Variable to store the object of FrameLayout.
     */
    private FrameLayout mFrameLayoutScrollBar;

    /**
     * Variable to keep retry container layout.
     */
    private ConstraintLayout mConstraintLayoutRetryContainer;

    /**
     * Variable to keep list container layout.
     */
    private LinearLayout mLinearLayoutListContainer;


    /**
     * Variable to keep Context object.
     */
    private Context mContext;

    /**
     * Variable for getting keyboard status
     */
    private boolean mIsKeyboardOpen;

    /**
     * Variable to store object of ListPageScrollerFragment for scrolling.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store object of RecyclerView to show the Dab list.
     */
    private FastScrollRecyclerView mRecyclerViewDabList;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable to store object of IRadioBrowseScanPresenter.
     */
    private final IDabBrowseGenreListPresenter mDabBrowseGenreListPresenter;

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
     * LogUtility Instance.
     */
    private final LogUtility mLogUtility;

    /**
     * Variable to store object of DabGenreManagerListAdapter.
     */
    private DabGenreManagerListAdapter mAdapter;

    /**
     * Variable for keeping instance of DabBrowseFragment.
     */
    private IDabReplaceMethods mAabBrowseFragment;

    /**
     * Variable to store object of IRadioBrowseScanPresenter.
     */
    private final IRadioBrowseScanPresenter mRadioBrowseScanPresenter;

    /**
     * Variable to store view of parent layout.
     */
    private LinearLayout mLinearLayoutParent;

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
     * Int Variable to keep the value of height of recyclerview item.
     */
    private int mItemHeight;

    /**
     * Variable to store the list for abc keyboard.
     */
    private ArrayList<String> mAbcList = new ArrayList<>();

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Instance of Button.
     */
    private Button mButtonAbcJump;

    /**
     * Variable to store inflated view instance of Abc Keyboard Fragment.
     */
    private KeyboardDialogFragment mKeyboardDialog;

    /**
     * Variable to store ABC button layout
     */
    private LinearLayout mAbcbuttonLayout;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable holds the current step size.
     */
    private int mCurrentStepSize;

    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();

    /**
     * Instance of Abc jump button layout for 8.4 and 10.1 inches.
     */
    private ConstraintLayout mConstraintLayoutAbcJump;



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
        if ((mScreenDensityTpoL || mScreenDensityEpf) && (mAdapter != null && mRecyclerViewDabList != null)) {
            int initialPosition = RadioConstants.ZERO_VALUE;
            if (mScrollDisplacement > RadioConstants.ZERO_VALUE) {
                mScroll.initialize(mItemHeight, mScrollDisplacement, mRecyclerViewDabList);
                mScrollDisplacement = mScroll.getThumbPosition(mRecyclerViewDabList);
                mScroll.setProgressValue(DELTA_OFFSET);
                mScroll.setProgressValue(mScrollDisplacement);
            } else {
                mScroll.initialize(mItemHeight, initialPosition, mRecyclerViewDabList);
                mScrollDisplacement = initialPosition;
            }
        } else {
            if (getContext() != null && mRecyclerViewDabList != null && mListPageScrollerFragment != null) {
                mListPageScrollerFragment.initialize(mRecyclerViewDabList.getHeight());
            }
        }
    };

    /**
     * @brief constructor of DabGenreManagerFragment.
     */
    public DabGenreManagerFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioBrowseScanPresenter = new RadioBrowseScanPresenterImpl(this);
        mDabBrowseGenreListPresenter = new DabBrowseGenreListPresenterImp(this);
        initBaseFragment(mDabBrowseGenreListPresenter);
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
     * @brief  onCreate Method
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mRadioBrowseScanPresenter.start();
        mDabBrowseGenreListPresenter.start();
        mGenreList = new ArrayList<>();
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater           : object of LayoutInflater.
     * @param  container          : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View               : return the View.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.dab_browse_genre_list,
                container, false);
        mContext = view.getContext();
        initializeUi(view);
        if (mScreenDensityTpoL
                || mScreenDensityEpf) {
            ((SimpleItemAnimator) mRecyclerViewDabList.getItemAnimator()).setSupportsChangeAnimations(false);

            mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerViewDabList, false);

            mScroll = new ScrollBarFragment();
            mScrollListener =  new RecyclerView.OnScrollListener() {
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
                 * */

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
            mItemHeight = (int) getActivity().getResources().getDimension(
                    R.dimen.dab_list_item_layout_height);

            mRecyclerViewDabList.setVerticalScrollBarEnabled(false);
            mRecyclerViewDabList.setFastScrollEnabled(false);
            mRecyclerViewDabList.setOnScrollChangeListener(new View.OnScrollChangeListener() {

                @Override
                public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    TraceLog.entryLog();
                    if (mScroll != null) {
                        mScroll.updateUpDownVisibility(mLinearLayoutManager, mAdapter.getItemCount());
                    }
                    TraceLog.exitLog();
                }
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
            if (locale.getLanguage().equals(ARABIC_LANGUAGE) && (mScreenDensitySeven || mScreenDensityTptf)) {
                ConstraintLayout.LayoutParams layoutParams = new ConstraintLayout.LayoutParams(
                        (int) mContext.getResources().getDimension(R.dimen.dab_abc_container_width),
                        (int) mContext.getResources().getDimension(R.dimen.dab_abc_container_height));
                mAbcbuttonLayout.setLayoutParams(layoutParams);
            }
        }

        mGenreListFromResource = DabUtilities.getGenreListFromResource(mContext);
        TraceLog.log(Log.INFO, TAG, "genreList" + mGenreListFromResource.length);
        loadGenreList();
        mAdapter = new DabGenreManagerListAdapter(mContext, mGenreList,
                this);
        mRecyclerViewDabList.setAdapter(mAdapter);
        if (getArguments() != null) {
            Bundle bundle = getArguments();
            TraceLog.log(Log.INFO, TAG, MediaConstants.CLICKED_POSITION
                    + bundle.getInt(MediaConstants.CLICKED_POSITION));
            if (bundle.getInt(MediaConstants.CLICKED_POSITION) != RadioConstants.INVALID_VALUE) {
                mRecyclerViewDabList.getLayoutManager()
                        .scrollToPosition(bundle.getInt(MediaConstants.CLICKED_POSITION));
            }
        }
        BounceViewHelper.addRecyclerView(mRecyclerViewDabList);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief View click events.
     * @param view   : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.relative_layout_back_press) {
            if (getFragmentManager() != null) {
                // Assigning current selected fragment as browse fragment
                mDabBrowseGenreListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                getFragmentManager().popBackStack();
                mDabBrowseStateChangeNotification.popFragment(
                        RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT, RadioConstants.INVALID_VALUE);
                if (!mScreenDensityTptf) {
                    setMediaTabVisibility(true);
                }
            }
        } else if (viewId == R.id.button_dab_genre_refresh_list) {
            mLinearLayoutListContainer.setVisibility(View.GONE);
            mFrameLayoutScrollBar.setVisibility(View.GONE);
            new Handler().postDelayed(this::loadGenreList, MediaConstants.REFRESH_LIST_HANDLER_DELAY);
        } else if (viewId == R.id.text_view_retry) {
            loadGenreList();
        } else if (viewId == R.id.text_view_cancel) {
            if (mScreenDensitySeven || mScreenDensityTpoP) {
                // Assigning current selected fragment as browse fragment
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                if (getFragmentManager() != null) {
                    getFragmentManager().popBackStack();
                }
                mDabBrowseStateChangeNotification.popFragment(RadioConstants.LastModeBrowseFragment
                        .RADIO_BROWSE_FRAGMENT, RadioConstants.INVALID_VALUE);
            } else if (mScreenDensityTptf) {
                mIDabSetBankScrollButtonSelected.setBankScrollButtonSelected(DAB_ENSEMBLE_INDEX);
            } else {
                mIDabSetBankScrollButtonSelected.setBankScrollButtonSelected(MediaConstants.INDEX_THREE);
            }
        } else if (viewId == R.id.button_abc_jump || viewId == R.id.constraint_layout_abc_jump) {
            getAbcKeyboard();
        } else {
            TraceLog.log(Log.INFO, TAG, "Default method invoked");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Click event of recycler view item.
     * @param view       : object of View.
     * @param position   : Item position.
     */
    @Override
    public void onClick(View view, int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_CLICK_POS, position);
        if (position != MediaConstants.INVALID_POSITION) {
            // Tune method to play the selected station.
            mLinearLayoutParent.setVisibility(View.GONE);
            getFilteredStationListByPty(position);
            mAabBrowseFragment.replaceGenreChildListFragment(position, mGenreList.get(position).getmGenreName());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Initialize the widgets.
     * @param view : object of View.
     */
    private void initializeUi(View view) {
        TraceLog.entryLog();
        mScreenDensitySeven = MediaUtils.isSeven(mContext);
        mScreenDensityTptf  = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityEpf   = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpoL  = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTpoP  = MediaUtils.isTenPointOneP(mContext);
        RelativeLayout relativeLayoutBackPress = view.findViewById(R.id.relative_layout_back_press);
        relativeLayoutBackPress.setOnClickListener(DabGenreManagerFragment.this);
        mFrameLayoutScrollBar = view.findViewById(R.id.frame_layout_scroll_bar);
        mLinearLayoutParent = view.findViewById(R.id.linear_layout_browse_genre);
        mRecyclerWidthLayoutGuide = view.findViewById(R.id.guideline_vertical_divider_recycler_width);
        mConstraintLayoutRetryContainer = view.findViewById(R.id.constraint_layout_retry);
        mConstraintLayoutRetryContainer.setVisibility(View.GONE);
        mLinearLayoutListContainer = view.findViewById(R.id.linear_layout_genre_list_container);
        TextView textDabTitle = view.findViewById(R.id.text_genre_title);
        textDabTitle.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.media_textview_browse_genre));
        TextView textNoStationsFound = view.findViewById(R.id.text_view_no_station_found);
        textNoStationsFound.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_no_stations_found));
        TextView textRetry = view.findViewById(R.id.text_view_retry);
        textRetry.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.media_dab_button_text_retry));
        TextView textCancel = view.findViewById(R.id.text_view_cancel);
        textCancel.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.cancel));
        textRetry.setOnClickListener(DabGenreManagerFragment.this);
        textCancel.setOnClickListener(DabGenreManagerFragment.this);
        mRecyclerViewDabList = view.findViewById(R.id.recycler_genre_list);
        mLinearLayoutManager = new LinearLayoutManager(getActivity());
        mRecyclerViewDabList.setLayoutManager(mLinearLayoutManager);
        mFrameLayoutScrollBar.setVisibility(View.GONE);
        mAbcbuttonLayout = view.findViewById(R.id.linear_layout_abc_jump_container);
        mAbcbuttonLayout.setVisibility(View.INVISIBLE);
        if (mScreenDensityTpoL || mScreenDensityEpf) {
            mConstraintLayoutAbcJump  = view.findViewById(R.id.constraint_layout_abc_jump);
            mConstraintLayoutAbcJump.setOnClickListener(this);
        } else {
            mButtonAbcJump = view.findViewById(R.id.button_abc_jump);
            mButtonAbcJump.setOnClickListener(DabGenreManagerFragment.this);
        }
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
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
            if (nextCursorPosition >= mGenreList.size()) {
                nextCursorPosition = mGenreList.size() - MediaConstants.CONST_ONE;
            }
        } else {
            if (mCurrentStepSize == MediaConstants.CONST_MINUS_ONE) {
                if (nextCursorPosition < MediaConstants.CONST_ZERO) {
                    nextCursorPosition = MediaConstants.CONST_ZERO;
                }
            }
        }
        TraceLog.exitLog();
        mLogUtility.info(DabHmiLogIds.DAB_GENRE_MNGR_FRAGMENT_NEXT_POS, nextCursorPosition);
        return nextCursorPosition;
    }

    /**
     * @brief Method to load list of DabGenrePtyData info from tuner.
     */
    private void loadGenreList() {
        TraceLog.entryLog();
        mGenreList.clear();
        List<DabGenrePtyData> genreList =  mDabBrowseGenreListPresenter
                .getGenreList(RadioConstants.Band.BAND_DAB, mGenreListFromResource);
        if (genreList != null) {
            mGenreList.addAll(genreList);
            TraceLog.log(Log.INFO, TAG, "mGenreList" + mGenreList.size());
            mLogUtility.info(DabHmiLogIds.DAB_GENRE_MNGR_FRAGMENT_LOAD_GENRE_LIST, mGenreList.size());
            if (mAdapter != null) {
                mAdapter.notifyDataSetChanged();
            }
            if (mGenreList.size() > MediaConstants.CONST_ZERO) {
                mLinearLayoutListContainer.setVisibility(View.VISIBLE);
                mAbcbuttonLayout.setVisibility(View.VISIBLE);
                if (mScreenDensityTpoL || mScreenDensityEpf) {
                    mConstraintLayoutAbcJump.setVisibility(View.VISIBLE);
                } else {
                    mButtonAbcJump.setVisibility(View.VISIBLE);
                }
            } else {
                mLinearLayoutListContainer.setVisibility(View.GONE);
                mAbcbuttonLayout.setVisibility(View.INVISIBLE);
                if (mScreenDensityTpoL || mScreenDensityEpf) {
                    mConstraintLayoutAbcJump.setVisibility(View.INVISIBLE);
                } else {
                    mButtonAbcJump.setVisibility(View.INVISIBLE);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "genreList");
        }
        showScrollButton();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight preset list item in browse preset manager.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_UPDATE_SELECTED_LIST_ITEM_POS,
                position);
        if (mAdapter != null) {
            mAdapter.updateSelectedListItem(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel scan while tab switching.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        // Assigning current selected fragment as browse genre fragment
        mDabBrowseGenreListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.GENRE_FRAGMENT);
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        mAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
        if (mContext != null && mScreenDensitySeven) {
            setMediaTabVisibility(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll list item  using common control.
     * @param position : scroll the bar based on this value.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (mScreenDensitySeven || mScreenDensityTptf) {
            mRecyclerViewDabList.stopScroll();
            mRecyclerViewDabList.scrollBy(MediaConstants.CONST_ZERO, position);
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
        TraceLog.entryLog();
        mLogUtility.warn(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_BROWSE_KNOB_EVENT_ENTER_KEY_PRESS);
        // Checking whether the current fragment is visible or not.
        if (mDabBrowseGenreListPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.GENRE_FRAGMENT && mAdapter != null
                && mAdapter.getCursorVisibility()) {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in browse scan");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
            int cursorItemPosition = mAdapter.getCursorItemPosition();
            // Tune method to play the selected station.
            getFilteredStationListByPty(cursorItemPosition);
            mAabBrowseFragment.replaceGenreChildListFragment(cursorItemPosition,
                    mGenreList.get(cursorItemPosition).getmGenreName());
        } else {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action not required:"
                    + mDabBrowseGenreListPresenter.getCurrentFragment());
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_SCROLL_RIGHT_POS, stepSize);
        // Checking whether the current fragment is visible or not.
        if (mDabBrowseGenreListPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.GENRE_FRAGMENT) {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in browse scan");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            // Change the selected list item position up.
            cursorMoveDownList(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_SCROLL_LEFT_POS, stepSize);
        // Checking whether the current fragment is visible or not.
        if (mDabBrowseGenreListPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.GENRE_FRAGMENT) {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in browse scan");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            // Change the selected list item position down.
            cursorMoveUpList(stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief onDestroy Method
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mRadioBrowseScanPresenter.stop();
        mDabBrowseGenreListPresenter.stop();
        if (mKeyboardDialog != null && mKeyboardDialog.isAdded()) {
            TraceLog.log(Log.INFO, TAG,
                    "Inside OnDestroy of DabGenreManagerFragment called hidekeyboard");
            mKeyboardDialog.hideKeyboard();
            mIsKeyboardOpen = false;
            mKeyboardDialog = null;
        }
    }

    /**
     * @brief Ondestroy view.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        if (mRecyclerViewDabList != null) {
            if (mScrollListener != null) {
                mRecyclerViewDabList.removeOnScrollListener(mScrollListener);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabGenreManger onDestroyView mRecyclerViewDabList");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to get filtered station list by pty.
     * @param position : Selected item position.
     */
    private void getFilteredStationListByPty(int position) {
        TraceLog.entryLog();
        List<PtyInfo> ptyInfos = createPtyList(mGenreList);
        int responseValue = setFilteredStationListByPty(RadioConstants.Band.BAND_DAB,
                getClickedGenreListItem(ptyInfos, position));
        TraceLog.log(Log.INFO, TAG, "Response " + responseValue);
        mLogUtility.info(DabHmiLogIds.DAB_GENRE_SET_FILTER_STATION_LIST, responseValue);
        TraceLog.exitLog();
    }

    /**
     * @brief  Get Genre list that is clicked by user.
     * @param  genreList         : Genre list.
     * @param  adapterPosition   : Adapter position.
     * @return List              : Clicked list item.
     */
    private List<PtyInfo> getClickedGenreListItem(List<PtyInfo> genreList, int adapterPosition) {
        TraceLog.entryLog();
        List<PtyInfo> ptyInfoList = new ArrayList<>();
        if (adapterPosition != RadioConstants.INVALID_VALUE) {
            ptyInfoList.add(genreList.get(adapterPosition));
        }
        TraceLog.log(Log.INFO, TAG, "ptyInfoList" + ptyInfoList.toString());
        TraceLog.log(Log.INFO, TAG, "TotalListSize" + genreList.size()
                + "adapterPosition :" + adapterPosition + " " + ptyInfoList.size());
        mLogUtility.info(DabHmiLogIds.DAB_CLICKED_GENRE_ITEM_INFO, "ptyInfoList" + ptyInfoList.toString()
                + "TotalListSize" + genreList.size() + "adapterPosition :"
                + adapterPosition + " " + ptyInfoList.size());
        TraceLog.exitLog();
        return ptyInfoList;
    }

    /**
     * @brief   Method used to create PtyInfo list from genre List.
     * @param  dabGenrePtyList   : Genre list.
     * @return List              : Created PtyInfo List.
     */
    private List<PtyInfo> createPtyList(List<DabGenrePtyData> dabGenrePtyList) {
        List<PtyInfo> ptyInfolist = new ArrayList<>();
        ptyInfolist.clear();
        for (int i = 0; i < dabGenrePtyList.size(); i++) {
            PtyInfo ptyInfo = new PtyInfo();
            ptyInfo.setCode(dabGenrePtyList.get(i).getmPtyId());
            ptyInfo.setGenre(dabGenrePtyList.get(i).getmGenre());
            ptyInfolist.add(ptyInfo);
        }
        return ptyInfolist;
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveDownList(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP, stepSize);
        if (!mGenreList.isEmpty() && mAdapter != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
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
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveUpList(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN, stepSize);
        if (!mGenreList.isEmpty() && mAdapter != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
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
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide scroll up and down arrow button.
     */
    private void showScrollButton() {
        TraceLog.entryLog();
        Runnable runnable = () -> {
            if (isAdded() && mListPageScrollerFragment != null) {
                TraceLog.log(Log.INFO, TAG, "showScrollButton() first"
                        + mLinearLayoutManager.findFirstCompletelyVisibleItemPosition()
                        + " last :" + mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        + " adapter " + mAdapter.getItemCount());
                if (mGenreList == null || mGenreList.isEmpty()) {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
                    mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                    TraceLog.log(Log.INFO, TAG, "mGenreList is  empty");
                    setFullWidthForRecyclerView(true);
                } else if (mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() <= RadioConstants.ZERO_VALUE
                        && (mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == mAdapter.getItemCount() - RadioConstants.ONE_VALUE
                        || mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == RadioConstants.INVALID_VALUE)) {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
                    TraceLog.log(Log.INFO, TAG, "mGenreList is not empty");
                    mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                    setFullWidthForRecyclerView(true);
                } else {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
                    setFullWidthForRecyclerView(false);
                    TraceLog.log(Log.INFO, TAG, "mListPageScrollerFragment is not null");
                    TraceLog.log(Log.INFO, TAG, "in else case");
                    mFrameLayoutScrollBar.setVisibility(View.VISIBLE);
                }
            } else if (isAdded() && mScroll != null) {
                TraceLog.log(Log.INFO, TAG, "showScrollButton() first"
                        + mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() + " last :"
                        + mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        + " adapter " + mAdapter.getItemCount());
                if (mGenreList == null || mGenreList.isEmpty()) {
                    mScroll.changeScrollUpAndDownButtonsVisibility(false);
                    mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                    TraceLog.log(Log.INFO, TAG, "mGenreList is null");
                    setFullWidthForRecyclerView(true);
                } else if (mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() <= RadioConstants.ZERO_VALUE
                        && (mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == mAdapter.getItemCount() - RadioConstants.ONE_VALUE
                        || mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == RadioConstants.INVALID_VALUE)) {
                    mScroll.changeScrollUpAndDownButtonsVisibility(false);
                    TraceLog.log(Log.INFO, TAG, "mLinearLayoutManager is not null");
                    mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                    setFullWidthForRecyclerView(true);
                } else {
                    mScroll.changeScrollUpAndDownButtonsVisibility(true);
                    setFullWidthForRecyclerView(false);
                    TraceLog.log(Log.INFO, TAG, "In else case");
                    mFrameLayoutScrollBar.setVisibility(View.VISIBLE);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Default method invoked");
            }
        };
        new Handler().postDelayed(runnable, RadioConstants.ZERO_VALUE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set IDabBrowseStateChangeNotification.
     * @param stateChangeNotification : Instance of IDabBrowseStateChangeNotification.
     */
    public void setDabSwitchTabListener(IRadioBrowseStateChangeNotification
                                                stateChangeNotification) {
        mDabBrowseStateChangeNotification = stateChangeNotification;
    }

    /**
     * @brief  Method to set last mode.
     * @param  fragment        : Variable to store object of DabBrowseFragment.
     */
    public void setRadioBrowseLastMode(IDabReplaceMethods fragment) {
        mAabBrowseFragment = fragment;
    }

    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByPty(int band, List<PtyInfo> ptyList) {
        return mDabBrowseGenreListPresenter.setFilteredStationListByPty(band, ptyList);
    }

    /**
     * @brief  Method to notify value from DabGenreManagerListAdapter.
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
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        if (mScreenDensitySeven) {
            setMediaTabVisibility(false);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid density");
        }
        registerGlobalLayoutListener();
        showScrollButton();
        mLinearLayoutParent.setVisibility(View.VISIBLE);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        unRegisterGlobalLayoutListener();
        mIsKeyboardOpen = false;
        mKeyboardDialog = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the view to full width and normal width.
     * @param fullWidth : type of width to apply
     */
    private void setFullWidthForRecyclerView(boolean fullWidth) {
        TraceLog.entryLog();
        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams)
                mRecyclerWidthLayoutGuide.getLayoutParams();
        if (fullWidth && (mScreenDensityTpoL || mScreenDensityEpf)) {
            params.guidePercent = FULL_WIDTH_PERCENTAGE;
        } else {
            params.guidePercent = NORMAL_WIDTH_PERCENTAGE;
        }

        mRecyclerWidthLayoutGuide.setLayoutParams(params);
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
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_ALIVE, "DabGenreManagerFragment");
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW, "DabGenreManagerFragment");
                mViewTreeObserver = mRecyclerViewDabList.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabGenreManagerFragment SrcSltFrag:registerGlobalLayoutListener is_null");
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
                        "DabGenreManagerFragment");
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW,
                        "DabGenreManagerFragment");
                mViewTreeObserver = mRecyclerViewDabList.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabGenreManagerFragment SrcSltFrag:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief to get ABC keyboard
     */
    private void getAbcKeyboard() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "DGMF_Entered getAbcKeyboard()");
        if (mGenreList != null && !mGenreList.isEmpty()) {
            TraceLog.log(Log.INFO, TAG, "DGMF_getAbcKeyboard_mEnsembleInfoList_not_null");
            for (DabGenrePtyData station : mGenreList) {
                if (station.getmGenreName() != null && !station.getmGenreName().isEmpty()) {
                    char c = station.getmGenreName().charAt(RadioConstants.CONST_ZERO);
                    mAbcList.add(Character.toString(c));
                }
            }
            mLogUtility.info(DabHmiLogIds.DAB_GENRE_AVAILABLE_ABC_CHAR_SIZE, mAbcList.size());
            if (!mIsKeyboardOpen) {
                mKeyboardDialog = new KeyboardDialogFragment();
                mKeyboardDialog.setBandType(ServiceInterfaceManager.getInstance()
                        .getRadioHmiServiceInterface().getCurrentBand());
                mKeyboardDialog.setKeyboardChangeListener(this);
                mKeyboardDialog.setKeyboardHideListener(this);
                Bundle args = new Bundle();
                args.putStringArrayList(MediaStringConstants.MEDIA_TEXTVIEW_ABC_CHAR_LIST_NAME, mAbcList);
                mKeyboardDialog.setArguments(args);
                getChildFragmentManager().beginTransaction().add(mKeyboardDialog,
                        "dab_genre_keyboard_dialog_fragment").commitAllowingStateLoss();
                mIsKeyboardOpen = true;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "DGMF_mGenreList_getAbcKeyboard_is_null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DGMF_getAbcKeyboard mGenreList");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get Text from ABC keyboard
     * @param textData : key pressed from ABC keyboard
     */
    @Override
    public void onTextChange(String textData) {
        TraceLog.entryLog();
        String abcChar = textData;
        TraceLog.log(Log.INFO, TAG, "Key pressed in dialog " + abcChar);
        mLogUtility.info(DabHmiLogIds.DAB_GENRE_MNGR_FRAGMENT_ON_TXT_CHNG_PRESSED_KEY, abcChar);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                int abcSearchItemIndex = RadioConstants.INVALID_VALUE;
                for (int position = RadioConstants.CONST_ZERO; position < mAbcList.size(); position++) {
                    if (abcChar.equalsIgnoreCase(mAbcList.get(position))) {
                        abcSearchItemIndex = position;
                        break;
                    }
                }

                if (getActivity() != null && isAdded()) {
                    if (abcSearchItemIndex <= mGenreList.size()
                            && abcSearchItemIndex != RadioConstants.INVALID_VALUE) {
                        LinearLayoutManager layoutManager = (LinearLayoutManager)
                                mRecyclerViewDabList.getLayoutManager();

                        if (layoutManager != null) {
                            layoutManager.scrollToPositionWithOffset(
                                    abcSearchItemIndex, RadioConstants.CONST_ZERO);
                            TraceLog.log(Log.INFO, TAG, "abcSearchItemIndex" + abcSearchItemIndex);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "layoutManager is null");
                            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "DabGenreManagerFragment onTextChange layoutManager");
                        }
                    }
                }
            }
        }, MediaConstants.CONST_TEN);
        mKeyboardDialog = null;
        TraceLog.exitLog();
    }

    /**
     * @brief handling hide keyboard event
     */
    @Override
    public void onHideKeyboard() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mIsKeyboardOpen_onHideKeyboard" + mIsKeyboardOpen);
        mIsKeyboardOpen = false;
        TraceLog.exitLog();
    }
}