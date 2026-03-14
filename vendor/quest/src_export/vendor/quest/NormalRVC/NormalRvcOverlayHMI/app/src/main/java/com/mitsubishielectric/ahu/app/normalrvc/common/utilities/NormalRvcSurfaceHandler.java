/**
 * @file        NormalRvcSurfaceHandler.java
 * @brief       Handler class for drawing on the surface only through a single thread.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.AUX_CAMERA_VISIBILITY_UPDATE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_AVAILABLE_MSG_BLUE_SCREEN;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_CLOSE_MORE_CAMS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_HIDE_PARK_SENSE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_NOT_IN_POSITION_TEXT_CLOSE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_REFRESH_RECYCLER;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_REFRESH_RECYCLER_ON_SCROLL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_SHOW_PARK_SENSE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_STATUS_UNAVAILABLE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_TRAILER_SVC_CONNECTED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_UNAVAILABLE_MESSAGE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_VIDEO_INPUT_MISSING;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CANVAS_ZOOM_BUTTON_DRAW;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CLOSE_LOCK_OUT_POPUP;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.DRAW_CANVAS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.DRAW_CANVAS_AFTER_CAUTION_MSG_DELAY;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.HATCH_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.LEVER_POSITION_CHANGE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.SHOW_LOCK_OUT_POPUP;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_CAMERA_UNAVAILABLE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_GET_HATCH_OPEN_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_MHATCH_OPEN_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_NOTIFY_VIDEO_NOT_MISSING;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_PARK_INFO_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_VEHICLE_CONFIGURATION_MATCH_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_SURFACE_HANDLER_CLOSE_BUTTON_IN_BLUE_SCREEN;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_SURFACE_HANDLER_HANDLE_MSG_MESSAGE_VAL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_SURFACE_HANDLER_HANDLE_MSG_SURFACE_IS_VALID;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_SURFACE_HANDLER_HANDLE_MSG_SURFACE_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_SURFACE_HANDLER_IS_CAMERA_UNAVAILABLE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_SURFACE_HANDLER_IS_VEHICLE_MODEL_NOT_SUPPORTED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_SURFACE_HANDLER_REVERSE_GEAR_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_AUX_BTN_CANVAS_DRAW;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_CAMERA_STOP_CHATTERING_ACTIVATED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_HANDLE_LOCK_OUT_POPUP_MESSAGE_NOT_RECOGNISED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_HANDLE_MESSAGE_NOT_RECOGNISED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_HANDLE_MORE_CAMS_MESSAGE_NOT_RECOGNISED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_METHOD_CANVAS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_SURFACE_LOCKED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_SURFACE_NOT_VALID_FINISH_ACTIVITY;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_SURFACE_UNLOCKED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_ACTIVATED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STOPPED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STOP_CHATTERING_ACTIVATED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_SWINGDOORS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.CVADAS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.FORWARD_FACING_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.REAR_VIEW_CAMERA_ANALOG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.SURROUND_VIEW_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.TRSC_CVPM;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.TRSC_RVCM;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ILaunchCameraType.REAR_VIEW_CAMERA_DIGITAL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ITrailerCameraLaunchViews.TRAILER_VIEW_REAR;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ITrailerCameraLaunchViews.TRAILER_VIEW_RIGHT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ITrailerCameraLaunchViews.TRAILER_VIEW_SURROUND;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DUCATO;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.PROMASTER;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.RU;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.WL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;

import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Surface;
import android.view.View;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter.ICameraRvcPresenter;
import com.mitsubishielectric.ahu.app.normalrvc.presentation.view.CameraRvcFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Handler class for sending aidl notification only through single thread.
 */
public class NormalRvcSurfaceHandler extends Handler {

    /**
     * Logger instance for logging logdog
     */
    private LogUtility mLogUtility;
    /**
     * Member variable for keeping weak reference of {@link Surface};
     */
    @Nullable
    private WeakReference<Surface> mSurfaceWeakReference;
    /**
     * Member variable for keeping weak reference of {@link CameraRvcFragment};
     */
    private WeakReference<CameraRvcFragment> mCameraRvcFragmentWeakReference;
    /**
     * boolean value to check whether camera start is initiated by user.
     */
    private boolean mStartByUser;
    /**
     * boolean value to check whether swing door activated.
     */
    private boolean mSwingDoor;
    /**
     * boolean value to check if delay settings is on.
     */
    private boolean mIsCameraStopChattingActivated;
    /**
     * boolean value to check vehicle configuration mismatch.
     */
    private boolean mIsVehicleConfigurationMatch = true;
    /**
     * integer to store video status.
     */
    private int mCameraVideoStatus;
    /**
     * variable to store vehicle model
     */
    private int mVehicleModel;
    /**
     * variable to store pNetVehicle model
     */
    private int mPnetVehicleModel;
    /**
     * variable to store camera type
     */
    private int mCameraType;
    /**
     * variable to store object of ICameraRvcPresenter.
     */
    private ICameraRvcPresenter mCameraRvcPresenter;
    /**
     * variable to store object of Handler.
     */
    private Handler mHandler;
    /**
     * variable to store hatch open status.
     */
    private boolean mHatchOpenStatus;
    /**
     * boolean to store if canvas is drawn for main camera.
     */
    private boolean mIsMainCamCanvasDrawn;
    /**
     * variable to store last textState
     */
    private int mTextState = -1;

