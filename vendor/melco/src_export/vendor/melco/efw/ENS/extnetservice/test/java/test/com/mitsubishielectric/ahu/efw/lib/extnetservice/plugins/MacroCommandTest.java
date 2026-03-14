package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;
import junit.framework.TestCase;

public class MacroCommandTest extends TestCase {

    public void testAddNullCommand() {
        MacroCommand command = new MacroCommand();
        command.addCmd(null);

        assertEquals(
                ResultCode.RC_ERROR.getCode(),
                command.execute(mock(ExtNetworkControllerManager.class)));
    }

    public void testExecuteSucceed() {
        ICommand succeedCommand = mock(ICommand.class);
        when(succeedCommand.execute(any())).thenReturn(ResultCode.RC_OK.getCode());
        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();

        MacroCommand command = new MacroCommand();
        command.addCmd(succeedCommand).addCmd(succeedCommand).addCmd(succeedCommand);

        assertEquals(ResultCode.RC_OK.getCode(), command.execute(manager));
        verify(succeedCommand, times(3)).execute(manager);
    }

    public void testExecuteFailed() {
        ICommand succeedCommand = mock(ICommand.class);
        ICommand failedCommand = mock(ICommand.class);
        when(succeedCommand.execute(any())).thenReturn(ResultCode.RC_OK.getCode());
        when(failedCommand.execute(any())).thenReturn(ResultCode.RC_ERROR.getCode());
        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();

        MacroCommand command = new MacroCommand();
        command.addCmd(succeedCommand)
                .addCmd(succeedCommand)
                .addCmd(failedCommand)
                .addCmd(succeedCommand);

        assertEquals(ResultCode.RC_ERROR.getCode(), command.execute(manager));
        verify(succeedCommand, times(2)).execute(manager);
    }

    public void testRollbackSucceed() {
        ICommand succeedCommand = mock(ICommand.class);
        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();
        when(succeedCommand.execute(manager)).thenReturn(ResultCode.RC_OK.getCode());
        when(succeedCommand.rollback(manager)).thenReturn(ResultCode.RC_OK.getCode());

        MacroCommand command = new MacroCommand();
        command.addCmd(succeedCommand).addCmd(succeedCommand).addCmd(succeedCommand);

        assertEquals(ResultCode.RC_OK.getCode(), command.execute(manager));
        verify(succeedCommand, times(3)).execute(manager);

        assertEquals(ResultCode.RC_OK.getCode(), command.rollback(manager));
        verify(succeedCommand, times(3)).rollback(manager);
    }

    public void testRollbackFailed() {
        ICommand succeedCommand = mock(ICommand.class);
        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();
        when(succeedCommand.execute(manager)).thenReturn(ResultCode.RC_OK.getCode());
        when(succeedCommand.rollback(manager)).thenReturn(ResultCode.RC_ERROR.getCode());

        MacroCommand command = new MacroCommand();
        command.addCmd(succeedCommand).addCmd(succeedCommand).addCmd(succeedCommand);

        assertEquals(ResultCode.RC_OK.getCode(), command.execute(manager));
        verify(succeedCommand, times(3)).execute(manager);

        assertEquals(ResultCode.RC_ERROR.getCode(), command.rollback(manager));
        verify(succeedCommand, times(3)).rollback(manager);
    }

    public void testExecuteAndRollbackFailed() {
        ICommand firstChainCommand = mock(ICommand.class);
        ICommand secondChainCommand = mock(ICommand.class);
        ICommand thirdChainCommand = mock(ICommand.class);
        ExtNetworkControllerManager manager = ExtNetworkControllerManager.getInstance();

        when(firstChainCommand.execute(manager)).thenReturn(ResultCode.RC_OK.getCode());
        when(firstChainCommand.rollback(manager)).thenReturn(ResultCode.RC_OK.getCode());
        when(secondChainCommand.execute(manager)).thenReturn(ResultCode.RC_OK.getCode());
        when(secondChainCommand.rollback(manager)).thenReturn(ResultCode.RC_ERROR.getCode());
        when(thirdChainCommand.execute(manager)).thenReturn(ResultCode.RC_ERROR.getCode());
        MacroCommand command = new MacroCommand();
        command.addCmd(firstChainCommand).addCmd(secondChainCommand).addCmd(thirdChainCommand);

        assertEquals(ResultCode.RC_ERROR.getCode(), command.execute(manager));
        assertEquals(ResultCode.RC_ERROR.getCode(), command.rollback(manager));

        verify(thirdChainCommand, never()).rollback(manager);
        verify(secondChainCommand, times(1)).rollback(manager);
        verify(firstChainCommand, times(1)).rollback(manager);
    }
}
