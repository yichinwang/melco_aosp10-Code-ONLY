package android.hardware.broadcastradio.melco.V1_0;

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
import android.os.IHwBinder;
import android.os.RemoteException;

import java.util.ArrayList;
import java.util.List;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.NotFoundException;

public class IMelcoBroadcastRadioStub extends IMelcoBroadcastRadio.Stub {
    public final static int NON_EXCEPTION = 0;
    public final static int UNSUPPORTED_OPERATION_EXCEPTION = 1;
    public final static int RUNTIME_EXCEPTION = 2;
    public final static int REMOTE_EXCEPTION = 3;
    public final static int OUT_OF_MEMORY_ERROR = 4;



    private int mException = NON_EXCEPTION;

    public void setException(int exception){
        mException = exception;
    }

    @Override
    public void getProperties(IMelcoBroadcastRadio.getPropertiesCallback getPropertiesCallback) throws RemoteException {

    }

    @Override
    public void getBroadcastProperties(IMelcoBroadcastRadio.getBroadcastPropertiesCallback getBroadcastPropertiesCallback) throws RemoteException {

    }

    @Override
    public int setBroadcastProperties(ArrayList<Integer> arrayList) throws RemoteException {
        switch (mException){
            case UNSUPPORTED_OPERATION_EXCEPTION:
                throw new UnsupportedOperationException("failed to close");
            case RUNTIME_EXCEPTION:
                throw new RuntimeException("failed to close");
        }
        return 0;
    }

    @Override
    public void getTunerProperties(IMelcoBroadcastRadio.getTunerPropertiesCallback getTunerPropertiesCallback) throws RemoteException {

    }

    @Override
    public int setTunerProperties(ArrayList<android.hardware.broadcastradio.melco.V1_0.t_MeTunerProperties> arrayList) throws RemoteException {
        switch (mException){
            case UNSUPPORTED_OPERATION_EXCEPTION:
                throw new UnsupportedOperationException("failed to close");
            case RUNTIME_EXCEPTION:
                throw new RuntimeException("failed to close");
        }
        return 0;
    }

    @Override
    public ArrayList<Byte> getImage(int i) throws RemoteException {
        switch (mException){
            case OUT_OF_MEMORY_ERROR:
                throw new OutOfMemoryError("failed to close");
            case REMOTE_EXCEPTION:
                throw new RemoteException("failed to close");
        }
        return null;
    }

    @Override
    public void openSession(IMelcoTunerCallback iMelcoTunerCallback, IMelcoBroadcastRadio.openSessionCallback openSessionCallback) throws RemoteException {

    }

    @Override
    public void openDiagSession(IMelcoTunerDiagCallback iMelcoTunerDiagCallback, IMelcoBroadcastRadio.openDiagSessionCallback openDiagSessionCallback) throws RemoteException {

    }

    @Override
    public void getAmFmRegionConfig(boolean b, IMelcoBroadcastRadio.getAmFmRegionConfigCallback getAmFmRegionConfigCallback) throws RemoteException {

    }

    @Override
    public void getDabRegionConfig(IMelcoBroadcastRadio.getDabRegionConfigCallback getDabRegionConfigCallback) throws RemoteException {

    }

    @Override
    public void registerAnnouncementListener(ArrayList<Byte> arrayList, IMelcoAnnouncementListener iMelcoAnnouncementListener, IMelcoBroadcastRadio.registerAnnouncementListenerCallback registerAnnouncementListenerCallback) throws RemoteException {

    }

    @Override
    public int factorySetting(byte b) throws RemoteException {
        switch (mException){
            case UNSUPPORTED_OPERATION_EXCEPTION:
                throw new UnsupportedOperationException("failed to close");
            case RUNTIME_EXCEPTION:
                throw new RuntimeException("failed to close");
        }
        return 0;
    }

    @Override
    public ArrayList<Byte> getAnnouncementType() throws RemoteException {
        if(mException == REMOTE_EXCEPTION){
            throw new RemoteException("failed to close");
        }
        return null;
    }

}
