/**
 * @file      NavigationManager.java
 * @brief     NavigationManager contains functionality to communicate
 *            between IpcManagerService service and other applications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.HIGHLIGHTED;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.LANE_GUIDANCE_LIMIT;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NAV_FOR_LANEGUIDANCE;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NON_HIGHLIGHTED;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NOT_DISPLAY;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NavigationTbt.VALUE_FOUR;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NavigationTbt.VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.NavigationTbt.VALUE_ZERO;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.NavigationInfoCode.CLEAR_NAVIGATION;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.RequestManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage.TelematicRequestProvider;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class format Navigation request object for V-CPU .
 */
public class NavigationManager extends RequestManager {

    /**
     * Instance of NavigationManager
     */
    private static NavigationManager sNavigationManager;

    /**
     * Member variable to hold the instance of  VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the instance of  Abstract command.
     */
    private AbstractCommand mNavigationOject;

    /**
     * Member variable to hold the instance of  Abstract command.
     */
    private AbstractCommand mLaneGuidanceObject;

    /**
     * Member variable to hold the instance of  Abstract command.
     */
    private AbstractCommand mTurnByTurnObject;

    /**
     * Instance to store the state of Compass Display Proxy.
     */
    private boolean mProxyAvailable;

    /**
     * Instance of Util class.
     */
    private Util mUtil;

    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * @brief VehicleSettingsManager default constructor
     */
    private NavigationManager() {
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mUtil = Util.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
    }

    /**
     * @brief get instance of VehicleSettingsManager
     * @return instance of VehicleSettingsManager
     */
    public static NavigationManager getInstance() {
        synchronized (NavigationManager.class) {
            if (sNavigationManager == null) {
                sNavigationManager = new NavigationManager();
            }
        }
        return sNavigationManager;
    }

