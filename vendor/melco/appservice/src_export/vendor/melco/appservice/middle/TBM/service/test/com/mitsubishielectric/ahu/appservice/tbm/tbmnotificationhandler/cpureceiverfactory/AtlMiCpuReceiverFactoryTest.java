/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.cpureceiverfactory;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.notNull;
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
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.AtlMiAudioRequestReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.audiorequest.IAudioRequestProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.AtlMiBubFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.AtlMiCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge.IConciergeProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx.IDataTxProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.AtlMiGpsFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.IIvaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.AtlMiLteStatusReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.ILteStatusProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection.INetConnectionProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.AtlMiProvisioningReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.AtlMiSignalStrengthReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.AtlMiSosCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.AtlMiSosFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.AtlMiSystemFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.AtlMiWiFiDeviceListReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist.IWiFiDeviceListProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.AtlMiWiFiFailReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.WiFiSSIDNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.AltMiWiFiStatusReceiver;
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
public class AtlMiCpuReceiverFactoryTest {
    private AtlMiCpuReceiverFactory mAtlMiCpuReceiverFactory;
    private byte[] someDataStatusTbmSubCmd = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};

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

    @Before
    public void TestInit() {
        mAtlMiCpuReceiverFactory = new AtlMiCpuReceiverFactory();
    }

    /**
     * Verifies that createCallStateReceiver() creates AtlMiCallStateReceiver correctly,
     * binds the one to correct command and AtlMiCallStateReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateCallStateReceiverTest() {
        // Arrangements
        List<CmdReceiverPair> receiver = mAtlMiCpuReceiverFactory
                .createCallStateReceiver(mICallStateProcessorMock);
        CmdReceiverPair pair = receiver.iterator().next();
        CpuCommand cmd = pair.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        pair.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mICallStateProcessorMock, times(1))
                .onCallState(any(ECallType.class), any(ECallStatus.class));
    }

    /**
     * Verifies that createCallStateReceiver() creates the receiver which is
     * the instance of AtlMiCallStateReceiver.
     */
    @Test
    public void CallStateReceiverIsInstanceOfAtlMiCallStateReceiverTest() {
        // Arrangements
        List<CmdReceiverPair> receiver = mAtlMiCpuReceiverFactory
                .createCallStateReceiver(mICallStateProcessorMock);
        ICpuNotificationReceiver recv = receiver.iterator().next().getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiCallStateReceiver);
    }

    /**
     * Verifies that createSosCallTypeReceiver() creates AtlMiSosCallTypeReceiver correctly,
     * binds the one to correct command and AtlMiSosCallTypeReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateSosCallTypeReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createSosCallStateReceiver(mISosCallStateProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mISosCallStateProcessorMock, times(1))
                .onSosCallState(any(SOSCallType.class), any(SOSCallStatus.class));
    }

    /**
     * Verifies that createSosCallTypeReceiver() creates the receiver which is
     * the instance of AtlMiSosCallTypeReceiver.
     */
    @Test
    public void SosCallTypeReceiverIsInstanceOfAtlMiSosCallTypeReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createSosCallStateReceiver(mISosCallStateProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiSosCallStateReceiver);
    }

    /**
     * Verifies that createNetConnectionReceiver() does not create any receiver.
     */
    @Test
    public void CreateNetConnectionReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createNetConnectionReceiver(mINetConnectionProcessorMock);

        // Verification
        Assert.assertTrue(receiver == null);
    }

    /**
     * Verifies that createWiFiStatusReceiver() creates AltMiWiFiStatusReceiver correctly,
     * binds the one to correct command and AltMiWiFiStatusReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateWiFiStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createWiFiStatusReceiver(mIWiFiStatusProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIWiFiStatusProcessorMock, times(1))
                .onWiFiStatus(any(EWifiStatus.class));
    }

    /**
     * Verifies that createWiFiStatusReceiver() creates the receiver which is
     * the instance of AltMiWiFiStatusReceiver.
     */
    @Test
    public void WiFiStatusReceiverIsInstanceOfAltMiWiFiStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createWiFiStatusReceiver(mIWiFiStatusProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AltMiWiFiStatusReceiver);
    }

    /**
     * Verifies that createWiFiSSIDReceiver() creates WiFiSSIDNotificationReceiver correctly,
     * binds the one to correct command and WiFiSSIDNotificationReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateWiFiSSIDReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createWiFiSSIDReceiver(mIWiFiSsidNotificationProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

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
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createWiFiSSIDReceiver(mIWiFiSsidNotificationProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof WiFiSSIDNotificationReceiver);
    }

    /**
     * Verifies that createLteStatusReceiver() creates AtlMiLteStatusReceiver correctly,
     * binds the one to correct command and AtlMiLteStatusReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateLteStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createLteStatusReceiver(mILteStatusProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mILteStatusProcessorMock, times(1))
                .onLteStatus(any(ELTEStatus.class));
    }

    /**
     * Verifies that createLteStatusReceiver() creates the receiver which is
     * the instance of AtlMiLteStatusReceiver.
     */
    @Test
    public void LteStatusReceiverIsInstanceOfAtlMiLteStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createLteStatusReceiver(mILteStatusProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiLteStatusReceiver);
    }

    /**
     * Verifies that createDataTxReceiver() does not create any receiver.
     */
    @Test
    public void CreateDataTxReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createDataTxReceiver(mIDataTxProcessorMock);

        // Verification
        Assert.assertTrue(receiver == null);
    }

    /**
     * Verifies that createProvisioningReceiver() creates AtlMiProvisioningReceiver correctly,
     * binds the one to correct command and AtlMiProvisioningReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateProvisioningReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createProvisioningReceiver(mIProvisioningProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIProvisioningProcessorMock, times(1))
                .onProvisioning(anyBoolean(), any(ECallType.class));
    }

    /**
     * Verifies that createProvisioningReceiver() creates the receiver which is
     * the instance of AtlMiProvisioningReceiver.
     */
    @Test
    public void ProvisioningReceiverIsInstanceOfAtlMiProvisioningReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createProvisioningReceiver(mIProvisioningProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiProvisioningReceiver);
    }

    /**
     * Verifies that createConciergeReceiver() does not create any receiver.
     */
    @Test
    public void CreateConciergeReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createConciergeReceiver(mIConciergeProcessorMock);

        // Verification
        Assert.assertTrue(receiver == null);
    }

    /**
     * Verifies that createWiFiFailReceiver() creates AtlMiWiFiFailReceiver correctly,
     * binds the one to correct command and AtlMiWiFiFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateWiFiFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createWiFiFailReceiver(mIWiFiFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIWiFiFailProcessorMock, times(1))
                .onWiFiFail(any(EFailStatus.class));
    }

    /**
     * Verifies that createWiFiFailReceiver() creates the receiver which is
     * the instance of AtlMiWiFiFailReceiver.
     */
    @Test
    public void WiFiFailReceiverIsInstanceOfAtlMiWiFiFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createWiFiFailReceiver(mIWiFiFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiWiFiFailReceiver);
    }

    /**
     * Verifies that createBubFailReceiver() creates AtlMiBubFailReceiver correctly,
     * binds the one to correct command and AtlMiBubFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateBubFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createBubFailReceiver(mIBubFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIBubFailProcessorMock, times(1))
                .onBubFail(any(EBUBFailStatus.class));
    }

    /**
     * Verifies that createBubFailReceiver() creates the receiver which is
     * the instance of AtlMiBubFailReceiver.
     */
    @Test
    public void BubFailReceiverIsInstanceOfAtlMiBubFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createBubFailReceiver(mIBubFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiBubFailReceiver);
    }

    /**
     * Verifies that createGpsFailReceiver() creates AtlMiGpsFailReceiver correctly,
     * binds the one to correct command and AtlMiGpsFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateGpsFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createGpsFailReceiver(mIGpsFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIGpsFailProcessorMock, times(1))
                .onGpsFail(any(EFailStatus.class));
    }

    /**
     * Verifies that createGpsFailReceiver() creates the receiver which is
     * the instance of AtlMiGpsFailReceiver.
     */
    @Test
    public void GpsFailReceiverIsInstanceOfAtlMiGpsFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createGpsFailReceiver(mIGpsFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiGpsFailReceiver);
    }

    /**
     * Verifies that createSosFailReceiver() creates AtlMiSosFailReceiver correctly,
     * binds the one to correct command and AtlMiSosFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateSosFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createSosFailReceiver(mISosFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mISosFailProcessorMock, times(1))
                .onSosFail(any(EFailStatus.class));
    }

    /**
     * Verifies that createSosFailReceiver() creates the receiver which is
     * the instance of AtlMiSosFailReceiver.
     */
    @Test
    public void SosFailReceiverIsInstanceOfAtlMiSosFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createSosFailReceiver(mISosFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiSosFailReceiver);
    }

    /**
     * Verifies that createSystemFailReceiver() creates AtlMiSystemFailReceiver correctly,
     * binds the one to correct command and AtlMiSystemFailReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateSystemFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createSystemFailReceiver(mISystemFailProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mISystemFailProcessorMock, times(1))
                .onSystemFail(any(EFailStatus.class));
    }

    /**
     * Verifies that createSystemFailReceiver() creates the receiver which is
     * the instance of AtlMiSystemFailReceiver.
     */
    @Test
    public void SystemFailReceiverIsInstanceOfAtlMiSystemFailReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createSystemFailReceiver(mISystemFailProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiSystemFailReceiver);
    }

    /**
     * Verifies that createSignalStrengthReceiver() creates AtlMiSignalStrengthReceiver correctly,
     * binds the one to correct command and AtlMiSignalStrengthReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateSignalStrengthReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createSignalStrengthReceiver(mISignalStrengthProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mISignalStrengthProcessorMock, times(1))
                .onSignalStrength(any(ESignalStrength.class));
    }

    /**
     * Verifies that createSignalStrengthReceiver() creates the receiver which is
     * the instance of AtlMiSignalStrengthReceiver.
     */
    @Test
    public void SignalStrengthReceiverIsInstanceOfAtlMiSignalStrengthReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createSignalStrengthReceiver(mISignalStrengthProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiSignalStrengthReceiver);
    }

    /**
     * Verifies that createWiFiDeviceListChangeReceiver()
     * creates AtlMiWiFiDeviceListReceiver correctly,
     * binds the one to correct command
     * and AtlMiWiFiDeviceListReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateWiFiDeviceListChangeReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createWiFiDeviceListChangeReceiver(mIWiFiDeviceListProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        byte[] someData = {0x07,0,0,0,0,0,0,0};
        cmd.data = someData;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIWiFiDeviceListProcessorMock, times(1))
                .onDeviceListNotification((String[])notNull());
    }

    /**
     * Verifies that createWiFiDeviceListChangeReceiver() creates the receiver which is
     * the instance of AtlMiWiFiDeviceListReceiver.
     */
    @Test
    public void WiFiDeviceListChangeReceiverIsInstanceOfAtlMiWiFiDeviceListReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createWiFiDeviceListChangeReceiver(mIWiFiDeviceListProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiWiFiDeviceListReceiver);
    }

    /**
     * Verifies that createAudioRequestReceiver() creates AtlMiAudioRequestReceiver correctly,
     * binds the one to correct command and AtlMiAudioRequestReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateAudioRequestReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createAudioRequestReceiver(mIAudioRequestProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIAudioRequestProcessorMock, times(1))
                .onAudioRequest(anyBoolean());
    }

    /**
     * Verifies that createIVAStatusReceiver() creates AtlMiIVAStatusReceiver correctly,
     * binds the one to correct command and AtlMiIVAStatusReceiver handles the command
     * from VCPU.
     */
    @Test
    public void CreateIVAStatusReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createIVAStatusReceiver(mIvaStatusProcessorMock);
        CpuCommand cmd = receiver.getCmd();
        cmd.data = someDataStatusTbmSubCmd;

        // Action
        receiver.getReceiver().onCpuCommand(cmd);

        // Verification
        Assert.assertTrue(cmd.isValid());
        verify(mIvaStatusProcessorMock, times(1))
                .onIvaStatusChanged(any(ECallType.class));
    }

    /**
     * Verifies that createAudioRequestReceiver() creates the receiver which is
     * the instance of AtlMiAudioRequestReceiver.
     */
    @Test
    public void AudioRequestReceiverIsInstanceOfAtlMiAudioRequestReceiverTest() {
        // Arrangements
        CmdReceiverPair receiver = mAtlMiCpuReceiverFactory
                .createAudioRequestReceiver(mIAudioRequestProcessorMock);
        ICpuNotificationReceiver recv = receiver.getReceiver();

        // Verification
        Assert.assertTrue(recv instanceof AtlMiAudioRequestReceiver);
    }
}
