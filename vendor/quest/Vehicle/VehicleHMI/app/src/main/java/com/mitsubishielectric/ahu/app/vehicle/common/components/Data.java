/**
 * @file      Data.java
 * @brief     Data class provides variables used by Other classes.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Elakiya
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.IExternalKeyEvent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Data class is used to initialize and store the variables which are used by other classes .
 */
public class Data {

    /**
     * Instance variable for Data.
     */
    public static final Data DATA_INSTANCE = new Data();

    /**
     * variable to hold clock setting selected property value.
     */
    private boolean mIsClockSettingsSelected;

    /**
     * variable to hold Load Trip Setting extra value property value.
     */
    private int mLoadTripSettingExtraValu;

    /**
     * variable to hold Load Trip List extra value property value.
     */
    private boolean mLoadTripListExtraValue;

    /**
     * variable to hold open from vehicle property value.
     */
    private boolean mIsOpenFromVehicle;

    /**
     * variable store boolean value to determine whether selected tab is settings or not.
     */
    private boolean mIsSelectedSettingsTab = false;

    /**
     * variable to hold Vehicle Opened property value.
     */
    private boolean mIsVehicleOpened;

    /**
     * variable to hold opened from trip Widget property value.
     */
    private boolean mIsOpenedFromTripWidget;

    /**
     * variable to hold Last updated Tab A property value.
     */
    private int mLastUpdatedtabABoolean;

    /**
     * variable to hold Detail View Id property value.
     */
    private boolean mIsDatilViewId;

    /**
     * variable to hold Index property value.
     */
    private int mIndex;

    /**
     * variable to hold Picked position property value.
     */
    private int mPickedPosition;

    /**
     * variable to hold from settings container property value.
     */
    private boolean mIsFromSettingsContainer;

    /**
     * variable to hold Rear Camera opened property value.
     */
    private Boolean mIsRearCameraOpened;

    /**
     * variable to hold theme mode indicator value.
     */
    private Boolean mIsThemeModeChanged = false;

    /**
     * integear to store the screen loaded status.
     */
    private int mScreenLoaded;

    /**
     * variable to hold Handle External Knob Increment Decrement property value.
     */
    private boolean mHandleExternalKnobIncrementDecrement;

    /**
     * variable to holdVehicle Setting List index property value.
     */
    private int mVehicleSettingListIndex;

    /**
     * variable to hold Vehicle Setting List top property value.
     */
    private int mVehicleSettingListTop;

    /**
     * variable to hold Vehicle Setting List Picked position property value.
     */
    private int mVehicleSettingListPickedPosition;

    /**
     * variable to hold Vehicle Settings timeout position Id property value.
     */
    private int mVehicleSettingsTimeoutPositionId;

    /**
     * variable to hold External Key Ref for setting list adapter property value.
     */
    private IExternalKeyEvent mExternalKeyRefForSettingsListAdapter;

    /**
     * variable to hold Vehicle Settings Details Back pressed property value.
     */
    private boolean mVehicleSettingDetailsBackPressed;

    /**
     * variable to hold Vehicle Settings timeout position Id property value.
     */
    private IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForToggle;

    /**
     * variable to hold Vehicle Settings Details External Key Ref For MultiTextToggle property value.
     */
    private IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForMultiTextToggle;

    /**
     * variable to hold Vehicle Settings Details External Key Ref For Selector property value.
     */
    private IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForSelector;

    /**
     * variable to hold Vehicle Settings Details External Key Ref For Radio property value.
     */
    private IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForRadio;

    /**
     * variable to hold Vehicle Settings Details External Key Ref For Radio Two rows property value.
     */
    private IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForRadioTwoRows;

    /**
     * variable to hold Vehicle Settings Details External Key Ref For Arrow property value.
     */
    private IExternalKeyEvent mVehicleSettingDetailExternalKeyRefForArrow;

    /**
     * variable to hold Vehicle Settings Details External Key Ref For Select property value.
     */
    private IExternalKeyEvent mVehicleSettingDetailExternalKeyRefForSelect;

    /**
     * variable to hold Vehicle Trip Details Container Picked Position property value.
     */
    private int mVehicleTripDetailContainerPickedPosition;

    /**
     * variable to hold Vehicle Trip Details Picked Position property value.
     */
    private int mVehicleTripDetailPickedPosition;

    /**
     * variable to hold Vehicle Trip List Picked Position property value.
     */
    private int mVehicleTripListPickedPosition;

    /**
     * variable to hold Vehicle Settings Details Picked Position property value.
     */
    private List<Integer> mVehicleSettingsDetailsPickedPositions;

    /**
     * variable to hold Vehicle Settings Details Picked Position property value.
     */
    private List<Integer> mVehicleSettingsDetailListsPickedPositions;

    /**
     * variable to hold Vehicle Settings Details Driver Distraction Status.
     */
    private int mDriverDistractionStatus;

    /**
     * variable to hold Trip A Widget Trip Load Status.
     */
    private boolean mTripLoadStatus;