    /**
     * variable to store park assist state
     */
    private boolean mIsParkAssistActive;
    /**
     * variable to store current view status
     */
    private int mSvcDisplayView = 0;

    /**
     * variable to store reverse gear status
     */
    private boolean mRevGearStatus = false;

    /**
     * variable to store whether shortcut camera icons already drawn
     */
    private boolean mIsShortcutCameraIconsDrawn = false;

    /**
     * @brief Constructor for initialization.
     * @param cameraRvcFragment : object of {@link CameraRvcFragment}
     * @param cameraRvcPresenter : object of {@link ICameraRvcPresenter}
     */

    public NormalRvcSurfaceHandler(CameraRvcFragment cameraRvcFragment, ICameraRvcPresenter cameraRvcPresenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mCameraRvcFragmentWeakReference = new WeakReference<>(cameraRvcFragment);
        mCameraRvcPresenter = cameraRvcPresenter;
        mHandler  = new Handler();
    }

    /**
     * @brief Method to set mIsMainCamCanvasDrawn.
     * @param isMainCamCanvasDrawn : Boolean value
     */
    public void setIsMainCamCanvasDrawn(boolean isMainCamCanvasDrawn) {
        mIsMainCamCanvasDrawn = isMainCamCanvasDrawn;
    }

    /**
     * @brief Method to set surface.
     * @param surfaceWeakReference : Static instance of surface
     */
    public void setSurface(Surface surfaceWeakReference) {
        mSurfaceWeakReference = new WeakReference<>(surfaceWeakReference);
    }

