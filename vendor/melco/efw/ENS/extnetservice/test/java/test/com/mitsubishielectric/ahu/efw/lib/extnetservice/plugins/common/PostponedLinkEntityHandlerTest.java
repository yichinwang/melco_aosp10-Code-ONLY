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
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeExtraDataEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PostponedLinkEntityHandlerTest {

    @Spy private ExtNetworkServiceBinderAdapter mService = new ExtNetworkServiceBinderAdapter();

    @Spy
    private ExtNetworkControllerBinderAdapter mController = new ExtNetworkControllerBinderAdapter();

    @Before
    public void setUp() {
        ExtNetworkManager.setBinder(mService);
        ExtNetworkControllerManager.setBinder(mController);
    }

    @Test
    public void testOnAddEntityNotFoundInEntityManager() {
        Entity entity = new Entity(Entity.EntityType.LINK);
        Mockito.when(mService.getEntity(entity.getId())).thenReturn(null);
        PostponedLinkEntityHandler handler = new PostponedLinkEntityHandler();
        handler.onAdd(entity.getId());
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnAddSuccessful() {
        Entity entity = new Entity(Entity.EntityType.LINK);
        entity.setExtraData(Constants.ExtraData.SYSFS_REAL_DEVICE, "/sys/usb/device");
        Mockito.when(mService.getEntity(entity.getId())).thenReturn(entity);
        PostponedLinkEntityHandler handler = new PostponedLinkEntityHandler();
        handler.onAdd(entity.getId());
        handler.onAdd(entity.getId());
        Mockito.verify(mController, Mockito.times(1))
                .addLinkMonitoringTarget(
                        Mockito.eq(entity.getId()), Mockito.any(IResultCallback.class));
        Mockito.verifyNoMoreInteractions(mController);
    }

    @Test
    public void testOnAddFailedToExecuteTransactCommand() {
        Entity entity = new Entity(Entity.EntityType.LINK);
        entity.setExtraData(Constants.ExtraData.SYSFS_REAL_DEVICE, "/sys/usb/device");
        Mockito.when(mService.getEntity(entity.getId())).thenReturn(entity);
        MockControllerBinder localBinder = Mockito.spy(new MockControllerBinder());
        ExtNetworkControllerManager.setBinder(localBinder);
        PostponedLinkEntityHandler handler = new PostponedLinkEntityHandler();
        handler.onAdd(entity.getId());
        handler.onAdd(entity.getId());
        Mockito.verify(localBinder, Mockito.times(1))
                .addLinkMonitoringTarget(
                        Mockito.eq(entity.getId()), Mockito.any(IResultCallback.class));
    }

    @Test
    public void testOnExtraDataChangeEntityNotFound() {
        Entity entity = new Entity(Entity.EntityType.LINK);
        Mockito.when(mService.getEntity(entity.getId())).thenReturn(null);
        PostponedLinkEntityHandler handler = new PostponedLinkEntityHandler();
        handler.onExtraDataChange(entity.getId(), null);
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnExtraDataChangeEventKeyIsWrong() {
        Entity entity = new Entity(Entity.EntityType.LINK);
        Mockito.when(mService.getEntity(entity.getId())).thenReturn(entity);
        PostponedLinkEntityHandler handler = new PostponedLinkEntityHandler();
        handler.onExtraDataChange(entity.getId(), new ChangeExtraDataEvent("Some_Key", "a", "b"));
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnExtraDataChangeEventDataIsEmpty() {
        Entity entity = new Entity(Entity.EntityType.LINK);
        Mockito.when(mService.getEntity(entity.getId())).thenReturn(entity);
        PostponedLinkEntityHandler handler = new PostponedLinkEntityHandler();
        handler.onExtraDataChange(
                entity.getId(),
                new ChangeExtraDataEvent(Constants.ExtraData.SYSFS_REAL_DEVICE, "", "Data"));
        Mockito.verifyZeroInteractions(mController);
    }

    @Test
    public void testOnExtraDataChangeSuccessful() {
        Entity entity = new Entity(Entity.EntityType.LINK);
        Mockito.when(mService.getEntity(entity.getId())).thenReturn(entity);
        PostponedLinkEntityHandler handler = new PostponedLinkEntityHandler();
        handler.onExtraDataChange(
                entity.getId(),
                new ChangeExtraDataEvent(
                        Constants.ExtraData.SYSFS_REAL_DEVICE, "/sys/usb/device", ""));
        Mockito.verify(mController, Mockito.times(1))
                .addLinkMonitoringTarget(
                        Mockito.eq(entity.getId()), Mockito.any(IResultCallback.class));
        Mockito.verifyNoMoreInteractions(mController);
    }

    private static class MockControllerBinder extends ExtNetworkControllerBinderAdapter {
        @Override
        public void removeLinkMonitoringTarget(
                ParcelUuid parcelUuid, IResultCallback iResultCallback) {
            Utils.onFinish(iResultCallback, ResultCode.RC_ERROR, null);
        }

        @Override
        public void setLinkProperties(
                LinkProperties linkProperties, IResultCallback iResultCallback) {
            Utils.onFinish(iResultCallback, ResultCode.RC_ERROR, null);
        }
    }
}
