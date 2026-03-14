/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.DIAGNOSTIC_PERMISSION;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentStateProviderInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentSubscriptionInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor.CurrentThreadExecutor;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

/** DdControlServiceAdapterTest. */
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class DdControlServiceAdapterTest {
    @Mock private JudgmentDisableInterface judgmentDisabler;

    @Mock private JudgmentSubscriptionInterface judgmentSubscriptionMock;

    @Mock private JudgmentStateProviderInterface judgmentStateProvidereMock;

    @Mock private Context context;

    @Mock private PackageManager packageManagerMock;

    private DdControlServiceAdapter controlServiceAdapter;

    private CurrentThreadExecutor mCurrentThreadExecutor;

    @Before
    public void init() {
        mockStatic(MLog.class);

        when(packageManagerMock.getNameForUid(anyInt())).thenReturn("Unit_test");
        when(context.getPackageManager()).thenReturn(packageManagerMock);
        mCurrentThreadExecutor = new CurrentThreadExecutor();
        controlServiceAdapter =
                new DdControlServiceAdapter(
                        judgmentSubscriptionMock,
                        judgmentStateProvidereMock,
                        judgmentDisabler,
                        context,
                        mCurrentThreadExecutor);
    }

    // Test for null arguments for constructor
    @Test(expected = NullPointerException.class)
    public void judgmentSubscriptionIsNull() {
        new DdControlServiceAdapter(
                null,
                judgmentStateProvidereMock,
                judgmentDisabler,
                context,
                mCurrentThreadExecutor);
    }

    @Test(expected = NullPointerException.class)
    public void judgmentDisablerIsNull() {
        new DdControlServiceAdapter(
                judgmentSubscriptionMock,
                judgmentStateProvidereMock,
                null,
                context,
                mCurrentThreadExecutor);
    }

    @Test(expected = NullPointerException.class)
    public void judgmentStateProviderIsNull() {
        new DdControlServiceAdapter(
                judgmentSubscriptionMock, null, judgmentDisabler, context, mCurrentThreadExecutor);
    }

    @Test(expected = NullPointerException.class)
    public void contextIsNull() {
        new DdControlServiceAdapter(
                judgmentSubscriptionMock,
                judgmentStateProvidereMock,
                judgmentDisabler,
                null,
                mCurrentThreadExecutor);
    }

    @Test(expected = NullPointerException.class)
    public void executorIsNull() {
        new DdControlServiceAdapter(
                judgmentSubscriptionMock,
                judgmentStateProvidereMock,
                judgmentDisabler,
                context,
                null);
    }

    // Testing properly state returning
    @Test
    public void getJudgmentState() throws RemoteException {
        ERestrictionState givenState = ERestrictionState.NOT_RESTRICTED;
        EJudgmentType givenType = EJudgmentType.Type1;
        when(judgmentStateProvidereMock.getState(givenType)).thenReturn(givenState);
        ERestrictionState result = controlServiceAdapter.getJudgmentState(givenType);
        assertEquals(givenState, result);

        givenState = ERestrictionState.RESTRICTED;
        givenType = EJudgmentType.Type6;
        when(judgmentStateProvidereMock.getState(givenType)).thenReturn(givenState);
        result = controlServiceAdapter.getJudgmentState(givenType);
        assertEquals(givenState, result);
    }

    // Testing properly method calling with args
    @Test
    public void subscribe() throws RemoteException {
        EJudgmentType givenJudgmentType = EJudgmentType.Type1;
        IJudgmentListener givenJudgmentListener = mock(IJudgmentListener.class);

        final int actual =
                controlServiceAdapter.subscribe(givenJudgmentType, givenJudgmentListener);

        Mockito.verify(judgmentSubscriptionMock)
                .subscribe(givenJudgmentType, givenJudgmentListener);
        assertEquals(ERR_SUCCESS, actual);
    }

    @Test
    public void subscribe_nullEJudgmentType() throws RemoteException {
        EJudgmentType givenJudgmentType = null;
        IJudgmentListener givenJudgmentListener = mock(IJudgmentListener.class);

        final int actual =
                controlServiceAdapter.subscribe(givenJudgmentType, givenJudgmentListener);

        Mockito.verifyZeroInteractions(judgmentSubscriptionMock);
        assertEquals(ERR_FAILED, actual);
    }

    @Test
    public void subscribe_nullIJudgmentListener() throws RemoteException {
        EJudgmentType givenJudgmentType = EJudgmentType.Type1;
        IJudgmentListener givenJudgmentListener = null;

        final int actual =
                controlServiceAdapter.subscribe(givenJudgmentType, givenJudgmentListener);

        Mockito.verifyZeroInteractions(judgmentSubscriptionMock);
        assertEquals(ERR_FAILED, actual);
    }

    // Testing properly method calling with args
    @Test
    public void unsubscribe() throws RemoteException {
        EJudgmentType givenJudgmentType = EJudgmentType.Type1;
        IJudgmentListener givenJudgmentListener = mock(IJudgmentListener.class);

        controlServiceAdapter.unsubscribe(givenJudgmentType, givenJudgmentListener);

        Mockito.verify(judgmentSubscriptionMock)
                .unsubscribe(givenJudgmentType, givenJudgmentListener);
    }

    @Test
    public void disable() throws RemoteException {
        controlServiceAdapter.disable();
        verify(judgmentDisabler, times(1)).toggleDisable(true);
        assertFalse(controlServiceAdapter.isDdControlEnabled());
    }

    @Test
    public void enable() throws RemoteException {
        when(judgmentDisabler.isDdControlEnabled()).thenReturn(true);
        controlServiceAdapter.enable();
        verify(judgmentDisabler, times(1)).toggleDisable(false);
        assertTrue(controlServiceAdapter.isDdControlEnabled());
    }

    @Test
    public void ddControlEnabledByDefault() throws RemoteException {
        when(judgmentDisabler.isDdControlEnabled()).thenReturn(true);
        assertTrue(controlServiceAdapter.isDdControlEnabled());
    }

    @Test
    public void enablePermissionDenied() throws RemoteException {
        when(context.checkPermission(eq(DIAGNOSTIC_PERMISSION), anyInt(), anyInt()))
                .thenReturn(PackageManager.PERMISSION_GRANTED);
        controlServiceAdapter.disable();
        when(context.checkPermission(eq(DIAGNOSTIC_PERMISSION), anyInt(), anyInt()))
                .thenReturn(PackageManager.PERMISSION_DENIED);
        controlServiceAdapter.enable();
        verify(judgmentDisabler, times(0)).toggleDisable(false);
        assertFalse(controlServiceAdapter.isDdControlEnabled());
    }

    @Test
    public void disablePermissionDenied() throws RemoteException {
        when(context.checkPermission(eq(DIAGNOSTIC_PERMISSION), anyInt(), anyInt()))
                .thenReturn(PackageManager.PERMISSION_DENIED);
        controlServiceAdapter.disable();
        when(judgmentDisabler.isDdControlEnabled()).thenReturn(true);
        assertTrue(controlServiceAdapter.isDdControlEnabled());
    }
}
