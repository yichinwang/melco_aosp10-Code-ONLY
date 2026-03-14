/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

import android.net.LinkAddress;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LogMessageBuilderImplTest {

    @Test
    public void testAddBooleanParameterMismatchCase() {
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper, LogEntryContainer.EMPTY_ENTRY, LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.add(true);
        logMessageBuilder.write();

        Assert.assertTrue(logWrapper.getMessage().getLogDogCyclicData().getStoredData().isEmpty());
    }

    @Test
    public void testAddStringParameterMismatchCase() {
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper, LogEntryContainer.INT_ENTRY, LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.add("someString").write();

        Assert.assertTrue(logWrapper.getMessage().getLogDogCyclicData().getStoredData().isEmpty());
    }

    @Test
    public void testAddNullStringCase() {
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper,
                        LogEntryContainer.STRING_ENTRY,
                        LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.d(null).write();
        Assert.assertTrue(
                logWrapper.getMessage().getLogDogCyclicData().getStoredData().contains(""));
    }

    @Test
    public void testAddIntegerWrongParameterTypeCase() {
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper,
                        LogEntryContainer.STRING_ENTRY,
                        LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.add(42).write();

        Assert.assertTrue(logWrapper.getMessage().getLogDogCyclicData().getStoredData().isEmpty());
    }

    @Test
    public void testAddIntegerEmptyParametersListCase() {
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper, LogEntryContainer.EMPTY_ENTRY, LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.add(42).write();

        Assert.assertTrue(logWrapper.getMessage().getLogDogCyclicData().getStoredData().isEmpty());
    }

    @Test
    public void testAddIntegerHexCase() {
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper, LogEntryContainer.UHEX_ENTRY, LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.add(42).write();
        Assert.assertTrue(
                logWrapper.getMessage().getLogDogCyclicData().getStoredData().contains("42"));
    }

    @Test
    public void testAddIntegerUIntCase() {
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper, LogEntryContainer.UINT_ENTRY, LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.add(42).write();
        Assert.assertTrue(
                logWrapper.getMessage().getLogDogCyclicData().getStoredData().contains("42"));
    }

    @Test
    public void testAddNetworkDeviceInformation() {
        String netDeviceRepresentation = "[eth0]";
        NetworkDeviceInformation deviceInfo = Mockito.mock(NetworkDeviceInformation.class);
        Mockito.when(deviceInfo.toString()).thenReturn(netDeviceRepresentation);
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper,
                        LogEntryContainer.STRING_ENTRY,
                        LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.add(deviceInfo).write();
        Assert.assertTrue(
                logWrapper
                        .getMessage()
                        .getLogDogCyclicData()
                        .getStoredData()
                        .contains(netDeviceRepresentation));
    }

    @Test
    public void testAddResultCode() {
        ResultCode resultCode = ResultCode.RC_OK;
        String rcRepresentation = ResultCode.getStringRepresentationFor(resultCode.getCode());
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper,
                        LogEntryContainer.STRING_ENTRY,
                        LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.add(resultCode).write();
        Assert.assertTrue(
                logWrapper
                        .getMessage()
                        .getLogDogCyclicData()
                        .getStoredData()
                        .contains(rcRepresentation));
    }

    @Test
    public void testAddLinkAddress() {
        String linkAddressRepresentation = "127.0.0.1";
        LinkAddress linkAddress = Mockito.mock(LinkAddress.class);
        Mockito.when(linkAddress.toString()).thenReturn(linkAddressRepresentation);
        MockLogWrapper logWrapper = new MockLogWrapper();
        LogMessageBuilderImpl logMessageBuilder =
                new LogMessageBuilderImpl(
                        logWrapper,
                        LogEntryContainer.STRING_ENTRY,
                        LogdogConstants.LOG_LEVEL_DEBUG);
        logMessageBuilder.add(linkAddress).write();
        Assert.assertTrue(
                logWrapper
                        .getMessage()
                        .getLogDogCyclicData()
                        .getStoredData()
                        .contains(linkAddressRepresentation));
    }

    private enum LogEntryContainer implements LogDogEvEnumInterface {
        UINT_ENTRY(new LogParameter[] {new LogParameter("value", 0, 4)}),
        UHEX_ENTRY(new LogParameter[] {new LogParameter("value", 1, 4)}),
        INT_ENTRY(new LogParameter[] {new LogParameter("value", 3, 4)}),
        STRING_ENTRY(new LogParameter[] {new LogParameter("value", 7, 128)}),
        EMPTY_ENTRY;

        private final LogParameter[] mParameters;

        LogEntryContainer() {
            mParameters = new LogParameter[0];
        }

        LogEntryContainer(LogParameter[] parameters) {
            mParameters = parameters;
        }

        @Override
        public int getShift() {
            return 0;
        }

        @Override
        public LogParameter[] getParameters() {
            return mParameters;
        }
    }

    private static class MockLogWrapper implements LogWrapper {

        private LogMessage mMessage;

        @Override
        public LogMessageBuilder i(LogDogEvEnumInterface log, String string) {
            return null;
        }

        @Override
        public LogMessageBuilder d(LogDogEvEnumInterface log) {
            return null;
        }

        @Override
        public LogMessageBuilder d(LogDogEvEnumInterface log, String string) {
            return null;
        }

        @Override
        public LogMessageBuilder e(LogDogEvEnumInterface log, String string) {
            return null;
        }

        @Override
        public LogMessageBuilder w(LogDogEvEnumInterface log, String string) {
            return null;
        }

        @Override
        public LogMessageBuilder e(LogDogEvEnumInterface log, String string, Exception ex) {
            return null;
        }

        @Override
        public void putMessage(LogMessage logMessage) {
            mMessage = logMessage;
        }

        @Override
        public void write() {}

        public LogMessage getMessage() {
            return mMessage;
        }
    }
}
