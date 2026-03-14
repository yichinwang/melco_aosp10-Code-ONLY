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

@CliCmdName("settingsListener")
@CliCmdDesc("add/remove the settings listener")
class SettingsListenerCmd extends NrvcCliCmd {
    private final SettingsListener mListener = new SettingsListener();
    private boolean mIsAdded = false;

    SettingsListenerCmd() {
        super(Collections.singletonList(new ListenerParam()));
    }

    @Override
    protected void execute() throws Exception {
        ICliParam param = getParams().get(0);
        ListenerParamEnum value = (ListenerParamEnum)param.getValue();
        switch (value) {
            case add:
                if (mIsAdded) {
                    System.out.println("Listener already added");
                    return;
                }

                mIsAdded = true;
                sService.addSettingsListener(mListener);
                break;
            case remove:
                if (!mIsAdded) {
                    System.out.println("Listener already removed");
                    return;
                }

                mIsAdded = false;
                sService.removeSettingsListener(mListener);
                break;
            case status:
                System.out.printf(
                        "SettingsListener is %s\n",
                        mIsAdded ?"present" : "absent");
        }
    }
}