    /**
     * variable to hold Vehicle Main Activity LoadEV Tab Status
     */
    private boolean mLoadEvTab;

    /**
     * variable to hold AudioSettingsPortraitListFragment index
     */
    private int mIndexAudioSettingsPortraitListFragment;

    /**
     * variable to hold AudioSettingsPortraitListFragment top
     */
    private int mTopAudioSettingsPortraitListFragment;

    /**
     * variable to hold boolean value of VehicleTripContainerFragment.
     */
    private boolean mIsTripTabSelected;

    /**
     * variable to hold AudioSettingsPortraitListFragment picked position
     */
    private int mPickedPositionAudioSettingsPortraitragment;

    /**
     * variable to hold AudioSettingsPortraitListFragment externalkey
     */
    private IExternalKeyEvent mExternalKeyRefrAudioSettingsPortraitFragment;

    /**
     ** Variable to store selected index of bankscroller .
     */
    private int mSelectedSettingIndex = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     ** Variable to store activity resume status
     */
    private boolean mIsVehicleResumed;

    /**
     ** Variable to store popup displaying status
     */
    private boolean mDdPopupDisplaying;

    /**
     ** Variable to store popup displaying Resumed status
     */
    private boolean mShortcutDdResumed;

    /**
     ** Variable to store popup displaying Resumed status for STFA
     */
    private boolean mStfaDdResumed;

    /**
     ** Variable to store last activity package
     */
    private String mLastActivityName;

    /**
     ** Variable to store top activity package
     */
    private String mTopActivityName;

    /**
     ** Variable to store current top activity package
     */
    private String mCurrentTopActivityName;

    /**
     ** Variable to store last IGN status
     */
    private int mLastIgnStatus  = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Variable to hold the status of language change
     */
    private boolean mIsLanguageUpdated = false;

    /**
     * Variable to hold the status of main container fragment observer
     */
    private boolean mIsContainerFragObserved = false;

    /**
     * Variable to hold the status of Vehicle Setting List Fragment observer
     */
    private boolean mIsFragStopObserved = false;

    /**
     * Variable to hold the status of other application navigation status.
     */
    private boolean mIsMovedOtherApps = false;

    /**
     * Variable to hold the status of opening installed apps.
     */
    private boolean mIsInstalledAppsOpen = false;

    /**
     * Varibale is used for to identify the SVC settings page launch.
     */
    private boolean mIsLoadSvcSettingsPage = false;

    /**
     * Varibale is used for Back Button Press.
     */
    private Boolean mIsBackButtonPressed = false;

    /**
     * Variable to hold the status of driver distraction status when vehicle in motion.
     */
    private boolean mIsDriverDistraction = false;

    /**
     * Variable to hold the status of driver distraction status when vehicle in motion.
     */
    private boolean mIsDriverDistractionStatus = false;

    /**
     * Variable to hold the status of Ev tab availability.
     */
    private boolean mIsEvTabAvailable = false;

    /**
     ** Variable to store last selected setting position
     */
    private List<Integer> mPickedPositions = new ArrayList<>();

    /**
     ** Variable to store last selected setting position
     */
    private List<Integer> mSelectedPositionList = new ArrayList<>();

    /**
     * Variable to hold the status of Audio setting opened
     */
    private boolean mIsAudioSettingClosed = false;

    /**
     * Variable to hold the status of back pressed from SecondIndex.
     */
    private boolean mIsBackPressed = false;

    /**
     * variable to hold selected tab position
     */
    private int mTabPosition = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * variable to hold selected bank scroller position.
     */
    private int mBankScrollerPosition = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * variable to hold user selected bank scroller position.
     */
    private int mUserSelectedBankScrollerPosition = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * variable to hold user selected Tab position.
     */
    private int mSelectedTabPosition = VehicleHmiConstants.INVALID_INT_VALUE;

    /**
     * Variable to hold the status of External key press
     */
    private boolean mIsExternalKeyPress = false;

    /**
     * Variable to hold the status of External key press
     */
    private boolean mIsReturnFromPopup = false;

    /**
     * Variable to hold the status of Audio Settings Back press
     */
    private boolean mIsReturnFromAudio = false;

    /**
     * Variable to store Trailer Open Status.
     */
    private boolean mIsTrailerOpened = VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility
            .getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * @brief Default constructor.
     */
    public Data() {
    }

    /**
     * @brief To get the boolean value of is from setting container
     * @return boolean of is from setting container.
     */
    public boolean ismIsFromSettingsContainer() {
        return mIsFromSettingsContainer;
    }

    /**
     * @brief To get the boolean value of Trip
     * @return boolean of is from Trip.
     */
    public boolean ismIsTripTabSelected() {
        return mIsTripTabSelected;
    }
    /**
     * @brief To set the boolean value of Trip
     */

    public void setmIsTripTabSelected(boolean mIsTripTabSelected) {
        this.mIsTripTabSelected = mIsTripTabSelected;
    }

    /**
     * @brief To set the boolean value of is from setting container
     */
    public void setmIsFromSettingsContainer(boolean mIsFromSettingsContainer) {
        this.mIsFromSettingsContainer = mIsFromSettingsContainer;
    }

