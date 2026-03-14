/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.notNull;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.environment.WifiPasswordEnvironment;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.SocketAdapter;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.WiFiPasswordHandling;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.net.InetSocketAddress;
import java.net.Socket;

import com.mitsubishielectric.ahu.appservice.tbm.environment.SocketStub;

@RunWith(PowerMockRunner.class)
@PrepareForTest(SocketAdapter.class)
public class REF_10240_10860_BindSocketForWifiPasswordTest extends WifiPasswordEnvironment {
    private static final String WIFI_PASSWORD = "Test Password";

    private static final String ATL_MI_IP = "192.168.200.1";
    private static final String ATL_HI_IP = "192.168.4.35";
    private static final String PNET_IP = "192.168.200.1";
    private static final int PORT = 8081;

    private SocketStub mSocket;

    @Override
    public void setExternalInteractions() throws Exception {
        super.setExternalInteractions();

        notifyAppStartWithDelay(100);
        setVehicleParameters(EArchitectureType.ATL_MI, EVehicleModel.R1L_MX);

        // Enable WiFi on PNet
        when(mVehicleConfigServiceReader.getByte(eq("PNET_PROXI_USB_CONNECTION_PRESENCE"), any()))
                .thenAnswer(invocation -> {
                    VCByte result = invocation.getArgument(1);
                    result.value = 1;
                    return ERR_SUCCESS;
                });
    }

    @Override
    public void onNewSocket(SocketStub socket) {
        mSocket = socket;
        handleGetWifiPasswordRequest(socket.getInputStream());
    }

    @Test
    public void testMethod() throws RemoteException, IOException {
        // ATL_MI
        waitNotifyStartComplete();
        testSocketBind(ATL_MI_IP);
        testGetWifiPassword();

        // ATL_HI
        resetMocks();
        restartTbmService(() -> setVehicle(EArchitectureType.ATL_HI, EVehicleModel.R1L_WL));
        waitNotifyStartComplete();
        testSocketBind(ATL_HI_IP);
        testGetWifiPassword();

        // PNet
        resetMocks();
        restartTbmService(() -> setVehicle(EArchitectureType.PNET, EVehicleModel.R1L_HDCC22));
        waitNotifyStartComplete();
        testSocketBind(PNET_IP);
        testGetWifiPassword();
    }

    private void testSocketBind(String socketIp) throws IOException {
        verify(mConnectivityManager).getAllNetworks();
        verify(mConnectivityManager).bindProcessToNetwork(any());

        assertNotNull(mSocket);
        InetSocketAddress address = (InetSocketAddress) mSocket.getEndpoint();

        assertEquals(socketIp, address.getHostString());
        assertEquals(PORT, address.getPort());
        assertTrue(mSocket.isConnected());
    }

    private void testGetWifiPassword() throws RemoteException {
        assertNotNull(mSocket);

        SocketStub.SocketInputStream inputStream = mSocket.getInputStream();
        SocketStub.SocketOutputStream outputStream = mSocket.getOutputStream();

        handleGetWifiPasswordRequest(inputStream);
        String password = getTbmService().getWifiPassword();
        assertArrayEquals(new byte[5], outputStream.getWrittenBytes());
        assertEquals(WIFI_PASSWORD, password);
    }

    private void handleGetWifiPasswordRequest(SocketStub.SocketInputStream stream) {
        stream.addBytesToRead(new byte[]{0, 0, 0, 0, 1, (byte) WIFI_PASSWORD.length()});
        stream.addBytesToRead(WIFI_PASSWORD.getBytes());
    }

    private void resetMocks() throws IOException {
        clearInvocations(mConnectivityManager);
        mSocket = null;
    }
}
