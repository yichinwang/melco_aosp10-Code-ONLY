/**
 * @file CameraRvcModel.java
 * @brief CameraRvcModel provides all functionality related to Camera Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Elakiya R
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model.cameramode;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility.ENG_MODE_HMI_FUNCTION_ID;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.view.Surface;

import com.mitsubishielectric.ahu.app.engmode.common.components.CameraUtils;
import com.mitsubishielectric.ahu.app.engmode.common.components.Util;
import com.mitsubishielectric.ahu.app.engmode.common.constants.CameraConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.presentation.presenter.ICameraRvcPresenter;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceBaseAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceCameraInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMCameraConfigListInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayConfigInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayControlInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEMDisplayInfoListInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.engineeringmode.IEngineeringModeInterface;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class CameraRvcModel implements ICameraRvcModel {
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * variable to store object of ICameraRvcPresenter.
     */
    private ICameraRvcPresenter mCameraRvcPresenter;

    /**
     * Instance of IEngineeringModeInterface.
     */
    private IEngineeringModeInterface mIEngineeringModeInterface;

    /**
     * Instance of IEMCameraConfigInterface.
     */

    private IEMCameraConfigInterface mCameraConfigInterface;

    /**
     * Instance of IEMCameraConfigInterface.
     */
    private IEMDisplayInfoListInterface mDisplayInfoListInterface;

    /**
     * Instance of IEMDisplayConfigInterface.
     */

    private IEMDisplayConfigInterface mDisplayConfigInterface;

    /**
     * Instance of IEMDisplayControlInterface.
     */
    private IEMDisplayControlInterface mDisplayControlInterface;

    /**
     * Instance of IEMCameraConfigListInterface.
     */
    private IEMCameraConfigListInterface mCameraConfigListInterface;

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
     * Member variable to hold the instance of Context.
     */
    private Context mContext;

    /**
     * Instance of IUtil class.
     */
    private Util mUtil = new Util();

    /**
     * variable to store callback of IServiceConnectionCallback.
     */
    private NormalRvcServiceInterface.IServiceConnectionCallback mCallback = new
            NormalRvcServiceInterface.IServiceConnectionCallback() {

        /**
         * @param name    : name of the component.
         * @param service : service object.
         * @brief Service connected callback for normal rvc.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mRvcAppServiceCameraInterface = mNormalRvcServiceInterface.getCameraInterface();
            mRvcAppServiceBaseAidl = IRvcAppServiceBaseAidl.Stub
                    .asInterface(service);
            try {
                mRvcAppServiceBaseAidl.registerAsyncConnection(mRvcListener);

            } catch (RemoteException exception) {
                mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_REMOTE_EXCEPTION, exception.toString());
            } catch (IllegalStateException exception) {
                mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_ILLEGALSTATE_EXCEPTION, exception.toString());
            }
            mCameraRvcPresenter.updateBindStatus(CameraConstants.BIND_SUCCESS);
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_SERVICE_CONNECTED);
        }

        /**
         * @param name : name of the component
         * @brief Service disconnected callback for normal rvc.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_SERVICE_DISCONNECTED);
            TraceLog.exitLog();
            }
    };

    /**
     * Variable to store object of IRvcAppServiceListener stub
     */
    private IRvcAppServiceListener mRvcListener = new IRvcAppServiceListener.Stub() {
        /**
         * @brief Service ready callback for normal rvc.
         */
        @Override
        public void onServiceReady() {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief camera status set callback for normal rvc.
         * @param status : status of camera
         */
        @Override
        public void onCameraStatusSet(int status) {
            TraceLog.entryLog();
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_CAMERA_STATUS_SET);
            mCameraRvcPresenter.notifyCameraStatus(status);
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor of CameraRvcModelImpl
     */
    public CameraRvcModel(ICameraRvcPresenter cameraRvcPresenter) {
        mCameraRvcPresenter = cameraRvcPresenter;
        mLogUtility = LogUtility.getLogUtilityInstance(ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Bind method of Camera Service.
     * @param context : context of CameraRvcModel
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_INITIALIZE);
        mNormalRvcServiceInterface = new NormalRvcServiceInterface(context);
        mNormalRvcServiceInterface.setServiceConnectionCallback(mCallback);
        mNormalRvcServiceInterface.bindRvcAppService();
        TraceLog.exitLog();
    }

    /**
     *
     * @brief Bind method of get Surface.
     */
    @Override
    public Surface getSurface() {
        TraceLog.entryLog();
        Surface surface = null;
        try {
            surface = mRvcAppServiceCameraInterface.getSurface();
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GETSURFACE,
                    "EngModeHMICamera surface" + surface);
        } catch (RemoteException e) {
            mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
        return surface;
    }

    /**
     * @brief Bind method to end Camera Config.
     * @param status : boolean whether to save camera settings data
     */
    @Override
    public void endConfig(boolean status) {
        TraceLog.entryLog();
        try {
            if (mRvcAppServiceCameraInterface != null && mIEngineeringModeInterface != null) {
                mIEngineeringModeInterface.endConfig(status);
                mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_ENDCONFIG,
                        "EngModeHMICamera endconfig enable config status" + status);
            } else {
                mLogUtility.info(EngModeLogIds
                                .CAMERA_RVC_MODEL_IMPL_ENDCONFIG_RVCAPPSERVICE_OR_IENGMODEINTERFACE_NULL);
            }
        } catch (RemoteException e) {
            mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to de-initialize Context
     */
    @Override
    public void deInitialize() {
        try {
            mRvcAppServiceBaseAidl.unregisterAsyncConnection(mRvcListener);
            mNormalRvcServiceInterface.unbindRvcAppService();
            mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_DEINTIALIZE);
        } catch (RemoteException e) {
            mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_REMOTE_EXCEPTION, e.toString());
        }
    }

    @Override
    public void setCameraModeInfo(int propertyId, int value) {
        try {
            if (mDisplayControlInterface != null) {
                switch (propertyId) {
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_BRIGHTNESS:
                        mDisplayControlInterface.setBrightness(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_HUE:
                        mDisplayControlInterface.setHue(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_CONTRAST:
                        mDisplayControlInterface.setContrast(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_SCALE:
                        mDisplayControlInterface.setScaling(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_ASPECT:
                        mDisplayControlInterface.setAppear(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_X:
                        mDisplayControlInterface.setStartPositionX(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_Y:
                        mDisplayControlInterface.setStartPositionY(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_TOP:
                        mDisplayControlInterface.setTop(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_BOTTOM:
                        mDisplayControlInterface.setDown(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_LEFT:
                        mDisplayControlInterface.setLeft(value);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_RIGHT:
                        mDisplayControlInterface.setRight(value);
                        break;
                    default:
                        mLogUtility.warn(EngModeLogIds
                                        .ENG_MODE_INVALID_PROPERTYID, propertyId);
                        break;
                }
                mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_SET_CAMERAMODEINFO,
                        "EngModeHMICamera set camera mode info" + mContext.getResources()
                                .getString(mUtil.propertyToString(propertyId)) + ":" + value);
            } else {
                mLogUtility.warn(EngModeLogIds
                                .CAMERA_RVC_MODEL_IMPL_SET_CAMERAMODEINFO_DISPLAYCONTROLINTERFACE_NULL);
            }
        } catch (RuntimeException exception) {
            mLogUtility.warn(EngModeLogIds
                            .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_SET_CAMERAMODEINFO_RUNTIME_EXCEPTION,
                    exception.toString());
        } catch (RemoteException e) {
            mLogUtility.warn(EngModeLogIds
                            .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_SET_CAMERAMODEINFO_ERROR,
                    e.toString());
        }
    }

    @Override
    public String getCameraModeInfo(int propertyId) {
        String value = EngModeHmiConstants.CAMERA_DEFAULT_VALUE;
        try {
            if (mDisplayControlInterface != null) {
                switch (propertyId) {
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_BRIGHTNESS:
                        value = String.valueOf(mDisplayControlInterface.getBrightness());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_HUE:
                        value = String.valueOf(mDisplayControlInterface.getHue());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_SATURATION:
                        value = String.valueOf(mDisplayControlInterface.getSaturation());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_CONTRAST:
                        value = String.valueOf(mDisplayControlInterface.getContrast());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_SCALE:
                        value = String.valueOf(mDisplayControlInterface.getScaling());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_ASPECT:
                        value = String.valueOf(mDisplayControlInterface.getAppear());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_X:
                        value = String.valueOf(mDisplayControlInterface.getStartPositionX());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_POSITION_SATRT_Y:
                        value = String.valueOf(mDisplayControlInterface.getStartPositionY());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_TOP:
                        value = String.valueOf(mDisplayControlInterface.getTop());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_BOTTOM:
                        value = String.valueOf(mDisplayControlInterface.getDown());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_LEFT:
                        value = String.valueOf(mDisplayControlInterface.getLeft());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_PIXEL_CUT_RIGHT:
                        value = String.valueOf(mDisplayControlInterface.getRight());
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_CAMERA_RESOLUTION:
                        value = String.valueOf(mCameraConfigInterface.getCameraResolutionWidth())
                                + " x " + mCameraConfigInterface.getCameraResolutionHeight();
                        CameraUtils.getInstance().setPixelTopBottomMaxValue(
                                mCameraConfigInterface.getCameraResolutionHeight()
                                        - EngModeHmiConstants.CAMERA_PIXEL_CUT_MIN_VALUE);
                        CameraUtils.getInstance().setPixelLeftRightMaxValue(
                                mCameraConfigInterface.getCameraResolutionWidth()
                                        - EngModeHmiConstants.CAMERA_PIXEL_CUT_MIN_VALUE);
                        break;
                    case EngModeHmiConstants.EngModeMainList.CAMERAMODE_DISPLAY_RESOLUTION:
                        value = String.valueOf(mDisplayConfigInterface.getDisplayResolutionWidth())
                                + " x " + mDisplayConfigInterface.getDisplayResolutionHeight();
                        CameraUtils.getInstance().setStartPositionX(
                                mDisplayConfigInterface.getDisplayResolutionWidth());
                        CameraUtils.getInstance().setStartPositionY(
                                mDisplayConfigInterface.getDisplayResolutionHeight());
                        break;
                    default:
                        value = EngModeHmiConstants.CAMERA_DEFAULT_VALUE;
                        break;
                }
                mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_CAMERAMODEINFO,
                        "EngModeHMICamera get camera mode info" + mContext.getResources()
                                .getString(mUtil.propertyToString(propertyId)) + ":" + value);
            } else {
                mLogUtility.warn(EngModeLogIds
                                .CAMERA_RVC_MODEL_IMPL_GET_CAMERAMODEINFO_DISPLAYCONTROLINTERFACE_NULL);
            }
        } catch (RemoteException e) {
            mLogUtility.warn(EngModeLogIds
                            .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_GET_CAMERAMODEINFO_ERROR,
                    e.toString());
        }
        return value;
    }

    /**
     * @brief Called when Engmode paramter is enabled or disabled
     * @param checkedStatus : boolean value status of check and unchecked.
     * @param context : Context of Fragment
     */
    @Override
    public boolean setEngModeStatus(Context context, boolean checkedStatus) {
        boolean status = false;
        mContext = context;
        if (mNormalRvcServiceInterface != null && mNormalRvcServiceInterface.getCameraInterface() != null) {
            try {
                if (checkedStatus) {
                    status = mNormalRvcServiceInterface.getCameraInterface().enableEngineeringMode();
                    if (status) {
                        mIEngineeringModeInterface = mRvcAppServiceCameraInterface.getEngineeringMode();
                        getCameraConfigList(false);
                    }
                    mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_SET_ENGMODESTATUS,
                            "EngModeHMICamera Enable EngMode status result" + status);
                } else {
                    status = mNormalRvcServiceInterface.getCameraInterface().disableEngineeringMode();
                    mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_SET_ENGMODESTATUS,
                            "EngModeHMICamera Disable EngMode status result" + status);
                }
            } catch (RemoteException e) {
                mLogUtility.warn(EngModeLogIds
                                .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_SET_ENGMODESTATUS_ERROR,
                        e.toString());
            }
        } else {
            mLogUtility.warn(EngModeLogIds
                            .CAMERA_RVC_MODEL_IMPL_SET_ENGMODESTATUS_NORMALRVCSERVICEINTERFACE_NULL,
                    "EngModeHMICamera Set EngMode status NormalRVCService Interface is null"
                            + mNormalRvcServiceInterface);
        }
        return status;
    }

    /**
     * @brief Called to get EngModeConfiglist
     */
    public IEMCameraConfigListInterface getCameraConfigList(boolean isExternal) {
        try {
            if (mIEngineeringModeInterface != null) {
                mCameraConfigListInterface = mIEngineeringModeInterface.getCameraConfigList(isExternal);
                String cameraConfigListInterface = "EngModeHMICamera CameraConfigListInterface "
                        + mCameraConfigListInterface;
                mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_CAMERACONFIG_LIST, cameraConfigListInterface);

                if (mCameraConfigListInterface != null) {
                    if (mCameraConfigListInterface.getSize() == 0) {
                        setEngModeStatus(mContext, false);
                    } else {
                        mCameraConfigInterface = mCameraConfigListInterface.getItem(0);
                        String cameraConfigInterface = "EngModeHMICamera CameraConfigInterface "
                                + mCameraConfigInterface;
                        mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_CAMERACONFIG_INTERFACE,
                                cameraConfigInterface);
                    }
                } else {
                    mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_CAMERACONFIGLIST_NULL);
                }
                if (mCameraConfigInterface != null) {
                    mDisplayInfoListInterface = mCameraConfigInterface.select();
                    String displayInfoListInterface = "EngModeHMICamera DisplayInfoListInterface "
                            + mDisplayInfoListInterface;
                    mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_DISPLAYINFOLIST,
                            displayInfoListInterface);

                } else {
                    mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_CAMERACONFIGINTERFACE_NULL,
                            "EngModeHMICamera CameraConfigInterface is null");
                }
                if (mDisplayInfoListInterface != null) {
                    if (mDisplayInfoListInterface.getSize() == 0) {
                        setEngModeStatus(mContext, false);
                    } else {
                        mDisplayConfigInterface = mDisplayInfoListInterface.getItem(0);
                        String displayConfigInterface = "EngModeHMICamera DisplayConfigInterface "
                                + mDisplayConfigInterface;
                        mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_DISPLAYCONFIGINTERFACE,
                                displayConfigInterface);
                    }
                } else {
                    mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_DISPLAYINFOLIST_NULL,
                            "EngModeHMICamera DisplayInfoListInterface is null");
                }
                if (mDisplayConfigInterface != null) {
                    mDisplayControlInterface = mDisplayConfigInterface.select();
                    String displayControlInterface = "EngModeHMICamera DisplayControlInterface "
                            + mDisplayControlInterface;
                    mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_DISPLAYCONTROLINTERFACE,
                            displayControlInterface);
                } else {
                    mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_DISPLAYCONFIGINTERFACE_NULL);
                }
            } else {
                mLogUtility.warn(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_GET_CAMERACONFIGLIST_IENGMODEINTERFACE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(EngModeLogIds
                            .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_GET_CAMERACONFIGLIST_ERROR,
                    remoteException.toString());
        }
        return mCameraConfigListInterface;
    }


    @Override
    /**
     * @brief Called to set the Saturation
     * @param camerainfoSaturation : property id
     * @param value : value to set saturation level
     */
    public void setSaturation(int camerainfoSaturation, float value) {
        try {
            if (mDisplayControlInterface != null) {
                mDisplayControlInterface.setSaturation(Math.round(value));
                String valueString = "EngModeHMICamera get Saturation info" + mContext.getResources()
                        .getString(mUtil.propertyToString(camerainfoSaturation)) + ":" + value;
                mLogUtility.info(EngModeLogIds.CAMERA_RVC_MODEL_IMPL_SET_SATURATION, valueString);
            } else {
                mLogUtility.info(EngModeLogIds
                                .CAMERA_RVC_MODEL_IMPL_SET_SATURATION_DISPLAYCONTROLINTERFACE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(EngModeLogIds
                            .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_SET_SATURATION_ERROR,
                    remoteException.toString());
        }
    }

    @Override
    /**
     * @brief Called to export Camera Mode configuration
     */
    public boolean exportCameraConfiguration(Context context) {
        boolean result = EngModeHmiConstants.CAMERA_DEFAULT_RESULT_VALUE;
        mContext = context;
        if (mIEngineeringModeInterface != null) {
            try {
                result = mIEngineeringModeInterface.exportConfig();
                mLogUtility.info(EngModeLogIds
                                .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_EXPORTCAMERACONFIG_RESULT,
                        result);
            } catch (IllegalStateException illegalStateException) {
                mLogUtility.warn(EngModeLogIds
                                .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_EXPORTCAMERACONFIG_ERROR,
                        illegalStateException.toString());
            } catch (RemoteException remoteException) {
                mLogUtility.warn(EngModeLogIds
                                .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_EXPORTCAMERACONFIG_ERROR,
                        remoteException.toString());
            }
        } else {
            mLogUtility.debug(EngModeLogIds
                            .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_EXPORTCAMERACONFIG_IENGMODEINTERFACE_NULL);
        }
        return result;
    }


    @Override
    /**
     * @brief Called to get EngMode status in Camera Mode
     */
    public Boolean getEngModeStatus() {
        Boolean value = Boolean.FALSE;
        if (mNormalRvcServiceInterface != null && mNormalRvcServiceInterface
                .getCameraInterface() != null) {
            try {
                value = mNormalRvcServiceInterface.getCameraInterface()
                        .isEngineeringMode();
                mLogUtility.info(EngModeLogIds
                        .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_GETENGMODESTATUS_VALUE, value);
            } catch (RemoteException e) {
                mLogUtility.warn(EngModeLogIds
                                .ENG_MODE_NORMAL_RVC_SERVICE_MANAGER_GET_ENGMODESTATUS_ERROR,
                        e.toString());
            }
        }
        return value;
    }

}