    /**
     * @brief To get the boolean value of is rear camera opened
     * @return boolean of is rear camera opened
     */
    public Boolean getmIsRearCameraOpened() {
        return mIsRearCameraOpened;
    }

    public void setmIsRearCameraOpened(Boolean mIsRearCameraOpened) {
        this.mIsRearCameraOpened = mIsRearCameraOpened;
    }

    /**
     * @brief To check the tire pressure screen already loaded or not
     * @return integer value to identifying screen loaded or not
     */
    public int getmScreenLoaded() {
        return mScreenLoaded;
    }

    public void setmScreenLoaded(int mScreenLoaded) {
        this.mScreenLoaded = mScreenLoaded;
    }

    /**
     * @brief To get the value of picked position
     * @return integer value of picked position
     */
    public int getmPickedPosition() {
        return mPickedPosition;
    }

    public void setmPickedPosition(int mPickedPosition) {
        this.mPickedPosition = mPickedPosition;
    }

    /**
     * @brief To get the boolean value of Detail view Id
     * @return boolean of Detail view Id
     */
    public boolean ismIsDatilViewId() {
        return mIsDatilViewId;
    }

    public void setmIsDatilViewId(boolean mIsDatilViewId) {
        this.mIsDatilViewId = mIsDatilViewId;
    }

    /**
     * @brief To get the Last Updated Tab A
     * @return integer value of Last Updated Tab A
     */
    public int getmLastUpdatedtabABoolean() {
        return mLastUpdatedtabABoolean;
    }

    public void setmLastUpdatedtabABoolean(int mLastUpdatedtabABoolean) {
        this.mLastUpdatedtabABoolean = mLastUpdatedtabABoolean;
    }

    /**
     * @brief To get the boolean value of is Opened From Trip Widget
     * @return boolean value of Opened From Trip Widget
     */
    public boolean ismIsOpenedFromTripWidget() {
        return mIsOpenedFromTripWidget;
    }

    public void setmIsOpenedFromTripWidget(boolean mIsOpenedFromTripWidget) {
        this.mIsOpenedFromTripWidget = mIsOpenedFromTripWidget;
    }

    /**
     * @brief To get the boolean value of is vehicle Opened
     * @return boolean value of Opened From Trip Widget
     */
    public boolean ismIsVehicleOpened() {
        return mIsVehicleOpened;
    }

    public void setmIsVehicleOpened(boolean mIsVehicleOpened) {
        this.mIsVehicleOpened = mIsVehicleOpened;
    }

    /**
     * @brief To get the boolean value of is Open From Vehicle
     * @return boolean value of Open From Vehicle
     */
    public boolean ismIsOpenFromVehicle() {
        return mIsOpenFromVehicle;
    }

    public void setmIsOpenFromVehicle(boolean mIsOpenFromVehicle) {
        this.mIsOpenFromVehicle = mIsOpenFromVehicle;
    }

    /**
     * @brief To get the boolean value of Load Trip List extra value
     * @return boolean value of Open From Vehicle
     */
    public boolean getmLoadTripListExtraValue() {
        return mLoadTripListExtraValue;
    }

    public void setmLoadTripListExtraValue(boolean mLoadTripListExtraValue) {
        this.mLoadTripListExtraValue = mLoadTripListExtraValue;
    }

    /**
     * @brief To get the boolean value of Load Trip List extra value
     * @return boolean value of Open From Vehicle
     */
    public int getmLoadTripSettingExtraValu() {
        return mLoadTripSettingExtraValu;
    }

    public void setmLoadTripSettingExtraValu(int mLoadTripSettingExtraValu) {
        this.mLoadTripSettingExtraValu = mLoadTripSettingExtraValu;
    }

    /**
     * @brief To get the boolean value of Clock Settings Selected
     * @return boolean value of Clock Settings Selected
     */
    public boolean getmIsClockSettingsSelected() {
        return mIsClockSettingsSelected;
    }

    public void setmIsClockSettingsSelected(boolean mIsClockSettingsSelected) {
        this.mIsClockSettingsSelected = mIsClockSettingsSelected;
    }

    public static Data getInstance() {
        return DATA_INSTANCE;
    }

    /**
     * @brief To get the integer value of Index
     * @return integer value of index
     */
    public int getmIndex() {
        return mIndex;
    }

    public void setmIndex(int mIndex) {
        this.mIndex = mIndex;
    }

    /**
     * @brief To get the boolean value of Handle External Knob Increment Decrement
     * @return boolean value of Handle External Knob Increment Decrement
     */
    public boolean ismHandleExternalKnobIncrementDecrement() {
        return mHandleExternalKnobIncrementDecrement;
    }

    public void setmHandleExternalKnobIncrementDecrement(boolean mHandleExternalKnobIncrementDecrement) {
        this.mHandleExternalKnobIncrementDecrement = mHandleExternalKnobIncrementDecrement;
    }

    /**
     * @brief To get the integer value of Vehicle Setting List Index
     * @return integer value of VehicleSettingListIndex
     */
    public int getmVehicleSettingListIndex() {
        return mVehicleSettingListIndex;
    }

