package com.google.android.projection.protocol;

import com.google.android.projection.common.UsedByNative;
import com.google.android.projection.protocol.Radio.RadioProperties;
import com.google.android.projection.protocol.Radio.RadioState;
import com.google.android.projection.protocol.Radio.RadioStationInfo;
import com.google.android.projection.protocol.Radio.StationPresetList;
import com.google.android.projection.protocol.Radio.TrafficIncident;
import java.util.List;

/** Represents the radio endpoint surfaced from a HU. */
public class RadioEndpoint implements CarServiceProvider, RadioCallbacks, Radio.RadioEndpoint {
  private static final String TAG = "GAL";
  private Radio mRadio;
  @UsedByNative private long mNativeRadioEndpoint;

  public RadioEndpoint(Radio radio) {
    mRadio = radio;
  }

  @Override
  public boolean create(int serviceId, long nativeGalReceiver) {
    if (nativeInit(serviceId, nativeGalReceiver) == 0) {
      nativeSetRadioConfiguration(mRadio.getRadioProperties().toArray(new RadioProperties[0]));
      return true;
    }
    return false;
  }

  @Override
  public void destroy() {
    nativeShutdown();
  }

  @Override
  public long getNativeInstance() {
    return mNativeRadioEndpoint;
  }

  @Override
  public RadioState onGetCurrentRadioState() {
    return mRadio.getCurrentRadioState();
  }

  @Override
  public int onTuneToStationRequest(int radioId, int channel, int subChannel) {
    return mRadio.tune(radioId, channel, subChannel);
  }

  @Override
  public int onStepChannelRequest(int radioId, boolean up, boolean skipSubChannel) {
    return mRadio.step(radioId, up, skipSubChannel);
  }

  @Override
  public int onSeekStationRequest(int radioId, boolean up, boolean skipSubChannel) {
    return mRadio.seek(radioId, up, skipSubChannel);
  }

  @Override
  public int onScanStationsRequest(int radioId, boolean start, boolean up, boolean skipSubChannel) {
    return mRadio.scan(radioId, start, up, skipSubChannel);
  }

  @Override
  public int onCancelRadioOperationsRequest(int radioId) {
    return mRadio.cancel(radioId);
  }

  @Override
  public int onConfigureChannelSpacingRequest(int radioId, int channelSpacing) {
    return mRadio.configureChannelSpacing(radioId, channelSpacing);
  }

  @Override
  public int onMuteRadioRequest(int radioId, boolean mute) {
    return mRadio.mute(radioId, mute);
  }

  @Override
  public int onRadioSourceRequest() {
    return mRadio.enableRadioSource();
  }

  @Override
  public int onSelectActiveRadioRequest(int radioId) {
    return mRadio.selectRadio(radioId);
  }

  @Override
  public int onGetTrafficUpdateRequest(int radioId) {
    return mRadio.getTrafficUpdate(radioId);
  }

  @Override
  public int onGetProgramListRequest(int radioId) {
    return mRadio.getProgramList(radioId);
  }

  private native int nativeInit(int id, long nativeGalReceiver) throws IllegalStateException;

  private native void nativeShutdown();

  private native int nativeSetRadioConfiguration(RadioProperties[] radioProperties);

  private native int nativeSendTuneToStationResponse(int status, int radioId);

  private native int nativeSendStepChannelResponse(int status, int radioId);

  private native int nativeSendSeekStationResponse(int status, int radioId);

  private native int nativeSendScanStationsResponse(int status, int radioId, boolean started);

  private native int nativeSendActiveRadioNotification(
      int status, int radioId, RadioStationInfo stationInfo);

  private native int nativeSendGetStationPresetsResponse(StationPresetList[] stationPresetLists);

  private native int nativeSendGetTrafficUpdateResponse(
      int status, int radioId, TrafficIncident[] incidents);

  private native int nativeSendMuteRadioResponse(int status, int radioId, boolean muted);

  private native int nativeSendCancelRadioOperationsResponse(int status, int radioId);

  private native int nativeSendConfigureChannelSpacingResponse(
      int status, int radioId, int channelSpacing);

  private native int nativeSendGetProgramListResponse(
      int status, int radioId, boolean completed, RadioStationInfo[] stationInfos);

  private native int nativeSendRadioSourceResponse(int status, boolean radioSourceEnabled);

  private native int nativeSendRadioStationInfoNotification(
      int radioId, RadioStationInfo stationInfo);

  @Override
  public int sendStepResponse(int status, int radioId) {
    return nativeSendStepChannelResponse(0, radioId);
  }

  @Override
  public int sendTuneResponse(int status, int radioId) {
    return nativeSendTuneToStationResponse(status, radioId);
  }

  @Override
  public int sendSeekResponse(int status, int radioId) {
    return nativeSendSeekStationResponse(status, radioId);
  }

  @Override
  public int sendScanResponse(int status, int radioId, boolean started) {
    return nativeSendScanStationsResponse(status, radioId, started);
  }

  @Override
  public int sendRadioStationInfoNotification(int radioId, RadioStationInfo stationInfo) {
    return nativeSendRadioStationInfoNotification(radioId, stationInfo);
  }

  @Override
  public int sendCancelResponse(int status, int radioId) {
    return nativeSendCancelRadioOperationsResponse(status, radioId);
  }

  @Override
  public int sendMuteResponse(int status, int radioId, boolean muted) {
    return nativeSendMuteRadioResponse(status, radioId, muted);
  }

  @Override
  public int sendRadioSourceResponse(int status, boolean radioSourceEnabled) {
    return nativeSendRadioSourceResponse(status, radioSourceEnabled);
  }

  @Override
  public int sendActiveRadioResponse(int status, int radioId, RadioStationInfo stationInfo) {
    return nativeSendActiveRadioNotification(status, radioId, stationInfo);
  }

  @Override
  public int sendProgramListResponse(
      int status, int radioId, boolean done, List<RadioStationInfo> programList) {
    return nativeSendGetProgramListResponse(
        status, radioId, done, programList.toArray(new RadioStationInfo[0]));
  }

  @Override
  public int sendTrafficUpdateResponse(
      int status, int radioId, List<TrafficIncident> trafficUpdate) {
    return nativeSendGetTrafficUpdateResponse(
        status, radioId, trafficUpdate.toArray(new TrafficIncident[0]));
  }

  @Override
  public int sendChannelSpacingResponse(int status, int radioId, int channelSpacing) {
    return nativeSendConfigureChannelSpacingResponse(status, radioId, channelSpacing);
  }

  @Override
  public int sendStationPresetsResponse(List<StationPresetList> stationPresetLists) {
    return nativeSendGetStationPresetsResponse(
        stationPresetLists.toArray(new StationPresetList[0]));
  }
}
