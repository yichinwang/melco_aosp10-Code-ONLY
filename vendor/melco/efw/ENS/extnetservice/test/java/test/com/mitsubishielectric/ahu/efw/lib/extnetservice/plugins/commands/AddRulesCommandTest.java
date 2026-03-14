package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import static org.mockito.Mockito.mock;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import junit.framework.TestCase;

public class AddRulesCommandTest extends TestCase {

    public void testConstructorWithNullParams() {
        assertTrue(checkConstructorException(null, null));
        assertTrue(checkConstructorException(mock(IReader.class), null));
    }

    private boolean checkConstructorException(IReader config, String ifname) {
        boolean exceptionFlag = false;
        try {
            new AddRulesCommand(config, ifname);
        } catch (IllegalArgumentException e) {
            exceptionFlag = true;
        }
        return exceptionFlag;
    }

    public void testCommandFunctions() {
        IReader config = mock(Reader.class);
        AddRulesCommand command = new AddRulesCommand(config, "iface");
        PluginCallback callback = new PluginCallback();

        command.processAction(config, "iface", ExtNetworkControllerManager.getInstance(), callback);
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());
        assertEquals("addRules() not implemented", command.toString());
    }

    public void testBaseRollback() {
        IReader config = mock(Reader.class);
        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();
        ICommand command = new AddRulesCommand(config, "iface");
        assertEquals(ResultCode.RC_OK.getCode(), command.rollback(manager));
    }
}
