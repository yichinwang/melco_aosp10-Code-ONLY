/**
 * @file ComfortShortcutFragment.java
 * @brief ComfortShortcutFragment class manage to show the comfort shortcut view.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Merlin Thomas.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut;

import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.DEFAULT_SHORTCUT_COLUMNS;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.DEFAULT_SHORTCUT_COLUMNS_TEN_POINT_INCH;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.INVALID_DATA_VALUE;
import static com.mitsubishielectric.ahu.app.climate.common.constant.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.mitsubishielectric.ahu.app.climate.ComfortShortCutProvider;
import com.mitsubishielectric.ahu.app.climate.R;
import com.mitsubishielectric.ahu.app.climate.ShortcutCacheManager;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.app.climate.presentation.presenter.shortcut.ComfortShortcutPresenter;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


/**
 * @brief Class to handle the Comfort shortcut view.
 */
public class ComfortShortcutFragment extends Fragment implements View.OnClickListener, IComfortShortcutView,
        IVehicleComfortShortcutClickListener {

    /**
     * Instance of ComfortShortcutPresenter.
     */
    private ComfortShortcutPresenter mComfortShortcutPresenter =
            new ComfortShortcutPresenter(this);

    /**
     * Instance of widgetId.
     */
    private int mShortcutId;

    /**
     * ImageView for back button.
     */
    private ImageView mBackButton;

    /**
     * ImageView for back button.
     */
    private ImageView mCloseButton;

    /**
     * Parent for close button.
     */
    private RelativeLayout mCloseRelativeContainer;

    /**
     * Parent for back button.
     */
    private RelativeLayout mBackArrowRelativeContainer;

    /**
     * Text view for Title.
     */
    private TextView mTitleTextView;

    /**
     * Instance of Recycler View where the Shortcut Comfort options are listed.
     */
    private FastScrollRecyclerView mRecyclerViewComfortShortcut;

    /**
     * Instance of LinearLayoutManager for recycler view
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * Instance of ComfortShortcutGridAdapter
     */
    private ComfortShortcutGridAdapter mComfortShortcutGridAdapter = null;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of Comfort Shortcut View
     */
    private List<ComfortShortcutListItem> mComfortShortcutListItems;

    /**
     * Map to save Widget Id ShortcutItem mapping
     */
    //private Map<String, ComfortShortcutListItem> mShortcutComfortMap;

    /**
     * @brief Default constructor
     */
    public ComfortShortcutFragment() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Use this factory method to create a new instance of
     *        this fragment using the provided parameters.
     * @return A new instance of fragment ComfortShortcutFragment.
     */
    public static ComfortShortcutFragment newInstance() {
        return new ComfortShortcutFragment();
    }

    /**
     * @brief Method to gets called on fragment creation.
     * @param savedInstanceState Current parent activity bundle instance.*/
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_FRAGMENT_CREATED);
        mContext = getContext();
        mShortcutId = getWidgetId();
        mGridLayoutManager = new GridLayoutManager(getContext(), DEFAULT_SHORTCUT_COLUMNS);
        if (mContext != null) {
            mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_FRAGMENT_CREATED, " Context " + mContext);
        }
        mComfortShortcutPresenter.initialize(mContext);
        mComfortShortcutListItems = mComfortShortcutPresenter.getComfortShortcutItems();
        mComfortShortcutGridAdapter = new ComfortShortcutGridAdapter(getContext(),
                mComfortShortcutListItems, mShortcutId);
        subscribeExternalBackButton();
        mComfortShortcutPresenter.startObserver();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
    }

    @Override
    public void onResume() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_FRAGMENT_RESUMED);
        mComfortShortcutPresenter.setShortcutScreenVisible(true);
        super.onResume();
        subscribeExternalBackButton();
        TraceLog.entryLog();
    }

    @Override
    public void onPause() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_FRAGMENT_PAUSED);
        mComfortShortcutPresenter.setShortcutScreenVisible(false);
        super.onPause();
        unSubscribeExternalBackButton();
        mComfortShortcutPresenter.stopObserver();
        TraceLog.exitLog();
    }

    @Override
    public void onAttach(Context context) {
        TraceLog.entryLog();
        super.onAttach(context);
        TraceLog.exitLog();
    }

    @Override
    public void onStop() {
        TraceLog.entryLog();
        super.onStop();
        TraceLog.exitLog();
    }

    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to init the layout view instance.
     * @param view Current fragment view instance.
     */
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        switch (viewId) {
            case R.id.shortcut_selection_back_arrow_iv:
                getActivity().setResult(Activity.RESULT_OK);
                getActivity().finish();
                break;
            case R.id.shortcut_selection_close_iv:
                finishActivity();
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to be notified for HK Back Btn press.
     */
    private void subscribeExternalBackButton() {
        TraceLog.entryLog();
        if (ScreenConfig.getInstance().isBackHkAllowed()) {
            mComfortShortcutPresenter.subscribeBackButtonHk();
        }
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_FRAGMENT_BACK_BUTTON_CLICKED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe external back button.
     */
    private void unSubscribeExternalBackButton() {
        TraceLog.entryLog();
        if (ScreenConfig.getInstance().isBackHkAllowed()) {
            mComfortShortcutPresenter.unSubscribeBackButtonHk();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to be notified for HK Back Btn press.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        getActivity().setResult(Activity.RESULT_OK);
        getActivity().finish();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_FRAGMENT_BACK_BUTTON_CLICKED);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Activity result to launcher.
     */
    private void setActivityResult() {
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_SETACTIVITYRESULT, mShortcutId);
        if (mShortcutId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            Intent resultValue = new Intent();
            resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, mShortcutId);
            getActivity().setResult(Activity.RESULT_OK, resultValue);
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_SETACTIVITYRESULT_CALL, " Comfort Shortcut "
                    + "added - finishActivity() ");
            finishActivity();
        }
    }

    /**
     * @brief Method gets called on fragment view creation.
     * @param inflater Current activity view inflater.
     * @param container Current fragment launching container.
     * @return Fragment view instance.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        mComfortShortcutPresenter.registerObserver();
        View vehicleComfortShortcutView = inflater.inflate(R.layout.fragment_comfort_shortcut,
                container, false);

        mRecyclerViewComfortShortcut = vehicleComfortShortcutView
                .findViewById(R.id.rv_comfort_list);
        mCloseButton = vehicleComfortShortcutView
                .findViewById(R.id.shortcut_selection_close_iv);
        mCloseButton.setOnClickListener(this);
        mBackButton = vehicleComfortShortcutView
                .findViewById(R.id.shortcut_selection_back_arrow_iv);
        mBackButton.setOnClickListener(this);

        mTitleTextView = vehicleComfortShortcutView
                .findViewById(R.id.tv_comfort_shortcut_title);

        mBackArrowRelativeContainer = vehicleComfortShortcutView
                .findViewById(R.id.relative_layout_back_arrow);

        mCloseRelativeContainer = vehicleComfortShortcutView
                .findViewById(R.id.relative_layout_close_button);

        if (Locale.getDefault().getLanguage().equals(Constants.CLIMATE_ARABIC_LANGUAGE)) {
            ((ViewGroup) mBackButton.getParent()).removeView(mBackButton);
            ((ViewGroup) mCloseButton.getParent()).removeView(mCloseButton);
            mCloseRelativeContainer.addView(mBackButton);
            mBackArrowRelativeContainer.addView(mCloseButton);
            mBackButton.setRotation(Constants.CLIMATE_ROTATE_180);
        }

        BounceViewHelper.addRecyclerView(mRecyclerViewComfortShortcut);
        mRecyclerViewComfortShortcut.setLayoutManager(mGridLayoutManager);
        mRecyclerViewComfortShortcut.setAdapter(mComfortShortcutGridAdapter);
        mComfortShortcutGridAdapter.setClickListener(this);
        initializeRecyclerView();
        updateTitle();
        exitLog();
        return vehicleComfortShortcutView;
    }

    /**
     * @brief Method to to get the widget Id
     * @return shortcutId : Widget Id generated
     */
    private int getWidgetId() {
        TraceLog.entryLog();
        int shortcutId = AppWidgetManager.INVALID_APPWIDGET_ID;
        Intent activityIntent = getActivity().getIntent();
        if (activityIntent != null && activityIntent.getExtras() != null) {
            shortcutId = activityIntent.getExtras().getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
            TraceLog.log(TAG, " Comfort widget Id received" + shortcutId);
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_GETWIDGET_ID, "extras not null" + shortcutId);
        } else {
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_GETWIDGET_ID, "extras null" + shortcutId);
        }
        TraceLog.exitLog();
        return shortcutId;
    }

    /**
     * @brief Method to create shortcut in Widget
     * @param comfortId : Comfort Id
     * @param shortcutName : Shortcut name
     * @param shortcutDrawable : Shortcut icon Drawable
     * @param comfortShortcutListItem : Object of ComfortShortcutListItem
     */
    private void createShortcutView(int comfortId, String shortcutName, Drawable shortcutDrawable,
                                    Drawable indicatorDrawable, ComfortShortcutListItem comfortShortcutListItem,
                                    String shortcutWidgetSize) {
        TraceLog.entryLog();
        comfortShortcutListItem.setComfortShortcutId(mShortcutId);
        comfortShortcutListItem.setDrawable(shortcutDrawable);
        comfortShortcutListItem.setIndicatorDrawable(indicatorDrawable);
        comfortShortcutListItem.setStatus(mComfortShortcutPresenter.getCurrentComfortStatus(comfortId));
        Bitmap bitmap = Util.getBitmapFromVectorDrawable(shortcutDrawable);
        Bitmap indicatorBitmap = Util.getBitmapFromVectorDrawable(indicatorDrawable);
        comfortShortcutListItem.setShortcutWidgetSize(shortcutWidgetSize);
        ComfortShortCutProvider.getInstance().updateShortcut(mContext, mShortcutId,
                mComfortShortcutPresenter.getCurrentComfortStatus(comfortId), shortcutName, bitmap,
                indicatorBitmap, comfortId, shortcutWidgetSize);
        mComfortShortcutPresenter.saveComfortShortCutOnClick(comfortId, mShortcutId);
        ShortcutCacheManager.getInstance().saveShortcutItem(comfortShortcutListItem);
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_CREATE_SHORTCUT_VIEW, "ComfortId:" + comfortId
                + "ShortcutName:" + shortcutName + "ShortcutId:" + mShortcutId);
        setActivityResult();
        TraceLog.exitLog();
    }


    /**
     * @brief Interface to update the Shortcut Controls items.
     *        Interface provided by VehicleShortcutControlsFragment Class to update the Shortcut Controls items.
     * @param shortcutComfortListItems : List of Control items that need to added in VehicleShortcutControlsFragment
     */
    @Override
    public void updateComfortList(ArrayList<ComfortShortcutListItem> shortcutComfortListItems) {
        TraceLog.entryLog();
        if (mComfortShortcutListItems != null && mComfortShortcutGridAdapter != null) {
            if (shortcutComfortListItems != null) {
                updateTitle();
                mComfortShortcutListItems = (List<ComfortShortcutListItem>) shortcutComfortListItems.clone();
                mComfortShortcutGridAdapter.setComfortListItems(mComfortShortcutListItems);
            }
        } else {
            TraceLog.log("ControlListItems is null");
        }

        TraceLog.exitLog();
    }

    /**
     * Notification for driver distraction popup close
     */
    @Override
    public void notifyDriverDistraction() {
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_NOTIFY_DRIVER_DISTRACTION, " Comfort Shortcut "
                + "Driver Distraction finishActivity() ");
        finishActivity();
    }

    /**
     * @brief Method to update the Shortcut Title.
     */
    private void updateTitle() {
        TraceLog.entryLog();
        if (mTitleTextView != null) {
            mTitleTextView.setText(mComfortShortcutPresenter.getScreenTitle());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to select shortcut.
     * @param shortcutId : Sho
     * @param comfortShortcutListItem : Control item.
     */
    @Override
    public void onSelectShortcutSource(int shortcutId, ComfortShortcutListItem comfortShortcutListItem) {
        TraceLog.entryLog();
        if (mComfortShortcutPresenter.getDriverDistractionStatus()) {
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_ON_SELECT_SHORTCUT_SOURCE,
                    " Comfort Shortcut onSelectShortcutSource "
                            + "DD finishActivity() ");
            finishActivity();
            return;
        }
        String shortcutName;
        Drawable shortcutDrawable = null;
        Drawable indicatorDrawable = null;
        int comfortId;
        int maxLevel = INVALID_DATA_VALUE;
        Intent activityIntent = getActivity().getIntent();
        if (activityIntent != null && activityIntent.getExtras() != null) {
            int newShortcutId = activityIntent.getExtras().getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
            if (newShortcutId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                mShortcutId = newShortcutId;

                int driverSide = Util.getInstance().getComfortShortcutDriverSide(
                        comfortShortcutListItem.getComfortId());
                mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_SELECT_SHORTCUT_SOURCE_COMFORT_ID,
                        "ComfortId" + comfortShortcutListItem.getComfortId()
                        + "mShortcutId" + mShortcutId);
                String shortcutWidgetSize = ComfortShortCutProvider.getInstance()
                        .getShortcutWidgetSize(mContext, shortcutId);
                switch (comfortShortcutListItem.getComfortId()) {
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT:
                        shortcutName = Util.getStringResource(mContext, comfortShortcutListItem.getTitleKey());
                        comfortId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT;
                        shortcutDrawable = Util.getInstance().getCurrentHeatedSeatDrawable(mContext,
                                driverSide, maxLevel, Constants.INVALID_DATA_VALUE, false);
                        indicatorDrawable = Util.getInstance().getCurrentHeatedIndicatorDrawable(mContext,
                                driverSide, maxLevel, Constants.INVALID_DATA_VALUE, false);
                        createShortcutView(comfortId, shortcutName, shortcutDrawable, indicatorDrawable,
                                comfortShortcutListItem, shortcutWidgetSize);
                        break;
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT:
                        shortcutName = Util.getStringResource(mContext, comfortShortcutListItem.getTitleKey());
                        comfortId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT;
                        shortcutDrawable = Util.getInstance().getCurrentVentedSeatDrawable(mContext,
                                driverSide, maxLevel, Constants.INVALID_DATA_VALUE, false);
                        indicatorDrawable = Util.getInstance().getCurrentVentedIndicatorDrawable(mContext,
                                driverSide, maxLevel, Constants.INVALID_DATA_VALUE, false);
                        createShortcutView(comfortId, shortcutName, shortcutDrawable, indicatorDrawable,
                                comfortShortcutListItem, shortcutWidgetSize);
                        break;
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT:
                        shortcutName = Util.getStringResource(mContext, comfortShortcutListItem.getTitleKey());
                        comfortId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT;
                        shortcutDrawable = Util.getInstance().getCurrentHeatedSeatDrawable(mContext,
                                driverSide, maxLevel, Constants.INVALID_DATA_VALUE, false);
                        indicatorDrawable = Util.getInstance().getCurrentHeatedIndicatorDrawable(mContext,
                                driverSide, maxLevel, Constants.INVALID_DATA_VALUE, false);
                        createShortcutView(comfortId, shortcutName, shortcutDrawable, indicatorDrawable,
                                comfortShortcutListItem, shortcutWidgetSize);
                        break;
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT:
                        shortcutName = Util.getStringResource(mContext, comfortShortcutListItem.getTitleKey());
                        comfortId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT;
                        shortcutDrawable = Util.getInstance().getCurrentVentedSeatDrawable(mContext,
                                driverSide, maxLevel, Constants.INVALID_DATA_VALUE, false);
                        indicatorDrawable = Util.getInstance().getCurrentVentedIndicatorDrawable(mContext,
                                driverSide, maxLevel, Constants.INVALID_DATA_VALUE, false);
                        createShortcutView(comfortId, shortcutName, shortcutDrawable, indicatorDrawable,
                                comfortShortcutListItem, shortcutWidgetSize);
                        break;
                    case ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL:
                        shortcutName = Util.getStringResource(mContext, comfortShortcutListItem.getTitleKey());
                        comfortId = ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL;
                        shortcutDrawable = Util.getInstance().getCurrentHeatedSteeringWheelDrawable(mContext, maxLevel,
                                Constants.INVALID_DATA_VALUE, false);
                        indicatorDrawable = Util.getInstance().getCurrentHeatedSteeringWheelIndicatorDrawable(mContext,
                                maxLevel, Constants.INVALID_DATA_VALUE, false);
                        createShortcutView(comfortId, shortcutName, shortcutDrawable, indicatorDrawable,
                                comfortShortcutListItem, shortcutWidgetSize);
                        break;
                    default:
                        TraceLog.log(TAG, "Invalid Comfort Id");
                        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_INVALID_COMFORT_WIDGET_ID);
                        break;
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid App Widget.");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "Intent is null");
        }
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_SHORTCUT_SELECTED_SOURCE,
                new Integer[]{shortcutId, mShortcutId});
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize recycler view .
     */
    private void initializeRecyclerView() {
        TraceLog.entryLog();
        if (null != mRecyclerViewComfortShortcut) {
            switch (ScreenConfig.getInstance().getCurrentScreenSize()) {
                case CommonControlConstants.ScreenSize.SEVEN_INCH:
                    int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.shortcut_list_item_space);
                    if (mRecyclerViewComfortShortcut.getItemDecorationCount() < Constants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewComfortShortcut.addItemDecoration(
                                new VehicleControlsShortcutGridItemDecoration(DEFAULT_SHORTCUT_COLUMNS,
                                        spacingInPixels, false));
                    }
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                    mGridLayoutManager = new GridLayoutManager(getContext(), DEFAULT_SHORTCUT_COLUMNS_TEN_POINT_INCH);
                    mRecyclerViewComfortShortcut.setLayoutManager(mGridLayoutManager);
                    int spacingInPixelsForGen2 = getResources().getDimensionPixelSize(R.dimen.shortcut_list_item_space);
                    if (mRecyclerViewComfortShortcut.getItemDecorationCount() < Constants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewComfortShortcut.addItemDecoration(
                                new VehicleControlsShortcutGridItemDecoration(
                                        DEFAULT_SHORTCUT_COLUMNS_TEN_POINT_INCH, spacingInPixelsForGen2,
                                        false));
                    }
                    break;

                case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                    mGridLayoutManager = new GridLayoutManager(getContext(), DEFAULT_SHORTCUT_COLUMNS);
                    mRecyclerViewComfortShortcut.setLayoutManager(mGridLayoutManager);
                    int spacingInPixelsForEightInch = getResources().getDimensionPixelSize(R.dimen
                            .shortcut_list_item_space);
                    if (mRecyclerViewComfortShortcut.getItemDecorationCount() < Constants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewComfortShortcut
                                .addItemDecoration(new VehicleControlsShortcutGridItemDecoration(
                                        DEFAULT_SHORTCUT_COLUMNS, spacingInPixelsForEightInch,
                                        false));
                    }
                    break;

                default:

                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param shortcutComfortListItem : Control item.
     * @brief Method to indicate already that shortcut has been already selected.
     */
    @Override
    public void onSelectAlreadyAddedSource(ComfortShortcutListItem shortcutComfortListItem) {

    }

    /**
     * Called when the fragment is no longer in use.  This is called
     * after {@link #onStop()} and before {@link #onDetach()}.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_FRAGMENT_DESTROYED);
        super.onDestroy();
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_COMFORT_WIDGET_ON_DESTROY_CALLED,
                " Comfort Shortcut Activity onDestroy() ");
        //unbindService();
    }

    private void finishActivity() {
        mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_FINISHACTIVITY, " Comfort Shortcut Activity finishActivity() ");
        if (getActivity() != null) {
            getActivity().finish();
            mComfortShortcutPresenter.unRegisterObserver();
            mComfortShortcutPresenter.unbindService();
        } else {
            mLoggerInstance.info(Constants.LOG_CLIMATE_HMI_FINISHACTIVITY_NULL, " Comfort Shortcut Activity is null ");
        }
        TraceLog.exitLog();
    }

}
