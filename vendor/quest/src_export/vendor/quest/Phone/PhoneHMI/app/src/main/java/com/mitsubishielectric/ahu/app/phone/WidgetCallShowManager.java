/**
 * @file        WidgetCallShowManager.java
 * @brief       Common class used to handle call showing screen in
 *              PhoneFavoriteWidgetFragment and PhoneRecentWidgetFragment with respect to widget's size.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      SAJI S A
 */

package com.mitsubishielectric.ahu.app.phone;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * @brief Common class used to handle call showing screen in
 *        PhoneFavoriteWidgetFragment and PhoneRecentWidgetFragment with respect to widget's size.
 */
public class WidgetCallShowManager {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of WidgetCallShowManager.
     */
    private static WidgetCallShowManager sWidgetCallShowManager = null;

    /**
     * Constant value to reperesent widget id .
     */
    private static final String WIDGET_ID = "widget id";

    /**
     * Constant value to reperesent is favorite .
     */
    private static final String IS_FAVORITE = "is favorite";

    /**
     * Constant value to reperesent widget size .
     */
    private static final String WIDGET_SIZE = "widget size";

    /**
     * Constant value to reperesent widget has unique size .
     */
    private static final String WIDGET_HAS_UNIQUE_SIZE = "has unique size";

    /**
     * Variable to store the widget id and size of the registered widgets.
     */
    private Map<String, Float> mWidgetSizeMap = new HashMap<>();

    /**
     * Variable to store the widget id and type of registered widgtes (is the widget is favorite widget or not).
     */
    private Map<String, Boolean> mWidgetInfoMap = new HashMap<>();

    /**
     * Variable used to store the information for inform the registered widgets about call showing decisions.
     */
    private Map<String, Boolean> mCallShowingDecisionsMap = new HashMap<>();

    /**
     * Variable used to store the observers for sending information about call showing decisions.
     */
    private Map<String, IWidgetCallShowObserver> mWidgetCallShowObservers = new HashMap<>();

    /**
     * Variable to store the minimum widget size threshold,
     * if widget size difference is greater than this value then we can conclude widgets have different size.
     */
    private int  mWidgetSizeThresholdHighValue = 5;

    /**
     * Variable to store the minimum widget size threshold,
     * if widget size difference is greater than this value then we can conclude widgets have different size.
     */
    private int  mWidgetSizeThresholdlowValue = -5;

    /**
     * Variable used to store the widgets in current visible page has same size or not .
     */
    private boolean mIsWidgetHasUniqueSize;

    /**
     * Flag used to sent call enabled status
     */
    private boolean mProcessDecision = true;

    /**
     * Handler used to handle swipe events
     */
    private Handler mSwipeHandler = new Handler();

