/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.FEATURE_NOT_AVAILABLE_EMERGENCY_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.GPS_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_CALL_IN_PROGRESS;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SOS_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.SYSTEM_FAIL_STS_POPUP;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.INVALID_SEQUENCE_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.TbmPopupConstants.TBM_POPUP_INTENT_ACTION_EXTRA;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.ConditionVariable;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.tbm.R;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

public class TbmPopupManagerTest {

    private IBacklightController mMockBackLightController = mock(IBacklightController.class);
    private PopupManager mMockPopupManager = mock(PopupManager.class);
    private IUserStatus mMockUserStatus = mock(IUserStatus.class);
    private IPopupDataStorage mMockPopupDataStorage = mock(IPopupDataStorage.class);
    private IPopupContainer mMockPopupContainer = mock(IPopupContainer.class);
    private ISequenceNumberGenerator mMockSequenceNumberGenerator =
            mock(ISequenceNumberGenerator.class);
    private Context mMockContext = mock(Context.class);

    private TbmPopupManager mTbmPopupManager;

    public TbmPopupManagerTest() {
        mTbmPopupManager = new TbmPopupManager(mMockBackLightController, mMockPopupManager,
                mMockUserStatus, mMockPopupDataStorage, mMockPopupContainer,
                mMockSequenceNumberGenerator, mMockContext);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new TbmPopupManager(null, mMockPopupManager, mMockUserStatus, mMockPopupDataStorage, mMockPopupContainer,
                mMockSequenceNumberGenerator, mMockContext);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg1() {
        new TbmPopupManager(mMockBackLightController, null, mMockUserStatus, mMockPopupDataStorage,
                mMockPopupContainer, mMockSequenceNumberGenerator, mMockContext);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg2() {
        new TbmPopupManager(mMockBackLightController, mMockPopupManager, null, mMockPopupDataStorage,
                mMockPopupContainer, mMockSequenceNumberGenerator, mMockContext);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg3() {
        new TbmPopupManager(mMockBackLightController, mMockPopupManager, mMockUserStatus, null,
                mMockPopupContainer, mMockSequenceNumberGenerator, mMockContext);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg4() {
        new TbmPopupManager(mMockBackLightController, mMockPopupManager, mMockUserStatus, mMockPopupDataStorage,
                null, mMockSequenceNumberGenerator, mMockContext);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg5() {
        new TbmPopupManager(mMockBackLightController, mMockPopupManager, mMockUserStatus, mMockPopupDataStorage,
                mMockPopupContainer, null, mMockContext);
    }

    @Test (expected = NullPointerException.class)
    public void createInstanceWithNullArg6() {
        new TbmPopupManager(mMockBackLightController, mMockPopupManager, mMockUserStatus, mMockPopupDataStorage,
                mMockPopupContainer, mMockSequenceNumberGenerator, null);
    }

    @Test
    public void testShowCallStatePopup() {
        mTbmPopupManager.show(InternalPopupNames.SOS_CALL_IN_PROGRESS);
        verify(mMockPopupDataStorage, times(1))
                .getCallStatePopupData(InternalPopupNames.SOS_CALL_IN_PROGRESS);
    }

    @Test
    public void showWithTurnOnBackLightSystemFailIdleState()
            throws RemoteException, NoSuchFieldException, IllegalAccessException {
        final InternalPopupNames internalPopupId = SYSTEM_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int firstSeqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        Field declaredField = TbmPopupManager.class.getDeclaredField("mCurrentSystemState");
        boolean accessible = declaredField.isAccessible();
        declaredField.setAccessible(true);
        declaredField.set(mTbmPopupManager, ESystemState.IDLE);
        declaredField.setAccessible(accessible);

        when(mMockUserStatus.isUserOff()).thenReturn(true);
        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, firstSeqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, firstSeqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupManager.show((ExtPopupReqInfo) any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(firstSeqNumber);

        mTbmPopupManager.show(internalPopupId);
        verify(mMockPopupDataStorage, times(1)).getTbmErrorPopupData(internalPopupId, firstSeqNumber);
        verify(mMockBackLightController, times(1)).turnOn();
        verify(mMockPopupManager, times(1)).show(eq(reqInfo), any());
        verify(mMockPopupContainer, times(1)).add(externalPopupId, firstSeqNumber, true);
    }

    @Test
    public void showWithTurnOnBackLightSystemFailStandbyState()
            throws RemoteException, NoSuchFieldException, IllegalAccessException {
        final InternalPopupNames internalPopupId = SYSTEM_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int firstSeqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        Field declaredField = TbmPopupManager.class.getDeclaredField("mCurrentSystemState");
        boolean accessible = declaredField.isAccessible();
        declaredField.setAccessible(true);
        declaredField.set(mTbmPopupManager, ESystemState.STANDBY);
        declaredField.setAccessible(accessible);

        when(mMockUserStatus.isUserOff()).thenReturn(true);
        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, firstSeqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, firstSeqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupManager.show((ExtPopupReqInfo) any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue())
                .thenReturn(firstSeqNumber);

        mTbmPopupManager.show(internalPopupId);
        verify(mMockPopupDataStorage, times(1))
                .getTbmErrorPopupData(internalPopupId, firstSeqNumber);
        verify(mMockBackLightController, times(0)).turnOn();
        verify(mMockPopupManager, times(1)).show(eq(reqInfo), any());
        verify(mMockPopupContainer, times(1)).add(externalPopupId, firstSeqNumber, false);
    }

    @Test
    public void showWithTurnOnBackLightSosFailStandbyState() throws RemoteException {
        final InternalPopupNames internalPopupId = SOS_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int firstSeqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        when(mMockUserStatus.isUserOff()).thenReturn(true);
        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, firstSeqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, firstSeqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupManager.show((ExtPopupReqInfo) any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue())
                .thenReturn(firstSeqNumber);

        mTbmPopupManager.show(internalPopupId);
        verify(mMockPopupDataStorage, times(1))
                .getTbmErrorPopupData(internalPopupId, firstSeqNumber);
        verify(mMockPopupManager, times(1)).show(eq(reqInfo), any());
    }

    @Test
    public void showWithoutTurnOnBackLight() throws RemoteException {
        final InternalPopupNames internalPopupId = BUB_DOWN_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int seqNumber = 200;

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, null));
        when(mMockPopupManager.show((ExtPopupReqInfo) any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        mTbmPopupManager.show(internalPopupId);

        verify(mMockPopupDataStorage, times(1)).getTbmErrorPopupData(internalPopupId, seqNumber);
        verify(mMockBackLightController, never()).turnOn();
        verify(mMockPopupManager, times(1)).show((ExtPopupReqInfo) any(), any());
        verify(mMockPopupContainer, times(1)).add(externalPopupId, seqNumber, false);
    }

    @Test
    public void testShowUserInteractionPopup() throws RemoteException {
        final InternalPopupNames internalPopupId = FEATURE_NOT_AVAILABLE_EMERGENCY_CALL;
        final int externalPopupId = 100;
        final int seqNumber = 200;

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, null));
        when(mMockPopupManager.show((ExtPopupReqInfo) any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        mTbmPopupManager.show(internalPopupId);

        verify(mMockPopupDataStorage, times(1)).getTbmErrorPopupData(internalPopupId, seqNumber);
        verify(mMockBackLightController, never()).turnOn();
        verify(mMockPopupManager, times(1)).show((ExtPopupReqInfo) any(), any());
        verify(mMockPopupContainer, times(1)).add(externalPopupId, seqNumber, false);
    }

    @Test
    public void testFeatureNotAvailablePopupDoubleClickHandling() throws RemoteException {
        final InternalPopupNames internalPopupId = FEATURE_NOT_AVAILABLE_EMERGENCY_CALL;
        final int externalPopupId = 100;
        final int seqNumber = 200;

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, null));
        doAnswer(invocation -> {
            ExtPopupNotificationListener listener = invocation.getArgument(1);
            listener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 0, 0);
            return externalPopupId;
        }).when(mMockPopupManager).show(any(), any());
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        mTbmPopupManager.show(internalPopupId);
        verify(mMockPopupDataStorage, times(1)).getTbmErrorPopupData(internalPopupId, seqNumber);
        verify(mMockBackLightController, never()).turnOn();
        verify(mMockPopupManager, times(1)).show(any(), any());
        verify(mMockPopupContainer, times(1)).add(externalPopupId, seqNumber, false);

        mTbmPopupManager.show(internalPopupId);
        verifyNoMoreInteractions(mMockPopupDataStorage);
        verifyNoMoreInteractions(mMockPopupManager);
        verifyNoMoreInteractions(mMockPopupContainer);
    }

    @Test
    public void showWithException() throws RemoteException {
        final InternalPopupNames internalPopupId = BUB_DOWN_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int seqNumber = 200;

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, null));
        when(mMockPopupManager.show((ExtPopupReqInfo) any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);
        when(mMockPopupManager.show((ExtPopupReqInfo) any(), any())).thenThrow(
                new RemoteException("error"));

        mTbmPopupManager.show(internalPopupId);

        verify(mMockPopupDataStorage, times(1)).getTbmErrorPopupData(internalPopupId, seqNumber);
        verify(mMockBackLightController, never()).turnOn();
        verify(mMockPopupManager, times(1)).show((ExtPopupReqInfo) any(), any());
        verifyZeroInteractions(mMockPopupContainer);
    }

    @Test
    public void showWithBadInternalPopupId() throws RemoteException {
        final InternalPopupNames internalPopupId = BUB_DOWN_FAIL_STS_POPUP;
        final int seqNumber = 200;

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber)).thenReturn(null);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        mTbmPopupManager.show(internalPopupId);

        verify(mMockPopupDataStorage, times(1)).getTbmErrorPopupData(internalPopupId, seqNumber);
        verify(mMockUserStatus, never()).isUserOff();
        verify(mMockBackLightController, never()).turnOn();
        verify(mMockPopupManager, never()).show((ExtPopupReqInfo) any(), any());
        verify(mMockPopupContainer, never()).add(anyInt(), anyInt(), anyBoolean());
    }