    public void setmVehicleSettingListIndex(int mVehicleSettingListIndex) {
        this.mVehicleSettingListIndex = mVehicleSettingListIndex;
    }

    /**
     * @brief To get the integer value of Vehicle Setting List Top
     * @return integer value of VehicleSettingListIndex
     */
    public int getmVehicleSettingListTop() {
        return mVehicleSettingListTop;
    }

    public void setmVehicleSettingListTop(int mVehicleSettingListTop) {
        this.mVehicleSettingListTop = mVehicleSettingListTop;
    }

    /**
     * @brief To get the integer value of Vehicle Setting List Picked position
     * @return integer value of Vehicle Setting List Picked position
     */
    public int getmVehicleSettingListPickedPosition() {
        return mVehicleSettingListPickedPosition;
    }

    public void setmVehicleSettingListPickedPosition(int mVehicleSettingListPickedPosition) {
        this.mVehicleSettingListPickedPosition = mVehicleSettingListPickedPosition;
    }

    /**
     * @brief To get the integer value of Vehicle Setting Timeout Position Id
     * @return integer value of Vehicle Setting Timeout Position Id
     */
    public int getmVehicleSettingsTimeoutPositionId() {
        return mVehicleSettingsTimeoutPositionId;
    }

    public void setmVehicleSettingsTimeoutPositionId(int mVehicleSettingsTimeoutPositionId) {
        this.mVehicleSettingsTimeoutPositionId = mVehicleSettingsTimeoutPositionId;
    }

    /**
     * @brief To get the integer value of External Key Ref For Settings ListAdapter
     * @return External key ref for setting list adapter
     */
    public IExternalKeyEvent getmExternalKeyRefForSettingsListAdapter() {
        return mExternalKeyRefForSettingsListAdapter;
    }

    public void setmExternalKeyRefForSettingsListAdapter(IExternalKeyEvent mExternalKeyRefForSettingsListAdapter) {
        this.mExternalKeyRefForSettingsListAdapter = mExternalKeyRefForSettingsListAdapter;
    }

    public boolean ismVehicleSettingDetailsBackPressed() {
        return mVehicleSettingDetailsBackPressed;
    }

    public void setmVehicleSettingDetailsBackPressed(boolean mVehicleSettingDetailsBackPressed) {
        this.mVehicleSettingDetailsBackPressed = mVehicleSettingDetailsBackPressed;
    }

    public IExternalKeyEvent getmVehicleSettingDetailsExternalKeyRefForToggle() {
        return mVehicleSettingDetailsExternalKeyRefForToggle;
    }

    public void setmVehicleSettingDetailsExternalKeyRefForToggle(
            IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForToggle) {
        this.mVehicleSettingDetailsExternalKeyRefForToggle = mVehicleSettingDetailsExternalKeyRefForToggle;
    }

    public IExternalKeyEvent getmVehicleSettingDetailsExternalKeyRefForMultiTextToggle() {
        return mVehicleSettingDetailsExternalKeyRefForMultiTextToggle;
    }

    public void setmVehicleSettingDetailsExternalKeyRefForMultiTextToggle(
            IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForMultiTextToggle) {
        this.mVehicleSettingDetailsExternalKeyRefForMultiTextToggle
                = mVehicleSettingDetailsExternalKeyRefForMultiTextToggle;
    }

    public IExternalKeyEvent getmVehicleSettingDetailsExternalKeyRefForSelector() {
        return mVehicleSettingDetailsExternalKeyRefForSelector;
    }

    public void setmVehicleSettingDetailsExternalKeyRefForSelector(
            IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForSelector) {
        this.mVehicleSettingDetailsExternalKeyRefForSelector
                = mVehicleSettingDetailsExternalKeyRefForSelector;
    }

    public IExternalKeyEvent getmVehicleSettingDetailsExternalKeyRefForRadio() {
        return mVehicleSettingDetailsExternalKeyRefForRadio;
    }

    public void setmVehicleSettingDetailsExternalKeyRefForRadio(
            IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForRadio) {
        this.mVehicleSettingDetailsExternalKeyRefForRadio = mVehicleSettingDetailsExternalKeyRefForRadio;
    }

    public IExternalKeyEvent getmVehicleSettingDetailsExternalKeyRefForRadioTwoRows() {
        return mVehicleSettingDetailsExternalKeyRefForRadioTwoRows;
    }

    public void setmVehicleSettingDetailsExternalKeyRefForRadioTwoRows(
            IExternalKeyEvent mVehicleSettingDetailsExternalKeyRefForRadioTwoRows) {
        this.mVehicleSettingDetailsExternalKeyRefForRadioTwoRows
                = mVehicleSettingDetailsExternalKeyRefForRadioTwoRows;
    }

    public IExternalKeyEvent getmVehicleSettingDetailExternalKeyRefForArrow() {
        return mVehicleSettingDetailExternalKeyRefForArrow;
    }

