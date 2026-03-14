/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifidevicelist;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.ATL_HI;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class AtlHiWiFiDeviceListReceiverTest {

    private static final String[] EMPTY_ARRAY = new String[0];
    private static final int CMD_DATA_LENGTH = 54;
    private static final int MAX_DEVICE_NAME_LENGTH = 32;

    private final MockWifiDeviceListProcessor mProcessor = new MockWifiDeviceListProcessor();
    private final ICpuCommandValidator mValidator = CommandValidatorBuilder.getValidator(ATL_HI);
    private final AtlHiWiFiDeviceListReceiver mDeviceListReceiver =
            new AtlHiWiFiDeviceListReceiver(mProcessor, mValidator);

    @Test
    public void testWifiDeviceListNotificationInvalidCpuCommand() {
        CpuCommand invalidCmdId = new CpuCommand(0x42, 0x42, new byte[CMD_DATA_LENGTH]);
        CpuCommand invalidSubCmdId = new CpuCommand(0x40, 0x42, new byte[CMD_DATA_LENGTH]);
        CpuCommand nullCmdData = new CpuCommand(0x40, 0x93, null);
        CpuCommand invalidCmdDataLength = new CpuCommand(0x40, 0x93, new byte[2]);

        mDeviceListReceiver.onCpuCommand(invalidCmdId);
        Assert.assertArrayEquals(EMPTY_ARRAY, mProcessor.getNotifiedDeviceList());

        mDeviceListReceiver.onCpuCommand(invalidSubCmdId);
        Assert.assertArrayEquals(EMPTY_ARRAY, mProcessor.getNotifiedDeviceList());

        mDeviceListReceiver.onCpuCommand(nullCmdData);
        Assert.assertArrayEquals(EMPTY_ARRAY, mProcessor.getNotifiedDeviceList());

        mDeviceListReceiver.onCpuCommand(invalidCmdDataLength);
        Assert.assertArrayEquals(EMPTY_ARRAY, mProcessor.getNotifiedDeviceList());
    }

    @Test
    public void testWifiDeviceListNotificationNullCmd() {
        mDeviceListReceiver.onCpuCommand(null);
        Assert.assertArrayEquals(EMPTY_ARRAY, mProcessor.getNotifiedDeviceList());
    }

    @Test
    public void testWifiDeviceListNotificationCorrectCpuCommands() {
        CpuCommand command = new CpuCommand(0x40, 0x93, getNullDeviceList());
        mDeviceListReceiver.onCpuCommand(command);
        Assert.assertArrayEquals(EMPTY_ARRAY, mProcessor.getNotifiedDeviceList());

        String[] devices = new String[] { "device0", "device1", "device2" };
        List<byte[]> deviceListData = convertDeviceListToBinary(devices);
        for (byte[] payload : deviceListData) {
            command.data = payload;
            mDeviceListReceiver.onCpuCommand(command);
        }

        // spam with cyclic EOL
        byte[] data = new byte[CMD_DATA_LENGTH];
        CpuCommand endOfList = new CpuCommand(0x40, 0x93, data);
        mDeviceListReceiver.onCpuCommand(endOfList);
        mDeviceListReceiver.onCpuCommand(endOfList);
        mDeviceListReceiver.onCpuCommand(endOfList);
        mDeviceListReceiver.onCpuCommand(endOfList);

        String[] notifiedDeviceList = mProcessor.getNotifiedDeviceList();
        Assert.assertEquals(3, notifiedDeviceList.length);
        Assert.assertArrayEquals(devices, notifiedDeviceList);
    }

    @Test
    public void testWifiDeviceNotificationListSizeIsBiggerThanAllowed() {
        CpuCommand command = new CpuCommand(0x40, 0x93, null);
        String[] devices = new String[] { "device0", "device1", "device2", "device3",
                "device4", "device5", "device6", "device7",
                "device8", "device9", "device10", "device11" };
        List<byte[]> deviceListData = convertDeviceListToBinary(devices);
        for (byte[] payload : deviceListData) {
            command.data = payload;
            mDeviceListReceiver.onCpuCommand(command);
        }

        // spam with cyclic EOL
        byte[] data = new byte[CMD_DATA_LENGTH];
        CpuCommand endOfList = new CpuCommand(0x40, 0x93, data);
        mDeviceListReceiver.onCpuCommand(endOfList);
        mDeviceListReceiver.onCpuCommand(endOfList);
        mDeviceListReceiver.onCpuCommand(endOfList);
        mDeviceListReceiver.onCpuCommand(endOfList);

        String[] notifiedDeviceList = mProcessor.getNotifiedDeviceList();
        Assert.assertEquals(8, notifiedDeviceList.length);
        Assert.assertEquals("device0", notifiedDeviceList[0]);
        Assert.assertEquals("device7", notifiedDeviceList[7]);
    }

    private static class MockWifiDeviceListProcessor implements IWiFiDeviceListProcessor {

        private String[] mNotifiedDeviceList = new String[0];

        @Override
        public void onDeviceListNotification(String[] deviceList) {
            mNotifiedDeviceList = deviceList.clone();
        }

        String[] getNotifiedDeviceList() {
            return mNotifiedDeviceList;
        }
    }

    private byte[] getNullDeviceList() {
        byte[] data = new byte[CMD_DATA_LENGTH];
        for (int i = 0; i < MAX_DEVICE_NAME_LENGTH; i++) {
            data[i] = 0x1;
        }
        return data;
    }

    private List<byte[]> convertDeviceListToBinary(String[] deviceList) {
        List<byte[]> result = new ArrayList<>();
        for (String device : deviceList) {
            byte[] payload = new byte[CMD_DATA_LENGTH];
            System.arraycopy(device.getBytes(), 0, payload, 0, device.length());
            result.add(payload);
        }
        if (result.isEmpty()) {
            result.add(getNullDeviceList());
        } else {
            result.add(new byte[CMD_DATA_LENGTH]);
        }
        return result;
    }
}
