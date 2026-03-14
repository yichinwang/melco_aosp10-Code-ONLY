/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands;

import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.service.NrvcService;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliCmd;

import java.util.List;

public abstract class NrvcCliCmd extends CliCmd {
    protected static INormalRVCService sService = NrvcService.getInstance().getService();

    public NrvcCliCmd (List<ICliParam> params) {
        super(params);
    }

    public NrvcCliCmd () {
        super();
    }
}
