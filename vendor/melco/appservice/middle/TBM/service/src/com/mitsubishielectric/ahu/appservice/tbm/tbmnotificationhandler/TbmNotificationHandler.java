/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IArchitectureProvider;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.AudioRequestProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.IAudioRequestProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.BubFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.CallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge.ConciergeProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge.IConciergeProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory.CmdReceiverPair;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory.CpuReceiverFactory;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory.ICpuReceiverFactory;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx.DataTxProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx.IDataTxProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.GpsFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.ILteStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.LteStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection.INetConnectionProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection.NetConnectionProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.ProvisioningProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.SignalStrengthProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.SosCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.SosFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.SystemFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.IWiFiDeviceListChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.WiFiDeviceListProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.IWifiErrorProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.WifiErrorProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.WiFiFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.WiFiSsidNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.WiFiStatusProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

public final class TbmNotificationHandler implements IInternalVcpuSubscription {

    private final CallStateProcessor mCallStateProcessor;
    private final SosCallStateProcessor mSosCallStateProcessor = new SosCallStateProcessor();
    private final NetConnectionProcessor mNetConnectionProcessor = new NetConnectionProcessor();
    private final WiFiStatusProcessor mWiFiStatusProcessor = new WiFiStatusProcessor();
    private final LteStatusProcessor mLteStatusProcessor = new LteStatusProcessor();
    private final DataTxProcessor mDataTxProcessor = new DataTxProcessor();
    private final ProvisioningProcessor mProvisioningProcessor = new ProvisioningProcessor();
    private final ConciergeProcessor mConciergeProcessor = new ConciergeProcessor();
    private final WiFiFailProcessor mWiFiFailProcessor = new WiFiFailProcessor();
    private final BubFailProcessor mBubFailProcessor = new BubFailProcessor();
    private final GpsFailProcessor mGpsFailProcessor = new GpsFailProcessor();
    private final SosFailProcessor mSosFailProcessor = new SosFailProcessor();
    private final SystemFailProcessor mSystemFailProcessor = new SystemFailProcessor();
    private final SignalStrengthProcessor mSignalStrengthProcessor = new SignalStrengthProcessor();
    private final WiFiDeviceListProcessor mWiFiDeviceListProcessor = new WiFiDeviceListProcessor();
    private final WiFiSsidNotificationProcessor mWiFiSsidNotificationProcessor =
            new WiFiSsidNotificationProcessor();
    private final AudioRequestProcessor mAudioRequestProcessor = new AudioRequestProcessor();
    private final IWifiErrorProcessor mWifiErrorProcessor = new WifiErrorProcessor();

    private final HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> mCpuReceivers =
            new HashMap<>();

    public TbmNotificationHandler(IArchitectureProvider architectureProvider) {
        CpuReceiverFactory factoryUnit = new CpuReceiverFactory(architectureProvider);
        ICpuReceiverFactory factory = Objects.requireNonNull(factoryUnit.getCpuReceiverFactory(),
                "TBM. TbmNotificationHandler. Not supported architecture: "
                        + architectureProvider.getArchitecture().name()
                        + ". TBM Service Terminating.");
        mCallStateProcessor = new CallStateProcessor(architectureProvider.getArchitecture());
        buildCpuReceivers(factory);
    }

    public ICallStateProcessor getCallStateProcessor() {
        return mCallStateProcessor;
    }

    public HashMap<CpuCommand, LinkedHashSet<ICpuNotificationReceiver>> getCpuReceivers() {
        return mCpuReceivers;
    }

