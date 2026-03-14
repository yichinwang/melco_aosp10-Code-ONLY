/**
 * @file VehicleControlsShortcutFragment.java
 * @brief VehicleControlsShortcutFragment to show view of Vehicle Controls in shortcut.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.DEFAULT_CONTROLS_COLUMNS;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.media.AudioManager;
import android.os.Bundle;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.ControlShortCutProvider;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.VehicleControlsShortcutActivity;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut.SharedPreferenceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.shortcut.VehicleControlsShortcutPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class VehicleControlsShortcutFragment extends Fragment implements
        IVehicleControlsShortcutView, IRootUpdater, IVehicleControlsShortcutClickListener, View.OnClickListener {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Instance of VehicleControlsShortcutPresenter.
     */
    private VehicleControlsShortcutPresenter mVehicleControlsShortcutPresenter =
            new VehicleControlsShortcutPresenter(this);

    /**
     * Instance of LinearLayoutManager for recycler view
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * Instance of VehicleControlsShortcutGridAdapter
     */
    private VehicleControlsShortcutGridAdapter mVehicleControlsShortcutGridAdapter = null;

    /**
     * Reference to list of Shortcut Control items.
     */
    private ArrayList<ShortcutControlListItem> mShortcutControlItems = new ArrayList<>();

    /**
     * Reference to map of Added Shortcut Control items.
     */
    private Map<String, ShortcutControlListItem> mShortcutControlMap = new HashMap<>();

    /**
     * Instance of the ImageButton to show Back Button.
     */
    private ImageView mBackButton;

    /**
     * Instance of the ImageButton to show Close Button.
     */
    private ImageView mCloseButton;

    /**
     * Instance of Recycler View where the Shortcut Control options are listed.
     */
    private FastScrollRecyclerView mRecyclerViewVehicleShortcutControls;

    /**
     * Instance of VehicleControlsShortcutActivity.
     */
    private VehicleControlsShortcutActivity mVehicleControlsShortcutActivity;

    /**
     * Instance of widgetId.
     */
    private int mShortcutId;

    /**
     * Instance of Util class
     */
    private Util mUtil;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of SharedPreferenceManager.
     */
    private SharedPreferenceManager mSharedPreferenceManager;

    /**
     * Instance of Screen size.
     */
    private int mScreenSize;

    /**
     * ScreenResolution instance to find screen resolution
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mVehicleTripProperty = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Variable to store select a control page position.
     */
    private int mShorcutSelectedPagePosition = VehicleHmiConstants.SELECT_CONTROL_PAGE_POSITION;

    /**
     * Reference to current position selected by Tune Knob Hard Control.
     */
    private int mTuneKnobPosition = VehicleHmiConstants.VALUE_INVALID;

    /**
     * Variable to store next feature enable status.
     */
    private boolean mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;

    /**
     * Variable to store previous feature enable status.
     */
    private boolean mPreviousFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;


    /**
     * @param savedInstanceState instance of previous state
     * @brief Method invokes when fragment is created.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mContext = getContext().getApplicationContext();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mSharedPreferenceManager = new SharedPreferenceManager(mContext);
        mShortcutControlMap = mSharedPreferenceManager.getSavedMap();
        mUtil = new Util();
        mShortcutId = getWidgetId();
        mGridLayoutManager = new GridLayoutManager(getContext(), DEFAULT_CONTROLS_COLUMNS);
        mScreenResolution = ScreenResolution.getInstance(getActivity());
        if (mShortcutControlItems != null && mShortcutControlItems.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            mShortcutControlItems.clear();
        }
        mShortcutControlItems = mVehicleControlsShortcutPresenter.getShortcutControlItems(mContext);
        mVehicleControlsShortcutGridAdapter = new VehicleControlsShortcutGridAdapter(getContext(),
                mShortcutControlItems, mShortcutId);
    }

    /**
     * @param inflater           LayoutInflater object that can be used to inflate any views
     *                           in the fragment
     * @param container          Contains the view to be attached
     * @param savedInstanceState Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return VehicleMainFragmentView.
     * @brief Method invokes when view is created.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        entryLog();
        mVehicleControlsShortcutPresenter.initialize(getActivity().getApplicationContext());
        View vehicleControlsShortcutView = inflater.inflate(R.layout.fragment_control_shortcut,
                container, false);
        initActionView(vehicleControlsShortcutView);
        initializeRecyclerView();
        exitLog();
        return vehicleControlsShortcutView;
    }

    /**
     * @brief : This method is used to initialize the views.
     */
    private void initActionView(View view) {
        TraceLog.entryLog();
        mScreenSize = mScreenResolution.getScreenSize();
        mRecyclerViewVehicleShortcutControls = view.findViewById(R.id.rv_controls_list);
        mBackButton = view.findViewById(R.id.shortcut_selection_back_arrow_iv);
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mCloseButton = view.findViewById(R.id.shortcut_selection_close_iv);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Before mCloseButton");
            if (null != mCloseButton) {
                mCloseButton.setOnClickListener(this);
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "After mCloseButton");
            }
        }
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Before mBackButton");
        if (null != mBackButton) {
            mBackButton.setOnClickListener(this);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "After mBackButton");
        }
        BounceViewHelper.addRecyclerView(mRecyclerViewVehicleShortcutControls);
        mRecyclerViewVehicleShortcutControls.setLayoutManager(mGridLayoutManager);
        mRecyclerViewVehicleShortcutControls.setAdapter(mVehicleControlsShortcutGridAdapter);
        mVehicleControlsShortcutGridAdapter.setClickListener(this);
        TraceLog.exitLog();
    }

    /**
     * @return shortcutId : Widget Id generated
     * @brief Method to to get the widget Id
     */
    private int getWidgetId() {
        Bundle extras = this.getArguments();
        int shortcutId = AppWidgetManager.INVALID_APPWIDGET_ID;
        if (extras != null) {
            shortcutId = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
        }
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Shortcut Id is  : " + shortcutId);

        return shortcutId;
    }


    /**
     * @brief Method to initialize recycler view .
     */
    private void initializeRecyclerView() {
        if (null != mRecyclerViewVehicleShortcutControls) {
            switch (mScreenSize) {
                case CommonControlConstants.ScreenSize.SEVEN_INCH:
                    int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.vf_controls_item_space);
                    if (mRecyclerViewVehicleShortcutControls.getItemDecorationCount() < VehicleHmiConstants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewVehicleShortcutControls.addItemDecoration(
                                new VehicleControlsShortcutGridItemDecoration(DEFAULT_CONTROLS_COLUMNS,
                                        spacingInPixels, false));
                    }
                    break;
                case CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH:
                    mGridLayoutManager = new GridLayoutManager(getContext(), DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH);
                    mRecyclerViewVehicleShortcutControls.setLayoutManager(mGridLayoutManager);
                    int spacingInPixelsForGen2 = getResources().getDimensionPixelSize(R.dimen.vf_controls_item_space);
                    if (mRecyclerViewVehicleShortcutControls.getItemDecorationCount() < VehicleHmiConstants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewVehicleShortcutControls.addItemDecoration(
                                new VehicleControlsShortcutGridItemDecoration(
                                        DEFAULT_CONTROLS_COLUMNS_TEN_POINT_INCH, spacingInPixelsForGen2,
                                        false));
                    }
                    break;

                case CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR:
                case CommonControlConstants.ScreenSize.TEN_POINT_ONE:
                    mGridLayoutManager = new GridLayoutManager(getContext(), DEFAULT_CONTROLS_COLUMNS);
                    mRecyclerViewVehicleShortcutControls.setLayoutManager(mGridLayoutManager);
                    int spacingInPixelsForEightInch = getResources().getDimensionPixelSize(R.dimen
                            .vf_controls_item_space_eight_point_four);
                    if (mRecyclerViewVehicleShortcutControls.getItemDecorationCount() < VehicleHmiConstants
                            .DEFAULT_INT_VALUE_ONE) {
                        mRecyclerViewVehicleShortcutControls
                                .addItemDecoration(new VehicleControlsShortcutGridItemDecoration(
                                        DEFAULT_CONTROLS_COLUMNS, spacingInPixelsForEightInch,
                                        false));
                    }
                    break;

                default:

                    break;
            }
        }

    }

    /**
     * @param context : Context instance
     * @brief Method to set Root Updater to BaseActivity.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        mVehicleControlsShortcutGridAdapter.setControlListItems(mVehicleControlsShortcutPresenter
                .getShortcutControlItems(mContext));
        mVehicleControlsShortcutGridAdapter.notifyDataSetChanged();
    }

    /**
     * Called when the fragment is no longer in use.  This is called
     * after {@link #onStop()} and before {@link #onDetach()}.
     */
    @Override
    public void onDestroy() {
        entryLog();
        super.onDestroy();
        //mVehicleControlsShortcutPresenter.unbindService();
        mGridLayoutManager = null;
        mLoggerInstance = null;
        mScreenResolution = null;
        exitLog();
    }

    /**
     * Called when the fragment is no longer in use.  This is called
     * after {@link #onStop()} and before {@link #onDetach()}.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mGridLayoutManager = null;
        mScreenResolution = null;
    }

    /**
     * @param shortcutControlItems : Array of Shortcut Control items
     * @brief Method to update the Controls items in shortcut.
     */
    @Override
    public void updateControlsList(ArrayList<ShortcutControlListItem> shortcutControlItems) {
        TraceLog.entryLog();
        if (shortcutControlItems != null && mVehicleControlsShortcutGridAdapter != null) {
            mShortcutControlItems = (ArrayList<ShortcutControlListItem>) shortcutControlItems.clone();
            mVehicleControlsShortcutGridAdapter.setControlListItems(mShortcutControlItems);
        } else {
            TraceLog.log("ControlListItems is null");
        }
        TraceLog.exitLog();
    }

    @Override
    public void onSelectShortcutSource(int shortcutId, ShortcutControlListItem shortcutControlListItem) {
        int controlId = shortcutControlListItem.getControlId();
        Drawable drawable = null;
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_GRID_ADAPTER,
                "onSelectShortcutSource" + shortcutId + "control id" + controlId);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onSelectShortcutSource(): Control Id " + controlId
                + " Shortcut Id:" + shortcutId);
        if (controlId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT) {
            drawable = new Util().getControlDrawable(mContext, controlId,
                    (ControlShortCutProvider.getInstance().getActualControlShortcutStatus(
                            VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION) == 1 ? true : false));
        } else {
            drawable = new Util().getControlDrawable(mContext, controlId,
                    (ControlShortCutProvider.getInstance().getActualControlShortcutStatus(
                            new Util().getActualControlId(controlId)) == 1 ? true : false));
        }
        Icon icon = mUtil.getIconFromDrawable(drawable);
        String shortcutName = mUtil.getShortcutName(mContext, controlId);
        ControlShortCutProvider.getInstance().updateShortcut(mContext, controlId, shortcutId,
                shortcutName, icon, shortcutControlListItem.isEnabled());
        mVehicleControlsShortcutPresenter.saveShortCutOnClick(controlId, shortcutId);
        shortcutControlListItem.setControlShortcutId(shortcutId);
        mShortcutControlMap.put(String.valueOf(shortcutId), shortcutControlListItem);
        mSharedPreferenceManager.saveMap(mShortcutControlMap);
        setActivityResult();

    }

    /**
     * @brief Method to set Activity result to launcher.
     */
    private void setActivityResult() {
        Intent resultValue = new Intent();
        resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, mShortcutId);
        getActivity().setResult(Activity.RESULT_OK, resultValue);
        getActivity().finish();
    }

    /**
     * @param shortcutControlListItem : Control item.
     * @brief Method to indicate already selected source has been selected for the source.
     */
    @Override
    public void onSelectAlreadyAddedSource(ShortcutControlListItem shortcutControlListItem) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CONTROL_SHORTCUT_ONSELECT_SHORTCUT,
                "onSelectAlreadyAddedSource" + shortcutControlListItem.getControlId());
        //mVehicleControlsShortcutPresenter.playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play confirmation/rejection tone
     */
    @Override
    public void playRejectionTone() {
        TraceLog.entryLog();
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {

    }

    /**
     * Called when a view has been clicked.
     *
     * @param view The view that was clicked.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        switch (viewId) {
            case R.id.shortcut_selection_back_arrow_iv:
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Back Arrow - set RESULT_OK");
                getActivity().setResult(Activity.RESULT_OK);
                getActivity().finish();
                break;

            case R.id.shortcut_selection_close_iv:
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Close btn - set RESULT_CANCELED");
                getActivity().setResult(Activity.RESULT_CANCELED);
                getActivity().finish();
                break;
            default:
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        Data.getInstance().setShortcutDdResumed(true);
        int popupStatus = mVehicleControlsShortcutPresenter.getStatus(VsmServiceInterfaceConstants
                .Kind.DD_POPUP_STATUS);
        if (popupStatus == VsmServiceInterfaceConstants.JudgmentState.RESTRICTED) {
            if (getActivity() != null) {
                getActivity().setResult(Activity.RESULT_CANCELED);
                getActivity().finish();
            }
        } else {
            subscribeExternalBackKeyPress();
            mTuneKnobPosition = VehicleHmiConstants.VALUE_INVALID;
            mExternalInputKeyServiceInterfaceManager.setPageSelected(mShorcutSelectedPagePosition);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    public void onPause() {
        TraceLog.entryLog();
        Data.getInstance().setShortcutDdResumed(false);
        unSubscribeExternalBackKeyPress();
        if (!Data.getInstance().getShortcutDdPopup()) {
            mVehicleControlsShortcutPresenter.stopObserver();
        }
        mTuneKnobPosition = VehicleHmiConstants.VALUE_INVALID;
        mExternalInputKeyServiceInterfaceManager.setPageSelected(VehicleHmiConstants.VALUE_INVALID);
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Invoke when activity hides.
     */
    public void onStop() {
        super.onStop();
    }

    /**
     * @brief Lifecycle method onStart.
     */
    public void onStart() {
        super.onStart();
    }

    /**
     * @brief Method to subscribe back key press
     */
    private void subscribeExternalBackKeyPress() {
        TraceLog.entryLog();
        mVehicleControlsShortcutPresenter.subscribeBackKeyPress();
        mVehicleControlsShortcutPresenter.startObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe back key press
     */
    private void unSubscribeExternalBackKeyPress() {
        TraceLog.entryLog();
        mVehicleControlsShortcutPresenter.unSubscribeBackKeyPress();
        mVehicleControlsShortcutPresenter.stopObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to hard key back button press
     */
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        if (getActivity() != null) {
            getActivity().setResult(Activity.RESULT_OK);
            getActivity().finish();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to trigger dd popup.
     */
    @Override
    public void updateDdChangeInShortcut() {
        TraceLog.entryLog();
        Data.getInstance().setShortcutDdPopup(true);
        if (Data.getInstance().getShortcutDdResumed()) {
            mVehicleControlsShortcutPresenter.startObserver();
            mVehicleControlsShortcutPresenter
                    .showDdPopupInShortcut(VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT,
                            VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is usde to finish the activity state.
     */
    @Override
    public void actionOnDdPopupclose() {
        TraceLog.entryLog();
        Data.getInstance().setShortcutDdPopup(false);
        mVehicleControlsShortcutPresenter.stopObserver();
        mVehicleControlsShortcutPresenter
                .dismissDdPopupInShortcut(VsmServiceInterfaceConstants.Kind.DD_POPUP_ON_SHORTCUT_CLOSE,
                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
        if (getActivity() != null) {
            getActivity().finish();
        }
        TraceLog.exitLog();
    }

    /**
     * @return boolean : Returns feature enable status.
     * @brief Method for check and find next enabled feature.
     */
    public boolean checkNextFeatureEnable() {
        mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;
        if (!mShortcutControlItems.get(mTuneKnobPosition).isEnabled()
                || mShortcutControlItems.get(mTuneKnobPosition).getControlShortcutId()
                != VehicleHmiConstants.INVALID_INT_VALUE) {
            if (mShortcutControlItems.size() - VehicleHmiConstants.DECREMENT_VALUE > mTuneKnobPosition) {
                mTuneKnobPosition++;
                checkNextFeatureEnable();
            }
        } else {
            mNextFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
        }
        return mNextFeatureEnableStatus;
    }

    /**
     * @return boolean : Returns feature enable status.
     * @brief Method for check and find previous enabled feature.
     */
    public boolean checkPreviousFeatureEnable() {
        mPreviousFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;
        if (!mShortcutControlItems.get(mTuneKnobPosition).isEnabled()
                || mShortcutControlItems.get(mTuneKnobPosition).getControlShortcutId()
                != VehicleHmiConstants.INVALID_INT_VALUE) {
            if (mTuneKnobPosition > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                mTuneKnobPosition--;
                checkPreviousFeatureEnable();
            }
        } else {
            mPreviousFeatureEnableStatus = VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE;
        }
        return mPreviousFeatureEnableStatus;
    }


    /**
     * @brief Method for handle Tune knob enter pressed.
     */
    @Override
    public void onTuneKnobEnterPressed() {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleControlsShortcutFragment - onTuneKnobEnterPressed");
        mVehicleControlsShortcutGridAdapter.handleTuneKnobEnterPressed();
    }

    /**
     * @brief Method for handle Tune knob right scroll.
     */
    @Override
    public void onTuneKnobRightScroll() {
        if (mData != null && mShortcutControlItems != null) {
            if (mShortcutControlItems.size() != VehicleHmiConstants.DEFAULT_INT_VALUE
                    && mShortcutControlItems.size() - VehicleHmiConstants.DECREMENT_VALUE > mTuneKnobPosition) {
                int tempPreviousPos = mTuneKnobPosition;
                mTuneKnobPosition++;
                if (checkNextFeatureEnable()) {
                    updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                } else {
                    mTuneKnobPosition = tempPreviousPos;
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleControlShortcut Tune Knob right"
                        + "invalid control shortcut list item");
            }
        }
    }


    /**
     * @brief Method for handle Tune knob left scroll.
     */
    @Override
    public void onTuneKnobLeftScroll() {
        if (mData != null && mShortcutControlItems != null) {
            if (mShortcutControlItems.size() != VehicleHmiConstants.DEFAULT_INT_VALUE
                    && mTuneKnobPosition > VehicleHmiConstants.DEFAULT_INT_VALUE) {
                int tempPreviousPos = mTuneKnobPosition;
                mTuneKnobPosition--;
                if (checkPreviousFeatureEnable()) {
                    updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                } else {
                    mTuneKnobPosition = tempPreviousPos;
                }
            } else if (mShortcutControlItems.size() != VehicleHmiConstants.DEFAULT_INT_VALUE
                    && mTuneKnobPosition == VehicleHmiConstants.INVALID_INT_VALUE) {
                int tempPreviousPos = mTuneKnobPosition;
                mTuneKnobPosition = VehicleHmiConstants.DEFAULT_INT_VALUE;
                if (checkNextFeatureEnable()) {
                    updateSelectedListItem(VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                } else {
                    mTuneKnobPosition = tempPreviousPos;
                }
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleControlShortcut Tune Knob left "
                        + "invalid control shortcut list item");
            }
        }
    }

    /**
     * @brief Method to update the Selected Item using Hard Control.
     * @param scrollToPosition : boolean to check adapter scroll.
     */
    private void updateSelectedListItem(boolean scrollToPosition) {
        TraceLog.entryLog();
        if (scrollToPosition) {
            mRecyclerViewVehicleShortcutControls.scrollToPosition(mTuneKnobPosition);
        }
        mVehicleControlsShortcutGridAdapter.updateSelectedListItem(mTuneKnobPosition,
                scrollToPosition);
        TraceLog.exitLog();
    }
}
