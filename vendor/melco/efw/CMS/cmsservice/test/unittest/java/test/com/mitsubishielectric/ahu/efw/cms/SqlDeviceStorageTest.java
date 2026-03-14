/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.cms;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.util.Pair;

import com.mitsubishielectric.ahu.efw.cms.database.DataBaseUtils;
import com.mitsubishielectric.ahu.efw.cms.database.SqlDeviceStorage;

import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockSqlDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.*;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.*;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;

import java.util.*;

public class SqlDeviceStorageTest extends BaseLogCompareTest {

    private static final String EXCEPTION_MESSAGE = "TestException";
    private MockSqlDeviceStorage mStorage;

    public void testClose() {
        SqlDeviceStorage storage = Mockito.spy(new SqlDeviceStorage());
        storage.close();
        Mockito.verify(storage, times(1)).close();
    }

    public void testSaveDevicesList() {
        List<DeviceInformation> listToSave = createListDevicesForSave();
        mStorage.save(listToSave);
        checkSaveResults();
    }

    public void testSaveOneDevice() {
        DeviceInformation info = createDeviceForSave();
        mStorage.save(info);
        checkSaveResults();
    }

    public void testSaveOneDeviceWithException() {
        Mockito.doAnswer(i -> {
            throw new SQLiteException(EXCEPTION_MESSAGE);
        }).when(mStorage.getDatabase()).setTransactionSuccessful();
        DeviceInformation info = getService().createDevice();

        try {
            mStorage.save(info);
        } catch (SQLiteException e) {
            assertThat(e.getMessage(), is(EXCEPTION_MESSAGE));
        }
        checkInvocations();
    }

    public void testSaveDeviceListWithException() {
        Mockito.doAnswer(i -> {
            throw new SQLiteException(EXCEPTION_MESSAGE);
        }).when(mStorage.getDatabase()).setTransactionSuccessful();

        List<DeviceInformation> listToSave = createListDevicesForSave();

        try {
            mStorage.save(listToSave);
        } catch (SQLiteException e) {
            assertThat(e.getMessage(), is(EXCEPTION_MESSAGE));
        }
        checkInvocations();
    }

    public void testSaveOneDeviceWithRuntimeKeys() {
        DeviceInformation info = createDeviceForSave();
        getService().setSwitchModeFlag(info.getId());
        mStorage.save(info);
        checkSaveResults();
    }

    public void testDropDevicesOnRestore() {
        IDeviceStorage storage = new MockDeviceStorage();

        DeviceInformation diWithExtraData = new DeviceInformation(20);
        diWithExtraData.setExtraData("Key1", "Value1");
        diWithExtraData.setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00:00:00");
        storage.save(diWithExtraData);

        DeviceInformation diWithoutExtraData = new DeviceInformation(10);
        storage.save(diWithoutExtraData);

        DeviceInformationManager dim = new DeviceInformationManager(storage, getContext());
        dim.restoreDevices();
        assertEquals(1, dim.getDevices().size());
    }

    public void testDeleteOneDevice() {
        List<DeviceInformation> listToSave = createListDevicesForSave();
        mStorage.save(listToSave);
        assertEquals(listToSave.size(), mStorage.getDatabase().getStoredValues().size());
        DeviceInformation info = listToSave.get(0);
        assertEquals("0", getCellValue(0, DataBaseUtils.DeviceTable.ID, "0").second);
        assertEquals(3, mStorage.getDatabase().getStoredValues().size());
        mStorage.delete(info);
        assertEquals(2, mStorage.getDatabase().getStoredValues().size());
        assertEquals("1", getCellValue(0, DataBaseUtils.DeviceTable.ID, "1").second);
        checkValueIsNull(0, DataBaseUtils.DeviceTable.ID, "0");
        Mockito.verify(mStorage.getDatabase(), times(1)).delete(
                eq(DataBaseUtils.DeviceTable.TABLE_NAME), anyString(), any());
        Mockito.verify(mStorage.getDatabase(), times(1)).delete(
                eq(DataBaseUtils.CapabilityTable.TABLE_NAME), anyString(), any());
        Mockito.verify(mStorage.getDatabase(), times(1)).delete(
                eq(DataBaseUtils.ExtraDataTable.TABLE_NAME), anyString(), any());
    }

    public void testDeleteOneDeviceWithException() {
        Mockito.doAnswer(i -> {
            throw new SQLiteException(EXCEPTION_MESSAGE);
        }).when(mStorage.getDatabase()).setTransactionSuccessful();

        DeviceInformation info = getService().createDevice();
        try {
            mStorage.delete(info);
        } catch (SQLiteException e) {
            assertThat(e.getMessage(), is(EXCEPTION_MESSAGE));
        }
        checkInvocations();
    }