    private void buildCpuReceivers(ICpuReceiverFactory factory) {
        addAllReceivers(factory.createCallStateReceiver(mCallStateProcessor));
        addReceiver(factory.createIVAStatusReceiver(mCallStateProcessor));
        addReceiver(factory.createSosCallStateReceiver(mSosCallStateProcessor));
        addReceiver(factory.createWiFiStatusReceiver(mWiFiStatusProcessor));
        addReceiver(factory.createLteStatusReceiver(mLteStatusProcessor));
        addReceiver(factory.createProvisioningReceiver(mProvisioningProcessor));
        addReceiver(factory.createWiFiFailReceiver(mWiFiFailProcessor));
        addReceiver(factory.createBubFailReceiver(mBubFailProcessor));
        addReceiver(factory.createGpsFailReceiver(mGpsFailProcessor));
        addReceiver(factory.createSosFailReceiver(mSosFailProcessor));
        addReceiver(factory.createSystemFailReceiver(mSystemFailProcessor));
        addReceiver(factory.createSignalStrengthReceiver(mSignalStrengthProcessor));
        addReceiver(factory.createWiFiDeviceListChangeReceiver(mWiFiDeviceListProcessor));
        addReceiver(factory.createWiFiSSIDReceiver(mWiFiSsidNotificationProcessor));
        addReceiver(factory.createAudioRequestReceiver(mAudioRequestProcessor));
        addReceiver(factory.createWifiErrorReceiver(mWifiErrorProcessor));
    }

    private void addReceiver(CmdReceiverPair in) {
        if (in != null) {
            putReceiverToMap(in);
        }
    }

    private void addAllReceivers(List<CmdReceiverPair> pairs) {
        pairs.forEach(this::putReceiverToMap);
    }

    private void putReceiverToMap(CmdReceiverPair pair) {
        if (!mCpuReceivers.containsKey(pair.getCmd())) {
            mCpuReceivers.put(pair.getCmd(), new LinkedHashSet<>());
        }
        mCpuReceivers.get(pair.getCmd()).add(pair.getReceiver());
    }

    @Override
    public void subscribeCallState(ICallStateProcessorListener listener) {
        mCallStateProcessor.subscribe(listener);
    }

    @Override
    public void subscribeSosCallState(ISosCallStateProcessorListener listener) {
        mSosCallStateProcessor.subscribe(listener);
    }

    @Override
    public void subscribeNetConnection(INetConnectionProcessorListener listener) {
        mNetConnectionProcessor.subscribe(listener);
    }

    @Override
    public void subscribeWifiStatus(IWiFiStatusProcessorListener listener) {
        mWiFiStatusProcessor.subscribe(listener);
    }

    @Override
    public void subscribeLteStatus(ILteStatusProcessorListener listener) {
        mLteStatusProcessor.subscribe(listener);
    }

    @Override
    public void subscribeDataTx(IDataTxProcessorListener listener) {
        mDataTxProcessor.subscribe(listener);
    }

    @Override
    public void subscribeProvisioning(IProvisioningProcessorListener listener) {
        mProvisioningProcessor.subscribe(listener);
    }

    @Override
    public void subscribeConcierge(IConciergeProcessorListener listener) {
        mConciergeProcessor.subscribe(listener);
    }

    @Override
    public void subscribeWiFiFail(IWiFiFailProcessorListener listener) {
        mWiFiFailProcessor.subscribe(listener);
    }

    @Override
    public void subscribeBubFail(IBubFailProcessorListener listener) {
        mBubFailProcessor.subscribe(listener);
    }

    @Override
    public void subscribeGpsFail(IGpsFailProcessorListener listener) {
        mGpsFailProcessor.subscribe(listener);
    }

    @Override
    public void subscribeSosFail(ISosFailProcessorListener listener) {
        mSosFailProcessor.subscribe(listener);
    }

    @Override
    public void subscribeSystemFail(ISystemFailProcessorListener listener) {
        mSystemFailProcessor.subscribe(listener);
    }

    @Override
    public void subscribeSignalStrength(ISignalStrengthProcessorListener listener) {
        mSignalStrengthProcessor.subscribe(listener);
    }

    @Override
    public void subscribeWiFiDeviceListChange(IWiFiDeviceListChangeListener listener) {
        mWiFiDeviceListProcessor.subscribe(listener);
    }

    @Override
    public void subscribeWifiSsid(IWiFiSsidChangeListener listener) {
        mWiFiSsidNotificationProcessor.subscribe(listener);
    }

    @Override
    public void subscribeAudioRequest(IAudioRequestProcessorListener listener) {
        mAudioRequestProcessor.subscribe(listener);
    }
}