    /**
     * @brief Method to format message to CPU cum request Data.
     * @return instance of TelematicsNavigationRequest
     */
    public AbstractCommand prepareNavigationMessage(IpcRequestData message) {
        entryLog();
        AbstractCommand navRequest;
        NavigationMessage navigationMessage = (NavigationMessage) message;
        TurnByTurnInfoMessage mTurnByTurnInfoMessage = mUtil.getmTurnByTurnInfoMessage();
        mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_TURN_BY_TURN,
                "TbT object" + mTurnByTurnInfoMessage);
        Byte actualInfo = getActualInfoCode(navigationMessage.getmDirection());
        if (mProxyAvailable && actualInfo != null) {
            if (mUtil.isVehicleCherokee() || mUtil.isVehicleDt25()) {
                if (IpcCpuComServiceListener.getInstance().getNavigationWorkingStatusForCherokee()) {
                    navRequest = new TelematicsNavigationRequest(actualInfo, mUtil.getVehicleModelName());
                } else {
                    navRequest = null;
                    mNavigationOject = new TelematicsNavigationRequest(actualInfo, mUtil.getVehicleModelName());
                }
            } else if (!mUtil.isVehicleCherokee()) {
                navRequest = new TelematicsNavigationRequest(actualInfo, mTurnByTurnInfoMessage,
                        mUtil.isVehicleRenegadeMca() || mUtil.isVehicle363() || mUtil.isVehicle376());
            } else {
                navRequest = null;
                mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_DATA_DISCARDED,
                        "PROXI : " + mProxyAvailable + "info : " + actualInfo
                                + "run : " + IpcCpuComServiceListener.getInstance().getRunningStatus()
                                + "comfort :" + IpcCpuComServiceListener.getInstance()
                                .getComfortEnableActStatusForCherokee());
            }
        } else {
            navRequest = null;
            mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_DATA_DISCARDED,
                    "PROXI : " + mProxyAvailable + "info : " + actualInfo);
        }
        exitLog();
        return navRequest;
    }

    /**
     * @brief Method to format message to CPU cum request Data for turn by turn.
     * @param message data to be formatted.
     * @param systemState value for system state
     * @return instance of TelematicsNavigationRequest
     */
    public AbstractCommand prepareNavigationMessageForTurnByTurn(IpcRequestData message, boolean systemState) {
        entryLog();
        AbstractCommand telematicRequest;
        if (Util.getInstance().getNavRepetitionStatus()
                && Util.getInstance().isNavRepetition()) {

            TurnByTurnInfoMessage mTurnByTurnInfoMessage = (TurnByTurnInfoMessage) message;

            Byte actualInfo = getActualInfoCode(mTurnByTurnInfoMessage.getInfoCode(),
                    mTurnByTurnInfoMessage.getRequestType());
            if (systemState) {
                actualInfo = getActualInfoCode(CLEAR_NAVIGATION,
                        mTurnByTurnInfoMessage.getRequestType());
            }
            mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                    "Navigation TBT" + mTurnByTurnInfoMessage);
            mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                    "mIsMediumClusterDisplay : " + mIsMediumClusterDisplay);
            if (actualInfo != null) {
                telematicRequest = TelematicRequestProvider.Builder.getTelematicBuilder()
                        .setInfoCode(actualInfo)
                        .setmFirstMessage(mTurnByTurnInfoMessage.getTextualInformation())
                        .setDisplayType(mIsMediumClusterDisplay)
                        .setmSecondMessage(null)
                        .setmThirdMessage(null)
                        .build();

                mNavigationOject = new TelematicsNavigationRequest(mTurnByTurnInfoMessage);
                mUtil.setmTurnByTurnInfoMessage(mTurnByTurnInfoMessage);
                mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                        "Navigation data is not null : " + mTurnByTurnInfoMessage);
                mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                        "Navigation data is : " + mNavigationOject);


            } else {
                telematicRequest = null;
                mNavigationOject = null;
                mLogUtility.debug(IpcServiceManagerConstants.NAVIGATION_DATA_DISCARDED,
                        "info : " + actualInfo);
            }
        } else {
            mLogUtility.info(IpcServiceManagerConstants.NAVIGATION_REPETITION_DISABLED);
            telematicRequest = null;
            mNavigationOject = null;
        }
        exitLog();
        return telematicRequest;
    }

    /**
     * @brief Method to format message to CPU cum request Data for turn by turn.
     * @param message data to be formatted.
     * @param isLast boolean value for isLast
     * @return instance of TelematicsNavigationRequest
     */
    public AbstractCommand prepareNavigationInformationNotification(IpcRequestData message, boolean isLast) {
        entryLog();
        AbstractCommand telematicRequest;
        /*Need to confirm to save object*/
        if (Util.getInstance().getNavRepetitionStatus()
                && Util.getInstance().isNavRepetition()) {

            TurnByTurnInfoMessage mTurnByTurnInfoMessage = (TurnByTurnInfoMessage) message;

            if (mTurnByTurnInfoMessage.getInfoCode() == IpcManagerConstants.NavigationInfoCode.NAVIGATION) {
                mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                        "Navigation TBT" + mTurnByTurnInfoMessage);
                telematicRequest = new DuvTelematicsNavigationRequest(mTurnByTurnInfoMessage, false, isLast);
            } else {
                mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                        "Navigation TBT" + mTurnByTurnInfoMessage);
                telematicRequest = new DuvTelematicsNavigationRequest(mTurnByTurnInfoMessage, true, isLast);
            }
        } else {
            mLogUtility.info(IpcServiceManagerConstants.NAVIGATION_REPETITION_DISABLED);
            telematicRequest = null;
        }
        exitLog();
        return telematicRequest;
    }

    /**
     * @param message data to be formatted.
     * @return instance of TelematicsNavigationRequest
     * @brief Method to format message to CPU cum request Data for turn by turn.
     */
    public AbstractCommand prepareTelematicsInformationRequest(IpcRequestData message) {
        entryLog();
        AbstractCommand telematicRequest;
        /*Need to confirm to save object*/
        if (Util.getInstance().getNavRepetitionStatus()
                && Util.getInstance().isNavRepetition()) {

            mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_TBT_INFO_REQ_DUV);
            TurnByTurnInfoMessage mTurnByTurnInfoMessage = (TurnByTurnInfoMessage) message;

            Byte navGrpTyp = getNavGrpTyp(mTurnByTurnInfoMessage.getTextualInformation());

            telematicRequest = TelematicRequestProvider.Builder.getTurnByTurnTelematicBuilderForDuv()
                    .setInfoCode(navGrpTyp)
                    .setmFirstMessage(mTurnByTurnInfoMessage.getTextualInformation())
                    .setmSecondMessage(null)
                    .setmThirdMessage(null)
                    .build();
            //telematicRequest = new DuvTelematicsInfoRequestLaneGuidance(mTurnByTurnInfoMessage, navGrpTyp);


        } else {
            mLogUtility.info(IpcServiceManagerConstants.NAVIGATION_REPETITION_DISABLED);
            telematicRequest = null;
        }
        exitLog();
        return telematicRequest;
    }

    /**
     * @brief Method to format message to CPU cum request Data for turn by turn.
     * @param message data to be formatted.
     * @return instance of TelematicsNavigationRequest
     */
    public AbstractCommand prepareTelematicsInformationRequestForLaneGuidance(IpcRequestData message) {
        entryLog();
        AbstractCommand telematicRequest;
        /*Need to confirm to save object*/
        if (Util.getInstance().getNavRepetitionStatus()
                && Util.getInstance().isNavRepetition()) {

            LaneGuidanceMessage mLaneGuidanceMessage = (LaneGuidanceMessage) message;

            mLogUtility.debug(IpcServiceManagerConstants.TELEMATIC_ACTUAL_MESSAGE_DATA_LOG,
                    "Navigation TBT" + mLaneGuidanceMessage);

            Byte navGrpTyp = getNavGrpTyp(NAV_FOR_LANEGUIDANCE);

            telematicRequest = TelematicRequestProvider.Builder.getTurnByTurnTelematicBuilderForDuv()
                    .setInfoCode(navGrpTyp)
                    .setmFirstMessage(getLaneGuidanceText(mLaneGuidanceMessage.getLaneGuidanceList()))
                    .setmSecondMessage(null)
                    .setmThirdMessage(null)
                    .build();

            //telematicRequest = new DuvTelematicsInfoRequestLaneGuidance(mLaneGuidanceMessage, navGrpTyp);


        } else {
            mLogUtility.info(IpcServiceManagerConstants.NAVIGATION_REPETITION_DISABLED);
            telematicRequest = null;
        }
        exitLog();
        return telematicRequest;
    }

    /**
     * @brief : Method to get Laneguidance list
     * @param laneGuidanceList GuidanceList value
     * @return laneGuidanceString
     */
    private String getLaneGuidanceText(boolean[] laneGuidanceList) {
        int finalSize = LANE_GUIDANCE_LIMIT;
        String resultLaneText = "";
        for (int i = 0; i < finalSize; i++) {
            if (laneGuidanceList != null && i < laneGuidanceList.length) {
                if (laneGuidanceList[i]) {
                    resultLaneText = resultLaneText.concat(HIGHLIGHTED);
                } else {
                    resultLaneText = resultLaneText.concat(NON_HIGHLIGHTED);
                }
            } else {
                resultLaneText = resultLaneText.concat(NOT_DISPLAY);
            }
        }
        return resultLaneText;
    }


    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    public void vehicleConfigServiceBinderReceived() {
        entryLog();
        VCByte mCompassDisplayProxy = new VCByte();
        mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy.COMPASS_DISPLAY,
                mCompassDisplayProxy);
        int compassDisplayProxy = mCompassDisplayProxy.value;

        checkDisplayProxy(compassDisplayProxy);
        mIsMediumClusterDisplay = checkDisplayIsMedium(getClusterDisplayTypeValue());


        mLogUtility.debug(IpcServiceManagerConstants.COMPASS_DISPLAY_STATUS,
                mCompassDisplayProxy.value);

        exitLog();
    }

    /**
     * @brief Method to check the compass display proxy.
     * @return status
     */
    public boolean compassDisplayAvailable() {
        return mProxyAvailable;
    }

    /**
     * @brief Method to get the actual info code data.
     * @return value of info code.
     */
    private Byte getActualInfoCode(String info) {
        Byte data;
        try {
            data = mUtil.getDirectionIdList(info);
        } catch (DataInitializationError e) {
            TraceLog.exceptionLog(IpcServiceManagerConstants.TAG, e);
            data = null;
        }
        return data;
    }

    /**
     * @return value of NavGrpTyp.
     * @brief Method to get the NavGrpTyp data.
     */
    private Byte getNavGrpTyp(String textualInfo) {
        Byte data;
        if (textualInfo != null && textualInfo.equals(NAV_FOR_LANEGUIDANCE)) {
            data = (byte) VALUE_FOUR;
        } else if (textualInfo != null) {
            if (!textualInfo.isEmpty()) {
                data = (byte) VALUE_ONE;
            } else {
                data = (byte) VALUE_ZERO;
            }
        } else {
            data = (byte) VALUE_ZERO;
        }
        return data;
    }

    /**
     * @brief Method to check the Compass Display Proxy.
     * @param proxy Proxy value.
     */
    private void checkDisplayProxy(int proxy) {

        switch (proxy) {
            case IpcServiceManagerConstants.CompassDisplay.PRESENT_ON_BOTH:
            case IpcServiceManagerConstants.CompassDisplay.PRESENT_ON_IPC:
                mProxyAvailable = true;
                break;
            case IpcServiceManagerConstants.CompassDisplay.ABSENT:
            case IpcServiceManagerConstants.CompassDisplay.PRESENT_ON_VP:
                mProxyAvailable = false;
                break;
            default:
                mProxyAvailable = false;
        }

        mLogUtility.debug(IpcServiceManagerConstants.COMPASS_DISPLAY_AVAILABLE_STATUS,
                mProxyAvailable);
    }

    /**
     * @brief Method to get navigation request object.
     * @return mNavigationOject : AbstractCommand object.
     */
    public AbstractCommand getNavigationRequest() {
        return mNavigationOject;
    }

    /**
     * @brief Method to fill the data.
     * @param navigationOject : Telematic navigation request data.
     */
    public void setNavigationRequest(AbstractCommand navigationOject) {
        this.mNavigationOject = navigationOject;
    }

    /**
     * @brief Method to get LaneGuidance request object.
     * @return mLaneGuidanceObject : AbstractCommand object.
     */
    public AbstractCommand getLaneGuidanceRequest() {
        return mLaneGuidanceObject;
    }

    /**
     * @brief Method to fill the data.
     * @param laneGuidanceObject : Telematic lane guidance request data.
     */
    public void setLaneGuidanceRequest(AbstractCommand laneGuidanceObject) {
        this.mLaneGuidanceObject = laneGuidanceObject;
    }

    /**
     * @brief Method to get Turn by turn request object.
     * @return mTurnByTurnObject : AbstractCommand object.
     */
    public AbstractCommand getTurnByTurnObject() {
        return mTurnByTurnObject;
    }

    /**
     * @brief Method to fill the data.
     * @param turnByTurnObject : turn by turn request data.
     */
    public void setTurnByTurnObject(AbstractCommand turnByTurnObject) {
        this.mTurnByTurnObject = turnByTurnObject;
    }


}
