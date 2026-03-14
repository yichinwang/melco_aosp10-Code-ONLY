/**
 * @file        HiddenAbcJumpManager.java
 * @brief       Common class used to handle HiddenAbcJump in contact list showing fragments
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      SAJI S A
 */

package com.mitsubishielectric.ahu.app.phone.common;

import static com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.ABC_MODE_DEACTIVE_TIMER;
import static com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.DEFAULT_HIDDEN_ABC_JUMP_CONTATCT_ITEMS;
import static com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.KNOBCOUNT_THRESHOLD_TO_HIDDENABCJUMP_PER_SEC;
import static com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.KNOB_CHECK_TIMER;

import android.util.Log;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IHiddenAbcJumpListener;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief common class used to handle HiddenAbcJump in contact list showing fragments
 */
public class HiddenAbcJumpManager {

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Keep the abcChar list returned from service.
     */
    private List<AbcSectionIndex> mAbcSectionIndexList = null;

    /**
     * Variable to store the tune knob rotate check timer
     */
    private Timer mKnobRotateCheckTimer = null;

    /**
     * Variable to store the count of tune knob turns
     */
    private int mKnobSkipCount = PhoneHmiConstants.DEFAULT_INDEX_ZERO;

    /**
     * Variable to store the hidden-ABC-jump mode timer
     */
    private Timer mAbcJumpModeActiveTimer = null;

    /**
     * Variable to check the status of hidden-ABC-jump mode
     */
    private boolean mHiddenAbcJumpMode = false;

    /**
     * Interface used for the communication from HiddenAbcJumpManager to ContactList showing fragments
     */
    private IHiddenAbcJumpListener mHiddenAbcJumpListener;

    /**
     * Variable to store  the next abc jump position list item
     */
    private int mNextAbcJumpPosition = PhoneHmiConstants.INVALID_POSITION;
    /**
     * Variable to store  the position in index list
     */
    private int mPositionInIndexList = PhoneHmiConstants.INVALID_POSITION;

