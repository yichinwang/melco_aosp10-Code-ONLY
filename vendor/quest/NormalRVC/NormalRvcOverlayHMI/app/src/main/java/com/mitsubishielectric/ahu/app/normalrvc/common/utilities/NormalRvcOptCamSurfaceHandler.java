/**
 * @file        NormalRvcOptCamSurfaceHandler.java
 * @brief       Handler class for drawing on the surface only through a single thread for optional camera.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy
 */

package com.mitsubishielectric.ahu.app.normalrvc.common.utilities;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.AUX_CAMERA;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_AVAILABLE_MSG_BLUE_SCREEN;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_STATUS_UNAVAILABLE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_UNAVAILABLE_MESSAGE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CAMERA_VIDEO_INPUT_MISSING;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.DRAW_CANVAS_AFTER_CAUTION_MSG_DELAY;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.TRAILER_SURROUND_CAMERA;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_ACTIVATION_MODE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_MORE_CAMS_POPUP_SHOWN;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_DRAW_CLOSE_BUTTON;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_GET_CAMERA_TYPE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_CAMERA_TYPE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_CAMERA_UNAVAILABLE_OPTIONAL_CANVAS_DRAWN;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_DISP_CLOSE_BTN;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_DISP_CLOSE_BTN_TOUCH_BTN_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_GET_ACTIVATION_MODE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_GET_CAMERA_STOP_CHATTERING_ACTIVATED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_GET_CAMERA_TYPE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_CANVAS_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_MESSAGE_VAL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_SURFACE_IS_VALID;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_SURFACE_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_SET_CAMERA;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_OPT_SURFACE_HANDLER_SET_CHATRNG_ACT;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_OPT_SURFACE_HANDLER_CAMERA_UNAVAILABLE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_OPT_SURFACE_HANDLER_HANDLE_MESSAGE_NOT_RECOGNISED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_OPT_SURFACE_HANDLER_IS_CAMERA_UNAVAILABLE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_OPT_SURFACE_HANDLER_NOTIFY_VIDEO_NOT_MISSING;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_OPT_SURFACE_HANDLER_SURFACE_LOCKED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.NORMAL_RVC_OPT_SURFACE_HANDLER_SURFACE_UNLOCKED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_ACTIVATED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STARTED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STOPPED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraStatus.CAMERA_STOP_CHATTERING_ACTIVATED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ILaunchCameraType.CARGO_CAMERA;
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
 * @brief Handler class for optional camera surface drawings only through single thread.
 */
public class NormalRvcOptCamSurfaceHandler extends Handler {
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
     * variable to store object of ICameraRvcPresenter.
     */
    private ICameraRvcPresenter mCameraRvcPresenter;
    /**
     * variable to store camera type.
     */
    private int mCameraType;
    /**
     * integer to store video status.
     */
    private int mCameraVideoStatus;
    /**
     * integer to store activation mode.
     */
    private int mActivationMode;
    /**
     * boolean to store if canvas is drawn for optional camera.
     */
    private boolean mIsOptCamCanvasDrawn;
    /**
     * boolean value to check if delay settings is on.
     */
    private boolean mIsCameraStopChattingActivated;
    /**
     * boolean value to check if more cams popup is shown or not.
     */
    private boolean mIsmoreCamPopupShown = false;


