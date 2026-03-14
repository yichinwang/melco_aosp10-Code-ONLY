/**
 * @file        CameraRvcModelImpl.java
 * @brief       This file contains the camera rvc model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.domain.model;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants.TAG;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_AUX_CAMERA_ACTIVATION_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_AUX_CAMERA_BTN_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_CAMERA_GET_PNET_VEHICLE_MODEL_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_CAMERA_GET_TOUCH_CONTROL_STATUS_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_CAMERA_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_CAMERA_STATUS_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_GEAR_ENGAGED_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_FRAGMENT_THA_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_AUX_CAM_BTN_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_CAMERA_STATUS_SET;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GEAR_ENGAGED_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_AUX_CAMERA_AVAILABILITY;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_FAV_CAM_TYPE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_FAV_CAM_TYPE_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_FAV_CAM_TYPE_VALUE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS_INTERFACE_NULL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_PNET_VEHICLE_MODEL;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_TOUCH_CONTROL_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SETTING_PROGRAM_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SETTING_PROGRAM_STATUS_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SVC_CON_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SVC_CON_STATUS_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_TRG_LOCK_OUT_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_GET_ZOOM_BUTTON_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_NOTIFY_CAMERA_ICON_STATUS_CHANGED_CAMERA_GROUP;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_NOTIFY_CAMERA_ICON_STATUS_CHANGED_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_NOTIFY_LOCK_OUT_STATUS_CHANGED_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_NOTIFY_MORE_CAM_STATUS_CHANGED_CAMERA;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_NOTIFY_MORE_CAM_STATUS_CHANGED_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_ON_CAMERA_STATUS_SET_CAMERA;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_ON_CAMERA_STATUS_SET_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_ON_HATCH_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_ON_LEVER_POSITION_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_ON_PARK_INFO;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_ON_ROLE_CHANGED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_ON_STATUS_PAM;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_ON_ZOOM_BUTTON_STATUS_UPDATE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_SEND_MORE_CAMS_CLOSE_BUTTON_PRESS_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_SEND_MORE_CAMS_CLOSE_BUTTON_PRESS_TO_NCD;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_SERVICE_CONNECTED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_SERVICE_DISCONNECTED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_THA_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_TRAILER_CAM_BTN_STATUS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMPL_VIDEO_INPUT_MISS;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW_CHANGED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW_EXCEPTION;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_IS_TRAILER_HITCH_ASSIST_FUNCTION_AVAILABLE;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_ONSERVICE_CONNECTED;
import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_MODEL_REMOVE_TRG_LISTNER;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT25_MODEL_YEAR;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility.RVC_HMI_FUNCTION_ID;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.view.Surface;

import com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraConstants;
import com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds;
import com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter.ICameraRvcPresenter;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraAppOptionsStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraZoomButtonStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDisplayViewListenerInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDtcListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IHatchOpenStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IMoreCamsStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IParkAssistanceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceBaseAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceCameraInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IShiftLeverPositionListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ISvcCameraIconStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITouchControlInfoListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITrgLockOutPopupStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.PointValues;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;
import java.util.HashMap;

/**
 * @brief Implementation of CameraRvcModelImpl class.
 *        CameraRvcModelImpl class contain implementation for Camera rvc model class.
 */
public class CameraRvcModelImpl implements ICameraRvcModel {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * variable to store object of ICameraRvcPresenter.
     */
    private ICameraRvcPresenter mCameraRvcPresenter;
    /**
     * variable to store object of NormalRvcServiceInterface.
     */
    private NormalRvcServiceInterface mNormalRvcServiceInterface;
    /**
     * variable to store object of IRvcAppServiceCameraInterface.
     */
    private IRvcAppServiceCameraInterface mRvcAppServiceCameraInterface;
    /**
     * variable to store object of IRvcAppServiceBaseAidl.
     */
    private IRvcAppServiceBaseAidl mRvcAppServiceBaseAidl;
    /**
     * variable to store pnet vehicle model.
     */
    private int mPnetVehicleModel;
    /**
     * variable to store  vehicle model.
     */
    private int mVehicleModel;
    /**
     * variable to store  vehicle model year.
     */
    private int mVehicleModelYear;
    /**
     * Member variable to store  vehicle model is supported or not.
     */
    private boolean mIsVehicleModelSupported = false;
    /**
     * variable to store object of IRvcAppServiceListener.
     */
    private IRvcAppServiceListener mRvcListener = new RvcAppServiceListenerStub();
    /**
     * variable to store object of IDtcListener.
     */
    private IDtcListener mDtcListener = new DtcListenerStub();
    /**
     * Variable to store object of IHatchOpenStatusListener stub
     */
    private IHatchOpenStatusListener mHatchStatusListener = new HatchStatusListenerStub();
    /**
     * Variable to store object of ITouchControlInfoListener stub
     */
    private ITouchControlInfoListener mITouchControlInfoListener = new TouchInfoListenerStub();
    /**
     * variable to store object of ICameraZoomButtonStatusListener.
     */
    private ICameraZoomButtonStatusListener mZoomButtonListener = new ZoomButtonListenerStub();

    /**
     * variable to store object of ICameraAppOptionsStatusListener.
     */
    private ICameraAppOptionsStatusListener mCameraOptionStateListener = new CameraAppOptionListenerStub();

    /**
     * variable to store object of IParkAssistanceListener.
     */
    private IParkAssistanceListener mParkAssistanceListener = new ParkAssistanceListenerStub();

    /**
     * variable to store object of More Cams Status Listener.
     */
    private IMoreCamsStatusListener mMoreCamsStatusListener = new MoreCamsStatusListenerStub();

    /**
     * variable to store object of Camera Icon Status Listener.
     */
    private ISvcCameraIconStatusListener mCameraIconStatusListener = new CameraIconStatusListenerStub();

    /**
     * variable to store object of Trg Lockout Status Listener.
     */
    private ITrgLockOutPopupStatusListener mTrgLockOutStatusListener = new TrgLockOutStatusListenerStub();