    @Test
    public void receiveCallbackForClosePopup() {
        // Setup
        final int sequenceNumber = 123;
        final int defaultSequenceNumber = 0;

        Intent intentMock = mock(Intent.class);
        when(intentMock.getIntExtra(TBM_POPUP_INTENT_ACTION_EXTRA, defaultSequenceNumber))
                .thenReturn(sequenceNumber);

        // Capture callback
        ArgumentCaptor<BroadcastReceiver> broadcastReceiverArgumentCaptor = ArgumentCaptor.forClass(
                BroadcastReceiver.class);
        verify(mMockContext, times(1)).registerReceiver(broadcastReceiverArgumentCaptor.capture(),
                any());

        // Test
        broadcastReceiverArgumentCaptor.getValue().onReceive(mMockContext, intentMock);
        verify(mMockPopupContainer, times(1)).removeBySequenceId(sequenceNumber);
    }

    @Test
    public void receiveCallbackForClosePopupWithDefaultSequenceId() {
        // Setup
        Intent intentMock = mock(Intent.class);

        // Capture callback
        ArgumentCaptor<BroadcastReceiver> broadcastReceiverArgumentCaptor = ArgumentCaptor.forClass(
                BroadcastReceiver.class);
        verify(mMockContext, times(1)).registerReceiver(broadcastReceiverArgumentCaptor.capture(),
                any());

        // Test
        broadcastReceiverArgumentCaptor.getValue().onReceive(mMockContext, intentMock);
        verifyZeroInteractions(mMockPopupContainer);
    }

