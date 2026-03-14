/**
 * @file      Util.java
 * @brief     Util class to provide the common required byte code id details.
 * @see IUtil
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import static com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.DATA_INIT_EXCEPTION_MSG;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.MY25_MODEL_YEAR;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.VEHICLE_521_MODEL_YEAR;
import static com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants.VEHICLE_LINE_CONFIGURATION;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.BevInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.CherokeeInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.DefaultInfoCode;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.DjD2InfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.DsInfoCode;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.Dt25InfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.DtInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.DucatoInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.DuvInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.IDataNotifier;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.MxInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.PromasterInfo;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.RenegadeInfoCode;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.RenegadeMcaInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.RuInfoCode;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.StradaInfoCode;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.TipoInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.ToroInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.ToroMcaInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.Vehicle363InfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.Vehicle376InfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.DefaultMessageProcessor;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.MessageProcessor;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.MessageProcessorForGen3;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants.VehicleModel;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.PropertyCmdConstant;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.TurnByTurnInfoMessage;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.exceptions.DataInitializationError;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.nio.ByteBuffer;
import java.util.Map;


/**
 * @brief Class to provide required constant list data.
 */
public class Util {

    /**
     * Instance of Util class.
     */
    private static Util sUtil;

    /**
     * Member variable to hold the instance of  VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Instance that returns the Phone Repetition proxy status.
     */
    private boolean mIsPhoneRepetition = false;

    /**
     * Instance that returns the Audio Repetition PROXI status.
     */
    private boolean mIsAudioRepetition = false;

    /**
     * Instance that returns the Navigation Repetition proxy status.
     */
    private boolean mIsNavRepetition = false;

    /**
     * Instance that returns the Navigation Repetition proxy status.
     */
    private boolean mNavRepetitionStatus = false;

    /**
     * Instance that returns the Navigation Repetition proxy status.
     */
    private boolean mIsTurnByTurnProcessing = false;

    /**
     * Instance that returns the Meta data processing status.
     */
    private boolean mIsMetaDataProcessing = false;

    /**
     * Instance that returns the steering wheel control availability proxi status.
     */
    private boolean mIsSteeringWheelControlAvailable = false;


    /**
     * Instance of logdog initialization.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of context.
     */
    private Context mContext;

    /**
     * Member variable to hold th flag to know Telematic Ack is received.
     */
    private boolean mIsTelematicAckReceived = true;

    /**
     * Member variable to hold th flag to know invalid values(all ff) is received.
     */
    private boolean mIsInvalidValuesReceived = true;

    /**
     * Member variable to hold Ignition status
     */
    private boolean mIsIgnStatusOff = true;

    private TurnByTurnInfoMessage mTurnByTurnInfoMessage;

    /**
     * Instance to indicate to send request tp VCPU
     */
    private boolean mIsSendRequestAfterIgnOn = false;

    /**
     * Instance to indicate to send request2 tp VCPU
     */
    private boolean mIsSendRequest2AfterIgnOn = false;

    /**
     * Instance to indicate to send request3 tp VCPU
     */
    private boolean mIsSendRequest3AfterIgnOn = false;

    /**
     * Instance to indicate to send request4 tp VCPU
     */
    private boolean mIsSendRequest4AfterIgnOn = false;

    /**
     * Instance of MessageProcessor class.
     */
    private MessageProcessor mMessageProcessor;

    /**
     * @brief Instance for the data collector.
     */
    private IDataNotifier mIDataNotifier = new DefaultInfoCode();

    /**
     * Member variable to hold th flag to know vehicle settings(B5E0) currently processing.
     */
    private boolean mIsVehicleSettingsProcessing = false;

    /**
     * Member variable to hold th flag to know CAN FAILURE OCCURED.
     */
    private boolean mIsCanFailed = false;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private Map<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
            .getPropertyValue();

