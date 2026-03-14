package com.mitsubishielectric.ahu.efw.extnetservice.plugins.nativeif;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.ParcelUuid;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common.ChainHolder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import junit.framework.TestCase;

public class NativeIfControllerTest extends TestCase {
    private static final String TEST_IF = "eth0";
    private static final String TEST_STRING = "test";
    private ExtNetworkServiceBinderAdapter mExtServiceBinder;
    private ExtNetworkControllerBinderAdapter mExtControllerBinder;
    private NativeIFController mController;
    private NativeIFPlugin mPlugin;
    private ChainHolder mChainHolder;

    public void testRequestSetAvailableEntityNull() {
        ParcelUuid uuid = mock(ParcelUuid.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(null);
        assertFalse(mController.requestSetAvailable(uuid, true));
    }

    public void testRequestSetAvailableEntityTypeNotLink() {
        Entity entity = mock(Entity.class);
        ParcelUuid uuid = mock(ParcelUuid.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getType()).thenReturn(Entity.EntityType.PATH);

        assertTrue(mController.requestSetAvailable(uuid, true));
        verify(entity, times(1)).getType();
        verify(entity, times(0)).getExtraData(IFNAME);
    }

    public void testRequestSetAvailableEntityIfnameNull() {
        Entity entity = mock(Entity.class);
        ParcelUuid uuid = mock(ParcelUuid.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getType()).thenReturn(Entity.EntityType.LINK);

        assertTrue(mController.requestSetAvailable(uuid, true));
        verify(entity, times(1)).getType();
        verify(entity, times(1)).getExtraData(IFNAME);
        verify(mExtServiceBinder, times(0)).getNetworkInterfaces();
    }

    public void testRequestSetAvailableNetInterfacesEmpty() {
        Entity entity = mock(Entity.class);
        ParcelUuid uuid = mock(ParcelUuid.class);
        Map<String, Boolean> interfaces = Collections.emptyMap();

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getType()).thenReturn(Entity.EntityType.LINK);
        when(entity.getExtraData(IFNAME)).thenReturn(TEST_IF);
        when(mExtServiceBinder.getNetworkInterfaces()).thenReturn(interfaces);

        assertTrue(mController.requestSetAvailable(uuid, true));
        verify(entity, times(1)).getType();
        verify(entity, times(1)).getExtraData(IFNAME);
        verify(mExtServiceBinder, times(1)).getNetworkInterfaces();
    }

    public void testRequestSetAvailableNetInterfaceStateNull() {
        Entity entity = mock(Entity.class);
        ParcelUuid uuid = mock(ParcelUuid.class);
        Map<String, Boolean> interfaces = new ArrayMap<>();

        interfaces.put(TEST_IF, null);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getType()).thenReturn(Entity.EntityType.LINK);
        when(entity.getExtraData(IFNAME)).thenReturn(TEST_IF);
        when(mExtServiceBinder.getNetworkInterfaces()).thenReturn(interfaces);