    /**
     *  Member variable to store {@link DisplayViewListenerInterface} object
     */
    private DisplayViewListenerInterface mIDisplayViewListenerInterface = new DisplayViewListenerInterface();

    /**
     * Variable to store object of IShiftLeverPositionListener stub
     */
    private IShiftLeverPositionListener mShiftLeverPositionListener = new ShiftLeverPositionListenerStub();

    /**
     * variable to store callback of IServiceConnectionCallback.
     */
    private NormalRvcServiceInterface.IServiceConnectionCallback mCallback = new
            NormalRvcServiceInterface.IServiceConnectionCallback() {

        /**
         * @brief Service connected callback for normal rvc.
         * @param name : name of the component.
         * @param service : service object.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mRvcAppServiceCameraInterface = mNormalRvcServiceInterface.getCameraInterface();
            mPnetVehicleModel = getPnetVehicleModel();
            mVehicleModel = getVehicleModel();
            mVehicleModelYear = getVehicleModelYear();
            mIsVehicleModelSupported = isVehicleModelSupported();
            mRvcAppServiceBaseAidl = IRvcAppServiceBaseAidl.Stub
                    .asInterface(service);
            try {
                if (mRvcAppServiceCameraInterface != null) {
                    mRvcAppServiceCameraInterface.addDtcListener(mDtcListener);
                    mRvcAppServiceCameraInterface.addHatchStatusListener(mHatchStatusListener);
                    mRvcAppServiceCameraInterface.addShiftLeverPositionStatusListener(mShiftLeverPositionListener);
                    mRvcAppServiceCameraInterface.addTouchControlListener(mITouchControlInfoListener);
                    mRvcAppServiceCameraInterface.addMoreCamsStatusListener(mMoreCamsStatusListener);
                    mRvcAppServiceCameraInterface.addSvcCameraIconStatusListener(mCameraIconStatusListener);
                    mRvcAppServiceCameraInterface.getZoomManager().addZoomButtonStatusListener(mZoomButtonListener);
                    mRvcAppServiceCameraInterface.getParkingAssistanceManager().addParkAssistanceListener(
                            mParkAssistanceListener);
                    mRvcAppServiceCameraInterface.addTrgLockOutStatusListener(mTrgLockOutStatusListener);
                    mRvcAppServiceCameraInterface.addDisplayViewListener(mIDisplayViewListenerInterface);
                    mLogUtility.info(CAMERA_RVC_MODEL_ONSERVICE_CONNECTED);
                    if (mIsVehicleModelSupported) {
                        mRvcAppServiceCameraInterface.getICameraOptionsManager()
                                .addCameraOptionsStatusListener(mCameraOptionStateListener);
                    }
                }
                if (mRvcAppServiceBaseAidl != null) {
                    mRvcAppServiceBaseAidl.registerAsyncConnection(mRvcListener);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onServiceConnected", e);
                mLogUtility.warn(CAMERA_RVC_MODEL_IMPL_REMOTE_EXCEPTION, e.toString());
            }
            mCameraRvcPresenter.updateBindStatus(CameraConstants.BIND_SUCCESS);
            log(TAG, "onServiceConnected: Camera Service connection success "
                    + mRvcAppServiceCameraInterface);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_SERVICE_CONNECTED);
        }

        /**
         * @brief Service disconnected callback for normal rvc.
         * @param name : name of the component
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "onServiceDisconnected: Service disconnected ");
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_SERVICE_DISCONNECTED);
            TraceLog.exitLog();
        }
    };

    /**
     * variable to store object of IParkAssistanceListener.
     */
    public class ParkAssistanceListenerStub extends IParkAssistanceListener.Stub {
        /**
         * @brief default constructor
         */
        ParkAssistanceListenerStub() {
            log(Log.INFO, NormalRvcAppServiceConstants.TAG, "ParkAssistanceListenerStub: ");
        }

        /**
         * @brief This api will be invoked on park info status change
         * @param parkInfo : byte[] value.
         */
        @Override
        public void onParkInfo(byte[] parkInfo) throws RemoteException {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "onParkInfo:" + Arrays.toString(parkInfo));
            if (parkInfo != null) {
                mCameraRvcPresenter.onParkInfo(parkInfo);
            }
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_ON_PARK_INFO, Arrays.toString(parkInfo));
            TraceLog.exitLog();
        }

