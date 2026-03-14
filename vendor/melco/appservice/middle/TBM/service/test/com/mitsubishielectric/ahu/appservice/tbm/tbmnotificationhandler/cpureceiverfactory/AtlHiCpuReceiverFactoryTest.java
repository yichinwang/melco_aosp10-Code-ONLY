/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.AtlHiAudioRequestReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.IAudioRequestProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.AtlHiBubFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.AtlHiCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge.IConciergeProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx.IDataTxProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.AtlHiGpsFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.IIvaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.AtlHiLteStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.ILteStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection.INetConnectionProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.AtlHiProvisioningReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.AtlHiSignalStrengthReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.AtlHiSosCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.AtlHiSosFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.AtlHiSystemFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.AtlHiWiFiDeviceListReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.IWiFiDeviceListProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror.IWifiErrorProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.AtlHiWiFiFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.WiFiSSIDNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.AltHiWiFiStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class AtlHiCpuReceiverFactoryTest {
    private AtlHiCpuReceiverFactory mAtlHiCpuReceiverFactory;
    private byte[] mDummyDataScfd2SubCmd =
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
    private byte[] mDummyDataFd1SubCmd = {0,0};
    private byte[] mDummyDataFd2SubCmd =
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};

    @Mock
    ICallStateProcessor mICallStateProcessorMock;

    @Mock
    ISosCallStateProcessor mISosCallStateProcessorMock;

    @Mock
    INetConnectionProcessor mINetConnectionProcessorMock;

    @Mock
    IWiFiStatusProcessor mIWiFiStatusProcessorMock;

    @Mock
    IWiFiSsidNotificationProcessor mIWiFiSsidNotificationProcessorMock;

    @Mock
    ILteStatusProcessor mILteStatusProcessorMock;

    @Mock
    IDataTxProcessor mIDataTxProcessorMock;

    @Mock
    IProvisioningProcessor mIProvisioningProcessorMock;

    @Mock
    IConciergeProcessor mIConciergeProcessorMock;

    @Mock
    IWiFiFailProcessor mIWiFiFailProcessorMock;

    @Mock
    IBubFailProcessor mIBubFailProcessorMock;

    @Mock
    IGpsFailProcessor mIGpsFailProcessorMock;

    @Mock
    ISosFailProcessor mISosFailProcessorMock;

    @Mock
    ISystemFailProcessor mISystemFailProcessorMock;

    @Mock
    ISignalStrengthProcessor mISignalStrengthProcessorMock;

    @Mock
    IWiFiDeviceListProcessor mIWiFiDeviceListProcessorMock;

    @Mock
    IAudioRequestProcessor mIAudioRequestProcessorMock;

    @Mock
    IIvaStatusProcessor mIvaStatusProcessorMock;

    @Mock
    IWifiErrorProcessor mWifiErrorProcessor;

    @Before
    public void InitTest() {
        mAtlHiCpuReceiverFactory = new AtlHiCpuReceiverFactory();
    }

    /**
     * Verifies that createCallStateReceiver() creates AtlHiCallStateReceiver correctly,
     * binds the one to correct command and AtlHiCallStateReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateCallStateReceiverTest() {
        // Arrangements
        List<CmdReceiverPair> receiver = mAtlHiCpuReceiverFactory
                .createCallStateReceiver(mICallStateProcessorMock);
        CmdReceiverPair pair = receiver.iterator().next();
        CpuCommand cmd = pair.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        pair.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mICallStateProcessorMock, times(1))
                .onCallState(any(ECallType.class), any(ECallStatus.class));
    }

    /**
     * Verifies that createCallStateReceiver() creates the receiver which is
     * the instance of AtlHiCallStateReceiver.
     */
    @Test
    public void CallStateReceiverIsInstanceOfAtlHiCallStateReceiverTest() {
        // Arrangements
        List<CmdReceiverPair> receiver = mAtlHiCpuReceiverFactory
                .createCallStateReceiver(mICallStateProcessorMock);
        ICpuNotificationReceiver recv = receiver.iterator().next().getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiCallStateReceiver);
    }

    /**
     * Verifies that createSosCallTypeReceiver() creates AtlHiSosCallTypeReceiver correctly,
     * binds the one to correct command and AtlHiSosCallTypeReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateSosCallTypeReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createSosCallStateReceiver(mISosCallStateProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataFd1SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mISosCallStateProcessorMock, times(1))
                .onSosCallState(any(SOSCallType.class), any(SOSCallStatus.class));
    }

    /**
     * Verifies that createSosCallTypeReceiver() creates the receiver which is
     * the instance of AtlHiSosCallTypeReceiver.
     */
    @Test
    public void SosCallTypeReceiverIsInstanceOfAtlHiSosCallTypeReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createSosCallStateReceiver(mISosCallStateProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiSosCallStateReceiver);
    }

    /**
     * Verifies that createNetConnectionReceiver() does not create any receiver.
     */
    @Test
    public void CreateNetConnectionReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createNetConnectionReceiver(mINetConnectionProcessorMock);

        // Verification
        Assert.assertTrue(receiver == null);
    }

    /**
     * Verifies that createWiFiStatusReceiver() creates AltHiWiFiStatusReceiver correctly,
     * binds the one to correct command and AltHiWiFiStatusReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateWiFiStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createWiFiStatusReceiver(mIWiFiStatusProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIWiFiStatusProcessorMock, times(1))
                .onWiFiStatus(any(EWifiStatus.class));
    }

    /**
     * Verifies that createWiFiStatusReceiver() creates the receiver which is
     * the instance of AltHiWiFiStatusReceiver.
     */
    @Test
    public void WiFiStatusReceiverIsInstanceOfAltHiWiFiStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createWiFiStatusReceiver(mIWiFiStatusProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AltHiWiFiStatusReceiver);
    }

    /**
     * Verifies that createWiFiSSIDReceiver() creates WiFiSSIDNotificationReceiver correctly,
     * binds the one to correct command and WiFiSSIDNotificationReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateWiFiSSIDReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createWiFiSSIDReceiver(mIWiFiSsidNotificationProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        byte[] dummyData = {0};
        cmd.data = dummyData;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIWiFiSsidNotificationProcessorMock, times(1))
                .onSsidReceive(anyString());
    }

    /**
     * Verifies that createWiFiSSIDReceiver() creates the receiver which is
     * the instance of WiFiSSIDNotificationReceiver.
     */
    @Test
    public void WiFiSSIDReceiverIsInstanceOfWiFiSSIDNotificationReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createWiFiSSIDReceiver(mIWiFiSsidNotificationProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof WiFiSSIDNotificationReceiver);
    }

    /**
     * Verifies that createLteStatusReceiver() creates AtlHiLteStatusReceiver correctly,
     * binds the one to correct command and AtlHiLteStatusReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateLteStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createLteStatusReceiver(mILteStatusProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mILteStatusProcessorMock, times(1))
                .onLteStatus(any(ELTEStatus.class));
    }

    /**
     * Verifies that createLteStatusReceiver() creates the receiver which is
     * the instance of AtlHiLteStatusReceiver.
     */
    @Test
    public void LteStatusReceiverIsInstanceOfAtlHiLteStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createLteStatusReceiver(mILteStatusProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiLteStatusReceiver);
    }

    /**
     * Verifies that createDataTxReceiver() does not create any receiver.
     */
    @Test
    public void CreateDataTxReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createDataTxReceiver(mIDataTxProcessorMock);

        // Verification
        Assert.assertTrue(receiver == null);
    }

    /**
     * Verifies that createProvisioningReceiver() creates AtlHiProvisioningReceiver correctly,
     * binds the one to correct command and AtlHiProvisioningReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateProvisioningReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createProvisioningReceiver(mIProvisioningProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIProvisioningProcessorMock, times(1))
                .onProvisioning(anyBoolean(), any(ECallType.class));
    }

    /**
     * Verifies that createProvisioningReceiver() creates the receiver which is
     * the instance of AtlHiProvisioningReceiver.
     */
    @Test
    public void ProvisioningReceiverIsInstanceOfAtlHiProvisioningReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createProvisioningReceiver(mIProvisioningProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiProvisioningReceiver);
    }

    /**
     * Verifies that createConciergeReceiver() does not create any receiver.
     */
    @Test
    public void CreateConciergeReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createConciergeReceiver(mIConciergeProcessorMock);

        // Verification
        Assert.assertTrue(receiver == null);
    }

    /**
     * Verifies that createWiFiFailReceiver() creates AtlHiWiFiFailReceiver correctly,
     * binds the one to correct command and AtlHiWiFiFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateWiFiFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createWiFiFailReceiver(mIWiFiFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIWiFiFailProcessorMock, times(1))
                .onWiFiFail(any(EFailStatus.class));
    }

    /**
     * Verifies that createWiFiFailReceiver() creates the receiver which is
     * the instance of AtlHiWiFiFailReceiver.
     */
    @Test
    public void WiFiFailReceiverIsInstanceOfAtlHiWiFiFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createWiFiFailReceiver(mIWiFiFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiWiFiFailReceiver);
    }

    /**
     * Verifies that createBubFailReceiver() creates AtlHiBubFailReceiver correctly,
     * binds the one to correct command and AtlHiBubFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateBubFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createBubFailReceiver(mIBubFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIBubFailProcessorMock, times(1))
                .onBubFail(any(EBUBFailStatus.class));
    }

    /**
     * Verifies that createBubFailReceiver() creates the receiver which is
     * the instance of AtlHiBubFailReceiver.
     */
    @Test
    public void BubFailReceiverIsInstanceOfAtlHiBubFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createBubFailReceiver(mIBubFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiBubFailReceiver);
    }

    /**
     * Verifies that createGpsFailReceiver() creates AtlHiGpsFailReceiver correctly,
     * binds the one to correct command and AtlHiGpsFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateGpsFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createGpsFailReceiver(mIGpsFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIGpsFailProcessorMock, times(1))
                .onGpsFail(any(EFailStatus.class));
    }

    /**
     * Verifies that createGpsFailReceiver() creates the receiver which is
     * the instance of AtlHiGpsFailReceiver.
     */
    @Test
    public void GpsFailReceiverIsInstanceOfAtlHiGpsFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createGpsFailReceiver(mIGpsFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiGpsFailReceiver);
    }

    /**
     * Verifies that createSosFailReceiver() creates AtlHiSosFailReceiver correctly,
     * binds the one to correct command and AtlHiSosFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateSosFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createSosFailReceiver(mISosFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mISosFailProcessorMock, times(1))
                .onSosFail(any(EFailStatus.class));
    }

    /**
     * Verifies that createSosFailReceiver() creates the receiver which is
     * the instance of AtlHiSosFailReceiver.
     */
    @Test
    public void SosFailReceiverIsInstanceOfAtlHiSosFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createSosFailReceiver(mISosFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiSosFailReceiver);
    }

    /**
     * Verifies that createSystemFailReceiver() creates AtlHiSystemFailReceiver correctly,
     * binds the one to correct command and AtlHiSystemFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateSystemFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createSystemFailReceiver(mISystemFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mISystemFailProcessorMock, times(1))
                .onSystemFail(any(EFailStatus.class));
    }

    /**
     * Verifies that createSystemFailReceiver() creates the receiver which is
     * the instance of AtlHiSystemFailReceiver.
     */
    @Test
    public void SystemFailReceiverIsInstanceOfAtlHiSystemFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createSystemFailReceiver(mISystemFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiSystemFailReceiver);
    }

    /**
     * Verifies that createSignalStrengthReceiver() creates AtlHiSignalStrengthReceiver correctly,
     * binds the one to correct command and AtlHiSignalStrengthReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateSignalStrengthReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createSignalStrengthReceiver(mISignalStrengthProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataScfd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mISignalStrengthProcessorMock, times(1))
                .onSignalStrength(any(ESignalStrength.class));
    }

    /**
     * Verifies that createSignalStrengthReceiver() creates the receiver which is
     * the instance of AtlHiSignalStrengthReceiver.
     */
    @Test
    public void SignalStrengthReceiverIsInstanceOfAtlHiSignalStrengthReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createSignalStrengthReceiver(mISignalStrengthProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiSignalStrengthReceiver);
    }

    /**
     * Verifies that createWiFiDeviceListChangeReceiver() creates the receiver which is
     * the instance of AtlHiWiFiDeviceListReceiver.
     */
    @Test
    public void CreateWiFiDeviceListChangeReceiverIsInstanceOfAtlHiWiFiDeviceListReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createWiFiDeviceListChangeReceiver(mIWiFiDeviceListProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiWiFiDeviceListReceiver);
    }

    /**
     * Verifies that createAudioRequestReceiver() creates AtlHiAudioRequestReceiver correctly,
     * binds the one to correct command and AtlHiAudioRequestReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateAudioRequestReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createAudioRequestReceiver(mIAudioRequestProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataFd2SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIAudioRequestProcessorMock, times(1))
                .onAudioRequest(anyBoolean());
    }

    /**
     * Verifies that createIVAStatusReceiver() creates AtlHiIVAStatusReceiver correctly,
     * binds the one to correct command and AtlHiIVAStatusReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateIVAStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createIVAStatusReceiver(mIvaStatusProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = mDummyDataFd1SubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIvaStatusProcessorMock, times(1))
                .onIvaStatusChanged(any(ECallType.class));
    }


    /**
     * Verifies that createAudioRequestReceiver() creates the receiver which is
     * the instance of AtlHiAudioRequestReceiver.
     */
    @Test
    public void AudioRequestReceiverIsInstanceOfAtlHiAudioRequestReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createAudioRequestReceiver(mIAudioRequestProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlHiAudioRequestReceiver);
    }

    @Test
    public void testCreateWifiErrorReceiver() {
        CmdReceiverPair receiver = mAtlHiCpuReceiverFactory
                .createWifiErrorReceiver(mWifiErrorProcessor);
        CpuCommand command = receiver.getCmd();
        Assert.assertEquals(0x40, command.cmd);
        Assert.assertEquals(0x92, command.subCmd);
    }
}
