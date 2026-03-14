/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.TbmEnvironment;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.junit.Test;

import java.util.function.Function;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class REF_10237_10836_WifiConnectedNotificationTest extends TbmEnvironment {

    private static final String[] DEVICE_NAMES = new String[]{"name0", "name1", "name2"};

    @Override
    public void setExternalInteractions() throws RemoteException {
        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        when(mVehicleConfigServiceReader.getByte(eq("PNET_PROXI_USB_CONNECTION_PRESENCE"), any()))
                .thenAnswer(invocation -> {
                    VCByte result = invocation.getArgument(1);
                    result.value = 1;
                    return ERR_SUCCESS;
                });
        setUpNotificationHandler();
    }

    @Test
    public void testWifiConnectedNotification() throws RemoteException {
        waitNotifyStartComplete();
        testEmptyDeviceList(new CpuCommand(0x40, 0x86, new byte[]{0x07}));
        testNonEmptyDeviceList(
                REF_10237_10836_WifiConnectedNotificationTest::getAtlMiPNetNewDeviceCommand,
                new CpuCommand(0x40, 0x86, new byte[]{0x06}));

        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        testEmptyDeviceList(new CpuCommand(0x40, 0x86, new byte[]{0x07}));
        testNonEmptyDeviceList(
                REF_10237_10836_WifiConnectedNotificationTest::getAtlMiPNetNewDeviceCommand,
                new CpuCommand(0x40, 0x86, new byte[]{0x06}));

        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        testEmptyDeviceList(new CpuCommand(0x40, 0x93, new byte[54]));
        testNonEmptyDeviceList(
                REF_10237_10836_WifiConnectedNotificationTest::getAtlHiNewDeviceCommand,
                new CpuCommand(0x40, 0x93, new byte[54]));
    }

    private void testNonEmptyDeviceList(Function<String, CpuCommand> newDeviceFactory,
            CpuCommand deviceListEnd) throws RemoteException {

        ITbmService tbmService = getTbmService();
        IFcaDeviceListChange deviceListChangeListener = mock(IFcaDeviceListChange.class);
        tbmService.registerDeviceListChange(deviceListChangeListener);

        for (String name : DEVICE_NAMES) {
            CpuCommand command = newDeviceFactory.apply(name);
            mTbmNotificationHandler.onReceiveCmd(command);
        }
        mTbmNotificationHandler.onReceiveCmd(deviceListEnd);
        verify(deviceListChangeListener).onDeviceListChanged(eq(DEVICE_NAMES));
        assertArrayEquals(DEVICE_NAMES, tbmService.getWifiConnectedDeviceList());
    }

    private void testEmptyDeviceList(CpuCommand emptyDeviceList) throws RemoteException {
        ITbmService tbmService = getTbmService();
        IFcaDeviceListChange deviceListChangeListener = mock(IFcaDeviceListChange.class);
        tbmService.registerDeviceListChange(deviceListChangeListener);

        mTbmNotificationHandler.onReceiveCmd(emptyDeviceList);
        verify(deviceListChangeListener).onDeviceListChanged(eq(new String[0]));
        assertArrayEquals(new String[0], tbmService.getWifiConnectedDeviceList());
    }

    private static CpuCommand getAtlMiPNetNewDeviceCommand(String name) {
        CpuCommand command = new CpuCommand(
                0x40, 0x86, new byte[name.length() + 1]);
        command.data[0] = 0x05;
        System.arraycopy(name.getBytes(), 0, command.data, 1, name.length());
        return command;
    }

    private static CpuCommand getAtlHiNewDeviceCommand(String name) {
        CpuCommand command = new CpuCommand(0x40, 0x93, new byte[54]);
        System.arraycopy(name.getBytes(), 0, command.data, 0, name.length());
        return command;
    }

}
