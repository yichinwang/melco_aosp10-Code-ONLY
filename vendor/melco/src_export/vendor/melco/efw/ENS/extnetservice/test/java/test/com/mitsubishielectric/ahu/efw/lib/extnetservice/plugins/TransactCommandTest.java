package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddEntityCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddLinkPropsCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.AddRouteCommand;
import junit.framework.TestCase;

public class TransactCommandTest extends TestCase {

    public void testTransactExecute() {
        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();
        AddLinkPropsCommand succeedCommand = mock(AddLinkPropsCommand.class);
        AddEntityCommand anotherSucceedCommand = mock(AddEntityCommand.class);
        AddRouteCommand failedCommand = mock(AddRouteCommand.class);

        when(succeedCommand.execute(any())).thenReturn(ResultCode.RC_OK.getCode());
        when(succeedCommand.rollback(any())).thenReturn(ResultCode.RC_OK.getCode());
        when(failedCommand.execute(any())).thenReturn(ResultCode.RC_ERROR.getCode());

        TransactCommand command = new TransactCommand();
        command.addCmd(succeedCommand)
                .addCmd(succeedCommand)
                .addCmd(succeedCommand)
                .addCmd(failedCommand)
                .addCmd(anotherSucceedCommand);

        assertEquals(ResultCode.RC_OK.getCode(), command.execute(manager));
        verify(succeedCommand, times(3)).execute(manager);
        verify(succeedCommand, times(3)).rollback(manager);
        verify(failedCommand, times(1)).execute(manager);
        verify(failedCommand, times(0)).rollback(manager);
        verifyZeroInteractions(anotherSucceedCommand);
    }
}
