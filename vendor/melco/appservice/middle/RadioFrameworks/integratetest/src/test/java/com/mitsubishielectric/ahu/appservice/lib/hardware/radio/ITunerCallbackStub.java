package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;

import android.hardware.broadcastradio.melco.V1_0.*;
import android.os.HwParcel;
import android.os.IHwBinder;
import android.os.RemoteException;

import com.test.TestUtils;

import java.util.ArrayList;
import java.util.List;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.NotFoundException;

public class ITunerCallbackStub extends ITunerCallback.Stub {

    private IHwBinder mRemote;

    @Override
    public void onError(int i) throws RemoteException {

    }

    @Override
    public void onCurrentProgramInfoChanged(RadioManager.ProgramInfo programInfo) throws RemoteException {
    }

    @Override
    public void onAntennaStateChange(boolean b) throws RemoteException {

    }

    @Override
    public void onStationListUpdated() throws RemoteException {

    }

    @Override
    public void onStationListUpdatedItem(List<RadioManager.ProgramInfo> list) throws RemoteException {

    }

    @Override
    public void onStationListNoReceived() throws RemoteException {

    }

    @Override
    public void onServiceChanged(RadioManager.ProgramInfo programInfo) throws RemoteException {

    }

    @Override
    public void onScanProgress(int i) throws RemoteException {

    }

    @Override
    public void onTunerStateChanged(int i) throws RemoteException {

    }

    @Override
    public void onFailedServiceChanged() throws RemoteException {

    }

    @Override
    public void onCurrentEpgChanged(ProgramSelector programSelector,
            List<RadioManager.EpgInfo> list) throws RemoteException {

    }
}
