/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_PASSWORD;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.CHAP_USERNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.PPPD_CHAP_SECRETS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.USE_CHAP_AUTH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.USE_CUSTOM_AT_COMMAND;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.Ppp.DEFAULT_PATH_TO_RESOLV_CONF_FILE_FORMAT;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_ESTABLISHMENT_TIMEOUT_MS;
import static com.mitsubishielectric.ahu.efw.pppconservice.Constants.PROP_PPP_MODEM_FLAG_OP_TIMEOUT_MS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.net.LinkAddress;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.FileUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.pppconservice.Properties;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({FileUtils.class})
public class PppEntityControllerTest {

    private static final String DEFAULT_PPP_IF = "ppp0";
    private static final String TEST_KEY = "key";
    private static final String TEST_VALUE = "value";
    private static final String TEST_FLAG = "flag";

    private final List<NetworkDeviceInformation> mNetworkList = new ArrayList<>();

    public PppEntityController mEntityController;
    public ParcelUuid mUuid;
    public Entity mEntity;
    private PppActionWrapper mWrapper;
    private ExtNetworkServiceBinderAdapter mService;
    private ExtNetworkControllerBinderAdapter mController;
    private PppConnectionCommand mPppConnectionCommand;

    @Mock private PppConfigurationHelper mPppConfigurationHelper;

    @Mock private LinkAddress mLinkAddress;

    @Test
    public void testRequestExtraDataKeyNull() {
        assertFalse(mEntityController.requestSetExtraData(mUuid, null, TEST_VALUE));
    }

    @Test
    public void testRequestExtraData() {
        assertTrue(mEntityController.requestSetExtraData(mUuid, TEST_KEY, TEST_VALUE));
    }

    @Test
    public void testRequestSetCorrectFlag() {
        assertTrue(mEntityController.requestSetFlag(mUuid, USE_CUSTOM_AT_COMMAND, true));
    }

    @Test
    public void testRequestSetFlagNonLinkEntity() {
        when(mEntity.getType()).thenReturn(Entity.EntityType.PATH);
        assertFalse(mEntityController.requestSetFlag(mUuid, USE_CUSTOM_AT_COMMAND, true));
    }

    @Test
    public void testRequestSetFlagWrongEntity() {
        assertFalse(
                mEntityController.requestSetFlag(
                        new ParcelUuid(UUID.randomUUID()), USE_CUSTOM_AT_COMMAND, true));
    }

    @Test
    public void testRequestSetFlag() {
        assertFalse(mEntityController.requestSetFlag(mUuid, TEST_FLAG, false));
    }

    @Test
    public void testRequestRemove() {
        assertFalse(mEntityController.requestRemove(mUuid));
    }

