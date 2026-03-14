/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static com.mitsubishielectric.ahu.appservice.epm.service.ens.Const.AVB_LINK_QUERY;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    AvbInterfaceEntityProvider.class,
    Entity.class,
})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class AvbInterfaceEntityProviderTest {
    @Mock private IExtNetworkServiceBinder mExtNetworkServiceMock;

    private AvbInterfaceEntityProvider mUutAvbInterfaceEntityProvider;

    @Before
    public void setUp() {
        suppress(method(MLog.class, "i"));
        suppress(method(MLog.class, "w"));

        mUutAvbInterfaceEntityProvider =
                new AvbInterfaceEntityProvider(mExtNetworkServiceMock, AVB_LINK_QUERY);
    }

    @Test(expected = NullPointerException.class)
    public void on_null_first_parameter_constructor_must_throw_NullPointerException() {
        new AvbInterfaceEntityProvider(null, AVB_LINK_QUERY);
    }

    @Test(expected = NullPointerException.class)
    public void on_null_second_parameter_constructor_must_throw_NullPointerException() {
        new AvbInterfaceEntityProvider(null, AVB_LINK_QUERY);
    }

    @Test
    public void on_normal_execution_must_return_not_empty_Optional_with_entity()
            throws RemoteException {
        final List<Entity> givenEntityList = Collections.singletonList(mock(Entity.class));

        when(mExtNetworkServiceMock.getEntitiesByQuery(AVB_LINK_QUERY)).thenReturn(givenEntityList);

        final Optional<Entity> actualEntity = mUutAvbInterfaceEntityProvider.getEavbEntity();

        assertTrue(actualEntity.isPresent());
        final int FIRST_ELEMENT = 0;
        assertEquals(givenEntityList.get(FIRST_ELEMENT), actualEntity.get());
    }

    @Test
    public void if_ExtNetworkService_return_empty_list_uut_must_return_empty_Optional()
            throws RemoteException {
        final List<Entity> givenEntityList = Collections.emptyList();

        when(mExtNetworkServiceMock.getEntitiesByQuery(AVB_LINK_QUERY)).thenReturn(givenEntityList);

        final Optional<Entity> actualEntity = mUutAvbInterfaceEntityProvider.getEavbEntity();

        assertFalse(actualEntity.isPresent());
    }

    @Test
    public void if_ExtNetworkService_throw_RemoteException_uut_must_return_empty_Optional()
            throws RemoteException {
        when(mExtNetworkServiceMock.getEntitiesByQuery(AVB_LINK_QUERY))
                .thenThrow(RemoteException.class);

        final Optional<Entity> actualEntity = mUutAvbInterfaceEntityProvider.getEavbEntity();

        assertFalse(actualEntity.isPresent());
    }
}
