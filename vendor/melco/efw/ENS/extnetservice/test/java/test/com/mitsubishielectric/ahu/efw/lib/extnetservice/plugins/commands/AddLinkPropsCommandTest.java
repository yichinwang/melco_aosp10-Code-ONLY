package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import java.util.Arrays;
import java.util.List;
import junit.framework.TestCase;

public class AddLinkPropsCommandTest extends TestCase {

    public void testProcessActionWithoutNetConfig() {
        IReader config = mock(Reader.class);
        when(config.getChildElement("NetConfig")).thenReturn(Constants.NULL_READER);
        AddLinkPropsCommand command = new AddLinkPropsCommand(config, "iface");
        PluginCallback callback = new PluginCallback();

        command.processAction(config, "iface", mock(ExtNetworkControllerManager.class), callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());
    }

    public void testProcessActionWithIpConfig() {
        IReader config = mock(Reader.class);
        IReader netConf = mock(Reader.class);
        IReader ipConf = mock(Reader.class);
        List<String> ipPrefixes = Arrays.asList("", null, "192.168.220.0/24");
        when(ipConf.getTagValues("IPPrefix")).thenReturn(ipPrefixes);
        when(netConf.getChildElement("IPConfig")).thenReturn(ipConf);
        when(config.getChildElement("NetConfig")).thenReturn(netConf);
        AddLinkPropsCommand command = new AddLinkPropsCommand(config, "iface");
        PluginCallback callback = new PluginCallback();

        command.processAction(config, "iface", mock(ExtNetworkControllerManager.class), callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());
    }

    public void testProcessActionWithoutIpConfig() {
        IReader config = mock(Reader.class);
        IReader netConf = mock(Reader.class);
        when(netConf.getChildElement("IPConfig")).thenReturn(Constants.NULL_READER);
        when(config.getChildElement("NetConfig")).thenReturn(netConf);
        AddLinkPropsCommand command = new AddLinkPropsCommand(config, "iface");
        PluginCallback callback = new PluginCallback();

        command.processAction(config, "iface", mock(ExtNetworkControllerManager.class), callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());
    }
}
