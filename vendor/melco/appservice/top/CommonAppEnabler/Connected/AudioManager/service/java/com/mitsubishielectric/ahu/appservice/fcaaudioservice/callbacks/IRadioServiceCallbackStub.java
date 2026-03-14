/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.callbacks;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

public class IRadioServiceCallbackStub extends IRadioServiceCallback.Stub {
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {}

    @Override
    public void onWaveBandChanged(StationInfo stationInfo) {}

    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {}

    @Override
    public void onTuneComplete(StationInfo stationInfo) {}

    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {}

    @Override
    public void onTuneScanContinue(StationInfo stationInfo) {}

    @Override
    public void onMetaDataChanged(MetaInfo metaInfo) {}

    @Override
    public void onUpdateStationList(int listSize) {}

    @Override
    public void onNotifyScanProgress(int progress) {}

    @Override
    public void onRequestStationListComplete(int result) {}

    @Override
    public void onTunerInitialize() {}

    @Override
    public void onPresetChanged(int band, int index, PresetInfo presetInfo) {}

    @Override
    public void onNotifyRequestStationList(int startIndex,
            List<StationInfo> stationList) {}

    @Override
    public void onFailedServiceFollowing() {}

    @Override
    public void onRequestScanStationListComplete(int result, int listSize) {}

    @Override
    public void onUpdateStationListItem(int index, StationInfo stationInfo) {}

    @Override
    public void onRadioActiveChanged(boolean radioActive) {}

    @Override
    public void onAudioStateChanged(int audioState) {}

    @Override
    public void onRequestScanStationListCancel() {}

    @Override
    public void onRadioDisconnected() {}

    @Override
    public void onPhoneCallStateChanged(boolean callState) {}

    @Override
    public void onRadioPersonalAccountReady() {}

    @Override
    public void onCurrentEpgChanged(int reason, StationIdInfo serviceId, List<EpgInfo> epgs) {}

    @Override
    public void onTimeFormatChanged(int timeFormat) {}

    @Override
    public void onAFStatusChanged(int afStatus) {}

    @Override
    public void notifyKeySensePopupStatus(int keySenseStatus) {}
}