    public void testRestoreDevicesListWithRebootPolicy() {
        List<DeviceInformation> devices = new ArrayList<>();
        devices.add(createDeviceForSave());
        assertEquals(1, devices.size());
        mStorage.save(devices);
        devices.clear();

        devices = mStorage.restore();
        assertEquals(1, devices.size());
        assertEquals(0, devices.get(0).getId());
        assertEquals("firstTestDevice", devices.get(0).getName());
        assertEquals("00:00:00:00:00:01",
                devices.get(0).getExtraData(Constants.DeviceInfoKey.BT_ADDRESS));
        assertTrue(devices.get(0).getCapabilities().contains(CAP_ANDROIDAUTO));
        assertTrue(devices.get(0).getCapabilities().contains(CAP_WIFI_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, devices.get(0).getLastActiveCapability());
        assertEquals(DISACTIVE, devices.get(0).getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(DISACTIVE, devices.get(0).getCapabilityState(CAP_WIFI_ANDROIDAUTO));
    }

    public void testRestoreDevicesListWithFailedPolicy() {
        List<DeviceInformation> devices = new ArrayList<>();
        devices.add(createDeviceForSave());
        assertEquals(1, devices.size());
        mStorage.save(devices);
        devices.clear();
        assertEquals(0, devices.size());
        devices = mStorage.restore();
        assertEquals(1, devices.size());

        assertEquals(0, devices.get(0).getId());
        assertEquals("firstTestDevice", devices.get(0).getName());
        assertFalse(devices.get(0).getConnected().contains(Constants.ConnectionMethodKey.CONN_USB));
        assertEquals("", devices.get(0).getState());
        assertEquals("00:00:00:00:00:01",
                devices.get(0).getExtraData(Constants.DeviceInfoKey.BT_ADDRESS));
        assertTrue(devices.get(0).getCapabilities().contains(CAP_ANDROIDAUTO));
        assertTrue(devices.get(0).getCapabilities().contains(CAP_WIFI_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, devices.get(0).getLastActiveCapability());
        assertEquals(DISACTIVE, devices.get(0).getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(DISACTIVE, devices.get(0).getCapabilityState(CAP_WIFI_ANDROIDAUTO));
    }

    public void testRestoreWithException() {
        Mockito.doAnswer(i -> {
            throw new SQLiteException(EXCEPTION_MESSAGE);
        }).when(mStorage.getDatabase()).setTransactionSuccessful();

        try {
            mStorage.restore();
        } catch (SQLiteException e) {
            assertThat(e.getMessage(), is(EXCEPTION_MESSAGE));
        }
        checkInvocations();
    }

    private DeviceInformation createDeviceForSave() {
        DeviceInformation info = getService().createDevice();

        info.setName("firstTestDevice");
        info.setConnected(Constants.ConnectionMethodKey.CONN_USB);
        info.setState(TransitionState.CONNECTED_USB.toString());
        info.setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00:00:01");
        info.setCapability(CAP_ANDROIDAUTO);
        info.setCapability(CAP_WIFI_ANDROIDAUTO);
        info.setCapabilityState(CAP_ANDROIDAUTO, ACTIVE);
        info.setCapabilityState(CAP_WIFI_ANDROIDAUTO, DISACTIVE);
        info.setLastActiveCapability(CAP_ANDROIDAUTO);

        return info;
    }

    private List<DeviceInformation> createListDevicesWithExtraData() {
        List<DeviceInformation> result = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            DeviceInformation info = getService().createDevice();
            info.setExtraData("test", "value");
            result.add(info);
        }

        return result;
    }

    private List<DeviceInformation> createListDevicesForSave() {
        DeviceInformation firstInfo = createDeviceForSave();
        DeviceInformation secondInfo = getService().createDevice();

        secondInfo.setName("secondTestDevice");
        secondInfo.setConnected(Constants.ConnectionMethodKey.CONN_WIFI);
        secondInfo.setState(TransitionState.STARTED_WIFI_CARPLAY.toString());
        secondInfo.setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00:00:02");
        secondInfo.setCapability(CAP_WIFI_CARPLAY);
        secondInfo.setCapability(CAP_CARPLAY);
        secondInfo.setCapabilityState(CAP_WIFI_CARPLAY, ACTIVE);
        secondInfo.setCapabilityState(CAP_CARPLAY, DISACTIVE);
        secondInfo.setLastActiveCapability(CAP_WIFI_CARPLAY);

        DeviceInformation thirdInfo = getService().createDevice();

        thirdInfo.setName("thirdTestDevice");
        thirdInfo.setConnected(Constants.ConnectionMethodKey.CONN_WIFI);
        thirdInfo.setState(TransitionState.STARTED_CARLIFE.toString());
        thirdInfo.setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00:00:03");
        thirdInfo.setCapability(CAP_WIFI_CARLIFE);
        thirdInfo.setCapability(CAP_CARLIFE);
        thirdInfo.setCapabilityState(CAP_CARLIFE, ACTIVE);
        thirdInfo.setLastActiveCapability(CAP_CARLIFE);

        List<DeviceInformation> listToSave = new ArrayList<>();

        listToSave.add(firstInfo);
        listToSave.add(secondInfo);
        listToSave.add(thirdInfo);

        return listToSave;
    }

    private Pair<String, String> getCellValue(int row, String column, String expectedDeviceId) {
        Pair<String, String> foundValue = mStorage.getDatabase().getStoredValues().get(
                row).stream().filter(
                p -> p.first.equals(column) && p.second.equals(expectedDeviceId))
                .findAny()
                .orElse(null);

        return foundValue;
    }

    private void checkValueIsNull(int deviceId, String key, String checkedValue) {
        assertNull(getCellValue(deviceId, key, checkedValue));
    }

    private void checkInvocations() {
        Mockito.verify(mStorage.getDatabase(), Mockito.atLeastOnce()).beginTransaction();
        Mockito.verify(mStorage.getDatabase(), Mockito.atLeastOnce()).setTransactionSuccessful();
        Mockito.verify(mStorage.getDatabase(), Mockito.never()).endTransaction();
    }

    private void checkSaveResults() {
        Mockito.doAnswer(i -> {
            checkDevice(i);
            return true;
        }).when(mStorage.getDatabase())
                .insertWithOnConflict(eq(DataBaseUtils.DeviceTable.TABLE_NAME), anyString(), any(),
                        eq(SQLiteDatabase.CONFLICT_REPLACE));

        Mockito.doAnswer(i -> {
            checkExtraData(i);
            return true;
        }).when(mStorage.getDatabase())
                .insertWithOnConflict(eq(DataBaseUtils.ExtraDataTable.TABLE_NAME), anyString(),
                        any(), eq(SQLiteDatabase.CONFLICT_REPLACE));
    }

    private void checkExtraData(InvocationOnMock i) {
        ContentValues values = i.getArgument(2);
        Set<String> expectedResults = new HashSet<>();
        expectedResults.add(Constants.DeviceInfoKey.BT_ADDRESS);
        if (values.getAsInteger(DataBaseUtils.DEVICE_ID) == 0) {
            expectedResults.add("00:00:00:00:00:01");
            expectedResults.add(Boolean.toString(false));
        }
        if (values.getAsInteger(DataBaseUtils.DEVICE_ID) == 1) {
            expectedResults.clear();
            expectedResults.add("00:00:00:00:00:02");
        }
        if (values.getAsInteger(DataBaseUtils.DEVICE_ID) == 2) {
            expectedResults.clear();
            expectedResults.add("00:00:00:00:00:02");
        }
        assertTrue(
                expectedResults.contains(values.getAsString(DataBaseUtils.ExtraDataTable.KEY)));
        assertTrue(expectedResults.contains(
                values.getAsString(DataBaseUtils.ExtraDataTable.VALUE)));
    }

    private void checkCapability(InvocationOnMock i) {
        Set<String> expectedCapability = new HashSet<>();
        ContentValues values = i.getArgument(2);
        if (values.getAsInteger(DataBaseUtils.DEVICE_ID) == 0) {
            expectedCapability.add(CAP_ANDROIDAUTO);
            expectedCapability.add(CAP_WIFI_ANDROIDAUTO);
        }
        if (values.getAsInteger(DataBaseUtils.DEVICE_ID) == 1) {
            expectedCapability.clear();
            expectedCapability.add(CAP_CARPLAY);
            expectedCapability.add(CAP_WIFI_CARPLAY);
        }
        if (values.getAsInteger(DataBaseUtils.DEVICE_ID) == 2) {
            expectedCapability.clear();
            expectedCapability.add(CAP_CARLIFE);
            expectedCapability.add(CAP_WIFI_CARLIFE);
        }
        assertTrue(expectedCapability.contains(
                values.getAsString(DataBaseUtils.CapabilityTable.NAME)));
    }

    private void checkDevice(InvocationOnMock i) {
        ContentValues values = i.getArgument(2);
        String deviceName = null;
        String deviceState = null;
        String deviceLastActiveCapability = null;

        if (values.getAsInteger(DataBaseUtils.DeviceTable.ID) == 0) {
            deviceName = "firstDeviceName";
            deviceState = TransitionState.CONNECTED_USB.toString();
            deviceLastActiveCapability = CAP_ANDROIDAUTO;
        }
        if (values.getAsInteger(DataBaseUtils.DEVICE_ID) == 1) {
            deviceName = "secondDeviceName";
            deviceState = TransitionState.STARTED_WIFI_CARPLAY.toString();
            deviceLastActiveCapability = CAP_WIFI_CARPLAY;
        }
        if (values.getAsInteger(DataBaseUtils.DEVICE_ID) == 2) {
            deviceName = "thirdDeviceName";
            deviceState = TransitionState.STARTED_CARLIFE.toString();
            deviceLastActiveCapability = CAP_WIFI_CARLIFE;
        }
        assertEquals(deviceName, values.getAsString(DataBaseUtils.DeviceTable.NAME));
        assertEquals(deviceLastActiveCapability,
                values.getAsString(DataBaseUtils.DeviceTable.LAST_ACTIVE_CAPABILITY));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mStorage = new MockSqlDeviceStorage();
        mStorage.open(getContext());
    }

    @Override
    protected void tearDown() throws Exception {
        super.tearDown();
        mStorage.close();
    }
}
