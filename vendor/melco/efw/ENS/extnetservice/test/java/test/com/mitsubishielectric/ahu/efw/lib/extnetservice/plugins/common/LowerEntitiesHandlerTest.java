/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeFlagEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LowerEntitiesHandlerTest {

    private final DefaultController mEntityCtrl = new DefaultController();
    private final PluginCallback mCallback = new PluginCallback();

    @Spy private ExtNetworkServiceBinderAdapter mService = new ExtNetworkServiceBinderAdapter();

    @Spy
    private ExtNetworkControllerBinderAdapter mController = new ExtNetworkControllerBinderAdapter();

    @Before
    public void setUp() {
        ExtNetworkManager.setBinder(mService);
        ExtNetworkControllerManager.setBinder(mController);
    }

    @Test
    public void testOnAddEntityNotFound() {
        int amountOfLowers = 1;
        Entity link = new Entity(Entity.EntityType.LINK);
        Mockito.when(mService.getEntity(link.getId())).thenReturn(null);
        Entity upper = new Entity(Entity.EntityType.PATHNODE);
        LowerEntitiesHandler handler =
                new LowerEntitiesHandler(
                        upper, mEntityCtrl, Collections.emptyList(), mCallback, amountOfLowers);
        handler.onAdd(link.getId());
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnAddNotAllLowersWereAdded() {
        int amountOfLowers = 2;
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setFlag(Constants.ExtraDataFlags.ENTITY_READY, true);
        link.setExtraData(Constants.ExtraData.IFNAME, "usb0");
        Mockito.when(mService.getEntity(link.getId())).thenReturn(link);
        Entity upper = new Entity(Entity.EntityType.PATHNODE);
        LowerEntitiesHandler handler =
                new LowerEntitiesHandler(
                        upper, mEntityCtrl, new ArrayList<>(), mCallback, amountOfLowers);
        handler.onAdd(link.getId());
        handler.onAdd(link.getId());
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnAddTransactCommandFailed() {
        int amountOfLowers = 1;
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setFlag(Constants.ExtraDataFlags.ENTITY_READY, true);
        link.setExtraData(Constants.ExtraData.IFNAME, "usb0");
        Mockito.when(mService.getEntity(link.getId())).thenReturn(link);
        Entity upper = new Entity(Entity.EntityType.PATHNODE);

        MockControllerBinder localBinder = Mockito.spy(new MockControllerBinder());
        ExtNetworkControllerManager.setBinder(localBinder);

        LowerEntitiesHandler handler =
                new LowerEntitiesHandler(
                        upper, mEntityCtrl, new ArrayList<>(), mCallback, amountOfLowers);
        handler.onAdd(link.getId());
        Mockito.verify(localBinder, Mockito.times(1))
                .addTopEntity(
                        Mockito.eq(upper), Mockito.eq(Collections.singletonList(link.getId())),
                        Mockito.eq(mEntityCtrl), Mockito.any(IResultCallback.class));
        Mockito.verifyNoMoreInteractions(localBinder);
    }

    @Test
    public void testOnAddSuccessful() {
        int amountOfLowers = 1;
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setFlag(Constants.ExtraDataFlags.ENTITY_READY, true);
        link.setExtraData(Constants.ExtraData.IFNAME, "usb0");
        Mockito.when(mService.getEntity(link.getId())).thenReturn(link);
        Entity upper = new Entity(Entity.EntityType.PATHNODE);
        LowerEntitiesHandler handler =
                new LowerEntitiesHandler(
                        upper, mEntityCtrl, new ArrayList<>(), mCallback, amountOfLowers);
        handler.onAdd(link.getId());
        handler.onAdd(link.getId());
        Mockito.verify(mController, Mockito.times(1))
                .addTopEntity(
                        Mockito.eq(upper), Mockito.eq(Collections.singletonList(link.getId())),
                        Mockito.eq(mEntityCtrl), Mockito.any(IResultCallback.class));
        Mockito.verifyNoMoreInteractions(mController);
    }

    @Test
    public void testOnFlagChangeEntityNotFound() {
        int amountOfLowers = 1;
        Entity link = new Entity(Entity.EntityType.LINK);
        Mockito.when(mService.getEntity(link.getId())).thenReturn(null);
        Entity upper = new Entity(Entity.EntityType.PATHNODE);
        LowerEntitiesHandler handler =
                new LowerEntitiesHandler(
                        upper, mEntityCtrl, Collections.emptyList(), mCallback, amountOfLowers);
        handler.onFlagChange(link.getId(), null);
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnFlagChangeSuccessful() {
        int amountOfLowers = 1;
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setFlag(Constants.ExtraDataFlags.ENTITY_READY, false);
        link.setExtraData(Constants.ExtraData.IFNAME, "usb0");
        Mockito.when(mService.getEntity(link.getId())).thenReturn(link);
        Entity upper = new Entity(Entity.EntityType.PATHNODE);
        LowerEntitiesHandler handler =
                new LowerEntitiesHandler(
                        upper, mEntityCtrl, new ArrayList<>(), mCallback, amountOfLowers);
        handler.onFlagChange(link.getId(), new ChangeFlagEvent("Flag", true));
        Mockito.verify(mController, Mockito.times(1))
                .addTopEntity(
                        Mockito.eq(upper), Mockito.eq(Collections.singletonList(link.getId())),
                        Mockito.eq(mEntityCtrl), Mockito.any(IResultCallback.class));
        Mockito.verifyNoMoreInteractions(mController);

        handler.onFlagChange(
                link.getId(), new ChangeFlagEvent(Constants.ExtraDataFlags.ENTITY_READY, true));
        handler.onFlagChange(
                link.getId(), new ChangeFlagEvent(Constants.ExtraDataFlags.ENTITY_READY, false));
        Mockito.verify(mController, Mockito.times(1))
                .setExtraDataWithoutRequest(
                        Mockito.eq(upper.getId()),
                        Mockito.eq(Constants.ExtraData.IFNAME),
                        Mockito.eq("usb0"));
        Mockito.verify(mController, Mockito.times(1))
                .setFlagWithoutRequest(
                        Mockito.eq(upper.getId()),
                        Mockito.eq(Constants.ExtraDataFlags.ENTITY_READY),
                        Mockito.eq(true));
        Mockito.verifyNoMoreInteractions(mController);
    }

    @Test
    public void testOnFlagChangeNotAllEntitiesWereAdded() {
        int amountOfLowers = 2;
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setFlag(Constants.ExtraDataFlags.ENTITY_READY, false);
        link.setExtraData(Constants.ExtraData.IFNAME, "usb0");
        Mockito.when(mService.getEntity(link.getId())).thenReturn(link);
        Entity upper = Mockito.spy(new Entity(Entity.EntityType.PATHNODE));
        LowerEntitiesHandler handler =
                new LowerEntitiesHandler(
                        upper, mEntityCtrl, new ArrayList<>(), mCallback, amountOfLowers);

        handler.onFlagChange(
                link.getId(), new ChangeFlagEvent(Constants.ExtraDataFlags.ENTITY_READY, true));
        Mockito.verify(upper, Mockito.times(1)).setExtraData(Constants.ExtraData.IFNAME, "usb0");
        Mockito.verify(upper, Mockito.times(1))
                .setFlag(Constants.ExtraDataFlags.ENTITY_READY, true);
        Mockito.verifyNoMoreInteractions(mController);
    }

    @Test
    public void testOnRemove() {
        int amountOfLowers = 1;
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setFlag(Constants.ExtraDataFlags.ENTITY_READY, true);
        link.setExtraData(Constants.ExtraData.IFNAME, "usb0");
        Mockito.when(mService.getEntity(link.getId())).thenReturn(link);
        Entity upper = new Entity(Entity.EntityType.PATHNODE);
        LowerEntitiesHandler handler =
                new LowerEntitiesHandler(
                        upper, mEntityCtrl, new ArrayList<>(), mCallback, amountOfLowers);
        handler.onRemove(link.getId());
        Mockito.verifyZeroInteractions(mController);

        handler.onAdd(link.getId());
        handler.onRemove(link.getId());
        handler.onAdd(link.getId());
        Mockito.verify(mController, Mockito.times(2))
                .addTopEntity(
                        Mockito.eq(upper), Mockito.eq(Collections.singletonList(link.getId())),
                        Mockito.eq(mEntityCtrl), Mockito.any(IResultCallback.class));
        Mockito.verifyNoMoreInteractions(mController);
    }

    private static class MockControllerBinder extends ExtNetworkControllerBinderAdapter {

        @Override
        public void addTopEntity(
                Entity entity,
                List<ParcelUuid> list,
                IEntityController iEntityController,
                IResultCallback iResultCallback) {
            Utils.onFinish(iResultCallback, ResultCode.RC_ERROR, null);
        }
    }
}
