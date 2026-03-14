/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import static com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType.PNET;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.CommandValidatorBuilder;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class PNetProvisioningReceiverTest {

    @Mock
    private IProvisioningProcessor mProvisioningProcessor;

    private PNetProvisioningReceiver mProvisioningReceiver;

    @Before
    public void setUp() {
        mProvisioningReceiver = new PNetProvisioningReceiver(mProvisioningProcessor,
                CommandValidatorBuilder.getValidator(PNET));
    }

    @Test
    public void testFailedToValidateCommand() {
        CpuCommand command = new CpuCommand(0x40, 0xA, null);
        mProvisioningReceiver.onCpuCommand(command);
        Mockito.verifyZeroInteractions(mProvisioningProcessor);
    }

    @Test
    public void testOnProvisioningChanged() {
        byte[] commandData = new byte[] { 0, 3, 0, 0, 0, 0, 0, 0, 0, 1 };
        CpuCommand command = new CpuCommand(0x40, 0x94, commandData);
        mProvisioningReceiver.onCpuCommand(command);
        Mockito.verify(mProvisioningProcessor, Mockito.times(1))
                .onProvisioning(true, ECallType.TYPE_CALL_ECALL);
    }
}
