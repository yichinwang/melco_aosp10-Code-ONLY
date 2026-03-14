/**
 * @file       ShortcutSelectionActionFragment.java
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
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief implementation for ShortcutSelectionActionFragment class
 *        This class contains available shortcut sources selection and shortcut action
 */
public class ShortcutSelectionActionFragment extends MeaaFragment implements  IShortcutSourceSelect,
        View.OnClickListener, IMediaBaseView,
        IRootUpdater, ListPageScrollerFragment.ScrollFragmentInteractionListener {

    /**
    * Variable to store the object of ISourceSelectionPresenter
    */
    private IShortcutSelectionPresenter mShortcutPresenter;
    /**
    * Variable to store relative layout for back button image
    */
    private RelativeLayout mBackArrowImgLayout;
    /**
    * Variable to store relative layout for close button image
    */
    private RelativeLayout mCloseImageLayout;
    /**
    * TextView to display media shortcut title
    */
    private TextView mMediaShortcutTitleTv;
    /**
     * RelativeLayout to update shortcut item background.
     */
    private RelativeLayout mShortcutSelectionFragmentRoot;
    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;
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
     * Variable to store context object.
     */
    private Context mContext;

    /**
     * Constraint layout to hold scrollbar.
     */
    private ConstraintLayout mScrollbarLayout;

    /**
     * Variable to keep the object of OnScrollChangedListener
     */
    private ViewTreeObserver.OnScrollChangedListener mOnScrollChangedListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mOnScrollListener;

    /**
     * Variable to store the Judgement Type.
     */
    private int mJudgementType;

    /**
     * Variable to store the emergency call status.
     */
    private int mEmergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;

    /**
     * Variable to store the current short cut is added or not.
     */
    private boolean mIsAdded = false;

    /**
     * Variable to store activity name
     */
    private String mTopActivity;

    /**
     * @brief constructor of ShortcutSelectionActionFragment
     */
    public ShortcutSelectionActionFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                ShortcutSelectionActionFragment.class.getSimpleName());
        mShortcutPresenter = new ShortcutSelectionPresenterImpl(this);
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
        mFragmentLog.logOnCreate();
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
        View view = LayoutInflater.from(getActivity())
                .inflate(R.layout.fragment_media_shortcut_selection, container, false);
        mShortcutSelectionFragmentRoot = view.findViewById(R.id.relative_layout_media_shortcut_selection);
        mBackArrowImgLayout = view.findViewById(R.id.shortcut_selection_back_arrow_rl);
        mCloseImageLayout = view.findViewById(R.id.shortcut_selection_close_img_rl);
        mMediaShortcutTitleTv = view.findViewById(R.id.tv_media_shortcut_title);
        mShortcutSourceListRecyclerView = view.findViewById(R.id.recycler_view_shortcut_source_list);
        mScrollbarLayout = view.findViewById(R.id.constraint_layout_scroll_bar);
        mContext = getActivity().getApplicationContext();
        mMediaShortcutTitleTv.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_select_shortcut_title));
        mBackArrowImgLayout.setOnClickListener(this);
        mCloseImageLayout.setOnClickListener(this);
        GridLayoutManager gridLayoutManager
                = new GridLayoutManager(getActivity(), MediaConstants.SOURCE_COLUMN_COUNT);
        mShortcutSourceListRecyclerView.setLayoutManager(gridLayoutManager);
        int verticalDivider = mContext.getResources()
                .getDimensionPixelSize(R.dimen.shortcut_source_list_item_divider_right);
        int horizontalDivider = mContext.getResources()
                .getDimensionPixelSize(R.dimen.shortcut_source_list_item_divider_top);
        mShortcutSourceListRecyclerView.addItemDecoration(
                new GridItemDecoration(MediaConstants.SOURCE_COLUMN_COUNT,
                        verticalDivider, horizontalDivider, false));
        //Common control Scroll bar implementation
        mListPageScrollerFragment = new ListPageScrollerFragment();
        FragmentManager fragmentManager = ((FragmentActivity) getActivity()).getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_shortcut_scroll_bar, mListPageScrollerFragment);
        fragmentTransaction.commitAllowingStateLoss();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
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

        mOnScrollChangedListener = new ViewTreeObserver.OnScrollChangedListener() {

            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             */
            @Override
            public void onScrollChanged() {
                TraceLog.entryLog();
                if (isAdded() && mListPageScrollerFragment != null
                        && mListPageScrollerFragment.isAdded()) {
                    mListPageScrollerFragment.initialize(mShortcutSourceListRecyclerView.getHeight());
                }
                TraceLog.exitLog();
            }
        };
        mShortcutSourceListRecyclerView.getViewTreeObserver()
                .addOnScrollChangedListener(mOnScrollChangedListener);
        int[] mSourceOrder = mShortcutPresenter.getSourceOrder();
        List<ShortcutData> selectedSources = mShortcutPresenter.getShortcuts();
        mEmergencyCallStatus = mShortcutPresenter.getEmergencyCallStatus();
        mShortcutSourceAdapter = new ShortcutSourceListAdapter(getContext(), mSourceOrder,
                selectedSources, this, mShortcutPresenter);
        mShortcutSourceListRecyclerView.setAdapter(mShortcutSourceAdapter);
        BounceViewHelper.addRecyclerView(mShortcutSourceListRecyclerView);
        updateProjectionDevices();

        resizeSourceList(mShortcutSourceAdapter.getItemCount());
        mOnScrollListener = new RecyclerView.OnScrollListener() {
            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             * @param recyclerView           : Object of the recycler view.
             * @param displacementHorizontal : Horizontal displacement.
             * @param displacementVertical   : Vertical displacement.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int displacementHorizontal,
                                   int displacementVertical) {
                super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                if (isAdded() && mListPageScrollerFragment != null
                        && mListPageScrollerFragment.isAdded()) {
                    mListPageScrollerFragment.updateUpDownVisibility(gridLayoutManager,
                            mShortcutSourceAdapter.getItemCount());
                }
            }
        };
        mShortcutSourceListRecyclerView.addOnScrollListener(mOnScrollListener);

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
        return view;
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
                        .getWidgetSize(mContext, newShortcutId);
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
                        "activityResult: " + activityResult);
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
     * @brief Method to get source name for shortcut.
     * @param sourceType : source type.
     * @param context  : context.
     * @param deviceType  : device type.
     * @return String : source name.
     */
    public static String getShortcutName(int sourceType, Context context, int deviceType) {
        TraceLog.entryLog();
        String sourceName = MediaConstants.EMPTY_STRING;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                if (MediaUtils.getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                    if (sourceType == Constants.SourceType.USB1) {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            sourceName = MediaUtils.getStringResource(context,
                                    hmi.common.resources.R.string.media_ipod_textview_metadata_source_name);
                        } else {
                            sourceName = MediaUtils.getStringResource(context,
                                    hmi.common.resources.R.string.media_usb_textview_metadata_source_name);
                        }
                    }
                } else {
                    if (sourceType == Constants.SourceType.USB1) {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            sourceName = MediaUtils.getStringResource(context,
                                    hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_one);
                        } else {
                            sourceName = MediaUtils.getStringResource(context,
                                    hmi.common.resources.R.string.media_usb_textview_src_one);
                        }
                    } else if (sourceType == Constants.SourceType.USB2) {
                        if (deviceType == Constants.DeviceType.IPOD) {
                            sourceName = MediaUtils.getStringResource(context,
                                    hmi.common.resources.R.string.media_ipod_textview_metadata_source_name_two);
                        } else {
                            sourceName = MediaUtils.getStringResource(context,
                                    hmi.common.resources.R.string.media_usb_textview_src_two);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Invalid source");
                    }
                }
                break;
            case Constants.SourceType.CP_PROJECTION:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.media_projection_button_carplay);
                break;
            case Constants.SourceType.AA_PROJECTION:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.media_projection_button_androidauto);
                break;
            case Constants.SourceType.CL_PROJECTION:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.media_projection_button_carlife);
                break;
            case Constants.SourceType.ALEXA:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.app_drawer_content_alexa_short_name);
                break;
            default:
                sourceName = getSourceName(sourceType, context);
                break;
        }
        TraceLog.exitLog();
        return sourceName;
    }

    /**
     * @brief Method to get source name.
     * @param sourceType : source type.
     * @param context  : context.
     * @return String : source name.
     */
    public static String getSourceName(int sourceType, Context context) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "sourceType = [" + sourceType + "]");
        String sourceName = MediaConstants.EMPTY_STRING;
        switch (sourceType) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                if (MediaUtils.getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                    sourceName = MediaUtils.getStringResource(context,
                            hmi.common.resources.R.string.media_usb_textview_metadata_source_name);
                } else {
                    if (sourceType == Constants.SourceType.USB1) {
                        sourceName = MediaUtils.getStringResource(context,
                                hmi.common.resources.R.string.media_usb_textview_src_one);
                    } else {
                        sourceName = MediaUtils.getStringResource(context,
                                hmi.common.resources.R.string.media_usb_textview_src_two);
                    }
                }
                break;
            case Constants.SourceType.BTA:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.media_bt_textview_src_one);
                break;
            case Constants.SourceType.AUX:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.app_drawer_content_auxilary_cable_short_name);
                break;
            case Constants.SourceType.RADIO_AM:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.radio_amfm_textview_src_am_short_name);
                break;
            case Constants.SourceType.RADIO_FM:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.radio_amfm_textview_src_fm_short_name);
                break;
            case Constants.SourceType.SIRIUS_XM:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.media_src_siriusxm_textview);
                break;
            case Constants.SourceType.DAB:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.radio_dab_textview_src_short_name);
                break;
            case Constants.SourceType.CP_PROJECTION:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.media_projection_button_carplay);
                break;
            case Constants.SourceType.AA_PROJECTION:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.media_projection_button_androidauto);
                break;
            case Constants.SourceType.CL_PROJECTION:
                sourceName = MediaUtils.getStringResource(context,
                        hmi.common.resources.R.string.media_projection_button_carlife);
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "source not handled");
                break;
        }
        TraceLog.log(Log.INFO, TAG, "sourceName : " + sourceName);
        TraceLog.exitLog();
        return sourceName;
    }

    /**
     * @brief Method to show/hide scroll up and down arrow button.
     */
    private void showScrollButton() {
        TraceLog.entryLog();
        Runnable runnable = () -> {
            GridLayoutManager mGridLayoutManager
                    = (GridLayoutManager) mShortcutSourceListRecyclerView.getLayoutManager();
            if (isAdded() && mListPageScrollerFragment != null
                    && mShortcutSourceAdapter != null && mGridLayoutManager != null) {
                TraceLog.log(Log.INFO, TAG, "Shortcut showScrollButton() first: "
                        + mGridLayoutManager.findFirstCompletelyVisibleItemPosition() + "\nlast: "
                        + mGridLayoutManager.findLastCompletelyVisibleItemPosition()
                        + "\nadapter count: " + mShortcutSourceAdapter.getItemCount());
                if (mGridLayoutManager.findFirstCompletelyVisibleItemPosition() == MediaConstants.CONST_ZERO
                        && mGridLayoutManager.findLastCompletelyVisibleItemPosition()
                        == mShortcutSourceAdapter.getItemCount() - MediaConstants.CONST_ONE) {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
                } else  {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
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
            mLogUtility.info(MediaHmiLogIds.MEDIA_HIM_SHORTCUT_SAL_FRAG_SELECTED_CANCEL_ADD_SHORTCUT);
            getActivity().setResult(Activity.RESULT_OK);
            getActivity().finish();
        } else if (viewId == R.id.shortcut_selection_close_img_rl) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HIM_SHORTCUT_SAL_FRAG_SELECTED_CANCEL_ADD_SHORTCUT);
            getActivity().setResult(Activity.RESULT_CANCELED);
            getActivity().finish();
        } else {
            TraceLog.log(Log.INFO, TAG, "No Action Performed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        if (mShortcutSourceListRecyclerView != null) {
            if (mOnScrollChangedListener != null) {
                mShortcutSourceListRecyclerView.getViewTreeObserver()
                        .removeOnScrollChangedListener(mOnScrollChangedListener);
            }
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
                    TraceLog.log(Log.WARN, TAG, "onNotifyDdStateChanged activity null");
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
     * @brief  Method to update the resources and adapter of R1Views.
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
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    @Override
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "emergencyCallStatus-->" + emergencyCallStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SHORTCUT_SEL_FRAG_NFY_EMR_CALL_STATUS, emergencyCallStatus);
        mEmergencyCallStatus = emergencyCallStatus;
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
     * @param source : source.
     * @param projectionType : projection type.
     * @param connectionStatus : connection status.
     */
    private void resetSourceItemForProjection(int source, int projectionType, int connectionStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "Projection type: " + projectionType);
            mShortcutSourceAdapter.updateProjection(source, projectionType, connectionStatus);
        } else {
            TraceLog.log(Log.INFO, TAG, "Component not added");
            resizeSourceList(mShortcutSourceAdapter.getItemCount());
        }
        TraceLog.exitLog();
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
     * @brief This function scrolls RecycleView when scrollbar thumb is dragged
     * @param position : Position offset for vertical scroll.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        mShortcutSourceListRecyclerView.stopScroll();
        mShortcutSourceListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to resize source list view according to the scroll bar.
     * @param count : item count of the adapter.
     */
    private void resizeSourceList(int count) {
        TraceLog.entryLog();
        if (mScrollbarLayout != null) {
            if (count > MediaConstants.INDEX_SIX) {
                mScrollbarLayout.setVisibility(View.VISIBLE);
            } else {
                mScrollbarLayout.setVisibility(View.GONE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "ScrollView not initialized");
        }
        TraceLog.exitLog();
    }
}
