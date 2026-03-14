package com.google.android.projection.protocol;

/** Java perspective of the {@code IRadioCallbacks} native interface. */
/* package private */ interface RadioCallbacks extends NativeCallback {
  Radio.RadioState onGetCurrentRadioState();

  int onTuneToStationRequest(int radioId, int channel, int subChannel);

  int onStepChannelRequest(int radioId, boolean up, boolean skipSubChannel);

  int onSeekStationRequest(int radioId, boolean up, boolean skipSubChannel);

  int onScanStationsRequest(int radioId, boolean start, boolean up, boolean skipSubChannel);

  int onCancelRadioOperationsRequest(int radioId);

  int onConfigureChannelSpacingRequest(int radioId, int channelSpacing);

  int onMuteRadioRequest(int radioId, boolean mute);

  int onRadioSourceRequest();

  int onSelectActiveRadioRequest(int radioId);

  int onGetTrafficUpdateRequest(int radioId);

  int onGetProgramListRequest(int radioId);
}
