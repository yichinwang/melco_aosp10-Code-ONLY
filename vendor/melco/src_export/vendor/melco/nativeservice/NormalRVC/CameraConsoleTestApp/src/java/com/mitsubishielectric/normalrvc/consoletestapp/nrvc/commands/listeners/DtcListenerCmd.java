/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.listeners;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;

import java.util.Collections;

@CliCmdName("dtcListener")
@CliCmdDesc("add/remove DTC listener")
class DtcListenerCmd extends NrvcCliCmd {
    private final DtcListener mListener = new DtcListener();
    private boolean mIsAdded = false;

    DtcListenerCmd() {
        super(Collections.singletonList(new ListenerParam()));
    }

    @Override
    protected void execute() throws Exception {
        ICliParam param = getParams().get(0);
        ListenerParamEnum value = (ListenerParamEnum) param.getValue();
        switch (value) {
            case add:
                if (mIsAdded) {
                    System.out.println("Listener already added");
                    return;
                }

                mIsAdded = true;
                sService.addDTCListener(mListener);
                break;
            case remove:
                if (!mIsAdded) {
                    System.out.println("Listener already removed");
                    return;
                }

                mIsAdded = false;
                sService.removeDTCListener(mListener);
                break;
            case status:
                System.out.printf(
                        "DTCListener is %s\n",
                        mIsAdded ?"present" : "absent");
                break;
        }
    }
}