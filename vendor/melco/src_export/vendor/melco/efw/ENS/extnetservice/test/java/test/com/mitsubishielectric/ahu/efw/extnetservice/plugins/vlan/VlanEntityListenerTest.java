package com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.VLAN_IFNAME;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import java.util.UUID;
import junit.framework.TestCase;

public class VlanEntityListenerTest extends TestCase {

    private static final String TEST_IFNAME = "eth0";
    private ExtNetworkServiceBinderAdapter mExtServiceBinder;
    private VlanPlugin mVlanPlugin;
    private VlanEntityListener mVlanEntityListener;

    public void testOnAddLinkIsNull() {
        when(mExtServiceBinder.getEntity(any())).thenReturn(null);
        mVlanEntityListener.onAdd(new ParcelUuid(UUID.randomUUID()));
        verify(mVlanPlugin, times(0)).addVlanByEntity(any());
    }

    public void testOnAddVlanIfnameNotNull() {
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(VLAN_IFNAME, TEST_IFNAME);
        when(mExtServiceBinder.getEntity(eq(link.getId()))).thenReturn(link);
        mVlanEntityListener.onAdd(link.getId());
        verify(mVlanPlugin, times(0)).addVlanByEntity(eq(link));
    }

    public void testOnAddVlan() {
        Entity link = new Entity(Entity.EntityType.LINK);
        when(mExtServiceBinder.getEntity(eq(link.getId()))).thenReturn(link);
        mVlanEntityListener.onAdd(link.getId());
        verify(mVlanPlugin, times(1)).addVlanByEntity(eq(link));
    }

    public void testOnRemoveLinkIsNull() {
        when(mExtServiceBinder.getEntity(any())).thenReturn(null);
        mVlanEntityListener.onRemove(new ParcelUuid(UUID.randomUUID()));
        verify(mVlanPlugin, times(0)).removeVlanByEntity(any());
    }

    public void testOnRemoveVlanIfnameIsNull() {
        Entity link = new Entity(Entity.EntityType.LINK);
        when(mExtServiceBinder.getEntity(eq(link.getId()))).thenReturn(link);
        mVlanEntityListener.onRemove(link.getId());
        verify(mVlanPlugin, times(0)).removeVlanByEntity(eq(link));
    }

    public void testOnRemove() {
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(VLAN_IFNAME, TEST_IFNAME);
        when(mExtServiceBinder.getEntity(eq(link.getId()))).thenReturn(link);
        mVlanEntityListener.onRemove(link.getId());
        verify(mVlanPlugin, times(1)).removeVlanByEntity(eq(link));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mExtServiceBinder = spy(new ExtNetworkServiceBinderAdapter());
        ExtNetworkManager.setBinder(mExtServiceBinder);

        mVlanPlugin = mock(VlanPlugin.class);
        mVlanEntityListener = new VlanEntityListener(mVlanPlugin);
    }
}
