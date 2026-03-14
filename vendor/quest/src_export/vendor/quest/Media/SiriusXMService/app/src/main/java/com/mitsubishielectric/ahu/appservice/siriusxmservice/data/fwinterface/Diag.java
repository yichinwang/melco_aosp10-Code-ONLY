/*
 * @file      Diag.java
 * @brief     This class is used to categorize the apis used for getting diagnostic service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.DEFAULT_CHANNEL;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.HistoricDataTimer;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.RadioDiagnosticsInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmSharedPreference;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.AntennaStatusInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.BandQualityTunerStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CapabilityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelData;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.EngModeInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.HighBandQualityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LockStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LowBandQualityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.OverlayLockStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.OverlayLockStatusLB;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SignalQualityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SubscriptionInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.ConnectInfo;
import com.siriusxm.emma.generated.Diagnostics;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IDiagnosticsService;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.Int;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.PlayableItemInfo;
import com.siriusxm.emma.generated.SATSubscriptionStatus;
import com.siriusxm.emma.generated.SatDiagnostics;
import com.siriusxm.emma.generated.SatIpIndicatorType;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SupportConfig;
import com.siriusxm.emma.generated.UInt;
import com.siriusxm.emma.generated.UserData;
import com.siriusxm.emma.generated.VectorInt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @brief This class is used to categorize the apis used for getting diagnostic service.
 */
public class Diag {

    /**
     * Constant for keeping the 3 seconds delay to get 50byte pellet string.
     */
    private static final int PELLET_SLEEP_TIME = 3000;

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Parameterized constructor for the class.
     * @param serviceManager : The instance of service manager.
     */
    public Diag(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method will get the antenna status.
     * @return AntennaStatusInfo   : The instance of the api call.
     */
    public AntennaStatusInfo getAntennaStatusInfo() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_ANTENNA_STATUS_ENTRY);
        AntennaStatusInfo antennaStatusInfo = new AntennaStatusInfo();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService(mServiceManager);
        SatDiagnostics satDiagnostics = new SatDiagnostics();
        if (diagnosticsService != null && diagnosticsService.getSatDiagnostics(satDiagnostics)
                                            .isSuccessful()) {
            int antennaStatus = satDiagnostics.getSignalDetails().getAntenna().get();
            int signalStatus = satDiagnostics.getSignalDetails().getBars().get();
            int terrestrialSignal = satDiagnostics.getSignalDetails().getAim2().get();
            int satelliteSignal = satDiagnostics.getSignalDetails().getAim1().get();
            int audioDecoderBitrate = satDiagnostics.getSignalDetails().getBitrate().get();

            antennaStatusInfo.setAntennaStatus(antennaStatus);
            antennaStatusInfo.setSignalStatus(signalStatus);
            antennaStatusInfo.setTerrestrialSignal(terrestrialSignal);
            antennaStatusInfo.setAudioDecoderBitrate(audioDecoderBitrate);
            antennaStatusInfo.setSatelliteSignal(satelliteSignal);

            String antennaStatusResult = antennaStatus + ", " + signalStatus + ", "
                    + terrestrialSignal + ", " + satelliteSignal + ", " + audioDecoderBitrate;
            mLogUtility.info(SiriusServiceLogIds.DIAG_ANTENNASTATUS_INFO, antennaStatusResult);

            /* AntennaStatus:  Reports the Antenna status
               0x00  = Antenna OK
               0x01  = Antenna  disconnected
               0x02  = Antenna  shorted */
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        String statusInfo = (status == SiriusxmConstants.ApiResult.RESULT_FAIL ? SiriusxmConstants.API_RESULT_FAIL
                : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getAntennaStatusInfo: Status : " + statusInfo);
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_ANTENNA_STATUS, statusInfo);

        TraceLog.exitLog();
        return antennaStatusInfo;
    }