        /**
         * @brief This api will be invoked on status pam change
         * @param statusPam : byte[] value.
         */
        @Override
        public void onStatusPam(byte[] statusPam) throws RemoteException {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "onStatusPam:" + Arrays.toString(statusPam));
            if (statusPam != null) {
                mCameraRvcPresenter.onStatusPam(statusPam);
            }
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_ON_STATUS_PAM, Arrays.toString(statusPam));
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Constructor of CameraRvcModelImpl
     */
    public CameraRvcModelImpl(ICameraRvcPresenter cameraRvcPresenter) {
        if (cameraRvcPresenter != null) {
            mCameraRvcPresenter = cameraRvcPresenter;
        }
        mLogUtility = LogUtility.getLogUtilityInstance(RVC_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to initialize Context.
     * @param context : context
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mNormalRvcServiceInterface = new NormalRvcServiceInterface(context);
        mNormalRvcServiceInterface.setServiceConnectionCallback(mCallback);
        mNormalRvcServiceInterface.bindRvcAppService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get camera status.
     * @return int : camera status
     */
    @Override
    public int getCameraStatus() {
        TraceLog.entryLog();
        int status = 0;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                status = mRvcAppServiceCameraInterface.getCameraStatus();
                mLogUtility.info(CAMERA_RVC_FRAGMENT_CAMERA_STATUS, status);
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method for print remote Exception log.
     * @param e Remote Exception
     */
    private void remoteExceptionLog(RemoteException e) {
        TraceLog.exceptionLog("Remote Exception", e);
        mLogUtility.warn(CAMERA_RVC_FRAGMENT_CAMERA_STATUS_REMOTE_EXCEPTION, e.toString());
    }

    /**
     * @brief Method for get camera status.
     * @return int : camera status
     */
    @Override
    public int getCameraType() {
        TraceLog.entryLog();
        int cameraType = 0;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                cameraType = mRvcAppServiceCameraInterface.getCameraType();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return cameraType;
    }

    /**
     * @brief Method to get Aux Camera Button Status
     * @return int : Aux Camera Button Status
     */
    @Override
    public int getAuxCameraButtonStatus() {
        TraceLog.entryLog();
        int auxButtonStatus = NormalRvcAppServiceConstants.IAuxCameraStatus.NOT_AVAILABLE;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                auxButtonStatus = mRvcAppServiceCameraInterface.getAuxCameraButtonStatus();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        mLogUtility.info(CAMERA_RVC_FRAGMENT_AUX_CAMERA_BTN_STATUS, auxButtonStatus);
        TraceLog.exitLog();
        return auxButtonStatus;
    }

    /**
     * @brief Method to get THA Status
     * @return int : THA Status
     */
    @Override
    public int getThaStatus() {
        TraceLog.entryLog();
        int thaStatus = NormalRvcAppServiceConstants.ITHAStatus.INITIAL;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                thaStatus = mRvcAppServiceCameraInterface.getThaStatus();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.log(Log.INFO, TAG, "CameraRvcModel: getThaStatus: " + thaStatus);
        mLogUtility.info(CAMERA_RVC_FRAGMENT_THA_STATUS, thaStatus);
        TraceLog.exitLog();
        return thaStatus;
    }

    /**
     * @brief Method to get GearEngaged Status
     * @return int : GearEngaged Status
     */
    @Override
    public int getGearEngagedStatus() {
        TraceLog.entryLog();
        int gearEngagedStatus = NormalRvcAppServiceConstants.IGearEngagedStatus.INITIALIZE;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                gearEngagedStatus = mRvcAppServiceCameraInterface.getGearEngagedStatus();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.log(Log.INFO, TAG, "CameraRvcModel: gearEngagedStatus: " + gearEngagedStatus);
        mLogUtility.info(CAMERA_RVC_FRAGMENT_GEAR_ENGAGED_STATUS, gearEngagedStatus);
        TraceLog.exitLog();
        return gearEngagedStatus;
    }

    /**
     * @brief Method to check trailer hitch assist function is available
     * @return boolean :  trailer hitch assist function available or not
     */
    @Override
    public boolean isTrailerHitchAssistFunctionAvailable() {
        TraceLog.entryLog();
        boolean isTrailerHitchAssistFunctionAvailable = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                isTrailerHitchAssistFunctionAvailable = mRvcAppServiceCameraInterface
                        .isTrailerHitchAssistFunctionAvailable();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.log(Log.INFO, TAG, "CameraRvcModel: isTrailerHitchAssistFunctionAvailable: "
                + isTrailerHitchAssistFunctionAvailable);
        mLogUtility.info(CAMERA_RVC_MODEL_IMP_IS_TRAILER_HITCH_ASSIST_FUNCTION_AVAILABLE,
                isTrailerHitchAssistFunctionAvailable);
        TraceLog.exitLog();
        return isTrailerHitchAssistFunctionAvailable;
    }

    /**
     * @brief Method to get video input status.
     * @return int : camera video input status
     */
    @Override
    public int getVideoInputStatus() {
        TraceLog.entryLog();
        int videoStatus = 0;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                videoStatus = mRvcAppServiceCameraInterface.getVideoInputStatus();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return videoStatus;
    }

    /**
     * @brief Method to start camera.
     * @param cameraView : Camera View Type
     */
    @Override
    public void startCamera(int cameraView) {
        TraceLog.entryLog();
        if (mRvcAppServiceCameraInterface != null) {
            try {
                mRvcAppServiceCameraInterface.startCamera(cameraView);
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get surface to draw text and button.
     * @return Surface : surface to draw text and icon.
     */
    @Override
    public Surface getSurface() {
        TraceLog.entryLog();
        Surface surface = null;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                surface = mRvcAppServiceCameraInterface.getSurface();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return surface;
    }

    /**
     * @brief Method to stop camera.
     */
    @Override
    public void stopCamera() {
        TraceLog.entryLog();
        if (mRvcAppServiceCameraInterface != null) {
            try {
                mRvcAppServiceCameraInterface.stopCamera();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Hatch open status of vehicle.
     * @return boolean : true/false open status value of hatch
     */
    @Override
    public boolean getHatchOpenedStatus() {
        TraceLog.entryLog();
        boolean hatchOpenedStatus = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                hatchOpenedStatus = mRvcAppServiceCameraInterface.getHatchOpenedStatus();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return hatchOpenedStatus;
    }

    /**
     * @brief Method to get vehicle configuration match status.
     * @return boolean : vehicle configuration match status.
     */
    @Override
    public boolean getVehicleConfigurationMatch() {
        TraceLog.entryLog();
        boolean isVehicleConfigurationMatch = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                isVehicleConfigurationMatch = mRvcAppServiceCameraInterface.getVehicleConfigurationMatch();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return isVehicleConfigurationMatch;
    }

    /**
     * @brief Method to get zoom button status
     * @return int : zoom button status
     */
    @Override
    public int getZoomButtonStatus() {
        TraceLog.entryLog();
        int zoomButtonStatus = -1;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                zoomButtonStatus = mRvcAppServiceCameraInterface.getZoomManager().getZoomButtonStatus();
                mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_ZOOM_BUTTON_STATUS, zoomButtonStatus);
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return zoomButtonStatus;
    }

    /**
     * @brief Method to set zoom button press status
     * @param isButtonPress : boolean value to denote if zoom button pressed
     */
    @Override
    public void setZoomButtonPressState(boolean isButtonPress) throws RemoteException {
        TraceLog.entryLog();
        if (mRvcAppServiceCameraInterface != null) {
            mRvcAppServiceCameraInterface.getZoomManager().setZoomButtonPressState(isButtonPress);
            log(Log.INFO, TAG, "setZoomButtonPressState: " + isButtonPress);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This class will handle all camera IRvcAppServiceListener callbacks.
     */
    public class RvcAppServiceListenerStub extends IRvcAppServiceListener.Stub {

        /**
         * @brief default constructor
         */
        RvcAppServiceListenerStub() {
            log(Log.INFO, NormalRvcAppServiceConstants.TAG, "RvcAppServiceListenerStub: ");
        }

        /**
         * @brief service ready callback for normal rvc.
         */
        @Override
        public void onServiceReady() {

        }

        /**
         * @brief camera status callback for normal rvc.
         * @param status : camera status
         */
        @Override
        public void onCameraStatusSet(int status) {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "onCameraStatusSet");
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_CAMERA_STATUS_SET);
            mCameraRvcPresenter.notifyCameraStatus(status);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This class will handle all IDtcListener callbacks.
     */
    public class DtcListenerStub extends IDtcListener.Stub {
        /**
         * @brief default constructor
         */
        DtcListenerStub() {
            log(Log.INFO, NormalRvcAppServiceConstants.TAG, "DtcListenerStub: ");
        }

        /**
         * @brief camera video input missing status callback for normal rvc.
         * @param miss : video input missing status of camera
         */
        @Override
        public void onVideoInputMissing(boolean miss) {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "onVideoInputMissing" + miss);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_VIDEO_INPUT_MISS, miss);
            mCameraRvcPresenter.notifyVideoInputMissing(miss);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to de-initialize Context
     */
    @Override
    public void deInitialize() {
        try {
            if (mRvcAppServiceBaseAidl != null) {
                mRvcAppServiceBaseAidl.unregisterAsyncConnection(mRvcListener);
            }
            if (mRvcAppServiceCameraInterface != null) {
                mRvcAppServiceCameraInterface.removeDtcListener(mDtcListener);
                mRvcAppServiceCameraInterface.removeHatchStatusListener(mHatchStatusListener);
                mRvcAppServiceCameraInterface.removeTouchControlListener(mITouchControlInfoListener);
                mRvcAppServiceCameraInterface.removeMoreCamsStatusListener(mMoreCamsStatusListener);
                mRvcAppServiceCameraInterface.removeSvcCameraIconStatusListener(mCameraIconStatusListener);
                mRvcAppServiceCameraInterface.removeShiftLeverPositionStatusListener(mShiftLeverPositionListener);
                mRvcAppServiceCameraInterface.removeDisplayViewListener(mIDisplayViewListenerInterface);
                mRvcAppServiceCameraInterface.getZoomManager().removeZoomButtonStatusListener(mZoomButtonListener);
                mRvcAppServiceCameraInterface.getParkingAssistanceManager().removeParkAssistanceListener(
                        mParkAssistanceListener);
                if (isVehicleModelSupported()) {
                    mRvcAppServiceCameraInterface.getICameraOptionsManager()
                            .removeCameraOptionsStatusListener(mCameraOptionStateListener);
                }
                mRvcAppServiceCameraInterface.removeTrgLockOutStatusListener(mTrgLockOutStatusListener);
                mLogUtility.info(CAMERA_RVC_MODEL_REMOVE_TRG_LISTNER);
            }
            if (mNormalRvcServiceInterface != null) {
                mNormalRvcServiceInterface.unbindRvcAppService();
            }
        } catch (RemoteException e) {
            remoteExceptionLog(e);
        }
    }

    /**
     * @brief Method to get vehicle model.
     * @return int : vehicle model
     */
    @Override
    public int getVehicleModel() {
        TraceLog.entryLog();
        int vehicleModel = CONST_ZERO;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                vehicleModel = mRvcAppServiceCameraInterface.getVehicleModel();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief Method to get park info.
     */
    @Override
    public void updateParkInfoStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get status pam.
     */
    @Override
    public void updateStatusPam() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start optional camera.
     * @param targetCamera : optional camera type
     * @param view : camera view
     */
    @Override
    public void startOptionalCamera(int targetCamera, int view) {
        TraceLog.entryLog();
        try {
            if (mRvcAppServiceCameraInterface != null) {
                if (mIsVehicleModelSupported) {
                    mRvcAppServiceCameraInterface.startOptionalCamera(targetCamera, view);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "mRvcAppServiceCameraInterface is null");
            }
        } catch (RemoteException e) {
            remoteExceptionLog(e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get optional camera details.
     * @return byte[] : optional camera types
     */
    @Override
    public byte[] getOptionalCamera() {
        TraceLog.entryLog();
        byte[] optionalCamera = null;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                optionalCamera = mRvcAppServiceCameraInterface.getICameraOptionsManager()
                        .getCameraOptions();
                mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS, Arrays.toString(optionalCamera));
            } catch (RemoteException e) {
                mLogUtility.warn(CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS_EXCEPTION);
                remoteExceptionLog(e);
            }
        } else {
            mLogUtility.warn(CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS_INTERFACE_NULL);
        }
        TraceLog.exitLog();
        return optionalCamera;
    }

    /**
     * @brief Method to get aux camera availability
     * @return Hashmap : aux1, aux2 camera availability
     */
    @Override
    public HashMap getAuxCameraAvailability() {
        TraceLog.entryLog();
        HashMap hashMap = null;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                hashMap = (HashMap) mRvcAppServiceCameraInterface.getAuxCameraAvailability();
                TraceLog.log(Log.INFO, TAG, "AuxCameraAvailability: " + hashMap.toString());
                mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_AUX_CAMERA_AVAILABILITY, hashMap.toString());
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return hashMap;
    }

    /**
     * @brief Method to get trailer camera availability
     * @return boolean : trailer camera availability
     */
    @Override
    public boolean getTrailerSvcAvailability() {
        TraceLog.entryLog();
        boolean trailerCamAvailability = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                trailerCamAvailability = mRvcAppServiceCameraInterface.getTrailerSvcAvailability();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return trailerCamAvailability;
    }

    /**
     * @brief Method to get backup camera availability
     * @return boolean : backup camera availability
     */
    @Override
    public boolean getBackupCamAvailability() {
        TraceLog.entryLog();
        boolean backupCamAvailability = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                backupCamAvailability = mRvcAppServiceCameraInterface.getBackupCamAvailability();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return backupCamAvailability;
    }

    /**
     * @brief Method to get surround view camera availability
     * @return boolean : surround view camera availability
     */
    @Override
    public boolean getSurroundViewCamAvailability() {
        TraceLog.entryLog();
        boolean surroundViewCamAvailability = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                surroundViewCamAvailability = mRvcAppServiceCameraInterface.getSurroundViewCamAvailability();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return surroundViewCamAvailability;
    }

    /**
     * @brief Method to get TRG availability
     * @return boolean : TRG availability
     */
    @Override
    public boolean getTrgAvailability() {
        TraceLog.entryLog();
        boolean trgAvailability = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                trgAvailability = mRvcAppServiceCameraInterface.getTrgAvailability();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return trgAvailability;
    }

    /**
     * @brief Method to set touch coordinates
     * @param isPressed : boolean value to denote if touch status pressed
     * @param screenCoords : Screen coordinate value
     */
    @Override
    public void setTouchEvent(boolean isPressed, PointValues screenCoords) throws RemoteException {
        TraceLog.entryLog();
        log(Log.INFO, CameraConstants.TAG, "Inside setTouchEvent");
        mRvcAppServiceCameraInterface.getTouchManager().OnTouchEvent(isPressed, screenCoords);
        TraceLog.exitLog();
    }

    /**
     * @brief This class will handle all IMoreCamsStatusListener callbacks.
     */
    public class MoreCamsStatusListenerStub extends IMoreCamsStatusListener.Stub {

        /**
         * @brief default constructor
         */
        MoreCamsStatusListenerStub() {
            TraceLog.log(Log.INFO, TAG, "MoreCamsStatusListenerStub");
        }

        /**
         * @brief This api will be invoked when more cams button status change
         * @param status : int value.
         * @param camera : int value.
         */
        @Override
        public void notifyMoreCamsStatusChanged(int status, int camera) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "notifyMoreCamsStatusChanged: status" + status);
            TraceLog.log(Log.INFO, TAG, "notifyMoreCamsStatusChanged: camera" + camera);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_NOTIFY_MORE_CAM_STATUS_CHANGED_STATUS, status);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_NOTIFY_MORE_CAM_STATUS_CHANGED_CAMERA, camera);
            mCameraRvcPresenter.notifyMoreCamPopupActivated(status, camera);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This class will handle all ICameraIconStatusListener callbacks.
     */
    public class CameraIconStatusListenerStub extends ISvcCameraIconStatusListener.Stub {

        /**
         * @brief default constructor
         */
        CameraIconStatusListenerStub() {
            TraceLog.log(Log.INFO, TAG, "CameraIconStatusListenerStub");
        }

        /**
         * @param status : int value.
         * @brief This api will be invoked when camera icon status change
         */

        @Override
        public void svcCameraIconStatusChanged(int iconGroup, boolean status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "svcCameraIconStatusChanged: status" + status);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_NOTIFY_CAMERA_ICON_STATUS_CHANGED_CAMERA_GROUP, iconGroup);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_NOTIFY_CAMERA_ICON_STATUS_CHANGED_STATUS, status);
            mCameraRvcPresenter.notifyCameraIconStatus(iconGroup, status);
            TraceLog.exitLog();

        }
    }

    /**
     * @brief This class will handle all ITrgLockOutPopupStatusListener callbacks.
     */
    public class TrgLockOutStatusListenerStub extends ITrgLockOutPopupStatusListener.Stub {

        /**
         * @brief default constructor
         */
        TrgLockOutStatusListenerStub() {
            TraceLog.log(Log.INFO, TAG, "TrgLockOutStatusListenerStub");
        }

        /**
         * @brief This api will be invoked when lockout status change
         * @param status : boolean value.
         */
        @Override
        public void notifyTrgLockOutPopupStatusChange(boolean status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "notifyTrgLockOutPopupStatusChange: status" + status);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_NOTIFY_LOCK_OUT_STATUS_CHANGED_STATUS, status);
            mCameraRvcPresenter.notifyLockOutPopupStatusChange(status);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief DisplayChange listener class
     */
    public class DisplayViewListenerInterface extends IDisplayViewListenerInterface.Stub {

        /**
         * @brief This api will be invoked in display view change
         * @param view : current svc display view.
         */
        @Override
        public void onDisplayViewChanged(final int view) {
            if (mCameraRvcPresenter != null) {
                mCameraRvcPresenter.onDisplayViewChanged(view);
                TraceLog.log(Log.WARN, "TestSini", "onGetDisplayView: " + view);
                mLogUtility.info(CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW_CHANGED, view);
            } else {
                TraceLog.log(Log.WARN, "TestSini", "onGetDisplayView: mCameraRvcPresenter null " + view);
                mLogUtility.info(CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW_PRESENTER_NULL, view);
            }

        }

    }

    /**
     * @brief Method for get roleChanged status.
     * @return int : camera status
     */
    @Override
    public boolean getTouchControlStatus() {
        TraceLog.entryLog();
        boolean isRoleChanged = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                isRoleChanged = mRvcAppServiceCameraInterface.getTouchControlStatus();
                log(Log.INFO, TAG, "getTouchControlStatus" + isRoleChanged);
                mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_TOUCH_CONTROL_STATUS, isRoleChanged);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Remote Exception", e);
                mLogUtility.warn(CAMERA_RVC_FRAGMENT_CAMERA_GET_TOUCH_CONTROL_STATUS_REMOTE_EXCEPTION, e.toString());
            }
        }
        TraceLog.exitLog();
        return isRoleChanged;
    }

    /**
     * @brief Method for get pnet vehicle model
     * @return int : pnet vehicle model
     */
    @Override
    public int getPnetVehicleModel() {
        TraceLog.entryLog();
        int pnetVehicleModel = CONST_ZERO;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                pnetVehicleModel = mRvcAppServiceCameraInterface.getPnetVehicleModel();
                log(Log.INFO, TAG, "getPnetVehicleModel" + pnetVehicleModel);
                mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_PNET_VEHICLE_MODEL, pnetVehicleModel);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Remote Exception", e);
                mLogUtility.warn(CAMERA_RVC_FRAGMENT_CAMERA_GET_PNET_VEHICLE_MODEL_REMOTE_EXCEPTION, e.toString());
            }
        }
        TraceLog.exitLog();
        return pnetVehicleModel;
    }

    /**
     * @brief Method to get cargo camera availability
     * @return boolean : cargo camera availability
     */
    @Override
    public boolean getCargoCamAvailability() {
        TraceLog.entryLog();
        boolean cargoCamAvailability = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                cargoCamAvailability = mRvcAppServiceCameraInterface.getChmslCamAvailability();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return cargoCamAvailability;
    }

    /**
     * @brief This class will handle all IHatchOpenStatusListener callbacks.
     */
    public class HatchStatusListenerStub extends IHatchOpenStatusListener.Stub {

        /**
         * @brief default constructor
         */
        HatchStatusListenerStub() {
            log(Log.INFO, NormalRvcAppServiceConstants.TAG, "HatchStatusListenerStub: ");
        }

        /**
         * @brief camera video input missing status callback for normal rvc.
         * @param isHatchOpened : hatch open status
         */
        @Override
        public void onHatchStatusChanged(boolean isHatchOpened) throws RemoteException {
            TraceLog.entryLog();
            log(Log.WARN, TAG, "onHatchStatusChanged" + isHatchOpened);
            TraceLog.log(Log.WARN, "TestSini", "onHatchStatusChanged CRVCMODEL: status" + isHatchOpened);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_ON_HATCH_STATUS_CHANGED, isHatchOpened);
            mCameraRvcPresenter.notifyHatchStatusChanged(isHatchOpened);
            TraceLog.exitLog();
        }

    }

    /**
     * @brief This class will handle all IHatchOpenStatusListener callbacks.
     */
    public class TouchInfoListenerStub extends ITouchControlInfoListener.Stub {

        /**
         * @brief default constructor
         */
        TouchInfoListenerStub() {
            log(Log.INFO, NormalRvcAppServiceConstants.TAG, "TouchInfoListenerStub: ");
        }

        /**
         * @brief onRoleChanged status notified in this method.
         */
        @Override
        public void onRoleChanged() throws RemoteException {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "onRoleChanged");
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_ON_ROLE_CHANGED);
            mCameraRvcPresenter.onRoleChanged();
        }
    }

    /**
     * @brief This class will handle all ICameraZoomButtonStatusListener callbacks.
     */
    public class ZoomButtonListenerStub extends ICameraZoomButtonStatusListener.Stub {
        /**
         * @brief default constructor
         */
        ZoomButtonListenerStub() {
            log(Log.INFO, NormalRvcAppServiceConstants.TAG, "ZoomButtonListenerStub: ");
        }

        /**
         * @brief camera zoom button status update callback for normal rvc.
         * @param state : zoom button status
         */
        @Override
        public void onZoomButtonStatusUpdate(int state) throws RemoteException {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "onZoomButtonStatusUpdate" + state);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_ON_ZOOM_BUTTON_STATUS_UPDATE, state);
            mCameraRvcPresenter.notifyZoomButtonStatusUpdate(state);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This class will handle all ICameraAppOptionsStatusListener callbacks.
     */
    public class CameraAppOptionListenerStub extends ICameraAppOptionsStatusListener.Stub {

        /**
         * @brief default constructor
         */
        CameraAppOptionListenerStub() {
            log(Log.INFO, NormalRvcAppServiceConstants.TAG, "CameraAppOptionListenerStub: ");
        }

        /**
         * @brief camera status set update.
         * @param status : camera state
         * @param camera : camera type
         */
        @Override
        public void onCameraStatusSet(int status, int camera) throws RemoteException {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "onCameraStatusSet status: " + status);
            log(Log.INFO, TAG, "onCameraStatusSet camera: " + camera);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_ON_CAMERA_STATUS_SET_STATUS, status);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_ON_CAMERA_STATUS_SET_CAMERA, camera);
            mCameraRvcPresenter.notifyOptionalCamStatus(status, camera);
            TraceLog.exitLog();

        }

        /**
         * @brief trailer view changed.
         * @param info : trailer info
         * @param view : trailer view type
         */
        @Override
        public void onTrailerViewStatusChanged(int info, int view) throws RemoteException {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "onTrailerViewStatusChanged info: " + info
                    + " : view :" + view);
            mCameraRvcPresenter.notifyTrailerCamStatus(info, view);
            TraceLog.exitLog();
        }

        /**
         * @brief aux camera button status callback for normal rvc.
         * @param status : aux camera button status
         */
        @Override
        public void notifyAuxCameraButtonStatus(int status) throws RemoteException {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "notifyAuxCameraButtonStatus" + status);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_AUX_CAM_BTN_STATUS, status);
            mCameraRvcPresenter.notifyAuxCameraButtonStatus(status);
            TraceLog.exitLog();
        }

        /**
         * @brief THA status callback for normal rvc.
         * @param status : THA status
         */
        @Override
        public void notifyThaStatus(int status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "CameraRvcModel: notifyThaStatus: " + status);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_THA_STATUS, status);
            mCameraRvcPresenter.notifyThaStatus(status);
            TraceLog.exitLog();
        }

        /**
         * @brief GearEngaged status callback for normal rvc.
         * @param status : GearEngaged status
         */
        @Override
        public void notifyGearEngagedStatus(int status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "CameraRvcModel: notifyGearEngagedStatus: " + status);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GEAR_ENGAGED_STATUS, status);
            mCameraRvcPresenter.notifyGearEngagedStatus(status);
            TraceLog.exitLog();
        }

        /**
         * @brief Trailer camera connection status callback for normal rvc.
         * @param status : TrailerSVC connection status
         */
        @Override
        public void notifyTrailerSvcConnectionStatus(boolean status) throws RemoteException {
            TraceLog.entryLog();
            log(Log.INFO, TAG, "notifyTrailerSvcConnectionStatus" + status);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_TRAILER_CAM_BTN_STATUS, status);
            mCameraRvcPresenter.notifyTrailerSvcConnectionStatus(status);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to get fav camera items.
     * @return int[] : fav camera array.
     */
    @Override
    public int[] getFavCamType() {
        TraceLog.entryLog();
        int[] mFavType = null;
        mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_FAV_CAM_TYPE);
        if (mRvcAppServiceCameraInterface != null) {
            try {
                mFavType = mRvcAppServiceCameraInterface.getFavouriteCameraList();
                mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_FAV_CAM_TYPE_VALUE, Arrays.toString(mFavType));
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Remote Exception", e);
                mLogUtility.warn(CAMERA_RVC_MODEL_IMPL_GET_FAV_CAM_TYPE_EXCEPTION);
            }
        }
        TraceLog.exitLog();
        return mFavType;
    }

    /**
     * @brief Api to get trailer svc program status
     * @return boolean : get Trailer SvcSettings ProgramS tatus
     */
    @Override
    public boolean getTrailerSvcSettingsProgramStatus() {
        boolean trailerSettingProgramStatus = false;
        try {
            trailerSettingProgramStatus = mRvcAppServiceCameraInterface.getTrailerSvcSettingsProgramStatus();
            TraceLog.log(Log.INFO, TAG, "TrailerSvcSettingsProgramStatus: " + trailerSettingProgramStatus);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SETTING_PROGRAM_STATUS, trailerSettingProgramStatus);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Remote Exception", e);
            mLogUtility.warn(CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SETTING_PROGRAM_STATUS_EXCEPTION);
        }
        return trailerSettingProgramStatus;
    }

    /**
     * @brief Api to get trailer svc connection status
     * @return boolean : get Trailer Svc connection status
     */
    @Override
    public boolean getTrailerSvcConnectionStatus() {
        boolean trailerSvcConnectionStatus = false;
        try {
            trailerSvcConnectionStatus = mRvcAppServiceCameraInterface.getTrailerSvcConnectionStatus();
            TraceLog.log(Log.INFO, TAG, "TrailerSvcConnectionStatus: " + trailerSvcConnectionStatus);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SVC_CON_STATUS, trailerSvcConnectionStatus);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Remote Exception", e);
            mLogUtility.warn(CAMERA_RVC_MODEL_IMPL_GET_TRAILER_SVC_CON_STATUS_EXCEPTION);
        }
        return trailerSvcConnectionStatus;
    }

    /**
     * @brief Method to send close button pressed status to NCD
     */
    @Override
    public void sendMoreCamsCloseButtonPressedStatusToDaemon() {
        TraceLog.entryLog();
        try {
            mRvcAppServiceCameraInterface.sendMoreCamsCloseButtonPressedStatusToDaemon();
            TraceLog.log(Log.INFO, TAG, "sendMoreCamsCloseButtonPressedStatusToDaemon");
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_SEND_MORE_CAMS_CLOSE_BUTTON_PRESS_TO_NCD);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Remote Exception", e);
            mLogUtility.warn(CAMERA_RVC_MODEL_IMPL_SEND_MORE_CAMS_CLOSE_BUTTON_PRESS_EXCEPTION);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get cargo camera availability
     * @return boolean : cargo camera availability
     */
    @Override
    public boolean getForwardCamAvailability() {
        TraceLog.entryLog();
        boolean forwardFacingCamAvailability = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                forwardFacingCamAvailability = mRvcAppServiceCameraInterface.getForwardCamAvailability();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return forwardFacingCamAvailability;
    }

    /**
     * @brief Method for get optional camera values.
     * @return HashMap : optional camera values.
     */
    @Override
    public HashMap getOptionalCameraValues() {
        TraceLog.entryLog();
        HashMap status = null;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                status = (HashMap) mRvcAppServiceCameraInterface.getOptionalCameraValues();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method for get trg lock out status.
     * @return boolean : trg lock out status.
     */
    @Override
    public boolean getTrgLockOutStatus() {
        TraceLog.entryLog();
        boolean trgStatus = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                trgStatus = mRvcAppServiceCameraInterface.getTrgLockOutPopupStatus();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        mLogUtility.info(CAMERA_RVC_MODEL_IMPL_GET_TRG_LOCK_OUT_STATUS, trgStatus);
        TraceLog.exitLog();
        return trgStatus;
    }

    /**
     * @brief Method for set more-cams selected category.
     * @param category : selected category
     */
    @Override
    public void setMoreCamsSelectedCategory(int category) {
        TraceLog.entryLog();
        if (mRvcAppServiceCameraInterface != null) {
            try {
                mRvcAppServiceCameraInterface.setMoreCamsSelectedCategory(category);
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get more-cams selected category.
     * @return int : more-cams selected category.
     */
    @Override
    public int getMoreCamsSelectedCategory() {
        TraceLog.entryLog();
        int moreCamsCategory = 0;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                moreCamsCategory = mRvcAppServiceCameraInterface.getMoreCamsSelectedCategory();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return moreCamsCategory;
    }

    /**
     * @brief Method for set more-cams popup status.
     * @param status : more-cams popup status
     */
    @Override
    public void setIsMoreCamsPopupActive(boolean status) {
        TraceLog.entryLog();
        if (mRvcAppServiceCameraInterface != null) {
            try {
                mRvcAppServiceCameraInterface.setIsMoreCamsPopupActive(status);
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the status of termination of camera hmi.
     * @param status : camera activity termination status
     */
    @Override
    public void setIsFinishHmiSequenceStarted(boolean status) {
        TraceLog.entryLog();
        if (mRvcAppServiceCameraInterface != null) {
            try {
                mRvcAppServiceCameraInterface.setIsFinishHmiSequenceStarted(status);
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get Aux camera activation status.
     * @return boolean : aux camera activation status
     */
    @Override
    public boolean getAuxCameraActivationStatus() {
        TraceLog.entryLog();
        boolean mAuxcamActivationStatus = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                mAuxcamActivationStatus = mRvcAppServiceCameraInterface.getAuxCameraActivationStatus();
                mLogUtility.info(CAMERA_RVC_FRAGMENT_AUX_CAMERA_ACTIVATION_STATUS, mAuxcamActivationStatus);
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return mAuxcamActivationStatus;
    }

    /**
     * @brief Method to get camera icon status
     * @return hahmap : camera icon status
     */
    @Override
    public HashMap getCameraIconStatus() {
        TraceLog.entryLog();
        HashMap iconStatus = null;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                iconStatus = (HashMap) mRvcAppServiceCameraInterface.getCameraIconStatus();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return iconStatus;
    }

    /**
     * @brief Method to get system config change status.
     * @return boolean : system config change status.
     */
    @Override
    public boolean getSystemConfigChangedStatus() {
        TraceLog.entryLog();
        boolean systemConfigChangeStatus = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                systemConfigChangeStatus = mRvcAppServiceCameraInterface.getSystemConfigChangedStatus();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return systemConfigChangeStatus;
    }

    /**
     * @brief Method to get last started optional camera
     * @return int : last started camera.
     */
    @Override
    public int getLastStartedOptionalCamera() {
        TraceLog.entryLog();
        int lastStartedOptionalCamera = 0;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                lastStartedOptionalCamera = mRvcAppServiceCameraInterface.getLastStartedOptionalCamera();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return lastStartedOptionalCamera;
    }

    /**
     * @brief Method to get current display view
     * @return int : current svc display view.
     */
    @Override
    public int getDisplayView() {
        TraceLog.entryLog();
        int svcDisplayView = -1;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                svcDisplayView = mRvcAppServiceCameraInterface.getDisplayView();
                mLogUtility.info(CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW, svcDisplayView);
            } catch (RemoteException e) {
                mLogUtility.info(CAMERA_RVC_MODEL_IMP_GET_DISPLAY_VIEW_EXCEPTION, svcDisplayView);
            }

        }
        TraceLog.exitLog();
        return svcDisplayView;
    }




    /**
     * @brief Method to get reverse gear insert status
     * @return boolean : reverse gear activation status.
     */
    @Override
    public boolean getReverseGearActivatedStatus() {
        TraceLog.entryLog();
        boolean revStatus = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                revStatus = mRvcAppServiceCameraInterface.getReverseGearActivatedStatus();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        }
        TraceLog.exitLog();
        return revStatus;
    }

    /**
     * @brief Method to check all cameras closed
     * @return boolean :  all cameras closed or not
     */
    @Override
    public boolean isAllCamerasAreClosed() {
        TraceLog.entryLog();
        boolean isAllCameraClosed = false;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                isAllCameraClosed = mRvcAppServiceCameraInterface.isAllCamerasAreClosed();
                mLogUtility.info(CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_IS_ALL_CAMERA_CLOSED, isAllCameraClosed);
            } catch (RemoteException e) {
                mLogUtility.info(CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_IS_ALL_CAMERA_CLOSED_EXCEPTION,
                        e.getLocalizedMessage());
            }

        }
        TraceLog.exitLog();
        return isAllCameraClosed;
    }

    @Override
    public int getVehicleModelYear() {
        TraceLog.entryLog();
        int vehicleModelYear = 0;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                vehicleModelYear = mRvcAppServiceCameraInterface.getVehicleModelYear();
                mLogUtility.info(CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_VEHICLE_MODEL_YEAR, vehicleModelYear);
            } catch (RemoteException e) {
                mLogUtility.warn(CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_VEHICLE_MODEL_YEAR_EXCEPTION,
                        e.getLocalizedMessage());
            }

        }
        TraceLog.exitLog();
        return vehicleModelYear;
    }

    /**
     * @brief Method to current vehicle model is supported or not
     * @return boolean :  true/false
     */
    @Override
    public boolean isVehicleModelSupported() {
        boolean isSupported = false;
        if (mVehicleModel == DT25 && mVehicleModelYear >= DT25_MODEL_YEAR) {
            isSupported = true;
        } else if (mPnetVehicleModel == DJ || mPnetVehicleModel == DT || mPnetVehicleModel == D2) {
            isSupported = true;
        } else {
            mLogUtility.info(CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_IS_VEHICLE_MODEL_SUPPORTED_FALSE);
        }
        mLogUtility.info(CameraHmiLogIds.CAMERA_RVC_MODEL_IMP_IS_VEHICLE_MODEL_SUPPORTED, isSupported);
        TraceLog.log("isVehicleModelSupported" + isSupported);
        return isSupported;
    }

    /**
     * @brief Method to get camera launch mode
     * @return int : launch mode.
     */
    @Override
    public int getCameraLaunchMode() {
        TraceLog.entryLog();
        int mLaunchMode = 0;
        if (mRvcAppServiceCameraInterface != null) {
            try {
                mLaunchMode = mRvcAppServiceCameraInterface.getICameraOptionsManager().getCameraLaunchMode();
            } catch (RemoteException e) {
                remoteExceptionLog(e);
            }
        } else {
            mLogUtility.warn(CAMERA_RVC_MODEL_IMPL_GET_OPTIONAL_CAMERAS_INTERFACE_NULL);
        }
        TraceLog.exitLog();
        return mLaunchMode;
    }

    /**
     * @brief Method to set camera launch mode
     * @param launchMode : launch mode
     */
    @Override
    public void setCameraLaunchMode(int launchMode) {
        if (mRvcAppServiceCameraInterface != null) {
            try {
                mLogUtility.info(CameraHmiLogIds.CAMERA_RVC_FRAGMENT_SET_CAMERA_LAUNCH_MODE, launchMode);
                mRvcAppServiceCameraInterface.getICameraOptionsManager().setLaunchMode(launchMode);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Remote Exception", e);
            }
        }
    }

    /**
     * @brief This class will handle all IShiftLeverPositionListener callbacks.
     */
    public class ShiftLeverPositionListenerStub extends IShiftLeverPositionListener.Stub {

        /**
         * @brief default constructor
         */
        ShiftLeverPositionListenerStub() {
            log(Log.INFO, NormalRvcAppServiceConstants.TAG, "ShiftLeverPositionListenerStub: ");
        }

        /**
         * @brief lever position status to hmi.
         * @param status : lever position status
         */
        @Override
        public void onLeverPositionStatusChanged(int status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onLeverPositionStatusChanged: " + status);
            mLogUtility.info(CAMERA_RVC_MODEL_IMPL_ON_LEVER_POSITION_STATUS_CHANGED, status);
            mCameraRvcPresenter.notifyLeverPositionChanged(status);
            TraceLog.exitLog();
        }

    }
}
