/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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
public class AvbInterfaceInfoProviderTest {
    @Mock private IAvbInterfaceEntityProvider mAvbInterfaceEntityProviderMock;

    private AvbInterfaceInfoProvider mUutAvbInterfaceInfoProvider;

    @Mock private Entity mEntityMock;

    @Before
    public void setUp() {
        mUutAvbInterfaceInfoProvider =
                new AvbInterfaceInfoProvider(mAvbInterfaceEntityProviderMock);

        final Optional<Entity> givenEntityOpt = Optional.of(mEntityMock);
        when(mAvbInterfaceEntityProviderMock.getEavbEntity()).thenReturn(givenEntityOpt);
    }

    @Test(expected = NullPointerException.class)
    public void on_null_parameter_constructor_must_throw_NullPointerException() {
        new AvbInterfaceInfoProvider(null);
    }

    @Test
    public void must_return_given_interface_status() {
        List<Boolean> givenInterfaceStatuses = Arrays.asList(true, false);
        for (final Boolean givenStatus : givenInterfaceStatuses) {
            when(mEntityMock.isAvailable()).thenReturn(givenStatus);
            if (givenStatus == true) {
                mUutAvbInterfaceInfoProvider.onUsbConnected();
            } else {
                mUutAvbInterfaceInfoProvider.onUsbDisconnected();
            }

            final boolean actualStatus = mUutAvbInterfaceInfoProvider.isEavbInterfaceConnected();

            assertEquals(givenStatus, actualStatus);
        }
    }

    @Test
    public void must_return_false_interface_status_on_empty_Entity_Optional() {
        final Optional<Entity> givenEntityOpt = Optional.empty();
        when(mAvbInterfaceEntityProviderMock.getEavbEntity()).thenReturn(givenEntityOpt);

        final boolean actualStatus = mUutAvbInterfaceInfoProvider.isEavbInterfaceConnected();

        assertFalse(actualStatus);
    }

    @Test
    public void must_return_true_if_onUsbConnected_was_called_entity_available() {
        when(mEntityMock.isAvailable()).thenReturn(true);
        mUutAvbInterfaceInfoProvider.onUsbConnected();

        final boolean actualStatus = mUutAvbInterfaceInfoProvider.isEavbInterfaceConnected();

        assertTrue(actualStatus);
    }

    @Test
    public void must_return_false_if_onUsbConnected_was_called_entity_not_available() {
        when(mEntityMock.isAvailable()).thenReturn(false);
        mUutAvbInterfaceInfoProvider.onUsbConnected();

        final boolean actualStatus = mUutAvbInterfaceInfoProvider.isEavbInterfaceConnected();

        assertFalse(actualStatus);
    }

    @Test
    public void must_return_true_if_onUsbDisconnected_was_called_entity_available() {
        when(mEntityMock.isAvailable()).thenReturn(true);
        mUutAvbInterfaceInfoProvider.onUsbDisconnected();

        final boolean actualStatus = mUutAvbInterfaceInfoProvider.isEavbInterfaceConnected();

        assertFalse(actualStatus);
    }

    @Test
    public void must_return_false_if_onUsbDisconnected_was_called_entity_not_available() {
        when(mEntityMock.isAvailable()).thenReturn(false);
        mUutAvbInterfaceInfoProvider.onUsbDisconnected();

        final boolean actualStatus = mUutAvbInterfaceInfoProvider.isEavbInterfaceConnected();

        assertFalse(actualStatus);
    }

    @Test
    public void must_request_entity_if_mEavbInterfaceState_not_set() {
        mUutAvbInterfaceInfoProvider.isEavbInterfaceConnected();

        verify(mAvbInterfaceEntityProviderMock, times(1)).getEavbEntity();
    }

    @Test
    public void must_return_false_if_onUsbDisconnected_was_called() {
        mUutAvbInterfaceInfoProvider.onUsbDisconnected();

        final boolean actualStatus = mUutAvbInterfaceInfoProvider.isEavbInterfaceConnected();

        assertFalse(actualStatus);
        verifyZeroInteractions(mAvbInterfaceEntityProviderMock);
    }

    @Test
    public void must_return_given_interface_name() {
        final String givenInterfaceName = "TEST";
        when(mEntityMock.getExtraData(Constants.ExtraData.IFNAME)).thenReturn(givenInterfaceName);

        final Optional<String> actualInterfaceNameOpt =
                mUutAvbInterfaceInfoProvider.getEavbInterfaceName();

        assertTrue(actualInterfaceNameOpt.isPresent());
        assertEquals(givenInterfaceName, actualInterfaceNameOpt.get());
    }

    @Test
    public void must_return_empty_Optional_interface_name_on_on_empty_Entity_Optional() {
        final Optional<Entity> givenEntityOpt = Optional.empty();
        when(mAvbInterfaceEntityProviderMock.getEavbEntity()).thenReturn(givenEntityOpt);

        final Optional<String> actualInterfaceNameOpt =
                mUutAvbInterfaceInfoProvider.getEavbInterfaceName();

        assertFalse(actualInterfaceNameOpt.isPresent());
    }

    @Test
    public void must_return_given_interface_uuid() {
        final ParcelUuid givenUuid = new ParcelUuid(UUID.randomUUID());
        when(mEntityMock.getId()).thenReturn(givenUuid);

        final Optional<ParcelUuid> actualInterfaceUuid = mUutAvbInterfaceInfoProvider.getEavbUuid();

        assertTrue(actualInterfaceUuid.isPresent());
        assertEquals(givenUuid, actualInterfaceUuid.get());
    }

    @Test
    public void must_return_empty_Optional_interface_uuid_on_empty_Entity_Optional() {
        final Optional<Entity> givenEntityOpt = Optional.empty();
        when(mAvbInterfaceEntityProviderMock.getEavbEntity()).thenReturn(givenEntityOpt);

        final Optional<ParcelUuid> actualInterfaceUuid = mUutAvbInterfaceInfoProvider.getEavbUuid();

        assertFalse(actualInterfaceUuid.isPresent());
    }
}
