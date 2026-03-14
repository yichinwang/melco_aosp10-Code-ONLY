/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.extnetworkmanagerinteraction;

import android.os.ParcelUuid;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.UUID;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public final class EntityEventListenerTest {
    private IEntityEventListener mListener;

    @Mock
    private IEntityProcessor mEntityProcessor;

    @Mock
    private INetworkBindingProcessor mNetworkBindingProcessor;

    @Before
    public void setUp() {
        mListener = new EntityEventListener(mEntityProcessor, mNetworkBindingProcessor);
    }

    @Test
    public void testAdd() {
        final ParcelUuid id = new ParcelUuid(UUID.randomUUID());

        try {
            mListener.onAdd(id);
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        verify(mNetworkBindingProcessor, times(1)).updateBindingStatus(false);
        verify(mEntityProcessor, times(1)).processEntities(id);
    }
}