    /**
     * @brief Function to be called on handle message.
     * @param message :  Message message
     */
    @Override
    public void handleMessage(Message message) {
        TraceLog.entryLog();
        if (mSurfaceWeakReference == null) {
            mLogUtility.info(CAMERA_RVC_SURFACE_HANDLER_HANDLE_MSG_SURFACE_NULL);
        }
        mLogUtility.info(CAMERA_RVC_SURFACE_HANDLER_HANDLE_MSG_MESSAGE_VAL, message.what);
        if (mSurfaceWeakReference != null) {
            final Surface surfaceWeakReference = mSurfaceWeakReference.get();
            final CameraRvcFragment cameraRvcFragment = mCameraRvcFragmentWeakReference.get();
            if (cameraRvcFragment != null && surfaceWeakReference != null) {
                TraceLog.log(Log.INFO, TAG, "Surface valid" + surfaceWeakReference.isValid());
                mLogUtility.info(CAMERA_RVC_SURFACE_HANDLER_HANDLE_MSG_SURFACE_IS_VALID,
                        surfaceWeakReference.isValid());
                if (surfaceWeakReference.isValid()) {
                    Canvas canvas = surfaceWeakReference.lockHardwareCanvas();
                    TraceLog.log(Log.INFO, TAG, "Surface locked" + message.what);
                    mLogUtility.info(NORMAL_RVC_SURFACE_HANDLER_SURFACE_LOCKED);
                    if (canvas != null) {
                        if (cameraRvcFragment.isMoreCamsVisible()
                                && cameraRvcFragment.isSvcAvailable()
                                && message.what != CAMERA_VIDEO_INPUT_MISSING) {
                            handleMoreCamsRelatedMessages(message, cameraRvcFragment, canvas);
                        } else if (cameraRvcFragment.isLockOutPopupVisible()
                                && message.what != CAMERA_VIDEO_INPUT_MISSING) {
                            handleLockoutPopupRelatedMessages(message, cameraRvcFragment, canvas);
                        } else {
                            methodForCanvasNotNull(message, cameraRvcFragment, canvas);
                        }

                    }
                    if (surfaceWeakReference.isValid()) {
                        surfaceWeakReference.unlockCanvasAndPost(canvas);
                        TraceLog.log(Log.INFO, TAG, "Surface unlocked");
                        mLogUtility.info(NORMAL_RVC_SURFACE_HANDLER_SURFACE_UNLOCKED);
                    }
                } else {
                    // Fix for CACDF-137425, finish camera activity on camera deactivated if surface not valid.
                    mLogUtility.info(NORMAL_RVC_SURFACE_HANDLER_SURFACE_NOT_VALID_FINISH_ACTIVITY);
                    if (message.what == CAMERA_STOPPED) {
                        mHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                cameraRvcFragment.finishCameraActivity();
                            }
                        });
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for initialization.
     * @param message : object of {@link Message}
     * @param cameraRvcFragment : object of {@link CameraRvcFragment}
     * @param canvas : Object of canvas
     */
    private void methodForCanvasNotNull(Message message, final CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        mLogUtility.info(NORMAL_RVC_SURFACE_HANDLER_METHOD_CANVAS, message.what);
        TraceLog.log(Log.INFO, TAG, "methodForCanvasNotNull " + message.what);
        switch (message.what) {
            case CAMERA_ACTIVATED:
                mSwingDoor = false;
                activateCamera(cameraRvcFragment, canvas);
                break;
            case CAMERA_STOP_CHATTERING_ACTIVATED:
                cameraStopChatteringActivated(cameraRvcFragment, canvas);
                break;
            case CAMERA_VIDEO_INPUT_MISSING:
                if (cameraRvcFragment.isMoreCamsVisible()) {
                    cameraRvcFragment.redrawCanvas(canvas);
                    cameraRvcFragment.setMoreCamsVisible(false);
                }
                cameraVideoInputMissing(cameraRvcFragment, canvas);
                break;
            case DRAW_CANVAS:
                drawcanvas(cameraRvcFragment, canvas);
                break;
            case DRAW_CANVAS_AFTER_CAUTION_MSG_DELAY:
                mTextState = DRAW_CANVAS_AFTER_CAUTION_MSG_DELAY;
                hatchStatusChanged(cameraRvcFragment, canvas);
                break;
            case HATCH_STATUS_CHANGED:
                mTextState = HATCH_STATUS_CHANGED;
                hatchStatusChanged(cameraRvcFragment, canvas);
                break;
            case CANVAS_ZOOM_BUTTON_DRAW:
                canvasZoomButtonDraw(cameraRvcFragment, canvas);
                break;
            case CAMERA_STOPPED:
                cameraStopped(cameraRvcFragment, canvas);
                break;
            case CAMERA_NOT_IN_POSITION_TEXT_CLOSE:
                mTextState = CAMERA_NOT_IN_POSITION_TEXT_CLOSE;
                dismissCameraNotInPostionText(cameraRvcFragment, canvas);
                break;
            case CAMERA_SHOW_PARK_SENSE:
                parkInfoStatusChanged(cameraRvcFragment, canvas, true);
                break;
            case CAMERA_HIDE_PARK_SENSE:
                mIsParkAssistActive = false;
                parkInfoStatusChanged(cameraRvcFragment, canvas, mIsParkAssistActive);
                break;
            case CAMERA_SWINGDOORS:
                mSwingDoor = true;
                drawcanvas(cameraRvcFragment, canvas);
                TraceLog.log(Log.INFO, TAG, "mSwingDoor:" + mSwingDoor);
                break;
            case AUX_CAMERA_VISIBILITY_UPDATE:
                redrawCanvasOnAuxButtonChange(cameraRvcFragment, canvas);
                break;
            case CAMERA_CLOSE_MORE_CAMS:
                cameraRvcFragment.redrawCanvas(canvas);
                cameraRvcFragment.setMoreCamsVisible(false);
                break;
            case CAMERA_AVAILABLE_MSG_BLUE_SCREEN:
                cameraUnavailable(cameraRvcFragment, canvas);
                break;
            case LEVER_POSITION_CHANGE:
                TraceLog.log(Log.INFO, TAG, "LEVER_POSITION_CHANGE ");
                drawCloseOnSvcBlueScreen(cameraRvcFragment, canvas);
                break;
            case CAMERA_UNAVAILABLE_MESSAGE:
                cameraUnavailableMessage(cameraRvcFragment, canvas);
                break;
            default:
                mLogUtility.warn(NORMAL_RVC_SURFACE_HANDLER_HANDLE_MESSAGE_NOT_RECOGNISED);
                //CACDF-171181 Application screen is stuck when open MorecamsPopup and close camera in same time.
                //isAllCamerasAreClosed checking is done in cameraStopped() method.
                //Finish Camera Main Activity if there is no camera view present.
                cameraStopped(cameraRvcFragment, canvas);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle more cams related messages from camera rvc fragment
     * @param message : object of {@link Message}
     * @param cameraRvcFragment : object of {@link CameraRvcFragment}
     * @param canvas : Object of canvas
     */
    private void handleMoreCamsRelatedMessages(
            Message message, final CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        switch (message.what) {
            case CAMERA_REFRESH_RECYCLER:
                if (cameraRvcFragment.isMoreCamsVisible()) {
                    cameraRvcFragment.redrawCanvas(canvas);
                    cameraRvcFragment.addMoreCamsRecyclerViewToCanvas(canvas);
                }
                break;
            case CAMERA_CLOSE_MORE_CAMS:
                cameraRvcFragment.redrawCanvas(canvas);
                cameraRvcFragment.setMoreCamsVisible(false);
                break;
            case CAMERA_REFRESH_RECYCLER_ON_SCROLL:
                cameraRvcFragment.redrawCanvas(canvas);
                cameraRvcFragment.updateMoreCamsViewAfterScroll(canvas);
                break;
            case CAMERA_TRAILER_SVC_CONNECTED:
                if (cameraRvcFragment.isMoreCamsVisible()) {
                    cameraRvcFragment.handleTrailerSvcConnectionStatusChange();
                }
                break;
            default:
                mLogUtility.warn(NORMAL_RVC_SURFACE_HANDLER_HANDLE_MORE_CAMS_MESSAGE_NOT_RECOGNISED);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle lock out popup related messages from camera rvc fragment
     * @param message : object of {@link Message}
     * @param cameraRvcFragment : object of {@link CameraRvcFragment}
     * @param canvas : Object of canvas
     */
    private void handleLockoutPopupRelatedMessages(
            Message message, CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        switch (message.what) {
            case SHOW_LOCK_OUT_POPUP:
                cameraRvcFragment.removeButtonForTouch();
                cameraRvcFragment.redrawCanvas(canvas);
                cameraRvcFragment.showLockOutPopup(canvas);
                break;
            case CLOSE_LOCK_OUT_POPUP:
                if (cameraRvcFragment.isLockOutPopupVisible()) {
                    cameraRvcFragment.redrawCanvas(canvas);
                    cameraRvcFragment.setLockOutPopupVisibility(false);
                }
                break;
            default:
                mLogUtility.warn(NORMAL_RVC_SURFACE_HANDLER_HANDLE_LOCK_OUT_POPUP_MESSAGE_NOT_RECOGNISED);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for camera stopped
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void cameraStopped(final CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        boolean isAllCamerasAreClosed = mCameraRvcPresenter.isAllCamerasAreClosed();
        if (isAllCamerasAreClosed) {
            cameraRvcFragment.redrawCanvas(canvas);
            cameraRvcFragment.removeButtonForTouch();
            //Handler used to avoid "Destroyed a RecordingCanvas during a record!"
            mHandler.post(new Runnable() {
                @Override
                public void run() {


                    cameraRvcFragment.releaseSurface();
                    cameraRvcFragment.finishCameraActivity();
                }
            });
            TraceLog.exitLog();
        }
    }


    /**
     * @brief Method for canvas zoom button draw
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void canvasZoomButtonDraw(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        if (isCameraUnAvailable()) {
            cameraRvcFragment.drawCameraUnavailableScreen(canvas);
            cameraRvcFragment.drawUnavailableCautionMessage();
        } else {
            if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                if (!mSwingDoor) {
                    showCautionMessage(cameraRvcFragment, canvas,
                            CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                    hmi.common.resources.R.string.camera_textview_available));
                }
            } else {
                if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                    if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                        checkHatchStatus(cameraRvcFragment, canvas, false);
                    }
                }
            }
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
        }
        if (mStartByUser || mIsCameraStopChattingActivated) {
            cameraRvcFragment.addWindowMgrBtns(true);
            mIsMainCamCanvasDrawn = true;
            cameraRvcFragment.drawCloseButton(canvas, isCameraUnAvailable());
        } else {
            cameraRvcFragment.removeButtonForTouch();
            cameraRvcFragment.addButtonForTouch();
            cameraRvcFragment.getCloseButton().setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for hatch status changed
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void hatchStatusChanged(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        if (isCameraUnAvailable()) {
            cameraUnavailableMessage(cameraRvcFragment, canvas);
        } else {
            if (!mSwingDoor) {
                if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                    if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                        checkHatchStatus(cameraRvcFragment, canvas, false);
                    } else {
                        mLogUtility.info(CameraHmiLogIds.NORMAL_RVC_SURFACE_HANDLER_DELAY_EXPIRED_ON_HATCH_CHANGE);
                    }
                }
            }
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
        }
        addCloseButton(cameraRvcFragment, canvas);
        TraceLog.exitLog();
        parkInfoStatusChanged(cameraRvcFragment, canvas, mIsParkAssistActive);
    }

    /**
     * @brief Method for park status changed
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     * @param isParkAssistActive : to show park sense activation status
     */
    private void parkInfoStatusChanged(CameraRvcFragment cameraRvcFragment, Canvas canvas, boolean isParkAssistActive) {
        TraceLog.entryLog();
        if (cameraRvcFragment.isParkAssistSupported()) {
            cameraRvcFragment.redrawCanvas(canvas);
            if (isCameraUnAvailable()) {
                cameraRvcFragment.drawUnavailableCautionMessage();
                cameraRvcFragment.addParkSenseViewInCanvas(canvas, isParkAssistActive);
            } else if (mTextState != CAMERA_NOT_IN_POSITION_TEXT_CLOSE) {
                if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                    showCautionMessage(cameraRvcFragment, canvas,
                            CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                    hmi.common.resources.R.string.camera_textview_available));

                } else {
                    if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                        if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                            checkHatchStatus(cameraRvcFragment, canvas, true);
                        }
                    }
                }
                cameraRvcFragment.addParkSenseViewInCanvas(canvas, isParkAssistActive);
            } else {
                TraceLog.log(Log.INFO, CameraConstants.TAG, "parkInfoStatusChanged "
                        + cameraRvcFragment.isCameraNotInPositionDelayExpired());
                mLogUtility.info(CAMERA_RVC_FRAGMENT_PARK_INFO_STATUS_CHANGED, mCameraVideoStatus);
            }
            if (mStartByUser || mIsCameraStopChattingActivated) {
                if (mIsMainCamCanvasDrawn) {
                    cameraRvcFragment.addWindowMgrBtns(false);
                } else {
                    cameraRvcFragment.addWindowMgrBtns(true);
                    mIsMainCamCanvasDrawn = true;
                }
                cameraRvcFragment.drawCloseButton(canvas, isCameraUnAvailable());
            } else {
                cameraRvcFragment.removeButtonForTouch();
                cameraRvcFragment.addButtonForTouch();
                cameraRvcFragment.getCloseButton().setVisibility(View.GONE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to draw canvas
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void drawcanvas(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        if (mVehicleModel == WL && (mCameraType == FORWARD_FACING_CAMERA
                || mCameraType == SURROUND_VIEW_CAMERA)) {
            mIsVehicleConfigurationMatch = mCameraRvcPresenter.getVehicleConfigurationMatch();
        }
        TraceLog.log(Log.INFO, CameraConstants.TAG, "vehicle configuration status "
                + mIsVehicleConfigurationMatch);
        mLogUtility.info(CAMERA_RVC_FRAGMENT_VEHICLE_CONFIGURATION_MATCH_STATUS,
                mIsVehicleConfigurationMatch);
        canvas.drawColor((cameraRvcFragment.getResources()
                .getColor(hmi.common.resources.R.color.transparent)), PorterDuff.Mode.SRC);
        if (!mSwingDoor) {
            if ((mCameraType == SURROUND_VIEW_CAMERA || mCameraType == TRSC_CVPM)
                    && (mPnetVehicleModel == D2 || mPnetVehicleModel == DJ || mPnetVehicleModel == DT)) {
                if (!cameraRvcFragment.checkCautionMessageDelayExpired()) {
                    showCautionMessage(cameraRvcFragment, canvas,
                            CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                    hmi.common.resources.R.string.camera_textview_available));
                }
            } else {
                if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                    showCautionMessage(cameraRvcFragment, canvas,
                            CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                    hmi.common.resources.R.string.camera_textview_available));
                }
            }
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
        }
        mRevGearStatus = mCameraRvcPresenter.getReverseGearActivatedStatus();
        if ((mStartByUser && !mRevGearStatus) || mSwingDoor || mIsCameraStopChattingActivated) {
            if (mIsMainCamCanvasDrawn) {
                cameraRvcFragment.addWindowMgrBtns(false);
            } else {
                cameraRvcFragment.addWindowMgrBtns(true);
                mIsMainCamCanvasDrawn = true;
            }
            cameraRvcFragment.drawCloseButton(canvas, isCameraUnAvailable());
        } else {
            cameraRvcFragment.removeButtonForTouch();
            cameraRvcFragment.addButtonForTouch();
            cameraRvcFragment.getCloseButton().setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for camera video input missing
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void cameraVideoInputMissing(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        TraceLog.log(Log.INFO, CameraConstants.TAG,
                "notifyVideoInputMissing: camera available");
        mLogUtility.warn(CAMERA_RVC_FRAGMENT_NOTIFY_VIDEO_NOT_MISSING);
        if (!mSwingDoor) {
            if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                showCautionMessage(cameraRvcFragment, canvas,
                        CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                hmi.common.resources.R.string.camera_textview_available));
            } else {
                if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                    if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                        checkHatchStatus(cameraRvcFragment, canvas, false);
                    }
                }
            }
        }
        cameraRvcFragment.drawShortcutCameraIcons(canvas);
        if (mStartByUser || mIsCameraStopChattingActivated || mSwingDoor) {
            cameraRvcFragment.addWindowMgrBtns(true);
            cameraRvcFragment.drawCloseButton(canvas, isCameraUnAvailable());
        } else {
            cameraRvcFragment.removeButtonForTouch();
            cameraRvcFragment.addButtonForTouch();
            cameraRvcFragment.getCloseButton().setVisibility(View.GONE);
        }
        parkInfoStatusChanged(cameraRvcFragment, canvas, mIsParkAssistActive);
        TraceLog.log(Log.INFO, CameraConstants.TAG,
                "notifyVideoInputMissing: mIsCameraStopChattingActivated "
                        + mIsCameraStopChattingActivated);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop camera chattering.
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void cameraStopChatteringActivated(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.log(Log.INFO, TAG, "STOP CHATTED ACTIVATED");
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        cameraRvcFragment.addWindowMgrBtns(true);
        mIsMainCamCanvasDrawn = true;
        //Checking done to ensure that caution message delay has not expired inorder to show the message.
        TraceLog.log(Log.INFO, TAG, "notifyCameraStatus: mIsCautionMessageDelayExpired"
                + cameraRvcFragment.isCautionMessageDelayExpired());
        if (isCameraUnAvailable()) {
            cameraRvcFragment.drawCameraUnavailableScreen(canvas);
            cameraRvcFragment.drawUnavailableCautionMessage();
        } else {
            if (!mSwingDoor) {
                if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                    showCautionMessage(cameraRvcFragment, canvas,
                            CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                    hmi.common.resources.R.string.camera_textview_available));
                } else {
                    if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                        if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                            checkHatchStatus(cameraRvcFragment, canvas, false);
                        }
                    }
                }
            }
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
        }
        cameraRvcFragment.drawCloseButton(canvas, isCameraUnAvailable());
        parkInfoStatusChanged(cameraRvcFragment, canvas, mIsParkAssistActive);
        mIsCameraStopChattingActivated = true;
        mLogUtility.info(NORMAL_RVC_SURFACE_HANDLER_CAMERA_STOP_CHATTERING_ACTIVATED, mIsCameraStopChattingActivated);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to redraw Canvas when Aux Button Changed
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void redrawCanvasOnAuxButtonChange(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        //Checking done to ensure that caution message delay has not expired inorder to show the message.
        TraceLog.log(Log.INFO, TAG, "redrawCanvasOnAuxButtonChange: mIsCautionMessageDelayExpired"
                + cameraRvcFragment.isCautionMessageDelayExpired());
        if (isCameraUnAvailable()) {
            cameraRvcFragment.drawCameraUnavailableScreen(canvas);
            cameraRvcFragment.drawUnavailableCautionMessage();
        } else {
            if (!mSwingDoor) {
                if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                    showCautionMessage(cameraRvcFragment, canvas,
                            CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                    hmi.common.resources.R.string.camera_textview_available));
                } else {
                    if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                        if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                            checkHatchStatus(cameraRvcFragment, canvas, false);
                        }
                    }
                }
            }
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
        }
        if (mStartByUser || mIsCameraStopChattingActivated) {
            cameraRvcFragment.addWindowMgrBtns(true);
            mIsMainCamCanvasDrawn = true;
            cameraRvcFragment.drawCloseButton(canvas, isCameraUnAvailable());
        } else {
            cameraRvcFragment.removeButtonForTouch();
            cameraRvcFragment.addButtonForTouch();
            cameraRvcFragment.getCloseButton().setVisibility(View.GONE);
        }
        mLogUtility.info(NORMAL_RVC_SURFACE_HANDLER_AUX_BTN_CANVAS_DRAW);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to activate camera.
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void activateCamera(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        mIsCameraStopChattingActivated = false;
        if (mStartByUser) {
            mStartByUser = false;
        }
        cameraRvcFragment.redrawCanvas(canvas);
        if (isCameraUnAvailable()) {
            cameraRvcFragment.drawCameraUnavailableScreen(canvas);
            cameraRvcFragment.drawUnavailableCautionMessage();
        } else {
            if ((mCameraType == SURROUND_VIEW_CAMERA || mCameraType == TRSC_CVPM)
                    && (mPnetVehicleModel == D2 || mPnetVehicleModel == DJ || mPnetVehicleModel == DT)) {
                if (!cameraRvcFragment.checkCautionMessageDelayExpired()) {
                    if (!mSwingDoor) {
                        showCautionMessage(cameraRvcFragment, canvas,
                                CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                        hmi.common.resources.R.string.camera_textview_available));
                    }
                } else {
                    if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                        if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                            checkHatchStatus(cameraRvcFragment, canvas, false);
                        }
                    }
                }
            } else {
                //Checking done to ensure that caution message delay has not expired inorder to show the message.
                if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                    if (!mSwingDoor) {
                        showCautionMessage(cameraRvcFragment, canvas,
                                CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                        hmi.common.resources.R.string.camera_textview_available));
                    }
                } else {
                    if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                        if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                            checkHatchStatus(cameraRvcFragment, canvas, false);
                        }
                    }
                }
                cameraRvcFragment.drawShortcutCameraIcons(canvas);
            }
            parkInfoStatusChanged(cameraRvcFragment, canvas, mIsParkAssistActive);
            cameraRvcFragment.removeButtonForTouch();
            cameraRvcFragment.addButtonForTouch();
            cameraRvcFragment.getCloseButton().setVisibility(View.GONE);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to dismiss camera not in position text.
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void dismissCameraNotInPostionText(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        TraceLog.log(Log.INFO, TAG, "CAMERA_NOT_IN_POSITION_TEXT_CLOSE");
        if (isCameraUnAvailable()) {
            cameraRvcFragment.drawCameraUnavailableScreen(canvas);
            cameraRvcFragment.drawUnavailableCautionMessage();
        } else {
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
        }
        addCloseButton(cameraRvcFragment, canvas);
        parkInfoStatusChanged(cameraRvcFragment, canvas, mIsParkAssistActive);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show available text and blue screen if camera is unavailable.
     * @param cameraRvcFragment : cameraRvcFragment object.
     * @param canvas : Canvas object.
     */
    private void cameraUnavailable(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        //blueScreen Drawing;
        cameraRvcFragment.redrawCanvas(canvas);
        if (!isCameraUnAvailable()) {
            if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                if (!mSwingDoor) {
                    showCautionMessage(cameraRvcFragment, canvas,
                            CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                    hmi.common.resources.R.string.camera_textview_available));
                }
            } else {
                if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                    if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                        checkHatchStatus(cameraRvcFragment, canvas, false);
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "camera unavailable");
            mLogUtility.info(CAMERA_RVC_FRAGMENT_CAMERA_UNAVAILABLE);
            cameraRvcFragment.drawCameraUnavailableScreen(canvas);
            if (!mSwingDoor && !cameraRvcFragment.isCautionMessageDelayExpired()) {
                showCautionMessage(cameraRvcFragment, canvas,
                        CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                hmi.common.resources.R.string.camera_textview_available));
            } else {
                cameraUnavailableMessage(cameraRvcFragment, canvas);
                mIsShortcutCameraIconsDrawn = true;
            }
        }
        if (!mIsShortcutCameraIconsDrawn) {
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
            mIsMainCamCanvasDrawn = false;
            addCloseButton(cameraRvcFragment, canvas);
        }
        mIsShortcutCameraIconsDrawn = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to draw close button in blue screen if camera is unavailable and delay setting is enabled.
     * @param cameraRvcFragment : cameraRvcFragment object.
     * @param canvas : Canvas object.
     */
    private void drawCloseOnSvcBlueScreen(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        //blueScreen Drawing
        mLogUtility.info(CAMERA_RVC_SURFACE_HANDLER_CLOSE_BUTTON_IN_BLUE_SCREEN);
        TraceLog.log(Log.INFO, TAG, "drawCloseOnSvcBlueScreen() : isCautionMessageDelayExpired() "
                + cameraRvcFragment.isCautionMessageDelayExpired());
        if (isCameraUnAvailable()) {
            cameraRvcFragment.redrawCanvas(canvas);
            cameraRvcFragment.drawCameraUnavailableScreen(canvas);
            if (!mSwingDoor && !cameraRvcFragment.isCautionMessageDelayExpired()) {
                showCautionMessage(cameraRvcFragment, canvas,
                        CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                hmi.common.resources.R.string.camera_textview_available));
            } else {
                cameraUnavailableMessage(cameraRvcFragment, canvas);
            }
            TraceLog.log(Log.INFO, TAG, "ADD CLOSE BUTTON: ");
            mIsMainCamCanvasDrawn = false;
            addCloseButton(cameraRvcFragment, canvas);
        } else {
            TraceLog.log(Log.INFO, TAG, "Close Button not drawn in blue screen");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show unavailable text and blue screen if camera is unavailable.
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void cameraUnavailableMessage(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        if (!isCameraUnAvailable()) {
            if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                if (!mSwingDoor) {
                    showCautionMessage(cameraRvcFragment, canvas,
                            CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                    hmi.common.resources.R.string.camera_textview_available));
                }
            } else {
                if (mCameraType != REAR_VIEW_CAMERA_ANALOG) {
                    if (!cameraRvcFragment.isCameraNotInPositionDelayExpired()) {
                        checkHatchStatus(cameraRvcFragment, canvas, false);
                    }
                }
            }
        } else {
            cameraRvcFragment.drawCameraUnavailableScreen(canvas);
            showCautionMessage(cameraRvcFragment, canvas,
                    CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                            hmi.common.resources.R.string.camera_textview_unavailable));
        }
        cameraRvcFragment.drawShortcutCameraIcons(canvas);
        addCloseButton(cameraRvcFragment, canvas);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set camera is started by user
     * @param startByUser : boolean value
     */
    public void setStartByUser(boolean startByUser) {
        mStartByUser = startByUser;
    }

    /**
     * @brief Method to set sing door status
     * @param isSwingDoor : boolean value
     */
    public void setSwingDoorStatus(boolean isSwingDoor) {
        mSwingDoor = isSwingDoor;
    }

    /**
     * @brief Method to set camera video status
     * @param cameraVideoStatus : boolean value
     */
    public void setCameraVideoStatus(int cameraVideoStatus) {
        mCameraVideoStatus = cameraVideoStatus;
    }

    /**
     * @brief Method to set hatch open status
     * @param isHatchOpened : boolean value
     */
    public void setHatchInputStatus(boolean isHatchOpened) {
        mHatchOpenStatus = isHatchOpened;
        mLogUtility.info(CAMERA_RVC_FRAGMENT_MHATCH_OPEN_STATUS, mHatchOpenStatus);
    }

    /**
     * @brief Method to set vehicle model
     * @param vehicleModel : int value
     */
    public void setVehicleModel(int vehicleModel) {
        mVehicleModel = vehicleModel;
    }

    /**
     * @brief Method to set PnetVehicle model
     * @param pNetVehicleModel : int value
     */
    public void setPnetVehicleModel(int pNetVehicleModel) {
        mPnetVehicleModel = pNetVehicleModel;
    }

    /**
     * @brief Method to set camera type
     * @param cameraType : int value
     */
    public void setCameraType(int cameraType) {
        mCameraType = cameraType;
    }
    /**
     * @brief Method to set display view
     * @param view : int value
     */

    public void setDisplayView(int view) {
        mSvcDisplayView = view;
    }

    /**
     * @brief Method to display the caution messages
     * @param cameraRvcFragment : CameraRvcFragment instance
     * @param canvas : Canvas instance
     * @param text : String to be displayed
     */
    private void showCautionMessage(CameraRvcFragment cameraRvcFragment, Canvas canvas, String text) {
        TraceLog.entryLog();
        if (cameraRvcFragment.getContext() != null) {
            cameraRvcFragment.addTextInCanvas(canvas, text);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check hatch status and show caution message
     * @param cameraRvcFragment : CameraRvcFragment instance
     * @param canvas : Canvas instance
     */
    private void checkHatchStatus(CameraRvcFragment cameraRvcFragment, Canvas canvas, boolean isRecursion) {
        TraceLog.entryLog();
        int pnetVehicleModel = cameraRvcFragment.getPnetVehicleModel();
        if (pnetVehicleModel != RU && pnetVehicleModel != DS && mVehicleModel != PROMASTER && mVehicleModel != DUCATO) {
            if (!cameraRvcFragment.isVideoInputMiss()) {
                if (!mSwingDoor) {
                    if (mCameraType == REAR_VIEW_CAMERA_DIGITAL || mCameraType  == SURROUND_VIEW_CAMERA
                          || mCameraType  == TRSC_CVPM || mCameraType  == TRSC_RVCM || mCameraType == CVADAS) {
                        if (mCameraType  == SURROUND_VIEW_CAMERA || mCameraType  == TRSC_CVPM) {
                            if (mSvcDisplayView == TRAILER_VIEW_SURROUND  || mSvcDisplayView == TRAILER_VIEW_REAR
                                    || mSvcDisplayView == TRAILER_VIEW_RIGHT) {
                                showCameraNotInPositionMessage(cameraRvcFragment, canvas);
                            }
                        } else {
                            showCameraNotInPositionMessage(cameraRvcFragment, canvas);
                        }
                        if (!isRecursion) {
                            cameraRvcFragment.cameraNotInPositionTextClose();
                        }
                    }
                }

            } else {
                cameraUnavailable(cameraRvcFragment, canvas);
            }

        } else {
            TraceLog.log(Log.INFO, TAG, "vehicle model not supported: " + pnetVehicleModel);
            mLogUtility.info(CAMERA_RVC_SURFACE_HANDLER_IS_VEHICLE_MODEL_NOT_SUPPORTED, pnetVehicleModel);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check hatch status and show camera not in position message
     * @param cameraRvcFragment : CameraRvcFragment instance
     * @param canvas : Canvas instance
     */
    public void showCameraNotInPositionMessage(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        boolean hatchOpenStatus = mCameraRvcPresenter.getHatchOpenedStatus();
        TraceLog.log(Log.INFO, CameraConstants.TAG,
                "drawCanvas: hatchOpenStatus " + hatchOpenStatus);
        mLogUtility.info(CAMERA_RVC_FRAGMENT_GET_HATCH_OPEN_STATUS, hatchOpenStatus);
        if (hatchOpenStatus) {
            showCautionMessage(cameraRvcFragment, canvas,
                    CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                            hmi.common.resources.R.string.camera_textview_not_in_position));
        } else {
            TraceLog.log(Log.WARN, TAG, "checkhatchstatus" + hatchOpenStatus);
        }
    }

    /**
     * @return boolean : true if camera is unavailable
     * @brief Method to check if camera is unavailable.
     */
    public boolean isCameraUnAvailable() {
        TraceLog.entryLog();
        boolean cameraUnavailable = mCameraRvcFragmentWeakReference.get().isCameraUnavailable()
                || (mCameraVideoStatus == CAMERA_STATUS_UNAVAILABLE)
                || !mIsVehicleConfigurationMatch;
        TraceLog.log(Log.INFO, TAG, "camera unavailable status: " + cameraUnavailable);
        mLogUtility.info(CAMERA_RVC_SURFACE_HANDLER_IS_CAMERA_UNAVAILABLE, cameraUnavailable);
        TraceLog.exitLog();
        return cameraUnavailable;
    }

    /**
     * @brief Method to add close button in unavailable screen
     */
    private void addCloseButton(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        mRevGearStatus = mCameraRvcPresenter.getReverseGearActivatedStatus();
        TraceLog.log(Log.INFO, TAG, "reverse gear status: " + mRevGearStatus);
        mLogUtility.info(CAMERA_RVC_SURFACE_HANDLER_REVERSE_GEAR_STATUS, mRevGearStatus);
        if (mStartByUser || mSwingDoor || mIsCameraStopChattingActivated || !mRevGearStatus) {
            if (mIsMainCamCanvasDrawn) {
                cameraRvcFragment.addWindowMgrBtns(false);
            } else {
                cameraRvcFragment.addWindowMgrBtns(true);
                mIsMainCamCanvasDrawn = true;
            }
            cameraRvcFragment.drawCloseButton(canvas, isCameraUnAvailable());
        } else {
            cameraRvcFragment.removeButtonForTouch();
            cameraRvcFragment.addButtonForTouch();
            cameraRvcFragment.getCloseButton().setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to set mRevGearStatus.
     * @param status : Boolean value
     */
    public void setRevGearStatus(boolean status) {
        mRevGearStatus = status;
    }
}