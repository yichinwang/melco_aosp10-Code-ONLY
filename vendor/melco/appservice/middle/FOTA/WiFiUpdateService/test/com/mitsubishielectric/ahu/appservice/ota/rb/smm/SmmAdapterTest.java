/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.smm;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.appservice.ota.rb.manager.UpdateStateManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.OuterFacade;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
public class SmmAdapterTest {

    @Mock private FOTAStateMachine mockFotaStateMachine;
    @Mock private Context mockContext;
    @Mock private Intent mockIntent;
    @Mock private OuterFacade mOuterFacade;
    private SmmAdapter mSmmAdapter;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(mockFotaStateMachine.getContext()).thenReturn(mockContext);
        when(mOuterFacade.getUpdateStateManager()).thenReturn(mock(UpdateStateManager.class));
        mSmmAdapter = new SmmAdapter(mockFotaStateMachine, mOuterFacade);
    }

    @Test
        public void onReceiveOneArgumentFunction() throws Exception {

        String eventName;
        SMMessage msg;
        List <Object[]> LIST = Arrays.asList(new Object[][] {
                        {"B2D_DM_ABORTED_UI", SMMessage.SM_MESSAGE_B2D_DM_ABORTED_UI},
                        {"B2D_SET_DL_COMPLETED_ICON", SMMessage.SM_MESSAGE_B2D_SET_DL_COMPLETED_ICON},
                        {"B2D_DM_COMPLETED_UI", SMMessage.SM_MESSAGE_B2D_DM_COMPLETED_UI},
                        {"B2D_SCOMO_FLOW_END_UI", SMMessage.SM_MESSAGE_B2D_SCOMO_FLOW_END_UI},
                        {"B2D_SCOMO_DL_INIT", SMMessage.SM_MESSAGE_B2D_SCOMO_DL_INIT} ,
                        {"B2D_DM_STARTED_UI", SMMessage.SM_MESSAGE_B2D_DM_STARTED_UI},
                        {"B2D_SCOMO_DL_CANCELED_UI", SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CANCELED_UI},
                        {"B2D_DL_INST_ERROR_UI", SMMessage.SM_MESSAGE_B2D_DL_INST_ERROR_UI},
                        {"B2D_ECU_READY_TO_SYNC", SMMessage.SM_MESSAGE_B2D_ECU_READY_TO_SYNC},
                        {"B2D_SYNC_ECU_HW_REQUEST", SMMessage.SM_MESSAGE_B2D_SYNC_ECU_HW_REQUEST},
                        {"B2D_HW_SYNC_INV_DONE", SMMessage.SM_MESSAGE_B2D_HW_SYNC_INV_DONE},
                        {"B2D_DL_STARTED", SMMessage.SM_MESSAGE_B2D_DL_STARTED},
                        {"B2D_ECU_GET_NEXT_COMP_REQUEST", SMMessage.SM_MESSAGE_B2D_ECU_GET_NEXT_COMP_REQUEST},
                        {"B2D_ECU_INSTALL_COMP_REQUEST", SMMessage.SM_MESSAGE_B2D_ECU_INSTALL_COMP_REQUEST},
                        {"B2D_SCOMO_NOTIFY_DL_UI", SMMessage.SM_MESSAGE_B2D_SCOMO_NOTIFY_DL_UI},
                        {"B2D_FINAL_DP_RESULT_UI", SMMessage.SM_MESSAGE_B2D_FINAL_DP_RESULT_UI}
                });

        for(int i = 0; i < LIST.size(); i++) {
            Object[] obj = LIST.get(i);
            eventName = (String)obj[0];
            msg = (SMMessage)obj[1];
            PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
            when(mockIntent.getStringExtra(any(String.class))).thenReturn(eventName);
            doNothing().when(mockFotaStateMachine).sendSMMessage(eq(msg));

            mSmmAdapter.onReceive(mockContext, mockIntent);
            verify(mockFotaStateMachine).sendSMMessage(eq(msg));
        }
    }

    @Test
    public void onReceiveThrowsNumberFormatException() throws Exception {
        final String CASEVALUE = "B2D_SCOMO_INS_CONFIRM_UI";
        final SMMessage MSG = SMMessage.SM_MESSAGE_B2D_SCOMO_INS_CONFIRM_UI;
        final String estimatedInstallationTime = "DMA_VAR_ESTIMATED_INSTALLATION_TIME";

        PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
        when(mockIntent.getStringExtra(any(String.class))).thenReturn(CASEVALUE);
        when(mockIntent.getStringExtra(eq(estimatedInstallationTime))).thenReturn("None");
        doNothing().when(mockFotaStateMachine).sendSMMessage(any(SMMessage.class), anyInt(), anyInt(), any());

        mSmmAdapter.onReceive(mockContext, mockIntent);
        verify(mockFotaStateMachine).sendSMMessage(eq(MSG), any(InsConfirmUi.class));
    }

    @Test
    public void onReceiveTwoArgumentFunction() throws Exception {

        String eventName;
        SMMessage msg;
        final List <Object[]> LIST = Arrays.asList( new Object[][]{
                {"B2D_DNLD_FAILURE", SMMessage.SM_MESSAGE_B2D_DNLD_FAILURE, /* out param */},
                {"B2D_SCOMO_INSTALL_DONE", SMMessage.SM_MESSAGE_B2D_SCOMO_INSTALL_DONE, /* out param */},
                {"B2D_SCOMO_DL_PAUSED_UI", SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PAUSED_UI}
        });

        for(int i = 0; i<LIST.size(); i++) {
            Object[] obj = LIST.get(i);
            eventName = (String)obj[0];
            msg = (SMMessage)obj[1];
            PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);

            when(mockIntent.getStringExtra(any(String.class))).thenReturn(eventName);
            when(mockIntent.getIntExtra(any(String.class), anyInt())).thenReturn(0);

            mSmmAdapter.onReceive(mockContext, mockIntent);
            verify(mockFotaStateMachine).sendSMMessage(eq(msg), any());
        }
    }

    @Test
    public void onReceiveThreeArgumentFunction() throws Exception {

        String eventName;
        SMMessage msg;
        final List <Object[]> LIST = Arrays.asList( new Object[][]{
                {"B2D_USER_SESSION_TRIGGERED", SMMessage.SM_MESSAGE_B2D_USER_SESSION_TRIGGERED, 1, 0},
                {"B2D_DM_ERROR_UI", SMMessage.SM_MESSAGE_B2D_DM_ERROR_UI, 1 ,0},
                {"B2D_SCOMO_DL_PROGRESS", SMMessage.SM_MESSAGE_B2D_SCOMO_DL_PROGRESS, 1, 0},
                {"B2D_ECU_GET_ATTR_REQUEST", SMMessage.SM_MESSAGE_B2D_ECU_GET_ATTR_REQUEST, 1, 0}
                });

        for(int i = 0; i<LIST.size(); i++) {
            Object[] obj = LIST.get(i);
            eventName = (String)obj[0];
            msg = (SMMessage)obj[1];
            int firsrtIntParam = (int)obj[2];
            int secondIntParam = (int)obj[3];
            PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
            when(mockIntent.getStringExtra(any(String.class))).thenReturn(eventName);
            when(mockIntent.getStringExtra(eq("DMA_VAR_DP_SIZE_MULTI"))).thenReturn("2");
            when(mockIntent.getStringExtra(eq("DMA_VAR_ESTIMATED_INSTALLATION_TIME"))).thenReturn("60");
            when(mockIntent.getIntExtra(any(String.class), anyInt())).thenReturn(1);
            doNothing().when(mockFotaStateMachine).sendSMMessage(any(SMMessage.class), anyInt(), anyInt());

            mSmmAdapter.onReceive(mockContext, mockIntent);
            verify(mockFotaStateMachine).sendSMMessage(eq(msg), eq(firsrtIntParam), eq(secondIntParam));
        }
    }

    @Test
    public void onReceiveFourArgumentFunction() throws Exception {

        String eventName;
        SMMessage msg;
        final List <Object[]> LIST = Arrays.asList( new Object[][]{
                {"B2D_SCOMO_DL_CONFIRM_UI", SMMessage.SM_MESSAGE_B2D_SCOMO_DL_CONFIRM_UI, 1, 1, mock(Object.class)},
                {"B2D_HTTP_COMMAND_RESPONSE", SMMessage.SM_MESSAGE_B2D_HTTP_COMMAND_RESPONSE, 1, 0, mock(Object.class)}
        });

        for(int i = 0; i<LIST.size(); i++) {
            Object[] obj = LIST.get(i);
            eventName = (String)obj[0];
            msg = (SMMessage)obj[1];
            int firsrtIntParam = (int)obj[2];
            int secondIntParam = (int)obj[3];
            PowerMockito.whenNew(Intent.class).withAnyArguments().thenReturn(mockIntent);
            when(mockIntent.getStringExtra(any(String.class))).thenReturn(eventName);
            when(mockIntent.getIntExtra("DMA_VAR_SCOMO_ISSILENT", 0)).thenReturn(firsrtIntParam);
            when(mockIntent.getStringExtra("DMA_VAR_DP_SIZE_MULTI")).thenReturn(Integer.toString(secondIntParam));
            when(mockIntent.getIntExtra("DMA_VAR_RESULT_CODE", -1)).thenReturn(firsrtIntParam);
            when(mockIntent.getIntExtra(any(String.class), anyInt())).thenReturn(1);
            doNothing().when(mockFotaStateMachine).sendSMMessage(any(SMMessage.class), anyInt(), anyInt(), any());

            mSmmAdapter.onReceive(mockContext, mockIntent);
            verify(mockFotaStateMachine).sendSMMessage(eq(msg), eq(firsrtIntParam), eq(secondIntParam), any());
        }
    }
}