        assertTrue(mController.requestSetAvailable(uuid, true));
        verify(entity, times(1)).getType();
        verify(entity, times(1)).getExtraData(IFNAME);
        verify(mExtServiceBinder, times(1)).getNetworkInterfaces();
    }

    public void testRequestSetAvailableNetInterfaceStateEquals() {
        Entity entity = mock(Entity.class);
        ParcelUuid uuid = mock(ParcelUuid.class);
        Map<String, Boolean> interfaces = new ArrayMap<>();

        interfaces.put(TEST_IF, true);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getType()).thenReturn(Entity.EntityType.LINK);
        when(entity.getExtraData(IFNAME)).thenReturn(TEST_IF);
        when(mExtServiceBinder.getNetworkInterfaces()).thenReturn(interfaces);

        assertTrue(mController.requestSetAvailable(uuid, true));
        verify(entity, times(1)).getType();
        verify(entity, times(1)).getExtraData(IFNAME);
        verify(mExtServiceBinder, times(1)).getNetworkInterfaces();
    }

    public void testRequestSetAvailableNetInterfaceSetInterfaceStatusFail() {
        Entity entity = mock(Entity.class);
        ParcelUuid uuid = mock(ParcelUuid.class);
        Map<String, Boolean> interfaces = new ArrayMap<>();

        interfaces.put(TEST_IF, false);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getType()).thenReturn(Entity.EntityType.LINK);
        when(entity.getExtraData(IFNAME)).thenReturn(TEST_IF);
        when(entity.getId()).thenReturn(uuid);
        when(mExtServiceBinder.getNetworkInterfaces()).thenReturn(interfaces);

        doAnswer(
                        invocation -> {
                            IResultCallback cb = invocation.getArgument(2);
                            cb.onFinish(ResultCode.RC_ERROR.getCode(), null);
                            return false;
                        })
                .when(mExtControllerBinder)
                .setInterfaceStatus(anyString(), anyBoolean(), any(IResultCallback.class));

        assertFalse(mController.requestSetAvailable(uuid, true));
        verify(entity, times(1)).getType();
        verify(entity, times(1)).getExtraData(IFNAME);
        verify(mExtServiceBinder, times(1)).getNetworkInterfaces();
        verify(mExtControllerBinder, times(1))
                .setInterfaceStatus(anyString(), anyBoolean(), any(IResultCallback.class));
    }

    public void testRequestSetAvailable() {
        Entity entity = mock(Entity.class);
        ParcelUuid uuid = mock(ParcelUuid.class);
        Map<String, Boolean> interfaces = new ArrayMap<>();

        interfaces.put(TEST_IF, false);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getType()).thenReturn(Entity.EntityType.LINK);
        when(entity.getExtraData(IFNAME)).thenReturn(TEST_IF);
        when(entity.getId()).thenReturn(uuid);
        when(mExtServiceBinder.getNetworkInterfaces()).thenReturn(interfaces);

        assertTrue(mController.requestSetAvailable(uuid, true));
        verify(entity, times(1)).getType();
        verify(entity, times(1)).getExtraData(IFNAME);
        verify(mExtServiceBinder, times(1)).getNetworkInterfaces();
        verify(mExtControllerBinder, times(1))
                .setInterfaceStatus(anyString(), anyBoolean(), any(IResultCallback.class));
    }

    public void testRequestSetAvailableTimeout() {
        Entity entity = mock(Entity.class);
        ParcelUuid uuid = mock(ParcelUuid.class);
        Map<String, Boolean> interfaces = new ArrayMap<>();

        interfaces.put(TEST_IF, false);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getType()).thenReturn(Entity.EntityType.LINK);
        when(entity.getExtraData(IFNAME)).thenReturn(TEST_IF);
        when(entity.getId()).thenReturn(uuid);
        when(mExtServiceBinder.getNetworkInterfaces()).thenReturn(interfaces);

        doNothing()
                .when(mExtControllerBinder)
                .setInterfaceStatus(anyString(), anyBoolean(), any(IResultCallback.class));

        assertFalse(mController.requestSetAvailable(uuid, true));
        verify(entity, times(1)).getType();
        verify(entity, times(1)).getExtraData(IFNAME);
        verify(mExtServiceBinder, times(1)).getNetworkInterfaces();
        verify(mExtControllerBinder, times(1))
                .setInterfaceStatus(anyString(), anyBoolean(), any(IResultCallback.class));
    }

    public void testSetExtraDataKeyEmpty() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        assertFalse(mController.requestSetExtraData(uuid, "", TEST_STRING));
    }

    public void testSetExtraDataValueEmpty() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        assertFalse(mController.requestSetExtraData(uuid, TEST_STRING, ""));
    }

    public void testSetExtraDataKeyValueEmpty() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        assertFalse(mController.requestSetExtraData(uuid, "", ""));
    }

    public void testSetExtraDataEntityNull() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        assertFalse(mController.requestSetExtraData(uuid, TEST_STRING, TEST_STRING));
    }

    public void testSetExtraData() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        Entity entity = mock(Entity.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        assertTrue(mController.requestSetExtraData(uuid, TEST_STRING, TEST_STRING));
    }

    public void testRequestSetFlagEntityNull() {
        ParcelUuid uuid = mock(ParcelUuid.class);

        assertFalse(mController.requestSetFlag(uuid, "", true));
    }

    public void testRequestSetFlagFlagEmpty() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        Entity entity = mock(Entity.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);

        assertFalse(mController.requestSetFlag(uuid, "", true));
    }

    public void testRequestSetFlagAddNotRemoveHasNoFlag() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        Entity entity = mock(Entity.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);

        assertTrue(mController.requestSetFlag(uuid, TEST_STRING, true));
    }

    public void testRequestSetFlagAddNotRemoveHasFlag() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        Entity entity = mock(Entity.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.hasFlag(TEST_STRING)).thenReturn(true);

        assertFalse(mController.requestSetFlag(uuid, TEST_STRING, true));
    }

    public void testRequestSetFlagAddNotRemoveFalseHasNoFlag() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        Entity entity = mock(Entity.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);

        assertFalse(mController.requestSetFlag(uuid, TEST_STRING, false));
    }

    public void testRequestSetFlagAddNotRemoveFalseHasFlag() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        Entity entity = mock(Entity.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.hasFlag(TEST_STRING)).thenReturn(true);

        assertTrue(mController.requestSetFlag(uuid, TEST_STRING, false));
    }

    public void testRequestRemoveEntityNull() {
        ParcelUuid uuid = mock(ParcelUuid.class);

        assertFalse(mController.requestRemove(uuid));
    }

    public void testRequestRemoveEntityListEmpty() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        Entity entity = mock(Entity.class);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getId()).thenReturn(uuid);

        assertFalse(mController.requestRemove(uuid));
    }

    public void testRequestRemoveEntity() {
        ParcelUuid uuid = mock(ParcelUuid.class);
        Entity entity = mock(Entity.class);
        List<Entity> entityList = new ArrayList<>();

        entityList.add(entity);

        when(mExtServiceBinder.getEntity(any())).thenReturn(entity);
        when(entity.getId()).thenReturn(uuid);
        when(mChainHolder.getEntityList(any())).thenReturn(entityList);

        assertTrue(mController.requestRemove(uuid));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mExtServiceBinder = spy(new ExtNetworkServiceBinderAdapter());
        mExtControllerBinder = spy(new ExtNetworkControllerBinderAdapter());

        ExtNetworkControllerManager.setBinder(mExtControllerBinder);
        ExtNetworkManager.setBinder(mExtServiceBinder);

        when(mExtControllerBinder.getService()).thenReturn(mExtServiceBinder);
        mPlugin = mock(NativeIFPlugin.class);
        mController = new NativeIFController(mPlugin);
        mChainHolder = mock(ChainHolder.class);
        when(mPlugin.getChainHolder()).thenReturn(mChainHolder);
    }
}
