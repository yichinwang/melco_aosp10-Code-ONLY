/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.WifiPasswordEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.SocketAdapter;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import com.mitsubishielectric.ahu.appservice.tbm.environment.SocketStub;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

@RunWith(PowerMockRunner.class)
@PrepareForTest(SocketAdapter.class)
public class REF_10071_ResetWifiPasswordTest extends WifiPasswordEnvironment {

    private static final int CLEAR_PERSONAL_DATA =
            PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL;

    private static final String PASS_BEFORE = "Before";
    private static final String PASS_AFTER = "After";
    private final Queue<String> mPasswords = new ArrayDeque<>(
            Arrays.asList(
                    PASS_BEFORE,
                    PASS_AFTER));

    private IPersonalAccountListener mPersonalAccountListener;


    @Override
    public void setExternalInteractions() throws Exception {
        super.setExternalInteractions();

        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        doAnswer(invocation -> {
            mPersonalAccountListener = invocation.getArgument(0);
            return null;
        }).when(mPersonalAccountListenerService).registerCallBack(any());
    }

    @Override
    public void onNewSocket(SocketStub socket) {
        SocketStub.SocketInputStream inputStream = socket.getInputStream();
        String password = mPasswords.poll();
        assertNotNull("Too many calls to getWifiPassword()", password);
        inputStream.addBytesToRead(new byte[]{0, 0, 0, 0, 1});
        inputStream.addBytesToRead(new byte[]{(byte) password.length()});
        inputStream.addBytesToRead(password.getBytes());
    }

    @Test
    public void testResetWifiPassword() throws RemoteException {
        waitNotifyStartComplete();

        // There is a call to getWifiPassword() during TBMS initialization.
        // Thus, first socket interaction happens during initialization, not during the
        // first getWifiPassword() in the test.
        // This should be taken into consideration when implementing a test
        // that is related to get/setWifiPassword()

        ITbmService tbmService = getTbmService();
        assertEquals("Before", tbmService.getWifiPassword());
        mPersonalAccountListener.notifyPersonalAccountChange(CLEAR_PERSONAL_DATA);
        assertEquals("After", tbmService.getWifiPassword());
    }
}
