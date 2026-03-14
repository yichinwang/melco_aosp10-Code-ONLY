package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.IDiagnosticsService;
import com.siriusxm.emma.generated.Int;
import com.siriusxm.emma.generated.IpDiagnostics;
import com.siriusxm.emma.generated.SATSubscriptionStatus;
import com.siriusxm.emma.generated.SATSubscriptionStatusType;
import com.siriusxm.emma.generated.SatDiagnostics;
import com.siriusxm.emma.generated.Diagnostics;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.UserSettings;
import com.siriusxm.emma.generated.VectorInt;

/**
 * Created by ssingaravelu on 3/29/2018.
 */

public class DiagnosticsUtil {
    private static final String TAG = ControlsUtil.class.getSimpleName();
    private static final String CH_NOT_AVAIL = "Channel Not Available";

    // Singleton
    private static DiagnosticsUtil sInstance;
    private ServiceManager mServiceManager;

    public static DiagnosticsUtil getInstance(ServiceManager serviceManager) {
        if(sInstance == null) {
            sInstance = new DiagnosticsUtil(serviceManager);
        } else {
            sInstance.updateInstance(serviceManager);
        }
        return sInstance;
    }

    private DiagnosticsUtil(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
    }

    private void updateInstance(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
    }

    String getSATDiagnositcs() {
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService();

        SatDiagnostics diagnostics = new SatDiagnostics();
        StringBuilder result = new StringBuilder();

        if (diagnosticsService != null && diagnosticsService.getSatDiagnostics(diagnostics).isSuccessful()) {
            SatDiagnostics.Signal signal = diagnostics.getSignalDetails();
            String sigStrengthStr = "Bars: " + signal.getBars().get() + "Antenna: " + signal.getAntenna().get() +
                    "aim1: " + signal.getAim1().get() + ",aim2: " + signal.getAim2().get() +
                    "audioPresence: " + (signal.getAudioPresence().get() ? "true" : "false");

            result.append(sigStrengthStr).append("\n");
            Log.d(TAG,sigStrengthStr);

            StringBuilder decoderType = new StringBuilder("DecoderType: ");
            VectorInt decoderTypes = diagnostics.getSignalDetails().getDecoderType();
            for(int i = 0; i < decoderTypes.size(); i++) {
                Int type = decoderTypes.at(i);
                decoderType.append(type.get());
                decoderType.append(", ");
            }

            result.append("\n").append(decoderType.toString());

            StringBuilder decoderMonoStereo = new StringBuilder("DecoderMonoStereo: ");
            VectorInt decoderMonoStereos = diagnostics.getSignalDetails().getDecoderMonoStereo();
            for(int i = 0; i < decoderMonoStereos.size(); i++) {
                Int monoStereo = decoderMonoStereos.at(i);
                decoderMonoStereo.append(monoStereo.get());
                decoderMonoStereo.append(", ");
            }
            result.append("\n").append(decoderMonoStereo.toString());

            StringBuilder decoderBitRate = new StringBuilder("DecoderConfigBitRate: ");
            VectorInt decoderBitRates = diagnostics.getSignalDetails().getDecoderConfigBitRate();
            for(int i = 0; i < decoderBitRates.size(); i++) {
                Int bitRate = decoderBitRates.at(i);
                decoderBitRate.append(bitRate.get());
                decoderBitRate.append(", ");
            }
            result.append("\n").append(decoderBitRate.toString());

            StringBuilder decoderError = new StringBuilder("DecoderError: ");
            VectorInt decoderErrors = diagnostics.getSignalDetails().getDecoderError();
            for(int i = 0; i < decoderErrors.size(); i++) {
                Int error = decoderErrors.at(i);
                decoderError.append(error.get());
                decoderError.append(", ");
            }
            result.append("\n").append(decoderError.toString());

            result.append("\n Highband rssi: ").append(diagnostics.getSignalDetails().getHighbandQuality().getRssi().get());
            result.append("\n Lowband rssi: ").append(diagnostics.getSignalDetails().getLowbandQuality().getRssi().get());

            SatDiagnostics.Quality quality = signal.getQuality();
            String sigQualityStr = "SignalQuality: SignalStrengths: " + quality.getSignalStrengths().get() +
                    "\n TunerStatus: " + quality.getTunerStatus().get() +
                    "\n EsnaLockStatus: " + quality.getEnsaLockStatus().get() +
                    ", EsnbLockStatus: " + quality.getEnsbLockStatus().get() +
                    "\n BerS1: " + quality.getBerS1().get() +
                    ", BerS2: " + quality.getBerS2().get() +
                    ", BerT: " + quality.getBerT().get() +
                    "\n Cn1a: " + quality.getCn1a().get() +
                    ", Cn1b: " + quality.getCn1b().get() +
                    ", Cn2a: " + quality.getCn2a().get() +
                    ", Cn2b: " + quality.getCn2b().get() +
                    "\n Rsw: " + quality.getRsw().get() +
                    ", Rss: " + quality.getRss().get() +
                    ", Rst: " + quality.getRst().get() +
                    ", Tf: " + quality.getTf().get() +
                    "\n Rssi: " + quality.getRssi().get();

            Log.d(TAG,sigQualityStr);
            result.append(sigQualityStr).append("\n");

            SatDiagnostics.OverlayQuality overlayQuality = signal.getOverlayQuality();
            String overlaySigStr = "OverlayQuality: ReceiverState: " + overlayQuality.getReceiverState().get() +
                    "\n OberS1A: " + overlayQuality.getOberS1A().get() +
                    ", OberS2A: " + overlayQuality.getOberS2A().get() +
                    ", OberTA: " + overlayQuality.getOberTA().get() +
                    "\n OberS1B: " + overlayQuality.getOberS1B().get() +
                    ", OberS2B: " + overlayQuality.getOberS2B().get() +
                    ", OberTB: " + overlayQuality.getOberTB().get() +
                    "\n TurboWordErrorRate0A: " + overlayQuality.getTurboWordErrorRate0A().get() +
                    ", TurboWordErrorRate1A: " + overlayQuality.getTurboWordErrorRate1A().get() +
                    ", TurboWordErrorRate2A: " + overlayQuality.getTurboWordErrorRate2A().get() +
                    "\n TurboWordErrorRate0B: " + overlayQuality.getTurboWordErrorRate0B().get() +
                    ", TurboWordErrorRate1B: " + overlayQuality.getTurboWordErrorRate1B().get() +
                    ", TurboWordErrorRate2B: " + overlayQuality.getTurboWordErrorRate2B().get();
            result.append(overlaySigStr).append("\n");


            SatDiagnostics.Radio radioDetails = diagnostics.getRadioDetails();
            String radioDetailsStr = "RadioDetails: BbRev: " + radioDetails.getBbRev().get() +
                    "\n getBlen: " + radioDetails.getBlen().get() +
                    "\n getRawValue: " + radioDetails.getCap().getRawValue() +
                    "\n getCapabilities: " + radioDetails.getCapabilities().get() +
                    "\n getCapfvVersionA: " + radioDetails.getCapfvVersionA().get() +
                    "\n getCapfvVersionB: " + radioDetails.getCapfvVersionB().get() +
                    "\n getCapfvVersionC: " + radioDetails.getCapfvVersionC().get() +
                    "\n getCopfvVersionA: " + radioDetails.getCopfvVersionA().get() +
                    "\n getCopfvVersionB: " + radioDetails.getCopfvVersionB().get() +
                    "\n getCopfvVersionC: " + radioDetails.getCopfvVersionC().get();
            result.append(radioDetailsStr).append("\n");

            Log.d(TAG, overlaySigStr);

        } else {
            String failMsg = "Failed to get the SatDiagnostics";
            Log.e(TAG, failMsg);
            result.append(failMsg).append("\n");
        }
        return result.toString();
    }

