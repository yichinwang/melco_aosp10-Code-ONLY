/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.content.pm.PackageManager;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.diag.ISavedFwVersionGetter;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.IEndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.IUpdateRequestHandler;
import com.mitsubishielectric.ahu.appservice.lib.epm.EEndPointStatus;
import com.mitsubishielectric.ahu.appservice.lib.epm.EFwVersionRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.FwVersionResponse;
import com.mitsubishielectric.ahu.appservice.lib.epm.IEndPointManagerService;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({IEndPointManagerService.Stub.class, MLog.class})
public class EndPointManagerServiceImplTest {
    @Mock private Context mContextMock;

    @Mock private PackageManager mPackageManagerMock;

    @Mock private IEndPointStatusHolder mEndPointStatusHolderMock;

    @Mock private IUpdateRequestHandler mUpdateRequestHandlerMock;

    @Mock private IUpdateResultCallback mUpdateResultCallbackMock;

    @Mock private ISavedFwVersionGetter mSavedFwVersionGetterMock;

    private EndPointManagerServiceImpl mService;

    @Before
    public void setUp() {
        suppress(MemberMatcher.everythingDeclaredIn(IEndPointManagerService.Stub.class));
        mockStatic(MLog.class);

        when(mPackageManagerMock.getNameForUid(anyInt())).thenReturn("Unit_test");
        when(mContextMock.getPackageManager()).thenReturn(mPackageManagerMock);
        mService = new EndPointManagerServiceImpl(mContextMock);
    }

    @Test
    public void getEndPointStatusNull() {
        final EEndPointStatus result = mService.getEndPointStatus();
        assertNull(result);
        verifyZeroInteractions(mEndPointStatusHolderMock);
    }

    @Test
    public void getEndPointStatus() {
        final EEndPointStatus status = EEndPointStatus.NO_ERROR;
        when(mEndPointStatusHolderMock.getEndPointStatus()).thenReturn(status);

        mService.setEndPointStatusHolder(mEndPointStatusHolderMock);
        final EEndPointStatus result = mService.getEndPointStatus();
        verify(mEndPointStatusHolderMock).getEndPointStatus();
        assertEquals(result, status);
    }

    @Test
    public void startUpdateHandlerNotInitialized() {
        final EUpdateRequestResult result = mService.startUpdate("PATH", mUpdateResultCallbackMock);
        assertNull(result);
        verifyZeroInteractions(mUpdateRequestHandlerMock);
    }

    @Test
    public void startUpdateSuccess() {
        final EUpdateRequestResult updateResult = EUpdateRequestResult.NO_ERROR;
        when(mUpdateRequestHandlerMock.update(anyString(), any(IUpdateResultCallback.class)))
                .thenReturn(updateResult);

        mService.setUpdateRequestHandler(mUpdateRequestHandlerMock);
        final EUpdateRequestResult result = mService.startUpdate("PATH", mUpdateResultCallbackMock);
        verify(mUpdateRequestHandlerMock).update("PATH", mUpdateResultCallbackMock);
        assertEquals(result, updateResult);
    }

    @Test
    public void getFirmwareVersion() {
        final String mainVersion = "mainVersion";
        final String configurationVersion = "configurationVersion";

        FwVersion currentFwVersion = new FwVersion();
        currentFwVersion.main = mainVersion;
        currentFwVersion.configuration = configurationVersion;

        mService.setSavedFwVersionGetter(mSavedFwVersionGetterMock);
        when(mSavedFwVersionGetterMock.getFwVersion()).thenReturn(currentFwVersion);

        FwVersionResponse fwVersionResponse = new FwVersionResponse();
        EFwVersionRequestResult requestResult = mService.getFirmwareVersion(fwVersionResponse);

        assertEquals(requestResult, EFwVersionRequestResult.SUCCESS);
        assertEquals(fwVersionResponse.getMainVersion(), mainVersion);
        assertEquals(fwVersionResponse.getConfigurationVersion(), configurationVersion);
    }

    @Test
    public void getFirmwareVersionCurrentFwNotAvailableYet() {
        mService.setSavedFwVersionGetter(mSavedFwVersionGetterMock);
        when(mSavedFwVersionGetterMock.getFwVersion()).thenReturn(null);
        EFwVersionRequestResult requestResult =
                mService.getFirmwareVersion(new FwVersionResponse());
        assertEquals(requestResult, EFwVersionRequestResult.FAILURE);
    }

    @Test
    public void getFirmwareVersionSavedFwVersionGetterNotInitialized() {
        EFwVersionRequestResult requestResult =
                mService.getFirmwareVersion(new FwVersionResponse());
        assertEquals(requestResult, EFwVersionRequestResult.FAILURE);
    }
}