    /**
     * @brief Default constructor.
     */
    private Util() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.IPC_MGR_SRV_FUNCTION_ID);
        mVehicleCfgManager = VehicleCfgManager.getInstance();
    }

    /**
     * @brief Method to get the TurnByTurn Info Message.
     * @return turnbyturn object.
     */
    public TurnByTurnInfoMessage getmTurnByTurnInfoMessage() {
        return mTurnByTurnInfoMessage;
    }

    /**
     * @brief Method to set the TurnByTurn Info Message.
     */
    public void setmTurnByTurnInfoMessage(TurnByTurnInfoMessage mTurnByTurnInfoMessage) {
        this.mTurnByTurnInfoMessage = mTurnByTurnInfoMessage;
    }

    /**
     * @brief Method to provide the current class instance.
     * @return Current class instance.
     */
    public static Util getInstance() {
        synchronized (Util.class) {
            if (sUtil == null) {
                sUtil = new Util();
            }
        }
        return sUtil;
    }

    /**
     * @brief Method to get the direction id list.
     * @param info string data.
     */
    public Byte getDirectionIdList(String info) throws DataInitializationError {
        entryLog();
        if (mIDataNotifier == null) {
            throw new DataInitializationError(DATA_INIT_EXCEPTION_MSG);
        }
        return mIDataNotifier.getDirectionInfoCode(info);
    }

    /**
     * @brief Method to get the actual info code data.
     * @return value of info code.
     */
    public Byte getActualInfoCode(Integer info, int type) throws DataInitializationError {
        entryLog();
        if (mIDataNotifier == null) {
            throw new DataInitializationError(DATA_INIT_EXCEPTION_MSG);
        }
        Byte infoCode;
        switch (type) {
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PRIORITY_AUDIO:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA:
                infoCode = mIDataNotifier.getMediaInfoCode(info);
                break;
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_CHEROKEE:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_FOR_MX:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_TYPE2:
                infoCode = mIDataNotifier.getPhoneInfoCode(info);
                break;
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER:
                infoCode = mIDataNotifier.getPhoneBrowsingInfoCode(info);
                break;
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN:
                infoCode = mIDataNotifier.getTurnByTurnInfoCode(info);
                break;
            default:
                infoCode = null;
        }
        exitLog();
        return infoCode;
    }

    /**
     * @return value of info code.
     * @brief Method to get the actual info code data.
     */
    public String getActualPictogramId(Integer pictogramId) throws DataInitializationError {
        entryLog();
        if (mIDataNotifier == null) {
            throw new DataInitializationError(DATA_INIT_EXCEPTION_MSG);
        }
        String actualPictogramId;
        actualPictogramId = mIDataNotifier.getTurnByTurnPictogramId(pictogramId);
        exitLog();
        return actualPictogramId;
    }

    /**
     * @param unit tbt unit value
     * @return tbt unit
     * @throws DataInitializationError Data Initialization Error
     * @brief Method to get actual tbt unit
     */
    public int getActualTbtUnit(Integer unit) throws DataInitializationError {
        entryLog();
        if (mIDataNotifier == null) {
            throw new DataInitializationError(DATA_INIT_EXCEPTION_MSG);
        }
        int actualUnit;
        actualUnit = mIDataNotifier.getTbtUnit(unit);
        exitLog();
        return actualUnit;
    }

    /**
     * @brief Method to get the code for clear for their respective type.
     * @param type contains the type value.
     * @return clear code.
     */
    public int getClearInfoCode(int type) {
        entryLog();

        int clearCode;
        switch (type) {
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA:
                clearCode = IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO;
                break;

            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE:
            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_DETAILS:
                clearCode = IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE;
                break;

            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER:
                clearCode = IpcManagerConstants.PhoneBrowsingInfoCode.CLEAR_BROWSING;
                break;

            case IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN:
                clearCode = IpcManagerConstants.NavigationInfoCode.CLEAR_NAVIGATION;
                break;
            default:
                clearCode = IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO;
        }

        exitLog();
        return clearCode;
    }

    /**
     * @brief Method to get the code for center cluster button for their respective type.
     * @param info Contains the infoCode.
     * @return Center button value
     */
    public Byte getCenterClusterButton(String info) throws DataInitializationError {
        entryLog();
        if (mIDataNotifier == null) {
            throw new DataInitializationError(DATA_INIT_EXCEPTION_MSG);
        }
        Byte centerButtonInfoCode;
        centerButtonInfoCode = mIDataNotifier.getCenterClusterButtonInfoCode(info);
        exitLog();
        return centerButtonInfoCode;
    }

    /**
     * @brief Method to get the code for left cluster button for their respective type.
     * @param info Contains the infoCode.
     * @return Left arrow button value
     */
    public Byte getLeftArrowClusterButton(String info) throws DataInitializationError {
        entryLog();
        if (mIDataNotifier == null) {
            throw new DataInitializationError(DATA_INIT_EXCEPTION_MSG);
        }
        Byte leftArrowButtonInfoCode;
        leftArrowButtonInfoCode = mIDataNotifier.getLeftArrowClusterButtonInfoCode(info);
        exitLog();
        return leftArrowButtonInfoCode;
    }

    /**
     * @brief Method to get the code for right cluster button for their respective type.
     * @param info Contains the infoCode.
     * @return Right arrow button value
     */
    public Byte getRightArrowClusterButton(String info) throws DataInitializationError {
        entryLog();
        if (mIDataNotifier == null) {
            throw new DataInitializationError(DATA_INIT_EXCEPTION_MSG);
        }
        Byte rightArrowButtonInfoCode;
        rightArrowButtonInfoCode = mIDataNotifier.getRightArrowClusterButtonInfoCode(info);
        exitLog();
        return rightArrowButtonInfoCode;
    }

    /**
     * @brief Method get the timing related to given frame size.
     * @param frameSize contains frame size.
     * @return timing related to given frame.
     */
    public int getFrameTiming(int frameSize) {
        int frameTime;
        if (frameSize <= IpcServiceManagerConstants.MultiFrameSize.MEDIUM) {
            frameTime = IpcServiceManagerConstants.MultiFrameWaitTime.SMALL;
        } else {
            frameTime = IpcServiceManagerConstants.MultiFrameWaitTime.LONG;
        }
        return frameTime;
    }

    /**
     * @brief Method to get the incoming call symbol.
     * @param type call type.
     * @return byte array data.
     */
    public byte[] getCallSymbol(int type) {
        byte[] symbolDetails;
        switch (type) {
            case IpcManagerConstants.PhoneBrowsingCallListType.INCOMING_CALL:
                int[] inCmgData
                        = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.IN_COMING_CALL);
                symbolDetails = new byte[]{(byte) inCmgData[0], (byte) inCmgData[1]};
                break;
            case IpcManagerConstants.PhoneBrowsingCallListType.OUT_GOING_CALL:
                int[] outCmgData
                        = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.OUT_GOING_CALL);
                symbolDetails = new byte[]{(byte) outCmgData[0], (byte) outCmgData[1]};
                break;
            case IpcManagerConstants.PhoneBrowsingCallListType.MISSED_CALL:
                int[] missedCmgData
                        = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.MISSED_CALL);
                symbolDetails = new byte[]{(byte) missedCmgData[0], (byte) missedCmgData[1]};
                break;

            case IpcManagerConstants.PhoneBrowsingCallListType.FAVOURITE_CONTACT:
                int[] favouriteCmgData
                        = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.FAVOURITE_CONTACT);
                symbolDetails = new byte[]{(byte) favouriteCmgData[0], (byte) favouriteCmgData[1]};
                break;
            default:
                int[] msbLsb
                        = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.IN_COMING_CALL);
                symbolDetails = new byte[]{(byte) msbLsb[0], (byte) msbLsb[1]};
        }

        return symbolDetails;
    }

    /**
     * @brief Method to get the Msb and Lsb of the given UTF-16 char hexadecimal code.
     * @param input char input data.
     * @return byte array data.
     */
    public byte[] getUtf16MsbLsb(char input) {
        int[] msbLsb = getMsbLsbUtf16(input);
        return new byte[]{(byte) msbLsb[0], (byte) msbLsb[1]};
    }

    /**
     * @brief Method to get the msb and lsb of the given UTF-16 code.
     * @param input UTF-16 char code.
     * @return array of msb and lsb.
     */
    private int[] getMsbLsbUtf16(char input) {
        int msb = ((input & 0xFF00) >> 8);
        int lsb = (input & 0x00FF);
        return new int[]{msb, lsb};
    }

    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    public void vehicleConfigServiceBinderReceived() {
        entryLog();
        getPhoneRepetitionProxy();
        getAudioRepetitionProxy();
        getNavRepetitionProxy();
        getSteeringWheelControlProxy();
        VCString mVehicleModel = new VCString();
        VehicleCfgManager.getInstance().getString(IpcServiceManagerConstants.VehicleProxy.VEHICLE_MODEL,
                mVehicleModel);
        String mVehicleModelName;
        mVehicleModelName = mVehicleModel.value;
        initializeInfoCodeDataClass(mVehicleModelName);
        initializeProcessorClass(mIDataNotifier.getModelName());
        mLogUtility.debug(IpcServiceManagerConstants.VEHICLE_MODEL_NAME, mVehicleModelName);
        mLogUtility.debug(IpcServiceManagerConstants.VEHICLE_MODEL_NAME,
                "getVehicleModelName() method" + mIDataNotifier.getModelName());
        exitLog();
    }

    /**
     * @brief Method to generate InfoCode data class
     */
    private void initializeInfoCodeDataClass(String mVehicleModelName) {
        entryLog();
        if (mVehicleModelName != null) {
            switch (mVehicleModelName) {
                case VehicleModel.MX:
                    mIDataNotifier = new MxInfoData();
                    break;

                case VehicleModel.CHEROKEE:
                    mIDataNotifier = new CherokeeInfoData();
                    break;

                case VehicleModel.TORO:
                    mIDataNotifier = new ToroInfoData();
                    break;

                case VehicleModel.BEV:
                    mIDataNotifier = new BevInfoData();
                    break;

                case VehicleModel.STRADA:
                    mIDataNotifier = new StradaInfoCode();
                    break;

                case VehicleModel.TORO_MCA:
                    mIDataNotifier = new ToroMcaInfoData();
                    break;

                case VehicleModel.RENEGADE:
                    checkTheModelYear();
                    break;

                case VehicleModel.DUCATO:
                    mIDataNotifier = new DucatoInfoData();
                    break;

                case VehicleModel.TIPO:
                    mIDataNotifier = new TipoInfoData();
                    break;

                case VehicleModel.VEHICLE_363:
                    mIDataNotifier = new Vehicle363InfoData();
                    break;
                case VehicleModel.VEHICLE_376:
                    mIDataNotifier = new Vehicle376InfoData();
                    break;

                case VehicleModel.DUV598:
                    mIDataNotifier = new DuvInfoData();
                    break;
                case VehicleModel.VEHICLE_DJD2:
                    mIDataNotifier = new DjD2InfoData();
                    break;

                case VehicleModel.VEHICLE_DT:
                    checkTheModelYearDt();
                    break;

                case VehicleModel.VEHICLE_DS:
                    mIDataNotifier = new DsInfoCode();
                    break;

                case VehicleModel.VEHICLE_RU:
                    mIDataNotifier = new RuInfoCode();
                    break;

                case VehicleModel.PROMASTER:
                    mIDataNotifier = new PromasterInfo();
                    break;

                default:
                    mIDataNotifier = new ToroInfoData();
                    break;
            }
            PropertyCmdConstant.getInstance().addRainSenVehicleType(mVehicleModelName);
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.INFO_DATA_CLASS,
                    "initializeInfoCodeDataClass as default DONE");
            mIDataNotifier = new DefaultInfoCode();
        }
        mLogUtility.debug(IpcServiceManagerConstants.INFO_DATA_CLASS, "initializeInfoCodeDataClass DONE");
        exitLog();
    }

    /**
     * @brief Method to find out vehiclemodel for DT
     */
    private void checkTheModelYearDt() {
        boolean isDT25 = false;

        VCByte mModelYear = new VCByte();
        mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy.MODEL_YEAR,
                mModelYear);
        if (mModelYear.value >= MY25_MODEL_YEAR) {
            isDT25 = true;
        }
        mLogUtility.debug(IpcServiceManagerConstants.VEHICLE_MODEL_NAME,
                " DT ModelYear " +  mModelYear.value);
        if (isDT25) {
            mIDataNotifier = new Dt25InfoData();
            PropertyValueConstant.getInstance().setCanDbcValues();
            mPropertyValueMap = PropertyValueConstant.getInstance()
                    .getPropertyValue();
        } else {
            mIDataNotifier = new DtInfoData();
        }
    }

    /**
     * @brief Method to generate MessageProcessor class
     */
    private void initializeProcessorClass(String mVehicleModelName) {
        entryLog();
        if (mVehicleModelName != null && !mVehicleModelName.equalsIgnoreCase(VehicleModel.INVALID)) {
            switch (mVehicleModelName) {
                case VehicleModel.VEHICLE_DJD2 :
                case VehicleModel.VEHICLE_DT :
                case VehicleModel.VEHICLE_DS :
                case VehicleModel.VEHICLE_RU :
                    mMessageProcessor = new MessageProcessorForGen3();
                    break;
                default :
                    mMessageProcessor = new DefaultMessageProcessor();
                    break;

            }
        } else {
            mLogUtility.debug(IpcServiceManagerConstants.VEHICLE_MODEL_NAME,
                    "Vehicle model is NULL OR INVALID" + mIDataNotifier.getModelName());
        }
        exitLog();
    }

    /**
     * @brief Method to get the MessageProcessor instance
     * @return Instance of MessageProcessor class.
     */
    public MessageProcessor getMessageProcessorInstance() {
        entryLog();
        if (mIDataNotifier.getModelName().equals(IpcServiceManagerConstants.VehicleModel.INVALID)) {
            mLogUtility.debug(IpcServiceManagerConstants.MESSAGE_PROCESSOR,
                    "Util getMessageProcessorInstance() INVALID");
            vehicleConfigServiceBinderReceived();
        }
        exitLog();
        return mMessageProcessor;
    }

    /**
     * @brief Method to find out vehiclemodel for 521 vehicle line configuration
     */
    private void checkTheModelYear() {
        VCByte mVehicleLineConfiguration = new VCByte();
        mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy.VEHICLE_LINE_CONFIGURATION,
                mVehicleLineConfiguration);
        int vehicleLineConfiguration = mVehicleLineConfiguration.value;
        VCByte mModelYear = new VCByte();
        mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy.MODEL_YEAR,
                mModelYear);
        int modelYear = mModelYear.value;
        mLogUtility.debug(IpcServiceManagerConstants.VEHICLE_MODEL_NAME,
                "VehicleLineConfiguration & ModelYear " + vehicleLineConfiguration + ", " + modelYear);
        if (vehicleLineConfiguration == VEHICLE_LINE_CONFIGURATION
                && modelYear >= VEHICLE_521_MODEL_YEAR) {
            mIDataNotifier = new RenegadeMcaInfoData();
        } else {
            mIDataNotifier = new RenegadeInfoCode();
        }
    }

    /**
     * @brief Method to get the vehicle model name
     * @return name of vehicle model.
     */
    public String getVehicleModelName() {
        if (mIDataNotifier.getModelName().equals(IpcServiceManagerConstants.VehicleModel.INVALID)) {
            mLogUtility.debug(IpcServiceManagerConstants.VEHICLE_MODEL_NAME,
                    "Util getVehicleModelName() INVALID");
            vehicleConfigServiceBinderReceived();
        }
        return mIDataNotifier.getModelName();
    }

    /**
     * @brief Method to check if vehicle is G.Cherokee
     * @return boolean
     */
    public boolean isVehicleCherokee() {
        return getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.CHEROKEE);
    }

    /**
     * @brief Method to check if vehicle is G.Cherokee
     * @return boolean
     */
    public boolean isVehicleMx() {
        return getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.MX);
    }

    /**
     * @brief Method to check if vehicle is 500BEV
     * @return boolean
     */
    public boolean isVehicleBev() {
        return getVehicleModelName().equalsIgnoreCase(IpcServiceManagerConstants
                .VehicleModel.BEV);
    }

    /**
     * @brief Method to check if vehicle is Strada
     * @return boolean
     */
    public boolean isVehicleStrada() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.STRADA);
    }

    /**
     * @brief Method to check if vehicle is Toro
     * @return boolean
     */
    public boolean isVehicleToro() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.TORO);
    }


    /**
     * @brief Method to check if vehicle is Renegade
     * @return boolean
     */
    public boolean isVehicleRenegade() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.RENEGADE);
    }

    /**
     * @brief Method to check if vehicle is RenegadeMCA
     * @return boolean
     */
    public boolean isVehicleRenegadeMca() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.RENEGADE_MCA);
    }

    /**
     * @brief Method to check if vehicle is ToroMCA
     * @return boolean
     */
    public boolean isVehicleToroMca() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.TORO_MCA);
    }

    /**
     * @brief Method to check if vehicle is Ducato
     * @return boolean
     */
    public boolean isVehicleDucato() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.DUCATO);
    }

    /**
     * @brief Method to check if vehicle is Ducato
     * @return boolean
     */
    public boolean isVehicleTipo() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.TIPO);
    }

    /**
     * @brief Method to check if vehicle is D-UV 598
     * @return boolean
     */
    public boolean isVehicleDuv() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.DUV598);
    }

    /**
     * @brief Method to check if vehicle is 363 model
     * @return boolean
     */
    public boolean isVehicle363() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.VEHICLE_363);
    }

    /**
     * @brief Method to check if vehicle is 376 model
     * @return boolean
     */
    public boolean isVehicle376() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.VEHICLE_376);
    }

    /**
     * @brief Method to check if vehicle is DJ model
     * @return boolean
     */
    public boolean isVehicleDjD2() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.VEHICLE_DJD2);
    }

    /**
     * @brief Method to check if vehicle is DT model
     * @return boolean
     */
    public boolean isVehicleDt() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.VEHICLE_DT);
    }

    /**
     * @brief Method to check if vehicle is DS model
     * @return boolean
     */
    public boolean isVehicleDs() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.VEHICLE_DS);
    }

    /**
     * @brief Method to check if vehicle is RU model
     * @return boolean
     */
    public boolean isVehicleRu() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.VEHICLE_RU);
    }


    /**
     * @brief Method to check if vehicle is Promaster
     * @return boolean
     */
    public boolean isVehiclePromaster() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.PROMASTER);
    }

    /**
     * @brief Method to check if vehicle is DT25 model
     * @return boolean
     */
    public boolean isVehicleDt25() {
        return getVehicleModelName().equalsIgnoreCase(VehicleModel.VEHICLE_DT25);
    }

    /**
     * @brief Method to check if vehicle modele is PNet architecture or not
     * @return boolean
     */
    public boolean isPnetArcVehicle() {
        boolean retValue;
        switch (getVehicleModelName()) {
            case VehicleModel.VEHICLE_DJD2:
            case VehicleModel.VEHICLE_DT:
            case VehicleModel.VEHICLE_DS:
            case VehicleModel.VEHICLE_RU:
                retValue = true;
                break;
            default:
                retValue = false;
        }
        return retValue;
    }

    /**
     * @brief Method to get the language Id based on the CpuComService Language value
     * @param settingValue : property value.
     * @return int : int value as per setting id
     */
    public int getLanguageConstantValue(int settingValue) {

        entryLog();
        int value;
        switch (settingValue) {

            case CpuComServiceConstants.Language.ENGLISH:

                value = IpcManagerConstants.LanguageId.ENGLISH;
                break;

            case CpuComServiceConstants.Language.ITALIAN:

                value = IpcManagerConstants.LanguageId.ITALIAN;
                break;

            case CpuComServiceConstants.Language.DEUTSCH:

                value = IpcManagerConstants.LanguageId.DEUTSCH;
                break;

            case CpuComServiceConstants.Language.ESPANOL:

                value = IpcManagerConstants.LanguageId.ESPANOL;
                break;

            case CpuComServiceConstants.Language.FRANCAIS:

                value = IpcManagerConstants.LanguageId.FRANCAIS;
                break;

            case CpuComServiceConstants.Language.PORTUGUES:

                value = IpcManagerConstants.LanguageId.PORTUGUES;
                break;

            case CpuComServiceConstants.Language.POLISH:

                value = IpcManagerConstants.LanguageId.POLISH;
                break;

            case CpuComServiceConstants.Language.DUTCH:

                value = IpcManagerConstants.LanguageId.DUTCH;
                break;

            case CpuComServiceConstants.Language.BRAZILIAN:

                value = IpcManagerConstants.LanguageId.BRAZILIAN;
                break;

            case CpuComServiceConstants.Language.TURKISH:

                value = IpcManagerConstants.LanguageId.TURKISH;
                break;

            case CpuComServiceConstants.Language.MEXICAN:

                value = IpcManagerConstants.LanguageId.MEXICAN;
                break;

            case CpuComServiceConstants.Language.ENGLISH_US:

                value = IpcManagerConstants.LanguageId.ENGLISH_US;
                break;

            case CpuComServiceConstants.Language.CANADIAN:

                value = IpcManagerConstants.LanguageId.CANADIAN;
                break;

            case CpuComServiceConstants.Language.RUSSIAN:

                value = IpcManagerConstants.LanguageId.RUSSIAN;
                break;

            case CpuComServiceConstants.Language.CHINESE:

                value = IpcManagerConstants.LanguageId.CHINESE;
                break;

            case CpuComServiceConstants.Language.JAPANESE:

                value = IpcManagerConstants.LanguageId.JAPANESE;
                break;

            case CpuComServiceConstants.Language.KOREAN:

                value = IpcManagerConstants.LanguageId.KOREAN;
                break;

            case CpuComServiceConstants.Language.ARABIC:

                value = IpcManagerConstants.LanguageId.ARABIC;
                break;
            case CpuComServiceConstants.Language.CZECH:

                value = IpcManagerConstants.LanguageId.CZECH;
                break;

            case CpuComServiceConstants.Language.SLOVAKIAN:

                value = IpcManagerConstants.LanguageId.SLOVAKIAN;
                break;

            case CpuComServiceConstants.Language.HUNGARIAN:

                value = IpcManagerConstants.LanguageId.HUNGARIAN;
                break;

            case CpuComServiceConstants.Language.HINDI:

                value = IpcManagerConstants.LanguageId.HINDI;
                break;

            default:
                value = IpcManagerConstants.Kind.SETTINGS_SNA;
                break;

        }
        exitLog();

        return value;
    }

    /**
     * @brief Method to get the cpucom service property constant for Clock and date feature.
     * @param settingValue : property value.
     * @return byte : byte value as per setting id
     */
    public byte getCpuComClockAndDateConstantValue(int settingValue) {

        entryLog();
        byte value = IpcManagerConstants.Kind.SETTINGS_SNA;
        if (settingValue == IpcManagerConstants.HourModeId.HOUR_12) {

            value = CpuComServiceConstants.HourMode.HOUR_12;
        } else if (settingValue == IpcManagerConstants.HourModeId.HOUR_24) {

            value = CpuComServiceConstants.HourMode.HOUR_24;
        } else {
            TraceLog.log("getCpuComClockAndDateConstantValue() Invalid setting value");
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to get the property value constant
     * @return Map : set of property values
     */
    public Map<Integer, Integer> getPropertyValueMap() {
        return mPropertyValueMap;
    }

    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    public void getPhoneRepetitionProxy() {
        entryLog();
        VCByte phoneRepetitionValue = new VCByte();
        int phoneRepetition;
        int phoneRepetitionStatus = mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, phoneRepetitionValue);
        if (phoneRepetitionStatus == Error.ERR_FAILED) {
            mLogUtility.warn(IpcServiceManagerConstants.PHONE_REP_PROXI_FAILURE_OCCURED,
                    "IpcPhoneServiceManager getPhoneProxyRepetitionStatus Failure occured",
                    "IpcPhoneServiceManager getPhoneProxyRepetitionStatus Failure occured");
            mIsPhoneRepetition = false;

        } else {
            phoneRepetition = (int) phoneRepetitionValue.value;
            mLogUtility.info(IpcServiceManagerConstants.PHONE_REPETITION_VALUE, phoneRepetition,
                    "phoneRepetition value ;" + phoneRepetition);
            if (phoneRepetition == IpcServiceManagerConstants.REPETITION_ABSENT) {
                mIsPhoneRepetition = false;
            } else if (phoneRepetition == IpcServiceManagerConstants.REPETITION_PRESENT) {
                mIsPhoneRepetition = true;
            } else {
                mLogUtility.warn(IpcServiceManagerConstants.DEFAULT_PHONE_REPETITION_VALUE,
                        " IpcPhoneServiceManager getPhoneProxyRepetitionStatus default phoneRepetition Value",
                        " IpcPhoneServiceManager getPhoneProxyRepetitionStatus default phoneRepetition Value");
            }
            mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                    "Value of PhoneRepetition :" + mIsPhoneRepetition);
        }
        exitLog();
    }

    /**
     * @brief Method to get PROXI and check the Audio Repetition is absent or present
     */
    private void getAudioRepetitionProxy() {
        entryLog();
        VCByte audioRepetitionValue = new VCByte();
        int audioRepetition;
        int audioRepetitionStatus = mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_AUDIO_REPETITION, audioRepetitionValue);
        if (audioRepetitionStatus == Error.ERR_FAILED) {
            mLogUtility.warn(IpcServiceManagerConstants.AUDIO_REP_PROXI_FAILURE_OCCURED,
                    "getAudioRepetitionProxy Failure occured");
            mIsAudioRepetition = false;

        } else {
            audioRepetition = (int) audioRepetitionValue.value;
            mLogUtility.info(IpcServiceManagerConstants.AUDIO_REPETITION_VALUE, audioRepetition,
                    "audioRepetition value ;" + audioRepetition);
            if (audioRepetition == IpcServiceManagerConstants.REPETITION_ABSENT) {
                mIsAudioRepetition = false;
            } else if (audioRepetition == IpcServiceManagerConstants.REPETITION_PRESENT) {
                mIsAudioRepetition = true;
            } else {
                mLogUtility.warn(IpcServiceManagerConstants.DEFAULT_AUDIO_REPETITION_VALUE,
                        " IpcPhoneServiceManager getAudioProxyRepetitionStatus default "
                                + "audioRepetition Value");
            }
            mLogUtility.info(IpcServiceManagerConstants.IS_AUDIO_REPETITION,
                    "Value of AudioRepetition :" + mIsAudioRepetition);
        }
        exitLog();
    }

    /**
     * @brief Method to call when service connection is successfully connected to
     *        VehicleConfigService.
     */
    public void getNavRepetitionProxy() {
        entryLog();
        VCByte navRepetitionValue = new VCByte();
        int navRepetition;
        int navRepetitionStatus = mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_NAV_REPETITION, navRepetitionValue);
        if (navRepetitionStatus == Error.ERR_FAILED) {
            mLogUtility.warn(IpcServiceManagerConstants.PHONE_REP_PROXI_FAILURE_OCCURED,
                    "IpcNavServiceManager getNavProxyRepetitionStatus Failure occured",
                    "IpcNavServiceManager getNavProxyRepetitionStatus Failure occured");
            mIsNavRepetition = false;

        } else {
            navRepetition = (int) navRepetitionValue.value;
            mLogUtility.info(IpcServiceManagerConstants.PHONE_REPETITION_VALUE, navRepetition,
                    "navRepetition value ;" + navRepetition);
            if (navRepetition == IpcServiceManagerConstants.REPETITION_ABSENT) {
                mIsNavRepetition = false;
            } else if (navRepetition == IpcServiceManagerConstants.REPETITION_PRESENT) {
                mIsNavRepetition = true;
            } else {
                mLogUtility.warn(IpcServiceManagerConstants.DEFAULT_PHONE_REPETITION_VALUE,
                        " IpcNavServiceManager getNavProxyRepetitionStatus default navRepetition Value",
                        " IpcNavServiceManager getNavProxyRepetitionStatus default navRepetition Value");
            }
            mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                    "Value of NavRepetition :" + mIsNavRepetition);
        }
        exitLog();
    }

    /**
     * @brief Method to check the Phone Repetition is absent or present
     * @return boolean PROXY_PHONE_REPETITION is true/ false
     */
    public boolean isPhoneRepetition() {
        mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                "Value of PhoneRepetition :" + mIsPhoneRepetition);
        return mIsPhoneRepetition;

    }

    /**
     * @brief Method to check the Audio Repetition is absent or present
     * @return boolean PROXY_AUDIO_REPETITION is true/false
     */
    public boolean isAudioRepetition() {
        mLogUtility.info(IpcServiceManagerConstants.IS_AUDIO_REPETITION,
                "Value of AudioRepetition :" + mIsAudioRepetition);

        return mIsAudioRepetition;

    }

    /**
     * @brief Method to check the Navigation Repetition is absent or present
     * @return boolean PROXY_NAV_REPETITION is true/ false
     */
    public boolean isNavRepetition() {
        mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                "Value of NavRepetition :" + mIsNavRepetition);
        return mIsNavRepetition;

    }

    /**
     * @brief Method to get the  MetaDataProcessing  Status
     * @return boolean mIsMetaDataProcessing is true/ false
     */
    public boolean getMetaDataProcessingStatus() {
        mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                "Value of notifyMetaDataProcessingStatus :" + mIsMetaDataProcessing);
        return mIsMetaDataProcessing;

    }

    /**
     * @brief Method to check the MetaData processing Status
     */
    public void notifyMetaDataProcessingStatus(boolean status) {
        mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                "Value of notifyMetaDataProcessingStatus :" + status);
        mIsMetaDataProcessing = status;
    }

    /**
     * @brief Method to get the Navigation Repetition Status
     * @return boolean mNavRepetitionStatus is true/ false
     */
    public boolean getNavRepetitionStatus() {
        mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                "Value of NavRepetitionStatus :" + mNavRepetitionStatus);
        return mNavRepetitionStatus;

    }

    /**
     * @brief Method to check the Navigation Repetition Status
     */
    public void notifyNavRepetition(int status) {
        mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                "Value of NavRepetitionStatus :" + status);
        if (status == 1) {
            mNavRepetitionStatus = true;
        } else {
            mNavRepetitionStatus = false;
        }
    }

    /**
     * @brief Method to get the TurnByTurnProcessing  Status
     * @return boolean mIsTurnByTurnProcessing is true/ false
     */
    public boolean getTurnByTurnProcessingStatus() {
        mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                "Value of TurnByTurnProcessingStatus :" + mIsTurnByTurnProcessing);
        return mIsTurnByTurnProcessing;

    }

    /**
     * @brief Method to check the Navigation Repetition Status
     */
    public void notifyTurnByTurnProcessingStatus(boolean status) {
        mLogUtility.info(IpcServiceManagerConstants.MIS_PHONE_REPETITION,
                "Value of notifyTurnByTurnProcessingStatus :" + status);
        mIsTurnByTurnProcessing = status;
    }

    /**
     * @brief Method to get steering wheel controla on IPC availablity when service connection
     *       is successfully connected to VehicleConfigService.
     */
    public void getSteeringWheelControlProxy() {
        entryLog();
        VCByte steeringWheelControlValue = new VCByte();
        int steeringWheelControl;
        int steeringWheelOnControlStatus = mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .STEERING_WHEEL_CONTROL_PROXI, steeringWheelControlValue);
        if (steeringWheelOnControlStatus == Error.ERR_FAILED) {
            mLogUtility.warn(IpcServiceManagerConstants.STEERING_WHEEL_CONTROL_PROXI_FAILURE_OCCURED,
                    "IpcPhoneServiceManager getSteeringWheelControlProxy Failure occured");
            mIsSteeringWheelControlAvailable = false;

        } else {
            steeringWheelControl = (int) steeringWheelControlValue.value;
            mLogUtility.info(IpcServiceManagerConstants.STEERING_WHEEL_CONTROL_PROXI_VALUE,
                    "steeringWheelControl value ;" + steeringWheelControl);
            if (steeringWheelControl == IpcServiceManagerConstants.STEERING_WHEEL_CONTROL_ABSENT) {
                mIsSteeringWheelControlAvailable = false;
            } else if (steeringWheelControl == IpcServiceManagerConstants
                    .STEERING_WHEEL_CONTROL_PRESENT) {
                mIsSteeringWheelControlAvailable = true;
            } else {
                mLogUtility.warn(IpcServiceManagerConstants.STEERING_WHEEL_CONTROL_PROXI_VALUE,
                        " IpcPhoneServiceManager getSteeringWheelControlProxy default Value");
            }
            mLogUtility.info(IpcServiceManagerConstants.STEERING_WHEEL_CONTROL_PROXI_VALUE,
                    "boolean Value of steeringWheelControl :" + mIsSteeringWheelControlAvailable);

        }
        exitLog();
    }

    /**
     * @brief Method to check get steering wheel controla on IPC PROXI is absent or present
     * @return boolean STEERING_WHEEL_CONTROL_PROXI is true/ false
     */
    public boolean isSteeringWheelControlAvailable() {
        mLogUtility.info(IpcServiceManagerConstants.STEERING_WHEEL_CONTROL_PROXI_VALUE,
                "boolean Value of steeringWheelControl :" + mIsSteeringWheelControlAvailable);
        return mIsSteeringWheelControlAvailable;

    }

    /**
     * @brief Method to get the actual value for phone repetition feature.
     * @param settingValue : property value.
     * @return int : int value as per settingValue
     */
    public int getPhoneRepetitionResponseValue(int settingValue) {
        byte value = getSwappedValue(settingValue);
        return value;
    }

    /**
     * @brief Method to get the actual value for nav repetition feature.
     * @param settingValue : property value.
     * @return int : int value as per settingValue
     */
    public int getNavRepetitionResponseValue(int settingValue) {
        byte value = getSwappedValue(settingValue);
        return value;
    }

    /**
     * @brief Method to get the actual value for repetition feature.
     * @param settingValue : property value.
     * @return int : int value as per settingValue
     */
    private byte getSwappedValue(int settingValue) {
        byte value;
        if (settingValue == IpcManagerConstants.INITIAL_VALUE) {
            value = IpcManagerConstants.INITIAL_VALUE_ONE;
        } else {
            value = IpcManagerConstants.INITIAL_VALUE;
        }
        return value;
    }

    /**
     * @brief Method to check the given signal is Send only signal or not .
     * @param kind : signal kind.
     * @return boolean : signal type
     */
    public boolean isSendOnlySignal(int kind) {
        boolean value = false;
        switch (getVehicleModelName()) {
            case VehicleModel.MX:
                if (kind == IpcManagerConstants.Kind.FL_HS_TLM
                        || kind == IpcManagerConstants.Kind.FR_HS_TLM
                        || kind == IpcManagerConstants.Kind.HSW_TLM
                        || kind == IpcManagerConstants.Kind.FL_VS_TLM
                        || kind == IpcManagerConstants.Kind.FR_VS_TLM
                        || kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                    value = true;
                }
                break;
            case VehicleModel.RENEGADE:
            case VehicleModel.TORO_MCA:
            case VehicleModel.TIPO:
                if (kind == IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID
                        || kind == IpcManagerConstants.Kind.RESET_TRIP_A
                        || kind == IpcManagerConstants.Kind.RESET_TRIP_B) {
                    value = true;
                }
                break;
            case VehicleModel.DUCATO:
            case VehicleModel.VEHICLE_363:
            case VehicleModel.VEHICLE_376:
            case VehicleModel.PROMASTER:
                if (kind == IpcManagerConstants.Kind.RESET_TRIP_A
                        || kind == IpcManagerConstants.Kind.RESET_TRIP_B) {
                    value = true;
                }
                break;
            case VehicleModel.DUV598:
                if (kind == IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION) {
                    value = true;
                }
                break;
            case VehicleModel.CHEROKEE:
                if (kind == IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE
                        || kind == IpcManagerConstants.Kind.EC_MIRROR_STATUS
                        || kind == IpcManagerConstants.Kind.FL_HS_TLM
                        || kind == IpcManagerConstants.Kind.FR_HS_TLM
                        || kind == IpcManagerConstants.Kind.HSW_TLM
                        || kind == IpcManagerConstants.Kind.FL_VS_TLM
                        || kind == IpcManagerConstants.Kind.FR_VS_TLM
                        || kind == IpcManagerConstants.Kind.CALL_ACTION
                        || kind == IpcManagerConstants.Kind.CALL_REQUEST
                        || kind == IpcManagerConstants.Kind.CLEAR_PERSONAL_DATA
                        || kind == IpcManagerConstants.Kind.PRIVACY_MODE
                        || kind == IpcManagerConstants.Kind.RESET_RESTORE_APPS
                        || kind == IpcManagerConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT
                        || kind == IpcManagerConstants.Kind.WIFI) {
                    value = true;
                }
                break;
            case VehicleModel.VEHICLE_DT25:
                if (kind == IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE
                        || kind == IpcManagerConstants.Kind.PRIVACY_MODE
                        || kind == IpcManagerConstants.Kind.CLEAR_PERSONAL_DATA
                        || kind == IpcManagerConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT
                        || kind == IpcManagerConstants.Kind.RESET_RESTORE_APPS
                        || kind == IpcManagerConstants.Kind.CALL_ACTION
                        || kind == IpcManagerConstants.Kind.CALL_REQUEST
                        || kind == IpcManagerConstants.Kind.WIFI
                        || kind == IpcManagerConstants.Kind.FOA_ALERT_TYPE
                        || kind == IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK
                        || kind == IpcManagerConstants.Kind.STFA_FT_ALERT_PRESS
                        || kind == IpcManagerConstants.Kind.STFA_RR_ALERT_PRESS) {
                    value = true;
                }
                break;
            default:
                value = false;
                break;
        }
        mLogUtility.info(IpcServiceManagerConstants.IPC_FORMATTER_SEND_ONLY_SIGNAL_CHECK_RESULT,
                "kind : " + kind + " result :" + value);
        return value;
    }

    /**
     * @brief Method to get the name of the string from resource.
     * @param resourceValue   checkbox state
     * @return string: Name of the constant.
     */
    public String getStringResource(int resourceValue) {
        String stringResource = "";
        try {
            if (mContext != null) {
                stringResource = mContext.getResources().getString(resourceValue);
            }
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog("getStringResource() exception occured", noSuchFieldError);
            mLogUtility.debug(IpcServiceManagerConstants.UTIL_RESOURCE_STRING_NO_SUCH_FIELD_ERROR,
                    noSuchFieldError.getMessage());
        }
        return stringResource;
    }

    /**
     * @brief Method to set the context.
     * @param context Context of service.
     */
    public void setContext(Context context) {
        this.mContext = context;
    }

    /**
     * @brief Method to check Mute feature is support or not based on the carline and proxi
     * @return boolean value
     */
    public boolean isMuteStatusSupport() {
        boolean isMuteStatusSupport = false;
        switch (getVehicleModelName()) {
            case IpcServiceManagerConstants.VehicleModel.CHEROKEE:
            case IpcServiceManagerConstants.VehicleModel.MX:
            case IpcServiceManagerConstants.VehicleModel.DUV598:
            case IpcServiceManagerConstants.VehicleModel.RENEGADE:
            case IpcServiceManagerConstants.VehicleModel.TORO_MCA:
            case IpcServiceManagerConstants.VehicleModel.BEV:
            case IpcServiceManagerConstants.VehicleModel.DUCATO:
            case IpcServiceManagerConstants.VehicleModel.TIPO:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_363:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_376:
            case IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA:
            case IpcServiceManagerConstants.VehicleModel.PROMASTER:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25:
                isMuteStatusSupport = isAudioRepetition();
                break;
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DJD2:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DS:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_RU:
                isMuteStatusSupport = true;
                break;
            default:
        }
        return isMuteStatusSupport;
    }

    /**
     * @brief Method to check AudioOff and AntiTheft feature is support or not based on the carline and proxi
     * @return boolean value
     */
    public boolean isAudioOffSupport() {
        boolean isAudioOffSupport = false;
        switch (getVehicleModelName()) {
            case IpcServiceManagerConstants.VehicleModel.CHEROKEE:
            case IpcServiceManagerConstants.VehicleModel.MX:
            case IpcServiceManagerConstants.VehicleModel.DUV598:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25:
                isAudioOffSupport = isAudioRepetition();
                break;
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DJD2:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DS:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_RU:
                isAudioOffSupport = true;
                break;
            default:
                isAudioOffSupport = false;
        }
        return isAudioOffSupport;
    }

    /**
     * @brief Method to check ECALL feature is support or not based on the carline and proxi
     * @return boolean value
     */
    public boolean isEcallSupport() {
        boolean isEcallSupport = false;
        switch (getVehicleModelName()) {
            case IpcServiceManagerConstants.VehicleModel.CHEROKEE:
            case IpcServiceManagerConstants.VehicleModel.MX:
            case IpcServiceManagerConstants.VehicleModel.DUV598:
            case IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25:
                isEcallSupport = isAudioRepetition();
                break;
            default:
                isEcallSupport = false;
        }
        return isEcallSupport;
    }


    /**
     * @brief Method to return IPC Vehicle Setup data
     * @return byte[] : IPC Vehicle Setup data
     */
    public byte[] getIpcVehicleSetupData() {
        entryLog();
        byte[] data = new byte[]{
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_SETTING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_CHIME_VOLUME)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUDIO_REPETITION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION)),
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID)),
            IpcManagerConstants.DEFAULT_VALUE, };
        exitLog();
        return data;
    }


    /**
     * @brief Method to return IPC Vehicle data for wl
     * @return byte[] : IPC Vehicle data
     */
    public byte[] getIpcVehicleSetupWlData() {
        entryLog();
        byte[] data = new byte[]{
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)),
            IpcManagerConstants.DEFAULT_VALUE,
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)),
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.EASY_EXIT_D)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.HP_UNITS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.HWA_WHL_VIB)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH)),
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING)),
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MOTORIZED_BELT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.NIGHT_VISION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PROXIMITY_WU)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_SETTING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.STEER_DIRECT_LIGHTS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.STEER_FEEL)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES)),
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TIRE_FILL_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TORQUE_UNIT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.VIRTUAL_WALL)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB)), };
        exitLog();
        return data;
    }

    /**
     * @brief Method to return IPC Vehicle Setup 2 data
     * @return byte[] : IPC Vehicle Setup 2 data
     */
    public byte[] getIpcVehicleSetup2Data() {
        entryLog();
        byte[] data = new byte[]{
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_MAINTENANCE_FDBK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE)),
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION)),
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_LEVEL)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.E_SAVE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind
                    .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION)),
        };

        exitLog();
        return data;
    }

    /**
     * @brief Method to return IPC Vehicle Setup 3 data
     * @return byte[] : IPC Vehicle Setup 3 data
     */
    public byte[] getIpcVehicleSetup3Data() {
        entryLog();
        byte[] data = new byte[]{
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.HWA_WHL_VIB)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)), };
        exitLog();
        return data;
    }

    /**
     * @brief Method to return IPC Vehicle Setup 4 data
     * @return byte[] : IPC Vehicle Setup 4 data
     */
    public byte[] getIpcVehicleSetup4Data() {
        entryLog();
        byte[] data = new byte[]{
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL)), };
        exitLog();
        return data;
    }

    /**
     * @brief Method to return IPC Vehicle data for DT25
     * @return byte[] : IPC Vehicle data
     */
    public byte[] getIpcVehicleSetupDT25Data() {
        entryLog();
        byte[] data = new byte[]{
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)),
            IpcManagerConstants.DEFAULT_VALUE,
            IpcManagerConstants.DEFAULT_VALUE,
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE)),
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)),
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.EASY_EXIT_D)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)),
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS)),
            IpcManagerConstants.INVALID_VALUE,
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.HP_UNITS)),
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH)),
            IpcManagerConstants.INVALID_VALUE,
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.IPCPROGRAMMED)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING)),
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)),
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PROXIMITY_WU)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)),
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE)),
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS)),
            IpcManagerConstants.INVALID_VALUE,
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES)),
            IpcManagerConstants.DEFAULT_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE)),
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TIRE_FILL_ALERT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TORQUE_UNIT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE)),
            IpcManagerConstants.INVALID_VALUE,
            IpcManagerConstants.INVALID_VALUE,
            IpcManagerConstants.INVALID_VALUE,
            IpcManagerConstants.INVALID_VALUE,
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SPAAK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_SIDE_STEP)),
            IpcManagerConstants.INVALID_VALUE,
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NAME)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NUMBER)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT)),
        };
        exitLog();
        return data;
    }

    /**
     * @brief Method to return IPC Vehicle setup 2 data for DT25
     * @return byte[] : IPC Vehicle setup 2 data
     */
    public byte[] getIpcVehicleSetup2DT25Data() {
        entryLog();
        byte[] data = new byte[]{
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FOA_ALERT_TYPE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_KPH)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_MPH)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_TYPE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_TYPE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_TYPE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_TYPE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_TYPE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_TYPE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_SERVICE_MODE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.FUEL_SAVER_DISP)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_TAILGATE)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT)),
            (byte) ((int) mPropertyValueMap.get(IpcManagerConstants.Kind.BED_LOWERING_MODE)),
        };
        exitLog();
        return data;
    }

    /**
     * @brief Method to check the  signal group
     */
    public boolean isValidForRequestedCarline(int commandGroup, String vehicelModel) {
        boolean isValidSignal = false;
        switch (vehicelModel) {
            case VehicleModel.BEV:
            case VehicleModel.DUCATO:
            case VehicleModel.TIPO:
            case VehicleModel.VEHICLE_363:
            case VehicleModel.VEHICLE_376:
            case VehicleModel.DUV598:
            case VehicleModel.RENEGADE_MCA:
                if (commandGroup == VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ
                        || commandGroup == VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ) {
                    isValidSignal = true;
                }
                break;

            case VehicleModel.MX:
                if (commandGroup == VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ
                        || commandGroup == VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ
                        || commandGroup == VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ
                        || commandGroup == VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ) {
                    isValidSignal = true;
                }
                break;

            case VehicleModel.RENEGADE:
            case VehicleModel.TORO_MCA:
                if (commandGroup == VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ) {
                    isValidSignal = true;
                }
                break;

            case VehicleModel.CHEROKEE:
                if (commandGroup == VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ_WL) {
                    isValidSignal = true;
                }
                break;
            case VehicleModel.PROMASTER:
                if (commandGroup == VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ
                        || commandGroup == VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ
                        || commandGroup == VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ) {
                    isValidSignal = true;
                }
                break;
            case VehicleModel.VEHICLE_DT25:
                if (commandGroup == VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ_WL
                        || commandGroup == VCpuCommands.SUBCMD_TELEMATIC_FD_1) {
                    isValidSignal = true;
                }
                break;
            default:
                isValidSignal = false;
                break;
        }

        return isValidSignal;
    }


    public boolean getIsTelematicAckReceived() {
        return mIsTelematicAckReceived;
    }

    public void setIsTelematicAckReceived(boolean mIsTelematicAckReceived) {
        this.mIsTelematicAckReceived = mIsTelematicAckReceived;
    }

    public boolean ismIsInvalidValuesReceived() {
        return mIsInvalidValuesReceived;
    }

    public void setmIsInvalidValuesReceived(boolean mIsInvalidValuesReceived) {
        this.mIsInvalidValuesReceived = mIsInvalidValuesReceived;
    }

    /**
     * @brief Method to check the received valid data or not
     * @param data byte array
     * @param kind kind value
     * @return boolaen value of check status
     */
    public boolean checkForValidValue(byte[] data, int kind) {
        boolean result = false;
        int limit = 0;
        if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS) {
            limit = data.length - 1;
        } else {
            limit = data.length;
        }

        for (int i = 0; i < limit; i++) {
            if (data[i] == IpcManagerConstants.DEFAULT_BYTE_VALUE_FF) {
                result = false;
            } else {
                result = true;
                break;
            }
        }

        return result;
    }

    /**
     * @brief Method to return Ignition status.
     * @return boolean variable for Ignition status
     */
    public boolean getIsIgnStatusOff() {
        return mIsIgnStatusOff;
    }

    /**
     * @brief Setter method to get the value of Ignition status.
     * @param mIsIgnStatusOff : boolean value of Ignition status
     */
    public void setIsIgnStatusOff(boolean mIsIgnStatusOff) {
        this.mIsIgnStatusOff = mIsIgnStatusOff;
    }

    /**
     * @brief Method to get mIsSendRequestAfterIgnOn value
     * @return boolean value of mIsSendRequestAfterIgnOn
     */
    public boolean getIsSendRequestAfterIgnOn() {
        return mIsSendRequestAfterIgnOn;
    }

    /**
     * @brief Method to set the value of mIsSendRequestAfterIgnOn
     * @param isSendRequestAfterIgnOn boolean value of mIsSendRequestAfterIgnOn
     */
    public void setIsSendRequestAfterIgnOn(boolean isSendRequestAfterIgnOn) {
        this.mIsSendRequestAfterIgnOn = isSendRequestAfterIgnOn;
    }

    /**
     * @brief Method to get mIsSendRequest2AfterIgnOn value
     * @return boolean value of mIsSendRequest2AfterIgnOn
     */
    public boolean getIsSendRequest2AfterIgnOn() {
        return mIsSendRequest2AfterIgnOn;
    }

    /**
     * @brief Method to set the value of mIsSendRequest2AfterIgnOn
     * @param isSendRequest2AfterIgnOn boolean value of mIsSendRequest2AfterIgnOn
     */
    public void setIsSendRequest2AfterIgnOn(boolean isSendRequest2AfterIgnOn) {
        this.mIsSendRequest2AfterIgnOn = isSendRequest2AfterIgnOn;
    }

    /**
     * @brief Method to get mIsSendRequest3AfterIgnOn value
     * @return boolean value of mIsSendRequest3AfterIgnOn
     */
    public boolean getIsSendRequest3AfterIgnOn() {
        return mIsSendRequest3AfterIgnOn;
    }

    /**
     * @brief Method to set the value of mIsSendRequest3AfterIgnOn
     * @param isSendRequest3AfterIgnOn boolean value of mIsSendRequest3AfterIgnOn
     */
    public void setIsSendRequest3AfterIgnOn(boolean isSendRequest3AfterIgnOn) {
        this.mIsSendRequest3AfterIgnOn = isSendRequest3AfterIgnOn;
    }

    /**
     * @brief Method to get mIsSendRequest4AfterIgnOn value
     * @return boolean value of mIsSendRequest4AfterIgnOn
     */
    public boolean getIsSendRequest4AfterIgnOn() {
        return mIsSendRequest4AfterIgnOn;
    }

    /**
     * @brief Method to set the value of mIsSendRequest4AfterIgnOn
     * @param isSendRequest4AfterIgnOn boolean value of mIsSendRequest4AfterIgnOn
     */
    public void setIsSendRequest4AfterIgnOn(boolean isSendRequest4AfterIgnOn) {
        this.mIsSendRequest4AfterIgnOn = isSendRequest4AfterIgnOn;
    }

    /**
     * @brief Method to check the received valid data or not for IPC_VEHICLE_SETUP2
     * @param data byte array
     * @return boolaen value of check status
     */
    public boolean checkForValidValueForIpc2(byte[] data) {
        boolean result = false;
        int limit = data.length;
        boolean skipDataPart = false;

        for (int i = 0; i < limit; i++) {
            if (i == IpcManagerConstants.NON_RECEPTIONAL_SIGNAL_IPC2) {
                skipDataPart = true; // Not to consider Non receiptional signal value(CACDF-129474)
            }
            if (!skipDataPart) {
                if (data[i] == IpcManagerConstants.DEFAULT_BYTE_VALUE_FF) {
                    result = false;
                } else if (i == IpcManagerConstants.EPB_MAINTENANCEMODE_FDBK) {
                    if (data[IpcManagerConstants.EPB_MAINTENANCEMODE_FDBK] == IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                            || data[IpcManagerConstants.EPB_MAINTENANCEMODE_FDBK]
                            == IpcManagerConstants.DEFAULT_BYTE_VALUE_SNA) {
                        // Data[7] - EPB_Maintenance_Fdbk => value - 1f & ff is considered invalid(CACDF-129474)
                        result = false;
                    } else {
                        result = true;
                        break;
                    }
                } else {
                    result = true;
                    break;
                }
            } else {
                skipDataPart = false;
            }
        }

        return result;
    }

    /**
     * @brief Method to return valid vehicle model for DRLEnable
     * @return boolean true for DRLEnable
     */
    public boolean isValidVehicleModelForDrl() {
        boolean isValid = false;
        if (isVehicleBev() || isVehicleCherokee() || isVehicleMx() || isVehicleRenegade()
                || isVehicleToroMca() || isVehicleTipo() || isVehicleDt25()
                || isVehicle363() || isVehicle376() || isVehicleDuv() || isVehicleRenegadeMca()) {
            isValid = true;
        }
        return isValid;
    }

    /**
     * @brief Method to get gen2 telematic supported vehicle models
     * @return boolean value
     */
    public boolean isGen2Model() {
        boolean isGen2Supported = false;
        if (isVehicleBev() || isVehicleDucato() || isVehicleTipo() || isVehicle363() || isVehicle376() || isVehicleDuv()
                || isVehicleRenegadeMca() || isVehicleCherokee() || isVehicleMx()
                || isVehicleRenegade() || isVehicleToroMca()) {
            isGen2Supported = true;
        }
        return isGen2Supported;
    }

    /**
     * @brief Method to get the value of mIsVehicleSettingsProcessing
     * @return boolean value of mIsVehicleSettingsProcessing
     */
    public boolean getIsVehicleSettingsProcessing() {
        return mIsVehicleSettingsProcessing;
    }

    /**
     * @brief Method to set value of mIsVehicleSettingsProcessing
     * @param mIsVehicleSettingsProcessing boolean value to be set to mIsVehicleSettingsProcessing
     */
    public void setIsVehicleSettingsProcessing(boolean mIsVehicleSettingsProcessing) {
        this.mIsVehicleSettingsProcessing = mIsVehicleSettingsProcessing;
    }

    /**
     * @brief Method to return join byte array
     * @param byte1 : first byte array
     * @param byte2 : second byte array
     * @return byte array
     */
    public static byte[] joinByteArray(byte[] byte1, byte[] byte2) {

        return ByteBuffer.allocate(byte1.length + byte2.length)
                .put(byte1)
                .put(byte2)
                .array();

    }

    /**
     * @brief Method to check if received kind value is single kind-value update for Telematic_FD_1.
     * @param kind : Kind to check.
     * @return boolean result.
     */
    public boolean isValidKindForTelematicFD1(int kind) {
        boolean result;
        switch (kind) {
            case IpcManagerConstants.Kind.TSI_OFFSET_KPH:
            case IpcManagerConstants.Kind.TSI_OFFSET_MPH:
            case IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW:
            case IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE:
            case IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE:
            case IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE:
            case IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE:
            case IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE:
            case IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE:
            case IpcManagerConstants.Kind.AUX_ONE_TYPE:
            case IpcManagerConstants.Kind.AUX_TWO_TYPE:
            case IpcManagerConstants.Kind.AUX_THREE_TYPE:
            case IpcManagerConstants.Kind.AUX_FOUR_TYPE:
            case IpcManagerConstants.Kind.AUX_FIVE_TYPE:
            case IpcManagerConstants.Kind.AUX_SIX_TYPE:
            case IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE:
            case IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE:
            case IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE:
            case IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE:
            case IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE:
            case IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE:
            case IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT:
            case IpcManagerConstants.Kind.EPB_SERVICE_MODE:
            case IpcManagerConstants.Kind.TURN_SIGNAL_VIEW:
            case IpcManagerConstants.Kind.FUEL_SAVER_DISP:
            case IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT:
                result = true;
                break;
            default:
                result = false;
                break;
        }
        return result;
    }

    /**
     * @brief method to set can failure flag.
     * @param isCanFailed boolean value.
     */
    public void isCanFailure(boolean isCanFailed) {
        this.mIsCanFailed = isCanFailed;
    }

    /**
     * @brief Method to get if can failure occurred or not.
     * @return boolean
     */
    public boolean getIsCanFailed() {
        return mIsCanFailed;
    }

    /**
     * @brief Method to check vehicle model supports phone popup settings.
     * @return boolean value.
     */
    public boolean isPhonePopUpSettingSupported() {
        boolean result = false;
        if (isVehicleDt() || isVehicleDjD2() || isVehicleDs()
                || isVehicleRu()) {
            result = true;
        }
        return result;
    }
}
