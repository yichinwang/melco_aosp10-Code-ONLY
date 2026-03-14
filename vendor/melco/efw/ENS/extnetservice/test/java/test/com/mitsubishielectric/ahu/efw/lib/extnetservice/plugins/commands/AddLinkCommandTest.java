package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import static org.mockito.Mockito.doAnswer;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import junit.framework.TestCase;
import org.mockito.Mockito;

public class AddLinkCommandTest extends TestCase {

    private MockBinder mIExtNetworkControllerBinder;
    private ExtNetworkControllerManager mExtNetworkControllerManager;

    public void testProcessAction() throws RemoteException {
        Entity entity = new Entity(Entity.EntityType.LINK);
        entity.setName("EntityName");

        AddLinkCommand command = new AddLinkCommand(entity);
        PluginCallback callback = new PluginCallback();

        doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "callback is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addLinkMonitoringTarget(entity.getId(), callback);
        command.processAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_ERROR.getCode(), "callback is failed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addLinkMonitoringTarget(entity.getId(), callback);
        command.processAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        ExtNetworkControllerManager.setBinder(null);
        command.processAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        assertEquals("addLinkCommand( L:EntityName )", command.toString());
    }

    public void testRevertAction() throws RemoteException {
        Entity entity = new Entity(Entity.EntityType.LINK);
        entity.setName("EntityName");

        AddLinkCommand command = new AddLinkCommand(entity);
        PluginCallback callback = new PluginCallback();

        doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "callback is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removeLinkMonitoringTarget(entity.getId(), callback);
        command.revertAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_ERROR.getCode(), "callback is failed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removeLinkMonitoringTarget(entity.getId(), callback);
        command.revertAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        ExtNetworkControllerManager.setBinder(null);
        command.revertAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        assertEquals("addLinkCommand( L:EntityName )", command.toString());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mIExtNetworkControllerBinder = Mockito.mock(MockBinder.class);
        ExtNetworkControllerManager.setBinder(mIExtNetworkControllerBinder);
        mExtNetworkControllerManager = ExtNetworkControllerManager.getInstance();
    }

    private abstract static class MockBinder extends IExtNetworkControllerBinder.Stub {}
}
