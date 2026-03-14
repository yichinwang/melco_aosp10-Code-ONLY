package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.commands.base.ICommand;
import java.util.Collections;
import java.util.List;
import junit.framework.TestCase;
import org.mockito.Mockito;

public class AddEntityCommandTest extends TestCase {

    private MockBinder mIExtNetworkControllerBinder;
    private ExtNetworkControllerManager mExtNetworkControllerManager;
    private IEntityController mController;

    public void testConstructorWithNullParams() {
        assertTrue(
                checkConstructorException(mock(Entity.class), null, mock(IEntityController.class)));
        assertTrue(checkConstructorException(null, null, null));
    }

    private boolean checkConstructorException(
            Entity entity, List<ParcelUuid> lowerIds, IEntityController controller) {
        boolean exceptionFlag = false;
        try {
            new AddEntityCommand(entity, lowerIds, controller);
        } catch (IllegalArgumentException e) {
            exceptionFlag = true;
        }
        return exceptionFlag;
    }

    public void testProcessAction() throws RemoteException {
        Entity entity = new Entity(Entity.EntityType.LINK);
        entity.setName("EntityName");

        AddEntityCommand command = new AddEntityCommand(entity, mController);
        PluginCallback callback = new PluginCallback();

        doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(3))
                                    .onFinish(ResultCode.RC_OK.getCode(), "callback is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addTopEntity(entity, Collections.emptyList(), mController, callback);
        command.processAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(3))
                                    .onFinish(ResultCode.RC_ERROR.getCode(), "callback is failed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addTopEntity(entity, Collections.emptyList(), mController, callback);
        command.processAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        ExtNetworkControllerManager.setBinder(null);
        command.processAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        assertEquals("addEntity( L:EntityName )", command.toString());
    }

    public void testRevertAction() throws RemoteException {
        Entity entity = new Entity(Entity.EntityType.LINK);
        entity.setName("EntityName");

        AddEntityCommand command = new AddEntityCommand(entity, mController);
        PluginCallback callback = new PluginCallback();

        doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(1))
                                    .onFinish(ResultCode.RC_OK.getCode(), "callback is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .removeEntity(entity.getId(), callback);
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
                .removeEntity(entity.getId(), callback);
        command.revertAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        ExtNetworkControllerManager.setBinder(null);
        command.revertAction(entity, mExtNetworkControllerManager, callback);
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResultCode());
        assertNull(callback.getResultMessage());

        assertEquals("addEntity( L:EntityName )", command.toString());
    }

    public void testBaseExecuteAndRollback() throws RemoteException {
        Entity entity = new Entity(Entity.EntityType.LINK);
        entity.setName("EntityName");

        ICommand command = new AddEntityCommand(entity, mController);

        doAnswer(
                        t -> {
                            ((IResultCallback) t.getArgument(3))
                                    .onFinish(ResultCode.RC_OK.getCode(), "callback is succeed");
                            return true;
                        })
                .when(mIExtNetworkControllerBinder)
                .addTopEntity(eq(entity), eq(Collections.emptyList()), eq(mController), any());

        assertEquals(ResultCode.RC_OK.getCode(), command.execute(mExtNetworkControllerManager));
        assertEquals(ResultCode.RC_ERROR.getCode(), command.rollback(mExtNetworkControllerManager));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mIExtNetworkControllerBinder = Mockito.mock(MockBinder.class);
        mController = Mockito.mock(IEntityController.class);
        ExtNetworkControllerManager.setBinder(mIExtNetworkControllerBinder);
        mExtNetworkControllerManager = ExtNetworkControllerManager.getInstance();
    }

    private abstract static class MockBinder extends IExtNetworkControllerBinder.Stub {}
}