    public void setmVehicleSettingDetailExternalKeyRefForArrow(
            IExternalKeyEvent mVehicleSettingDetailExternalKeyRefForArrow) {
        this.mVehicleSettingDetailExternalKeyRefForArrow
                = mVehicleSettingDetailExternalKeyRefForArrow;
    }

    public IExternalKeyEvent getmVehicleSettingDetailExternalKeyRefForSelect() {
        return mVehicleSettingDetailExternalKeyRefForSelect;
    }

    public void setmVehicleSettingDetailExternalKeyRefForSelect(
            IExternalKeyEvent mVehicleSettingDetailExternalKeyRefForSelect) {
        this.mVehicleSettingDetailExternalKeyRefForSelect
                = mVehicleSettingDetailExternalKeyRefForSelect;
    }

    public int getmVehicleTripDetailContainerPickedPosition() {
        return mVehicleTripDetailContainerPickedPosition;
    }

    public void setmVehicleTripDetailContainerPickedPosition(
            int mVehicleTripDetailContainerPickedPosition) {
        this.mVehicleTripDetailContainerPickedPosition = mVehicleTripDetailContainerPickedPosition;
    }

    public int getmVehicleTripDetailPickedPosition() {
        return mVehicleTripDetailPickedPosition;
    }

    public void setmVehicleTripDetailPickedPosition(int mVehicleTripDetailPickedPosition) {
        this.mVehicleTripDetailPickedPosition = mVehicleTripDetailPickedPosition;
    }

    public int getmVehicleTripListPickedPosition() {
        return mVehicleTripListPickedPosition;
    }

    public void setmVehicleTripListPickedPosition(int mVehicleTripListPickedPosition) {
        this.mVehicleTripListPickedPosition = mVehicleTripListPickedPosition;
    }

    public List<Integer> getmVehicleSettingsDetailsPickedPositions() {
        List<Integer> vehicleSettingsPickedPosition = mVehicleSettingsDetailsPickedPositions;
        return vehicleSettingsPickedPosition;
    }


