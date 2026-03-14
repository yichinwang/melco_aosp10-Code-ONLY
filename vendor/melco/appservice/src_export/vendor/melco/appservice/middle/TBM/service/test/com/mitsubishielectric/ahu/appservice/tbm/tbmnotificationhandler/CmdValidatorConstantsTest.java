/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CmdValidatorConstants.CommandId.ATL_HI_CONN_DEVICE_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CmdValidatorConstants.CommandId.ATL_MI_CONN_DEVICE_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CmdValidatorConstants.CommandId.TBM_FD_1_HI;
import static com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CmdValidatorConstants.CommandId.TBM_FD_2_HI;
import static com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CmdValidatorConstants.CommandId.TBM_SCHEDULE_FD_2_HI;
import static com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CmdValidatorConstants.CommandId.TBM_STATUS_MI;
import static org.junit.Assert.*;

public class CmdValidatorConstantsTest {

    @Test
    public void checkAtlMi() {
        List<CmdValidatorConstants.CommandId> mCommands = new ArrayList<>();
        mCommands.add(TBM_STATUS_MI);
        mCommands.add(ATL_MI_CONN_DEVICE_NOTIFICATION);

        assertEquals(mCommands, CmdValidatorConstants.COMMANDS_ATL_MI);
    }

    @Test
    public void checkAtlHi() {
        List<CmdValidatorConstants.CommandId> mCommands = new ArrayList<>();
        mCommands.add(TBM_SCHEDULE_FD_2_HI);
        mCommands.add(TBM_FD_1_HI);
        mCommands.add(TBM_FD_2_HI);
        mCommands.add(ATL_HI_CONN_DEVICE_NOTIFICATION);

        assertEquals(mCommands, CmdValidatorConstants.COMMANDS_ATL_HI);
    }
}