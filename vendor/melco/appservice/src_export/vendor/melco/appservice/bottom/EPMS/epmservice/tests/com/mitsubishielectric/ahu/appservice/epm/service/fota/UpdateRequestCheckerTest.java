/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.IEndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceLinkStatusProvider;
import com.mitsubishielectric.ahu.appservice.lib.epm.EEndPointStatus;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateRequestResult;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class UpdateRequestCheckerTest {
    @Mock private IAvbInterfaceLinkStatusProvider mAvbInterfaceLinkStatusProviderMock;
    @Mock private IEndPointStatusHolder mEndpointStatusHolderMock;

    @InjectMocks private UpdateRequestChecker mUpdateRequestChecker;

    @Test(expected = NullPointerException.class)
    public void checkConstructorArgumentLinkStatusProviderIsNull() {
        new UpdateRequestChecker(null, mEndpointStatusHolderMock);
    }

    @Test(expected = NullPointerException.class)
    public void checkConstructorArgumentStatusHolderIsNull() {
        new UpdateRequestChecker(mAvbInterfaceLinkStatusProviderMock, null);
    }

    @Test
    public void checkUpdateRequestedEndpointStatusUnconfirmed() {
        when(mEndpointStatusHolderMock.getEndPointStatus()).thenReturn(EEndPointStatus.UNCONFIRMED);

        assertEquals(
                EUpdateRequestResult.ENDPOINT_DISCONNECTED,
                mUpdateRequestChecker.checkUpdateRequest("ANY_PATH"));
    }

    @Test
    public void checkUpdateRequestedEndpointStatusBootloaderCorrupted() {
        when(mEndpointStatusHolderMock.getEndPointStatus())
                .thenReturn(EEndPointStatus.BOOTLOADER_IS_CORRUPTED);

        assertEquals(
                EUpdateRequestResult.ENDPOINT_DISCONNECTED,
                mUpdateRequestChecker.checkUpdateRequest("ANY_PATH"));
    }

    @Test
    public void checkUpdateRequestUsbLinkIsConnected() {
        when(mEndpointStatusHolderMock.getEndPointStatus()).thenReturn(EEndPointStatus.NO_ERROR);
        when(mAvbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(true);

        assertEquals(
                EUpdateRequestResult.NO_ERROR,
                mUpdateRequestChecker.checkUpdateRequest("ANY_PATH"));
    }

    @Test
    public void checkUpdateRequestUsbLinkIsDisconnected() {
        when(mEndpointStatusHolderMock.getEndPointStatus()).thenReturn(EEndPointStatus.NO_ERROR);
        when(mAvbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(false);

        assertEquals(
                EUpdateRequestResult.ENDPOINT_DISCONNECTED,
                mUpdateRequestChecker.checkUpdateRequest("ANY_PATH"));
    }
}