    /**
     * @brief Constructor of PhoneShortcutManager.
     * @param hiddenAbcJumpListener : instance of IHiddenAbcJumpListener.
     */
    public HiddenAbcJumpManager(IHiddenAbcJumpListener hiddenAbcJumpListener) {
        TraceLog.entryLog();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mHiddenAbcJumpListener = hiddenAbcJumpListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check  whether abc jump feature is available or not.
     * @param screenId : represents the current screen id.
     * @param deviceId : represents the active device information.
     * @param mainContactItems : represents the count of main contact items.
     * @return boolean : It returns true if HiddenABCJump feature is available.
     */
    public boolean isHiddenAbcJumpAvailable(int screenId, String deviceId, int mainContactItems) {
        //from here we can disable the Hidden ABC jump feature for
        //specific variant /screens/with effect of certain conditions.
        TraceLog.entryLog();
        boolean isAvailable;
        mAbcSectionIndexList = mPhoneBookPresenter.getAbcSectionIndex(deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mAbcSectionIndexList  : " + mAbcSectionIndexList.toString());
        if (screenId != PhoneHmiConstants.SCREEN_ID_SEARCH_RESULT
                && mainContactItems >= DEFAULT_HIDDEN_ABC_JUMP_CONTATCT_ITEMS
                && !mAbcSectionIndexList.isEmpty()
                && (mPhoneBookPresenter.getCountryCode() != PhoneHmiConstants.CountryCode.JAPAN)) {
            //hidden abc jump feature not available for japan country moreover it will
            //available only if the total contact list item count is atleast 40.
            isAvailable = true;
        } else {
            isAvailable = false;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isHiddenAbcJumpAvailable  : " + isAvailable);
        sLogUtility.info(PhoneHmiLogIds.IS_ABC_JUMP_AVAILABLE, isAvailable);
        TraceLog.exitLog();
        return isAvailable;
    }

    /**
     * @brief If HiddenAbcJump feature is available then this Method is used
     *        to check is there any need to enable  ABC jump mode at specfic contact position.
     * @param position : current selected list element / firstCompletely
     *                 visible list element /lastcompletely visible list element position
     * @param isDown : represent tune nobe turned to down or not
     * @param deviceId : represents the active device information
     * @param phoneBookFavoritesCount : represents the number of list
     *                                elements just before the first main contact element
     * @return boolean : true if need to enable the hidden ABC jump mode
     */
    public boolean isNeedToEnableAbcJumpMode(int position, boolean isDown,
                                             String deviceId, int phoneBookFavoritesCount) {
        //here we ensure succeeding  contact items of current list position contains
        //the ABC index list characters (for tune nobe right).OR the preceeding  contact items of
        //current list position contains the ABC index list characters.(for tune nobe left) OR
        //If the current position is at first ABC index cahracter's first contact OR last
        //ABC index charcter's first contact
        //then only we need to enable hidden ABC jump mode.
        TraceLog.entryLog();
        boolean isEnable;
        mAbcSectionIndexList = mPhoneBookPresenter.getAbcSectionIndex(deviceId);
        // first ABC index cahracter's first contact position in contact lsit
        int startPosition = mAbcSectionIndexList.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                .getIndex() + phoneBookFavoritesCount;
        // last ABC index cahracter's first contact position in contatc list
        int endPosition = mAbcSectionIndexList.get(mAbcSectionIndexList.size()
                - PhoneHmiConstants.DEFAULT_INDEX_ONE).getIndex() + phoneBookFavoritesCount;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "EnableAbcJumpMode params : "
                + Arrays.toString(new Integer[]{position, startPosition, endPosition, phoneBookFavoritesCount
                }));
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "tune nobe scrolling down : " + isDown);
        sLogUtility.info(PhoneHmiLogIds.ENABLE_ABC_JUMP_MODE_PARAMS,
                new Integer[]{position, startPosition, endPosition, phoneBookFavoritesCount});
        if (isDown) {
            //check the succeeding contacts  of the current position
            //contains the ABC index list characters (for tune nobe right).
            isEnable = (endPosition >= position);
        } else {
            //check the preceeding contacts  of the current position
            //contains the ABC index list characters (for tune nobe left).
            isEnable = (position >= startPosition);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "EnableAbcJumpMode : " + isEnable);
        sLogUtility.info(PhoneHmiLogIds.ABC_JUMP_MODE_ENABLE_STATUS, isEnable);
        TraceLog.exitLog();
        return isEnable;
    }

    /**
     * @brief Method used to find the next Hidden ABC jump index.
     * @param isdown : Represent tune nobe turned direction (isdown true for scrolling right).
     * @param stepSize : Rotated step size of tune knob.
     * @param deviceId : represents the active device information
     * @param phonebookFavoritesCount : represents the number of list
     *                                elements just before the first main contact element
     * @param selectedItemPosition : represents the number of list elements just before
     *                             the first main contact element
     * @param adapter : Instance of Contact listing adapter
     * @return int : returns the final list element position for tune nobe highlighting.
     */
    public int getHiddenAbcJumpIndex(boolean isdown, int stepSize, String deviceId,
                                     int phonebookFavoritesCount, int selectedItemPosition,
                                     RecyclerView.Adapter adapter) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Tune nobe scrolling down  : "
                + isdown + " deviceId : " + deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "HiddenAbcJumpIndex params : "
                + Arrays.toString(new Integer[]{stepSize, phonebookFavoritesCount, selectedItemPosition}));
        sLogUtility.info(PhoneHmiLogIds.HIDDEN_ABC_JUMP_MODE_INDEX_PARAMS,
                new Integer[]{stepSize, phonebookFavoritesCount, selectedItemPosition});
        mNextAbcJumpPosition = PhoneHmiConstants.INVALID_POSITION;
        mPositionInIndexList = PhoneHmiConstants.INVALID_POSITION;
        mAbcSectionIndexList = mPhoneBookPresenter.getAbcSectionIndex(deviceId);
        //first ABC index cahracter's first contact position in contact list
        int mainContactStartPosition = mAbcSectionIndexList
                .get(PhoneHmiConstants.DEFAULT_INDEX_ZERO).getIndex() + phonebookFavoritesCount;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mainContactStartPosition : " + mainContactStartPosition);
        if (isdown && (selectedItemPosition < mainContactStartPosition)) {
            findNextIndexForScrollDown(stepSize, phonebookFavoritesCount);
        }
        if (mNextAbcJumpPosition == PhoneHmiConstants.INVALID_POSITION) {
            findNextIndexFromIndexList(isdown, stepSize, phonebookFavoritesCount, selectedItemPosition, adapter);
        }
        if (mNextAbcJumpPosition == PhoneHmiConstants.INVALID_POSITION && !isdown) {
            findNextIndexForScrollUp(stepSize, selectedItemPosition, phonebookFavoritesCount,
                    mainContactStartPosition, adapter);
        }
        if (mNextAbcJumpPosition == PhoneHmiConstants.INVALID_POSITION) {
            //the sorted contact list is not correct
            mNextAbcJumpPosition = selectedItemPosition;
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Index not found ");
            sLogUtility.warn(PhoneHmiLogIds.INDEX_NOT_FOUND);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Latest position in index list : " + mPositionInIndexList);
            sLogUtility.info(PhoneHmiLogIds.POSITION_IN_INDEX_LIST, mPositionInIndexList);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "NextAbcJumpPosition : " + mNextAbcJumpPosition);
            sLogUtility.info(PhoneHmiLogIds.NEXT_ABC_JUMP_POSITION, mNextAbcJumpPosition);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "NextAbcJumpCharacter : "
                            + mAbcSectionIndexList.get(mPositionInIndexList).getCharacter());
            sLogUtility.info(PhoneHmiLogIds.NEXT_ABC_JUMP_CHARACTER,
                    mAbcSectionIndexList.get(mPositionInIndexList).getCharacter());
        }
        return mNextAbcJumpPosition;
    }

    /**
     * @brief Method used to start ABC jump mode and get corrected stepSize.
     * @param stepSize : Rotated step size of tune knob..
     * @param isDown : Represent tune nobe turned to down or not.
     * @return int : step size for Hidden ABC jump.
     */
    public int getAbcJumpModeAppliedStepSize(int stepSize, boolean isDown, String deviceId,
                                             int selectedPosition, int phoneBookFavoritesCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Tune nobe scrolling down  : "
                + isDown + " deviceId : " + deviceId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "AbcJumpModeAppliedStepSize params : "
                + Arrays.toString(new Integer[]{stepSize, selectedPosition, phoneBookFavoritesCount}));
        sLogUtility.info(PhoneHmiLogIds.HIDDEN_ABC_JUMP_APPLIED_STEP_SIZE_PARAMS,
                new Integer[]{stepSize, selectedPosition, phoneBookFavoritesCount});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mHiddenAbcJumpMode  : " + mHiddenAbcJumpMode);
        mAbcSectionIndexList = mPhoneBookPresenter.getAbcSectionIndex(deviceId);
        int startPosition = mAbcSectionIndexList.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                .getIndex() + phoneBookFavoritesCount;
        int endPosition = mAbcSectionIndexList
                .get(mAbcSectionIndexList.size() - PhoneHmiConstants.DEFAULT_INDEX_ONE)
                .getIndex() + phoneBookFavoritesCount;
        //check hidden ABC jump mode is active or not
        if (!mHiddenAbcJumpMode && (isDown ? (selectedPosition != endPosition)
                : (selectedPosition != startPosition))) {
            //if hidden ABC jump mode is not active start
            // mKnobRotateCheckTimer and which will end after one second .
            // once the timer stop clear the total tune nobe turning count.
            // This will ensure the mKnobSkipCount will hold and update the value for only one second .
            if (mKnobRotateCheckTimer == null) {
                mKnobRotateCheckTimer = new Timer();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "timer started");
                mKnobRotateCheckTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        mKnobSkipCount = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
                        mKnobRotateCheckTimer = null;
                    }
                }, KNOB_CHECK_TIMER);

            }
            //count the tune nobe total turning steps
            mKnobSkipCount += stepSize;
            //check the tune nobe total turning steps reached to 10 or greater
            if (mKnobSkipCount >= KNOBCOUNT_THRESHOLD_TO_HIDDENABCJUMP_PER_SEC) {
                int normalExecutableSteps = stepSize
                        - (mKnobSkipCount - KNOBCOUNT_THRESHOLD_TO_HIDDENABCJUMP_PER_SEC);
                //if total tune nobe turns greater than or equal to 10  then hidden
                //ABC jump mode need to activate, Before that find normalExecutableSteps
                //and  move those position in contact list first (up/down)
                //Then after return the remaining steps for  HiddenABC jump(up/down)
                if (isDown) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Execute steps down  : " + normalExecutableSteps);
                    sLogUtility.info(PhoneHmiLogIds.EXECUTE_STEPS_DOWN, normalExecutableSteps);
                    if (mHiddenAbcJumpListener != null) {
                        mHiddenAbcJumpListener.changeListItemPositionDown(normalExecutableSteps);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "mHiddenAbcJumpListener is null");
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Execute steps Up  : " + normalExecutableSteps);
                    sLogUtility.info(PhoneHmiLogIds.EXECUTE_STEPS_UP, normalExecutableSteps);
                    if (mHiddenAbcJumpListener != null) {
                        mHiddenAbcJumpListener.changeListItemPositionUp(normalExecutableSteps);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "mHiddenAbcJumpListener is null");
                    }
                }
                mHiddenAbcJumpMode = true;
                stepSize = mKnobSkipCount - KNOBCOUNT_THRESHOLD_TO_HIDDENABCJUMP_PER_SEC;
            }
        }
        //check if hidden ABC jump mode is  active then start/restart mAbcJumpModeActiveTimer
        //It will deactivate Hidden ABc jump mode after one second
        if (mHiddenAbcJumpMode) {
            if (mAbcJumpModeActiveTimer != null) {
                mAbcJumpModeActiveTimer.cancel();
            }
            mAbcJumpModeActiveTimer = new Timer();
            mAbcJumpModeActiveTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    mHiddenAbcJumpMode = false;
                    mAbcJumpModeActiveTimer = null;
                    //to stop showing letter pop up
                    mHiddenAbcJumpListener.notifyFastScrollFinished();

                }
            }, ABC_MODE_DEACTIVE_TIMER);

        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "step size after abcJumpMode applied  : " + stepSize);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mHiddenAbcJumpMode  : " + mHiddenAbcJumpMode);
        sLogUtility.info(PhoneHmiLogIds.HIDDEN_ABC_JUMP_APPLIED_STEP_SIZE, stepSize);
        TraceLog.exitLog();
        return stepSize;
    }

    /**
     * @brief Method used to find the hidde ABC jump status.
     * @return boolean : return current status.
     */
    public boolean getHiddenAbcJumpStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mHiddenAbcJumpMode;
    }

    /**
     * @brief Method used to find the next Hidden ABC jump when the current
     *        position is before the maincontact item and tune nobe turned to right.
     * @param stepSize : Rotated step size of tune knob.
     * @param phonebookFavoritesCount : represents the number of list
     *                                elements just before the first main contact element
     */
    private void findNextIndexForScrollDown(int stepSize, int phonebookFavoritesCount) {
        TraceLog.entryLog();
        //if tune nobe right, check the current position is before the first main contact item
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Current position is before the first main contact ");
        sLogUtility.info(PhoneHmiLogIds.POSITION_BEFORE_MAIN_CONTACT);
        mPositionInIndexList = (stepSize - PhoneHmiConstants.DEFAULT_INDEX_ONE);
        finalizePositionInIndexList(true, phonebookFavoritesCount);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to find the next Hidden ABC jump index from abc index list.
     * @param isdown : Represent tune nobe turned direction (isdown true for scrolling right).
     * @param stepSize : Rotated step size of tune knob.
     * @param phonebookFavoritesCount : represents the number of list
     *                                elements just before the first main contact element
     * @param selectedItemPosition : represents the number of list elements just before
     *                             the first main contact element
     * @param adapter : Instance of Contact listing adapter
     */
    private void findNextIndexFromIndexList(boolean isdown, int stepSize, int phonebookFavoritesCount,
                                            int selectedItemPosition, RecyclerView.Adapter adapter) {
        TraceLog.entryLog();
        // check the current position section name is available in ABC index list
        String textData = PhoneUtilities.getSectionName(selectedItemPosition, adapter);
        if (!textData.isEmpty()) {
            sLogUtility.info(PhoneHmiLogIds.CONTACT_LIST_FRAGMENT_ABC_JUMP_TO_STRING, textData);
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < mAbcSectionIndexList.size(); i++) {
                AbcSectionIndex abcSectionIndex = mAbcSectionIndexList.get(i);
                if (abcSectionIndex != null
                        && abcSectionIndex.getCharacter() != null
                        && abcSectionIndex.getCharacter().equals(textData)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Current position section name matched in index "
                                    + "list at : " + i);
                    sLogUtility.info(PhoneHmiLogIds.CURRENT_POSITION_SECTION_NAME_MATCHED,
                            "in index list at  :" + i);
                    if (isdown) {
                        //find the succeeding position in index list
                        mPositionInIndexList = i + stepSize;
                    } else {
                        //find the preceeding position in index list
                        mPositionInIndexList = i - stepSize;
                    }
                    finalizePositionInIndexList(isdown, phonebookFavoritesCount);
                    break;
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "textData is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to find the next Hidden ABC jump when the current position is after
     *        the last ABC index character's first contact and tune nobe turned to up
     * @param stepSize : Rotated step size of tune knob.
     * @param selectedItemPosition : represents the number of list elements just before
     *                             the first main contact element
     * @param phonebookFavoritesCount : represents the number of list
     *                                elements just before the first main contact element
     * @param mainContactStartPosition : first ABC index cahracter's first contact position in contact list
     * @param adapter : Instance of Contact listing adapter
     */
    private void findNextIndexForScrollUp(int stepSize, int selectedItemPosition, int phonebookFavoritesCount,
                                          int mainContactStartPosition, RecyclerView.Adapter adapter) {
        TraceLog.entryLog();
        // check section name of each main contact is matching  in ABC index list
        // from just before the  current position to main contact start position
        int startPosition = selectedItemPosition - PhoneHmiConstants.DEFAULT_INDEX_ONE;
        for (int i = startPosition; i >= mainContactStartPosition; i--) {
            String data = PhoneUtilities.getSectionName(i, adapter);
            for (int j = PhoneHmiConstants.DEFAULT_INDEX_ZERO; j < mAbcSectionIndexList.size(); j++) {
                AbcSectionIndex abcSectionIndex = mAbcSectionIndexList.get(j);
                if (abcSectionIndex != null
                        && abcSectionIndex.getCharacter() != null
                        && abcSectionIndex.getCharacter().equals(data)
                        && (!data.equals(PhoneUtilities.getSectionName(selectedItemPosition, adapter)))) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "section name matched");
                    sLogUtility.info(PhoneHmiLogIds.SECTION_NAME_MATCHED);
                    mPositionInIndexList = j - (stepSize - PhoneHmiConstants.DEFAULT_INDEX_ONE);
                    finalizePositionInIndexList(false, phonebookFavoritesCount);
                    break;
                }
            }
            if (mNextAbcJumpPosition != PhoneHmiConstants.INVALID_POSITION) {
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to finalize the position in index list to avoid index bound scenarios.
     * @param isdown : Represent tune nobe turned direction (isdown true for scrolling right).
     * @param phonebookFavoritesCount : represents the number of list
     *                                  elements just before the first main contact element
     */
    private void finalizePositionInIndexList(boolean isdown, int phonebookFavoritesCount) {
        TraceLog.entryLog();
        if (isdown) {
            //if the position in index list is out of bound reset the value
            //with last position in indext list
            mPositionInIndexList = ((mPositionInIndexList >= PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                    && (mPositionInIndexList < mAbcSectionIndexList.size()))
                    ? mPositionInIndexList :
                    (mAbcSectionIndexList.size() - PhoneHmiConstants.DEFAULT_INDEX_ONE);
        } else {
            //if the position in index list is out of bound reset the value with
            // first position in indext list
            mPositionInIndexList = ((mPositionInIndexList >= PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                    && (mPositionInIndexList < mAbcSectionIndexList.size()))
                    ? mPositionInIndexList : PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        }
        //finding  the position in main list
        mNextAbcJumpPosition = mAbcSectionIndexList
                .get(mPositionInIndexList).getIndex() + phonebookFavoritesCount;
        TraceLog.exitLog();
    }
}
