/**
 * @file       LogViewerManager.java
 * @brief      LogViewerManager will be used to manage logs shown to verify functionality.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.logviewer;

import android.graphics.Bitmap;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.Constants;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils.ILogViewerCallback;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.ControlType;
import com.mitsubishielectric.ahu.appservice.alexaadaptermanager.Controller;

import java.util.List;

public class LogViewerManager {
    /**
     * Constants to store string values related to logging.
     */
    private static final String LINE_SEP_CONST = "line.separator";
    private static final String CALLER_CONST = "Caller:";
    private static final String API_CONST = "API:";
    private static final String MASSAGE_CONST = "Message:";
    private static final String PARAM_COST = "Param";
    private static final String COL_STRING = ":";
    private static final String COMA_STRING = ", ";
    private static final String TAG = LogViewerManager.class.getSimpleName();
    private static LogViewerManager sInstance;
    private ILogViewerCallback mLogViewerCallback;
    private StringBuilder mLogViewData = new StringBuilder();
    private final Object mLogLock = new Object();

    /**
     * Variable to store auto clear switch value.
     */
    private boolean mAutoClearStatus = Constants.VALUE_FALSE;

    /**
     * @brief  Method to get instance.
     * @return returns LogViewerManage instance.
     */
    public static synchronized LogViewerManager getInstance() {
        if (sInstance == null) {
            sInstance = new LogViewerManager();
        }
        return sInstance;
    }

    /**
     * @brief Method to register callback for log showing ui.
     * @param iLogViewerCallback : callback object.
     */
    public void registerLogViewerCallback(ILogViewerCallback iLogViewerCallback) {
        mLogViewerCallback = iLogViewerCallback;
    }

    /**
     * @brief Method to show logs.
     * @param caller : Caller service
     * @param apiDetails : called API
     * @param params : params
     */
    public void showLog(String caller, String apiDetails, String params) {
        synchronized (mLogLock) {
            formatLogs(caller, apiDetails, params);
            if (mLogViewerCallback != null) {
                mLogViewerCallback.onShowMessage(mLogViewData.toString());
            }
        }
    }

    /**
     * @brief Method to show logs.
     * @param caller : Caller service
     * @param apiDetails : called API
     * @param params : params
     */
    public void showLog(String caller, String apiDetails, String... params) {
        synchronized (mLogLock) {
            formatLogs(caller, apiDetails, formatParams(params));
            if (mLogViewerCallback != null) {
                mLogViewerCallback.onShowMessage(mLogViewData.toString());
            }
        }
    }

    /**
     * @brief Method to clear logs.
     */
    public void clearLogs() {
        synchronized (mLogLock) {
            mLogViewData = new StringBuilder();
            mLogViewerCallback.onShowMessage(mLogViewData.toString());
        }
    }

    /**
     * @brief Method to clear logs.
     */
    public void autoClearLogs() {
        if (mAutoClearStatus) {
            clearLogs();
        }
    }

    /**
     * @brief Method to format logs to show in log view
     * @param caller : Caller service
     * @param apiDetails : Called API
     * @param params : Params
     */
    public void formatLogs(String caller, String apiDetails, String params) {
        mLogViewData.append(System.getProperty(LINE_SEP_CONST));
        mLogViewData.append(CALLER_CONST);
        mLogViewData.append(caller);
        mLogViewData.append(System.getProperty(LINE_SEP_CONST));
        mLogViewData.append(API_CONST);
        mLogViewData.append(apiDetails);
        mLogViewData.append(System.getProperty(LINE_SEP_CONST));
        mLogViewData.append(MASSAGE_CONST);
        mLogViewData.append(params);
        mLogViewData.append(System.getProperty(LINE_SEP_CONST));
    }

    /**
     * @brief Method to format string with multiple parameters
     * @param params : list of strings.
     */
    private String formatParams(String... params) {
        int argCount = 0;
        StringBuilder stringBuilder = new StringBuilder();
        if (params.length > 0) {
            for (String param : params) {
                argCount++;
                stringBuilder.append(param);
                stringBuilder.append(COMA_STRING);
            }
        }
        return stringBuilder.toString();
    }

    /**
     * @brief Method to enable auto clear function.
     * @param clearStatus true/false.
     */
    public void setAutoClearStatus(boolean clearStatus) {
        mAutoClearStatus = clearStatus;
    }

    /**
     * @brief Method to show logs for list of play control.
     * @param caller : Caller details.
     * @param apiDetails : Caller api details.
     * @param controllerList : List of params.
     */
    public void showControllerListLog(String caller, String apiDetails, List<Controller> controllerList) {
        synchronized (mLogLock) {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("Set {controlType, enabled, selected } as ");
            for (Controller controller : controllerList) {
                stringBuilder.append("{");
                if (controller.getControlType() == ControlType.PLAY_PAUSE) {
                    stringBuilder.append(Constants.PlayControlString.PLAY_PAUSE);
                } else if (controller.getControlType() == ControlType.NEXT) {
                    stringBuilder.append(Constants.PlayControlString.NEXT);
                } else if (controller.getControlType() == ControlType.PREVIOUS) {
                    stringBuilder.append(Constants.PlayControlString.PREVIOUS);
                } else if (controller.getControlType() == ControlType.LOOP) {
                    stringBuilder.append(Constants.PlayControlString.LOOP);
                } else if (controller.getControlType() == ControlType.SHUFFLE) {
                    stringBuilder.append(Constants.PlayControlString.SHUFFLE);
                } else if (controller.getControlType() == ControlType.THUMBS_UP) {
                    stringBuilder.append(Constants.PlayControlString.THUMBS_UP);
                } else if (controller.getControlType() == ControlType.THUMBS_DOWN) {
                    stringBuilder.append(Constants.PlayControlString.THUMBS_DOWN);
                } else if (controller.getControlType() == ControlType.PROGRESS_BAR) {
                    stringBuilder.append(Constants.PlayControlString.PROGRESS_BAR);
                }
                stringBuilder.append(COMA_STRING);
                stringBuilder.append(controller.isEnabled());
                stringBuilder.append(COMA_STRING);
                stringBuilder.append(controller.isSelected());
                stringBuilder.append("}");
                stringBuilder.append(COMA_STRING);
            }
            showLog(caller, apiDetails, stringBuilder.toString());
        }
    }

    /**
     * @brief Method to set logo.
     * @param mspLogoDay : bitmap image.
     */
    public void showMspLogo(Bitmap mspLogoDay, Bitmap mspLogoNight) {
        mLogViewerCallback.setMspLogo(mspLogoDay, mspLogoNight);
    }

    /**
     * @brief Method to set coverArt.
     * @param coverArt : bitmap image.
     */
    public void showCoverArt(Bitmap coverArt) {
        mLogViewerCallback.setCoverArt(coverArt);
    }
}
