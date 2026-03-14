/**
 * @file       ShortcutSourceSelectionActionFragment.java
 * @brief      This class contains available shortcut sources and its selection and shortcut
 *             action
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */


package com.mitsubishielectric.ahu.app.media.presentation.view.media.shortcut;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.EXTRA_EDIT_MODE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.EXTRA_WIDGET_SIZE;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.MediaMenuBarSupportManager;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.shortcut.MediaShortcutProvider;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IShortcutSelectionPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ShortcutSelectionPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.decorator.GridItemDecoration;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief implementation for ShortcutSourceSelectionActionFragment class
 *        This class contains available shortcut sources selection and shortcut action
 */
public class ShortcutSourceSelectionActionFragment extends MeaaFragment implements IShortcutSourceSelect,
        View.OnClickListener, IMediaBaseView,
        IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * Variable to store the object of ISourceSelectionPresenter
     */
    private IShortcutSelectionPresenter mShortcutPresenter;
    /**
     * Variable to store the object of View
     */
    private View mView;
    /**
     * Variable to store relative layout for back button image
     */
    private RelativeLayout mBackArrowImgLayout;
    /**
     * TextView to display media shortcut title
     */
    private TextView mMediaShortcutTitleTv;
    /**
     * Variable to store ScrollBarFragment instance.
     */
    private ScrollBarFragment mScroll;
    /**
     * TextView to display media shortcut driver distraction message.
     */
    private TextView mMediaShortcutDdMsg;
    /**
     * RelativeLayout to show driver distraction message.
     */
    private RelativeLayout mShortcutDdMessageLyt;
    /**
     * RelativeLayout to show driver distraction message.
     */
    private LinearLayout mShortcutScrollView;
    /**
     * RecyclerView to display available media sources.
     */
    private FastScrollRecyclerView mShortcutSourceListRecyclerView;
    /**
     * Variable to store ShortcutSourceListAdapter.
     */
    private ShortcutSourceListAdapter mShortcutSourceAdapter;
    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;
    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;
    /**
     * String variable to store the object of current intent action.
     */
    private String mAction;
    /**
     * Variable to store the object of launched intent.
     */
    private Intent mIntent;
    /**
     * Variable to store context object.
     */
    private Context mContext;
    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement;
    /**
     * Variable to keep the object of OnScrollChangedListener
     */
    private View.OnScrollChangeListener mOnScrollChangedListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mOnScrollListener;
    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to store the Judgement Type.
     */
    private int mJudgementType;

    /**
     * Variable to store instance of GridLayoutManager.
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * Variable to store the emergency call status.
     */
    private int mEmergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Variable to store the current shortcut is added or not.
     */
    private boolean mIsAdded = false;

    /**
     * Variable to store HK registration status.
     */
    private boolean mIsHkRegistered;

    /**
     * Variable to store whether HK unsubscribed on screen OFF.
     */
    private boolean mIsUnSubscribedOnScreenOff;

    /**
     * Variable to store activity name
     */
    private String mTopActivity;

    /**
     * Reference to current position selected by Tune Knob Hard Control.
     */
    private int mTuneKnobPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * Variable to store next feature enable status.
     */
    private boolean mNextFeatureEnableStatus = MediaConstants.CONST_TRUE;

    /**
     * Variable to store previous feature enable status.
     */
    private boolean mPreviousFeatureEnableStatus = MediaConstants.CONST_FALSE;

    /**
     * @brief constructor of ShortcutSelectionActionFragment
     */
    public ShortcutSourceSelectionActionFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                ShortcutSelectionActionFragment.class.getSimpleName());
        mShortcutPresenter = new ShortcutSelectionPresenterImpl(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        manageHkSubscription();
        registerGlobalLayoutListener();
        mShortcutPresenter.registerExtInputKey();
        updateSelectedListItem(MediaConstants.CONST_TRUE);
        TraceLog.exitLog();
    }


    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        manageHkUnsubscription();
        mTuneKnobPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        mShortcutPresenter.unRegisterExtInputKey();
        TraceLog.exitLog();
    }



    /**
     * @brief Fragment life cycle method onAttach
     * @param context : object of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mFragmentLog.logOnAttach();
        TraceLog.entryLog();
        ThemeChange.getInstance().setRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onCrate
     * @param savedInstance : object of Bundle
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        mIntent = getActivity().getIntent();
        if (mIntent != null) {
            mAction = mIntent.getAction();
        }
    }

    /**
     * @brief Fragment lifecycleMethod onStart
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        mFragmentLog.logOnStart();
        super.onStart();
        mShortcutPresenter.start();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onCreateView
     * @param inflater  : layoutInflater
     * @param container : viewGroup
     * @return view     : view object
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mContext = getActivity().getApplicationContext();
        mView = LayoutInflater.from(getActivity())
                .inflate(R.layout.fragment_media_shortcut_selection, container, false);
        mBackArrowImgLayout = mView.findViewById(R.id.shortcut_selection_back_arrow_rl);
        mMediaShortcutTitleTv = mView.findViewById(R.id.tv_media_shortcut_title);
        mMediaShortcutDdMsg = mView.findViewById(R.id.tv_media_shortcut_dd_msg);
        mShortcutSourceListRecyclerView = mView.findViewById(R.id.recycler_view_shortcut_source_list);
        mShortcutDdMessageLyt = mView.findViewById(R.id.relative_layout_shortcut_dd_message);
        mShortcutScrollView = mView.findViewById(R.id.linear_layout_shortcut_scroll_view_container);
        mMediaShortcutTitleTv.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_select_shortcut_title));
        mMediaShortcutDdMsg.setText(MediaUtils.getStringResource(getActivity(),
                hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
        mBackArrowImgLayout.setOnClickListener(this);
        if (mShortcutPresenter != null) {
            mShortcutPresenter.setCurrentFragment(MediaConstants.FragmentsTag.WIDGET_SOURCE_FRAGMENT);
        }

        //Setting Caret icon none.
        MediaMenuBarSupportManager.getInstance(mContext).setCaretIconState(MenuBarSupport.CARET_NONE);

        mGridLayoutManager = new GridLayoutManager(getActivity(), MediaConstants.SOURCE_COLUMN_COUNT);
        mShortcutSourceListRecyclerView.setLayoutManager(mGridLayoutManager);
        int verticalDivider = mContext.getResources()
                .getDimensionPixelSize(R.dimen.shortcut_source_list_item_divider_right);
        int horizontalDivider = mContext.getResources()
                .getDimensionPixelSize(R.dimen.shortcut_source_list_item_divider_top);
        mShortcutSourceListRecyclerView.addItemDecoration(
                new GridItemDecoration(MediaConstants.SOURCE_COLUMN_COUNT,
                        verticalDivider, horizontalDivider, false));
        //Common control Scroll bar implementation
        mScroll = new ScrollBarFragment();
        FragmentManager fragmentManager = ((FragmentActivity) getActivity()).getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_shortcut_scroll_bar, mScroll);
        fragmentTransaction.commitAllowingStateLoss();
        mScroll.addScrollFragmentInteractionListener(this);
        mShortcutSourceListRecyclerView.setVerticalScrollBarEnabled(false);
        mShortcutSourceListRecyclerView.setPopupBgColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_selected));
        mShortcutSourceListRecyclerView.setPopupTextColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_base));
        mShortcutSourceListRecyclerView.setThumbColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_base));
        mShortcutSourceListRecyclerView.setThumbInactiveColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_base));
        mShortcutSourceListRecyclerView.setTrackColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_divider));

        BounceViewHelper.addRecyclerView(mShortcutSourceListRecyclerView);

        int[] mSourceOrder = mShortcutPresenter.getSourceOrder();
        List<ShortcutData> selectedSources = mShortcutPresenter.getShortcuts();
        mEmergencyCallStatus = mShortcutPresenter.getEmergencyCallStatus();
        mShortcutSourceAdapter = new ShortcutSourceListAdapter(getContext(), mSourceOrder,
                selectedSources, this, mShortcutPresenter);
        mShortcutSourceListRecyclerView.setAdapter(mShortcutSourceAdapter);
        showHideScrollbar(mShortcutSourceAdapter.getItemCount());
        BounceViewHelper.addRecyclerView(mShortcutSourceListRecyclerView);
        updateProjectionDevices();
        mShortcutSourceListRecyclerView.setFastScrollEnabled(false);
        mOnScrollListener = new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (isAdded() && mScroll != null && mScroll.isAdded()) {
                    super.onScrolled(recyclerView, dx, dy);
                    mDisplacement = mScroll.onScrollComplete(mShortcutSourceListRecyclerView);
                    mScroll.updateUpDownVisibility(mGridLayoutManager,
                            mShortcutSourceAdapter.getItemCount());
                }
            }
        };
        mShortcutSourceListRecyclerView.addOnScrollListener(mOnScrollListener);

        // Vertical ScrollBar initialization.
        mOnGlobalLayoutListener = () -> {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_ON_GLBL_LAYOUT_LSNR);
            int initialPosition = mShortcutSourceListRecyclerView.computeVerticalScrollOffset();
            if (mScroll != null && mScroll.isAdded()) {
                if (mDisplacement > 0) {
                    mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, mDisplacement,
                            mShortcutSourceListRecyclerView);
                } else {
                    mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, initialPosition,
                            mShortcutSourceListRecyclerView);
                    mDisplacement = initialPosition;
                }
            }
            unRegisterGlobalLayoutListener();
        };
        registerGlobalLayoutListener();
        mOnScrollChangedListener = (View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) -> {
            TraceLog.entryLog();
            if (isAdded() && mScroll != null && mScroll.isAdded()) {
                mScroll.updateUpDownVisibility(mGridLayoutManager,
                        mShortcutSourceAdapter.getItemCount());
            }
            TraceLog.exitLog();
        };
        mShortcutSourceListRecyclerView.setOnScrollChangeListener(mOnScrollChangedListener);

        mJudgementType = mShortcutPresenter.getJudgementType();
        //get judgement status from DDControl according to judgement type.
        int state = mShortcutPresenter.getJudgementState(mJudgementType);
        if (state == Constants.JudgmentState.RESTRICTED) {
            mShortcutPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                    .CONFIRMATION_TONE_2);
            if (getActivity() != null) {
                getActivity().setResult(Activity.RESULT_CANCELED);
                getActivity().finish();
            } else {
                TraceLog.log(Log.WARN, TAG, "Media Activity got null!");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_ON_CREATE_DD_NOT_RESTRICTED);
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        }
        showScrollButton();
        TraceLog.exitLog();
        return mView;
    }

    /**
     * @brief Method to select shortcut source
     * @param sourceType : sourceType
     */
    @Override
    public void onSelectShortcutSource(int sourceType, int projectionType) {
        TraceLog.entryLog();
        Intent activityIntent = getActivity().getIntent();
        if (activityIntent != null && activityIntent.getExtras() != null) {
            int newShortcutId = activityIntent.getExtras().getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
            if (newShortcutId != AppWidgetManager.INVALID_APPWIDGET_ID && !mIsAdded) {
                String shortcutId = String.valueOf(newShortcutId);
                AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(getContext());
                String widgetSize = MediaShortcutProvider.getInstance()
                        .getWidgetSize(getContext(), newShortcutId);
                MediaLiveModelImpl.getInstance()
                        .updateSourceConnection(sourceType,
                                getActivity(), shortcutId, widgetSize);
                boolean isEditMode = MediaShortcutProvider.getInstance()
                        .isInEditMode(newShortcutId, appWidgetManager);
                Intent resultValue = new Intent();
                resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, newShortcutId);
                resultValue.putExtra(MediaConstants.SHORTCUT_TYPE, String.valueOf(sourceType));
                resultValue.putExtra(EXTRA_EDIT_MODE, isEditMode);
                resultValue.putExtra(EXTRA_WIDGET_SIZE, widgetSize);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_SOURCE,
                        "onSelectShortcutSource: " + sourceType + "shortcutId: " + shortcutId
                                + "mIsAdded: " + mIsAdded);
                int activityResult = Activity.RESULT_CANCELED;
                if (mShortcutPresenter.getDdState(mShortcutPresenter.getJudgementType())
                        == Constants.JudgmentState.NOT_RESTRICTED) {
                    activityResult = Activity.RESULT_OK;
                }
                getActivity().setResult(activityResult, resultValue);
                getActivity().finish();
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_SOURCE,
                        "activityResult" + activityResult);
                if (activityResult == Activity.RESULT_OK) {
                    mShortcutPresenter.addShortcut(shortcutId, sourceType, widgetSize);
                }
                mIsAdded = true;
            }
        }
        TraceLog.log(Log.INFO, TAG, "sourceType-->" + sourceType + "mEmergencyCallStatus-->" + mEmergencyCallStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to indicate already selected source has been selected for the source.
     * @param sourceType : source type.
     */
    @Override
    public void onSelectAlreadyAddedSource(int sourceType) {
        TraceLog.entryLog();
        mShortcutPresenter.playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_SELECTED_DISABLED_SHORTCUT, sourceType);
        TraceLog.log(TAG, "sourceType" + sourceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    @Override
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "emergencyCallStatus-->" + emergencyCallStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SRC_SEL_FRAG_NFY_EMR_CALL_STATUS, emergencyCallStatus);
        mEmergencyCallStatus = emergencyCallStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide scroll up and down arrow button.
     */
    private void showScrollButton() {
        TraceLog.entryLog();
        Runnable runnable = () -> {
            GridLayoutManager gridLayoutManager
                    = (GridLayoutManager) mShortcutSourceListRecyclerView.getLayoutManager();
            if (isAdded() && mScroll != null
                    && mShortcutSourceAdapter != null
                    && gridLayoutManager != null) {
                TraceLog.log(TAG, "showScrollButton() first"
                        + gridLayoutManager.findFirstCompletelyVisibleItemPosition() + " last :"
                        + gridLayoutManager.findLastCompletelyVisibleItemPosition()
                        + " adapter " + mShortcutSourceAdapter.getItemCount());
                if (gridLayoutManager.findFirstCompletelyVisibleItemPosition() == MediaConstants.CONST_ZERO
                        && gridLayoutManager.findLastCompletelyVisibleItemPosition()
                        == mShortcutSourceAdapter.getItemCount() - MediaConstants.CONST_ONE) {
                    mScroll.changeScrollUpAndDownButtonsVisibility(false);
                } else {
                    mScroll.changeScrollUpAndDownButtonsVisibility(true);
                }
            }
        };
        new Handler().postDelayed(runnable, MediaConstants.DELAY_TO_SHOW_SCROLL_ARROW);
        TraceLog.exitLog();
    }

    /**
     * @brief Back and close button click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.shortcut_selection_back_arrow_rl) {
            manageBackBtnPress();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        if (mShortcutSourceListRecyclerView != null) {
            if (mOnScrollListener != null) {
                mShortcutSourceListRecyclerView.removeOnScrollListener(mOnScrollListener);
            }
        }
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycleMethod onDestroy
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        super.onDestroy();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycleMethod onStop
     */
    @Override
    public void onStop() {
        TraceLog.entryLog();
        mFragmentLog.logOnStop();
        if (mTopActivity != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_ON_STOP_TOP_ACT, mTopActivity);
            if (!mTopActivity.equalsIgnoreCase(Constants.NORMAL_RVC_ACTIVITY_NAME)
                    && !mTopActivity.equalsIgnoreCase(Constants.LAUNCHER_ACTIVITY_NAME)) {
                MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
            }
        }
        mShortcutPresenter.stop();
        super.onStop();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycleMethod onDetach
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        mFragmentLog.logOnDetach();
        ThemeChange.getInstance().removeRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update top application change event.
     * @param topActivity : top Activity
     */
    @Override
    public void notifyTopActivityChange(String topActivity) {
        TraceLog.entryLog();
        if (topActivity != null) {
            mTopActivity = topActivity;
            if (!(topActivity.equalsIgnoreCase(Constants.NORMAL_RVC_ACTIVITY_NAME))
                    && !(topActivity.equalsIgnoreCase(Constants.MEDIA_ACTIVITY_NAME))) {
                getActivity().finish();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Driver Distraction restriction state changed
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     */
    @Override
    public void onNotifyDdStateChanged(int judgementType, int restrictionState) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "judgementType = [" + judgementType + "], restrictionState = [" + restrictionState + "]");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_DD_CHANGE,
                new Integer[] {judgementType, restrictionState});
        if (judgementType == mJudgementType) {
            if (restrictionState == Constants.JudgmentState.RESTRICTED) {
                mShortcutPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                        .CONFIRMATION_TONE_2);
                showDdPopup(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
                if (getActivity() != null) {
                    getActivity().setResult(Activity.RESULT_CANCELED);
                    getActivity().finish();
                } else {
                    TraceLog.log(Log.WARN, TAG, "Media Activity got null!");
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_ON_NOTIFY_DD_NOT_RESTRICTED);
                MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Judgement type not matching");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the resources and adapter of R1Views.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded() && mShortcutSourceAdapter != null) {
            mShortcutSourceAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify device connection.
     * @param deviceConnectInfo : Device projection
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        if (deviceConnectInfo != null) {
            int projectionType = mShortcutPresenter.getProjectionType(deviceConnectInfo.getSourceType());
            resetSourceItemForProjection(deviceConnectInfo.getSourceType(),
                    projectionType, deviceConnectInfo.getConnectionStatus());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the projection active icon for usb and bt
     */
    private void updateProjectionDevices() {
        TraceLog.entryLog();
        if (mShortcutPresenter.getProjectionType(Constants.SourceType.USB1)
                != Constants.ProjectionType.NONE) {
            resetSourceItemForProjection(Constants.SourceType.USB1,
                    mShortcutPresenter.getProjectionType(Constants.SourceType.USB1),
                    mShortcutPresenter.getConnectionStatus(Constants.SourceType.USB1));
        }
        if (mShortcutPresenter.getProjectionType(Constants.SourceType.USB2)
                != Constants.ProjectionType.NONE) {
            resetSourceItemForProjection(Constants.SourceType.USB2,
                    mShortcutPresenter.getProjectionType(Constants.SourceType.USB2),
                    mShortcutPresenter.getConnectionStatus(Constants.SourceType.USB2));
        }

        resetSourceItemForProjection(Constants.SourceType.CP_PROJECTION,
                mShortcutPresenter.getProjectionType(Constants.SourceType.CP_PROJECTION),
                mShortcutPresenter.getConnectionStatus(Constants.SourceType.CP_PROJECTION));
        resetSourceItemForProjection(Constants.SourceType.AA_PROJECTION,
                mShortcutPresenter.getProjectionType(Constants.SourceType.AA_PROJECTION),
                mShortcutPresenter.getConnectionStatus(Constants.SourceType.AA_PROJECTION));
        resetSourceItemForProjection(Constants.SourceType.CL_PROJECTION,
                mShortcutPresenter.getProjectionType(Constants.SourceType.CL_PROJECTION),
                mShortcutPresenter.getConnectionStatus(Constants.SourceType.CL_PROJECTION));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset data for projection device.
     * @param source         : source.
     * @param projectionType : projection type.
     * @param connectionStatus : connection status.
     */
    private void resetSourceItemForProjection(int source, int projectionType, int connectionStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "Projection type: " + projectionType);
            mShortcutSourceAdapter.updateProjection(source, projectionType, connectionStatus);
            showHideScrollbar(mShortcutSourceAdapter.getItemCount());
        } else {
            TraceLog.log(Log.INFO, TAG, "Component not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function scrolls RecycleView when scrollbar thumb is dragged
     * @param position : Position offset for vertical scroll.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onScrollDone " + position);
        if (isAdded()) {
            if (mGridLayoutManager.findLastVisibleItemPosition()
                    - mGridLayoutManager.findFirstVisibleItemPosition()
                    == mShortcutSourceListRecyclerView.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                mShortcutSourceListRecyclerView.smoothScrollToPosition(position);
            } else {
                mShortcutSourceListRecyclerView.scrollToPosition(position);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_SCROLL_DONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide the scroll bar.
     * @param count : item count of the adapter.
     */
    private void showHideScrollbar(int count) {
        if (mShortcutScrollView != null) {
            if (count > MediaConstants.INDEX_NINE) {
                mShortcutScrollView.setVisibility(View.VISIBLE);
            } else {
                mShortcutScrollView.setVisibility(View.GONE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "ScrollView not initialized");
        }
    }

    /**
     * @brief Method show popup when user tries to interact with driver distraction locked items.
     * @param message : message for popup.
     */
    private void showDdPopup(String message) {
        TraceLog.entryLog();
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.ONE_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_2);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupMessage(message);
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.NO_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_ok)});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds
                        .MEDIA_HMI_SHORTCUT_SEL_FRAG_SHOW_DD_ON_POPUP_TIME_OUT_ID, popupId);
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
                mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_SHORTCUT_SEL_FRAG_SHOW_DD_ON_BTN_SELECTED_POPUP_ID_BTN_ID,
                        new Integer[]{popupId, buttonId});
                if (popupId == MediaConstants.MediaPopupId.DRIVER_DISTRACTION) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.SINGLE_BUTTON) {
                        TraceLog.log(Log.INFO, TAG, "OK button pressed");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_SHORTCUT_SEL_FRAG_SHOW_DD_POPUP_OK_BUTTON_PRESSED);
                    }
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
                }
                TraceLog.exitLog();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "registerGlobalLayoutListener"  + mIsGlobalListenerRegistered);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_RGR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mOnGlobalLayoutListener != null && mShortcutSourceListRecyclerView != null
                && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mShortcutSourceListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SrtCutSrc:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globallayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "unregisterGlobalLayoutListener");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_UN_RGR_GBL_LAYOUT_LSNR);
        if (mOnGlobalLayoutListener != null && mShortcutSourceListRecyclerView != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_UN_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_UN_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mShortcutSourceListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SrtCutSrc:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to handle back button action.
     */
    private void manageBackBtnPress() {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HIM_SHORTCUT_SAL_FRAG_SELECTED_CANCEL_ADD_SHORTCUT);
        getActivity().setResult(Activity.RESULT_OK);
        getActivity().finish();
        TraceLog.log(Log.INFO, TAG, "ShortcutSourceSelectionActionFragment topActivity "
                + mShortcutPresenter.getTopActivity());
        if (mShortcutPresenter.getTopActivity() == Constants.ScreenName.HOME) {
            MediaMenuBarSupportManager.getInstance(mContext)
                    .setCaretIconState(MenuBarSupport.CARET_NONE);
        }
    }

    /**
     * @brief  Method to notify back button press.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Received back btn callback at ShortcutSourceSelectionActionFragment");
        manageBackBtnPress();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify screen off status.
     * @param isScreenOn : isScreenOn
     */
    @Override
    public void notifyScreenOffStatus(boolean isScreenOn) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "screen off" + isScreenOn);

        if (isScreenOn) {
            // Enters here when screen is turned ON
            if (mIsUnSubscribedOnScreenOff) {
                manageHkSubscription();
                mIsUnSubscribedOnScreenOff = Boolean.FALSE;
            } else {
                TraceLog.log(Log.INFO, TAG, "Not unSubscribed on screen off");
            }
        } else {
            if (mIsHkRegistered) {
                manageHkUnsubscription();
                mIsUnSubscribedOnScreenOff = Boolean.TRUE;
            } else {
                TraceLog.log(Log.INFO, TAG, "mIsHKRegistered is  " + mIsHkRegistered);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to subscribe HK back button.
     */
    private void manageHkSubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBackArrowImgLayout != null
                    && mBackArrowImgLayout.getVisibility() == View.VISIBLE) {
                mShortcutPresenter.subscribeHkBackBtn();
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called from ShortcutSourceSelectionActionFragment");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Unsubscribe HK back button.
     */
    private void manageHkUnsubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBackArrowImgLayout != null
                    && mBackArrowImgLayout.getVisibility() == View.VISIBLE) {
                mShortcutPresenter.unsubscribeHkBackBtn();
                mIsHkRegistered = Boolean.FALSE;
                TraceLog.log(Log.INFO, TAG, "UnsubscribeHKBackBtn called from ShortcutSourceSelectionActionFragment");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the Selected Item using Hard Control.
     * @param scrollToPosition : boolean to check adapter scroll.
     */
    private void updateSelectedListItem(boolean scrollToPosition) {
        TraceLog.entryLog();
        if (scrollToPosition) {
            mShortcutSourceListRecyclerView.scrollToPosition(mTuneKnobPosition);
        }
        mShortcutSourceAdapter.updateSelectedListItem(mTuneKnobPosition,
                scrollToPosition);
        TraceLog.exitLog();
    }


    /**
     * @return boolean : Returns feature enable status.
     * @brief Method for check and find next enabled feature.
     */
    public boolean checkNextFeatureEnable() {
        List<Integer> sourceList = mShortcutSourceAdapter.getSourceList();
        mNextFeatureEnableStatus = MediaConstants.CONST_FALSE;
        if (mShortcutSourceAdapter.getIsShortcutAlreadyAdded(mTuneKnobPosition)
                && sourceList != null) {
            if (sourceList.size() - MediaConstants
                    .CONST_ONE > mTuneKnobPosition) {
                mTuneKnobPosition++;
                checkNextFeatureEnable();
            }
        } else {
            mNextFeatureEnableStatus = MediaConstants.CONST_TRUE;
        }
        return mNextFeatureEnableStatus;
    }

    /**
     * @return boolean : Returns feature enable status.
     * @brief Method for check and find previous enabled feature.
     */
    public boolean checkPreviousFeatureEnable() {
        mPreviousFeatureEnableStatus = MediaConstants.CONST_FALSE;
        if (mShortcutSourceAdapter.getIsShortcutAlreadyAdded(mTuneKnobPosition)) {
            if (mTuneKnobPosition > MediaConstants.DEFAULT_INT_VALUE) {
                mTuneKnobPosition--;
                checkPreviousFeatureEnable();
            }
        } else {
            mPreviousFeatureEnableStatus = MediaConstants.CONST_TRUE;
        }
        return mPreviousFeatureEnableStatus;
    }


    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        List<Integer> sourceList = mShortcutSourceAdapter.getSourceList();
        if (sourceList != null) {
            if (sourceList.size() != MediaConstants.DEFAULT_INT_VALUE
                    && sourceList.size() - MediaConstants.CONST_ONE > mTuneKnobPosition) {
                int tempPreviousPos = mTuneKnobPosition;
                mTuneKnobPosition++;
                if (checkNextFeatureEnable()) {
                    updateSelectedListItem(MediaConstants.CONST_TRUE);
                } else {
                    mTuneKnobPosition = tempPreviousPos;
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "ShortcutSourceSelectionActionFragment Tune Knob right"
                        + "invalid source selection shortcut list item");
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        mShortcutSourceAdapter.handleTuneKnobEnterPressed();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrolledLeft(int stepSize) {
        List<Integer> sourceList = mShortcutSourceAdapter.getSourceList();
        if (sourceList != null) {
            if (sourceList.size() != MediaConstants.DEFAULT_INT_VALUE
                    && mTuneKnobPosition > MediaConstants.DEFAULT_INT_VALUE) {
                int tempPreviousPos = mTuneKnobPosition;
                mTuneKnobPosition--;
                if (checkPreviousFeatureEnable()) {
                    updateSelectedListItem(MediaConstants.CONST_TRUE);
                } else {
                    mTuneKnobPosition = tempPreviousPos;
                }
            } else if (sourceList.size() != MediaConstants.DEFAULT_INT_VALUE
                    && mTuneKnobPosition == MediaConstants.INVALID_POSITION) {
                int tempPreviousPos = mTuneKnobPosition;
                mTuneKnobPosition = MediaConstants.DEFAULT_INT_VALUE;
                if (checkNextFeatureEnable()) {
                    updateSelectedListItem(MediaConstants.CONST_TRUE);
                } else {
                    mTuneKnobPosition = tempPreviousPos;
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "ShortcutSourceSelectionActionFragment Tune Knob left "
                        + "invalid control shortcut list item");
            }
        }
    }

}
