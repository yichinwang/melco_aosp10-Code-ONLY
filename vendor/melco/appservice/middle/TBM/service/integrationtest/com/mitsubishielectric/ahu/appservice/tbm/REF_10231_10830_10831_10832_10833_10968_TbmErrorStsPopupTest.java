/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.ConfigProvider;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.popupinteraction.PopupEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames;
import com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.PopupDataBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.powermock.core.classloader.annotations.PrepareForTest;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@PrepareForTest({PopupDataBuilder.class, ConfigProvider.class})
public class REF_10231_10830_10831_10832_10833_10968_TbmErrorStsPopupTest extends PopupEnvironment {

    private static final int SOS_FAIL_POPUP_TEXT =
            hmi.common.resources.R.string.tbm_help_call_popup;
    private static final int BUB_FAIL_POPUP_TEXT =
            hmi.common.resources.R.string.tbm_bub_fail_message_help;
    private static final String HELP_TEXT = "HELP";

    private static final String ECALL_BUTTON_VARIANT_KEY =
            "PROXI_ECALL_BUTTON_VARIANT";
    private static final String PNET_ECALL_BUTTON_VARIANT_KEY =
            "PNET_PROXI_ECALL_BUTTON_VARIANT";
    private static final int SOS_BUTTON_VARIANT = 0;
    private static final int HELP_BUTTON_VARIANT = 1;

    private final Map<EArchitectureType, Map<InternalPopupNames, Integer>> mPopupSignalOffsetMap =
            new HashMap<>();
    private final Map<InternalPopupNames, Integer> mPopupPriorityMap = new HashMap<>();

    private EArchitectureType mArchitecture;
    private final AtomicInteger mButtonVariant = new AtomicInteger();

    @Override
    public void setExternalInteractions() throws Exception {
        super.setExternalInteractions();

        setUpResources();
        setUpRemoteViews();
        setUpVehicleConfigService();

        mButtonVariant.set(SOS_BUTTON_VARIANT);
        setVehicle(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        Map<InternalPopupNames, Integer> atlMiMap = new HashMap<>();
        atlMiMap.put(InternalPopupNames.BUB_MAINTENANCE_FAIL_STS_POPUP, 1);
        atlMiMap.put(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP, 1);
        atlMiMap.put(InternalPopupNames.GPS_FAIL_STS_POPUP, 4);
        atlMiMap.put(InternalPopupNames.SOS_FAIL_STS_POPUP, 13);
        atlMiMap.put(InternalPopupNames.SYSTEM_FAIL_STS_POPUP, 14);
        atlMiMap.put(InternalPopupNames.WIFI_FAIL_STS_POPUP, 15);

        Map<InternalPopupNames, Integer> pnetMap = new HashMap<>();
        pnetMap.put(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP, 0);
        pnetMap.put(InternalPopupNames.SOS_FAIL_STS_POPUP, 5);

        mPopupSignalOffsetMap.put(EArchitectureType.ATL_MI, atlMiMap);
        mPopupSignalOffsetMap.put(EArchitectureType.PNET, pnetMap);

        mPopupPriorityMap.put(InternalPopupNames.BUB_MAINTENANCE_FAIL_STS_POPUP, 7);
        mPopupPriorityMap.put(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP, 3);
        mPopupPriorityMap.put(InternalPopupNames.GPS_FAIL_STS_POPUP, 3);
        mPopupPriorityMap.put(InternalPopupNames.SOS_FAIL_STS_POPUP, 7);
        mPopupPriorityMap.put(InternalPopupNames.SYSTEM_FAIL_STS_POPUP, 7);
        mPopupPriorityMap.put(InternalPopupNames.WIFI_FAIL_STS_POPUP, 3);
    }

    @Override
    public void setVehicle(EArchitectureType architecture, EVehicleModel vehicle) {
        super.setVehicle(architecture, vehicle);
        mArchitecture = architecture;
    }

    @Test
    public void testTbmErrorStatusPopups() throws RemoteException {
        // ATL_MI, SOS_BUTTON_VARIANT
        waitNotifyStartComplete();
        testTbmErrorPopupSequence(InternalPopupNames.BUB_MAINTENANCE_FAIL_STS_POPUP);
        testTbmErrorPopupSequence(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP);
        testTbmErrorPopupSequence(InternalPopupNames.GPS_FAIL_STS_POPUP);
        testTbmErrorPopupSequence(InternalPopupNames.SOS_FAIL_STS_POPUP);
        testTbmErrorPopupSequence(InternalPopupNames.SYSTEM_FAIL_STS_POPUP);
        testTbmErrorPopupSequence(InternalPopupNames.WIFI_FAIL_STS_POPUP);

        restartTbmService(() -> {
            mButtonVariant.set(HELP_BUTTON_VARIANT);
            resetPopupCounter();
        });
        waitNotifyStartComplete();
        testTbmErrorPopupSequence(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP);
        testTbmErrorPopupSequence(InternalPopupNames.SOS_FAIL_STS_POPUP);

        restartTbmService(() -> {
            setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_DT23);
            mButtonVariant.set(SOS_BUTTON_VARIANT);
            resetPopupCounter();
        });
        waitNotifyStartComplete();
        testTbmErrorPopupSequence(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP);
        testTbmErrorPopupSequence(InternalPopupNames.SOS_FAIL_STS_POPUP);

        restartTbmService(() -> {
            mButtonVariant.set(HELP_BUTTON_VARIANT);
            resetPopupCounter();
        });
        waitNotifyStartComplete();
        testTbmErrorPopupSequence(InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP);
        testTbmErrorPopupSequence(InternalPopupNames.SOS_FAIL_STS_POPUP);
    }

