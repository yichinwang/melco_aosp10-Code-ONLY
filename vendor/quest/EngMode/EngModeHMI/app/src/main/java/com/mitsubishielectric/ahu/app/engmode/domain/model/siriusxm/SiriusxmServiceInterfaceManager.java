package com.mitsubishielectric.ahu.app.engmode.domain.model.siriusxm;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeDetailModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModePropertyPool;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.AntennaStatusInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.EngModeInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class SiriusxmServiceInterfaceManager extends ISiriusxmDiagnosticCallback.Stub
        implements ISiriusxmServiceManager, ServiceConnection {

    /**
     * Member variable to hold the static instance of SiriusxmServiceInterfaceManager.
     */
    private static SiriusxmServiceInterfaceManager sSiriuXmServiceInterfaceManager;

    /**
     * @brief Variable contains reference of ISiriusxmServiceManager.
     */
    private ISiriusxmServiceInterface mSiriusxmServiceInterface = null;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogerInstance;

    /**
     * Member variable for service bound check
     */
    private boolean mIsBound = false;

    /**
     * Instance of EngModePropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private EngModeProperty mChangedEngModeId;


    private ISiriusxmDiagnosticInterface mSiriusxmDiagInterface;

    private EngModeDetailModel mEngModeDetailModel;

    private String mIsUartEnabled = "0";

    /**
     * Memeber variable to store the EngMode started status
     */
    private boolean mIsEngModeStared = false;

    /**
     * Member variable to store signal strength.
     */
    private int mSignalStrength = EngModeHmiConstants.INT_INVALID_VALUE;

    /**
     * Member to store SiriusxmDiagInterface Null Message.
     */
    private String mSiriusxmDiagInterfaceNullMsg = "mSiriusxmDiagInterface is null";

    /**
     * Member to store SDAR Values.
     */
    private Map<Integer, String> mSdarValues = null;

    private boolean mIsFirstEngModeDataRec = false;


    /**
     * @brief Constructor of SiriusxmServiceInterfaceManager class.
     */
    public SiriusxmServiceInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogerInstance.info(EngModeLogIds
                    .SIRIUSXM_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();
    }


    /**
     * @return LogDogServiceInterfaceManager : Instance of LogDogServiceInterfaceManager.
     * @brief Method to get static instance of LogDogServiceInterfaceManager.
     */
    public static SiriusxmServiceInterfaceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        if (sSiriuXmServiceInterfaceManager == null) {
            sSiriuXmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        }
        return sSiriuXmServiceInterfaceManager;
    }

    /**
     * @param sdarProxyValue : SDAR Proxy Value
     * @brief Method to load the sdarValues to map.
     */
    public void loadSdarMap(int sdarProxyValue) {

        String sdarAllInitValue;
        if (sdarProxyValue == EngModeHmiConstants.PROXI_PRESENCE
                || sdarProxyValue == EngModeHmiConstants.PROXI_PRESENCE_2) {
            sdarAllInitValue = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        } else {
            sdarAllInitValue = EngModeHmiConstants.ENG_MODE_NOT_PRESENT_VALUE;
        }
        mSdarValues = new HashMap<>();

        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_SUBSCRIPTION_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_REASON_CODE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_TYPE_ID_A_B_C, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_HW_REV_A_B_C, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_MODE_SW_REV_MAJOR_MINOR_INC, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_SXI_REV_MAJOR_MINOR_INC, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_BB_REV_MAJOR_MINOR_INC, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_H_DED_REV_MAJOR_MINOR_INC, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_RF_REV_MAJOR_MINOR_INC, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_SUSPEND_YEAR_MONTH_DAY, sdarAllInitValue);

        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_BERS1, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_BERS2, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_BERT, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERTA, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERTB, sdarAllInitValue);

        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXP_SMART_FAVS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXTENDED, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IP_AUTH, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IR, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_RECORDING, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_SLAVE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_MUTE_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_ANTENNA_CONNECTED_STATUS, sdarAllInitValue);

        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_BAR, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_ANTENNA, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_AIM_1, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_AIM_2, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_AUDIO_PRESENCE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_SIGNAL_STRENGTH, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TUNER_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_A_LOCK_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_B_LOCK_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS1, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS2, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERT, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSW, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RST, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSSI, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_RECEIVER_STATE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTA, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTB, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2B, sdarAllInitValue);

        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BARS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_ANTENNA, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_AIM1, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_AIM2, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_AUDIO_PRESENCE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL_STRENTH, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RFAGC_BACK_OFF, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_IFAGC_BACK_OFF, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_REFERENCE_FREQ_OFFSET, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RSSI, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_BARS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_ANTENNA, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_AIM1, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_AIM2, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_AUDIO_PRESENCE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL_STRENTH, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_RFAGC_BACK_OFF, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_IFAGC_BACK_OFF, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_BER_TERR_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_OBER_PIPE_5, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_CN_TERR_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_RS_WORD_ERROR_RATE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_RS_CORR_ERROR_RATE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_0, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_1, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_2, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_3, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_REFERENCE_FREQ_OFFSET, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_RSSI, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_1A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_2A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_TERR_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_RADIO_STRING, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_IVSM_ID, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_MODULE_ID, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_ID, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_MODULE_VER, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_VER, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_C, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_CAPABILITIES, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_PRODUCTION_DATA, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_C, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_B, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_A_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_B_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_A_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_B_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TA_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TB_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_RAW_VALUE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S1_A_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S2_A_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_TA_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_RAW_VALUE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_QPSK, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_MCM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_RAW_VALUE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_QPSK, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_MCM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_RAW_VALUE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_QPSK, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_MCM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_TDM, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_RAW_VALUE, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_OVER, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_UNDER, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_IF_AGC, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PL_LOCK, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PLUSE_BLOCKER, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RF_AGC, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RAW_VALUES, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_OVER, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_UNDER, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_IF_AGC, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PL_LOCK, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PLUSE_BLOCKER, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RF_AGC, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RAW_VALUES, sdarAllInitValue);

        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_HARDWARE_VER_X40, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_FIRMWARE_VER_X40, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_COP_FIRMWARE_VER_X28, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAP_FIRMWARE_VER_X28, sdarAllInitValue);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TF, sdarAllInitValue);
    }

    /**
     * @return mSdarValues : Sdar values map.
     * @brief Method to get sdarValue Map.
     */
    public Map<Integer, String> getSdarValueMap(int sdarProxyValue) {
        if (mSdarValues == null || mSdarValues.isEmpty()) {
            loadSdarMap(sdarProxyValue);
        }
        return mSdarValues;
    }


    /**
     * @brief Method to bind LogDogService.
     * @param context : context of the Fragment Activity
     */
    @Override
    public void bindSiriusxmService(Context context) {
        TraceLog.entryLog();
        if (!mIsBound) {
            Intent siriusxmSrvMngIntent = new Intent();

            //bind to logdog service with package and class name
            siriusxmSrvMngIntent.setClassName(SiriusxmConstants.SIRIUSXM_SERVICE_PACKAGE_NAME,
                    SiriusxmConstants.SIRIUSXM_SERVICE_CLASS_NAME);

            siriusxmSrvMngIntent.putExtra(EngModeHmiConstants.ENG_MODE_BINDER_TYPE,
                    EngModeHmiConstants.DEFAULT_BUNDLE_INT_VALUE);
            if (context.bindService(siriusxmSrvMngIntent, this,
                    Context.BIND_AUTO_CREATE)) {
                mLogerInstance.info(EngModeLogIds
                        .SIRIUSXM_INTERFACE_MANAGER_BINDING_SUCCESSFUL);
                mIsBound = true;
            } else {
                mLogerInstance.warn(EngModeLogIds
                        .SIRIUSXM_INTERFACE_MANAGER_BINDING_FAILED);
            }
        } else {
            mLogerInstance.info(EngModeLogIds
                    .SIRIUSXM_INTERFACE_MANAGER_BINDING_SIRIUSXMSERVICE_ALREADY_INITIALIZED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief method to update Data to the property pool.
     */
    private void updateData(int propertyId, String propertyValue) {
        List<EngModeListItem> detailList = mEngModePropertyPool
                .getEngModeDetailList();
        boolean isIdFound = false;
        for (int i = 0; i < detailList.size(); i++) {
            if (detailList.get(i).getPropertyId() == propertyId) {
                detailList.get(i).setPropertyValue(propertyValue);
                isIdFound = true;
                break;
            }
        }
        if (isIdFound) {
            mEngModePropertyPool.setEngModeDetailList(detailList);
            mChangedEngModeId.setPropertyData(propertyId);
        }
    }


    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateBitErrorList(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.SDAR_BERS1:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_BERS1));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_BERS2:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_BERS2));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_BERT:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_BERT));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_OBERS1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_OBERS1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_OBERS1B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_OBERS1B));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_OBERS2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_OBERS2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_OBERS2B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_OBERS2B));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_OBERTA:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_OBERTA));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_OBERTB:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_OBERTB));
                    break;
                default:
                    break;
            }
        }

        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.SDAR_BERS1);
        TraceLog.exitLog();
    }


    /**
     * @brief method to update SDAR Bit Error values.
     * @param engModeInfo : Engmode info data
     */
    private void updateBitErrorValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_BERS1,
                String.valueOf(engModeInfo.getBerS1()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_BERS2,
                String.valueOf(engModeInfo.getBerS2()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_BERT,
                String.valueOf(engModeInfo.getBerT()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1A,
                String.valueOf(engModeInfo.getOberS1A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1B,
                String.valueOf(engModeInfo.getOberS1B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2A,
                String.valueOf(engModeInfo.getOberS2A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2B,
                String.valueOf(engModeInfo.getOberS2B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERTA,
                String.valueOf(engModeInfo.getOberTA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERTB,
                String.valueOf(engModeInfo.getOberTB()));
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarCapList(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_CAPABILITY_ADV_IR));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXP_SMART_FAVS:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_CAPABILITY_EXP_SMART_FAVS));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXTENDED:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_CAPABILITY_EXTENDED));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IP_AUTH:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_CAPABILITY_IP_AUTH));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IR:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_CAPABILITY_IR));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_RECORDING:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_CAPABILITY_RECORDING));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_SLAVE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_CAPABILITY_SLAVE));
                    break;
                default:
                    break;
            }
        }

        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR);
        TraceLog.exitLog();
    }


    /**
     * @brief method to update SDAR Radio Capabilities values.
     * @param engModeInfo : Engmode info data
     */
    private void updateSdarCapValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR,
                String.valueOf(engModeInfo.getCapability().getAdvIr()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXP_SMART_FAVS,
                String.valueOf(engModeInfo.getCapability().getExpSmartFavs()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXTENDED,
                String.valueOf(engModeInfo.getCapability().getExtended()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IP_AUTH,
                String.valueOf(engModeInfo.getCapability().getIpAuth()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IR,
                String.valueOf(engModeInfo.getCapability().getIr()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_RECORDING,
                String.valueOf(engModeInfo.getCapability().getRecording()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_SLAVE,
                String.valueOf(engModeInfo.getCapability().getSlave()));
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarLbLockStaList(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_S1_QPSK));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_QPSK:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_S2_QPSK));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_S1_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_S2_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_MCM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_TERR_MCM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_TERR_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_RAW_VALUE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_RAW_VALUE));
                    break;
                default:
                    break;
            }
        }

        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update SDAR LB LockStaList values.
     * @param engModeInfo : Engmode info data
     */
    private void updateLbLockStaListValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK,
                String.valueOf(engModeInfo.getLowBandQuality().getLockStatus().getS1Qpsk()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_QPSK,
                String.valueOf(engModeInfo.getLowBandQuality().getLockStatus().getS2Qpsk()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_TDM,
                String.valueOf(engModeInfo.getLowBandQuality().getLockStatus().getS1Tdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_TDM,
                String.valueOf(engModeInfo.getLowBandQuality().getLockStatus().getS2Tdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_MCM,
                String.valueOf(engModeInfo.getLowBandQuality().getLockStatus().getTerrMcm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_TDM,
                String.valueOf(engModeInfo.getLowBandQuality().getLockStatus().getTerrTdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_RAW_VALUE,
                String.valueOf(engModeInfo.getLowBandQuality().getLockStatus().getRawValue()));
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarLbLockStaListO(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_O_PIPE));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S1_A_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_O_S1_A_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S2_A_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_O_S2_A_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_RAW_VALUE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_LK_STS_O_RAW_VALUE));
                    break;
                default:
                    break;
            }
        }

        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update SDAR LB LockStaListO values.
     * @param engModeInfo : Engmode info data
     */
    private void updateLbLockStaListOValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE,
                String.valueOf(engModeInfo.getLowBandQuality().getOverlayLockStatus().getPipe()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S1_A_TDM,
                String.valueOf(engModeInfo.getLowBandQuality().getOverlayLockStatus().getS1Tdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S2_A_TDM,
                String.valueOf(engModeInfo.getLowBandQuality().getOverlayLockStatus().getS2Tdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_TA_TDM,
                String.valueOf(engModeInfo.getLowBandQuality().getOverlayLockStatus().getTtdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_RAW_VALUE,
                String.valueOf(engModeInfo.getLowBandQuality().getOverlayLockStatus().getRawValue()));
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarHbLockStaListO(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_O_PIPE_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_O_PIPE_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_A_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_O_S1_A_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_B_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_O_S1_B_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_A_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_O_S2_A_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_B_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_O_S2_B_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TB_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_O_TB_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_RAW_VALUE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_O_RAW_VALUE));
                    break;
                default:
                    break;
            }
        }

        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update SDAR HB LockStaListO.
     * @param engModeInfo : Engmode info data
     */
    private void updateHbLockStaListOValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A,
                String.valueOf(engModeInfo.getHighBandQuality().getoLockStatus().getPipeA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_B,
                String.valueOf(engModeInfo.getHighBandQuality().getoLockStatus().getPipeB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_A_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getoLockStatus().getS1Atdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_B_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getoLockStatus().getS1Btdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_A_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getoLockStatus().getS2Atdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_B_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getoLockStatus().getS2Btdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TA_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getoLockStatus().getTAtdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TB_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getoLockStatus().getTBtdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_RAW_VALUE,
                String.valueOf(engModeInfo.getHighBandQuality().getoLockStatus().getRawValue()));
        TraceLog.exitLog();
    }


    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarHbLockStaListB(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_B_S1_QPSK));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_QPSK:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_B_S2_QPSK));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_B_S1_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_B_S2_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_MCM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_B_TERR_MCM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_B_TERR_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_RAW_VALUE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_B_RAW_VALUE));
                    break;
                default:
                    break;
            }
        }

        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update SDAR HB LockStaListB.
     * @param engModeInfo : Engmode info data
     */
    private void updateHbLockStaListBValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusB().getS1Qpsk()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_QPSK,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusB().getS2Qpsk()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusB().getS1Tdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusB().getS2Tdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_MCM,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusB().getTerrMcm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusB().getTerrTdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_RAW_VALUE,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusB().getRawValue()));
        TraceLog.exitLog();
    }



    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarHbLockStaListA(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_A_S1_QPSK));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_QPSK:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_A_S2_QPSK));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_A_S1_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_A_S2_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_MCM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_A_TERR_MCM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_TDM:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_A_TERR_TDM));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_RAW_VALUE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_LK_STS_A_RAW_VALUE));
                    break;
                default:
                    break;
            }
        }

        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK);
        TraceLog.exitLog();
    }


    /**
     * @brief method to update SDAR HB LockStaListA.
     * @param engModeInfo : Engmode info data
     */
    private void updateHbLockStaListAValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusA().getS1Qpsk()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_QPSK,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusA().getS2Qpsk()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusA().getS1Tdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusA().getS2Tdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_MCM,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusA().getTerrMcm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_TDM,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusA().getTerrTdm()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_RAW_VALUE,
                String.valueOf(engModeInfo.getHighBandQuality().getLockStatusA().getRawValue()));
        TraceLog.exitLog();
    }


    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarLbTunerList(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TNR_ANT_DETECT));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_OVER:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TNR_ANT_OVER));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_UNDER:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TNR_ANT_UNDER));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_IF_AGC:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TNR_IF_AGC));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PL_LOCK:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TNR_PL_LOCK));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PLUSE_BLOCKER:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TNR_PLUSE_BLOCKER));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RF_AGC:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TNR_RF_AGC));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RAW_VALUES:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TNR_RAW_VALUES));
                    break;
                default:
                    break;
            }
        }
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_SET_SDAR_LB_LIST);
        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update SDAR LB Tuner Values.
     * @param engModeInfo : Engmode info data
     */
    private void updateSdarLbTunerValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT,
                String.valueOf(engModeInfo.getLowBandQuality().getTunerStatus().getAntDetect()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_OVER,
                String.valueOf(engModeInfo.getLowBandQuality().getTunerStatus().getAntOver()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_UNDER,
                String.valueOf(engModeInfo.getLowBandQuality().getTunerStatus().getAntUnder()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_IF_AGC,
                String.valueOf(engModeInfo.getLowBandQuality().getTunerStatus().getIfAgc()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PL_LOCK,
                String.valueOf(engModeInfo.getLowBandQuality().getTunerStatus().getPlLock()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PLUSE_BLOCKER,
                String.valueOf(engModeInfo.getLowBandQuality().getTunerStatus().getPulseBlocker()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RF_AGC,
                String.valueOf(engModeInfo.getLowBandQuality().getTunerStatus().getRfAgc()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RAW_VALUES,
                String.valueOf(engModeInfo.getLowBandQuality().getTunerStatus().getRawValue()));
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarHbTunerList(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TNR_ANT_DETECT));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_OVER:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TNR_ANT_OVER));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_UNDER:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TNR_ANT_UNDER));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_IF_AGC:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TNR_IF_AGC));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PL_LOCK:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TNR_PL_LOCK));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PLUSE_BLOCKER:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TNR_PLUSE_BLOCKER));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RF_AGC:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TNR_RF_AGC));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RAW_VALUES:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TNR_RAW_VALUES));
                    break;
                default:
                    break;
            }
        }
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_SET_SDAR_HB_TUNER_LIST);
        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update SDAR HB Tuner Values.
     * @param engModeInfo : Engmode info data
     */
    private void updateSdarHbTunerValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT,
                String.valueOf(engModeInfo.getHighBandQuality().getTunerStatus().getAntDetect()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_OVER,
                String.valueOf(engModeInfo.getHighBandQuality().getTunerStatus().getAntOver()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_UNDER,
                String.valueOf(engModeInfo.getHighBandQuality().getTunerStatus().getAntUnder()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_IF_AGC,
                String.valueOf(engModeInfo.getHighBandQuality().getTunerStatus().getIfAgc()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PL_LOCK,
                String.valueOf(engModeInfo.getHighBandQuality().getTunerStatus().getPlLock()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PLUSE_BLOCKER,
                String.valueOf(engModeInfo.getHighBandQuality().getTunerStatus().getPulseBlocker()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RF_AGC,
                String.valueOf(engModeInfo.getHighBandQuality().getTunerStatus().getRfAgc()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RAW_VALUES,
                String.valueOf(engModeInfo.getHighBandQuality().getTunerStatus().getRawValue()));
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarX28List(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.X28_HB_AIM1:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_AIM1));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL_STRENTH:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_SIGNAL_STRENTH));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RFAGC_BACK_OFF:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RFAGC_BACK_OFF));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_IFAGC_BACK_OFF:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_IFAGC_BACK_OFF));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_BER_SAT_1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_BER_SAT_2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_BER_TERR_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_BER_SAT_1B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_BER_SAT_2B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_BER_TERR_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_OBER_SAT_1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_OBER_SAT_2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_OBER_SAT_2B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_OBER_TERR_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_CN_SATL_1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_CN_SATL_2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_CN_TERR_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_CN_SATL_1B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_CN_SATL_2B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_CN_TERR_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_WORD_ERROR_RATE));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_REFERENCE_FREQ_OFFSET:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_REFERENCE_FREQ_OFFSET));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_RSSI:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_RSSI));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_DEMOD_FREQ_TERR_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_HB_DEMOD_FREQ_TERR_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_BARS:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_BARS));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_AIM1:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_AIM1));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL_STRENTH:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_SIGNAL_STRENTH));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_RFAGC_BACK_OFF:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_RFAGC_BACK_OFF));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_IFAGC_BACK_OFF:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_IFAGC_BACK_OFF));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_BER_SAT_1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_BER_SAT_2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_BER_TERR_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_BER_TERR_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_OBER_PIPE_5:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_OBER_PIPE_5));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_CN_SATL_1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_CN_SATL_2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_CN_TERR_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_CN_TERR_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_RS_WORD_ERROR_RATE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_RS_WORD_ERROR_RATE));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_RS_CORR_ERROR_RATE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_RS_CORR_ERROR_RATE));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_0:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_0));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_1:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_1));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_2:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_2));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_3:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_3));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_REFERENCE_FREQ_OFFSET:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_REFERENCE_FREQ_OFFSET));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_RSSI:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_RSSI));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_DEMOD_FREQ_SAT_1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_DEMOD_FREQ_SAT_2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_TERR_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_LB_DEMOD_FREQ_TERR_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_RADIO_STRING:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_RADIO_STRING));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_IVSM_ID:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_IVSM_ID));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_MODULE_ID:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_MODULE_ID));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_TUNER_ID:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_TUNER_ID));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_MODULE_VER:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_MODULE_VER));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_TUNER_VER:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_TUNER_VER));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_COPFW_VER_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_COPFW_VER_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_C:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_COPFW_VER_C));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_COPFW_VER:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_COPFW_VER));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_SXI_8_VER_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_SXI_8_VER_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_CAPABILITIES:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_CAPABILITIES));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_PRODUCTION_DATA:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_PRODUCTION_DATA));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_TUNER_FW_VERSION_A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_TUNER_FW_VERSION_B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_C:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X28_TUNER_FW_VERSION_C));
                    break;
                default:
                    break;
            }
        }
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_UPDATE_SDAR_X28);
        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.X28_HB_AIM1);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update X28 parameter values.
     * @param engModeInfo : Engmode info data
     */
    private void updateSdarX28Values(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_AIM1,
                String.valueOf(engModeInfo.getHighBandQuality().getAim1()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL_STRENTH,
                engModeInfo.getHighBandQuality().getSignalStrength());
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RFAGC_BACK_OFF,
                String.valueOf(engModeInfo.getHighBandQuality().getRfagBackOff()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_IFAGC_BACK_OFF,
                String.valueOf(engModeInfo.getHighBandQuality().getIfagBackOff()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1A,
                String.valueOf(engModeInfo.getHighBandQuality().getBerSat1A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2A,
                String.valueOf(engModeInfo.getHighBandQuality().getBerSat2A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_A,
                String.valueOf(engModeInfo.getHighBandQuality().getBerTerrA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1B,
                String.valueOf(engModeInfo.getHighBandQuality().getBerSat1B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2B,
                String.valueOf(engModeInfo.getHighBandQuality().getBerSat2B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_B,
                String.valueOf(engModeInfo.getHighBandQuality().getBerTerrB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1A,
                String.valueOf(engModeInfo.getHighBandQuality().getOberSat1A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2A,
                String.valueOf(engModeInfo.getHighBandQuality().getOberSat2A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_A,
                String.valueOf(engModeInfo.getHighBandQuality().getOberTerrA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1B,
                String.valueOf(engModeInfo.getHighBandQuality().getOberSat1B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2B,
                String.valueOf(engModeInfo.getHighBandQuality().getOberSat2B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_B,
                String.valueOf(engModeInfo.getHighBandQuality().getOberTerrB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1A,
                String.valueOf(engModeInfo.getHighBandQuality().getCnSat1A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2A,
                String.valueOf(engModeInfo.getHighBandQuality().getCnSat2A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_A,
                String.valueOf(engModeInfo.getHighBandQuality().getCnTerrA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1B,
                String.valueOf(engModeInfo.getHighBandQuality().getCnSat1B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2B,
                String.valueOf(engModeInfo.getHighBandQuality().getCnSat2B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_B,
                String.valueOf(engModeInfo.getHighBandQuality().getCnTerrB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE,
                String.valueOf(engModeInfo.getHighBandQuality().getRsWordErrorRate()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_A,
                String.valueOf(engModeInfo.getHighBandQuality().getRsWordErrorRateA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_A,
                String.valueOf(engModeInfo.getHighBandQuality().getRsWordErrorRateSatA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_A,
                String.valueOf(engModeInfo.getHighBandQuality().getRsWordErrorRateTerrA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_A,
                String.valueOf(engModeInfo.getHighBandQuality().getRsCorrWordRateSatA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_A,
                String.valueOf(engModeInfo.getHighBandQuality().getRsCorrWordRateTerrA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_B,
                String.valueOf(engModeInfo.getHighBandQuality().getRsWordErrorRateB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_B,
                String.valueOf(engModeInfo.getHighBandQuality().getRsWordErrorRateSatB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_B,
                String.valueOf(engModeInfo.getHighBandQuality().getRsWordErrorRateTerrB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_B,
                String.valueOf(engModeInfo.getHighBandQuality().getRsCorrWordRateSatB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_B,
                String.valueOf(engModeInfo.getHighBandQuality().getRsCorrWordRateTerrB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0A,
                String.valueOf(engModeInfo.getHighBandQuality().getTurboWordErrorRatePipe0A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1A,
                String.valueOf(engModeInfo.getHighBandQuality().getTurboWordErrorRatePipe1A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2A,
                String.valueOf(engModeInfo.getHighBandQuality().getTurboWordErrorRatePipe2A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3A,
                String.valueOf(engModeInfo.getHighBandQuality().getTurboWordErrorRatePipe3A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0B,
                String.valueOf(engModeInfo.getHighBandQuality().getTurboWordErrorRatePipe0B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1B,
                String.valueOf(engModeInfo.getHighBandQuality().getTurboWordErrorRatePipe1B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2B,
                String.valueOf(engModeInfo.getHighBandQuality().getTurboWordErrorRatePipe2B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3B,
                String.valueOf(engModeInfo.getHighBandQuality().getTurboWordErrorRatePipe3B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_REFERENCE_FREQ_OFFSET,
                String.valueOf(engModeInfo.getHighBandQuality().getRefFrequencyOffset()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_RSSI,
                String.valueOf(engModeInfo.getHighBandQuality().getRssi()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1A,
                String.valueOf(engModeInfo.getHighBandQuality().getDemoFreqSat1A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2A,
                String.valueOf(engModeInfo.getHighBandQuality().getDemoFreqSat2A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_A,
                String.valueOf(engModeInfo.getHighBandQuality().getDemoFreqTerrA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1B,
                String.valueOf(engModeInfo.getHighBandQuality().getDemoFreqSat1B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2B,
                String.valueOf(engModeInfo.getHighBandQuality().getDemoFreqSat2B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_B,
                String.valueOf(engModeInfo.getHighBandQuality().getDemoFreqTerrB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_AIM1,
                String.valueOf(engModeInfo.getLowBandQuality().getAim1()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL_STRENTH,
                String.valueOf(engModeInfo.getLowBandQuality().getSignalStrength()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_1A,
                String.valueOf(engModeInfo.getLowBandQuality().getBerSat1()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_2A,
                String.valueOf(engModeInfo.getLowBandQuality().getBerSat2()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_BER_TERR_A,
                String.valueOf(engModeInfo.getLowBandQuality().getBerTerr()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_OBER_PIPE_5,
                String.valueOf(engModeInfo.getLowBandQuality().getOberPipe()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_1A,
                String.valueOf(engModeInfo.getLowBandQuality().getCnSat1()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_2A,
                String.valueOf(engModeInfo.getLowBandQuality().getCnSat2()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_CN_TERR_A,
                String.valueOf(engModeInfo.getLowBandQuality().getCnTerr()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_RS_WORD_ERROR_RATE,
                String.valueOf(engModeInfo.getLowBandQuality().getRsWordErrorRate()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_RS_CORR_ERROR_RATE,
                String.valueOf(engModeInfo.getLowBandQuality().getRsCorrWordRate()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_0,
                String.valueOf(engModeInfo.getLowBandQuality().getTurboWordErrorRatePipe0()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_1,
                String.valueOf(engModeInfo.getLowBandQuality().getTurboWordErrorRatePipe1()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_2,
                String.valueOf(engModeInfo.getLowBandQuality().getTurboWordErrorRatePipe2()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_3,
                String.valueOf(engModeInfo.getLowBandQuality().getTurboWordErrorRatePipe3()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_REFERENCE_FREQ_OFFSET,
                String.valueOf(engModeInfo.getLowBandQuality().getRefFreqencyOffset()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_RSSI,
                String.valueOf(engModeInfo.getLowBandQuality().getRssi()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_1A,
                String.valueOf(engModeInfo.getLowBandQuality().getDemodFreqSat1()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_2A,
                String.valueOf(engModeInfo.getLowBandQuality().getDemodFreqSat2()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_TERR_A,
                String.valueOf(engModeInfo.getLowBandQuality().getDemodFreqTerr()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_IVSM_ID,
                String.valueOf(engModeInfo.getIvsmId()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_MODULE_ID,
                String.valueOf(engModeInfo.getModuleId()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_ID,
                String.valueOf(engModeInfo.getTunerId()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_MODULE_VER,
                String.valueOf(engModeInfo.getModuleVersion()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_VER,
                String.valueOf(engModeInfo.getTunerVersion()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_A,
                String.valueOf(engModeInfo.getCopfwVersionA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_B,
                String.valueOf(engModeInfo.getCopfwVersionB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_C,
                String.valueOf(engModeInfo.getCopfwVersionC()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER,
                String.valueOf(engModeInfo.getCapfwVersion()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_A,
                String.valueOf(engModeInfo.getSxi8VersionA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_B,
                String.valueOf(engModeInfo.getSxi8VersionB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_CAPABILITIES,
                String.valueOf(engModeInfo.getCapabilities()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_PRODUCTION_DATA,
                String.valueOf(engModeInfo.getProductionData()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_A,
                String.valueOf(engModeInfo.getTunerFWVersionA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_B,
                String.valueOf(engModeInfo.getTunerFWVersionB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_C,
                String.valueOf(engModeInfo.getTunerFWVersionC()));
        TraceLog.exitLog();
    }


    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarX40List(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.X40_BAR:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_BAR));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_ANTENNA:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_ANTENNA));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_AIM_1:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_AIM_1));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_AIM_2:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_AIM_2));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_AUDIO_PRESENCE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_AUDIO_PRESENCE));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_SIGNAL_STRENGTH:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_SIGNAL_STRENGTH));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TUNER_STATUS:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_TUNER_STATUS));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_A_LOCK_STATUS:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_ENS_A_LOCK_STATUS));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_B_LOCK_STATUS:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_ENS_B_LOCK_STATUS));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS1:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_BERS1));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS2:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_BERS2));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERT:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_BERT));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_C_N_S1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_C_N_S1B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_C_N_S2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_C_N_S2B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSW:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_RSW));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSS:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_RSS));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RST:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_RST));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSSI:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_RSSI));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TF:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_SIG_QLTY_TF));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_RECEIVER_STATE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_RECEIVER_STATE));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_OBERS1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_OBERS1B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_OBERS2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_OBERS2B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTA:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_OBERTA));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTB:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_OBERTB));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2A:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2A));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1B));
                    break;
                case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2B:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2B));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_MODULE_TYPE_ID_A_B_C:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_MODULE_TYPE_ID_A_B_C));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_MODULE_HW_REV_A_B_C:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_MODULE_HW_REV_A_B_C));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_MODE_SW_REV_MAJOR_MINOR_INC:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_MODE_SW_REV_MAJOR_MINOR_INC));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_SXI_REV_MAJOR_MINOR_INC:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_SXI_REV_MAJOR_MINOR_INC));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_BB_REV_MAJOR_MINOR_INC:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_BB_REV_MAJOR_MINOR_INC));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_H_DED_REV_MAJOR_MINOR_INC:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_H_DED_REV_MAJOR_MINOR_INC));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_RF_REV_MAJOR_MINOR_INC:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_RF_REV_MAJOR_MINOR_INC));
                    break;
                default:
                    break;
            }

        }
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_UPDATE_SDAR_X40);
        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.X40_BAR);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update X40 parameter values .
     * @param engModeInfo : Engmode info data
     */
    private void updateSdarX40Values(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_BAR,
                String.valueOf(engModeInfo.getBars()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_ANTENNA,
                String.valueOf(engModeInfo.getAntenna()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_AIM_1,
                String.valueOf(engModeInfo.getAim1()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_AIM_2,
                String.valueOf(engModeInfo.getAim2()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_AUDIO_PRESENCE,
                String.valueOf(engModeInfo.getAudioPresence()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_SIGNAL_STRENGTH,
                String.valueOf(engModeInfo.getSignalStrength()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TUNER_STATUS,
                String.valueOf(engModeInfo.getAudioPresence()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_A_LOCK_STATUS,
                String.valueOf(engModeInfo.getEnsaLockStatus()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_B_LOCK_STATUS,
                String.valueOf(engModeInfo.getEnsbLockStatus()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS1,
                String.valueOf(engModeInfo.getBerS1()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS2,
                String.valueOf(engModeInfo.getBerS2()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERT,
                String.valueOf(engModeInfo.getBerT()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1A,
                String.valueOf(engModeInfo.getCn1a()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1B,
                String.valueOf(engModeInfo.getCn1b()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2A,
                String.valueOf(engModeInfo.getCn2a()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2B,
                String.valueOf(engModeInfo.getCn2b()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSW,
                String.valueOf(engModeInfo.getRsw()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSS,
                String.valueOf(engModeInfo.getRss()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RST,
                String.valueOf(engModeInfo.getRst()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TF,
                String.valueOf(engModeInfo.getTf()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSSI,
                String.valueOf(engModeInfo.getRssi()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_RECEIVER_STATE,
                String.valueOf(engModeInfo.getReceiverState()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1A,
                String.valueOf(engModeInfo.getOberS1A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1B,
                String.valueOf(engModeInfo.getOberS1B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2A,
                String.valueOf(engModeInfo.getOberS2A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2B,
                String.valueOf(engModeInfo.getOberS2B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTA,
                String.valueOf(engModeInfo.getOberTA()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTB,
                String.valueOf(engModeInfo.getOberTB()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0A,
                String.valueOf(engModeInfo.getTurboWordErrorRate0A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1A,
                String.valueOf(engModeInfo.getTurboWordErrorRate1A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2A,
                String.valueOf(engModeInfo.getTurboWordErrorRate2A()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0B,
                String.valueOf(engModeInfo.getTurboWordErrorRate0B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1B,
                String.valueOf(engModeInfo.getTurboWordErrorRate1B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2B,
                String.valueOf(engModeInfo.getTurboWordErrorRate2B()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_TYPE_ID_A_B_C,
                engModeInfo.getModTypeId());
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_HW_REV_A_B_C,
                engModeInfo.getModHwRev());
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_MODE_SW_REV_MAJOR_MINOR_INC,
                engModeInfo.getModSwRev());
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_SXI_REV_MAJOR_MINOR_INC,
                engModeInfo.getSxiRev());
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_BB_REV_MAJOR_MINOR_INC,
                engModeInfo.getBbRev());
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_H_DED_REV_MAJOR_MINOR_INC,
                engModeInfo.getHdecRev());
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_RF_REV_MAJOR_MINOR_INC,
                engModeInfo.getRfRev());
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarTunerList(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.SDAR_SIGNAL_STRENGTH:
                    detailList.get(i).setPropertyValue(String.valueOf(mSignalStrength));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_ANTENNA_CONNECTED_STATUS:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_ANTENNA_CONNECTED_STATUS));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_MUTE_STATUS:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_MUTE_STATUS));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_SUBSCRIPTION_STATUS:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_SUBSCRIPTION_STATUS));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_REASON_CODE:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_REASON_CODE));
                    break;
                default:
                    break;
            }
        }
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_SET_SDAR_TUNER_LIST);
        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.SDAR_SIGNAL_STRENGTH);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update sdar tuner values.
     * @param engModeInfo : Engmode info data
     */
    private void updateSdarTunerValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSignalStrength = engModeInfo.getSignalStrength();
        String muteStatus = engModeInfo.getMuteStatus() ? EngModeHmiConstants.STR_MUTE
                : EngModeHmiConstants.STR_UN_MUTE;
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_MUTE_STATUS,
                muteStatus);
        int intConnectionStatus;
        intConnectionStatus = engModeInfo.getAntenna();
        mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_ANTENNA_CONN_STATUS_FROM_SIRIS_XM,
                intConnectionStatus);
        String connectionStatus = getConnectionStatus(intConnectionStatus);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_ANTENNA_CONNECTED_STATUS,
                connectionStatus);
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_SUBSCRIPTION_STATUS,
                engModeInfo.getSubscriptionStatus());
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_REASON_CODE,
                String.valueOf(engModeInfo.getReasonCode()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_SUSPEND_YEAR_MONTH_DAY,
                engModeInfo.getSuspendDate());
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     * @param detailList : Engmode details list items
     */
    private void updateSdarInfoList(List<EngModeListItem> detailList) {
        TraceLog.entryLog();
        for (int i = 0; i < detailList.size(); i++) {
            switch (detailList.get(i).getPropertyId()) {
                case EngModeHmiConstants.EngModeMainList.SDAR_COP_FIRMWARE_VER_X28:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_COP_FIRMWARE_VER_X28));
                    break;
                case EngModeHmiConstants.EngModeMainList.SDAR_CAP_FIRMWARE_VER_X28:
                    detailList.get(i).setPropertyValue(mSdarValues.get(EngModeHmiConstants
                            .EngModeMainList.SDAR_CAP_FIRMWARE_VER_X28));
                    break;
                default:
                    break;
            }
        }
        mLogerInstance.info(EngModeLogIds
                .ENG_MODE_SET_SDAR_DETAIL_LIST);
        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(EngModeHmiConstants.EngModeMainList.SDAR_COP_FIRMWARE_VER_X28);
        TraceLog.exitLog();
    }

    /**
     * @brief method to update SdarInfo values.
     * @param engModeInfo : Engmode info data
     */
    private void updateSdarInfoValues(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_COP_FIRMWARE_VER_X28,
                (engModeInfo.getCopfwVersionA() + "." + engModeInfo.getCopfwVersionB()
                        + "." + engModeInfo.getCopfwVersionC()));
        mSdarValues.put(EngModeHmiConstants.EngModeMainList.SDAR_CAP_FIRMWARE_VER_X28,
                String.valueOf(engModeInfo.getCapfwVersion()));
        TraceLog.exitLog();
    }

    @Override
    public void sendIvsmResetRequest(EngModeDetailModel engModeDetailModel) {
        mEngModeDetailModel = engModeDetailModel;
        if (mSiriusxmDiagInterface != null) {
            try {
                mSiriusxmDiagInterface.resetIvsm();
                mLogerInstance.info(EngModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_IVSM_RESET);
            } catch (RemoteException remoteException) {
                mLogerInstance.warn(EngModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_IVSM_RESET_EXCEPTION,
                        remoteException.toString());
                TraceLog.exceptionLog("Siriusxm reset IVSM method exception", remoteException);
            }
        } else {
            mLogerInstance.debug(EngModeLogIds
                    .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_IVSM_RESET_INTERFACE_NULL);
        }
    }

    @Override
    public void sendBaselineResetRequest(EngModeDetailModel engModeDetailModel) {
        mEngModeDetailModel = engModeDetailModel;
        if (mSiriusxmDiagInterface != null) {
            try {
                mSiriusxmDiagInterface.baselineReset();
                mLogerInstance.info(EngModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_BASELINE_RESET);
            } catch (RemoteException remoteException) {
                mLogerInstance.warn(EngModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_BASELINE_RESET_EXCEPTION,
                        remoteException.toString());
                TraceLog.exceptionLog("Siriusxm baseline reset method exception", remoteException);
            }
        } else {
            mLogerInstance.debug(EngModeLogIds
                    .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_BASELINE_RESET_INTERFACE_NULL);
        }
    }

    @Override
    public void setUartConnectionStatus(boolean isEnabled) {
        if (mSiriusxmDiagInterface != null) {
            try {
                mSiriusxmDiagInterface.setUartConnectionEnabled(isEnabled);
                mLogerInstance.info(EngModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_SET_UART_CONNECTION);
            } catch (RemoteException remoteException) {
                mLogerInstance.warn(EngModeLogIds
                                .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_SET_UART_CONNECTION_EXCEPTION,
                        remoteException.toString());
                TraceLog.exceptionLog("Siriusxm UART Connection method exception", remoteException);
            }
        } else {
            mLogerInstance.debug(EngModeLogIds
                    .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_SET_UART_CONNECTION_INTERFACE_NULL);
        }
    }

    @Override
    public void getUartConnectionStatusFromService() {
        if (mSiriusxmDiagInterface != null) {
            try {
                mSiriusxmDiagInterface.getUartConnectionEnabled();
                mLogerInstance.info(EngModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_UART_CONNECTION_GET);
            } catch (RemoteException remoteException) {
                mLogerInstance.warn(EngModeLogIds
                                .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_GET_UART_CONNECTION_EXCEPTION,
                        remoteException.toString());
                TraceLog.exceptionLog("Siriusxm Get UART Connection method exception", remoteException);
            }
        } else {
            mLogerInstance.debug(EngModeLogIds
                    .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_GET_UART_CONNECTION_INTERFACE_NULL);
        }
    }

    /**
     * @brief Method to get get Uart Connection Status.
     * @return mIsUartEnabled : Status
     */
    public String getUartConnectionStatus() {
        return mIsUartEnabled;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        TraceLog.entryLog();
        if (mIsBound) {
            mSiriusxmServiceInterface = ISiriusxmServiceInterface.Stub.asInterface(service);
            if (mSiriusxmServiceInterface != null) {
                try {
                    mLogerInstance.info(EngModeLogIds
                            .SIRIUSXM_SERVICE_INTERFACE_MANAGER_REGISTERED_DIAG_CALLBACK);
                    mSiriusxmDiagInterface = mSiriusxmServiceInterface.getSiriusxmDiagnosticInterface();
                    if (mSiriusxmDiagInterface != null) {
                        mSiriusxmDiagInterface.registerDiagnosticsCallback(this);
                        mLogerInstance.info(EngModeLogIds
                                .SIRIUSXM_SERVICE_INTERFACE_MANAGER_REGISTER_SIRIUSXM_DIAG_CALLBACK_DONE);
                    } else {
                        mLogerInstance.info(EngModeLogIds
                                .SIRIUSXM_SERVICE_INTERFACE_MANAGER_REGISTER_SIRIUSXM_DIAG_INTERFACE_IS_NULL);
                    }
                } catch (RemoteException remoteException) {
                    mLogerInstance.warn(EngModeLogIds
                            .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_INTERFACE_NOTFOUND, remoteException.getMessage());
                }
            } else {
                String message = "Null binder received";
                mLogerInstance.info(EngModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_BINDER_RECEIVED, message);
            }
        }
        TraceLog.exitLog();
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        TraceLog.entryLog();
        mSiriusxmServiceInterface = null;
        mLogerInstance.info(EngModeLogIds
                .SIRIUSXM_SERVICE_INTERFACE_MANAGER_DISCONNECTED_SXM_SERVICE);
        TraceLog.exitLog();

    }

    @Override
    public void onNotifyEngModeParamsUpdate(EngModeInfo engModeInfo) throws RemoteException {
        mLogerInstance.info(EngModeLogIds
                .SIRIUSXM_SERVICE_ON_NOTIFIFY_ENG_MODE_PARAMS_UPDATE);
        if (engModeInfo != null) {
            List<EngModeListItem> detailList = mEngModePropertyPool
                    .getEngModeDetailList();
            String engModeInfoData = "getBerS1 = " + engModeInfo.getBerS1()
                    + " getBerS2 = " + engModeInfo.getBerS2()
                    + " getBerS2 = " + engModeInfo.getBerT()
                    + " getOberS1A = " + engModeInfo.getOberS1A()
                    + " getOberS1B = " + engModeInfo.getOberS1B()
                    + " getOberS2A = " + engModeInfo.getOberS2A()
                    + " getOberS2B = " + engModeInfo.getOberS2B()
                    + " getOberTA = " + engModeInfo.getOberTA()
                    + " getOberTB = " + engModeInfo.getOberTB()
                    + " getMuteStatus = " + engModeInfo.getMuteStatus()
                    + " isFirstEngModeDataRec = " + mIsFirstEngModeDataRec;
            mLogerInstance.info(EngModeLogIds
                    .SIRIUSXM_SERVICE_ON_NOTIFIFY_ENG_MODE_PARAMS_UPDATE_DATA, engModeInfoData);
            if (!mIsFirstEngModeDataRec) {
                updateSdarInfoValues(engModeInfo);
                updateSdarTunerValues(engModeInfo);
                updateSdarX40Values(engModeInfo);
                updateSdarX28Values(engModeInfo);
                updateSdarHbTunerValues(engModeInfo);
                updateSdarLbTunerValues(engModeInfo);
                updateHbLockStaListAValues(engModeInfo);
                updateHbLockStaListBValues(engModeInfo);
                updateHbLockStaListOValues(engModeInfo);
                updateLbLockStaListOValues(engModeInfo);
                updateLbLockStaListValues(engModeInfo);
                updateSdarCapValues(engModeInfo);
                updateBitErrorValues(engModeInfo);
                switch (detailList.get(0).getPropertyId()) {
                    case EngModeHmiConstants.EngModeMainList.SDAR_HARDWARE_VER_X40:
                        updateSdarInfoList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.SDAR_SIRIUS_XM_RADIO_ID:
                        updateSdarTunerList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X40_BAR:
                        updateSdarX40List(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_BARS:
                        updateSdarX28List(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT:
                        updateSdarHbTunerList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT:
                        updateSdarLbTunerList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK:
                        updateSdarHbLockStaListA(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK:
                        updateSdarHbLockStaListB(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A:
                        updateSdarHbLockStaListO(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE:
                        updateSdarLbLockStaListO(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK:
                        updateSdarLbLockStaList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR:
                        updateSdarCapList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.SDAR_BERS1:
                        updateBitErrorList(detailList);
                        break;
                    default:
                        break;
                }
                mIsFirstEngModeDataRec = true;
            } else {
                switch (detailList.get(0).getPropertyId()) {
                    case EngModeHmiConstants.EngModeMainList.SDAR_HARDWARE_VER_X40:
                        updateSdarInfoValues(engModeInfo);
                        updateSdarInfoList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.SDAR_SIRIUS_XM_RADIO_ID:
                        updateSdarTunerValues(engModeInfo);
                        updateSdarTunerList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X40_BAR:
                        updateSdarX40Values(engModeInfo);
                        updateSdarX40List(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_BARS:
                        updateSdarX28Values(engModeInfo);
                        updateSdarX28List(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT:
                        updateSdarHbTunerValues(engModeInfo);
                        updateSdarHbTunerList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT:
                        updateSdarLbTunerValues(engModeInfo);
                        updateSdarLbTunerList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK:
                        updateHbLockStaListAValues(engModeInfo);
                        updateSdarHbLockStaListA(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK:
                        updateHbLockStaListBValues(engModeInfo);
                        updateSdarHbLockStaListB(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A:
                        updateHbLockStaListOValues(engModeInfo);
                        updateSdarHbLockStaListO(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE:
                        updateLbLockStaListOValues(engModeInfo);
                        updateSdarLbLockStaListO(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK:
                        updateLbLockStaListValues(engModeInfo);
                        updateSdarLbLockStaList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR:
                        updateSdarCapValues(engModeInfo);
                        updateSdarCapList(detailList);
                        break;
                    case EngModeHmiConstants.EngModeMainList.SDAR_BERS1:
                        updateBitErrorValues(engModeInfo);
                        updateBitErrorList(detailList);
                        break;
                    default:
                        break;
                }
            }

        } else {
            mLogerInstance.info(EngModeLogIds
                    .SIRIUSXM_SERVICE_ON_NOTIFIFY_ENG_MODE_PARAMS_UPDATE_VALUE_NULL);
        }
    }

    @Override
    public void onNotifyBaselineResetComplete(boolean status) throws RemoteException {
        mEngModeDetailModel.notifyBaselineResetComplete(status);
    }

    @Override
    public void onNotifyResetIvsm(boolean status) throws RemoteException {
        mEngModeDetailModel.notifyResetIvsm(status);
    }

    @Override
    public void onNotifyUartConnectionEnabled(boolean status) throws RemoteException {
        if (status) {
            mIsUartEnabled = EngModeHmiConstants.TOGGLE_STATUS_ENABLE;
            updateData(EngModeServiceInterfaceConstants.EngModeKindId.UART_CONNECTION,
                    EngModeHmiConstants.TOGGLE_STATUS_ENABLE);
            mLogerInstance.info(EngModeLogIds
                            .SIRIUSXM_SERVICE_INTERFACE_MANAGER_NOTIFY_UART_CONNECTION_ENABLED_VALUE_TRUE,
                    EngModeHmiConstants.TOGGLE_STATUS_ENABLE);
        } else {
            mIsUartEnabled = EngModeHmiConstants.TOGGLE_STATUS_DISABLE;
            updateData(EngModeServiceInterfaceConstants.EngModeKindId.UART_CONNECTION,
                    EngModeHmiConstants.TOGGLE_STATUS_DISABLE);
            mLogerInstance.info(EngModeLogIds
                            .SIRIUSXM_SERVICE_INTERFACE_MANAGER_NOTIFY_UART_CONNECTION_ENABLED_VALUE_FALSE,
                    EngModeHmiConstants.TOGGLE_STATUS_DISABLE);
        }
    }

    /**
     * @brief Method to de-initialize Context
     * @param context : context of the Fragment Activity
     */
    public void unBindSiriusxmService(Context context) {
        TraceLog.entryLog();
        if (mIsBound) {
            try {
                if (mSiriusxmDiagInterface != null) {
                    mSiriusxmDiagInterface.stopEngMode();
                    mSiriusxmDiagInterface.unRegisterDiagnosticsCallback(this);
                }
                mLogerInstance.info(EngModeLogIds
                        .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_UNREGISTER_SXM_CALLBACK);
                context.unbindService(this);
                mSiriusxmServiceInterface = null;
                mIsFirstEngModeDataRec = false;
                mIsBound = false;
            } catch (RemoteException remoteException) {
                mLogerInstance.warn(EngModeLogIds
                                .SIRIUSXM_SERVICE_INTERFACE_MANAGER_SERVICE_UNBIND_SXM_SERVICE_EXCEPTION,
                        remoteException.toString());
                TraceLog.exceptionLog("unBindSiriusxmService remoteException", remoteException);
            }
            mLogerInstance.info(EngModeLogIds
                    .SIRIUSXM_SERVICE_INTERFACE_MANAGER_UNBIND_SXM_SERVICE);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get ModuleVersionInfo
     */
    public ModuleVersionInfo getModuleVersionInfo() {
        TraceLog.entryLog();
        ModuleVersionInfo moduleVersionInfo = null;
        if (mSiriusxmDiagInterface != null) {
            try {
                moduleVersionInfo = mSiriusxmDiagInterface.getModuleVersionInfo();
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getModuleVersionInfo RemoteException", e);
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_SERVICE_GET_MODULE_VER_REMOTE_EX, e.getMessage());
            }
        } else {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_SERVICE_SIRIUSXMDIAG_INTERFACE_NULL);
        }
        TraceLog.exitLog();
        return moduleVersionInfo;
    }

    /**
     * @brief Method to get antenna connection status Status
     */
    public String getAntennaConnStatus() {
        TraceLog.entryLog();
        AntennaStatusInfo antennaStatusInfo;
        String connectionStatus = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        int intConnectionStatus;
        if (mSiriusxmDiagInterface != null) {
            try {
                antennaStatusInfo = mSiriusxmDiagInterface.getAntennaStatusInfo();
                if (antennaStatusInfo != null) {
                    intConnectionStatus = antennaStatusInfo.getAntennaStatus();
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_ANTENNA_CONN_STATUS_FROM_SIRIS_XM,
                            intConnectionStatus);
                    connectionStatus = getConnectionStatus(intConnectionStatus);
                } else {
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_ANTENNA_STATUS_INFO_INSTANCE_NULL);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("getAntennaStatusInfo RemoteException", e);
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_SERVICE_GET_ANTENNA_STATUS_INFO_REMOTE_EX, e.getMessage());
            }
        } else {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_SERVICE_SIRIUSXMDIAG_INTERFACE_NULL);
        }
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Method to call startEngMode method
     */
    public void startEngMode() {
        if (mSiriusxmDiagInterface != null && !mIsEngModeStared)  {
            try {
                mSiriusxmDiagInterface.startEngMode();
                mLogerInstance.info(EngModeLogIds.ENG_MODE_SERVICE_START_ENG_MODE);
                mIsEngModeStared = true;
            } catch (RemoteException e) {
                TraceLog.exceptionLog("startEngMode RemoteException", e);
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_SERVICE_START_ENG_MODE_REMOTE_EX, e.getMessage());
            }
        } else {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_SERVICE_SIRIUSXMDIAG_INTERFACE_NULL);
        }
    }


    /**
     * @brief Method to EngMode to get onNotifyEngModeParamsUpdate callback
     */
    public void stopEngMode() {
        if (mSiriusxmDiagInterface != null && mIsEngModeStared) {
            try {
                mSiriusxmDiagInterface.stopEngMode();
                mIsEngModeStared = false;
            } catch (RemoteException e) {
                TraceLog.exceptionLog("stopEngMode RemoteException", e);
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_SERVICE_STOP_ENG_MODE_REMOTE_EX, e.getMessage());
            }
        } else {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_SERVICE_SIRIUSXMDIAG_INTERFACE_NULL);
        }
    }



    /**
     * @brief Method to get antenna connection status
     * @param connectionStatus : antenna connection status.
     * @return String : antenna connection status.
     */
    private String getConnectionStatus(int connectionStatus) {
        String status;
        switch (connectionStatus) {
            case EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_NORMAL:
                status = EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_NORMAL;
                break;
            case EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_OPEN:
                status = EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_OPEN;
                break;
            case EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_SHORT_GROUND:
                status = EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_SHORT_GROUND;
                break;
            case EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_SHORT_BATTERY:
                status = EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_SHORT_BATTERY;
                break;
            default:
                status = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
                break;
        }
        return status;
    }

    /**
     * @brief Method to get SignalStrength
     * @return String : SignalStrength.
     */
    public String getSignalStrength() {
        String returnValue;
        if (mSignalStrength == EngModeHmiConstants.INT_INVALID_VALUE) {
            returnValue = "";
        } else {
            returnValue = String.valueOf(mSignalStrength);
        }
        return  returnValue;
    }

    /**
     * @brief Method to get RadioID
     * @return String : RadioID.
     */
    public String getRadioId() {
        String retValue = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        try {
            retValue = mSiriusxmDiagInterface.getRadioId();
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_GET_EMMA_RADIO_ID_VALUE, retValue);
        } catch (RemoteException exception) {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_GET_RADIO_ID_REMOTE_EXCEPTION, exception.getMessage());
        }
        return retValue;
    }

    /**
     * @brief Method to get EmmaVersion
     * @return String : EmmaVersion.
     */
    public String getEmmaVersion() {
        String retValue = EngModeHmiConstants.ENGMODE_DEFAULT_VALUE;
        try {
            retValue =  mSiriusxmDiagInterface.getEmmaVersion();
        } catch (RemoteException exception) {
            mLogerInstance.info(EngModeLogIds
                    .ENG_MODE_GET_EMMA_VERSION_REMOTE_EXCEPTION, exception.getMessage());
        }
        mLogerInstance.info(EngModeLogIds.ENG_MODE_GET_EMMA_VERSION_VALUE, retValue);
        return retValue;
    }

}
