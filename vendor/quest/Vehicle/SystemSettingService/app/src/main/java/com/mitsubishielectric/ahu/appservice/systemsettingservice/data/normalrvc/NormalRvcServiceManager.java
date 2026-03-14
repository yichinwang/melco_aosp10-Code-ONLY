/**
 * @file NormalRvcServiceManager.java
 * @brief NormalRvcServiceManager provides all functionality related to Camera Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author ViveK V T
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.normalrvc;

import static com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant.DEFAULT_INT_VALUE;
import static com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant.INITIAL_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSvcSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.NormalRvcServiceInterface.IServiceConnectionCallback;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Arrays;

/**
 * @brief NormalRvcServiceManager provides all functionality related to Camera Service.
 */
public class NormalRvcServiceManager extends ICameraSettingsNotificationAidl.Stub implements
        IServiceConnectionCallback, INormalRvcServiceManager {

    /**
     * Constant to hold the message mNormalRvcServiceInterface  is null.
     */
    private static final String NORMAL_RVC_SERVICE_INTERFACE_NULL = "mNormalRvcServiceInterface  is null";

    /**
     * Constant to hold the message SettingsInterface is null.
     */
    private static final String SETTINGS_INTERFACE_NULL = "SettingsInterface is null";

    /**
     * Variable to hold the status of Trailer connection.
     */
    private boolean mConnectionStatus = false;

    /**
     * Constant to hold the message Volume.
     */
    private static final String VOLUME = "Volume";

    /**
     * Member variable to hold the static instance of NormalRvcServiceManager.
     */
    private static final NormalRvcServiceManager NORMAL_RVC_SERVICE_MANAGER = new NormalRvcServiceManager();

    /**
     * Member variable to hold the  instance of NormalRvcServiceInterface.
     */
    private NormalRvcServiceInterface mNormalRvcServiceInterface;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Member variable to store instance of
     * Instance of RemoteCallbackList
     */
    private ICameraSvcSettingsNotificationAidl mCameraSvcSettingsNotificationAidl
            = new ICameraSvcSettingsNotificationAidl.Stub() {
                /**
                 * @brief Method to notify Delay Status
                 * @param status : Boolean
                 */
                @Override
        public void notifySvcDelayStatus(boolean status) throws RemoteException {
                    entryLog();
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                        .SVC_DELAY, status ? VsmServiceConstants.SvcDelay.ON :
                        VsmServiceConstants.SvcDelay.OFF);
                    exitLog();
                }

                @Override
                public void notifySvcGuidelineStatus(boolean status) throws RemoteException {
                    entryLog();
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .SVC_GUIDELINES, status ? VsmServiceConstants.SvcGuideline.ON :
                            VsmServiceConstants.SvcGuideline.OFF);
                    exitLog();
                }

                /**
                * @brief Method to notify static Guideline Status.
                * @param status : Boolean status
                */
                @Override
        public void notifySvcStaticGuidelineStatus(boolean status) throws RemoteException {
                    entryLog();
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .NORMAL_RVC_NOTIFY_SVC_GUIDELINE_STATUS, status);
                    if (status) {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                                .PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES, VsmServiceConstants.FwdFacingCameraGuideLine
                                .ON);
                    } else {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                                        .PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES,
                                VsmServiceConstants.FwdFacingCameraGuideLine.OFF);
                    }
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                                    .PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES,
                            status ? VsmServiceInterfaceConstants.GuidelineStatus.ON :
                                    VsmServiceInterfaceConstants.GuidelineStatus.OFF);

                    exitLog();
                }

                /**
                 * @brief Method to notify static Guideline Status.
                 * @param status : Boolean status
                 */
                @Override
        public void notifyChmslGuidelineStatus(boolean status) throws RemoteException {
                    entryLog();
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .NORMAL_RVC_NOTIFY_CHMS_GUIDELINE_STATUS, status);
                    if (status) {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                                .CAMERA_CHMSL_GUIDEANCELINE, VsmServiceConstants.FwdFacingCameraGuideLine
                                .ON);
                    } else {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                                .CAMERA_CHMSL_GUIDEANCELINE, VsmServiceConstants.FwdFacingCameraGuideLine.OFF);
                    }
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .CAMERA_CHMSL_GUIDEANCELINE, status ? VsmServiceInterfaceConstants.GuidelineStatus.ON :
                            VsmServiceInterfaceConstants.GuidelineStatus.OFF);

                    exitLog();
                }

                /**
                 * @brief Method to notify static Guideline Status.
                 * @param status : Boolean status
                 */
                @Override
        public void notifyDynamicChmslCenterlineStatus(boolean status) throws RemoteException {
                    entryLog();
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .NORMAL_RVC_NOTIFY_CHMS_CENTRELINE_STATUS, status);
                    if (status) {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                                .CAMERA_CHMSL_DYNAMIC_CENTERLINE, VsmServiceConstants.FwdFacingCameraGuideLine
                                .ON);
                    } else {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                                .CAMERA_CHMSL_DYNAMIC_CENTERLINE, VsmServiceConstants.FwdFacingCameraGuideLine.OFF);
                    }
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .CAMERA_CHMSL_DYNAMIC_CENTERLINE, status ? VsmServiceInterfaceConstants.GuidelineStatus.ON :
                            VsmServiceInterfaceConstants.GuidelineStatus.OFF);

                    exitLog();
                }

                /**
                 * @brief This method is used to notify trailer settings values.
                 * @param trailerSettings : integer array
                 */
                @Override
        public void notifyTrailerSettingsValues(int[] trailerSettings) throws RemoteException {
                    entryLog();
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "Notify Trailer Settings Data:");
                    if (trailerSettings.length > 0) {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "Notify Trailer SVC Settings Data: " + Arrays.toString(trailerSettings));
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(SysInterfaceConstant.Kind
                                .TRAILER_CAMERA_HEIGHT, trailerSettings[1]);
                        SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT,
                                trailerSettings[1]);
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(SysInterfaceConstant.Kind.TRAILER_LENGTH, trailerSettings[2]);
                        SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind.TRAILER_LENGTH,
                                trailerSettings[2]);
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(SysInterfaceConstant.Kind.TRAILER_TYPE, trailerSettings[3]);
                        SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind.TRAILER_TYPE,
                                trailerSettings[3]);
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(SysInterfaceConstant.Kind.TRAILER_WIDTH, trailerSettings[4]);
                        SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind.TRAILER_WIDTH,
                                trailerSettings[4]);
                    }
                    exitLog();
                }

                /**
                 * @brief This method is used to notify the trailer SVC settings enabled or not
                 * @throws RemoteException : exception
                 */
                @Override
        public void notifyTrailerSurroundSettingsNotProgrammed() throws RemoteException {
                    entryLog();
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "Notify Trailer SVC settings not programmed()");

                    exitLog();
                }

                /**
                 *
                 * @param status : boolean value which denotes the trailer SVC program status.
                 * @throws RemoteException : exception
                 */
                @Override
        public void notifyTrailerSettingsProgramStatus(boolean status) throws RemoteException {
                    entryLog();
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "Notify Trailer SVC settings not programmed()");

                    if (status) {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(SysInterfaceConstant
                                .Kind.TRAILER_PROGRAM_STATUS, INITIAL_VALUE_ONE);
                        SystemSettingManager.getInstance().notifyStatus(
                                SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS, INITIAL_VALUE_ONE);
                    } else {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(SysInterfaceConstant.Kind
                                .TRAILER_PROGRAM_STATUS, DEFAULT_INT_VALUE);
                        SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind
                                .TRAILER_PROGRAM_STATUS, SystemSettingServiceConstant.DEFAULT_INT_VALUE);
                    }
                    exitLog();
                }

                /**
                 *
                 * @param status : boolean value which denotes the trailer SVC connection status.
                 * @throws RemoteException : exception
                 */
                @Override
        public void notifyTrailerSettingsConnectionStatus(boolean status) throws RemoteException {
                    entryLog();
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .NORMAL_RVC_TRAILER_CONNECTION_STATUS, status);

                    if (status) {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(SysInterfaceConstant
                                .Kind.TRAILER_CONNECTION_STATUS, INITIAL_VALUE_ONE);
                        SystemSettingManager.getInstance()
                                .notifyStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS,
                                        INITIAL_VALUE_ONE);
                    } else {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(SysInterfaceConstant
                                .Kind.TRAILER_CONNECTION_STATUS, DEFAULT_INT_VALUE);
                        SystemSettingManager.getInstance()
                                .notifyStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS,
                                        SystemSettingServiceConstant.DEFAULT_INT_VALUE);
                    }
                    exitLog();
                }

                /**
                 * @brief : This method is used to notify Forward Facing Camera status.
                 * @param status : boolean value which denotes FFC status.
                 * @throws RemoteException : exception
                 */
                @Override
        public void notifyFfcGuidelineStatus(boolean status) throws RemoteException {
                    entryLog();
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .NORMAL_RVC_FFC_GUIDELINE_STATUS, status);
                    if (status) {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                                .FORWARD_CAMERA_GUIDELINES, VsmServiceConstants.FwdFacingCameraGuideLine
                                .ON);
                    } else {
                        PropertyValueConstant.getInstance()
                                .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                                .FORWARD_CAMERA_GUIDELINES, VsmServiceConstants.FwdFacingCameraGuideLine.OFF);
                    }
                    SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                            .FORWARD_CAMERA_GUIDELINES, status ? VsmServiceConstants.FwdFacingCameraGuideLine
                            .ON : VsmServiceConstants.FwdFacingCameraGuideLine.OFF);
                    exitLog();
                }
            };

    /**
     * Default constructor
     */
    private NormalRvcServiceManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    }


    /**
     * @return NormalRvcServiceManager : Instance of NormalRvcServiceManager.
     * @brief Method to get static instance of NormalRvcServiceManager.
     */
    public static NormalRvcServiceManager getInstance() {
        entryLog();
        exitLog();
        return NORMAL_RVC_SERVICE_MANAGER;
    }


    /**
     * @param status : Boolean
     * @brief Method to notify Delay Status
     */
    @Override
    public void notifyDelayStatus(boolean status) throws RemoteException {
        entryLog();
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .PARK_VIEW_CAMERA_DELAY, status ? VsmServiceInterfaceConstants.CameraDelayStatus
                .ON : VsmServiceInterfaceConstants.CameraDelayStatus.OFF);
        exitLog();
    }

    /**
     * @brief Method to notify Guideline Status.
     * @brief Method to notify Dynamic Guideline Status.
     * @param status : Boolean status
     */
    @Override
    public void notifyGuidelineStatus(boolean status) throws RemoteException {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "NGCamera: " + status);
        if (mUtil.isPNetArchitecture()) {
            if (status) {
                PropertyValueConstant.getInstance()
                        .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                        .PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES, VsmServiceConstants.FwdFacingCameraGuideLine
                        .ON);
            } else {
                PropertyValueConstant.getInstance()
                        .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                        .PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES, VsmServiceConstants.FwdFacingCameraGuideLine.OFF);
            }

            SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                    .PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES,
                    status ? VsmServiceInterfaceConstants.GuidelineStatus.ON :
                    VsmServiceInterfaceConstants.GuidelineStatus.OFF);

        } else {
            SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                    .PARK_VIEW_CAMERA_ACTIVE_GUIDELINES, status ? VsmServiceInterfaceConstants.GuidelineStatus.ON :
                    VsmServiceInterfaceConstants.GuidelineStatus.OFF);
        }
        exitLog();
    }

    /**
     * @param status : Boolean status
     * @brief Method to notify Swing Door Status.
     */
    @Override
    public void notifySwingDoorStatus(boolean status) throws RemoteException {
        entryLog();
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .PARK_VIEW_CAMERA_REAR_DOOR, status ? VsmServiceConstants.Pvcswipedoor.ON :
                VsmServiceConstants.Pvcswipedoor.OFF);
        exitLog();
    }

    /**
     * @param kind  : integer kind
     * @param value : integer value
     * @brief Method to set the status of Camera related properties.
     */
    @Override
    public void setCameraStatus(int kind, int value) {
        entryLog();
        if (mNormalRvcServiceInterface == null) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .NORMAL_RVC_SERVICE_SET_PROPERTY_NORMAL_RVC_SERVICE_NULL);
            SystemSettingManager.getInstance().bindService();
        }
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY:

                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .NORMAL_RVC_SET_PARK_VIEW_CAMERA_DELAY_SET_STATUS, value);
                            mNormalRvcServiceInterface.getSettingsInterface().setDelayStatus(
                                    (value == VsmServiceInterfaceConstants.CameraDelayStatus.ON));

                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .NORMAL_RVC_SET_PARK_VIEW_CAMERA_DELAY_INSTANCE_NULL);
                        }
                    } else {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .NORMAL_RVC_SET_PARK_VIEW_CAMERA_DELAY_RVC_SERVICE_INTERFACE_NULL);
                    }

                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_NORMAL_RVC_SET_PARK_VIEW_CAMERA_NULL_POINTER_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_SET_PARK_VIEW_CAMERA_NULL_POINTER_EXCEPTION, e.getMessage());
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES:

                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .NORMAL_RVC_SET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_SET_STATUS, value);
                            mNormalRvcServiceInterface.getSettingsInterface().setGuidelineStatus(value
                                    == VsmServiceInterfaceConstants.GuidelineStatus.ON);
                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .NORMAL_RVC_SET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_NULL);
                        }
                    } else {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .NORMAL_RVC_SET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_RVC_SERVICE_INTERFACE_NULL);
                    }

                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_NORMAL_RVC_SET_PARK_VIEW_CAMERA_NULL_POINTER_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_SET_PARK_VIEW_CAMERA_NULL_POINTER_EXCEPTION, e.getMessage());
                }
                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            if (value == VsmServiceInterfaceConstants.GuidelineStatus.ON) {
                                mNormalRvcServiceInterface.getSettingsInterface().setGuidelineStatus(true);
                            } else {
                                mNormalRvcServiceInterface.getSettingsInterface().setGuidelineStatus(false);
                            }
                        } else {
                            TraceLog.log(Log.INFO, TAG, SETTINGS_INTERFACE_NULL + " VALUE" + value);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, NORMAL_RVC_SERVICE_INTERFACE_NULL);
                    }

                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_NORMAL_RVC_SET_PARK_VIEW_CAMERA_GUIDELINES_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_NORMAL_RVC_SET_PARK_VIEW_CAMERA_GUIDELINES_NULL_EXCEPTION);
                }
                TraceLog.log(Log.INFO, TAG, SETTINGS_INTERFACE_NULL + " VALUE" + value);
                break;

            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            if (value == VsmServiceInterfaceConstants.GuidelineStatus.ON) {
                                mNormalRvcServiceInterface.getSettingsInterface().setStaticGuidelineStatus(true);
                            } else {
                                mNormalRvcServiceInterface.getSettingsInterface().setStaticGuidelineStatus(false);
                            }
                        } else {
                            TraceLog.log(Log.INFO, TAG, SETTINGS_INTERFACE_NULL);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, NORMAL_RVC_SERVICE_INTERFACE_NULL);
                    }
                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_NORMAL_RVC_SERVICE_INTERFACE_REMOTE_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_NORMAL_RVC_SERVICE_INTERFACE_NULL_POINTER_EXCEPTION);
                }
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYSTEM_SETTING_NORMAL_RVC_TRAILER_SETTING_INTERFACE_NULL, value);
                break;

            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            if (value == VsmServiceInterfaceConstants.GuidelineStatus.ON) {
                                mNormalRvcServiceInterface.getSettingsInterface().setDynamicChmslCenterlineStatus(true);

                            } else {
                                mNormalRvcServiceInterface.getSettingsInterface()
                                        .setDynamicChmslCenterlineStatus(false);

                            }
                        } else {
                            TraceLog.log(Log.INFO, TAG, SETTINGS_INTERFACE_NULL);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, NORMAL_RVC_SERVICE_INTERFACE_NULL);
                    }
                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_NORMAL_RVC_SERVICE_INTERFACE_REMOTE_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_NORMAL_RVC_SERVICE_INTERFACE_NULL_POINTER_EXCEPTION);
                }
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYSTEM_SETTING_NORMAL_RVC_TRAILER_CHMSL_SETTING_INTERFACE_NULL, value);
                break;
            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            if (value == VsmServiceInterfaceConstants.GuidelineStatus.ON) {
                                mNormalRvcServiceInterface.getSettingsInterface().setChmslGuidelineStatus(true);

                            } else {
                                mNormalRvcServiceInterface.getSettingsInterface().setChmslGuidelineStatus(false);

                            }
                        } else {
                            TraceLog.log(Log.INFO, TAG, SETTINGS_INTERFACE_NULL);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, NORMAL_RVC_SERVICE_INTERFACE_NULL);
                    }
                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_NORMAL_RVC_SERVICE_INTERFACE_NULL);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_NORMAL_RVC_SERVICE_INTERFACE_NULL_EXCEPTION);
                }
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYSTEM_SETTING_NORMAL_RVC_TRAILER_CHMSL_GUIDELINE_SETTING_INTERFACE_NULL, value);
                break;

            case VsmServiceInterfaceConstants.Kind.SVC_DELAY:

                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_SVC_DELAY_SET_STATUS, value);
                            mNormalRvcServiceInterface.getSettingsInterface().setSurroundViewDelayStatus(
                                    (value == VsmServiceConstants.SvcDelay.ON));
                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_SVC_DELAY_INSTANCE_NULL);
                        }
                    } else {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYSTEM_SETTING_SVC_DELAY_RVC_SERVICE_INTERFACE_NULL);
                    }

                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SVC_DELAY_REMOT_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SVC_DELAY_NULL_POINTER_EXCEPTION, e.getMessage());
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES:

                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_SVC_GUIDELINES_SET_STATUS, value);
                            mNormalRvcServiceInterface.getSettingsInterface().setSurroundViewGuidelineStatus(
                                    value == VsmServiceConstants.SvcGuideline.ON);
                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_SVC_GUIDELINES_INSTANCE_NULL);
                        }
                    } else {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYSTEM_SETTING_SVC_GUIDELINES_RVC_SERVICE_INTERFACE_NULL);
                    }

                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SVC_GUIDELINES_REMOTE_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SVC_GUIDELINES_NULL_POINTER_EXCEPTION, e.getMessage());
                }
                break;
            case VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES:

                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_FWD_FACING_CAMERA_GUIDELINES_SET_STATUS, value);
                            mNormalRvcServiceInterface.getSettingsInterface().setFrontFacingGuidelineStatus(
                                    value == VsmServiceConstants.FwdFacingCameraGuideLine.ON);
                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_FWD_FACING_CAMERA_GUIDELINES_INSTANCE_NULL);
                        }
                    } else {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYSTEM_SETTING_FWD_FACING_CAMERA_GUIDELINES_RVC_SERVICE_INTERFACE_NULL);
                    }

                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_FWD_FACING_CAMERA_GUIDELINES_REMOTE_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_FWD_FACING_CAMERA_GUIDELINES_NULL_POINTER_EXCEPTION, e.getMessage());
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_VIRTUAL_WALL_SET_STATUS, value);
                            mNormalRvcServiceInterface.getSettingsInterface().setVirtualWallStatus(
                                    value == VsmServiceConstants.VirtualWall.ON);
                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_VIRTUAL_WALL_INSTANCE_NULL);
                        }
                    } else {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYSTEM_SETTING_VIRTUAL_WALL_RVC_SERVICE_INTERFACE_NULL);
                    }

                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_VIRTUAL_WALL_REMOTE_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_VIRTUAL_WALL_NULL_POINTER_EXCEPTION, e.getMessage());
                }
                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_REAR_DOOR:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_PVC_SWIPE_DOOR_SET_STATUS, value);
                            mNormalRvcServiceInterface.getSettingsInterface().setSwingDoorStatus(
                                    value == VsmServiceConstants.Pvcswipedoor.ON);
                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_PVC_SWIPE_DOOR_INSTANCE_NULL);
                        }
                    } else {
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYSTEM_SETTING_PVC_SWIPE_DOOR_RVC_SERVICE_INTERFACE_NULL);
                    }

                } catch (RemoteException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_PVC_SWIPE_DOOR_REMOTE_EXCEPTION);
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_PVC_SWIPE_DOOR_NULL_POINTER_EXCEPTION, e.getMessage());
                }
                break;

            default:
                break;

        }
        mLoggerInstance.warn(SystemSettingServiceLogId
                .SYSTEM_SETTING_NORMAL_RVC_SETCAMERA_VALUE, value);
        exitLog();
    }

    /**
     * Method to get the status of Camera related properties.
     *
     * @param kind : integer kind
     * @return : Camera Status Value
     */
    @Override
    public int getCameraStatus(int kind) {
        entryLog();
        if (mNormalRvcServiceInterface == null) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .NORMAL_RVC_SERVICE_GET_PROPERTY_NORMAL_RVC_SERVICE_NULL);
            SystemSettingManager.getInstance().bindService();
        }

        int value = VsmServiceConstants.DEFAULT_VALUE;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY:
            case VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() == null) {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .NORMAL_RVC_GET_PARK_VIEW_CAMERA_DELAY_INSTANCE_NULL);
                        } else {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getDelayStatus() ? VsmServiceInterfaceConstants.CameraDelayStatus
                                    .ON : VsmServiceInterfaceConstants.CameraDelayStatus.OFF;
                        }
                    }
                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_NORMAL_RVC_CAM_STATUS_EXCEPTION);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES:
            case VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() == null) {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_NULL);
                        } else {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getGuidelineStatus() ? VsmServiceInterfaceConstants.GuidelineStatus
                                    .ON : VsmServiceInterfaceConstants.GuidelineStatus.OFF;
                        }
                    }
                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_REMOTE_EXCEPTION);
                } catch (NullPointerException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_EXCEPTION);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getStaticGuidelineStatus() ? VsmServiceInterfaceConstants.GuidelineStatus
                                    .ON : VsmServiceInterfaceConstants.GuidelineStatus.OFF;
                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_NULL);
                        }
                    }

                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_REMOTE_EXCEPTION);
                } catch (NullPointerException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_EXCEPTION);
                }
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYSTEM_SETTING_NORMAL_RVC_TRAILER_PARKVIEW_BACKUP_CAM_VALUE, value);

                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {

                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getGuidelineStatus() ? VsmServiceInterfaceConstants.GuidelineStatus
                                    .ON : VsmServiceInterfaceConstants.GuidelineStatus.OFF;

                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .NORMAL_RVC_GET_PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES_NULL);
                        }
                    }
                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_NORMAL_RVC_STATIC_GUIDELINE_REMOTE_EXCEPTION);
                } catch (NullPointerException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_NORMAL_RVC_STATIC_GUIDELINE_NULL_POINTER_EXCEPTION);
                }
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYSTEM_SETTING_NORMAL_RVC_TRAILER_PARKVIEW_BACKUP_CAM_DYNAMIC_VALUE, value);

                break;

            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getDynamicChmslCenterlineStatus() ? VsmServiceInterfaceConstants.GuidelineStatus
                                    .ON : VsmServiceInterfaceConstants.GuidelineStatus.OFF;

                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .NORMAL_RVC_CAMERA_CHMSL_DYNAMIC_CENTERLINE_NULL);
                        }
                    }

                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_REMOTE_EXCEPTION);
                } catch (NullPointerException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_EXCEPTION);
                }
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYSTEM_SETTING_NORMAL_RVC_TRAILER_PARKVIEW_BACKUP_CAM_DYNAMIC_CENTRELINE_VALUE, value);
                break;
            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getChmslGuidelineStatus() ? VsmServiceInterfaceConstants.GuidelineStatus
                                    .ON : VsmServiceInterfaceConstants.GuidelineStatus.OFF;

                        } else {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .NORMAL_RVC_CAMERA_CHMSL_UIDEANCELINE_NULL);
                        }
                    }

                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_REMOTE_EXCEPTION);
                } catch (NullPointerException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .NORMAL_RVC_GET_PARK_VIEW_CAMERA_ACTIVE_GUIDELINES_INSTANCE_EXCEPTION);
                }
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYSTEM_SETTING_NORMAL_RVC_TRAILER_CAM_CHMSL_GUIDELINE_VALUE, value);

                break;
            case VsmServiceInterfaceConstants.Kind.SVC_DELAY:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() == null) {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_SVC_DELAY_INSTANCE_NULL);
                        } else {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getSurroundViewDelayStatus() ? VsmServiceConstants.SvcDelay
                                    .ON : VsmServiceConstants.SvcDelay.OFF;
                        }
                    }
                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SVC_DELAY_REMOTE_EXCEPTION);
                } catch (NullPointerException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SVC_DELAY_NULL_POINTER_EXCEPTION);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() == null) {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_SVC_GUIDELINES_INSTANCE_NULL);
                        } else {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getSurroundViewGuidelineStatus() ? VsmServiceConstants.SvcGuideline
                                    .ON : VsmServiceConstants.SvcGuideline.OFF;
                        }
                    }
                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SVC_GUIDELINES_REMOTE_EXCEPTION);
                } catch (NullPointerException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SVC_GUIDELINES_NULL_POINTER_EXCEPTION);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() == null) {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_FWD_FACING_CAMERA_GUIDELINES_INSTANCE_NULL);
                        } else {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getFrontFacingGuidelineStatus() ? VsmServiceConstants.FwdFacingCameraGuideLine
                                    .ON : VsmServiceConstants.FwdFacingCameraGuideLine.OFF;

                            PropertyValueConstant.getInstance()
                                    .getProprtyValue().put(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_CAMERA_GUIDELINES, value);

                        }
                    }
                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_FWD_FACING_CAMERA_GUIDELINES_REMOTE_EXCEPTION);
                } catch (NullPointerException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_FWD_FACING_CAMERA_GUIDELINES_NULL_POINTER_EXCEPTION);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() == null) {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_VIRTUAL_WALL_INSTANCE_NULL);
                        } else {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getVirtualWallStatus() ? VsmServiceConstants.VirtualWall
                                    .ON : VsmServiceConstants.VirtualWall.OFF;
                        }
                    }
                } catch (RemoteException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_VIRTUAL_WALL_REMOTE_EXCEPTION);
                } catch (NullPointerException exception) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_VIRTUAL_WALL_NULL_POINTER_EXCEPTION);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_REAR_DOOR:
                try {
                    if (mNormalRvcServiceInterface != null) {
                        if (mNormalRvcServiceInterface.getSettingsInterface() == null) {
                            mLoggerInstance.warn(SystemSettingServiceLogId
                                    .SYSTEM_SETTING_PVC_SWIPE_DOOR_INSTANCE_NULL);
                        } else {
                            value = mNormalRvcServiceInterface.getSettingsInterface()
                                    .getSwingDoorStatus() ? VsmServiceConstants.Pvcswipedoor
                                    .ON : VsmServiceConstants.Pvcswipedoor.OFF;
                        }
                    }
                } catch (RemoteException e) {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, e.toString());
                } catch (NullPointerException e) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_PVC_SWIPE_DOOR_NULL_POINTER_EXCEPTION);
                }
                break;
            default:
                break;
        }


        mLoggerInstance.info(SystemSettingServiceLogId
                        .SYSTEM_SETTING_GET_CAMERA_KIND_VALUE_STATUS,
                new Integer[]{kind, value});

        exitLog();
        return value;
    }

    /**
     * @param settingsData : integer array
     * @brief This method is used to set the trailer settings data
     */
    @Override
    public void setTrailerSettings(int[] settingsData) {
        try {
            if (mNormalRvcServiceInterface != null) {
                if (mNormalRvcServiceInterface.getSettingsInterface() != null) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYSTEM_SETTING_NORMAL_RVC_SET_TRAILER_CAM_SETTING_DATA, Arrays.toString(settingsData));
                    mNormalRvcServiceInterface.getSettingsInterface().setTrailerSettings(
                            settingsData);
                } else {
                    TraceLog.log(Log.INFO, TAG, SETTINGS_INTERFACE_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, NORMAL_RVC_SERVICE_INTERFACE_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, e.toString());
        } catch (NullPointerException e) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, e.toString());
        }
    }

    /**
     * @return : return integer value as status.
     * @brief : This method is used to get the trailer SVC program status.
     */
    @Override
    public int getTrailerSvcSettingsProgramStatus() {
        mLoggerInstance.warn(SystemSettingServiceLogId
                .SYSTEM_SETTING_NORMAL_RVC_CALLBACK_TRIGGERED);
        int trailerSvcProgramStatus = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
        try {
            if (mNormalRvcServiceInterface != null) {
                trailerSvcProgramStatus = mNormalRvcServiceInterface.getSettingsInterface()
                        .getTrailerSvcSettingsProgramStatus() ? INITIAL_VALUE_ONE
                        : SystemSettingServiceConstant.DEFAULT_INT_VALUE;
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .NORMAL_RVC_MANAGER_IS_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, e.toString());
        } catch (NullPointerException e) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, e.toString());
        }

        mLoggerInstance.warn(SystemSettingServiceLogId
                .SYSTEM_SETTING_NORMAL_RVC_TRAILER_SETTING_PRORAM_STATUS, trailerSvcProgramStatus);
        return trailerSvcProgramStatus;
    }

    /**
     * @return : return integer value
     * @brief : This method is used to get trailer connection status
     */
    @Override
    public int getTrailerSvcConnectionStatus() {
        entryLog();
        int trailerSvcConnectionStatus = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
        try {
            if (mNormalRvcServiceInterface != null) {
                trailerSvcConnectionStatus = mNormalRvcServiceInterface.getSettingsInterface()
                        .getTrailerSvcConnectionStatus() ? INITIAL_VALUE_ONE
                        : SystemSettingServiceConstant.DEFAULT_INT_VALUE;
            } else {
                TraceLog.log(Log.INFO, "NormalRvcServiceManager",
                        "mNormalRvcServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, e.toString());
        } catch (NullPointerException e) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, e.toString());
        }
        mLoggerInstance.warn(SystemSettingServiceLogId
                .SYSTEM_SETTING_NORMAL_RVC_TRAILER_SETTING_SVC_CONNECTION_STATUS, trailerSvcConnectionStatus);
        exitLog();
        if (trailerSvcConnectionStatus == INITIAL_VALUE_ONE && getConnectionStatus()) {
            setConnectionStatus(false);
            SystemSettingManager.getInstance().notifyStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS, trailerSvcConnectionStatus);
        }
        return trailerSvcConnectionStatus;
    }

    /**
     * @return : return integer array value.
     * @brief : This method is used to get trailer settings value.
     */
    @Override
    public int getTrailerSettingsValue(int kind) {
        entryLog();
        int requestedSettingValue = SystemSettingServiceConstant.INITIAL_VALUE;
        int[] trailerSettingsValues;
        try {
            if (mNormalRvcServiceInterface != null) {
                trailerSettingsValues = mNormalRvcServiceInterface.getSettingsInterface()
                        .getTrailerSettingsValues();
                if (trailerSettingsValues.length > SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
                    if (kind == SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT) {
                        requestedSettingValue = trailerSettingsValues[1];
                    } else if (kind == SysInterfaceConstant.Kind.TRAILER_LENGTH) {
                        requestedSettingValue = trailerSettingsValues[2];
                    } else if (kind == SysInterfaceConstant.Kind.TRAILER_TYPE) {
                        requestedSettingValue = trailerSettingsValues[3];
                    } else if (kind == SysInterfaceConstant.Kind.TRAILER_WIDTH) {
                        requestedSettingValue = trailerSettingsValues[4];
                    } else {
                        TraceLog.log(Log.INFO, "NormalRvcServiceManager",
                                "else in requested settings value");
                    }
                }
            } else {
                TraceLog.log(Log.INFO, "NormalRvcServiceManager",
                        "mNormalRvcServiceInterface is null");
            }
        } catch (RemoteException e) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, e.toString());
        } catch (NullPointerException e) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, e.toString());
        }
        mLoggerInstance.warn(SystemSettingServiceLogId
                .SYSTEM_SETTING_NORMAL_RVC_TRAILER_SETTING_KIND, kind);
        mLoggerInstance.warn(SystemSettingServiceLogId
                .SYSTEM_SETTING_NORMAL_RVC_TRAILER_SETTING_VALUE, requestedSettingValue);
        exitLog();
        return requestedSettingValue;
    }

    /**
     * @param context : context of NormalRvcServiceManager
     * @brief Bind method of Camera Service.
     */
    public void bindNormalRvcService(Context context) {
        mContext = context;
        mNormalRvcServiceInterface = new NormalRvcServiceInterface(context);
        mNormalRvcServiceInterface.setServiceConnectionCallback(this);
        mNormalRvcServiceInterface.bindRvcAppService();
        mLoggerInstance.info(SystemSettingServiceLogId.NORMAL_RVC_BIND_NORMAL_RVC);
    }

    /**
     * @param name    : component name
     * @param service : service of IBinder
     * @brief On Service connected event of Camera Service.
     */
    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mLoggerInstance.info(SystemSettingServiceLogId.NORMAL_RVC_ON_SERVICE_CONNECTED);
        if (mNormalRvcServiceInterface != null) {
            mNormalRvcServiceInterface.registerSettingsAsyncConnection(this);
            mNormalRvcServiceInterface.registerSvcSettingsAsyncConnection(mCameraSvcSettingsNotificationAidl);
        }
    }

    /**
     * @brief On Service disconnected event of  Camera Service.
     */
    @Override
    public void onServiceDisconnected(ComponentName name) {
        mLoggerInstance.info(SystemSettingServiceLogId.NORMAL_RVC_ON_SERVICE_DISCONNECTED);
        mNormalRvcServiceInterface = null;
        if (mContext != null) {
            bindNormalRvcService(mContext);
        }
    }

    /**
     * @brief method to fetch the trailer connection status
     * @return boolean value of status
     */
    public boolean getConnectionStatus() {
        return mConnectionStatus;
    }

    /**
     * @brief Method to set the trailer connection status
     * @param mConnectionStatus : value to set trailer connection status
     */
    public void setConnectionStatus(boolean mConnectionStatus) {
        this.mConnectionStatus = mConnectionStatus;
    }
}