    private void testTbmErrorPopupSequence(InternalPopupNames popupName) throws RemoteException {
        Mockito.clearInvocations(mPopupManager);
        Mockito.clearInvocations(mIsmService);

        // Show TBM Error popup in User ON state
        notifySystemState(ESystemState.FULL);
        sendFailStsPopupCommand(popupName, true);
        Mockito.verify(mPopupManager).show(any(), any());
        assertNotNull(mPopupReqInfo);
        int priority = mPopupPriorityMap.get(popupName);
        Assert.assertEquals(priority, mPopupReqInfo.getShowPriority());
        Assert.assertEquals(PopupConstants.DISPLAY_TIME_MIN, mPopupReqInfo.getDisplayTime());
        Assert.assertEquals(PopupConstants.REMOVAL_TYPE_REMAIN, mPopupReqInfo.getRemovalType());
        if (popupName == InternalPopupNames.SOS_FAIL_STS_POPUP
                || popupName == InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP) {
            verifyPopupText();
        }
        sendFailStsPopupCommand(popupName, true);
        Mockito.verifyNoMoreInteractions(mPopupManager);

        testCloseCurrentPopupByUserInteraction();
        sendFailStsPopupCommand(popupName, false);

        if (isUserOffPopup(popupName)) {
            testUserOffPopupBehavior(popupName);
        } else {
            testUserOnPopupBehavior(popupName);
        }
    }

    private void verifyPopupText() {
        RemoteViews views = mPopupReqInfo.getContent();
        assertNotNull(views);
        if (mButtonVariant.get() == SOS_BUTTON_VARIANT) {
            verify(views, never()).setTextViewText(anyInt(), eq(HELP_TEXT));
        } else if (mButtonVariant.get() == HELP_BUTTON_VARIANT) {
            verify(views).setTextViewText(anyInt(), eq(HELP_TEXT));
        }
    }

    private void testCloseCurrentPopupByUserInteraction() throws RemoteException {
        // Close TBM Error popup by user interaction
        int currentPopupId = mPopupInfoMap.get(mPopupReqInfo);
        mPopupNotificationListener.onStateChanged(
                PopupConstants.DISPLAY_STATUS_SHOW, 0, currentPopupId);
        Context context = mock(Context.class);
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn(TBM_POPUP_INTENT_ACTION_SOS_FAIL_STS_POPUP);
        when(intent.getIntExtra(TBM_POPUP_INTENT_ACTION_EXTRA, 0))
                .thenReturn(currentPopupId);
        mTbmPopupActionReceiver.onReceive(context, intent);
        Mockito.verify(mPopupManager).cancel(currentPopupId, true);
        Assert.assertNull(mPopupReqInfo);
    }

