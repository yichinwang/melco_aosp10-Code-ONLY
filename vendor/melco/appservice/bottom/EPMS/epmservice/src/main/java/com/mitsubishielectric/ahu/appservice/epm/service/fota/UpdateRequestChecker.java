/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.IEndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceLinkStatusProvider;
import com.mitsubishielectric.ahu.appservice.lib.epm.EEndPointStatus;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateRequestResult;
import java.util.Objects;

/** The IUpdateRequestChecker class implements precondition checking for a FOTA update request */
public final class UpdateRequestChecker implements IUpdateRequestChecker {
    private final IAvbInterfaceLinkStatusProvider mAvbInterfaceLinkStatusProvider;
    private final IEndPointStatusHolder mEndPointStatusHolder;

    public UpdateRequestChecker(
            IAvbInterfaceLinkStatusProvider avbInterfaceLinkStatusProvider,
            IEndPointStatusHolder endPointStatusHolder) {
        mAvbInterfaceLinkStatusProvider =
                Objects.requireNonNull(
                        avbInterfaceLinkStatusProvider,
                        "EPMS: UpdateRequestChecker - constructor argument "
                                + "avbInterfaceLinkStatusProvider can't be null");
        mEndPointStatusHolder =
                Objects.requireNonNull(
                        endPointStatusHolder,
                        "EPMS: UpdateRequestChecker - constructor argument "
                                + "endPointStatusHolder can't be null");
    }

    @Override
    public EUpdateRequestResult checkUpdateRequest(String path) {
        // If Carline is INVALID, EndPointStatus will always be UNCONFIRMED as default
        // value, so ENDPOINT_DISCONNECTED is returned to FOTA/SWDL.
        if (mEndPointStatusHolder.getEndPointStatus() == EEndPointStatus.UNCONFIRMED
                || mEndPointStatusHolder.getEndPointStatus()
                        == EEndPointStatus.BOOTLOADER_IS_CORRUPTED) {
            return EUpdateRequestResult.ENDPOINT_DISCONNECTED;
        }
        return mAvbInterfaceLinkStatusProvider.isEavbInterfaceConnected()
                ? EUpdateRequestResult.NO_ERROR
                : EUpdateRequestResult.ENDPOINT_DISCONNECTED;
    }
}
