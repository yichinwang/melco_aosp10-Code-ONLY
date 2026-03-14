/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import org.junit.Before;
import org.junit.Test;

public class RemoveNetFilterCommandTest {

    private NetFilterCommand mCommand;

    public RemoveNetFilterCommandTest() {}

    @Before
    public void init() {
        mCommand = new NetFilterCommand();
        mCommand.setAction(NetFilterCommand.Action.INSERT)
                .setTable(NetFilterCommand.Table.FILTER)
                .setChain(NetFilterCommand.Chain.INPUT)
                .setTarget(NetFilterCommand.Target.ACCEPT)
                .setTemplate("some template");
    }

    @Test
    public void testExecute() {
        ExtNetworkControllerManager controllerManager = mock(ExtNetworkControllerManager.class);
        RemoveNetFilterCommand removeCommand = new RemoveNetFilterCommand(mCommand);
        int result = removeCommand.execute(controllerManager);
        assertEquals(ResultCode.RC_ERROR.getCode(), result);
        verify(controllerManager, times(1))
                .removeIpFilter(any(NetFilterCommand.class), any(IResultCallback.class));
    }

    @Test
    public void testRollback() {
        ExtNetworkControllerManager controllerManager = mock(ExtNetworkControllerManager.class);
        RemoveNetFilterCommand removeCommand = new RemoveNetFilterCommand(mCommand);
        int result = removeCommand.rollback(controllerManager);
        assertEquals(ResultCode.RC_OK.getCode(), result);
    }

    @Test
    public void testToString() {
        RemoveNetFilterCommand removeCommand = new RemoveNetFilterCommand(mCommand);
        mCommand.setAction(NetFilterCommand.Action.DELETE);
        assertEquals(removeCommand.toString(), "removeNetFilterCommand( " + mCommand + " )");
    }
}