    private void testUserOffPopupBehavior(InternalPopupNames popupName) throws RemoteException {
        int priority = mPopupPriorityMap.get(popupName);

        // Show TBM Error popup in User OFF state
        notifySystemState(ESystemState.IDLE);
        setIsmECallErrorStatus(EECallErrorStatus.ON);
        sendFailStsPopupCommand(popupName, true);
        Mockito.verify(mPopupManager, Mockito.times(2)).show(any(), any());
        assertNotNull(mPopupReqInfo);
        int currentPopupId = mPopupInfoMap.get(mPopupReqInfo);
        mPopupNotificationListener.onStateChanged(
                PopupConstants.DISPLAY_STATUS_SHOW, 0, currentPopupId);
        Mockito.verify(mIsmService).eCallErrorStatusChanged(EECallErrorStatus.ON);
        Assert.assertEquals(priority, mPopupReqInfo.getShowPriority());
        Assert.assertEquals(PopupConstants.DISPLAY_TIME_MIN, mPopupReqInfo.getDisplayTime());
        Assert.assertEquals(PopupConstants.REMOVAL_TYPE_REMAIN, mPopupReqInfo.getRemovalType());

        // Close TBM Error popup by system state transition (IDLE -> FULL)
        setIsmECallErrorStatus(EECallErrorStatus.OFF);
        notifySystemState(ESystemState.FULL);
        Mockito.verify(mPopupManager).cancel(currentPopupId, true);
        Assert.assertNull(mPopupReqInfo);
    }

    private void testUserOnPopupBehavior(InternalPopupNames popupName) throws RemoteException {
        int priority = mPopupPriorityMap.get(popupName);

        // TBM Error popup is not shown in User OFF state
        notifySystemState(ESystemState.IDLE);
        sendFailStsPopupCommand(popupName, true);
        Mockito.verifyNoMoreInteractions(mPopupManager);
        Assert.assertNull(mPopupReqInfo);

        // TBM Error popup shown automatically by system state transition (IDLE -> FULL)
        notifySystemState(ESystemState.FULL);
        Mockito.verify(mPopupManager, Mockito.times(2)).show(any(), any());
        assertNotNull(mPopupReqInfo);
        int currentPopupId = mPopupInfoMap.get(mPopupReqInfo);
        mPopupNotificationListener.onStateChanged(
                PopupConstants.DISPLAY_STATUS_SHOW, 0, currentPopupId);
        Mockito.verify(mIsmService, Mockito.times(0))
                .eCallErrorStatusChanged(any(EECallErrorStatus.class));
        Assert.assertEquals(priority, mPopupReqInfo.getShowPriority());
        Assert.assertEquals(PopupConstants.DISPLAY_TIME_MIN, mPopupReqInfo.getDisplayTime());
        Assert.assertEquals(PopupConstants.REMOVAL_TYPE_REMAIN, mPopupReqInfo.getRemovalType());

        testCloseCurrentPopupByUserInteraction();
    }

    private boolean isUserOffPopup(InternalPopupNames popupName) {
        return popupName == InternalPopupNames.SOS_FAIL_STS_POPUP
                || popupName == InternalPopupNames.SYSTEM_FAIL_STS_POPUP;
    }

    private void sendFailStsPopupCommand(InternalPopupNames popupName, boolean failPresent)
            throws RemoteException {
        CpuCommand command = getFailStsCommand();
        if (failPresent) {
            int index = mPopupSignalOffsetMap.get(mArchitecture).get(popupName);
            byte data = (byte) (popupName == InternalPopupNames.BUB_DOWN_FAIL_STS_POPUP ? 2 : 1);
            command.data[index] = data;
        }
        mTbmNotificationHandler.onReceiveCmd(command);
    }

    private CpuCommand getFailStsCommand() {
        CpuCommand command = null;
        if (mArchitecture == EArchitectureType.ATL_MI) {
            command = new CpuCommand(0x40, 0x81, new byte[17]);
        } else if (mArchitecture == EArchitectureType.PNET) {
            command = new CpuCommand(0x40, 0x94, new byte[10]);
        }
        return command;
    }

    private void setUpResources() {
        when(mResources.getString(SOS_FAIL_POPUP_TEXT)).thenReturn(HELP_TEXT);
        when(mResources.getString(BUB_FAIL_POPUP_TEXT)).thenReturn(HELP_TEXT);
    }

    private void setUpVehicleConfigService() throws Exception {
        Answer<Integer> answer = invocation -> {
            VCByte vcByte = invocation.getArgument(1);
            vcByte.value = mButtonVariant.byteValue();
            return ERR_SUCCESS;
        };
        when(mVehicleConfigServiceReader.getByte(eq(ECALL_BUTTON_VARIANT_KEY), any()))
                .thenAnswer(answer);
        when(mVehicleConfigServiceReader.getByte(eq(PNET_ECALL_BUTTON_VARIANT_KEY), any()))
                .thenAnswer(answer);
    }
}
