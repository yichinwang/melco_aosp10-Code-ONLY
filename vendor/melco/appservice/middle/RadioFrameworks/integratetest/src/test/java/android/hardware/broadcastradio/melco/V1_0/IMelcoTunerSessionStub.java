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

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.TunerCallback_IntegrateTest;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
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

    //isConfigFlagSet、setConfigFlagで利用する変数
    public boolean flg;
    public List<Integer> intConfig = new ArrayList<>();

    @Override
    public int tune(t_MeProgramSelector t_meProgramSelector, byte b) throws RemoteException {
        int lowFreq = 76000;
        int highFreq = 95000;

        if (t_meProgramSelector.band == e_MeBand.E_ME_AM){
            lowFreq = 522;
            highFreq = 1629;
        }else if (t_meProgramSelector.band == e_MeBand.E_ME_TI){
            lowFreq = 1620;
            highFreq = 1629;
        }
        if (t_meProgramSelector.primaryId.value < lowFreq || t_meProgramSelector.primaryId.value > highFreq){
            return e_MeResult.E_ME_INVALID_ARGUMENTS;
        }
        return 0;
    }

    @Override
    public int interruptTune(t_MeAnnouncement t_meAnnouncement) throws RemoteException {
        return 0;
    }

    @Override
    public int scan(int i, byte b) throws RemoteException {
        return 0;
    }

    @Override
    public int seek(boolean b, boolean b1, t_MeProgramIdentifier t_meProgramIdentifier) throws RemoteException {
        return 0;
    }

    @Override
    public int step(boolean b, t_MeProgramIdentifier t_meProgramIdentifier, int stepsize) throws RemoteException {
        if (stepsize == 0){
            return e_MeResult.E_ME_INVALID_ARGUMENTS;
        }
        return 0;
    }

    @Override
    public void cancel(byte b) throws RemoteException {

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

        //setしたフラグを検索する
        if(intConfig.indexOf(i) != -1) {
            flg = true;
        }else {
            flg = false;
        }

        isConfigFlagSetCallback.onValues(0, flg);
    }

    @Override
    public int setConfigFlag(int i, boolean b) throws RemoteException {

        if (b){
            intConfig.add(i);
        }

         return 0;
    }

    @Override
    public void close() throws RemoteException {

    }

    @Override
    public void getProgramInformation(getProgramInformationCallback getProgramInformationCallback) throws RemoteException {

        t_MeProgramInfo info = new t_MeProgramInfo();

        info.selector.band = e_MeBand.E_ME_FM;
        info.selector.primaryId.value = 98100;
        info.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.logicallyTunedTo.type = e_MeIdentifierType.E_ME_RDS_PI;
        info.logicallyTunedTo.value = 57345;
        info.physicallyTunedTo.value = 98100;
        info.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.infoFlags = 0x02;
        info.signalQuality = 0;

        getProgramInformationCallback.onValues(0, info);
    }

    @Override
    public void getLinkProgramInformation(getLinkProgramInformationCallback getLinkProgramInformationCallback) throws RemoteException {

        t_MeProgramInfo info = new t_MeProgramInfo();

        info.selector.band = e_MeBand.E_ME_FM;
        info.selector.primaryId.value = 98100;
        info.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.logicallyTunedTo.type = e_MeIdentifierType.E_ME_RDS_PI;
        info.logicallyTunedTo.value = 57345;
        info.physicallyTunedTo.value = 98100;
        info.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.infoFlags = 0x02;
        info.signalQuality = 0;

        getLinkProgramInformationCallback.onValues(0, info);
    }

    @Override
    public ArrayList<t_MeProgramInfo> getLinkProgramList() throws RemoteException {

        t_MeProgramInfo info = new t_MeProgramInfo();

        info.selector.band = e_MeBand.E_ME_FM;
        info.selector.primaryId.value = 98100;
        info.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.logicallyTunedTo.type = e_MeIdentifierType.E_ME_RDS_PI;
        info.logicallyTunedTo.value = 57345;
        info.physicallyTunedTo.value = 98100;
        info.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.infoFlags = 0x02;
        info.signalQuality = 0;

        t_MeProgramInfo info2 = new t_MeProgramInfo();

        info2.selector.band = e_MeBand.E_ME_FM;
        info2.selector.primaryId.value = 98200;
        info2.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info2.logicallyTunedTo.type = e_MeIdentifierType.E_ME_RDS_PI;
        info2.logicallyTunedTo.value = 555344;
        info2.physicallyTunedTo.value = 98200;
        info2.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info2.infoFlags = 0x05;
        info2.signalQuality = 10;

        t_MeProgramInfo info3 = new t_MeProgramInfo();

        info3.selector.band = e_MeBand.E_ME_AM;
        info3.selector.primaryId.value = 530;
        info3.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info3.physicallyTunedTo.value = 530;
        info3.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info3.infoFlags = 0x08;
        info3.signalQuality = 60;


        ArrayList<t_MeProgramInfo> infoArrayList = new ArrayList<>();
        infoArrayList.add(info);
        infoArrayList.add(info2);
        infoArrayList.add(info3);

        return infoArrayList;
    }

    @Override
    public ArrayList<t_MeProgramInfo> getProgramList(int i, byte b, byte b1, ArrayList<t_MeStationListFilter> arrayList) throws RemoteException {

        t_MeProgramInfo info = new t_MeProgramInfo();

        info.selector.band = e_MeBand.E_ME_FM;
        info.selector.primaryId.value = 98100;
        info.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.logicallyTunedTo.type = e_MeIdentifierType.E_ME_RDS_PI;
        info.logicallyTunedTo.value = 57345;
        info.physicallyTunedTo.value = 98100;
        info.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info.infoFlags = 0x02;
        info.signalQuality = 0;

        t_MeProgramInfo info2 = new t_MeProgramInfo();

        info2.selector.band = e_MeBand.E_ME_FM;
        info2.selector.primaryId.value = 98200;
        info2.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info2.logicallyTunedTo.type = e_MeIdentifierType.E_ME_RDS_PI;
        info2.logicallyTunedTo.value = 555344;
        info2.physicallyTunedTo.value = 98200;
        info2.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info2.infoFlags = 0x05;
        info2.signalQuality = 10;

        t_MeProgramInfo info3 = new t_MeProgramInfo();

        info3.selector.band = e_MeBand.E_ME_AM;
        info3.selector.primaryId.value = 530;
        info3.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info3.physicallyTunedTo.value = 530;
        info3.physicallyTunedTo.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        info3.infoFlags = 0x08;
        info3.signalQuality = 60;


        ArrayList<t_MeProgramInfo> infoArrayList = new ArrayList<>();
        infoArrayList.add(info);
        infoArrayList.add(info2);
        infoArrayList.add(info3);

        return infoArrayList;
    }

    @Override
    public int cancelAnnouncement(t_MeAnnouncement t_meAnnouncement) throws RemoteException {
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
        return 0;
    }

    @Override
    public int setFilterMetadata(ArrayList<Integer> arrayList) throws RemoteException {
        return 0;
    }

    @Override
    public int setPhaseDiversitySetting(byte b) throws RemoteException {
        return 0;
    }

    @Override
    public void getCurrentEpgList(getCurrentEpgListCallback getCurrentEpgListCallback)
            throws RemoteException {

    }
}
