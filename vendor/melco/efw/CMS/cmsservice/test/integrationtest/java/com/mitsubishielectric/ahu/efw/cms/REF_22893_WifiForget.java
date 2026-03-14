/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.net.wifi.WifiManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cms.IActionListener;

public class REF_22893_WifiForget extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private WifiManager mManager;
    private IActionListener mIActionListener;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mManager = getCmsContext().getAndroidService(WifiManager.class);
        mIActionListener = mock(IActionListener.class);
    }

    public void testForgetSuccess() throws RemoteException {
        mockSetupWifiManagerForgetSuccess();
        mCmsBinder.forget(1, mIActionListener);
        verify(mIActionListener, times(1)).onSuccess();
    }

    public void testForgetSuccessException() {
        mockSetupWifiManagerForgetSuccess();
        IActionListener actionListener = mock(IActionListener.class);
        try {
            doThrow(new RemoteException()).when(actionListener).onSuccess();
            mCmsBinder.forget(1, actionListener);
        } catch (RemoteException e) {
            assertNotNull(e);
        }
    }

    public void testForgetFailure() throws RemoteException {
        mockSetupWifiManagerForgetFailure(1);
        mCmsBinder.forget(1, mIActionListener);
        verify(mIActionListener, times(1)).onFailure(1);
    }

    public void testForgetFailureException() {
        mockSetupWifiManagerForgetFailure(1);
        IActionListener actionListener = mock(IActionListener.class);
        try {
            doThrow(new RemoteException()).when(actionListener).onFailure(anyInt());
            mCmsBinder.forget(1, actionListener);
        } catch (RemoteException e) {
            assertNotNull(e);
        }
    }

    public void testForgetMultiFailureDifferentErrors() throws RemoteException {
        mockSetupWifiManagerForgetFailure(1);
        mCmsBinder.forget(1, mIActionListener);
        verify(mIActionListener, times(1)).onFailure(1);

        mockSetupWifiManagerForgetFailure(2);
        mCmsBinder.forget(2, mIActionListener);
        verify(mIActionListener, times(1)).onFailure(2);

        mockSetupWifiManagerForgetFailure(3);
        mCmsBinder.forget(3, mIActionListener);
        verify(mIActionListener, times(1)).onFailure(3);
    }

    private void mockSetupWifiManagerForgetSuccess() {
        doAnswer(i -> {
            WifiManager.ActionListener listener = i.getArgument(1);
            listener.onSuccess();
            return null;
        })
                .when(mManager)
                .forget(anyInt(), any());
    }

    private void mockSetupWifiManagerForgetFailure(int reason) {
        doAnswer(i -> {
            WifiManager.ActionListener listener = i.getArgument(1);
            listener.onFailure(reason);
            return null;
        })
                .when(mManager)
                .forget(anyInt(), any());
    }
}
