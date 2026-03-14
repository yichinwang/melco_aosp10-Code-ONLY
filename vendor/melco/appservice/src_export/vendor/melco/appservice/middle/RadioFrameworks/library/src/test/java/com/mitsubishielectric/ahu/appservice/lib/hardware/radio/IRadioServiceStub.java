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
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;

import android.os.IHwBinder;
import android.os.RemoteException;

import java.util.ArrayList;
import java.util.List;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.NotFoundException;

public class IRadioServiceStub extends IRadioService.Stub {
    public final static int NON_EXCEPTION = 0;
    public final static int UNSUPPORTED_OPERATION_EXCEPTION = 1;
    public final static int RUNTIME_EXCEPTION = 2;
    public final static int REMOTE_EXCEPTION = 3;
    public final static int OUT_OF_MEMORY_ERROR = 4;
    public final static int ILLEGAL_ARGUMENT_EXCEPTION = 5;
    public final static int PROPERTIES_REMOTE_EXCEPTION = 6;
    public final static int DEFAULT_RESULT = 0;
    public final static int NULL_RESULT = 1;

    private int mException = NON_EXCEPTION;
    private static int msException = NON_EXCEPTION;
    private int mResultFlag = DEFAULT_RESULT;

    public void setException(int exception){
        mException = exception;
    }

    public static void setsException(int exception){
        msException = exception;
    }

    public void setResultFlag(int resultFlag){
        mResultFlag = resultFlag;
    }

    @Override
    public RadioManager.ModuleProperties getProperties() throws RemoteException {
        return null;
    }

    @Override
    public ITuner openSession(ITunerCallback iTunerCallback) throws RemoteException {
        return null;
    }

    @Override
    public ITunerDiag openDiagSession(ITunerDiagCallback iTunerDiagCallback) throws RemoteException {
        return null;
    }

    @Override
    public int factoryReset(int i) throws RemoteException {
        return 0;
    }

    @Override
    public IRadioCloseHandle setAnnouncementListener(int[] ints, IRadioAnnouncementListener iRadioAnnouncementListener) throws RemoteException {
        return null;
    }

    @Override
    public int[] getAnnouncementType() throws RemoteException{
        return null;
    }

    @Override
    public int setBroadcastProperties(int[] ints) throws RemoteException {
        switch (mException){
            case REMOTE_EXCEPTION:
                throw new RemoteException("failed to setBroadcastProperties");
        }
        return 0;
    }

    @Override
    public int setTunerProperties(List<RadioManager.TunerProperties> list) throws RemoteException {
        switch (mException){
            case REMOTE_EXCEPTION:
                throw new RemoteException("failed to setBroadcastProperties");
        }
        return 0;
    }
//
//    @Override
//    public static com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioService asInterface(android.os.IBinder obj){
//        switch (msException){
//            case REMOTE_EXCEPTION:
//                throw new ClassCastException("failed to setBroadcastProperties");
//        }
//
//        IRadioService mIRadioService = new IRadioServiceStub();
//        return mIRadioService;
//    }

}