    String getIpDiagnostics() {
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService();

        IpDiagnostics ipDiagnostics = new IpDiagnostics();
        StringBuilder result = new StringBuilder();

        if (diagnosticsService != null && diagnosticsService.getIpDiagnostics(ipDiagnostics).isSuccessful()) {
            result.append("currentBitRate: " + ipDiagnostics.currentBitRate()).append("\n");
            result.append("internalHttpErrorCode: " + ipDiagnostics.internalHttpErrorCode());
            result.append("internalHttpErrorString: " + ipDiagnostics.internalHttpErrorString()).append("\n");
            result.append("sessionState: " + ipDiagnostics.sessionState()).append("\n");

            result.append("lastSuccessfulAPICallTimeStamp: " + ipDiagnostics.lastSuccessfulAPICallTimeStamp().iso8601timeStringMeridian()).append("\n");
            result.append("lastSuccessfulCDNCallTimeStamp: " + ipDiagnostics.lastSuccessfulCDNCallTimeStamp().iso8601timeStringMeridian()).append("\n");

            result.append("networkAvailableStatus: " + ipDiagnostics.networkAvailableStatus()).append("\n");
            result.append("numberOfHTTPError: " + ipDiagnostics.numberOfHTTPError()).append("\n");

            result.append("lastHTTPErrorTimeStamp: " + ipDiagnostics.lastHTTPErrorTimeStamp().iso8601timeStringMeridian()).append("\n");
            result.append("lastHTTPError: " + ipDiagnostics.lastHTTPError()).append("\n");
            result.append("lastHTTPErrorRequest: " + ipDiagnostics.lastHTTPErrorRequest()).append("\n");
        } else {
            String failMsg = "Failed to get the IpDiagnostics";
            Log.e(TAG, failMsg);
            result.append(failMsg).append("\n");
        }
        return result.toString();
    }

