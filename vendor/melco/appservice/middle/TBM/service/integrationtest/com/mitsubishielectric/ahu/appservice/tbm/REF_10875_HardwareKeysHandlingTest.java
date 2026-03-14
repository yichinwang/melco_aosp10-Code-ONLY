/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.ArgumentMatchers.any;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class REF_10875_HardwareKeysHandlingTest extends TbmEnvironment {

    private final List<KeyPriorityPair> mKeyPriorityPairs = new ArrayList<>();

    @Override
    public void setExternalInteractions() throws Exception {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);
        Mockito.doAnswer(invocation -> {
            mKeyPriorityPairs.add(invocation.getArgument(0));
            return null;
        }).when(mExternalInputKeyService).subscribeKeyPress(
                any(KeyPriorityPair.class),
                any(IExternalInputKeyServiceListener.class));
        setUpNotificationHandler();
    }

    @Test
    public void testHardwareKeysHandling() throws RemoteException {
        waitNotifyStartComplete();
        testHwKeysHandlingWl();
        testHwKeysHandlingHdcc22();
        testHwKeysHandlingHdcc23();
        testHwKeysHandlingDt23();
        testHwKeysHandlingDt24();
        testHwKeysHandlingDt23Hybrid();
        testHwKeysHandlingDT25();
    }

    private void testHwKeysHandlingWl() throws RemoteException {
        restart(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL);
        byte[] payload = new byte[33];
        payload[1] = 9; // Loading
        payload[2] = 1; // E-Call
        CpuCommand command = new CpuCommand(0x40, 0x82, payload);
        mTbmNotificationHandler.onReceiveCmd(command);

        Assert.assertEquals(9, mKeyPriorityPairs.size());
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .allMatch(k -> k.getKeyPrio() == EKeyPriority.PRIORITY_INTERRUPT));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.SEEK_UP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_DOWN));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_ANSWER));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_HANGUP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.MODE_ADVANCE));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.PRESET));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.RIGHT));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.LEFT));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.OK));
    }

    private void testHwKeysHandlingHdcc22() throws RemoteException {
        restart(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22);
        sendLoadingECallPNet();

        Assert.assertEquals(7, mKeyPriorityPairs.size());
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .allMatch(k -> k.getKeyPrio() == EKeyPriority.PRIORITY_INTERRUPT));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.SEEK_UP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_DOWN));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_ANSWER));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_HANGUP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.MODE_ADVANCE));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.VOICE_RECOGNITION));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.PRESET));
    }

    private void testHwKeysHandlingDt23() throws RemoteException {
        restart(EArchitectureType.PNET, EVehicleModel.R1L_DT23, (byte) 0x17);
        sendLoadingECallPNet();

        Assert.assertEquals(7, mKeyPriorityPairs.size());
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .allMatch(k -> k.getKeyPrio() == EKeyPriority.PRIORITY_INTERRUPT));

        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_UP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_DOWN));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.VOICE_RECOGNITION));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_ANSWER));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_HANGUP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.MODE_ADVANCE));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PRESET));
    }

    private void testHwKeysHandlingDt24() throws RemoteException {
        restart(EArchitectureType.PNET, EVehicleModel.R1L_DT23, (byte) 0x18);
        sendLoadingECallPNet();

        Assert.assertEquals(7, mKeyPriorityPairs.size());
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .allMatch(k -> k.getKeyPrio() == EKeyPriority.PRIORITY_INTERRUPT));

        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_UP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_DOWN));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.VOICE_RECOGNITION));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_ANSWER));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_HANGUP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.MODE_ADVANCE));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PRESET));
    }

    private void testHwKeysHandlingDt23Hybrid() throws RemoteException {
        Mockito.when(mFeatureSetService.getIntFeature(
                FeatureSet.FEATURE_UNIQUE_CORE_STEERING_WHEEL.getFeatureId())).thenReturn(1);
        restart(EArchitectureType.PNET, EVehicleModel.R1L_DT23, (byte) 0x17);
        sendLoadingECallPNet();

        Assert.assertEquals(6, mKeyPriorityPairs.size());
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .allMatch(k -> k.getKeyPrio() == EKeyPriority.PRIORITY_INTERRUPT));

        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_UP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_DOWN));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_ANSWER));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_HANGUP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.MODE_ADVANCE));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PRESET));
    }

    private void testHwKeysHandlingHdcc23() throws RemoteException {
        Mockito.when(mFeatureSetService.getIntFeature(
                FeatureSet.FEATURE_UNIQUE_CORE_STEERING_WHEEL.getFeatureId())).thenReturn(0);
        restart(EArchitectureType.PNET, EVehicleModel.R1L_HDCC23, (byte) 0x17);
        sendLoadingECallPNet();

        Assert.assertEquals(6, mKeyPriorityPairs.size());
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .allMatch(k -> k.getKeyPrio() == EKeyPriority.PRIORITY_INTERRUPT));

        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_UP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_DOWN));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.VOICE_RECOGNITION));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.MODE_ADVANCE));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PRESET));
    }

    private void testHwKeysHandlingDT25() throws RemoteException {
        restart(EArchitectureType.ATL_HI, EVehicleModel.R1L_DT25, (byte) 0x19);
        byte[] payload = new byte[33];
        payload[1] = 9; // Loading
        payload[2] = 1; // E-Call
        CpuCommand command = new CpuCommand(0x40, 0x82, payload);
        mTbmNotificationHandler.onReceiveCmd(command);

        Assert.assertEquals(9, mKeyPriorityPairs.size());
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .allMatch(k -> k.getKeyPrio() == EKeyPriority.PRIORITY_INTERRUPT));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.SEEK_UP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.SEEK_DOWN));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_ANSWER));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.PHONE_HANGUP));
        Assert.assertTrue(mKeyPriorityPairs.stream()
                .anyMatch(k -> k.getKeyCode() == EKey.MODE_ADVANCE));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.PRESET));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.RIGHT));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.LEFT));
        Assert.assertTrue(mKeyPriorityPairs.stream().anyMatch(k -> k.getKeyCode() == EKey.OK));
    }

    private void restart(EArchitectureType architecture, EVehicleModel vehicle) {
        restart(architecture, vehicle, (byte) 0x16);
    }

    private void restart(EArchitectureType architecture, EVehicleModel vehicle, byte modelYear) {
        mKeyPriorityPairs.clear();
        restartTbmService(() ->  {
            setVehicle(architecture, vehicle);
            try {
                setModelYear(modelYear);
            } catch (RemoteException e) {
                e.printStackTrace();
                Assert.fail();
            }
        });
        waitNotifyStartComplete();
    }

    private void sendLoadingECallPNet() throws RemoteException {
        byte[] globConPayload = new byte[10];
        globConPayload[1] = 3; // E-Call
        byte[] globCon2Payload = new byte[4];
        globCon2Payload[0] = 9; // Loading
        CpuCommand globConCmd = new CpuCommand(0x40, 0x94, globConPayload);
        CpuCommand globCon2Cmd = new CpuCommand(0x40, 0x95, globCon2Payload);
        mTbmNotificationHandler.onReceiveCmd(globConCmd);
        mTbmNotificationHandler.onReceiveCmd(globCon2Cmd);
    }
}
