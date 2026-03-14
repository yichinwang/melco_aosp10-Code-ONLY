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

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.Tuner_UnitTest;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;

import android.hardware.broadcastradio.melco.V1_0.*;
import android.os.IHwBinder;
import android.os.RemoteException;

import com.test.TestUtils;

import java.util.ArrayList;
import java.util.List;

import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.NotFoundException;

public class IMelcoTunerSessionStub extends IMelcoTunerSession.Stub {
    public static final int EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION = 4;
    public static final int EXCEPTION_CODE_RUNTIME_EXCEPTION = 3;
    public static final int EXCEPTION_CODE_UNSUPPORTED_OPERATION = 2;
    public static final int EXCEPTION_CODE_REMOTE_EXCEPTION = 1;
    public static final int EXCEPTION_CODE_NONE = 0;
    private int mException = EXCEPTION_CODE_NONE;

    public void setException(int exception) {
        this.mException = exception;
    }

    @Override
    public int tune(t_MeProgramSelector t_meProgramSelector, byte b) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION){
            throw new UnsupportedOperationException("Hal Result is Bad value:");
        }
        return 0;
    }

    @Override
    public int interruptTune(t_MeAnnouncement t_meAnnouncement) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION){
            throw new UnsupportedOperationException("Not Spported to seek");
        }
        return 0;
    }

    @Override
    public int scan(int i, byte b) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION){
            throw new UnsupportedOperationException("failed to close");
        }
        return 0;
    }

    @Override
    public int seek(boolean b, boolean b1, t_MeProgramIdentifier t_meProgramIdentifier) throws RemoteException {
        if(mException != EXCEPTION_CODE_NONE){
            throw new UnsupportedOperationException("Not Spported to seek");
        }
        return 0;
    }

    @Override
    public int step(boolean b, t_MeProgramIdentifier t_meProgramIdentifier, int c) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION){
            throw new UnsupportedOperationException("failed to close");
        }
        return 0;
    }

    @Override
    public void cancel(byte b) throws RemoteException {
        if(mException == EXCEPTION_CODE_REMOTE_EXCEPTION){
            throw new RemoteException("Failed to cancel");
        }
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION){
            throw new UnsupportedOperationException("Not Spported to cancel");
        }
    }

    @Override
    public int startProgramListUpdates(t_MeProgramFilter t_meProgramFilter) throws RemoteException {
        return 0;
    }

    @Override
    public void stopProgramListUpdates() throws RemoteException {

    }

    @Override
    public void isConfigFlagSet(int i, isConfigFlagSetCallback isConfigFlagSetCallback) throws RemoteException {

        if(mException == EXCEPTION_CODE_REMOTE_EXCEPTION){
            throw new RemoteException("Failed to cancel");
        }

        isConfigFlagSetCallback.onValues(0, true);
    }

    @Override
    public int setConfigFlag(int i, boolean b) throws RemoteException {
        if(mException == EXCEPTION_CODE_REMOTE_EXCEPTION){
            throw new RemoteException("Failed to cancel");
        }
        return 0;
    }

    @Override
    public void close() throws RemoteException {
        if(mException != EXCEPTION_CODE_NONE){
            throw new RemoteException("failed to close");
        }
    }

    @Override
    public void getProgramInformation(getProgramInformationCallback getProgramInformationCallback) throws RemoteException {
        if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
            throw new UnsupportedOperationException("failed to close");
        }
    }

    @Override
    public void getLinkProgramInformation(getLinkProgramInformationCallback getLinkProgramInformationCallback) throws RemoteException {
        if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
            throw new UnsupportedOperationException("Hal Result is Bad value");
        }
    }

    @Override
    public ArrayList<t_MeProgramInfo> getLinkProgramList() throws RemoteException {
        if(mException == EXCEPTION_CODE_REMOTE_EXCEPTION){
            throw new RemoteException("Failed to cancel");
        }
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION){
            throw new UnsupportedOperationException("Not Spported to cancel");
        }
        return null;
    }

    @Override
    public ArrayList<t_MeProgramInfo> getProgramList(int i, byte b, byte b1, ArrayList<t_MeStationListFilter> arrayList) throws RemoteException {
        if(mException == EXCEPTION_CODE_REMOTE_EXCEPTION){
            throw new RemoteException("Failed to cancel");
        }
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION){
            throw new UnsupportedOperationException("Not Spported to cancel");
        }
        return null;
    }

    @Override
    public int cancelAnnouncement(t_MeAnnouncement t_meAnnouncement) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION){
            throw new UnsupportedOperationException("Not Spported to cancel");
        }// UnsupportedOperationException
        return 0;
    }

    @Override
    public int setAmFmRegionConfig(t_MeAmFmRegionConfig t_meAmFmRegionConfig) throws RemoteException {
        return 0;
    }

    @Override
    public int setDabRegionConfig(ArrayList<t_MeDabTableEntry> arrayList) throws RemoteException {
        return 0;
    }

    @Override
    public int setBand(int i) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION){
            throw new UnsupportedOperationException("Not Spported to setBand");
        }
        return 0;
    }

    @Override
    public int setFilterMetadata(ArrayList<Integer> arrayList) throws RemoteException {
        return 0;
    }

    @Override
    public int setPhaseDiversitySetting(byte type) throws RemoteException {
        return 0;
    }

    @Override
    public void getCurrentEpgList(getCurrentEpgListCallback getCurrentEpgListCallback)
            throws RemoteException {
        if(mException == EXCEPTION_CODE_REMOTE_EXCEPTION){
            throw new RemoteException("Failed to cancel");
        }
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION){
            throw new UnsupportedOperationException("Not Spported to cancel");
        }

    }
}