    /**
     * @brief Constructor for initialization.
     * @param cameraRvcFragment : object of {@link CameraRvcFragment}
     * @param cameraRvcPresenter : object of {@link ICameraRvcPresenter}
     */
    public NormalRvcOptCamSurfaceHandler(CameraRvcFragment cameraRvcFragment, ICameraRvcPresenter cameraRvcPresenter) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mCameraRvcFragmentWeakReference = new WeakReference<>(cameraRvcFragment);
        mCameraRvcPresenter = cameraRvcPresenter;
    }

    /**
     * @brief Method to set surface.
     * @param surfaceWeakReference : Static instance of surface
     */
    public void setSurface(Surface surfaceWeakReference) {
        mSurfaceWeakReference = new WeakReference<>(surfaceWeakReference);
    }

    /**
     * @brief Method to set camera video status
     * @param cameraVideoStatus : boolean value
     */
    public void setCameraVideoStatus(int cameraVideoStatus) {
        mCameraVideoStatus = cameraVideoStatus;
    }

    /**
     * @brief Method to set camera type
     * @param camera : camera type
     */
    public void setCameraType(int camera) {
        TraceLog.log(Log.INFO, TAG, "setCameraType " + camera);
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_SET_CAMERA, camera);
        mCameraType = camera;
    }

    /**
     * @brief Method to get camera type
     */
    public int getCameraType() {
        TraceLog.log(Log.INFO, TAG, "getCameraType " + mCameraType);
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_GET_CAMERA_TYPE, mCameraType);
        return mCameraType;
    }

    /**
     * @brief Method to set camera activation mode
     * @param activationMode : activation mode
     */
    public void setActivationMode(int activationMode) {
        mActivationMode = activationMode;
        TraceLog.log(Log.INFO, TAG, "setActivationMode " + mActivationMode);
    }

    /**
     * @brief Method to get camera activation mode
     */
    public int getActivationMode() {
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_GET_ACTIVATION_MODE, mActivationMode);
        TraceLog.log(Log.INFO, TAG, "getActivationMode " + mActivationMode);
        return mActivationMode;
    }

    /**
     * @brief Method to set more campopup display mode
     * @param status : more cam popup display status
     */
    public void setMoreCamPopupDisplayed(boolean status) {
        mIsmoreCamPopupShown = status;
    }

    /**
     * @brief Method to set Camera Stop Chatting Activated status
     * @param status : Camera Stop Chatting Activated status
     */
    public void setCameraStopChattingActivated(boolean status) {
        TraceLog.log(Log.INFO, TAG, "setCameraStopChattingActivated " + status);
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_SET_CHATRNG_ACT, status);
        mIsCameraStopChattingActivated = status;
    }

    /**
     * @brief Method to get Camera Stop Chatting Activated status
     */
    public boolean getCameraStopChattingActivated() {
        TraceLog.log(Log.INFO, TAG, "getCameraStopChattingActivated " + mIsCameraStopChattingActivated);
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_GET_CAMERA_STOP_CHATTERING_ACTIVATED,
                mIsCameraStopChattingActivated);
        return mIsCameraStopChattingActivated;
    }

    /**
     * @brief Method to set mIsOptCamCanvasDrawn.
     * @param isOptCamCanvasDrawn : Boolean value
     */
    public void setIsOptCamCanvasDrawn(boolean isOptCamCanvasDrawn) {
        mIsOptCamCanvasDrawn = isOptCamCanvasDrawn;
    }

    /**
     * @brief Function to be called on handle message.
     * @param message :  Message message
     */
    @Override
    public void handleMessage(Message message) {
        TraceLog.entryLog();
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_MESSAGE_VAL, message.what);
        if (mSurfaceWeakReference != null) {
            final Surface surfaceWeakReference = mSurfaceWeakReference.get();
            final CameraRvcFragment cameraRvcFragment = mCameraRvcFragmentWeakReference.get();
            if (cameraRvcFragment != null) {
                TraceLog.log(Log.INFO, TAG, "Surface valid" + surfaceWeakReference.isValid());
                mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_SURFACE_IS_VALID,
                        surfaceWeakReference.isValid());
                if (surfaceWeakReference.isValid()) {
                    Canvas canvas = surfaceWeakReference.lockHardwareCanvas();
                    TraceLog.log(Log.INFO, TAG, "Surface locked " + message.what);
                    mLogUtility.info(NORMAL_RVC_OPT_SURFACE_HANDLER_SURFACE_LOCKED);
                    if (canvas != null) {
                        methodForCanvasNotNull(message, cameraRvcFragment, canvas);
                    } else {
                        mLogUtility.warn(CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_CANVAS_NULL);
                    }
                    if (surfaceWeakReference.isValid()) {
                        surfaceWeakReference.unlockCanvasAndPost(canvas);
                        TraceLog.log(Log.INFO, TAG, "Surface unlocked");
                        mLogUtility.info(NORMAL_RVC_OPT_SURFACE_HANDLER_SURFACE_UNLOCKED);
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Surface null");
            mLogUtility.warn(CAMERA_RVC_OPT_SURFACE_HANDLER_HANDLE_MSG_SURFACE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for initialization.
     * @param message : object of {@link Message}
     * @param cameraRvcFragment : object of {@link CameraRvcFragment}
     * @param   canvas : Object of canvas
     */
    private void methodForCanvasNotNull(Message message, final CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        switch (message.what) {
            case CAMERA_AVAILABLE_MSG_BLUE_SCREEN:
                mIsOptCamCanvasDrawn = false;
                cameraUnavailable(cameraRvcFragment, canvas);
                cameraRvcFragment.drawShortcutCameraIcons(canvas);
                break;
            case CAMERA_STARTED:
                drawOptCamCanvas(cameraRvcFragment, canvas);
                break;
            case DRAW_CANVAS_AFTER_CAUTION_MSG_DELAY:
                clearTextInCanvas(cameraRvcFragment, canvas);
                break;
            case CAMERA_VIDEO_INPUT_MISSING:
                cameraVideoInputMissing(cameraRvcFragment, canvas);
                break;
            case CAMERA_STOPPED:
                cameraStopped(cameraRvcFragment, canvas);
                break;
            case CAMERA_STOP_CHATTERING_ACTIVATED:
                mIsCameraStopChattingActivated = true;
                cameraStopChatteringActivated(cameraRvcFragment, canvas);
                break;
            case CAMERA_UNAVAILABLE_MESSAGE:
                mIsOptCamCanvasDrawn = false;
                cameraUnavailableMessage(cameraRvcFragment, canvas);
                cameraRvcFragment.drawShortcutCameraIcons(canvas);
                break;
            default:
                mLogUtility.warn(NORMAL_RVC_OPT_SURFACE_HANDLER_HANDLE_MESSAGE_NOT_RECOGNISED);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to draw canvas
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void drawOptCamCanvas(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        TraceLog.log(Log.INFO, CameraConstants.TAG, "drawOptCamCanvas cameraType:" + mCameraType);
        canvas.drawColor((cameraRvcFragment.getResources()
                .getColor(hmi.common.resources.R.color.transparent)), PorterDuff.Mode.SRC);
        if (mCameraType == AUX_CAMERA
                || cameraRvcFragment.isAuxStartedFromMoreCams()) {
            showCautionMessage(cameraRvcFragment, canvas,
                    CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                            hmi.common.resources.R.string.camera_aux_cam_title));
        } else {
            mLogUtility.info(CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_MORE_CAMS_POPUP_SHOWN, mIsmoreCamPopupShown);
            if (mIsmoreCamPopupShown) {
                if ((!cameraRvcFragment.getCautionMessageFromMoreCamsPopup(mIsmoreCamPopupShown))
                        && (!cameraRvcFragment.checkCautionMessageDelayExpired())) {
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
        }
        if (mIsOptCamCanvasDrawn) {
            displayCloseButton(cameraRvcFragment, canvas, false);
        } else {
            displayCloseButton(cameraRvcFragment, canvas, true);
            mIsOptCamCanvasDrawn = true;
        }
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_CAMERA_TYPE, mCameraType);
        if (mCameraType != TRAILER_SURROUND_CAMERA) {
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop camera chattering.
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void cameraStopChatteringActivated(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        mIsOptCamCanvasDrawn = true;
        //Checking done to ensure that caution message delay has not expired inorder to show the message.
        TraceLog.log(Log.INFO, TAG, "notifyCameraStatus: mIsCautionMessageDelayExpired"
                + cameraRvcFragment.isCautionMessageDelayExpired());
        if (isCameraUnAvailable()) {
            cameraRvcFragment.drawUnavailableCautionMessage();
        } else {
            if (mCameraType == AUX_CAMERA) {
                showCautionMessage(cameraRvcFragment, canvas,
                        CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                hmi.common.resources.R.string.camera_aux_cam_title));
            } else {
                mLogUtility.info(CAMERA_RVC_FRAGMENT_CAUION_MESSAGE_MORE_CAMS_POPUP_SHOWN, mIsmoreCamPopupShown);
                if (mIsmoreCamPopupShown) {
                    if ((!cameraRvcFragment.getCautionMessageFromMoreCamsPopup(mIsmoreCamPopupShown))
                            && (!cameraRvcFragment.checkCautionMessageDelayExpired())) {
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
            }
        }
        displayCloseButton(cameraRvcFragment, canvas, true);
        if (mCameraType != TRAILER_SURROUND_CAMERA) {
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for displaying close button.
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void displayCloseButton(CameraRvcFragment cameraRvcFragment, Canvas canvas, boolean shouldRemoveTouchBtn) {
        TraceLog.entryLog();
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_DISP_CLOSE_BTN, mIsCameraStopChattingActivated);
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_DISP_CLOSE_BTN_TOUCH_BTN_STATUS, shouldRemoveTouchBtn);
        mLogUtility.info(CAMERA_RVC_FRAGMENT_GET_CAMERA_TYPE, mCameraType);
        if (mCameraRvcPresenter.getReverseGearActivatedStatus()) {
            mActivationMode = CAMERA_ACTIVATED;
            TraceLog.log(Log.INFO, TAG, "mActivationMode reset for optional camera");
        }
        mLogUtility.info(CAMERA_RVC_FRAGMENT_ACTIVATION_MODE, mActivationMode);
        TraceLog.log(Log.INFO, CameraConstants.TAG, "drawOptCamCanvas mActivationMode:" + mActivationMode);
        boolean revGearStatus = mCameraRvcPresenter.getReverseGearActivatedStatus();
        if (mCameraType == CARGO_CAMERA && mActivationMode == CAMERA_ACTIVATED
                && !mIsCameraStopChattingActivated && revGearStatus == true) {
            TraceLog.log(Log.INFO, CameraConstants.TAG, "Activated Cargo cam on R gear");
            cameraRvcFragment.removeButtonForTouch();
            cameraRvcFragment.addButtonForTouch();
            cameraRvcFragment.getCloseButton().setVisibility(View.GONE);
            TraceLog.log(Log.INFO, CameraConstants.TAG, "Close button not shown");
        } else {
            cameraRvcFragment.addWindowMgrBtns(shouldRemoveTouchBtn);
            mLogUtility.info(CAMERA_RVC_FRAGMENT_DRAW_CLOSE_BUTTON);
            cameraRvcFragment.drawCloseButton(canvas, isCameraUnAvailable());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for clearing text in canvas on expiry of first 5 secs.
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void clearTextInCanvas(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        if (mCameraType == AUX_CAMERA) {
            showCautionMessage(cameraRvcFragment, canvas,
                    CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                            hmi.common.resources.R.string.camera_aux_cam_title));
        }
        if (mIsOptCamCanvasDrawn) {
            displayCloseButton(cameraRvcFragment, canvas, false);
        } else {
            displayCloseButton(cameraRvcFragment, canvas, true);
            mIsOptCamCanvasDrawn = true;
        }
        if (mCameraType != TRAILER_SURROUND_CAMERA) {
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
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
        mIsOptCamCanvasDrawn = true;
        TraceLog.log(Log.INFO, CameraConstants.TAG,
                "notifyVideoInputMissing: camera available");
        mLogUtility.info(NORMAL_RVC_OPT_SURFACE_HANDLER_NOTIFY_VIDEO_NOT_MISSING);
        if (mCameraType == AUX_CAMERA) {
            showCautionMessage(cameraRvcFragment, canvas,
                    CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                            hmi.common.resources.R.string.camera_aux_cam_title));
        } else {
            if (!cameraRvcFragment.isCautionMessageDelayExpired()) {
                showCautionMessage(cameraRvcFragment, canvas,
                        CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                                hmi.common.resources.R.string.camera_textview_available));
            }
        }
        displayCloseButton(cameraRvcFragment, canvas, true);
        if (mCameraType != TRAILER_SURROUND_CAMERA) {
            cameraRvcFragment.drawShortcutCameraIcons(canvas);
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
        cameraRvcFragment.redrawCanvas(canvas);
        TraceLog.exitLog();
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
     * @brief Method to check if camera is unavailable.
     * @return boolean : true if camera is unavailable
     */
    public boolean isCameraUnAvailable() {
        TraceLog.entryLog();
        boolean cameraUnavailable = mCameraRvcFragmentWeakReference.get().isCameraUnavailable()
                || mCameraVideoStatus == CAMERA_STATUS_UNAVAILABLE;
        TraceLog.log(Log.INFO, TAG, "camera unavailable status: " + cameraUnavailable);
        mLogUtility.info(NORMAL_RVC_OPT_SURFACE_HANDLER_IS_CAMERA_UNAVAILABLE, cameraUnavailable);
        TraceLog.exitLog();
        return cameraUnavailable;
    }

    /**
     * @brief Method to show available text and blue screen if camera is unavailable.
     * @param cameraRvcFragment : cameraRvcFragment object
     * @param canvas : Canvas object
     */
    private void cameraUnavailable(CameraRvcFragment cameraRvcFragment, Canvas canvas) {
        TraceLog.entryLog();
        cameraRvcFragment.redrawCanvas(canvas);
        TraceLog.log(Log.INFO, CameraConstants.TAG, "camera unavailable");
        mLogUtility.info(NORMAL_RVC_OPT_SURFACE_HANDLER_CAMERA_UNAVAILABLE);
        mLogUtility.info(CAMERA_RVC_OPT_SURFACE_HANDLER_CAMERA_UNAVAILABLE_OPTIONAL_CANVAS_DRAWN, mIsOptCamCanvasDrawn);
        canvas.drawColor(cameraRvcFragment.getResources()
                .getColor(hmi.common.resources.R.color.color_master_background_camera_disconnect));
        showCautionMessage(cameraRvcFragment, canvas,
                CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                        hmi.common.resources.R.string.camera_textview_available));
        if (mIsOptCamCanvasDrawn) {
            displayCloseButton(cameraRvcFragment, canvas, false);
        } else {
            displayCloseButton(cameraRvcFragment, canvas, true);
            mIsOptCamCanvasDrawn = true;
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
        canvas.drawColor(cameraRvcFragment.getResources()
                .getColor(hmi.common.resources.R.color.color_master_background_camera_disconnect));
        showCautionMessage(cameraRvcFragment, canvas,
                CameraUtils.getStringResource(cameraRvcFragment.getContext(),
                        hmi.common.resources.R.string.camera_textview_unavailable));
        if (mIsOptCamCanvasDrawn) {
            displayCloseButton(cameraRvcFragment, canvas, false);
        } else {
            displayCloseButton(cameraRvcFragment, canvas, true);
            mIsOptCamCanvasDrawn = true;
        }
        TraceLog.exitLog();
    }
}