    /**
     * @brief  This method will get the signal quality parameters.
     * @return SignalQualityInfo   : The instance of the api call.
     */
    public SignalQualityInfo getSignalQualityParams() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_QUALITY_PARAMS_ENTRY);
        SignalQualityInfo signalQualityInfo = new SignalQualityInfo();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService(mServiceManager);
        SatDiagnostics satDiagnostics = new SatDiagnostics();
        if (diagnosticsService != null
                && diagnosticsService.getSatDiagnostics(satDiagnostics).isSuccessful()) {

            int signalStrength = satDiagnostics.getSignalDetails().getQuality().getSignalStrengths().get();
            int tunerStatus = satDiagnostics.getSignalDetails().getQuality().getTunerStatus().get();
            int ensALockStatus = satDiagnostics.getSignalDetails().getQuality().getEnsaLockStatus().get();
            int ensBLockStatus = satDiagnostics.getSignalDetails().getQuality().getEnsbLockStatus().get();
            double berS1 = satDiagnostics.getSignalDetails().getQuality().getBerS1().get();
            double berS2 = satDiagnostics.getSignalDetails().getQuality().getBerS2().get();
            double berT = satDiagnostics.getSignalDetails().getQuality().getBerT().get();
            double cn1A = satDiagnostics.getSignalDetails().getQuality().getCn1a().get();
            double cn1B = satDiagnostics.getSignalDetails().getQuality().getCn1b().get();
            double cn2A = satDiagnostics.getSignalDetails().getQuality().getCn2a().get();
            double cn2B = satDiagnostics.getSignalDetails().getQuality().getCn2b().get();
            double rsw = satDiagnostics.getSignalDetails().getQuality().getRsw().get();
            double rss = satDiagnostics.getSignalDetails().getQuality().getRss().get();
            double rst = satDiagnostics.getSignalDetails().getQuality().getRst().get();
            int tf = satDiagnostics.getSignalDetails().getQuality().getTf().get();
            int rssi = satDiagnostics.getSignalDetails().getQuality().getRssi().get();

            signalQualityInfo.setSignalStrength(signalStrength);
            signalQualityInfo.setTunerStatus(tunerStatus);
            signalQualityInfo.setEnsaLockStatus(ensALockStatus);
            signalQualityInfo.setEnsbLockStatus(ensBLockStatus);
            signalQualityInfo.setBerS1(berS1);
            signalQualityInfo.setBerS2(berS2);
            signalQualityInfo.setBerT(berT);
            signalQualityInfo.setCn1A(cn1A);
            signalQualityInfo.setCn1B(cn1B);
            signalQualityInfo.setCn2A(cn2A);
            signalQualityInfo.setCn2B(cn2B);
            signalQualityInfo.setRsw(rsw);
            signalQualityInfo.setRss(rss);
            signalQualityInfo.setRst(rst);
            signalQualityInfo.setTf(tf);
            signalQualityInfo.setRssi(rssi);

            String signalQualityResult = signalStrength + ", " + tunerStatus + ", " + tf;
            mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_QUALITY_INFO, signalQualityResult);
            String ensLock = ensALockStatus + ", " + ensBLockStatus;
            mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_ENSLOCK, ensLock);
            String berResult = berS1 + ", " + berS2 + ", " + berT;
            mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_BER_INFO, berResult);
            String cnResult = cn1A + ", " + cn1B + ", " + cn2A + ", " + cn2B;
            mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_CN_INFO, cnResult);
            String rsResult = rsw + ", " + rss + ", " + rst + ", " + rssi;
            mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_RS_INFO, rsResult);

            /* SignalStatus: Reports the Signal status
               0x00  = 0 bars, (Very Weak or No signal)
               0x01  = 1 bar, (Weak signal)
               0x02  = 2 bars, (Marginal signal)
               0x03  = 3 bars. (Good signal) */
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        String statusInfo = (status == SiriusxmConstants.ApiResult.RESULT_FAIL ? SiriusxmConstants.API_RESULT_FAIL
                : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSignalQualityParams: Status : " + statusInfo);
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_SIGNAL_QUALITY_PARAMS, statusInfo);
        TraceLog.exitLog();
        return signalQualityInfo;
    }

    /**
     * @brief  This method will get the overlay signal quality parameters.
     * @return SignalOverlayQualityInfo   : The instance of the api call.
     */
    public SignalQualityInfo getOverlaySignalQualityParams() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_OVERLAY_QUALITY_PARAMS_ENTRY);
        SignalQualityInfo signalOverlayQualityInfo = new SignalQualityInfo();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService(mServiceManager);
        SatDiagnostics satDiagnostics = new SatDiagnostics();
        if (diagnosticsService != null
                && diagnosticsService.getSatDiagnostics(satDiagnostics).isSuccessful()) {

            int receiverState = satDiagnostics.getSignalDetails().getOverlayQuality().getReceiverState().get();
            double oberS1A = satDiagnostics.getSignalDetails().getOverlayQuality().getOberS1A().get();
            double oberS2A = satDiagnostics.getSignalDetails().getOverlayQuality().getOberS2A().get();
            double oberS1B = satDiagnostics.getSignalDetails().getOverlayQuality().getOberS1B().get();
            double oberS2B = satDiagnostics.getSignalDetails().getOverlayQuality().getOberS2B().get();
            double oberTa = satDiagnostics.getSignalDetails().getOverlayQuality().getOberTA().get();
            double oberTb = satDiagnostics.getSignalDetails().getOverlayQuality().getOberTB().get();
            double turboWordErrorRate0A = satDiagnostics.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate0A().get();
            double turboWordErrorRate1A = satDiagnostics.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate1A().get();
            double turboWordErrorRate2A = satDiagnostics.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate2A().get();
            double turboWordErrorRate0B = satDiagnostics.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate0B().get();
            double turboWordErrorRate1B = satDiagnostics.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate1B().get();
            double turboWordErrorRate2B = satDiagnostics.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate2B().get();

            signalOverlayQualityInfo.setReceiverState(receiverState);
            signalOverlayQualityInfo.setOberS1A(oberS1A);
            signalOverlayQualityInfo.setOberS2A(oberS2A);
            signalOverlayQualityInfo.setOberS1B(oberS1B);
            signalOverlayQualityInfo.setOberS2B(oberS2B);
            signalOverlayQualityInfo.setOberTA(oberTa);
            signalOverlayQualityInfo.setOberTB(oberTb);
            signalOverlayQualityInfo.setTurboWordErrorRate0A(turboWordErrorRate0A);
            signalOverlayQualityInfo.setTurboWordErrorRate1A(turboWordErrorRate1A);
            signalOverlayQualityInfo.setTurboWordErrorRate2A(turboWordErrorRate2A);
            signalOverlayQualityInfo.setTurboWordErrorRate0B(turboWordErrorRate0B);
            signalOverlayQualityInfo.setTurboWordErrorRate1B(turboWordErrorRate1B);
            signalOverlayQualityInfo.setTurboWordErrorRate2B(turboWordErrorRate2B);

            mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_RECEIVERSTATE, receiverState);
            String oberInfo = oberS1A + ", " + oberS2A + ", " + oberS1B + ", " + oberS2B + ", "
                    + oberTa + ", " + oberTb;
            mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_OBER_INFO, oberInfo);
            String turboInfo = turboWordErrorRate0A + ", " + turboWordErrorRate1A + ", "
                    + turboWordErrorRate2A + ", " + turboWordErrorRate0B + ", "
                    + turboWordErrorRate1B + ", " + turboWordErrorRate2B;
            mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_TURBO_INFO, turboInfo);

            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        String statusInfo = (status == SiriusxmConstants.ApiResult.RESULT_FAIL ? SiriusxmConstants.API_RESULT_FAIL
                : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getOverlaySignalQualityParams: Status : " + statusInfo);
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_OVERLAY_SIGNAL_QUALITY_PARAMS, statusInfo);
        TraceLog.exitLog();
        return signalOverlayQualityInfo;
    }

    /**
     * @brief  This method will get the module version informations.
     * @return ModuleVersionInfo   : The instance of ModuleVersionInfo class.
     */
    public ModuleVersionInfo getModuleVersionInfo() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_MODULE_VERSION_INFO_ENTRY);
        ModuleVersionInfo moduleVersionInfo = new ModuleVersionInfo();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService(mServiceManager);
        SatDiagnostics satDiagnostics = new SatDiagnostics();
        if (diagnosticsService != null
                && diagnosticsService.getSatDiagnostics(satDiagnostics).isSuccessful()) {
            SatDiagnostics.Radio radioDiagnostics = satDiagnostics.getRadioDetails();
            if (radioDiagnostics != null) {
                RadioDiagnosticsInfo diagnosticsInfo = setRadioDetails(radioDiagnostics);

                moduleVersionInfo.setModeTypeId(diagnosticsInfo.getModeTypeId());
                moduleVersionInfo.setModHwRev(diagnosticsInfo.getModHwRev());
                moduleVersionInfo.setModSwRev(diagnosticsInfo.getModSwRev());
                moduleVersionInfo.setSxiRev(diagnosticsInfo.getSxiRev());
                moduleVersionInfo.setBbRev(diagnosticsInfo.getBbRev());
                moduleVersionInfo.setHdecRev(diagnosticsInfo.getHdecRev());
                moduleVersionInfo.setRfRev(diagnosticsInfo.getRfRev());
                moduleVersionInfo.setCapability(diagnosticsInfo.getCapabilityInfo());

                status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            }
        }
        String statusInfo = (status == SiriusxmConstants.ApiResult.RESULT_FAIL ? SiriusxmConstants.API_RESULT_FAIL
                : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getModuleVersionInfo: Status : " + statusInfo);
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_MODULE_VERSION, statusInfo);
        TraceLog.exitLog();
        return moduleVersionInfo;
    }

    /**
     * @brief  This method will get the subscription informations.
     * @return SubscriptionInfo   : The instance of SubscriptionInfo class.
     */
    public SubscriptionInfo getSubscriptionInfo() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_SUBSCRIPTION_INFO_ENTRY);
        SubscriptionInfo subscriptionInfo = new SubscriptionInfo();
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService(mServiceManager);
        SatDiagnostics satDiagnostics = new SatDiagnostics();
        if (diagnosticsService != null
                && diagnosticsService.getSatDiagnostics(satDiagnostics).isSuccessful()) {
            SATSubscriptionStatus satSubscriptionStatus;
            if (new Diagnostics().getSatDiagnostics(satDiagnostics) == Status.OK) {
                satSubscriptionStatus = satDiagnostics.getSubscriptionStatus().get();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSubscriptionStatus : " + status);
                if (satSubscriptionStatus != null) {
                    String subscriptionStatus = satSubscriptionStatus.toString();
                    subscriptionInfo.setSubscriptionStatus(subscriptionStatus);
                }
                mLogUtility.info(SiriusServiceLogIds.DIAG_ACCOUNT_SUBSCRIPTION_STATUS,
                        (satSubscriptionStatus != null ? satSubscriptionStatus.toString() : "null"));
            }
            int reasonCode = satDiagnostics.getReasonCode();
            String suspendDate = satDiagnostics.getSuspendDate();
            ConnectInfo connectInfo = new ConnectInfo();
            String phone = connectInfo.phone();
            String satelliteSubscriptionId = satDiagnostics.getRadioID();

            subscriptionInfo.setReasonCode(reasonCode);
            subscriptionInfo.setSuspendDate(suspendDate);
            subscriptionInfo.setPhone(phone);
            subscriptionInfo.setSatelliteSubscriptionId(satelliteSubscriptionId);

            String subsInfo = reasonCode + ", " + phone + ", " + satelliteSubscriptionId;
            mLogUtility.info(SiriusServiceLogIds.DIAG_SUBSCRIPTION_INFO, subsInfo);

            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }

        SupportConfig supportConfig = new SupportConfig();
        String reasonText = supportConfig.contactPhoneNumber();
        subscriptionInfo.setReasonText(reasonText);
        mLogUtility.info(SiriusServiceLogIds.DIAG_SUBSCRIPTION_REASON_INFO, reasonText);

        String statusInfo = (status == SiriusxmConstants.ApiResult.RESULT_FAIL ? SiriusxmConstants.API_RESULT_FAIL
                : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getSubscriptionInfo: Status : " + statusInfo);
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_SUBSCRIPTION_INFO, statusInfo);
        TraceLog.exitLog();
        return subscriptionInfo;
    }

    /**
     * @brief This method is to get pellet information.
     */
    public void getPelletInfo() {
        TraceLog.entryLog();
        final ISatSystemService satSystemService = ServiceUtil.getSatSystemService(mServiceManager);
        VectorInt pellet = new VectorInt();
        if (satSystemService != null && satSystemService.getPackageIndication(pellet).isSuccessful()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Pellet size- " + pellet.size());
            mLogUtility.info(SiriusServiceLogIds.DIAG_GET_PELLET_SIZE, "Pellet size- " + pellet.size());
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getPellet failed");
            mLogUtility.info(SiriusServiceLogIds.DIAG_GET_PELLET_FAILED, "getPellet failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to tune to next channel with direction.
     * @param  direction : This value determines whether to tune to prev/next
     * @return int       : Api call status success or fail.
     */
    public int tuneToNextChannel(@SiriusxmConstants.HardKeyDirection int direction) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_TUNE_TO_NEXT_CHANNEL_ENTRY);
        mLogUtility.info(SiriusServiceLogIds.DIAG_TUNE_TO_NEXT_CHANNEL_DIRECTION, direction);
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        long currentChannelNumber = getChannelNumber(audioPlayerService);
        mLogUtility.info(SiriusServiceLogIds.DIAG_TUNE_TO_NEXT_CHANNEL_NUMBER, (int) currentChannelNumber);
        LiveChannel nowPlayingLiveChannel = new LiveChannel();
        new UserData().getChannelByChannelNumber(nowPlayingLiveChannel, new UInt(currentChannelNumber));
        if (!nowPlayingLiveChannel.isNull()) {
            LiveChannel liveChannel = new LiveChannel();
            if (direction == SiriusxmConstants.HardKeyDirection.NEXT) {
                nowPlayingLiveChannel.getNextChannelByNumber(liveChannel);
            } else if (direction == SiriusxmConstants.HardKeyDirection.PREVIOUS) {
                nowPlayingLiveChannel.getPreviousChannelByNumber(liveChannel);
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Direction not expected");
            }
            if (!liveChannel.isNull()
                    && audioPlayerService.tune(liveChannel).isSuccessful()) {
                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
                status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            } else {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Channel null or tune failed");
                mLogUtility.info(SiriusServiceLogIds.DIAG_TUNE_TO_NEXT_CHANNEL_TUNEFAIL);
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "NowPlayingChannel is null");
            mLogUtility.info(SiriusServiceLogIds.DIAG_TUNE_TO_NEXT_CHANNEL_NULL);
        }
        mLogUtility.info(SiriusServiceLogIds.DIAG_TUNE_TO_NEXT_CHANNEL_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get current playing channel number.
     * @return Long : Current playing channel number.
     */
    public long getSdarChannelNumber() {
        TraceLog.entryLog();
        long channelNumber = 0;
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        channelNumber = getChannelNumber(audioPlayerService);
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_CURRENT_PLAYING_CHANNEL_NUMBER, (int) channelNumber);
        TraceLog.exitLog();
        return channelNumber;
    }

    /**
     * @brief Method to start select routine for MPFA (Trial).
     * @param packageIndex Int : Package Index.
     */
    public void selectRoutine(int packageIndex) {
        TraceLog.entryLog();
        boolean status = startSelectRoutine(packageIndex);
        try {
            Thread.sleep(PELLET_SLEEP_TIME);  // 3 seconds sleep.
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Ignored InterruptedException: "
                    + ex.getMessage());
            mLogUtility.info(SiriusServiceLogIds.DIAG_DISPLAY_PELLET_ERROR, "selectRoutine() " + ex.getMessage());
        }
        mLogUtility.info(SiriusServiceLogIds.DIAG_MPFA_SELECT_NO_RESPONSE,
                "status of selectRoutine Without Response"
                        + (status ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start select routine for MPFA (Trial).
     * @param packageIndex Int : Package Index.
     */
    private boolean startSelectRoutine(int packageIndex) {
        TraceLog.entryLog();
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService(mServiceManager);
        Int packageIndexScalar = new Int(packageIndex);
        StatusCode result = satSystemService == null ? new StatusCode(StatusCode.SXM_E_ERROR)
                : satSystemService.selectPackage(packageIndexScalar);
        TraceLog.exitLog();
        return result.isSuccessful();
    }

    /**
     * @brief Method to get the select routine with result.
     * @param packageIndex Int : Package Index.
     */
    public void getSelectRoutineWithResult(int packageIndex) {
        TraceLog.entryLog();
        int indicationCode;
        boolean status = startSelectRoutine(packageIndex);
        mLogUtility.info(SiriusServiceLogIds.DIAG_MPFA_SELECT_WITH_RESPONSE,
                "status of selectRoutine Without Response"
                        + (status ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL));
        if (status) {
            indicationCode = getIndicationCode();
        } else {
            mLogUtility.info(SiriusServiceLogIds.DIAG_SELECT_PACKAGE_FAIL);
            indicationCode = SxmConstants.VALUE_THREE;
        }
        mLogUtility.info(SiriusServiceLogIds.DIAG_MPFA_SELECT_ROUTINE_RESULT, indicationCode);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Select routine result : " + indicationCode);
        SiriusxmServiceManager.getInstance().getDiagnosticNotifications().onNotifyIndicationCode(indicationCode);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start validate package for MPFA (Trial).
     */
    public void validatePackage() {
        TraceLog.entryLog();
        boolean status = startValidatePackage();
        try {
            Thread.sleep(PELLET_SLEEP_TIME);  // 3 seconds sleep.
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Ignored InterruptedException: "
                    + ex.getMessage());
            mLogUtility.info(SiriusServiceLogIds.DIAG_DISPLAY_PELLET_ERROR, "validatePackage() " + ex.getMessage());
        }
        mLogUtility.info(SiriusServiceLogIds.DIAG_MPFA_VALIDATE_NO_RESPONSE,
                "status of validatePackage()"
                        + (status ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start validate package for MPFA (Trial).
     */
    private boolean startValidatePackage() {
        TraceLog.entryLog();
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService(mServiceManager);
        StatusCode result = satSystemService == null ? new StatusCode(StatusCode.SXM_E_ERROR)
                : satSystemService.validatePackage();
        TraceLog.exitLog();
        return result.isSuccessful();
    }

    /**
     * @brief Method to get the validate package result.
     */
    public void getValidatePackageWithResult() {
        TraceLog.entryLog();
        int indicationCode;
        boolean status = startValidatePackage();
        mLogUtility.info(SiriusServiceLogIds.DIAG_MPFA_VALIDATE_WITH_RESPONSE,
                "getValidatePackageWithResult()"
                        + (status ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL));
        if (status) {
            indicationCode = getIndicationCode();
        } else {
            mLogUtility.info(SiriusServiceLogIds.DIAG_VALIDATE_PACKAGE_FAIL, "getValidatePackageWithResult");
            indicationCode = SxmConstants.VALUE_THREE;
        }
        mLogUtility.info(SiriusServiceLogIds.DIAG_MPFA_VALIDATE_ROUTINE_RESULT, indicationCode);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Validate package result : " + indicationCode);
        SiriusxmServiceManager.getInstance().getDiagnosticNotifications().onNotifyIndicationCode(indicationCode);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get package indication validate/query/select.
     */
    public void getPackageIndicationValidate() {
        TraceLog.entryLog();
        int[] pelletList;
        boolean status = startValidatePackage();
        mLogUtility.info(SiriusServiceLogIds.DIAG_MPFA_PACKAGE_INDICATION_VALIDATE_STATUS,
                (status ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL));
        if (status) {
            ISatSystemService satSystemService = ServiceUtil.getSatSystemService(mServiceManager);
            pelletList = displayPellet(satSystemService);
        } else {
            mLogUtility.info(SiriusServiceLogIds.DIAG_VALIDATE_PACKAGE_FAIL, "getPackageIndicationValidate");
            pelletList = new int[SxmConstants.PELLET_LIST_SIZE];
            for (int i = SxmConstants.DEFAULT_VALUE; i < SxmConstants.PELLET_LIST_SIZE; i++) {
                // Set pellet[3] as 3 -> RESPONSE_CODE_DONT_SHIP_VEHICLE
                if (i == SxmConstants.VALUE_THREE) {
                    pelletList[i] = SxmConstants.VALUE_THREE;
                } else {
                    pelletList[i] = SxmConstants.DEFAULT_VALUE;
                }
            }
        }
        mLogUtility.info(SiriusServiceLogIds.DIAG_PELLET_STRING, Arrays.toString(pelletList));
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "50byte pellet : " + Arrays.toString(pelletList));
        SiriusxmServiceManager.getInstance().getDiagnosticNotifications().onNotifyPellet(pelletList);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will tune to channel with the given index.
     * @param  channelNumber  : Index channel number.
     * @return int            : The status of the api call.
     */
    public int tuneToChannel(long channelNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "tuneToChannel() called with: number = ["
                + channelNumber + "]");
        mLogUtility.info(SiriusServiceLogIds.DIAG_TUNE_TO_CHANNEL_STATUS, (int) channelNumber);
        final IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        int status = SiriusxmConstants.ApiResult.RESULT_INVALID;
        LiveChannel tuneChannel = new LiveChannel();
        new UserData().getChannelByChannelNumber(tuneChannel, new UInt(channelNumber));
        if (!tuneChannel.isNull() && audioPlayerService.tune(tuneChannel).isSuccessful()) {
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().unMuteAudio();
            SiriusxmCommonInfo.getInstance().clearLoadingStateInfo();
            saveTunedChannelData(channelNumber);
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        String statusInfo = (status == SiriusxmConstants.ApiResult.RESULT_INVALID ? SiriusxmConstants.API_RESULT_FAIL
                : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "tune Status : " + statusInfo);
        mLogUtility.info(SiriusServiceLogIds.DIAG_TUNE_TO_CHANNEL_API_STATUS, statusInfo);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to start counter for historical data of SiriusXm.
     *        The counter variable should increment in every 15 min. On Source switch,
     *        the timer should stop and restart when switch back to SXM.
     */
    public void startSiriusXmHistoricalData() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_START_HISTORIC_DATA_ENTRY);
        // Start timer.
        HistoricDataTimer.getInstance().start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get historical data of SiriusXm.
     */
    public int getSiriusXmHistoricalData() {
        TraceLog.entryLog();
        final int counter = SiriusxmSharedPreference.getInstance().getSiriusXmSharedPrefInt(
                SxmConstants.SXM_HISTORIC_COUNTER_KEY);
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_HISTORIC_DATA, counter);
        TraceLog.exitLog();
        return counter;
    }

    /**
     * @brief Method to reset the counter on calling resetIvsm().
     */
    public void resetTimer() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_RESET_HISTORIC_TIMER_ENTRY);
        removeCallbacks();
        SiriusxmSharedPreference.getInstance().setSiriusXmSharedPrefInt(
                SxmConstants.SXM_HISTORIC_COUNTER_KEY, SxmConstants.DEFAULT_VALUE);
        SiriusxmSharedPreference.getInstance().setSiriusXmSharedPrefLong(
                SxmConstants.STOP_TIMER_KEY, SxmConstants.DEFAULT_TIMER_VALUE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop the 15 min timer.
     */
    public void stopHistoricalDataTimer() {
        TraceLog.entryLog();
        removeCallbacks();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get engineering mode information.
     */
    public void getEngModeInformation() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_INFO_ENTRY);
        EngModeInfo engModeInfo = new EngModeInfo();

        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService(mServiceManager);
        SatDiagnostics satDiag = new SatDiagnostics();
        if (diagnosticsService != null
                && diagnosticsService.getSatDiagnostics(satDiag).isSuccessful()) {

            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
            int signalStrength = satDiag.getSignalDetails().getQuality().getSignalStrengths().get();
            int tunerStatus = satDiag.getSignalDetails().getQuality().getTunerStatus().get();
            int ensALockStatus = satDiag.getSignalDetails().getQuality().getEnsaLockStatus().get();
            int ensBLockStatus = satDiag.getSignalDetails().getQuality().getEnsbLockStatus().get();
            double berS1 = satDiag.getSignalDetails().getQuality().getBerS1().get();
            double berS2 = satDiag.getSignalDetails().getQuality().getBerS2().get();
            double berT = satDiag.getSignalDetails().getQuality().getBerT().get();
            double cn1A = satDiag.getSignalDetails().getQuality().getCn1a().get();
            double cn1B = satDiag.getSignalDetails().getQuality().getCn1b().get();
            double cn2A = satDiag.getSignalDetails().getQuality().getCn2a().get();
            double cn2B = satDiag.getSignalDetails().getQuality().getCn2b().get();
            double rsw = satDiag.getSignalDetails().getQuality().getRsw().get();
            double rss = satDiag.getSignalDetails().getQuality().getRss().get();
            double rst = satDiag.getSignalDetails().getQuality().getRst().get();
            int tf = satDiag.getSignalDetails().getQuality().getTf().get();
            int rssi = satDiag.getSignalDetails().getQuality().getRssi().get();
            int receiverState = satDiag.getSignalDetails().getOverlayQuality().getReceiverState().get();
            double oberS1A = satDiag.getSignalDetails().getOverlayQuality().getOberS1A().get();
            double oberS2A = satDiag.getSignalDetails().getOverlayQuality().getOberS2A().get();
            double oberS1B = satDiag.getSignalDetails().getOverlayQuality().getOberS1B().get();
            double oberS2B = satDiag.getSignalDetails().getOverlayQuality().getOberS2B().get();
            double oberTa = satDiag.getSignalDetails().getOverlayQuality().getOberTA().get();
            double oberTb = satDiag.getSignalDetails().getOverlayQuality().getOberTB().get();
            double turboWordErrorRate0A = satDiag.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate0A().get();
            double turboWordErrorRate0B = satDiag.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate0B().get();
            double turboWordErrorRate1A = satDiag.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate1A().get();
            double turboWordErrorRate2A = satDiag.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate2A().get();
            double turboWordErrorRate1B = satDiag.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate1B().get();
            double turboWordErrorRate2B = satDiag.getSignalDetails().getOverlayQuality()
                    .getTurboWordErrorRate2B().get();
            int bars = satDiag.getSignalDetails().getBars().get();
            int antenna = satDiag.getSignalDetails().getAntenna().get();
            int aim1 = satDiag.getSignalDetails().getAim1().get();
            int aim2 = satDiag.getSignalDetails().getAim2().get();
            boolean audioPresence = satDiag.getSignalDetails().getAudioPresence().get();
            SATSubscriptionStatus subStatus = getSubscriptionStatusFromEmma();
            String subscriptionStatus = (subStatus != null ? subStatus.toString() : "");
            int reasonCode = satDiag.getReasonCode();
            String suspendDate = satDiag.getSuspendDate();

            String ivsmId = satDiag.getRadioDetails().getIvsmId().get();
            int moduleId = satDiag.getRadioDetails().getModuleId().get();
            int tunerId = satDiag.getRadioDetails().getTunerId().get();
            int moduleVersion = satDiag.getRadioDetails().getModuleVersion().get();
            int tunerVersion = satDiag.getRadioDetails().getTunerVersion().get();
            int copfwVersionA = satDiag.getRadioDetails().getCopfwVersionA().get();
            int copfwVersionB = satDiag.getRadioDetails().getCopfwVersionB().get();
            int copfwVersionC = satDiag.getRadioDetails().getCopfwVersionC().get();
            int capfwVersion = satDiag.getRadioDetails().getCapfwVersion().get();
            int sxi8VersionA = satDiag.getRadioDetails().getSxi8VersionA().get();
            int sxi8VersionB = satDiag.getRadioDetails().getSxi8VersionB().get();
            int capabilities = satDiag.getRadioDetails().getCapabilities().get();
            String productionData = satDiag.getRadioDetails().getProductionData().get();
            int tunerFwVersionA = satDiag.getRadioDetails().getTunerFWVersionA().get();
            int tunerFwVersionB = satDiag.getRadioDetails().getTunerFWVersionB().get();
            int tunerFwVersionC = satDiag.getRadioDetails().getTunerFWVersionC().get();

            engModeInfo.setSignalStrength(signalStrength);
            engModeInfo.setTunerStatus(tunerStatus);
            engModeInfo.setEnsaLockStatus(ensALockStatus);
            engModeInfo.setEnsbLockStatus(ensBLockStatus);
            engModeInfo.setBerS1(berS1);
            engModeInfo.setBerS2(berS2);
            engModeInfo.setBerT(berT);
            engModeInfo.setCn1a(cn1A);
            engModeInfo.setCn1b(cn1B);
            engModeInfo.setCn2a(cn2A);
            engModeInfo.setCn2b(cn2B);
            engModeInfo.setRsw(rsw);
            engModeInfo.setRss(rss);
            engModeInfo.setRst(rst);
            engModeInfo.setTf(tf);
            engModeInfo.setRssi(rssi);
            engModeInfo.setReceiverState(receiverState);
            engModeInfo.setOberS1A(oberS1A);
            engModeInfo.setOberS1B(oberS1B);
            engModeInfo.setOberS2A(oberS2A);
            engModeInfo.setOberS2B(oberS2B);
            engModeInfo.setOberTA(oberTa);
            engModeInfo.setOberTB(oberTb);
            engModeInfo.setTurboWordErrorRate0A(turboWordErrorRate0A);
            engModeInfo.setTurboWordErrorRate0B(turboWordErrorRate0B);
            engModeInfo.setTurboWordErrorRate1A(turboWordErrorRate1A);
            engModeInfo.setTurboWordErrorRate1B(turboWordErrorRate1B);
            engModeInfo.setTurboWordErrorRate2A(turboWordErrorRate2A);
            engModeInfo.setTurboWordErrorRate2B(turboWordErrorRate2B);
            engModeInfo.setBars(bars);
            engModeInfo.setAntenna(antenna);
            engModeInfo.setAim1(aim1);
            engModeInfo.setAim2(aim2);
            engModeInfo.setAudioPresence(audioPresence);
            engModeInfo.setSubscriptionStatus(subscriptionStatus);
            engModeInfo.setReasonCode(reasonCode);
            engModeInfo.setSuspendDate(suspendDate);
            engModeInfo.setIvsmId(ivsmId);
            engModeInfo.setModuleId(moduleId);
            engModeInfo.setTunerId(tunerId);
            engModeInfo.setModuleVersion(moduleVersion);
            engModeInfo.setTunerVersion(tunerVersion);
            engModeInfo.setCopfwVersionA(copfwVersionA);
            engModeInfo.setCopfwVersionB(copfwVersionB);
            engModeInfo.setCopfwVersionC(copfwVersionC);
            engModeInfo.setCapfwVersion(capfwVersion);
            engModeInfo.setSxi8VersionA(sxi8VersionA);
            engModeInfo.setSxi8VersionB(sxi8VersionB);
            engModeInfo.setCapabilities(capabilities);
            engModeInfo.setProductionData(productionData);
            engModeInfo.setTunerFWVersionA(tunerFwVersionA);
            engModeInfo.setTunerFWVersionB(tunerFwVersionB);
            engModeInfo.setTunerFWVersionC(tunerFwVersionC);


            String signalInfo = signalStrength + ", " + tunerStatus + ", " + tf + ", "
                    + reasonCode + ", " + suspendDate + ", " + receiverState + ", " + bars
                    + ", " + antenna + ", " + aim1 + ", " + aim2 + ", " + audioPresence;
            mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_SIGNAL_INFO, signalInfo);
            String ensInfo = ensALockStatus + ", " + ensBLockStatus;
            mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_ENS_INFO, ensInfo);
            String berInfo = berS1 + ", " + berS2 + ", " + berT;
            mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_BER_INFO, berInfo);
            String cnInfo = cn1A + ", " + cn1B + ", " + cn2A + ", " + cn2B;
            mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_CN_INFO, cnInfo);
            String rsInfo = rsw + ", " + rss + ", " + rst + ", " + rssi;
            mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_RS_INFO, rsInfo);
            String oberInfo = oberS1A + ", " + oberS2A + ", " + oberS1B + ", " + oberS2B + ", "
                    + oberTa + ", " + oberTb;
            mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_OBER_INFO, oberInfo);
            String turboInfo = turboWordErrorRate0A + ", " + turboWordErrorRate0B + ", "
                    + turboWordErrorRate1A + ", " + turboWordErrorRate1B + ", "
                    + turboWordErrorRate2A + ", " + turboWordErrorRate2B;
            mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_TURBO_INFO, turboInfo);

            String radioDetails = ivsmId + ", " + moduleId + ", " + tunerId + ", "
                    + moduleVersion + ", " + tunerVersion + ", " + copfwVersionA + ", " + copfwVersionB
                    + ", " + copfwVersionC + ", " + capfwVersion + ", " + sxi8VersionA + ", " + sxi8VersionB
                    + ", " + capabilities + ", " + productionData + ", " + tunerFwVersionA + ", " + tunerFwVersionB
                    + ", " + tunerFwVersionC;
            mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_RADIO_DETAILS_API, radioDetails);
            TraceLog.log(Log.INFO, TAG, " DIAG_ENG_MODE_RADIO_DETAILS_API : " + radioDetails);

            // Highband Quality
            HighBandQualityInfo highBandQualityInfo = getHighBandQualityInfo(satDiag);
            engModeInfo.setHighBandQuality(highBandQualityInfo);
            // Lowband Quality
            LowBandQualityInfo lowBandQualityInfo = getLowBandQualityInfo(satDiag);
            engModeInfo.setLowBandQuality(lowBandQualityInfo);
        }
        SatDiagnostics.Radio radioDiagnostics = satDiag.getRadioDetails();
        if (radioDiagnostics != null) {
            RadioDiagnosticsInfo diagnosticsInfo = setRadioDetails(radioDiagnostics);

            engModeInfo.setModeTypeId(diagnosticsInfo.getModeTypeId());
            engModeInfo.setModHwRev(diagnosticsInfo.getModHwRev());
            engModeInfo.setModSwRev(diagnosticsInfo.getModSwRev());
            engModeInfo.setSxiRev(diagnosticsInfo.getSxiRev());
            engModeInfo.setBbRev(diagnosticsInfo.getBbRev());
            engModeInfo.setHdecRev(diagnosticsInfo.getHdecRev());
            engModeInfo.setRfRev(diagnosticsInfo.getRfRev());
            engModeInfo.setCapability(diagnosticsInfo.getCapabilityInfo());
        }

        // This is to get the mute status of SiriusXM.
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        SatIpIndicatorType satIpIndicatorType = new SatIpIndicatorType();
        if (audioPlayerService != null
                && audioPlayerService.audioMode(satIpIndicatorType).isSuccessful()) {
            TraceLog.log(Log.INFO, TAG, "EngMode satIpIndicatorType is success ");
            Bool muteStatus = new Bool();
            if (audioPlayerService.muted(satIpIndicatorType, muteStatus).isSuccessful()) {
                boolean isMuted = muteStatus.get();
                engModeInfo.setMuteStatus(isMuted);
                mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_MUTE_STATUS, isMuted);
                TraceLog.log(Log.INFO, TAG, "EngMode muteStatus: " + isMuted);
            } else {
                TraceLog.log(Log.INFO, TAG, "EngMode muteStatus: API failed");
                mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_MUTE_API_FAIL);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "EngMode satIpIndicatorType: API failed");
            mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_AUDIOPLAYER_API_FAIL);
        }
        SiriusxmServiceManager.getInstance().getEngModeNotifications().onNotifyEngModeParamsUpdate(engModeInfo);
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_ENG_MODE_INFO,
                (status == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get radio id for Engineering mode.
     * @return String : Returns radio id.
     */
    public String getRadioId() {
        TraceLog.entryLog();
        String radioId = new UserData().SAT_getRadioID();
        mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_RADIO_ID, radioId);
        TraceLog.log(Log.INFO, TAG, "EngMode radioId: " + radioId);
        return radioId;
    }

    /**
     * @brief  Method to get Emma Version for Engineering mode.
     * @return String   : Returns EMMA version.
     */
    public String getEmmaVersion() {
        TraceLog.entryLog();
        String version = SiriusxmServiceManager.getInstance().getServiceManager()
                .getVersionInfo().getDisplayableVersion();
        mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_EMMA_VERSION, version);
        return version;
    }

    /**
     * @brief  This method is called to get the subscription status.
     * @return Integer : The subscription status will be returned.
     */
    public int getSubscriptionStatus() {
        SATSubscriptionStatus status;
        status = getSubscriptionStatusFromEmma();
        return SiriusxmObjectConverter.getInstance().getSubscriptionStatus(status);
    }

    /**
     * @brief Method to set package indication query.
     * @param index int : Package Index.
     */
    public int setPackageIndicationQuery(int index) {
        TraceLog.entryLog();
        boolean status = startSelectRoutine(index);
        int statusCode = status ? SiriusxmConstants.ApiResult.RESULT_SUCCESS
                : SiriusxmConstants.ApiResult.RESULT_INVALID;
        try {
            Thread.sleep(PELLET_SLEEP_TIME);  // 3 seconds sleep.
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Ignored InterruptedException: "
                    + ex.getMessage());
            mLogUtility.info(SiriusServiceLogIds.DIAG_DISPLAY_PELLET_ERROR,
                    "setPackageIndicationQuery() " + ex.getMessage());
        }
        mLogUtility.info(SiriusServiceLogIds.DIAG_SET_PACKAGE_INDICATION_QUERY, statusCode);
        TraceLog.exitLog();
        return statusCode;
    }

    /**
     * @brief  Method used for getting subscription status from emma.
     * @return SATSubscriptionStatus : Subscription string
     *                                 {@link com.siriusxm.emma.generated.SATSubscriptionStatus}.
     */
    private SATSubscriptionStatus getSubscriptionStatusFromEmma() {
        SatDiagnostics satDiagnostics = new SatDiagnostics();
        SATSubscriptionStatus status = null;
        if (new Diagnostics().getSatDiagnostics(satDiagnostics) == Status.OK) {
            status = satDiagnostics.getSubscriptionStatus().get();
            TraceLog.log(Log.INFO, TAG, "getSubscriptionStatus : " + status);
            mLogUtility.info(SiriusServiceLogIds.DIAG_SUBSCRIPTION_STATUS,
                    (status != null ? status.toString() : "null"));
        }
        return status;
    }

    /**
     * @brief  This method is called to get current channel info.
     * @param  audioPlayerService : Emma audio player data service.
     * @return long               : The current channel number.
     */
    private long getChannelNumber(IAudioPlayerService audioPlayerService) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_CHANNEL_NUMBER_ENTRY);
        long number = DEFAULT_CHANNEL;
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        LiveChannel liveChannel = new LiveChannel();
        PlayableItemInfo playableItemInfo = new PlayableItemInfo();

        if (userDataService.getLastChannel(playableItemInfo).isSuccessful()
                && playableItemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.LiveChannel
                && playableItemInfo.getLiveChannel(liveChannel) == Status.OK
                && !liveChannel.isNull()) {
            number = liveChannel.channelNumber();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "userDataService.getLastChannel failed");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "userDataService.getLastChannel failed");
        }
        if (number == DEFAULT_CHANNEL
                && audioPlayerService.getTuneRequest(playableItemInfo).isSuccessful()
                && playableItemInfo.getPlayableItemType() == PlayableItemInfo.PlayableItemType.LiveChannel
                && playableItemInfo.getLiveChannel(liveChannel) == Status.OK
                && !liveChannel.isNull()) {
            number = liveChannel.channelNumber();
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "audioPlayerService.getLastChannel failed"
                    + " or get last channel number success");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "audioPlayerService.getLastChannel failed"
                    + "or get last channel number success");
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getChannelNumber : " + number);
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_CHANNEL_NUMBER, (int) number);
        return number;
    }

    /**
     * @brief Method to display 50 byte pellet array.
     * @param satSystemService ISatSystemService : EMMA class instance.
     * @return int[] : Returns array of 50 byte pellet of integer type.
     */
    private int[] displayPellet(ISatSystemService satSystemService) {
        int[] pelletList;
        try {
            Thread.sleep(PELLET_SLEEP_TIME);  // The pellet may take up to 3 seconds to be ready.
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Ignored InterruptedException: "
                    + ex.getMessage());
            mLogUtility.info(SiriusServiceLogIds.DIAG_DISPLAY_PELLET_ERROR, "displayPellet() " + ex.getMessage());
        }
        VectorInt pellet = new VectorInt();
        if (satSystemService.getPackageIndication(pellet).isSuccessful()) {
            pelletList = formatPellet(pellet);
        } else {
            pelletList = new int[0];
        }
        return pelletList;
    }

    /**
     * @brief Method to display vector int pellet.
     * @param satSystemService ISatSystemService : EMMA class instance.
     * @return String : Returns integer pellet list.
     */
    private List<Integer> getVectorIntPellet(ISatSystemService satSystemService) {
        List<Integer> mPelletList = new ArrayList<>();
        try {
            Thread.sleep(PELLET_SLEEP_TIME);  // The pellet may take up to 3 seconds to be ready.
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Ignored InterruptedException: "
                    + ex.getMessage());
            mLogUtility.info(SiriusServiceLogIds.DIAG_GET_VECTOR_ERROR, ex.getMessage());
        }
        VectorInt pellet = new VectorInt();
        if (satSystemService.getPackageIndication(pellet).isSuccessful()) {
            for (int i = SxmConstants.DEFAULT_VALUE; i < pellet.size(); i++) {
                Int elem = pellet.at(i);
                mPelletList.add(elem.get());
            }
        }
        return mPelletList;
    }

    /**
     * @brief Method to add pellet of type VectorInt to int array.
     * @param pellet VectorInt : Pellet value.
     * @return int[] : Returns array of 50 byte pellet of type integer.
     */
    private int[] formatPellet(VectorInt pellet) {
        int[] pelletList = new int[(int) pellet.size()];
        for (int i = SxmConstants.DEFAULT_VALUE; i < pellet.size(); i++) {
            Int elem = pellet.at(i);
            pelletList[i] = elem.get();
        }
        return pelletList;
    }

    /**
     * @brief Method to set radio diagnostics details.
     * @param radioDiagnostics      :  Instance of SatDiagnostics.Radio
     * @return RadioDiagnosticsInfo :  Returns instance of  RadioDiagnosticsInfo.
     */
    private RadioDiagnosticsInfo setRadioDetails(SatDiagnostics.Radio radioDiagnostics) {
        final String modeTypeId = radioDiagnostics.getType().get();
        final String modHwRev = radioDiagnostics.getHwRev().get();
        final String modSwRev = radioDiagnostics.getSwRev().get();
        final String sxiRev = radioDiagnostics.getSxiRev().get();
        final String bbRev = radioDiagnostics.getBbRev().get();
        final String hdecRev = radioDiagnostics.getHdecRev().get();
        final String rfRev = radioDiagnostics.getRfRev().get();

        SatDiagnostics.Capabilities satCapability = radioDiagnostics.getCap();
        CapabilityInfo capability = new CapabilityInfo();
        if (satCapability != null) {
            capability.setAdvIr(satCapability.getAdvIr().get());
            capability.setExpSmartFavs(satCapability.getExpSmartFavs().get());
            capability.setExtended(satCapability.getExtended().get());
            capability.setIpAuth(satCapability.getIpAuth().get());
            capability.setIr(satCapability.getIr().get());
            capability.setRecording(satCapability.getRecording().get());
            capability.setSlave(satCapability.getSlave().get());
            capability.setMref((satCapability.getRawValue().get() & 0x40) == 0x40);
        }

        RadioDiagnosticsInfo diagnosticsInfo = new RadioDiagnosticsInfo();
        diagnosticsInfo.setModeTypeId(modeTypeId);
        diagnosticsInfo.setModHwRev(modHwRev);
        diagnosticsInfo.setModSwRev(modSwRev);
        diagnosticsInfo.setSxiRev(sxiRev);
        diagnosticsInfo.setBbRev(bbRev);
        diagnosticsInfo.setHdecRev(hdecRev);
        diagnosticsInfo.setRfRev(rfRev);
        diagnosticsInfo.setCapabilityInfo(capability);

        String modInfo = modeTypeId + ", " + modHwRev + ", " + modSwRev + ", " + sxiRev + ", "
                + bbRev + ", " + hdecRev + ", " + rfRev;
        mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_MODULE_INFO, modInfo);

        String capInfo = capability.getAdvIr() + ", " + capability.getExpSmartFavs() + ", "
                + capability.getExtended() + ", " + capability.getIpAuth() + ", "
                + capability.getIr() + ", " + capability.getRecording() + ", " + capability.getSlave()
                + ", " + capability.getMref() + ", Original mRef val:" + radioDiagnostics.getCap()
                .getRawValue().get();
        mLogUtility.info(SiriusServiceLogIds.DIAG_SIGNAL_MODULE_CAPABILITY_INFO, capInfo);
        return diagnosticsInfo;
    }

    /**
     * @brief Method to remove callbacks.
     */
    private void removeCallbacks() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_REMOVE_CALLBACKS);
        HistoricDataTimer.getInstance().stop();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get indication code from VectorInt pellet
     * @return int : Returns indication code.
     */
    private int getIndicationCode() {
        int indicationCode = SxmConstants.DEFAULT_VALUE;
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService(mServiceManager);
        List<Integer> pellet = getVectorIntPellet(satSystemService);
        if (pellet.size() > SxmConstants.DEFAULT_VALUE) {
            // Store pellet[3] from the VectorInt byte array as indication code
            indicationCode = pellet.get(SxmConstants.VALUE_THREE);
        }
        mLogUtility.info(SiriusServiceLogIds.DIAG_GET_INDICATION_CODE, indicationCode);
        return indicationCode;
    }

    /**
     * @brief This method is used to save tuned channel info for fallback cases.
     *        Intended for fallback use only.
     * @param channelNumber : Current tuned channel number.
     */
    private void saveTunedChannelData(long channelNumber) {
        IUserDataService iUserDataService = ServiceUtil.getUserDataService(mServiceManager);
        LiveChannel liveChannel = new LiveChannel();
        if (iUserDataService.getChannelByChannelNumber(new UInt(channelNumber), liveChannel).isSuccessful()) {
            ChannelData channelData = new ChannelData(
                    liveChannel.channelNumber(),
                    liveChannel.name(),
                    FwImages.getChannelLogoUri(liveChannel.channelNumber()).toString(), liveChannel.shortName());
            SiriusxmCommonInfo.getInstance().setLoadingStateInfo(channelData);
            String liveChannelName = liveChannel.name().toString();
            mLogUtility.info(SiriusServiceLogIds.DIAG_SAVE_CHANNEL_DATA, liveChannelName);
        }
    }

    /**
     * @brief Method to get SXeDL version.
     */
    public void getSxedlVersion() {
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        StringType version = new StringType();
        userDataService.SAT_getSXeDLVersion(version);
        String versionString = version.get();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "SXeDL version:"
                + versionString);
        mLogUtility.info(SiriusServiceLogIds.SXEDL_VERSION,
                versionString);
    }

    /**
     * @brief  Method to get high band quality information.
     * @param  satDiag             : Instance of SatDiagnostics.
     * @return HighBandQualityInfo : Returns instance of HighBandQualityInfo.
     */
    private HighBandQualityInfo getHighBandQualityInfo(SatDiagnostics satDiag) {
        TraceLog.entryLog();
        HighBandQualityInfo highBand = new HighBandQualityInfo();
        highBand.setSignalStrength(satDiag.getSignalDetails().getHighbandQuality().getSignalStrength().get());
        highBand.setAim1(satDiag.getSignalDetails().getHbAim1().get());
        highBand.setRfagBackOff(satDiag.getSignalDetails().getHighbandQuality().getRFAGCBackoff().get());
        highBand.setIfagBackOff(satDiag.getSignalDetails().getHighbandQuality().getIFAGCBackoff().get());

        highBand.setBerSat1A(satDiag.getSignalDetails().getHighbandQuality().getBerSat1A().get());
        highBand.setBerSat2A(satDiag.getSignalDetails().getHighbandQuality().getBerSat2A().get());
        highBand.setBerTerrA(satDiag.getSignalDetails().getHighbandQuality().getBerTerrA().get());
        highBand.setBerSat1B(satDiag.getSignalDetails().getHighbandQuality().getBerSat1B().get());
        highBand.setBerSat2B(satDiag.getSignalDetails().getHighbandQuality().getBerSat2B().get());
        highBand.setBerTerrB(satDiag.getSignalDetails().getHighbandQuality().getBerTerrB().get());

        highBand.setOberSat1A(satDiag.getSignalDetails().getHighbandQuality().getOberSat1A().get());
        highBand.setOberSat2A(satDiag.getSignalDetails().getHighbandQuality().getOberSat2A().get());
        highBand.setOberTerrA(satDiag.getSignalDetails().getHighbandQuality().getOberTerrA().get());
        highBand.setOberSat1B(satDiag.getSignalDetails().getHighbandQuality().getOberSat1B().get());
        highBand.setOberSat2B(satDiag.getSignalDetails().getHighbandQuality().getOberSat2B().get());
        highBand.setOberTerrB(satDiag.getSignalDetails().getHighbandQuality().getOberTerrB().get());

        highBand.setCnSat1A(satDiag.getSignalDetails().getHighbandQuality().getCnSat1A().get());
        highBand.setCnSat2A(satDiag.getSignalDetails().getHighbandQuality().getCnSat2A().get());
        highBand.setCnTerrA(satDiag.getSignalDetails().getHighbandQuality().getCnTerrA().get());
        highBand.setCnSat1B(satDiag.getSignalDetails().getHighbandQuality().getCnSat1B().get());
        highBand.setCnSat2B(satDiag.getSignalDetails().getHighbandQuality().getCnSat2B().get());
        highBand.setCnTerrB(satDiag.getSignalDetails().getHighbandQuality().getCnTerrB().get());

        highBand.setRsWordErrorRate(satDiag.getSignalDetails().getHighbandQuality().getRSWordErrorRate().get());
        highBand.setRsWordErrorRateA(satDiag.getSignalDetails().getHighbandQuality().getRSWordErrorRateA().get());
        highBand.setRsWordErrorRateSatA(satDiag.getSignalDetails().getHighbandQuality().getRSWordErrorRateSatA().get());
        highBand.setRsWordErrorRateTerrA(satDiag.getSignalDetails().getHighbandQuality()
                .getRSWordErrorRateTerrA().get());
        highBand.setRsCorrWordRateSatA(satDiag.getSignalDetails().getHighbandQuality().getRSCorrWordRateSatA().get());
        highBand.setRsCorrWordRateTerrA(satDiag.getSignalDetails().getHighbandQuality().getRSCorrWordRateTerrA().get());

        highBand.setRsWordErrorRateB(satDiag.getSignalDetails().getHighbandQuality().getRSWordErrorRateB().get());
        highBand.setRsWordErrorRateSatB(satDiag.getSignalDetails().getHighbandQuality().getRSWordErrorRateSatB().get());
        highBand.setRsWordErrorRateTerrB(satDiag.getSignalDetails().getHighbandQuality()
                .getRSWordErrorRateTerrB().get());
        highBand.setRsCorrWordRateSatB(satDiag.getSignalDetails().getHighbandQuality().getRSCorrWordRateSatB().get());
        highBand.setRsCorrWordRateTerrB(satDiag.getSignalDetails().getHighbandQuality().getRSCorrWordRateTerrB().get());

        highBand.setTurboWordErrorRatePipe0A(satDiag.getSignalDetails().getHighbandQuality()
                .getTurboWordErrorRatePipe0A().get());
        highBand.setTurboWordErrorRatePipe1A(satDiag.getSignalDetails().getHighbandQuality()
                .getTurboWordErrorRatePipe1A().get());
        highBand.setTurboWordErrorRatePipe2A(satDiag.getSignalDetails().getHighbandQuality()
                .getTurboWordErrorRatePipe2A().get());
        highBand.setTurboWordErrorRatePipe3A(satDiag.getSignalDetails().getHighbandQuality()
                .getTurboWordErrorRatePipe3A().get());

        highBand.setTurboWordErrorRatePipe0B(satDiag.getSignalDetails().getHighbandQuality()
                .getTurboWordErrorRatePipe0B().get());
        highBand.setTurboWordErrorRatePipe1B(satDiag.getSignalDetails().getHighbandQuality()
                .getTurboWordErrorRatePipe1B().get());
        highBand.setTurboWordErrorRatePipe2B(satDiag.getSignalDetails().getHighbandQuality()
                .getTurboWordErrorRatePipe2B().get());
        highBand.setTurboWordErrorRatePipe3B(satDiag.getSignalDetails().getHighbandQuality()
                .getTurboWordErrorRatePipe3B().get());

        highBand.setRefFrequencyOffset(satDiag.getSignalDetails().getHighbandQuality().getReferenceFreqOffset().get());
        highBand.setRssi(satDiag.getSignalDetails().getHighbandQuality().getRssi().get());

        highBand.setDemoFreqSat1A(satDiag.getSignalDetails().getHighbandQuality().getDemodFreqSat1A().get());
        highBand.setDemoFreqSat2A(satDiag.getSignalDetails().getHighbandQuality().getDemodFreqSat2A().get());
        highBand.setDemoFreqTerrA(satDiag.getSignalDetails().getHighbandQuality().getDemodFreqTerrA().get());
        highBand.setDemoFreqSat1B(satDiag.getSignalDetails().getHighbandQuality().getDemodFreqSat1B().get());
        highBand.setDemoFreqSat2B(satDiag.getSignalDetails().getHighbandQuality().getDemodFreqSat2B().get());
        highBand.setDemoFreqTerrB(satDiag.getSignalDetails().getHighbandQuality().getDemodFreqTerrB().get());


        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_INFO, "Sat1A Frequency:" + highBand.getDemoFreqSat1A());
        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_INFO, "Sat2A Frequency:" + highBand.getDemoFreqSat2A());
        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_INFO, "TerrA Frequency:" + highBand.getDemoFreqTerrA());
        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_INFO, "Sat1B Frequency:" + highBand.getDemoFreqSat1B());
        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_INFO, "Sat2B Frequency:" + highBand.getDemoFreqSat2B());
        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_INFO, "TerrB Frequency:" + highBand.getDemoFreqTerrB());

        // Tuner Status
        SatDiagnostics.TunerStatus satTunerStatus = satDiag.getSignalDetails().getHighbandQuality().getTunerStatus();
        BandQualityTunerStatus tunerStatus = getTunerStatus(satTunerStatus);
        highBand.setTunerStatus(tunerStatus);
        String tunerStatusValue = (tunerStatus != null) ? tunerStatus.toString() : "tunerstatus empty";
        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_TUNER, tunerStatusValue);

        // Lock Status A
        SatDiagnostics.LockStatus satLockStatusA = satDiag.getSignalDetails().getHighbandQuality().getLockStatusA();
        LockStatus lockStatusA = getLockStatusValues(satLockStatusA);
        highBand.setLockStatusA(lockStatusA);
        String lockStatusValueA = (lockStatusA != null) ? lockStatusA.toString() : "lockstatusA empty";
        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_LOCKA, lockStatusValueA);

        // Lock Status B
        SatDiagnostics.LockStatus satLockStatusB = satDiag.getSignalDetails().getHighbandQuality().getLockStatusB();
        LockStatus lockStatusB = getLockStatusValues(satLockStatusB);
        highBand.setLockStatuusB(lockStatusB);
        String lockStatusValueB = (lockStatusB != null) ? lockStatusB.toString() : "lockstatusB empty";
        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_LOCKB, lockStatusValueB);

        // Overlay Lock Status
        SatDiagnostics.OverlayLockStatus satOverlayLockStatus = satDiag.getSignalDetails()
                .getHighbandQuality().getOLockStatus();
        OverlayLockStatus oLockStatus = getOverlayLockStatus(satOverlayLockStatus);
        highBand.setoLockStatus(oLockStatus);
        String oLockStatusValue = (oLockStatus != null) ? oLockStatus.toString() : "olock empty";
        mLogUtility.info(SiriusServiceLogIds.DIAG_HIGHBAND_OVERLAYLOCK, oLockStatusValue);

        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Highband:"
                + highBand.toString() + "tunerStatus: "
                + ((tunerStatus != null) ? tunerStatus.toString() : "tunerstatus empty") + "lockA: "
                + ((lockStatusA != null) ? lockStatusA.toString() : "lockstatusA empty")
                + ",lockB: " + ((lockStatusB != null) ? lockStatusB.toString() : "lockstatusB empty") + ",Olock:"
                + ((oLockStatus != null) ? oLockStatus.toString() : "olock empty"));
        TraceLog.exitLog();
        return highBand;
    }

    /**
     * @brief  Method to get low band quality information.
     * @param  satDiag             : Instance of SatDiagnostics.
     * @return LowBandQualityInfo  : Returns instance of LowBandQualityInfo.
     */
    private LowBandQualityInfo getLowBandQualityInfo(SatDiagnostics satDiag) {
        TraceLog.entryLog();
        LowBandQualityInfo lowBand = new LowBandQualityInfo();
        lowBand.setSignalStrength(satDiag.getSignalDetails().getLowbandQuality().getSignalStrength().get());
        lowBand.setAim1(satDiag.getSignalDetails().getLbAim1().get());
        lowBand.setRfagBackOff(satDiag.getSignalDetails().getLowbandQuality().getRFAGCBackoff().get());
        lowBand.setIfagBackOff(satDiag.getSignalDetails().getLowbandQuality().getIFAGCBackoff().get());

        lowBand.setBerSat1(satDiag.getSignalDetails().getLowbandQuality().getBerSat1().get());
        lowBand.setBerSat2(satDiag.getSignalDetails().getLowbandQuality().getBerSat2().get());
        lowBand.setBerTerr(satDiag.getSignalDetails().getLowbandQuality().getBerTerr().get());

        lowBand.setCnSat1(satDiag.getSignalDetails().getLowbandQuality().getCnSat1().get());
        lowBand.setCnSat2(satDiag.getSignalDetails().getLowbandQuality().getCnSat2().get());
        lowBand.setCnTerr(satDiag.getSignalDetails().getLowbandQuality().getCnTerr().get());

        lowBand.setRsWordErrorRate(satDiag.getSignalDetails().getLowbandQuality().getRSWordErrorRate().get());
        lowBand.setRsCorrWordRate(satDiag.getSignalDetails().getLowbandQuality().getRsCorrWordRate().get());

        lowBand.setTurboWordErrorRatePipe0(satDiag.getSignalDetails().getLowbandQuality()
                .getTurboWordErrorRatePipe0().get());
        lowBand.setTurboWordErrorRatePipe1(satDiag.getSignalDetails().getLowbandQuality()
                .getTurboWordErrorRatePipe1().get());
        lowBand.setTurboWordErrorRatePipe2(satDiag.getSignalDetails().getLowbandQuality()
                .getTurboWordErrorRatePipe2().get());
        lowBand.setTurboWordErrorRatePipe3(satDiag.getSignalDetails().getLowbandQuality()
                .getTurboWordErrorRatePipe3().get());

        lowBand.setRefFreqencyOffset(satDiag.getSignalDetails().getLowbandQuality().getReferenceFreqOffset().get());
        lowBand.setRssi(satDiag.getSignalDetails().getLowbandQuality().getRssi().get());

        lowBand.setDemodFreqSat1(satDiag.getSignalDetails().getLowbandQuality().getDemodFreqSat1().get());
        lowBand.setDemodFreqSat2(satDiag.getSignalDetails().getLowbandQuality().getDemodFreqSat2().get());
        lowBand.setDemodFreqTerr(satDiag.getSignalDetails().getLowbandQuality().getDemodFreqTerr().get());

        // 5th element of VectorInt
        VectorInt vectorOberPipe = satDiag.getSignalDetails().getLowbandQuality().getOberPipe();
        int oberPipe = SiriusxmConstants.INVALID_VALUE;
        List<Integer> oberPipeList = getOberPipeValue(vectorOberPipe);
        if (oberPipeList.size() > SxmConstants.DEFAULT_VALUE) {
            // Store oberPipeList[4] from the VectorInt byte array as oberPipe
            oberPipe = (oberPipeList.size() >= SxmConstants.CONST_FIVE)
                    ? oberPipeList.get(SxmConstants.FOUR) : SiriusxmConstants.INVALID_VALUE;
        }
        lowBand.setOberPipe(oberPipe);
        long vectorOberPipeSize = vectorOberPipe.size();
        mLogUtility.info(SiriusServiceLogIds.DIAG_LOWBAND_INFO,
                (int) vectorOberPipeSize);

        // Tuner Status
        SatDiagnostics.TunerStatus satTunerStatus = satDiag.getSignalDetails().getLowbandQuality().getTunerStatus();
        BandQualityTunerStatus tunerStatus = getTunerStatus(satTunerStatus);
        lowBand.setTunerStatus(tunerStatus);
        mLogUtility.info(SiriusServiceLogIds.DIAG_LOWBAND_TUNER, (tunerStatus != null)
                ? tunerStatus.toString() : "tunerstatus empty");

        // Lock Status
        SatDiagnostics.LockStatus satLockStatus = satDiag.getSignalDetails().getLowbandQuality().getLockStatus();
        LockStatus lockStatus = getLockStatusValues(satLockStatus);
        lowBand.setLockStatus(lockStatus);
        mLogUtility.info(SiriusServiceLogIds.DIAG_LOWBAND_LOCK, (lockStatus != null)
                ? lockStatus.toString() : "lockStatus empty");

        // Overlay Lock Status
        SatDiagnostics.LowbandOverlayLockStatus satOverlayLockStatus = satDiag.getSignalDetails()
                .getLowbandQuality().getOLockStatusLB();
        OverlayLockStatusLB oLockStatus = getOverlayLockStatusLb(satOverlayLockStatus);
        lowBand.setOverlayLockStatus(oLockStatus);
        mLogUtility.info(SiriusServiceLogIds.DIAG_LOWBAND_OLOCK, (oLockStatus != null)
                ? oLockStatus.toString() : "overlaylockStatus empty");
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Lowband:"
                + lowBand.toString() + "tunerStatus: "
                + ((tunerStatus != null) ? tunerStatus.toString() : "tunerstatus empty") + "lockA: "
                + ((lockStatus != null) ? lockStatus.toString() : "lockstatus empty") + ",Olock:"
                + ((oLockStatus != null) ? oLockStatus.toString() : "olock empty"));
        TraceLog.exitLog();
        return lowBand;
    }

    /**
     * @brief  Method to get tuner status.
     * @param  satTunerStatus           : Instance of SatDiagnostics.TunerStatus
     * @return BandQualityTunerStatus   : Returns instance of BandQualityTunerStatus.
     */
    private BandQualityTunerStatus getTunerStatus(SatDiagnostics.TunerStatus satTunerStatus) {
        TraceLog.entryLog();
        BandQualityTunerStatus tunerStatus;
        if (satTunerStatus != null) {
            tunerStatus = new BandQualityTunerStatus();
            tunerStatus.setAntDetect(satTunerStatus.getAntDetect().get());
            tunerStatus.setAntOver(satTunerStatus.getAntOver().get());
            tunerStatus.setAntUnder(satTunerStatus.getAntUnder().get());
            tunerStatus.setIfAgc(satTunerStatus.getIfAgc().get());
            tunerStatus.setRfAgc(satTunerStatus.getRfAgc().get());
            tunerStatus.setPlLock(satTunerStatus.getPllLock().get());
            tunerStatus.setPulseBlocker(satTunerStatus.getPulseBlocker().get());
            tunerStatus.setRawValue(satTunerStatus.getRawValue().get());
        } else {
            tunerStatus = null;
        }
        TraceLog.exitLog();
        return tunerStatus;
    }

    /**
     * @brief  Method to get lock status.
     * @param  lockStatus : Instance of SatDiagnostics.LockStatus.
     * @return LockStatus : Returns instance of LockStatus.
     */
    private LockStatus getLockStatusValues(SatDiagnostics.LockStatus lockStatus) {
        TraceLog.entryLog();
        LockStatus lockStatusValue;
        if (lockStatus != null) {
            lockStatusValue = new LockStatus();
            lockStatusValue.setS1Qpsk(lockStatus.getS1Qpsk().get());
            lockStatusValue.setS2Qpsk(lockStatus.getS2Qpsk().get());
            lockStatusValue.setS1Tdm(lockStatus.getS1Tdm().get());
            lockStatusValue.setS2Tdm(lockStatus.getS2Tdm().get());
            lockStatusValue.setTerrTdm(lockStatus.getTerrTdm().get());
            lockStatusValue.setTerrMcm(lockStatus.getTerrMcm().get());
            lockStatusValue.setRawValue(lockStatus.getRawValue().get());
        } else {
            lockStatusValue = null;
        }
        TraceLog.exitLog();
        return lockStatusValue;
    }

    /**
     * @brief  Method to get overlay lock status.
     * @param  satOverlayLock    : Instance of SatDiagnostics.OverlayLockStatus.
     * @return OverlayLockStatus : Returns instance of OverlayLockStatus.
     */
    private OverlayLockStatus getOverlayLockStatus(SatDiagnostics.OverlayLockStatus satOverlayLock) {
        TraceLog.entryLog();
        OverlayLockStatus oLockStatus;
        if (satOverlayLock != null) {
            oLockStatus = new OverlayLockStatus();
            oLockStatus.setPipeA(satOverlayLock.getPipeA().get());
            oLockStatus.setPipeB(satOverlayLock.getPipeB().get());
            oLockStatus.setS1Atdm(satOverlayLock.getS1Atdm().get());
            oLockStatus.setS2Atdm(satOverlayLock.getS2Atdm().get());
            oLockStatus.setS1Btdm(satOverlayLock.getS1Btdm().get());
            oLockStatus.setS2Btdm(satOverlayLock.getS2Btdm().get());
            oLockStatus.setTAtdm(satOverlayLock.getTAtdm().get());
            oLockStatus.setTBtdm(satOverlayLock.getTBtdm().get());
            oLockStatus.setRawValue(satOverlayLock.getRawValue().get());
        } else {
            oLockStatus = null;
        }
        TraceLog.exitLog();
        return oLockStatus;
    }

    /**
     * @brief  Method to get overlay lock status for lowband.
     * @param  satOverlayLock      : Instance of SatDiagnostics.LowbandOverlayLockStatus.
     * @return OverlayLockStatusLB : Returns instance of OverlayLockStatusLB.
     */
    private OverlayLockStatusLB getOverlayLockStatusLb(SatDiagnostics.LowbandOverlayLockStatus satOverlayLock) {
        TraceLog.entryLog();
        OverlayLockStatusLB oLockStatus;
        if (satOverlayLock != null) {
            oLockStatus = new OverlayLockStatusLB();
            oLockStatus.setPipe(satOverlayLock.getPipe().get());
            oLockStatus.setS1Tdm(satOverlayLock.getS1tdm().get());
            oLockStatus.setS2Tdm(satOverlayLock.getS2tdm().get());
            oLockStatus.setTtdm(satOverlayLock.getTtdm().get());
            oLockStatus.setRawValue(satOverlayLock.getRawValue().get());
        } else {
            oLockStatus = null;
        }
        TraceLog.exitLog();
        return oLockStatus;
    }

    /**
     * @brief Method to get oberPipe value list.
     * @param vectorOberPipe : Value of type VectorInt.
     * @return List          : Returns list of oberPipe.
     */
    private List<Integer> getOberPipeValue(VectorInt vectorOberPipe) {
        List<Integer> oberPipeList = new ArrayList<>();
        if (!vectorOberPipe.isNull() && !vectorOberPipe.empty()) {
            for (int i = SxmConstants.DEFAULT_VALUE; i < vectorOberPipe.size(); i++) {
                try {
                    Int elem = vectorOberPipe.at(i);
                    oberPipeList.add(elem.get());
                } catch (NumberFormatException e) {
                    TraceLog.exceptionLog("NumberFormatException: ", e);
                    mLogUtility.error(SiriusServiceLogIds.SXM_OBER_PIPE_ERROR, "Exception: "
                            + e.getMessage());
                }
            }
        }
        return oberPipeList;
    }
}