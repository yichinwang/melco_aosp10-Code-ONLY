/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AddArpEntryCommandTest {

    @Mock private ExtNetworkControllerManager mControllerManager;

    @Mock private ArpEntry mArpEntry;

    @Before
    public void setUp() {
        Mockito.doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(1);
                            callback.onFinish(ResultCode.RC_OK.getCode(), null);
                            return null;
                        })
                .when(mControllerManager)
                .addArpEntry(Mockito.any(ArpEntry.class), Mockito.any(IResultCallback.class));
        Mockito.doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(1);
                            callback.onFinish(ResultCode.RC_OK.getCode(), null);
                            return null;
                        })
                .when(mControllerManager)
                .removeArpEntry(Mockito.any(ArpEntry.class), Mockito.any(IResultCallback.class));
    }

    @Test
    public void testCommandExecution() {
        AddArpEntryCommand command = new AddArpEntryCommand(mArpEntry);
        Assert.assertEquals(ResultCode.RC_OK.getCode(), command.execute(mControllerManager));
        Mockito.verify(mControllerManager)
                .addArpEntry(Mockito.eq(mArpEntry), Mockito.any(IResultCallback.class));
    }

    @Test
    public void testCommandRollback() {
        AddArpEntryCommand command = new AddArpEntryCommand(mArpEntry);
        Assert.assertEquals(ResultCode.RC_OK.getCode(), command.rollback(mControllerManager));
        Mockito.verify(mControllerManager)
                .removeArpEntry(Mockito.eq(mArpEntry), Mockito.any(IResultCallback.class));
    }
}
