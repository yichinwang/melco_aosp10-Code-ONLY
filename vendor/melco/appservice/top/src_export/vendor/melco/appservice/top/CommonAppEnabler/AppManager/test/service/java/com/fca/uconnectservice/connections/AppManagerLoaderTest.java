/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.connections;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.content.Intent;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.applicationmanager.ApplicationManager;
import com.fca.uconnectservice.connections.esm.EsmConnection;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceConnection;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.connections.ism.IsmServiceConnection;
import com.fca.uconnectservice.connections.personalaccount.PersonalAccountConnection;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControlServiceConnection;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.connections.tbmfota.TbmFotaServiceConnection;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.fca.uconnectservice.connections.variantinfo.VariantInfoConnection;
import com.fca.uconnectservice.launcher.Launcher;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@PrepareForTest({MLog.class, AppManagerLoader.class, IsmServiceConnection.class, Launcher.class,
        EsmConnection.class, FcaCarServiceConnection.class, TbmControlServiceConnection.class,
        TbmFotaServiceConnection.class, PersonalAccountConnection.class, AppManagerService.class,
        VariantInfoConnection.class, FcaCarServiceManager.class, TbmControllerManager.class,
        VarianInfoManager.class, VehicleConfigManagerAdapter.class, ApplicationManager.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.lib.utillib.adapters.vcm.VehicleConfigManagerAdapter"})
@RunWith(PowerMockRunner.class)
public class AppManagerLoaderTest {

    @Mock private Context mContextMock;
    @Mock private Intent mIntentMock;
    @Mock private IsmServiceConnection mIsmServiceConnectionMock;
    @Mock private EsmConnection mEsmConnectionMock;
    @Mock private FcaCarServiceConnection mFcaCarServiceConnectionMock;
    @Mock private TbmControlServiceConnection mTbmControlServiceConnectionMock;
    @Mock private TbmFotaServiceConnection mTbmFotaServiceConnectionMock;
    @Mock private PersonalAccountConnection mPersonalAccountConnectionMock;
    @Mock private VariantInfoConnection mVariantInfoConnectionMock;
    @Mock private FcaCarServiceManager mFcaCarServiceManagerMock;
    @Mock private TbmControllerManager mTbmControllerManagerMock;
    @Mock private VarianInfoManager mVarianInfoManagerMock;
    @Mock private VehicleConfigManagerAdapter mVehicleConfigManagerAdapterMock;
    @Mock private ApplicationManager mApplicationManagerMock;
    @Mock private Launcher mLauncherMock;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);
        mockStatic(AppManagerService.class);

        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
    }

    @After
    public void resetInternalState() {
        Whitebox.setInternalState(AppManagerLoader.getInstance(), "mESMServiceBound", false);
        Whitebox.setInternalState(AppManagerLoader.getInstance(), "mISMServiceBound", false);
        Whitebox.setInternalState(AppManagerLoader.getInstance(), "mFcaCarServiceBound", false);
        Whitebox.setInternalState(AppManagerLoader.getInstance(), "mTBMFotaServiceBound", false);
        Whitebox.setInternalState(AppManagerLoader.getInstance(), "mTbmControlServiceBound", false);
        Whitebox.setInternalState(AppManagerLoader.getInstance(), "lunched", false);
        Whitebox.setInternalState(AppManagerLoader.getInstance(),
                "mPersonalAccontServiceBound", false);
        Whitebox.setInternalState(AppManagerLoader.getInstance(), "mVariantInfoConnection",
                (VariantInfoConnection)null);
    }

    @Test
    public void REF_30510_UT_001_getInstance() {
        assertNotNull(AppManagerLoader.getInstance());
    }

    @Test
    public void REF_30510_UT_002_init() throws Exception {
        when(AppManagerService.getContext()).thenReturn(mContextMock);

        setupTbmControllerBinding(false);
        setupVariantInfoBinding();
        setupCarServiceBinding(false);
        setupPersonalAccontBinding(false);
        setupEsmBinding(false);
        setupIsmBinding(false);

        AppManagerLoader.getInstance().init();

        verifyBindingToTbmController();
        verifyBindingToVariantInfo();
        verifyBindingToCarService();
        verifyBindingToPersonalAcountAdapter();
        verifyBindingToEsm();
        verifyBindingToIsm();
    }

    @Test
    public void REF_30510_UT_003_init_throwSecurityException() throws Exception {
        when(AppManagerService.getContext()).thenReturn(mContextMock);

        setupTbmControllerBinding(true);
        setupVariantInfoBinding();
        setupCarServiceBinding(true);
        setupPersonalAccontBinding(true);
        setupEsmBinding(true);
        setupIsmBinding(true);

        AppManagerLoader.getInstance().init();

        // verify that binding is not done
        AppManagerLoader.getInstance().terminate();
        verifyEsmIsUnbound(false);
        verifyIsmIsUnbound(false);
        verifyTbmControllerIsUnbound(false);
        verifyCarServiceIsUnbound(false);
        verifyPersonalAccontAdapterIsUnbound(false);
    }

    @Test
    public void REF_30510_UT_004_bindTBMFotaService() throws Exception {
        when(AppManagerService.getContext()).thenReturn(mContextMock);

        setupTbmFotaBinding(false);

        AppManagerLoader.getInstance().bindTBMFotaService(mContextMock);

        verifyBindingToTbmFota();
    }

    @Test
    public void REF_30510_UT_005_bindTBMFotaService_throwSecurityException() throws Exception {
        when(AppManagerService.getContext()).thenReturn(mContextMock);

        setupTbmFotaBinding(true);

        AppManagerLoader.getInstance().bindTBMFotaService(mContextMock);

        // verify that binding is not done
        AppManagerLoader.getInstance().terminate();
        verifyTbmFotaIsUnbound(false);
    }

    @Test
    public void REF_30510_UT_006_launch_allSuccess() throws Exception {
        mockApplicationManagerInstance();

        whenNew(Launcher.class).withAnyArguments().thenReturn(mLauncherMock);

        setupCarServiceConnection(true);
        setupTbmControllerConnection(true);
        setupVariantInfoConnection(true);
        setupVehicleConfigConnection(true);

        setupTbmFotaBinding(false);

        AppManagerLoader.getInstance().launch();

        verifyLaunching(true);

        // coverage when already launched
        AppManagerLoader.getInstance().launch();

        verifyLaunching(true);
    }

    @Test
    public void REF_30510_UT_007_launch_vehicleConfigNotConnected() throws Exception {
        mockApplicationManagerInstance();

        whenNew(Launcher.class).withAnyArguments().thenReturn(mLauncherMock);

        setupCarServiceConnection(true);
        setupTbmControllerConnection(true);
        setupVariantInfoConnection(true);
        setupVehicleConfigConnection(false);

        setupTbmFotaBinding(false);

        AppManagerLoader.getInstance().launch();

        verifyLaunching(false);
    }

    @Test
    public void REF_30510_UT_008_launch_variantInfoNotConnected() throws Exception {
        mockApplicationManagerInstance();

        whenNew(Launcher.class).withAnyArguments().thenReturn(mLauncherMock);

        setupCarServiceConnection(true);
        setupTbmControllerConnection(true);
        setupVariantInfoConnection(false);
        setupVehicleConfigConnection(true);

        setupTbmFotaBinding(false);

        AppManagerLoader.getInstance().launch();

        verifyLaunching(false);
    }

    @Test
    public void REF_30510_UT_009_launch_tbmControllerNotConnected() throws Exception {
        mockApplicationManagerInstance();

        whenNew(Launcher.class).withAnyArguments().thenReturn(mLauncherMock);

        setupCarServiceConnection(true);
        setupTbmControllerConnection(false);
        setupVariantInfoConnection(true);
        setupVehicleConfigConnection(true);

        setupTbmFotaBinding(false);

        AppManagerLoader.getInstance().launch();

        verifyLaunching(false);
    }

    @Test
    public void REF_30510_UT_010_launch_carServiceNotConnected() throws Exception {
        mockApplicationManagerInstance();

        whenNew(Launcher.class).withAnyArguments().thenReturn(mLauncherMock);

        setupCarServiceConnection(false);
        setupTbmControllerConnection(true);
        setupVariantInfoConnection(true);
        setupVehicleConfigConnection(true);

        setupTbmFotaBinding(false);

        AppManagerLoader.getInstance().launch();

        verifyLaunching(false);
    }

    @Test
    public void REF_30510_UT_011_terminate() throws Exception {
        when(AppManagerService.getContext()).thenReturn(mContextMock);

        setupTbmControllerBinding(false);
        setupTbmFotaBinding(false);
        setupVariantInfoBinding();
        setupCarServiceBinding(false);
        setupPersonalAccontBinding(false);
        setupEsmBinding(false);
        setupIsmBinding(false);

        AppManagerLoader.getInstance().init();
        AppManagerLoader.getInstance().bindTBMFotaService(mContextMock);

        AppManagerLoader.getInstance().terminate();

        verifyEsmIsUnbound(true);
        verifyIsmIsUnbound(true);
        verifyVariantInfoIsUnbound(true);
        verifyTbmControllerIsUnbound(true);
        verifyTbmFotaIsUnbound(true);
        verifyCarServiceIsUnbound(true);
        verifyPersonalAccontAdapterIsUnbound(true);
    }

    @Test
    public void REF_30510_UT_012_terminate_notInitialized() throws Exception {
        AppManagerLoader.getInstance().terminate();

        verifyEsmIsUnbound(false);
        verifyIsmIsUnbound(false);
        verifyVariantInfoIsUnbound(false);
        verifyTbmControllerIsUnbound(false);
        verifyTbmFotaIsUnbound(false);
        verifyCarServiceIsUnbound(false);
        verifyPersonalAccontAdapterIsUnbound(false);
    }

    private void setupIsmBinding(boolean isThrown) {
        mockStatic(IsmServiceConnection.class);

        when(IsmServiceConnection.getInstance()).thenReturn(mIsmServiceConnectionMock);

        if (isThrown) {
            doThrow(SecurityException.class).when(mContextMock).
                    bindService(mIntentMock, mIsmServiceConnectionMock, Context.BIND_AUTO_CREATE);
        } else {
            when(mContextMock.bindService(mIntentMock, mIsmServiceConnectionMock,
                    Context.BIND_AUTO_CREATE)).thenReturn(true);
        }
    }

    private void setupEsmBinding(boolean isThrown) {
        mockStatic(EsmConnection.class);

        when(EsmConnection.getInstance()).thenReturn(mEsmConnectionMock);

        if (isThrown) {
            doThrow(SecurityException.class).when(mContextMock).
                    bindService(mIntentMock, mEsmConnectionMock, Context.BIND_AUTO_CREATE);
        } else {
            when(mContextMock.bindService(mIntentMock, mEsmConnectionMock,
                    Context.BIND_AUTO_CREATE)).thenReturn(true);
        }
    }

    private void setupCarServiceBinding(boolean isThrown) {
        mockStatic(FcaCarServiceConnection.class);

        when(FcaCarServiceConnection.getInstance()).thenReturn(mFcaCarServiceConnectionMock);

        if (isThrown) {
            doThrow(SecurityException.class).when(mContextMock).bindService(
                    mIntentMock, mFcaCarServiceConnectionMock, Context.BIND_AUTO_CREATE);
        } else {
            when(mContextMock.bindService(mIntentMock, mFcaCarServiceConnectionMock,
                    Context.BIND_AUTO_CREATE)).thenReturn(true);
        }
    }

    private void setupTbmControllerBinding(boolean isThrown) {
        mockStatic(TbmControlServiceConnection.class);

        when(TbmControlServiceConnection.getInstance()).
                thenReturn(mTbmControlServiceConnectionMock);

        if (isThrown) {
            doThrow(SecurityException.class).when(mContextMock).bindService(
                    mIntentMock, mTbmControlServiceConnectionMock, Context.BIND_AUTO_CREATE);
        } else {
            when(mContextMock.bindService(mIntentMock, mTbmControlServiceConnectionMock,
                    Context.BIND_AUTO_CREATE)).thenReturn(true);
        }
    }

    private void setupTbmFotaBinding(boolean isThrown) {
        mockStatic(TbmFotaServiceConnection.class);

        when(TbmFotaServiceConnection.getInstance()).thenReturn(mTbmFotaServiceConnectionMock);

        if (isThrown) {
            doThrow(SecurityException.class).when(mContextMock).bindService(
                    mIntentMock, mTbmFotaServiceConnectionMock, Context.BIND_AUTO_CREATE);
        } else {
            when(mContextMock.bindService(mIntentMock, mTbmFotaServiceConnectionMock,
                    Context.BIND_AUTO_CREATE)).thenReturn(true);
        }
    }

    private void setupPersonalAccontBinding(boolean isThrown) {
        mockStatic(PersonalAccountConnection.class);

        when(PersonalAccountConnection.getInstance()).thenReturn(mPersonalAccountConnectionMock);

        if (isThrown) {
            doThrow(SecurityException.class).when(mContextMock).bindService(
                    mIntentMock, mPersonalAccountConnectionMock, Context.BIND_AUTO_CREATE);
        } else {
            when(mContextMock.bindService(mIntentMock, mPersonalAccountConnectionMock,
                    Context.BIND_AUTO_CREATE)).thenReturn(true);
        }
    }

    private void setupCarServiceConnection(boolean isConnected) throws Exception {
        whenNew(FcaCarServiceManager.class).withAnyArguments().
                thenReturn(mFcaCarServiceManagerMock);

        when(mFcaCarServiceManagerMock.isConnected()).thenReturn(isConnected);
    }

    private void setupTbmControllerConnection(boolean isConnected) throws Exception {
        whenNew(TbmControllerManager.class).withAnyArguments().
                thenReturn(mTbmControllerManagerMock);

        when(mTbmControllerManagerMock.isConnected()).thenReturn(isConnected);
    }

    private void setupVariantInfoConnection(boolean isConnected) throws Exception {
        mockStatic(VarianInfoManager.class);
        when(VarianInfoManager.getInstance()).thenReturn(mVarianInfoManagerMock);

        when(mVarianInfoManagerMock.isConnected()).thenReturn(isConnected);
    }

    private void setupVehicleConfigConnection(boolean isConnected) throws Exception {
        mockStatic(VehicleConfigManagerAdapter.class);
        when(VehicleConfigManagerAdapter.getInstance()).
                thenReturn(mVehicleConfigManagerAdapterMock);

        when(mVehicleConfigManagerAdapterMock.isAdapterInitialized()).thenReturn(isConnected);
    }

    private void setupVariantInfoBinding() throws Exception {
        whenNew(VariantInfoConnection.class).withAnyArguments().
                thenReturn(mVariantInfoConnectionMock);
    }

    private void mockApplicationManagerInstance() {
        mockStatic(ApplicationManager.class);
        when(ApplicationManager.getInstance()).thenReturn(mApplicationManagerMock);
    }

    private void verifyBindingToIsm() {
        verify(mContextMock).bindService(mIntentMock,
                mIsmServiceConnectionMock, Context.BIND_AUTO_CREATE);
    }

    private void verifyBindingToEsm() {
        verify(mContextMock).bindService(mIntentMock,
                mEsmConnectionMock, Context.BIND_AUTO_CREATE);
    }

    private void verifyBindingToCarService() {
        verify(mContextMock).bindService(mIntentMock,
                mFcaCarServiceConnectionMock, Context.BIND_AUTO_CREATE);
    }

    private void verifyBindingToTbmController() {
        verify(mContextMock).bindService(mIntentMock,
                mTbmControlServiceConnectionMock, Context.BIND_AUTO_CREATE);
    }

    private void verifyBindingToTbmFota() {
        verify(mContextMock).bindService(mIntentMock,
                mTbmFotaServiceConnectionMock, Context.BIND_AUTO_CREATE);
    }

    private void verifyBindingToPersonalAcountAdapter() {
        verify(mContextMock).bindService(mIntentMock,
                mPersonalAccountConnectionMock, Context.BIND_AUTO_CREATE);
    }

    private void verifyBindingToVariantInfo() {
        verify(mVariantInfoConnectionMock).connect();
    }

    private void verifyLaunching(boolean isLaunched) {
        verify(mLauncherMock, isLaunched ? times(1) : never()).bootComleteTask();
    }

    private void verifyEsmIsUnbound(boolean isUnbound) {
        verify(mContextMock, isUnbound ? times(1) : never()).unbindService(mEsmConnectionMock);
    }

    private void verifyIsmIsUnbound(boolean isUnbound) {
        verify(mContextMock, isUnbound ? times(1) : never()).
                unbindService(mIsmServiceConnectionMock);
    }

    private void verifyVariantInfoIsUnbound(boolean isUnbound) {
        verify(mVariantInfoConnectionMock, isUnbound ? times(1) : never()).disconnect();
    }

    private void verifyTbmControllerIsUnbound(boolean isUnbound) {
        verify(mContextMock, isUnbound ? times(1) : never()).
                unbindService(mTbmControlServiceConnectionMock);
    }

    private void verifyTbmFotaIsUnbound(boolean isUnbound) {
        verify(mContextMock, isUnbound ? times(1) : never()).
                unbindService(mTbmFotaServiceConnectionMock);
    }

    private void verifyCarServiceIsUnbound(boolean isUnbound) {
        verify(mContextMock, isUnbound ? times(1) : never()).
                unbindService(mFcaCarServiceConnectionMock);
    }

    private void verifyPersonalAccontAdapterIsUnbound(boolean isUnbound) {
        verify(mContextMock, isUnbound ? times(1) : never()).
                unbindService(mPersonalAccountConnectionMock);
    }
}