    @Test
    public void testNoEntity() {
        when(mService.getEntity(eq(mUuid))).thenReturn(null);
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testStopAfterStart() {
        when(mService.getEntity(eq(mUuid))).thenReturn(mEntity);
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
        when(mService.getEntity(eq(mUuid))).thenReturn(null);
        assertFalse(mEntityController.requestSetAvailable(mUuid, false));
    }

    @Test
    public void testEmptyCall() {
        assertFalse(mEntityController.requestSetAvailable(mUuid, false));
    }

    @Test
    public void testSuccessCallWithDnsProvidedFromPeer() {
        when(mEntity.getExtraData(eq(Constants.ExtraData.IFNAME))).thenReturn(DEFAULT_PPP_IF);
        setupCorrectEntity(mEntity, "123", "script", "configFile", null, null);
        setupActionResult(true);

        String fileName = String.format(DEFAULT_PATH_TO_RESOLV_CONF_FILE_FORMAT, DEFAULT_PPP_IF);
        String dnsString = "8.8.8.8 8.8.4.4";
        List<String> dnsList = new ArrayList<>(Collections.singletonList(dnsString));

        mockStatic(FileUtils.class);
        when(FileUtils.readFile(fileName)).thenReturn(dnsList);

        assertTrue(mEntityController.requestSetAvailable(mUuid, true));
        verify(mController, times(1))
                .setExtraDataWithoutRequest(
                        any(), eq(Constants.ExtraData.DNS_SERVERS), eq(dnsString));
    }

    @Test
    public void testSuccessCallWithDnsProvidedFromXmlAndPeer() {
        when(mEntity.getExtraData(eq(Constants.ExtraData.IFNAME))).thenReturn(DEFAULT_PPP_IF);
        setupCorrectEntity(mEntity, "123", "script", "configFile", null, null);
        setupActionResult(true);

        String fileName = String.format(DEFAULT_PATH_TO_RESOLV_CONF_FILE_FORMAT, DEFAULT_PPP_IF);
        String dnsString = "8.8.8.8 8.8.4.4";
        List<String> dnsList = new ArrayList<>(Collections.singletonList(dnsString));

        mockStatic(FileUtils.class);
        when(FileUtils.readFile(fileName)).thenReturn(dnsList);
        when(mEntity.getExtraData(Constants.ExtraData.DNS_SERVERS)).thenReturn(dnsString);

        assertTrue(mEntityController.requestSetAvailable(mUuid, true));
        verifyZeroInteractions(mController);
    }

    @Test
    public void testNoPppDev() {
        setupCorrectEntity(mEntity, null, "script", "configFile", null, null);
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testNoChatScript() {
        setupCorrectEntity(mEntity, "123", null, "configFile", null, null);
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testNoConfigFile() {
        setupCorrectEntity(mEntity, "123", "script", null, null, null);
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testManualOptions() {
        setupCorrectEntity(mEntity, "123", "script", null, "arg1 arg2", null);
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testCustomAtCmd() {
        setupCorrectEntity(mEntity, "123", "script", null, "arg1 arg2", "AT+CGDCONT=my.ab.cd,1");
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testDisable() {
        setupCorrectEntity(mEntity, "123", "script", null, "arg1 arg2", "AT+CGDCONT=my.ab.cd,1");
        setupActionResult(true);
        setupPidEntity(mEntity);
        assertTrue(mEntityController.requestSetAvailable(mUuid, false));
    }

    @Test
    public void testDisableFailure() {
        setupCorrectEntity(mEntity, "123", "script", null, "arg1 arg2", "AT+CGDCONT=my.ab.cd,1");
        setupActionResult(false);
        setupPidEntity(mEntity);
        assertFalse(mEntityController.requestSetAvailable(mUuid, false));
    }

    @Test
    public void testNonLinkNodeType() {
        setupCorrectEntity(mEntity, "123", "script", null, "arg1 arg2", "AT+CGDCONT=my.ab.cd,1");
        when(mEntity.getType()).thenReturn(Entity.EntityType.PATHNODE);
        assertTrue(mEntityController.requestSetAvailable(mUuid, true));
        when(mEntity.getType()).thenReturn(Entity.EntityType.PATH);
        assertTrue(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testRequestLocked() {
        setupCorrectEntity(mEntity, "123", "script", null, "arg1 arg2", "AT+CGDCONT=my.ab.cd,1");
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testRequestWithCustomCmd() {
        setupCorrectEntity(mEntity, "123", "script", null, "arg1 arg2", "AT+CGDCONT=my.ab.cd,1");
        setupActionResult(true);
        mEntityController.requestSetFlag(mUuid, USE_CUSTOM_AT_COMMAND, true);
        assertTrue(mEntityController.requestSetAvailable(mUuid, true));
        assertEquals("AT+CGDCONT=my.ab.cd,1", mPppConnectionCommand.getCustomAtCommand());
    }

    @Test
    public void testRequestWithCustomCmdWithoutChat() {
        setupCorrectEntity(mEntity, "123", null, null, "arg1 arg2", "AT+CGDCONT=my.ab.cd,1");
        setupActionResult(true);
        mEntityController.requestSetFlag(mUuid, USE_CUSTOM_AT_COMMAND, true);
        assertTrue(mEntityController.requestSetAvailable(mUuid, true));
        assertEquals("AT+CGDCONT=my.ab.cd,1", mPppConnectionCommand.getCustomAtCommand());
    }

    @Test
    public void testRequestWithoutCustomCmd() {
        setupCorrectEntity(mEntity, "123", "script", null, "arg1 arg2", "AT+CGDCONT=my.ab.cd,1");
        setupActionResult(true);
        mEntityController.requestSetFlag(mUuid, USE_CUSTOM_AT_COMMAND, false);
        assertTrue(mEntityController.requestSetAvailable(mUuid, true));
        assertNull(mPppConnectionCommand.getCustomAtCommand());
    }

    @Test
    public void testRequestSetFlagEmptyFlagCase() {
        assertFalse(mEntityController.requestSetFlag(mUuid, "", true));
    }

    @Test
    public void testRequestSetFlagChangeModemControlFlagDevicePathAbsent() {
        assertFalse(
                mEntityController.requestSetFlag(
                        mUuid, Constants.ExtraDataFlags.MODEM_CTL_DSR, true));
    }

    @Test
    public void testRequestSetFlagChangeModemControlFlagOperationSuccess() {
        String device = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.MODEM_CTL_DSR;
        when(mEntity.getExtraData(Constants.ExtraData.PPPD_TTY_DEVICE_PATH)).thenReturn(device);
        assertTrue(mEntityController.requestSetFlag(mUuid, flag, true));
    }

    @Test
    public void testRequestSetFlagChangeModemControlFlagOperationFailed() {
        String device = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.MODEM_CTL_DSR;
        when(mEntity.getExtraData(Constants.ExtraData.PPPD_TTY_DEVICE_PATH)).thenReturn(device);
        doAnswer(
                        invocation -> {
                            IResultCallback cb = invocation.getArgument(3);
                            cb.onFinish(ResultCode.RC_ERROR.getCode(), null);
                            return false;
                        })
                .when(mController)
                .changeModemControlFlag(eq(device), eq(flag), eq(true), any(IResultCallback.class));
        assertFalse(mEntityController.requestSetFlag(mUuid, flag, true));
    }

    @Test
    public void testRequestSetFlagChangeModemControlFlagOperationTimeout() {
        String device = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.MODEM_CTL_DSR;
        when(mEntity.getExtraData(Constants.ExtraData.PPPD_TTY_DEVICE_PATH)).thenReturn(device);
        doNothing()
                .when(mController)
                .changeModemControlFlag(eq(device), eq(flag), eq(true), any(IResultCallback.class));
        assertFalse(mEntityController.requestSetFlag(mUuid, flag, true));
    }

    @Test
    public void testRequestSetFlagGetModemControlFlagsOperationSuccess() {
        String device = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.SYNC_MODEM_FLAGS;
        when(mEntity.getExtraData(Constants.ExtraData.PPPD_TTY_DEVICE_PATH)).thenReturn(device);
        assertTrue(mEntityController.requestSetFlag(mUuid, flag, true));
    }

    @Test
    public void testRequestSetFlagGetModemControlFlagsOperationFailed() {
        String device = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.SYNC_MODEM_FLAGS;
        when(mEntity.getExtraData(Constants.ExtraData.PPPD_TTY_DEVICE_PATH)).thenReturn(device);
        doAnswer(
                        invocation -> {
                            IResultCallback cb = invocation.getArgument(1);
                            cb.onFinish(ResultCode.RC_ERROR.getCode(), null);
                            return false;
                        })
                .when(mController)
                .getModemControlFlags(eq(device), any(IResultCallback.class));
        assertFalse(mEntityController.requestSetFlag(mUuid, flag, true));
    }

    @Test
    public void testRequestSetChapAuthFlag() {
        Entity link = new Entity(Entity.EntityType.LINK);
        Entity path = new Entity(Entity.EntityType.PATH);
        when(mService.getEntity(link.getId())).thenReturn(link);
        when(mService.getEntity(path.getId())).thenReturn(path);
        Assert.assertTrue(mEntityController.requestSetFlag(link.getId(), USE_CHAP_AUTH, true));
        Assert.assertFalse(mEntityController.requestSetFlag(path.getId(), USE_CHAP_AUTH, true));
    }

    @Test
    public void testAllChatInputsAreEmpty() {
        setupCorrectEntity(mEntity, "123", null, "options", null, null);
        when(mPppConfigurationHelper.getDefaultConfigFromFile(anyString())).thenReturn(null);
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testAllOptionsInputsAreEmpty() {
        setupCorrectEntity(mEntity, "123", "chat", null, null, null);
        when(mPppConfigurationHelper.getDefaultConfigFromFile(anyString())).thenReturn(null);
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Test
    public void testSetChapCredentialsByFlag() {
        when(mEntity.hasFlag(USE_CHAP_AUTH)).thenReturn(true);
        when(mEntity.getExtraData(CHAP_USERNAME)).thenReturn("chap-name");
        when(mEntity.getExtraData(CHAP_PASSWORD)).thenReturn("chap-pass");
        setupCorrectEntity(mEntity, "123", "chat", "options", null, null);
        when(mPppConfigurationHelper.getFilesystemConfigPath(anyString())).thenReturn(null);
        setupActionResult(true);
        assertTrue(mEntityController.requestSetAvailable(mUuid, true));
        assertEquals("chap-name", mPppConnectionCommand.getChapUsername());
        assertEquals("chap-pass", mPppConnectionCommand.getChapPassword());
    }

    @Test
    public void testFailedToSetChapCredentials() {
        when(mEntity.hasFlag(USE_CHAP_AUTH)).thenReturn(false);
        when(mEntity.getExtraData(PPPD_CHAP_SECRETS)).thenReturn("chap-secrets");
        setupCorrectEntity(mEntity, "123", "chat", "options", "args", null);
        assertFalse(mEntityController.requestSetAvailable(mUuid, true));
    }

    @Before
    public void setUp() {
        Properties.set(PROP_PPP_ESTABLISHMENT_TIMEOUT_MS, 100);
        Properties.set(PROP_PPP_MODEM_FLAG_OP_TIMEOUT_MS, 100);
        mUuid = new ParcelUuid(UUID.randomUUID());

        mEntity = mock(Entity.class);

        mService = spy(new ExtNetworkServiceBinderAdapter());
        ExtNetworkManager.setBinder(mService);
        mController = spy(new ExtNetworkControllerBinderAdapter());
        ExtNetworkControllerManager.setBinder(mController);
        mWrapper = mock(PppActionWrapper.class);

        when(mService.getAllNetworksDeviceInformation()).thenReturn(mNetworkList);

        doAnswer(
                        invocation -> {
                            ILinkEventListener listener = invocation.getArgument(0);
                            Thread.sleep(25);
                            listener.onChangeLinkState(mEntity.getId(), true);
                            listener.onIpAddrAttach(mEntity.getId(), mLinkAddress);
                            return ResultCode.RC_OK.getCode();
                        })
                .when(mService)
                .registerLinkEventListener(any(), any());

        when(mService.getEntity(eq(mUuid))).thenReturn(mEntity);
        when(mEntity.getType()).thenReturn(Entity.EntityType.LINK);
        when(mEntity.getId()).thenReturn(mUuid);
        when(mPppConfigurationHelper.getFilesystemConfigPath(anyString())).thenReturn("test");
        when(mPppConfigurationHelper.getDefaultConfigFromFile(anyString())).thenReturn("test");

        mEntityController = new PppEntityController(mWrapper, mPppConfigurationHelper);
    }

    private void setupCorrectEntity(
            Entity entity,
            String pppDev,
            String chatScript,
            String optionsFile,
            String args,
            String customAtCmd) {
        Mockito.doReturn(pppDev)
                .when(entity)
                .getExtraData(eq(Constants.ExtraData.PPPD_TTY_DEVICE_PATH));
        Mockito.doReturn(chatScript)
                .when(entity)
                .getExtraData(eq(Constants.ExtraData.PPPD_CHAT_SCRIPT));
        Mockito.doReturn(optionsFile)
                .when(entity)
                .getExtraData(eq(Constants.ExtraData.PPPD_OPTIONS_FILE));
        Mockito.doReturn(args).when(entity).getExtraData(eq(Constants.ExtraData.PPPD_ARGS));
        Mockito.doReturn(customAtCmd)
                .when(entity)
                .getExtraData(eq(Constants.ExtraData.PPPD_CUSTOM_AT_COMMAND));
    }

    private void setupPidEntity(Entity entity) {
        Mockito.doReturn(String.valueOf(1111))
                .when(entity)
                .getExtraData(eq(Constants.ExtraData.PPPD_PID));
    }

    private void setupActionResult(boolean result) {
        when(mWrapper.doAction(any(), eq(true), any(PppConnectionCommand.class)))
                .then(
                        invocation -> {
                            mPppConnectionCommand = invocation.getArgument(2);
                            return result;
                        });
        when(mWrapper.doAction(any(), eq(false), any(PppConnectionCommand.class)))
                .then(
                        invocation -> {
                            mPppConnectionCommand = invocation.getArgument(2);
                            assertEquals(
                                    mEntity.getExtraData(Constants.ExtraData.PPPD_PID),
                                    String.valueOf(mPppConnectionCommand.getPppId()));
                            return result;
                        });
    }
}
