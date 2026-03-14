/**
 * @file        SiriusxmCategoryFragment.java
 * @brief       Fragment class used to show sports category list of siriusXm
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmCategoryPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmCategoryPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LoadSubCategory;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @brief Implementation for SiriusxmCategoryFragment class.
 *        This class contains the sports category list of siriusXm.
 *        and also extends BrowseFragment class.
 */
@SuppressLint("ValidFragment")
public class SiriusxmCategoryFragment extends MediaBaseFragment implements
        ListPageScrollerFragment.ScrollFragmentInteractionListener,
        ISiriusxmCategoryView, ScrollBarFragment.ScrollFragmentInteractionListener, View.OnClickListener,
        View.OnTouchListener {

    /**
     * Variable to initialise fragment parameter.
     */
    private static final String CATEGORY_NAME = "param";

    /**
     * Variable to store the LoadSubcategory callBack
     */
    private LoadSubCategory mLoadSubCategoryCallback;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store object of FastScrollRecyclerView.
     */
    private FastScrollRecyclerView mCategoryRecycler;

    /**
     * Variable to store the string value of category name.
     */
    private String mSuperCategoryName;

    /**
     * List to store object of CategoryInfo.
     */
    private List<CategoryInfo> mCategoryInfoList = new ArrayList<>();
    /**
     * List to store status of live sports availability.
     */
    private boolean mIsLiveSportsAvailable = false;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * List to store object of CategoryInfo.
     */
    private List<CategoryInfo> mCategoryList = new ArrayList<>();

    /**
     * List to store object of ISiriusxmCategoryPresenter.
     */
    private ISiriusxmCategoryPresenter mSiriusxmCategoryPresenter;

    /**
     * Object of adapter class
     */
    private CategoryAdapter mCategoryAdapter;

    /**
     * Object of GridLayoutManager
     */
    private GridLayoutManager mCategoryLayoutManager;

    /**
     * Variable to store instance of SiriusxmCommonViewUpdate.
     */
    private SiriusxmCommonViewUpdate mSiriusxmCommonViewUpdate;

    /**
     * int value to store sports live count.
     */
    private  int mSportsLiveCount = 0;

    /**
     * Variable to store object of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mScrollFragment;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store scroll bar layout.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store global layout listener.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Variable to store category title.
     */
    private TextView mSuperCategoryTitle;


    /**
     * @brief Default constructor.
     */
    public SiriusxmCategoryFragment() {
        mSiriusxmCategoryPresenter = new SiriusxmCategoryPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mSiriusxmCategoryPresenter);
    }

    /**
     * @brief Constructor for passing the scroll call back listener
     * @param loadSubCategoryCallback : LoadSubCategory call back
     */
    @SuppressLint("ValidFragment")
    public SiriusxmCategoryFragment(LoadSubCategory loadSubCategoryCallback,
                                    String superCategoryName) {
        mLoadSubCategoryCallback = loadSubCategoryCallback;
        mSuperCategoryName = superCategoryName;
    }

    /**
     * Method to create new instance.
     * @param superCategoryName : Super category name.
     * @return SiriusxmCategoryFragment
     */
    public static SiriusxmCategoryFragment newInstance(String superCategoryName) {
        SiriusxmCategoryFragment fragment = new SiriusxmCategoryFragment();
        Bundle args = new Bundle();
        args.putString(CATEGORY_NAME, superCategoryName);
        fragment.setArguments(args);
        return fragment;
    }

    /**
     * @brief Fragment life cycle method onCreate.
     * @param savedInstanceState : object of Bundle.
     */
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.log(Log.INFO, TAG, "SiriusxmCategoryFragment : onCreate");
        String name = "";
        if (savedInstanceState != null) {
            name = savedInstanceState.getString(CATEGORY_NAME);
        }
        if (getArguments() != null) {
            mSuperCategoryName = getArguments().getString(CATEGORY_NAME);
        }
        if (TextUtils.isEmpty(mSuperCategoryName)) {
            mSuperCategoryName = name;
        }
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : View object.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        final View view = inflater.inflate(R.layout.fragment_siriusxm_sub_category_fragment, container, false);
        mContext = view.getContext();
        TraceLog.log(Log.INFO, TAG, "SiriusxmCategoryFragment : onCreateView");
        if (MediaUtils.isSeven(mContext)) {
            // Disable pager swipe.
            showHideMediaTab(false);
        }

        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mSuperCategoryTitle = view.findViewById(R.id.sub_category_title);
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        LinearLayout backArrowLayout = view.findViewById(R.id.linear_layout_back_press);
        backArrowLayout.setOnClickListener(this);
        mSuperCategoryTitle.setText(String.format("%s%s%s", MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_tabview_name_browse),
                MediaConstants.BROWSE_CATEGORY_SLASH, mSuperCategoryName));
        TraceLog.log(Log.INFO, TAG, "onCreate " + mSuperCategoryName);
        mSiriusxmCategoryPresenter = new SiriusxmCategoryPresenterImpl(this);
        mCategoryRecycler = view.findViewById(R.id.sub_category_recycler_view);
        mScrollLayout = view.findViewById(R.id.frame_layout_super_category_scroll_bar);
        mCategoryRecycler.setOnTouchListener(this);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mCategoryRecycler, false);
        mCategoryLayoutManager = new GridLayoutManager(getContext(), MediaConstants.CONST_TWO);
        mCategoryRecycler.setLayoutManager(mCategoryLayoutManager);
        return view;
    }

    /**
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (mCategoryRecycler != null) {
            if (mGlobalLayoutListener != null) {
                if (mSiriusxmCommonViewUpdate != null) {
                    mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mCategoryRecycler);
                    mSiriusxmCommonViewUpdate = null;
                }
            }
            if (mScrollListener != null) {
                mCategoryRecycler.removeOnScrollListener(mScrollListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mLoadSubCategoryCallback = null;
        mCategoryAdapter = null;
    }

    /**
     * @brief Android life cycle function.
     * @param outState : object of Bundle
     */
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(CATEGORY_NAME, mSuperCategoryName);
    }

    /**
     * @brief To notify the Category list data change.
     * @param categoryInfoList : List view of CategoryInfo.
     */
    @Override
    public void onNotifyCategoryInfoList(List<CategoryInfo> categoryInfoList) {
        TraceLog.entryLog();
        if (mCategoryInfoList != null) {
            mCategoryInfoList.addAll(categoryInfoList);
            mCategoryList.clear();
            mCategoryList.addAll(categoryInfoList);
            int categoryInfoListSize = mCategoryInfoList.size();
            TraceLog.log(Log.INFO, TAG, "onNotifyCategoryInfoList"
                    + "mCategoryInfoList size" + categoryInfoListSize
                    + "mCategoryList size" + mCategoryList.size());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_ON_NOTIFY_CATEGORY_LIST,
                    categoryInfoListSize);
            mSiriusxmCategoryPresenter.setCategoryList(mCategoryInfoList);
            if (mCategoryAdapter != null) {
                mCategoryAdapter.notifyDataSetChanged();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mCategoryAdapter is null");
            }
            SiriusxmUtils.checkAndHideScrollBar(mContext, categoryInfoListSize,
                    mScrollLayout, mCategoryRecycler);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call the updated list.
     */
    @Override
    public void callCategoryApi() {
        TraceLog.entryLog();
        mCategoryList = new ArrayList<>();
        mCategoryList = mSiriusxmCategoryPresenter.getFilteredCategoryList(mSuperCategoryName); // API call to service.
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call the updated list.
     */
    @Override
    public void updateList() {
        TraceLog.entryLog();
        if (mSuperCategoryName != null) {
            if (mSuperCategoryName.equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS)) {
                mSiriusxmCategoryPresenter.getLiveSportsChannelList(); // Call to service to get live sports count.
            }
            mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            mCategoryList = new ArrayList<>();
            mCategoryList = mSiriusxmCategoryPresenter
                    .getFilteredCategoryList(mSuperCategoryName); // API call to service.
            TraceLog.log(Log.INFO, TAG, "updateList:mCategoryList size" + mCategoryList.size());
            getCategoryData(String.valueOf(mSiriusxmCategoryPresenter.getLiveSportsChannelListSize()));
            setCategoryAdapter();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fetch all the data including live sports from service.
     */
    private void getAllData() {
        mCategoryList = new ArrayList<>();
        mCategoryList = mSiriusxmCategoryPresenter.getFilteredCategoryList(mSuperCategoryName); // API call to service.
        TraceLog.log(Log.INFO, TAG, "getAllData:mCategoryList size" + mCategoryList.size());
        if (mSuperCategoryName != null && mSuperCategoryName.equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS)) {
            mIsLiveSportsAvailable = mSiriusxmCategoryPresenter.isLiveSportsAvailable();
            if (!mIsLiveSportsAvailable) {
                mSiriusxmCategoryPresenter.getLiveSportsChannelList(); // Call to service to get live sports count.
            } else {
                setLiveSportsTile(mSiriusxmCategoryPresenter.getLiveSportsChannelListSize());
            }
        }
        getCategoryData(String.valueOf(mSiriusxmCategoryPresenter.getLiveSportsChannelListSize()));
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Browse Category Data.
     * @param listSize : Live sports list size.
     */
    private void getCategoryData(String listSize) {
        TraceLog.entryLog();
        mSiriusxmCategoryPresenter.setCategoryList(mCategoryList);
        int categoryListSize = mCategoryList.size();
        TraceLog.log(Log.INFO, TAG, "CategoryList from service" + categoryListSize);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_CATEGORY_LIST_FROM_SERVICE,
                categoryListSize);
        if (mSuperCategoryName.equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS)) {
            addLiveSportsToList(listSize); //To add live sports data to list.
        } else {
            addCategoryList();     //To add category data to list.
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to add categoryList to adapter.
     */
    private void addCategoryList() {
        TraceLog.entryLog();
        if (mCategoryInfoList != null) {
            mCategoryInfoList.clear();
            mCategoryInfoList.addAll(mCategoryList);
            int categoryListSize = mCategoryInfoList.size();
            TraceLog.log(Log.INFO, TAG, "addCategoryList size" + categoryListSize);
            mCategoryAdapter.notifyDataSetChanged();
            SiriusxmUtils.checkAndHideScrollBar(mContext, categoryListSize, mScrollLayout,
                    mCategoryRecycler);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add live sports to list.
     * @param listSize : Live sports list size.
     */
    private void addLiveSportsToList(String listSize) {
        TraceLog.entryLog();
        if (mCategoryInfoList != null) {
            mCategoryInfoList.clear();
            CategoryInfo categoryInfo = new CategoryInfo();
            if (Integer.parseInt(listSize) == SiriusXmConstants.CONST_ZERO) {
                categoryInfo.setName(getResources().getString(R.string.no_live_game));
            } else {
                categoryInfo.setName(String.format(Locale.ENGLISH,
                        getString(R.string.live_sport_game_count), Integer.parseInt(listSize)));
            }
            mCategoryInfoList.add(categoryInfo);
            mCategoryInfoList.addAll(mCategoryList);
            mSiriusxmCategoryPresenter.setCategoryList(mCategoryInfoList);
            mCategoryAdapter.notifyDataSetChanged();
            SiriusxmUtils.checkAndHideScrollBar(mContext, mCategoryInfoList.size(),
                    mScrollLayout, mCategoryRecycler);
            TraceLog.log(Log.INFO, TAG, "CategoryList after adding live sports" + mCategoryInfoList.size());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_CATEGORY_LIST_WITH_LIVE_SPORTS,
                    mCategoryInfoList.size());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onViewCreated.
     * @param view : Object of View.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.log(Log.INFO, TAG, "SiriusxmCategoryFragment : onViewCreated");
        setCategoryAdapter();  //To set the category fragment adapter
        getAllData();
        initializeScrollBar();
        mCategoryRecycler.smoothScrollToPosition(MediaConstants.CONST_ZERO);
    }

    /**
     * @brief Method to initialize scroll bar fragment
     */
    private void initializeScrollBar() {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_super_category_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mCategoryRecycler.setFastScrollEnabled(false);
            mCategoryRecycler.setVerticalScrollBarEnabled(false);


        } else {
            mScrollFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_super_category_scroll_bar,
                    mScrollFragment).commitAllowingStateLoss();
            mScrollFragment.addScrollFragmentInteractionListener(this);
        }

        // Vertical ScrollBar initialization.
        mScrollListener = new RecyclerView.OnScrollListener() {
            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             * @param recyclerView : Object of the recycler view.
             * @param displacementHorizontal : Horizontal displacement.
             * @param displacementVertical : Vertical displacement.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int displacementHorizontal,
                                   int displacementVertical) {
                super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                if ((MediaUtils.isEightPointFour(mContext)
                        || MediaUtils.isTenPointOneL(mContext))) {
                    if (mCategoryRecycler != null && mCategoryAdapter != null) {
                        mScrollDisplacement = mScroll.onScrollComplete(mCategoryRecycler);
                        mScroll.updateUpDownVisibility(mCategoryLayoutManager,
                                mCategoryAdapter.getItemCount());
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "mCategoryRecycler is null");
                    }
                    TraceLog.log(Log.INFO, TAG, "mScrollDisplacement:" + mScrollDisplacement);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_LOAD_SCROLL_DISPLACEMENT,
                            mScrollDisplacement);
                } else {
                    if (mCategoryRecycler != null && mCategoryAdapter != null) {
                        mScrollFragment.updateUpDownVisibility((LinearLayoutManager)
                                mCategoryRecycler
                                        .getLayoutManager(), mCategoryAdapter.getItemCount());
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "mCategoryRecycleris null");
                    }
                }
            }
        };
        mCategoryRecycler.addOnScrollListener(mScrollListener);

        mGlobalLayoutListener = () -> {
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                int initialPosition = mCategoryRecycler.computeVerticalScrollOffset();
                if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
                    mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                            mScrollDisplacement, mCategoryRecycler);
                } else {
                    mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, initialPosition, mCategoryRecycler);
                    mScrollDisplacement = initialPosition;
                }
            } else {
                mScrollFragment.initialize(mCategoryRecycler.getHeight());
            }
            // removing OnGlobalLayoutListener to avoid continues call to this
            if (mCategoryRecycler != null && mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mCategoryRecycler);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mCategoryRecycler);
        }
    }

    /**
     * @brief Method to pass the category info received from service to adapter.
     */
    private void setCategoryAdapter() {
        mCategoryAdapter = new CategoryAdapter(getContext(), mSiriusxmCategoryPresenter, this);
        mCategoryRecycler.setAdapter(mCategoryAdapter);
    }

    /**
     * @brief Method to scroll list.
     * @param position : Position of the view.
     */
    @Override
    public void onScrollDone(int position) {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            if (isAdded()) {
                if (mCategoryLayoutManager.findLastVisibleItemPosition()
                        - mCategoryLayoutManager.findFirstVisibleItemPosition()
                        == mCategoryRecycler.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                    mCategoryRecycler.smoothScrollToPosition(position);
                } else {
                    mCategoryRecycler.scrollToPosition(position);
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE,
                        "CategoryFragment not attached");
            }
        } else {
            mCategoryRecycler.stopScroll();
            mCategoryRecycler.scrollBy(MediaConstants.CONST_ZERO, position);
        }
    }

    /**
     * @brief This method is called when the list is obtained from the siriusXm service
     * @param channelInfoList : List of sports live channel info.
     */
    @Override
    public void onNotifyBrowseLiveSportsList(List<MetadataInfo> channelInfoList) {
        TraceLog.entryLog();
        mIsLiveSportsAvailable = mSiriusxmCategoryPresenter.isLiveSportsAvailable();
        if (mSuperCategoryName.equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS)) {
            setLiveSportsTile(channelInfoList.size());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to set the sports live tile.
     * @param size : Size of the live sports list.
     */
    private void setLiveSportsTile(int size) {
        TraceLog.entryLog();
        if (mCategoryInfoList != null) {
            mCategoryInfoList.clear();
            TraceLog.log(Log.INFO, TAG, "Live sports list from service" + size);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_LIVE_SPORTS_LIST_SIZE, size);
            CategoryInfo categoryInfo = new CategoryInfo();
            mSportsLiveCount = size;
            if (mCategoryAdapter != null) {
                if (mSportsLiveCount != 0) {
                    categoryInfo.setName(String.format(Locale.ENGLISH,
                            getString(R.string.live_sport_game_count), mSportsLiveCount));
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_FRAGMENT_ON_NOTIFY_BROWSE_LIVE_SPORTS_LIST,
                            mSportsLiveCount);
                    mCategoryInfoList.add(categoryInfo);
                    mCategoryInfoList.addAll(mCategoryList);
                    mSiriusxmCategoryPresenter.setCategoryList(mCategoryInfoList);
                    mCategoryAdapter.notifyDataSetChanged();
                } else {
                    categoryInfo.setName(getResources().getString(R.string.no_live_game));
                    mCategoryInfoList.add(categoryInfo);
                    mCategoryInfoList.addAll(mCategoryList);
                    mSiriusxmCategoryPresenter.setCategoryList(mCategoryInfoList);
                    mCategoryAdapter.notifyDataSetChanged();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mCategoryAdapteris null");
            }
            SiriusxmUtils.checkAndHideScrollBar(mContext, mCategoryInfoList.size(),
                    mScrollLayout, mCategoryRecycler);
        } else {
            mCategoryRecycler.setThumbColor(
                    MediaUtils.getColorResource(mContext,
                            hmi.common.resources.R.color.color_background_primary));
            mScrollLayout.setVisibility(View.INVISIBLE);
            TraceLog.log(Log.INFO, TAG, "Category list empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Onclick events is handled here.
     * @param v : Object of view.
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.linear_layout_back_press && getFragmentManager() != null) {
            if (MediaUtils.isSeven(mContext)) {
                // Enable pager swipe.
                showHideMediaTab(true);
            }
            mSiriusxmCategoryPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SUPER_CATEGORY_FRAGMENT);
            getFragmentManager().popBackStack();
        }
    }

    /**
     * @brief To show/hide the media tab with delay.
     */
    private void hideMediaTab() {
        if (getActivity() != null) {
            // Disable pager swipe.
            showHideMediaTab(false);
        } else {
            Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (getActivity() != null) {
                    // Disable pager swipe.
                    showHideMediaTab(false);
                }
            }, MediaConstants.DELAY_MEDIA_TAB);
        }
    }

    /**
     * @brief Method to hide/show media tab from MediaFragment.
     * @param status : Show or hide status.
     */
    private void showHideMediaTab(boolean status) {
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(status);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "showHideMediaTab : getActivity is null");
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob browse enter ");
        if (mIsFirstTimeScrolled && mSiriusxmCategoryPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.CATEGORY_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_BROWSEENTER_ENTRY);
            //Item selection
            if (mCategoryLayoutManager != null && mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                View itemView = mCategoryLayoutManager.findViewByPosition(mSelectedItemPosition);
                if (itemView != null) {
                    RelativeLayout rootView = itemView.findViewById(R.id.relative_layout_super_category_tile);
                    rootView.performClick();
                    rootView.setPressed(true);
                    if (mCategoryAdapter != null) {
                        mCategoryAdapter.updateHighlight();
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "mCategoryAdapter is null");
                    }
                    mSelectedItemPosition = MediaConstants.INVALID_POSITION;
                    new Handler().postDelayed(() -> rootView.setPressed(false), 100);
                }
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll right action in super category fragment");
        if (mSiriusxmCategoryPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.CATEGORY_FRAGMENT) {
            // Change the selected list item position up.
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_RIGHT_STEPSIZE,
                    "onTuneKnobScrolledRight" + stepSize);
            changeListItemPositionUp(stepSize);
        } else {
            // Event of scroll right.
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_RIGHT_STEPSIZE,
                    "Tune knob scroll right action not required:"
                    + mSiriusxmCategoryPresenter.getCurrentFragment());
        }

    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        if (!mCategoryInfoList.isEmpty() && mCategoryAdapter != null) {
            if (mSelectedItemPosition < mCategoryLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mCategoryLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mCategoryLayoutManager.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (stepSize > (mCategoryInfoList.size() - MediaConstants.DIGIT_ONE)) {
                    mSelectedItemPosition = mSelectedItemPosition % mCategoryInfoList.size();
                } else if (mSelectedItemPosition > (mCategoryInfoList.size() - MediaConstants.DIGIT_ONE)) {
                    int value = mSelectedItemPosition - (mCategoryInfoList.size() - MediaConstants.DIGIT_ONE);
                    mSelectedItemPosition = value - MediaConstants.DIGIT_ONE;
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "changeListItemPositionUp : Invalid tile position");
                }
            }
            //If first item is disabled, then point cursor to next item.
            if (mSportsLiveCount == MediaConstants.CONST_ZERO
                    && (mSuperCategoryName.equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS))
                    && mSelectedItemPosition == MediaConstants.CONST_ZERO) {
                mSelectedItemPosition++;
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mCategoryRecycler.post(this::updateScroll);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    "list item selection not updated");
        }
    }

    /**
     * @brief Method to highlight preset list item in super category grid fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mCategoryAdapter != null) {
            mCategoryAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mSiriusxmCategoryPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.CATEGORY_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_LEFT_STEPSIZE,
                    "onTuneKnobScrolledLeft:" + stepSize);
            changeListItemPositionDown(stepSize);
        } else {
            // Event of scroll left.
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_LEFT_STEPSIZE,
                    "Tune knob scroll left action not required:"
                    + mSiriusxmCategoryPresenter.getCurrentFragment());
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        int firstPosition = mCategoryLayoutManager.findFirstVisibleItemPosition();
        int lastPosition = mCategoryLayoutManager.findLastVisibleItemPosition();
        if (!mCategoryInfoList.isEmpty() && mCategoryAdapter != null) {
            if (mSelectedItemPosition < firstPosition
                    || mSelectedItemPosition > lastPosition) {
                mSelectedItemPosition = lastPosition;
            } else {
                int value = mSelectedItemPosition - stepSize;
                mSelectedItemPosition = value % mCategoryInfoList.size();
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = mCategoryInfoList.size() + mSelectedItemPosition;
                }
            }
            //If first item is disabled, then point cursor to next item.
            if (mSportsLiveCount == MediaConstants.CONST_ZERO
                    && (mSuperCategoryName.equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS))
                    && mSelectedItemPosition == MediaConstants.CONST_ZERO) {
                mSelectedItemPosition = lastPosition;
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    "changeListItemPositionDown :" + mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mCategoryRecycler.post(this::updateScroll);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    "changeListItemPositionDown :list item selection not updated");
        }
    }

    /**
     * @brief Method to update scroll
     */
    private void updateScroll() {
        if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            mCategoryRecycler.scrollToPosition(mSelectedItemPosition);
            updateSelectedListItem(mSelectedItemPosition);
        }
    }

    /**
     * @brief Method to notify siriusxm category fragment selected.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        if (getActivity() != null) {
            setCurrentFragment();
        } else {
            new Handler().postDelayed(this::setCurrentFragment,
                    MediaConstants.SXM_SET_CATE_FRAG_DELAY);
        }

        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        if (MediaUtils.isSeven(mContext)) {
            // Hide Media Tab during tab switching to browse screen.
            hideMediaTab();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current fragment for category fragment.
     */
    private void setCurrentFragment() {
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                if (((MediaFragment) fragment).getCurrentTabIndex() == MediaConstants.TabIndex.BROWSE) {
                    mSiriusxmCategoryPresenter.setCurrentFragment(MediaConstants.FragmentsTag.CATEGORY_FRAGMENT);
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                        "onPageSelected: MediaFragment not instance");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    "onPageSelected: getActivity null");
        }
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    public void onTouchEvent(int highlightPosition) {
        if (mCategoryLayoutManager != null && mCategoryAdapter != null) {
            mSiriusxmCategoryPresenter.setCurrentFragment(MediaConstants.FragmentsTag.CATEGORY_FRAGMENT);
            mCategoryAdapter.updateHighlight();
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    "onTouchEvent :Updating the adapter highlighter is failed");
        }
    }

    /**
     * @param view        : which is indicate the click recycler view.
     * @param motionEvent : it will tell the motion of touch.
     * @return boolean : status of receiving rest of the events.
     * @brief Touch event listener for recycler view.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (mSelectedItemPosition != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            onTouchEvent(mSelectedItemPosition);
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    @Override
    public void onNotifyLogoUpdateEvent() {
        if (mCategoryAdapter != null) {
            mCategoryAdapter.notifyDataSetChanged();
        }
    }


    /**
     * @brief Method to set super category name
     * @param loadSubCategoryCallback : Instance of LoadSubCategory class.
     * @param superCategoryName       : Super category name.
     */
    public void setSuperCategoryNameAndListener(LoadSubCategory loadSubCategoryCallback, String superCategoryName) {
        mLoadSubCategoryCallback = loadSubCategoryCallback;
        mSuperCategoryName = superCategoryName;
    }

    /**
     * @brief Method to set super category name
     * @param loadSubCategoryCallback : Instance of LoadSubCategory class.
     * @param superCategoryName       : Super category name.
     */
    public void setSuperCategoryName(LoadSubCategory loadSubCategoryCallback, String superCategoryName) {
        mLoadSubCategoryCallback = loadSubCategoryCallback;
        mSuperCategoryName = superCategoryName;
        if (mSuperCategoryTitle != null) {
            mSuperCategoryTitle.setText(String.format("%s%s%s", MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_tabview_name_browse),
                    MediaConstants.BROWSE_CATEGORY_SLASH,
                    mSuperCategoryName));
        }
        getAllData();
        mCategoryRecycler.smoothScrollToPosition(MediaConstants.CONST_ZERO);
    }

    /**
     * @brief Method to set super category name
     * @param superCategoryName       : Super category name.
     */
    public void setSuperCategoryName(String superCategoryName) {
        mSuperCategoryName = superCategoryName;
    }

    /**
     * @brief Adapter class for the recycler
     */
    public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter
            .CategoryViewHolder> {

        /**
         * Variable to store object of ISiriusxmBrowseSuperCategoryPresenter.
         */
        private ISiriusxmCategoryPresenter mISiriusCategoryPresenter;

        /**
         * Variable to store selected item position.
         */
        private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

        /**
         * Application context instance.
         */
        private final Context mContext;

        /**
         * Variable to store instance of SiriusxmCategoryFragment.
         */
        private SiriusxmCategoryFragment mSiriusxmCategoryFragment;

        /**
         * @brief Adapter to hold category.
         * @param mSiriusxmCategoryPresenter : Presenter of the class.
         */
        CategoryAdapter(Context context, ISiriusxmCategoryPresenter mSiriusxmCategoryPresenter,
                        SiriusxmCategoryFragment siriusxmCategoryFragment) {
            mContext = context;
            mISiriusCategoryPresenter = mSiriusxmCategoryPresenter;
            mSiriusxmCategoryFragment = siriusxmCategoryFragment;
        }

        /**
         * @brief ViewHolder for Category.
         * @param parent : Object of ViewGroup.
         * @param viewType : Object of viewType.
         * @return CategoryAdapter.CategoryViewHolder : Object of View.
         */
        @NonNull
        @Override
        public CategoryViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.fragment_sxm_sub_category, parent, false);
            return new CategoryViewHolder(itemView);
        }

        /**
         * @brief Called to display the data in the setting list item.
         * @param holder : Instance of the CategoryViewHolder for the corresponding list item.
         * @param position : Position of the current list item.
         */
        @Override
        public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
            mISiriusCategoryPresenter.onBindRepositoryRowViewAtPosition(holder,
                    position, mSuperCategoryName, mSportsLiveCount, mSelectedItemPosition);
        }

        /**
         * @brief Function which returns the total list item count.
         * @return int : Returns the total list count.
         */
        @Override
        public int getItemCount() {
            return mISiriusCategoryPresenter.getRowCount();
        }

        /**
         * @brief Method for updating the selected list item.
         * @param position : selected list position.
         */
        public void updateSelectedListItem(int position) {
            mSelectedItemPosition = position;
            boolean isTuneKnobEnabled = mSelectedItemPosition != MediaConstants.INVALID_POSITION;
            mISiriusCategoryPresenter.updateTuneKnobDetails(position, isTuneKnobEnabled);
            notifyDataSetChanged();
        }

        /**
         * @brief Method for updating the highlight of list item.
         */
        public void updateHighlight() {
            if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                mISiriusCategoryPresenter.updateTuneKnobDetails(mSelectedItemPosition, false);
                notifyItemChanged(mSelectedItemPosition);
                mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            }
        }

        /**
         * @brief Inner class for ViewHolder.
         *        It implements onCLickListener and also extends ViewHolder.
         */
        public class CategoryViewHolder extends CommonRecyclerViewHolder implements
                ICategoryRecyclerRowView {

            /**
             * TextView component for title.
             */
            TextView mTitle;

            /**
             * ImageView component for icon.
             */
            ImageView mIcon;

            /**
             * Variable of parent layout.
             */
            private RelativeLayout mRelativeLayout;

            /**
             * @brief Constructor of SourceListViewHolder.
             * @param view : View object.
             */
            CategoryViewHolder(View view) {
                super(view);
                mTitle = view.findViewById(R.id.text_sub_category_title);
                mIcon = view.findViewById(R.id.image_sub_category_icon);
                mRelativeLayout = view.findViewById(R.id.relative_layout_super_category_tile);
                view.setOnClickListener(v -> {
                    playTone();
                    if (getAdapterPosition() != MediaConstants.INVALID_POSITION) {
                        mSelectedItemPosition = getAdapterPosition();
                    }
                    if (mSelectedItemPosition != SiriusXmConstants.SIRIUSXM_INVALID_POSITION) {
                        mISiriusCategoryPresenter.onItemClick(mSelectedItemPosition,
                                mSuperCategoryName, mSportsLiveCount);
                    }
                });

                mRelativeLayout.setOnTouchListener((v, event) -> {
                    if (event.getAction() == MotionEvent.ACTION_DOWN) {
                        mSiriusxmCategoryFragment.onTouchEvent(mSelectedItemPosition);
                    }
                    return false;
                });
                setRootView(mRelativeLayout);
            }

            /**
             * @bried Method for setting the title name in Category list.
             * @param name : Name of the category item.
             * @param shortName : Short name of the category item.
             * @param position : Position of the list.
             */
            @Override
            public void setTitle(String name, String shortName, int position) {
                mTitle.setText(name);
            }

            /**
             * @bried Method for setting the icon in Category list.
             * @param uri : Uri of the category icon.
             */
            @Override
            public void setIcon(String uri) {
                if (uri != null) {
                    mIcon.setImageURI(null);
                    mIcon.setImageURI(Uri.parse(uri));
                }
            }

            /**
             * @bried Method for setting the visibility for icon.
             * @param visibility : Int value for visibility.
             */
            @Override
            public void setIconVisibility(int visibility) {
                mIcon.setVisibility(visibility);
            }

            /**
             * @bried Method for setting the live sports icon in Category list.
             */
            @Override
            public void setLiveSportsIcon() {
                mIcon.setImageDrawable(MediaUtils.getImageResource(
                        mContext, hmi.common.resources.R.drawable.ic_sports_live_80));
            }

            /**
             * @brief Method for setting the live sports tile to Inactive state.
             */
            @Override
            public void setLiveTileInactive() {
                mRelativeLayout.setBackground(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.app_grp_bt_1_bg_disabled));
                mIcon.setAlpha(MediaConstants.RELATED_ALPHA_BLUR);
                mTitle.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
            }

            /**
             * @brief Method for setting the live sports tile to Active state.
             */
            @Override
            public void setLiveTileActive() {
                mRelativeLayout.setBackground(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.app_grp_bt_1_bg));
                mIcon.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                mTitle.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            }

            /**
             * @brief Method for Showing live sports page.
             */
            @Override
            public void loadLiveSportsFragment() {
                if (mLoadSubCategoryCallback != null) {
                    mLoadSubCategoryCallback.onLoadSubCategory(SiriusXmConstants
                            .TEXT_LIVE_SPORTS, mSuperCategoryName);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "loadLiveSportsFragment : mLoadSubCategoryCallback is null");
                }
                playTone();
            }

            /**
             * @brief Method for Showing channel list page..
             * @param categoryName : Category name.
             * @param superCategoryName : Super category name.
             */
            @Override
            public void loadChannelFragment(String categoryName, String superCategoryName) {
                TraceLog.log(Log.INFO, TAG, "loadChannelFragment is called");
                if (mLoadSubCategoryCallback != null) {
                    mLoadSubCategoryCallback.onLoadSubCategory(categoryName, superCategoryName);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "loadChannelFragment : mLoadSubCategoryCallback is null");
                }
                playTone();
            }

            /**
             * @brief Method for invalid click..
             */
            @Override
            public void playErrorTone() {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
            }

            /**
             * @brief To play click tone.
             */
            public void playTone() {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            }
        }
    }
}