    /**
     * @brief set mVehicleSettingsDetails Picked Positions
     */
    public void setmVehicleSettingsDetailsPickedPositions(List<Integer> mVehicleSettingsDetailsPickedPositions) {
        TraceLog.entryLog();
        if (mVehicleSettingsDetailsPickedPositions != null) {
            this.mVehicleSettingsDetailsPickedPositions
                    = new ArrayList<>(mVehicleSettingsDetailsPickedPositions);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief get Vehicle Settings Detail Lists Picked Positions
     */
    public List<Integer> getmVehicleSettingsDetailListsPickedPositions() {
        List<Integer> vehicleSettingListsPickedPosition = mVehicleSettingsDetailListsPickedPositions;
        return vehicleSettingListsPickedPosition;
    }

    /**
     * @brief set Vehicle SettingsDetailLists Picked Positions
     */
    public void setmVehicleSettingsDetailListsPickedPositions(
            List<Integer> mVehicleSettingsDetailListsPickedPositions) {
        TraceLog.entryLog();
        if (mVehicleSettingsDetailListsPickedPositions != null) {
            this.mVehicleSettingsDetailListsPickedPositions
                    = new ArrayList<>(mVehicleSettingsDetailListsPickedPositions);
        }
        TraceLog.exitLog();
    }

    public int getmDriverDistractionStatus() {
        return mDriverDistractionStatus;
    }

    public void setmDriverDistractionStatus(int mDriverDistractionStatus) {
        this.mDriverDistractionStatus = mDriverDistractionStatus;
    }

    public boolean ismTripLoadStatus() {
        return mTripLoadStatus;
    }

    public void setmTripLoadStatus(boolean mTripLoadStatus) {
        this.mTripLoadStatus = mTripLoadStatus;
    }

    public boolean ismLoadEvTab() {
        return mLoadEvTab;
    }

    public void setmLoadEvTab(boolean mLoadEvTab) {
        this.mLoadEvTab = mLoadEvTab;
    }

    public int getIndexAudioSettingsPortraitListFragment() {
        return mIndexAudioSettingsPortraitListFragment;
    }

    public void setIndexAudioSettingsPortraitListFragment(int sIndex) {
        this.mIndexAudioSettingsPortraitListFragment = sIndex;
    }

    public int getmTopAudioSettingsPortraitListFragment() {
        return mTopAudioSettingsPortraitListFragment;
    }

    public void setmTopAudioSettingsPortraitListFragment(int mTopAudioSettingsPortraitListFragment) {
        this.mTopAudioSettingsPortraitListFragment = mTopAudioSettingsPortraitListFragment;
    }

    public int getmPickedPositionAudioSettingsPortraitragment() {
        return mPickedPositionAudioSettingsPortraitragment;
    }

    public void setmPickedPositionAudioSettingsPortraitragment(int mPickedPositionAudioSettingsPortraitragment) {
        this.mPickedPositionAudioSettingsPortraitragment = mPickedPositionAudioSettingsPortraitragment;
    }

    public IExternalKeyEvent getmExternalKeyRefrAudioSettingsPortraitFragment() {
        return mExternalKeyRefrAudioSettingsPortraitFragment;
    }

    public void setmExternalKeyRefrAudioSettingsPortraitFragment(
            IExternalKeyEvent mExternalKeyRefrAudioSettingsPortraitFragment) {
        this.mExternalKeyRefrAudioSettingsPortraitFragment = mExternalKeyRefrAudioSettingsPortraitFragment;
    }

    /**
     * @brief To get bankscroller index after module switch
     * @return Integer value of bankscroller index
     */
    public int getmSelectedSettingIndex() {
        return mSelectedSettingIndex;
    }

    /**
     * @brief To set the bankscroller index before module switch
     */
    public void setmSelectedSettingIndex(int selectedSettingIndex) {
        this.mSelectedSettingIndex = selectedSettingIndex;
    }

    /**
     * @brief : this method is uded to get the selected tab index.
     * @return : Integer value.
     */
    public int getmTabPosition() {
        return mTabPosition;
    }

    /**
     * @brief : This method is used to set selected tab index.
     * @param mTabPosition : Integer value for position
     */
    public void setmTabPosition(int mTabPosition) {
        this.mTabPosition = mTabPosition;
    }

    /**
     * @brief : This method is used to get the bank scroller position.
     * @return : Integer value.
     */
    public int getBankScrollerPosition() {
        return mBankScrollerPosition;
    }

    /**
     * @brief : This method is used to set bank scroller position.
     * @param bankScrollerPosition : Integer value.
     */
    public void setBankScrollerPosition(int bankScrollerPosition) {
        this.mBankScrollerPosition = bankScrollerPosition;
    }

    /**
     * @brief : This method is used to get user selected bank scroller position.
     * @return : Integer value.
     */
    public int getUserSelectedBankScrollerPosition() {
        return mUserSelectedBankScrollerPosition;
    }

    /**
     * @brief : This method is used to set user selected bank scroller position.
     * @param userSelectedBankScrollerPosition : Integer value.
     */
    public void setUserSelectedBankScrollerPosition(int userSelectedBankScrollerPosition) {
        this.mUserSelectedBankScrollerPosition = userSelectedBankScrollerPosition;
    }

    /**
     * @brief : This method is used to get the selected tab position.
     * @return : Integer Value.
     */
    public int getSelectedTabPosition() {
        return mSelectedTabPosition;
    }

    /**
     * @brief : This method is used to set the selected tab position.
     * @param selectedTabPosition : Integer value.
     */
    public void setSelectedTabPosition(int selectedTabPosition) {
        this.mSelectedTabPosition = selectedTabPosition;
    }

    /**
     * @brief To get activity resume status
     * @return boolean value of resume status
     */
    public boolean getmIsVehicleResumed() {
        return mIsVehicleResumed;
    }

    /**
     * @brief To set activity resume status
     */
    public void setmIsVehicleResumed(boolean mIsVehicleResumed) {
        this.mIsVehicleResumed = mIsVehicleResumed;
    }

    /**
     * @brief To get popup displaying status
     * @return boolean value of displaying status
     */
    public boolean getShortcutDdPopup() {
        return mDdPopupDisplaying;
    }

    /**
     * @brief To set popup displaying status
     */
    public void setShortcutDdPopup(boolean mDdPopupDisplaying) {
        this.mDdPopupDisplaying = mDdPopupDisplaying;
    }

    /**
     * @brief To get popup displaying Resumed status
     * @return boolean value of displaying Resumed status
     */
    public boolean getShortcutDdResumed() {
        return mShortcutDdResumed;
    }

    /**
     * @brief To set popup displaying Resumed status
     */
    public void setShortcutDdResumed(boolean mShortcutDdResumed) {
        this.mShortcutDdResumed = mShortcutDdResumed;
    }

    /**
     * @brief To get popup displaying Resumed status
     * @return boolean value of displaying Resumed status
     */
    public boolean getStfaDdResumed() {
        return mStfaDdResumed;
    }

    /**
     * @brief To set popup displaying Resumed status
     */
    public void setStfaDdResumed(boolean stfaDdResumed) {
        this.mStfaDdResumed = stfaDdResumed;
    }

    /**
     * @brief : This method is used to identify whether theme mode is changed or not.
     * @return : Boolean value.
     */
    public Boolean getIsThemeModeChanged() {
        return mIsThemeModeChanged;
    }

    /**
     * @brief : This method is used to set Theme mode changed value.
     * @param isThemeModeChanged : Boolean value.
     */
    public void setIsThemeModeChanged(Boolean isThemeModeChanged) {
        this.mIsThemeModeChanged = isThemeModeChanged;
    }

    /**
     * @brief To get last activity name
     * @return String value of package name
     */
    public String getLastActivityName() {
        return mLastActivityName;
    }

    /**
     * @brief To set lastactivity name
     */
    public void setLastActivityName(String packageName) {
        this.mLastActivityName = packageName;
    }

    /**
     * @brief: method to get top activity name
     * @return String value of package name
     */
    public String getTopActivityName() {
        return mTopActivityName;
    }

    /**
     * @brief: method to set lop activity name
     */
    public void setTopActivityName(String packageName) {
        this.mTopActivityName = packageName;
    }

    /**
     * @brief: Method to get current top activity name. To handle Show_Ign_Popup in other module.
     * @return String value of package name.
     */
    public String getCurrentTopActivityName() {
        return mCurrentTopActivityName;
    }

    /**
     * @brief: Method to set current top activity name. To handle Show_Ign_Popup in other module.
     * @param packageName : Package name.
     */
    public void setCurrentTopActivityName(String packageName) {
        this.mCurrentTopActivityName = packageName;
    }

    /**
     * @brief To get last ign status
     * @return Integer value of last ign status
     */
    public int getLastIgnStatus() {
        return mLastIgnStatus;
    }

    /**
     * @brief To set last ign status
     */
    public void setLastIgnStatus(int lastIgnStatus) {
        this.mLastIgnStatus = lastIgnStatus;
    }

    /**
     * @brief To get language change status
     * @return boolean value of language status
     */
    public boolean getLanguageUpdated() {
        return mIsLanguageUpdated;
    }

    /**
     * @brief To set language change status
     */
    public void setLanguageUpdated(boolean isLanguageChanged) {
        this.mIsLanguageUpdated = isLanguageChanged;
    }

    /**
     * @brief To get observer status
     * @return boolean value of status
     */
    public boolean getContainerFragObserver() {
        return mIsContainerFragObserved;
    }

    /**
     * @brief To set status
     */
    public void setContainerFragObserver(boolean isLanguageChanged) {
        this.mIsContainerFragObserved = isLanguageChanged;
    }

    /**
     * @brief To get observer status
     * @return boolean value of status
     */
    public boolean getFragStopObserver() {
        return mIsFragStopObserved;
    }

    /**
     * @brief To set status
     */
    public void setFragStopObserver(boolean mIsFragStopObserved) {
        this.mIsFragStopObserved = mIsFragStopObserved;
    }

    /**
     * @brief : This method is used to set the value of SVC settings page load status.
     * @param status : boolean value
     */
    public void setLoadSvcSettingsPage(boolean status) {
        mIsLoadSvcSettingsPage = status;
    }

    /**
     * @brief : This method is used to return whether SVC settings page need to launch or not.
     * @return : boolean value that return the status.
     */
    public boolean getLoadSvcSettingsPage() {
        return mIsLoadSvcSettingsPage;
    }


    /**
     * @brief : This method is used to return whether Back Button is Pressed or not.
     * @return : boolean value that return the Button Press.
     */
    public boolean ismBackButtonPress() {
        return mIsBackButtonPressed;
    }

    /**
     * @brief : This method is used to set the value of Back Button is Pressed or not.
     * @param isBackButtonPressed : boolean value.
     */
    public void setmBackButtonPress(boolean isBackButtonPressed) {
        this.mIsBackButtonPressed = isBackButtonPressed;
    }


    /**
     * @brief Method to get the vehicle to other app navigation status
     * @return boolean value of status
     */
    public boolean getMovedOtherApps() {
        return mIsMovedOtherApps;
    }

    /**
     * @brief Method to get the vehicle to other app navigation status
     */
    public void setmIsMovedOtherApps(boolean mIsMovedOtherApps) {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MOVED_FROM_OTHER_APPS,
                "DATA setmIsMovedOtherApps " + " mIsMovedOtherApps : "
                        + mIsMovedOtherApps);
        this.mIsMovedOtherApps = mIsMovedOtherApps;
    }

    /**
     * @brief : Method to get the status of opening installed apps
     * @return : boolean value of status
     */
    public boolean getIsInstalledAppsOpen() {
        return mIsInstalledAppsOpen;
    }

    /**
     * @brief : Method to set status of opening installed apps
     * @param mIsInstalledAppsOpen : boolean value
     */
    public void setmIsInstalledAppsOpen(boolean mIsInstalledAppsOpen) {
        this.mIsInstalledAppsOpen = mIsInstalledAppsOpen;
    }

    /**
     * @biref : This method is used to determine whether selected  tab settings or not.
     * @return : boolean value.
     */
    public boolean isSelectedSettingsTab() {
        return mIsSelectedSettingsTab;
    }

    /**
     * @brief : This method is used to set the tab selected boolean value.
     * @param mIsSelectedSettingsTab : boolean value.
     */
    public void setSelectedSettingsTab(boolean mIsSelectedSettingsTab) {
        this.mIsSelectedSettingsTab = mIsSelectedSettingsTab;
    }

    /**
     * @brief Method to get the vehicle driver distraction status
     * @return boolean value of status
     */
    public boolean getDriverDistraction() {
        return mIsDriverDistraction;
    }

    /**
     * @brief Method to get the status of driver distraction when vehicle in motion.
     */

    public void setDriverDistraction(boolean driverDistraction) {
        Log.d("CONTROLSHORTCUT", "DATA setDriverDistraction "
                + " driverDistraction : " + driverDistraction);
        this.mIsDriverDistraction = driverDistraction;
    }

    /**
     * @brief Method to get the ev tab availability
     * @return boolean value of status
     */
    public boolean getEvTabAvailable() {
        return mIsEvTabAvailable;
    }

    /**
     * @brief Method to get the status of ev tab availability.
     * @param isEvTabAvailable : value of status
     */
    public void setEvTabAvailable(boolean isEvTabAvailable) {
        this.mIsEvTabAvailable = isEvTabAvailable;
    }

    /**
     * @brief Method to get the vehicle driver distraction status
     * @return boolean value of status
     */
    public boolean getDriverDistractionStatus() {
        return mIsDriverDistractionStatus;
    }

    /**
     * @brief Method to get the status of driver distraction.
     */

    public void setDriverDistractionStatus(boolean driverDistractionStatus) {
        Log.d("CONTROLSHORTCUT", "DATA setDriverDistractionStatus "
                + " driverDistraction : " + driverDistractionStatus);
        this.mIsDriverDistractionStatus = driverDistractionStatus;
    }

    /**
     * @brief Method to get the status of ev tab availability.
     */
    public boolean getmIsAudioSettingClosed() {
        return mIsAudioSettingClosed;
    }

    /**
     * @brief Method to get the status of ev tab availability.
     * @param  mIsAudioSettingClosed : value of status
     */
    public void setmIsAudioSettingClosed(boolean mIsAudioSettingClosed) {
        this.mIsAudioSettingClosed = mIsAudioSettingClosed;
    }

    /**
     * @brief Method to get the status of Return From Audio Settings.
     */
    public boolean getmIsReturnFromAudio() {
        return mIsReturnFromAudio;
    }

    /**
     * @brief Method to set the status of Return From Audio Settings.
     * @param  mIsReturnFromAudio : value of status
     */
    public void setmIsReturnFromAudio(boolean mIsReturnFromAudio) {
        this.mIsReturnFromAudio = mIsReturnFromAudio;
    }

    /**
     * @brief Method to get the status of back pressed from SecondIndex.
     * @return boolean value of status
     */
    public boolean getmIsBackPressed() {
        return mIsBackPressed;
    }

    /**
     * @brief Method to get the status of back pressed from SecondIndex.
     * @param  isBackPressed : value of status
     */
    public void setmIsBackPressed(boolean isBackPressed) {
        this.mIsBackPressed = isBackPressed;
    }

    /**
     * @brief Method to get Picked Positions.
     */
    public List<Integer> getmPickedPositions() {
        return mPickedPositions;
    }

    /**
     * @brief Method to get setting list selected position.
     * @return Value of Last Picked Position.
     */
    public List<Integer> getSelectedPositions() {
        return new ArrayList<>(mSelectedPositionList);
    }

    /**
     * @brief Method to add Picked Positions.
     * @param index : value of status
     */
    public void addmPickedPositions(int index) {
        this.mPickedPositions.add(index);
    }

    /**
     * @brief Method to add setting list selected position.
     * @param index : Index of selected item.
     */
    public void addSelectedPositions(int index) {
        this.mSelectedPositionList.add(index);
    }

    /**
     * @brief Method to remove Picked Positions.
     * @param  index : value of status
     */
    public void removemPickedPositions(int index) {
        this.mPickedPositions.remove(index);
    }

    /**
     * @brief Method to remove setting list selected position.
     * @param index : Index of selected item.
     */
    public void removeSelectedPositions(int index) {
        this.mSelectedPositionList.remove(index);
    }

    /**
     * @brief Method to clear Picked Positions.
     */
    public void clearmPickedPositions() {
        this.mPickedPositions.clear();
    }

    /**
     * @brief Method to clear setting list selected position.
     */
    public void clearSelectedPositions() {
        this.mSelectedPositionList.clear();
    }

    /**
     * @brief Method to get the status of external key press.
     */
    public boolean getmIsExternalKeyPress() {
        return mIsExternalKeyPress;
    }

    /**
     * @brief Method to set the status of external key press.
     * @param  mIsExternalKeyPress : value of status
     */
    public void setmIsExternalKeyPress(boolean mIsExternalKeyPress) {
        this.mIsExternalKeyPress = mIsExternalKeyPress;
    }

    /**
     * @brief Method to get the status of Return From Popup.
     */
    public boolean getmIsReturnFromPopup() {
        return mIsReturnFromPopup;
    }

    /**
     * @brief Method to set the status of Return From Popup.
     * @param  mIsReturnFromPopup : value of status
     */
    public void setmIsReturnFromPopup(boolean mIsReturnFromPopup) {
        this.mIsReturnFromPopup = mIsReturnFromPopup;
    }

    /**
     * @brief Method to set the Trailer Open Status.
     * @param trailerOpened : value of Trailer Open Status
     */
    public void setTrailerSettingOpened(boolean trailerOpened) {
        mIsTrailerOpened = trailerOpened;
    }

    /**
     * @brief Method to get the Trailer Open Status.
     */
    public boolean getTrailerSettingOpened() {
        return mIsTrailerOpened;
    }
}
