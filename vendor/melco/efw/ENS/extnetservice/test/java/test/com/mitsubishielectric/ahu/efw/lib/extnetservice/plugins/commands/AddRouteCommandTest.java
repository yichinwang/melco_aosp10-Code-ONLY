package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import static org.mockito.Mockito.mock;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import junit.framework.TestCase;

public class AddRouteCommandTest extends TestCase {

    public void testProcessActionWithNullRoute() {
        IReader config = mock(Reader.class);
        AddRouteCommand command = new AddRouteCommand(null, config, "iface");
        PluginCallback callback = new PluginCallback();

        try {
            command.processAction(null, null, ExtNetworkControllerManager.getInstance(), callback);
            fail("IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            // The correct execution path
        }
    }
}
