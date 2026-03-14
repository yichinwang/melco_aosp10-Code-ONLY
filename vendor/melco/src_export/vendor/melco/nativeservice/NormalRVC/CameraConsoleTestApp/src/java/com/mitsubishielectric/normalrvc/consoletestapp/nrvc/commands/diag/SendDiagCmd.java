/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.diag;

import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.NrvcCliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;
import com.mitsubishielectric.ahu.normalrvc.IDiag;

import java.util.Collections;
import java.util.List;

@CliCmdName("diagSend")
@CliCmdDesc("send byte sequence to diagnostic")
class SendDiagCmd extends NrvcCliCmd {
    SendDiagCmd() {
        super(Collections.singletonList(new SendDiagParam()));
    }

    @Override
    protected void execute() throws Exception {
        IDiag diag = sService.getDiagnostic();

        ICliParam param = getParams().get(0);
        List<Byte> data = (List<Byte>)param.getValue();
        if (data == null) {
            throw new IllegalArgumentException("Data to send is missing");
        }

        byte[] array = new byte[data.size()];
        for (int i=0; i<data.size(); i++) {
            array[i] = data.get(i);
        }

        byte[] diagResponse = diag.sendDiagCommand(array);

        if (diagResponse != null && diagResponse.length > 0) {
            System.out.printf("Diag response: %s\n", byteArrayToString(diagResponse));
        } else if (diagResponse == null) {
            System.out.println("Diag response is null");
        } else {
            System.out.println("Diag response in empty");
        }
    }

    private String byteArrayToString(byte[] data) {
        StringBuilder builder = new StringBuilder();
        for (byte item : data) {
            builder.append(String.format("0x%02x ", item));
        }

        return builder.toString();
    }
}