    @Test
    public void testBroadcastReceiverStatusBarPopupStartAppSuccessfully() {
        Intent intentMock = mock(Intent.class);
        Intent launchMock = mock(Intent.class);
        when(intentMock.getAction()).thenReturn(TbmPopupConstants.TBM_STATUS_BAR_POPUP_ACTION);
        when(intentMock.getStringExtra(TbmPopupConstants.CALL_APP_PACKAGE))
                .thenReturn(TbmPopupConstants.SOS_CALL_APP_PACKAGE_NAME);
        PackageManager packageManager = mock(PackageManager.class);
        when(packageManager.getLaunchIntentForPackage(TbmPopupConstants.SOS_CALL_APP_PACKAGE_NAME))
                .thenReturn(launchMock);
        when(mMockContext.getPackageManager()).thenReturn(packageManager);

        ArgumentCaptor<BroadcastReceiver> broadcastReceiverArgumentCaptor
                = ArgumentCaptor.forClass(BroadcastReceiver.class);
        verify(mMockContext, times(1))
                .registerReceiver(broadcastReceiverArgumentCaptor.capture(), any());

        broadcastReceiverArgumentCaptor.getValue().onReceive(mMockContext, intentMock);
        verify(launchMock, times(1)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        verify(mMockContext, times(1)).startActivity(launchMock);
    }

    @Test
    public void testBroadcastReceiverStatusBarPopupCallAppPackageNotFound() {
        Intent intentMock = mock(Intent.class);
        when(intentMock.getAction()).thenReturn(TbmPopupConstants.TBM_STATUS_BAR_POPUP_ACTION);
        when(intentMock.getStringExtra(TbmPopupConstants.CALL_APP_PACKAGE))
                .thenReturn(TbmPopupConstants.SOS_CALL_APP_PACKAGE_NAME);
        PackageManager packageManager = mock(PackageManager.class);
        when(packageManager.getLaunchIntentForPackage(TbmPopupConstants.SOS_CALL_APP_PACKAGE_NAME))
                .thenReturn(null);
        when(mMockContext.getPackageManager()).thenReturn(packageManager);

        ArgumentCaptor<BroadcastReceiver> broadcastReceiverArgumentCaptor
                = ArgumentCaptor.forClass(BroadcastReceiver.class);
        verify(mMockContext, times(1))
                .registerReceiver(broadcastReceiverArgumentCaptor.capture(), any());

        broadcastReceiverArgumentCaptor.getValue().onReceive(mMockContext, intentMock);
        verify(mMockContext, times(0)).startActivity(any());
    }

    @Test
    public void PopupNotificationListener_onStateChangedWithDispStatus()
            throws ClassNotFoundException, NoSuchMethodException, IllegalAccessException,
            InvocationTargetException, InstantiationException {
        final int displayStatus = PopupConstants.DISPLAY_STATUS_DISPOSE;

        ExtPopupNotificationListener listener = createListener(SOS_FAIL_STS_POPUP);

        final int extInfo = 0x00;
        final int receiptNumber = 0x13;

        listener.onStateChanged(displayStatus, extInfo, receiptNumber);
        verifyZeroInteractions(mMockPopupContainer);
    }

    @Test
    public void PopupNotificationListener_onStateChangedWithDispStatusErrorPopup()
            throws ClassNotFoundException, NoSuchMethodException, IllegalAccessException,
            InvocationTargetException, InstantiationException {
        final int displayStatus = PopupConstants.DISPLAY_STATUS_DISPOSE;

        ExtPopupNotificationListener listener = createListener(SOS_FAIL_STS_POPUP);

        final int extInfo = 0x00;
        final int receiptNumber = 0x13;

        listener.onStateChanged(displayStatus, extInfo, receiptNumber);
        verifyZeroInteractions(mMockPopupContainer);
    }

    @Test
    public void PopupNotificationListener_onStateChangedWithoutDispStatus()
            throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException,
            InstantiationException, IllegalAccessException {
        final int displayStatus = PopupConstants.DISPLAY_STATUS_DISPOSE + 1;

        final int extInfo = 0x00;
        final int receiptNumber = 0x13;

        ExtPopupNotificationListener listener = createListener(SOS_FAIL_STS_POPUP);
        listener.onStateChanged(displayStatus, extInfo, receiptNumber);
        verifyZeroInteractions(mMockPopupContainer);
    }

    @Test
    public void testRemovePopupCallStatePopup() {
        int sequenceId = 42;
        when(mMockPopupContainer.removeBySequenceId(sequenceId)).thenReturn(true);
        mTbmPopupManager.remove(sequenceId, false);
        verify(mMockPopupContainer, times(1)).removeBySequenceId(sequenceId);
        verifyZeroInteractions(mMockPopupManager);
        verifyNoMoreInteractions(mMockPopupContainer);
    }

    @Test
    public void testRemovePopupErrorPopup() {
        int sequenceId = 42;
        when(mMockPopupContainer.removeBySequenceId(sequenceId)).thenReturn(true);
        mTbmPopupManager.remove(sequenceId, true);
        verify(mMockPopupContainer, times(1)).removeBySequenceId(sequenceId);
        verifyZeroInteractions(mMockPopupManager);
        verifyNoMoreInteractions(mMockPopupContainer);
    }

    @Test
    public void testPopupsQueueManagement() throws RemoteException {
        int firstPopupId = 0;
        int secondPopupId = 1;
        int thirdPopupId = 2;
        int callStatePopupId = 3;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        PopupData firstPopupData = new PopupData(true, true,
                R.layout.one_button_popup_with_three_message_tbm, reqInfo);
        PopupData secondPopupData = new PopupData(false, false,
                R.layout.one_button_popup_with_three_message_tbm, reqInfo);
        PopupData thirdPopupData = new PopupData(false, false,
                R.layout.one_button_popup_with_three_message_tbm, reqInfo);
        PopupData callStatePopupData = new PopupData(false, false,
                R.layout.one_button_popup_with_three_message_tbm, reqInfo);

        when(mMockSequenceNumberGenerator.getNextValue())
                .thenReturn(firstPopupId)
                .thenReturn(secondPopupId)
                .thenReturn(thirdPopupId)
                .thenReturn(callStatePopupId);
        when(mMockPopupManager.show(eq(reqInfo), any()))
                .thenReturn(firstPopupId)
                .thenReturn(secondPopupId)
                .thenReturn(callStatePopupId)
                .thenReturn(thirdPopupId);
        when(mMockPopupDataStorage.getTbmErrorPopupData(eq(SYSTEM_FAIL_STS_POPUP), anyInt()))
                .thenReturn(firstPopupData);
        when(mMockPopupDataStorage.getTbmErrorPopupData(eq(BUB_DOWN_FAIL_STS_POPUP), anyInt()))
                .thenReturn(secondPopupData);
        when(mMockPopupDataStorage.getTbmErrorPopupData(eq(GPS_FAIL_STS_POPUP), anyInt()))
                .thenReturn(thirdPopupData);
        when(mMockPopupDataStorage.getCallStatePopupData(SOS_CALL_IN_PROGRESS))
                .thenReturn(callStatePopupData);
        when(mMockPopupContainer.removeBySequenceId(firstPopupId)).thenReturn(true);
        when(mMockPopupContainer.removeByPopupId(secondPopupId)).thenReturn(true);

        assertEquals(firstPopupId, mTbmPopupManager.show(SYSTEM_FAIL_STS_POPUP));
        assertEquals(INVALID_SEQUENCE_ID, mTbmPopupManager.show(SYSTEM_FAIL_STS_POPUP));
        verify(mMockPopupContainer, times(1))
                .add(eq(firstPopupId), eq(firstPopupId), anyBoolean());
        assertEquals(TbmPopupConstants.INVALID_SEQUENCE_ID,
                mTbmPopupManager.show(BUB_DOWN_FAIL_STS_POPUP));
        assertEquals(TbmPopupConstants.INVALID_SEQUENCE_ID,
                mTbmPopupManager.show(BUB_DOWN_FAIL_STS_POPUP));
        verify(mMockPopupContainer, times(0))
                .add(eq(secondPopupId), eq(secondPopupId), anyBoolean());

        assertEquals(TbmPopupConstants.INVALID_SEQUENCE_ID,
                mTbmPopupManager.show(GPS_FAIL_STS_POPUP));

        mTbmPopupManager.remove(firstPopupId, true);
        verify(mMockPopupContainer, times(1))
                .removeBySequenceId(firstPopupId);
        verify(mMockPopupContainer, times(1))
                .add(eq(secondPopupId), anyInt(), anyBoolean());

        assertEquals(callStatePopupId, mTbmPopupManager.show(SOS_CALL_IN_PROGRESS));
        verify(mMockPopupContainer, times(1))
                .add(eq(callStatePopupId), eq(callStatePopupId), anyBoolean());
    }

    @Test
    public void testClear() {
        mTbmPopupManager.clear();
        verify(mMockPopupContainer, times(1)).clear(true);
        verifyNoMoreInteractions(mMockPopupContainer);
    }

    @Test
    public void testPostponedPopupForIdleSystemState() throws RemoteException {
        final InternalPopupNames internalPopupId = SYSTEM_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int seqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, seqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupManager.show(any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        ISystemStateListener systemStateListener = mTbmPopupManager.getSystemStateListener();
        systemStateListener.onSystemStateChange(ESystemState.STANDBY);
        mTbmPopupManager.schedule(internalPopupId);
        verifyZeroInteractions(mMockPopupContainer);

        systemStateListener.onSystemStateChange(ESystemState.IDLE);
        verify(mMockPopupContainer, times(1))
                .add(externalPopupId, seqNumber, true);
    }

    @Test
    public void testPostponedPopupForFullSystemState() throws RemoteException {
        final InternalPopupNames internalPopupId = BUB_DOWN_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int seqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, reqInfo));
        when(mMockPopupManager.show(any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        ISystemStateListener systemStateListener = mTbmPopupManager.getSystemStateListener();
        systemStateListener.onSystemStateChange(ESystemState.IDLE);
        mTbmPopupManager.schedule(internalPopupId);
        verifyZeroInteractions(mMockPopupContainer);

        systemStateListener.onSystemStateChange(ESystemState.FULL);
        verify(mMockPopupContainer, times(1))
                .add(externalPopupId, seqNumber, false);
    }

    @Test
    public void testPostponedPopupCancellationUponCanSignalChange() throws RemoteException {
        final InternalPopupNames internalPopupId = BUB_DOWN_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int seqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, reqInfo));
        when(mMockPopupManager.show(any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        ISystemStateListener systemStateListener = mTbmPopupManager.getSystemStateListener();
        systemStateListener.onSystemStateChange(ESystemState.IDLE);

        // BUBFailSts=1
        mTbmPopupManager.schedule(internalPopupId);
        verifyZeroInteractions(mMockPopupContainer);

        // BUBFailSts=0
        mTbmPopupManager.cancelQueuedPopup(internalPopupId);
        verifyZeroInteractions(mMockPopupContainer);

        systemStateListener.onSystemStateChange(ESystemState.FULL);
        verifyZeroInteractions(mMockPopupContainer);
    }

    @Test
    public void testSchedulePopupDuringAppropriateSystemState() throws RemoteException {
        final InternalPopupNames internalPopupId = BUB_DOWN_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int seqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, seqNumber))
                .thenReturn(new PopupData(false, false, 0, reqInfo));
        when(mMockPopupManager.show(any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        ISystemStateListener systemStateListener = mTbmPopupManager.getSystemStateListener();
        systemStateListener.onSystemStateChange(ESystemState.FULL);
        mTbmPopupManager.schedule(internalPopupId);
        verify(mMockPopupContainer, times(1))
                .add(externalPopupId, seqNumber, false);
    }

    @Test
    public void testIdleToFullTransition() throws RemoteException {
        when(mMockBackLightController.isBacklightRequested()).thenReturn(true);
        ISystemStateListener systemStateListener = mTbmPopupManager.getSystemStateListener();
        systemStateListener.onSystemStateChange(ESystemState.IDLE);
        systemStateListener.onSystemStateChange(ESystemState.FULL);
        verify(mMockPopupContainer, times(1)).clear(false);
    }

    @Test
    public void testStandbyToTimedTransition() throws RemoteException {
        when(mMockBackLightController.isBacklightRequested()).thenReturn(false);
        ISystemStateListener systemStateListener = mTbmPopupManager.getSystemStateListener();
        systemStateListener.onSystemStateChange(ESystemState.STANDBY);
        systemStateListener.onSystemStateChange(ESystemState.TIMED);
        verifyZeroInteractions(mMockPopupContainer);
    }

    @Test
    public void testShowSosFailPopupDuringStandby() throws RemoteException {
        final InternalPopupNames internalPopupId = SOS_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int seqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, seqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupManager.show(any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        when(mMockBackLightController.isBacklightRequested()).thenReturn(true);
        ISystemStateListener systemStateListener = mTbmPopupManager.getSystemStateListener();
        systemStateListener.onSystemStateChange(ESystemState.IDLE);
        systemStateListener.onSystemStateChange(ESystemState.STANDBY);
        mTbmPopupManager.schedule(internalPopupId);
        systemStateListener.onSystemStateChange(ESystemState.TIMED);
        verify(mMockPopupContainer, times(1))
                .add(externalPopupId, seqNumber, true);
        verify(mMockPopupContainer, times(1)).clear(false);
    }

    @Test
    public void testShowSosFailPopupDuringIdle() throws RemoteException {
        final InternalPopupNames internalPopupId = SOS_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int seqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, seqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupManager.show(any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        when(mMockBackLightController.isBacklightRequested()).thenReturn(true);
        ISystemStateListener systemStateListener = mTbmPopupManager.getSystemStateListener();
        systemStateListener.onSystemStateChange(ESystemState.IDLE);
        mTbmPopupManager.schedule(internalPopupId);
        systemStateListener.onSystemStateChange(ESystemState.FULL);
        verify(mMockPopupContainer, times(1))
                .add(externalPopupId, seqNumber, true);
        verify(mMockPopupContainer, times(1)).clear(false);
    }

    @Test
    public void testShowSosFailPopupStandbyToFullTransition() throws RemoteException {
        final InternalPopupNames internalPopupId = SOS_FAIL_STS_POPUP;
        final int externalPopupId = 100;
        final int seqNumber = 200;
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        when(mMockPopupDataStorage.getTbmErrorPopupData(internalPopupId, seqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupDataStorage.getFullScreenPopup(internalPopupId, seqNumber))
                .thenReturn(new PopupData(true, true, 0, reqInfo));
        when(mMockPopupManager.show(any(), any())).thenReturn(externalPopupId);
        when(mMockSequenceNumberGenerator.getNextValue()).thenReturn(seqNumber);

        when(mMockBackLightController.isBacklightRequested()).thenReturn(true);
        ISystemStateListener systemStateListener = mTbmPopupManager.getSystemStateListener();
        systemStateListener.onSystemStateChange(ESystemState.STANDBY);
        mTbmPopupManager.schedule(internalPopupId);
        systemStateListener.onSystemStateChange(ESystemState.FULL);
        verify(mMockPopupContainer, times(1))
                .add(externalPopupId, seqNumber, true);
        verify(mMockPopupContainer, times(1))
                .add(externalPopupId, seqNumber, false);
        verify(mMockPopupContainer, times(1)).clear(false);
    }

    private ExtPopupNotificationListener createListener(InternalPopupNames popupName)
            throws ClassNotFoundException, NoSuchMethodException, IllegalAccessException,
            InvocationTargetException, InstantiationException {
        Class<?> innerClazz = Class.forName(
                TbmPopupManager.class.getName() + "$PopupEventListener");
        Constructor<?> constructor = innerClazz.getDeclaredConstructor(
                TbmPopupManager.class, ConditionVariable.class, InternalPopupNames.class);
        constructor.setAccessible(true);
        ConditionVariable conditionVariable = new ConditionVariable();
        return (ExtPopupNotificationListener) constructor.newInstance(
                mTbmPopupManager, conditionVariable, popupName);
    }
}