    /**
     * Runnable instance to process call show decision
     */
    private Runnable mInformDecisionRunnable = () -> {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "mInformDecisionRunnable processing");
        sLogUtility.info(PhoneHmiLogIds.WIDGET_CALL_SHOWING_MANAGER_INFORM_DECISION_RUNNABLE_PROCESSED);
        processDecision(mIsWidgetHasUniqueSize);
    };

    /**
     * @brief Private constructor used to make WidgetCallShowManager as singleton class.
     */
    private WidgetCallShowManager() {
        //Empty Constructor
    }

    /**
     * @brief Method will return the instance of WidgetCallShowManager class
     * @return WidgetCallShowManager : Instance of WidgetCallShowManager
     */
    public static synchronized WidgetCallShowManager getInstance() {
        TraceLog.entryLog();
        if (sWidgetCallShowManager == null) {
            sWidgetCallShowManager = new WidgetCallShowManager();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "sWidgetCallShowManager instance created");
            sLogUtility.info(PhoneHmiLogIds.WIDGET_CALL_SHOWING_MANAGER_INSTANCE_CREATED);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sWidgetCallShowManager is not null");
            sLogUtility.warn(PhoneHmiLogIds.WIDGET_CALL_SHOWING_MANAGER_INSTANCE_NOT_NULL);
        }
        TraceLog.exitLog();
        return sWidgetCallShowManager;
    }

    /**
     * @brief Method used to inform the call showing decisions to registered widgets.
     */
    private void informDecision() {
        TraceLog.entryLog();
        //check the decision map has any information to update the registered widgets.
        if (mCallShowingDecisionsMap.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "inform mCallShowingDecisionsMap : " + mCallShowingDecisionsMap);
            sLogUtility.info(PhoneHmiLogIds.WIDGET_CALL_SHOWING_DECISIONS, mCallShowingDecisionsMap.toString());
            for (Map.Entry entry : mCallShowingDecisionsMap.entrySet()) {
                if (entry != null) {
                    String fragmentId = (String) entry.getKey();
                    if (mWidgetCallShowObservers.containsKey(fragmentId)) {
                        mWidgetCallShowObservers.get(fragmentId).onUpdateCallShowDecisions(mCallShowingDecisionsMap);
                    }
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "Decisions map is empty");
            sLogUtility.warn(PhoneHmiLogIds.DECISIONS_MAP_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to make the decisions about which widget need to show the call screen and viceversa.
     * @param isWidgetHasUniqueSize : Boolean represents the widgets in current visible page has same size or not
     */
    private void makeDecision(boolean isWidgetHasUniqueSize) {
        TraceLog.entryLog();
        mCallShowingDecisionsMap.clear();
        if (mWidgetInfoMap.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO) {
            boolean isFavWidgetPresent;
            boolean isRecentWidgetPresent = false;
            //If two widgets are registerd we can conclude that favorite widget and recent widget
            //are available in current screen
            if (mWidgetInfoMap.size() == PhoneHmiConstants.DEFAULT_INDEX_TWO) {
                isFavWidgetPresent = true;
                isRecentWidgetPresent = true;
            } else {
                isFavWidgetPresent = ((boolean) mWidgetInfoMap.values().toArray()
                        [PhoneHmiConstants.DEFAULT_INDEX_ZERO]);
                if (!isFavWidgetPresent) {
                    isRecentWidgetPresent = true;
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isFavWidgetPresent : " + isFavWidgetPresent);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isRecentWidgetPresent : " + isRecentWidgetPresent);
            sLogUtility.info(PhoneHmiLogIds.FAVORITE_WIDGET_PRESENT, isFavWidgetPresent);
            sLogUtility.info(PhoneHmiLogIds.RECENT_WIDGET_PRESENT, isRecentWidgetPresent);
            ArrayList<String> widgetIdArrayList = new ArrayList<>();
            //fetch the widget ids only.
            for (Map.Entry<String, Boolean> entry : mWidgetInfoMap.entrySet()) {
                widgetIdArrayList.add(entry.getKey());
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "widgetIdArrayList : " + widgetIdArrayList.toString());
            sLogUtility.info(PhoneHmiLogIds.WIDGET_ID_ARRAYLIST, widgetIdArrayList.toString());
            //if favorite and recent widgets are available then call showing decision are made with
            //respect to size of widget otherwise call will show in available widget.
            if (isFavWidgetPresent && isRecentWidgetPresent) {
                makeDecisionForTwoWidget(isWidgetHasUniqueSize, widgetIdArrayList);
            } else {
                // call should show in the available widget.
                mCallShowingDecisionsMap.put(widgetIdArrayList.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO), true);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "mWidgetInfoMap is empty");
            sLogUtility.warn(PhoneHmiLogIds.REGISTERED_WIDGETS_ARE_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to register the widget via onResume/setUserVisibleHint(true) of corresponding widgets.
     * @param widgetId : Widget Id
     * @param isFavorite : information contains the widget is favorite widget or not.
     * @param iWidgetCallShowObserver : instance of IWidgetCallShowObserver.
     * @param widgetSize : represents the widget size.
     * @param isWidgetHasUniqueSize : represents the widget has unique size.
     */
    public void register(String widgetId, boolean isFavorite, IWidgetCallShowObserver iWidgetCallShowObserver,
                         Float widgetSize, boolean isWidgetHasUniqueSize) {
        TraceLog.entryLog();
        //if widgets have same size ,there is no need to consider its size for making decisions
        //If the widget id is already  registerd there is no need to register it again
        boolean isNeedToRegister;
        mIsWidgetHasUniqueSize = isWidgetHasUniqueSize;
        if (isWidgetHasUniqueSize) {
            isNeedToRegister = ((mWidgetInfoMap.size() != PhoneHmiConstants.DEFAULT_INDEX_TWO)
                    && (!mWidgetInfoMap.containsKey(widgetId)));
        } else {
            isNeedToRegister = (Math.round(widgetSize) > PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                    && (mWidgetInfoMap.size() != PhoneHmiConstants.DEFAULT_INDEX_TWO)
                    && (!mWidgetInfoMap.containsKey(widgetId));
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isNeedToRegister : " + isNeedToRegister);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "widget registered, widgetId : "
                + widgetId);
        sLogUtility.info(PhoneHmiLogIds.IS_NEED_TO_REGISTER, isNeedToRegister);
        if (isNeedToRegister) {
            replaceTheRegisteredWidget(isFavorite, isWidgetHasUniqueSize);
            storeWidgetInformation(widgetId, isFavorite, iWidgetCallShowObserver, widgetSize, isWidgetHasUniqueSize);
            //new widget registered need to make the decision.
            if (mProcessDecision) {
                mProcessDecision = false;
                mSwipeHandler.removeCallbacks(mInformDecisionRunnable);
                //after the registration of first widget wait 300ms to register the other widgets.
                //then after making call showing deciion with all available widgets.
                mSwipeHandler.postDelayed(mInformDecisionRunnable,
                        PhoneHmiConstants.DELAY_WIDGET_CALL_UI_UPDATE_ON_SWIPE);
            } else {
                processDecision(mIsWidgetHasUniqueSize);
            }
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to store the information of widget which need to be register.
     * @param widgetId : Widget Id
     * @param isFavorite : information contains the widget is favorite widget or not.
     * @param widgetCallShowObserver : instance of IWidgetCallShowObserver.
     * @param widgetSize : represents the widget size.
     * @param isWidgetHasUniqueSize : represents the widget has unique size.
     */
    private void storeWidgetInformation(String widgetId, boolean isFavorite,
                                        IWidgetCallShowObserver widgetCallShowObserver,
                                        Float widgetSize, boolean isWidgetHasUniqueSize) {
        mWidgetInfoMap.put(widgetId, isFavorite);
        mWidgetCallShowObservers.put(widgetId, widgetCallShowObserver);
        StringBuilder builder = new StringBuilder();
        builder.append(WIDGET_ID);
        builder.append(PhoneHmiConstants.COLON);
        builder.append(widgetId);
        builder.append(PhoneHmiConstants.COMMA);
        builder.append(IS_FAVORITE);
        builder.append(PhoneHmiConstants.COLON);
        builder.append(isFavorite);
        builder.append(PhoneHmiConstants.COMMA);
        builder.append(WIDGET_SIZE);
        builder.append(PhoneHmiConstants.COLON);
        builder.append(widgetSize);
        builder.append(PhoneHmiConstants.COMMA);
        builder.append(WIDGET_HAS_UNIQUE_SIZE);
        builder.append(isWidgetHasUniqueSize);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, builder.toString());
        sLogUtility.info(PhoneHmiLogIds.STORE_WIDGET_INFO, builder.toString());
        if (!isWidgetHasUniqueSize) {
            mWidgetSizeMap.put(widgetId, widgetSize);
        }
    }

    /**
     * @brief method used to un unregister the widget if same type of widget already registered.
     * @param isFavorite : information contains the widget is favorite widget or not.
     * @param isWidgetHasUniqueSize : represents the widget has unique size.
     */
    private void replaceTheRegisteredWidget(boolean isFavorite, boolean isWidgetHasUniqueSize) {
        TraceLog.entryLog();
        //if there is one recent widget  registered and again trying
        //to register another recent widget then need to unregister the previous recent widget.
        //same is applicable for favorite widget also.
        if (mWidgetInfoMap.containsValue(isFavorite)) {
            for (Map.Entry<String, Boolean> entry : mWidgetInfoMap.entrySet()) {
                if (entry.getValue().equals(isFavorite)) {
                    unregister(entry.getKey(), isWidgetHasUniqueSize);
                } else {
                    //do nothing
                }
            }
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }


    /**
     * @brief method used to un register the widget via onPause/setUserVisibleHint(false) of corresponding widgets.
     * @param widgetId : Widget Id
     * @param isWidgetHasUniqueSize : Represents the widget has unique size or not.
     */
    public void unregister(String widgetId, boolean isWidgetHasUniqueSize) {
        TraceLog.entryLog();
        // widget un registered there is no need to make the decision.
        if (mWidgetInfoMap.containsKey(widgetId)) {
            mProcessDecision = true;
            mSwipeHandler.removeCallbacks(mInformDecisionRunnable);
            mWidgetInfoMap.remove(widgetId);
            mWidgetCallShowObservers.remove(widgetId);
            if (!isWidgetHasUniqueSize) {
                mWidgetSizeMap.remove(widgetId);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "widget un registered, widgetId : "
                    + widgetId);
            sLogUtility.info(PhoneHmiLogIds.WIDGET_UNREGISTERED, widgetId);
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to inform the Manager class that the corresponding widget is not existing.
     * @param widgetId : Widget Id
     */
    public void onDestroy(String widgetId) {
        TraceLog.entryLog();
        if ((widgetId != null) && (mWidgetInfoMap.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO)) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "widget removed widgetId : "
                    + widgetId);
            sLogUtility.info(PhoneHmiLogIds.WIDGET_REMOVED, "WidgetId : " + widgetId);
            //widget removed from current screen need to make decision
            processDecision(mIsWidgetHasUniqueSize);
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method used to initiate the decision making process and inform the final decisions
     *        to registered widgets.
     * @param isWidgetHasUniqueSize : represents the widget has unique size or not.
     */
    private void processDecision(boolean isWidgetHasUniqueSize) {
        TraceLog.entryLog();
        mProcessDecision = true;
        mSwipeHandler.removeCallbacks(mInformDecisionRunnable);
        makeDecision(isWidgetHasUniqueSize);
        informDecision();
        TraceLog.exitLog();
    }

    /**
     * @brief method used to inform the manager class about the widget size is changed due
     *        to drag and drop or edit widget operation (widget parent container changed).
     * @param widgetSize : represents the size of widget.
     */
    public void updateWidgetSize(String widgetId, Float widgetSize) {
        TraceLog.entryLog();
        //Ensure the new widget size is entirely different from the previous widget size and
        //the widget is already registered.
        if (mWidgetInfoMap.containsKey(widgetId) && mWidgetSizeMap.containsKey(widgetId)
                && (Float.compare(mWidgetSizeMap.get(widgetId), widgetSize)
                != PhoneHmiConstants.DEFAULT_INDEX_ZERO)) {
            mWidgetSizeMap.put(widgetId, widgetSize);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "widget size changed widgetId : "
                    + widgetId + "  widgetSize :" + widgetSize);
            sLogUtility.info(PhoneHmiLogIds.WIDGET_SIZE_UPDATED, "WidgetId : "
                    + widgetId + "  widgetSize :" + widgetSize);
            processDecision(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the decisions about First widget need to show the call screen .
     * @param firstWidgetId : represents the widget Id of first widget.
     * @param secondWidgetId : represents the widget Id of second widget.
     */
    private void showCallInFirstWidget(String firstWidgetId, String secondWidgetId) {
        TraceLog.entryLog();
        //call should show in firstWidget
        mCallShowingDecisionsMap.put(firstWidgetId, true);
        mCallShowingDecisionsMap.put(secondWidgetId, false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the decisions about second widget need to show the call screen .
     * @param firstWidgetId : represents the widget Id of first widget.
     * @param secondWidgetId : represents the widget Id of second widget.
     */
    private void showCallInSecondWidget(String firstWidgetId, String secondWidgetId) {
        TraceLog.entryLog();
        mCallShowingDecisionsMap.put(firstWidgetId, false);
        mCallShowingDecisionsMap.put(secondWidgetId, true);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to take the decisions while two widgets are present .
     * @param isWidgetHasUniqueSize : Represents the widget has unique size or not.
     * @param widgetIdArrayList : represents the widget Ids of registered widgets.
     */
    private void makeDecisionForTwoWidget(boolean isWidgetHasUniqueSize, ArrayList<String> widgetIdArrayList) {
        TraceLog.entryLog();
        //make decision based on size of widget
        String firstWidget = widgetIdArrayList.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO);
        boolean isFirstWidgetFavorite = mWidgetInfoMap.get(firstWidget);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "firstWidget : " + firstWidget);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "isFirstWidgetFavorite :  " + isFirstWidgetFavorite);
        sLogUtility.info(PhoneHmiLogIds.FIRST_WIDGET, firstWidget);
        sLogUtility.info(PhoneHmiLogIds.FIRST_WIDGET_FAVORITE, isFirstWidgetFavorite);
        String secondWidget = widgetIdArrayList.get(PhoneHmiConstants.DEFAULT_INDEX_ONE);
        boolean isSecondWidgetFavorite = mWidgetInfoMap.get(secondWidget);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "secondWidget : " + secondWidget);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "isSecondWidgetFavorite : " + isSecondWidgetFavorite);
        sLogUtility.info(PhoneHmiLogIds.SECOND_WIDGET, secondWidget);
        sLogUtility.info(PhoneHmiLogIds.SECOND_WIDGET_FAVORITE, isSecondWidgetFavorite);
        //if widgets have unique size then no need to consider it's size while make decision.
        if (!isWidgetHasUniqueSize) {
            makeDecisionWithWidgetSize(isFirstWidgetFavorite, firstWidget, secondWidget);
        } else {
            makeDecisionWithWidgetType(isFirstWidgetFavorite, firstWidget, secondWidget);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to make the decisions depends on widget type only (Favorite or recent) .
     * @param isFirstWidgetFavorite : Represents the first widget is favorite widget or not.
     * @param firstWidgetId : represents the widget Id of first widget.
     * @param secondWidgetId : represents the widget Id of second widget.
     */
    private void makeDecisionWithWidgetType(boolean isFirstWidgetFavorite,
                                            String firstWidgetId, String secondWidgetId) {
        TraceLog.entryLog();
        //call should show in favorite widget
        if (isFirstWidgetFavorite) {
            showCallInFirstWidget(firstWidgetId, secondWidgetId);
        } else {
            showCallInSecondWidget(firstWidgetId, secondWidgetId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to make the decisions depends on widget size only.
     * @param isFirstWidgetFavorite : Represents the first widget is favorite widget or not.
     * @param firstWidgetId : represents the widget Id of first widget.
     * @param secondWidgetId : represents the widget Id of second widget.
     */
    private void makeDecisionWithWidgetSize(boolean isFirstWidgetFavorite,
                                            String firstWidgetId, String secondWidgetId) {
        TraceLog.entryLog();
        Float firstWidgetSize = mWidgetSizeMap.get(firstWidgetId);
        Float secondWidgetSize = mWidgetSizeMap.get(secondWidgetId);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "firstWidgetSize : " + firstWidgetSize);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "secondWidgetSize : " + secondWidgetSize);
        sLogUtility.info(PhoneHmiLogIds.WIDGET_SIZES, new Float[]{firstWidgetSize, secondWidgetSize});
        double widgetSizeDifference = (double) firstWidgetSize - (double) secondWidgetSize;
        if (widgetSizeDifference > mWidgetSizeThresholdHighValue) {
            //call should show in firstWidget
            showCallInFirstWidget(firstWidgetId, secondWidgetId);
        } else if (widgetSizeDifference < mWidgetSizeThresholdlowValue) {
            //call should show in secondWidget
            showCallInSecondWidget(firstWidgetId, secondWidgetId);
        } else {
            //call should show in favorite widget
            if (isFirstWidgetFavorite) {
                showCallInFirstWidget(firstWidgetId, secondWidgetId);
            } else {
                showCallInSecondWidget(firstWidgetId, secondWidgetId);
            }
        }
        TraceLog.exitLog();
    }
}