    String getLineupDiagnostics() {
            IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService();

            Diagnostics.LineupDiagnostics lineupDiagnostics = new Diagnostics.LineupDiagnostics();
            StringBuilder result = new StringBuilder();

            if (diagnosticsService != null && diagnosticsService.getLineupDiagnostics(lineupDiagnostics).isSuccessful()) {
                result.append("satChannelVersion: " + lineupDiagnostics.getSatChannelVersion()).append("\n");
                result.append("satCategoryVersion: " + lineupDiagnostics.getSatCategoryVersion());
                result.append("satCategoryMemberVersion: " + lineupDiagnostics.getSatCategoryMemberVersion()).append("\n");

                result.append("ipChannelTableVersion: " + lineupDiagnostics.getIpChannelTableVersion()).append("\n");
                result.append("ipCategoryTableVersion: " + lineupDiagnostics.getIpCategoryTableVersion()).append("\n");
                result.append("ipCategoryMemberTableVersion: " + lineupDiagnostics.getIpCategoryMemberTableVersion()).append("\n");

                result.append("lineupSource: " + lineupDiagnostics.getLineupSource()).append("\n");
            } else {
                String failMsg = "Failed to get the LineupDiagnostics";
                Log.e(TAG, failMsg);
                result.append(failMsg).append("\n");
            }
            return result.toString();
        }

    boolean isSubscribed() {
        boolean isSubscribed = false;
        SatDiagnostics diagnostics = new SatDiagnostics();
        IDiagnosticsService diagnosticsService = ServiceUtil.getDiagnosticsService();

        if(diagnosticsService == null) {
            Log.e(TAG, "Failed to get Diagnostics Service");
            return isSubscribed;
        }

        if (!diagnosticsService.getSatDiagnostics(diagnostics).isSuccessful()) {
            Log.e(TAG,"Failed to get SatDiagnostics");
            return isSubscribed;
        }

        SATSubscriptionStatus satSubscriptionStatus = diagnostics.getSubscriptionStatus().get();
        Log.d(TAG, "Subscription Status: " + satSubscriptionStatus);
        if ((satSubscriptionStatus == SATSubscriptionStatus.NotSubscribed) ||
                (satSubscriptionStatus == SATSubscriptionStatus.SubscribedDataServicesWithNoAudio) ||
                (satSubscriptionStatus == SATSubscriptionStatus.SuspendAlertDataServicesWithNoAudio) ||
                (satSubscriptionStatus == SATSubscriptionStatus.Suspended) ||
                 (satSubscriptionStatus == SATSubscriptionStatus.Error)) {
            isSubscribed = false;
        }
        else if ((satSubscriptionStatus == SATSubscriptionStatus.Subscribed) ||
                (satSubscriptionStatus == SATSubscriptionStatus.SuspendAlert)) {
            isSubscribed = true;
        }
        return isSubscribed;
    }
}
