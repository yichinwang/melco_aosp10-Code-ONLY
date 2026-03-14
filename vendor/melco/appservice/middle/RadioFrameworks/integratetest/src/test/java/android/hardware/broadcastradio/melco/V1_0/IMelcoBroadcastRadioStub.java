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
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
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

public class IMelcoBroadcastRadioStub extends IMelcoBroadcastRadio.Stub {

    //getAnnouncementType、onListUpdateで利用する変数
    public ArrayList<Byte> byteArrayList = new ArrayList<>();
    public static IMelcoAnnouncementListener iMelcoAnnouncementListener;

    @Override
    public void getProperties(IMelcoBroadcastRadio.getPropertiesCallback getPropertiesCallback) throws RemoteException {

    }

    @Override
    public void getBroadcastProperties(getBroadcastPropertiesCallback getBroadcastPropertiesCallback) throws RemoteException {

    }

    @Override
    public int setBroadcastProperties(ArrayList<Integer> arrayList) throws RemoteException {
        return 0;
    }

    @Override
    public void getTunerProperties(getTunerPropertiesCallback getTunerPropertiesCallback) throws RemoteException {

    }

    @Override
    public int setTunerProperties(ArrayList<t_MeTunerProperties> arrayList) throws RemoteException {
        return 0;
    }

    @Override
    public ArrayList<Byte> getImage(int i) throws RemoteException {
        return null;
    }

    @Override
    public void openSession(IMelcoTunerCallback iMelcoTunerCallback, IMelcoBroadcastRadio.openSessionCallback openSessionCallback) throws RemoteException {
        openSessionCallback.onValues(0, new IMelcoTunerSessionStub());

    }

    @Override
    public void openDiagSession(IMelcoTunerDiagCallback iMelcoTunerDiagCallback, IMelcoBroadcastRadio.openDiagSessionCallback openDiagSessionCallback) throws RemoteException {
        openDiagSessionCallback.onValues(0, new IMelcoTunerDiagStub());
    }

    @Override
    public void getAmFmRegionConfig(boolean b, IMelcoBroadcastRadio.getAmFmRegionConfigCallback getAmFmRegionConfigCallback) throws RemoteException {

    }

    @Override
    public void getDabRegionConfig(IMelcoBroadcastRadio.getDabRegionConfigCallback getDabRegionConfigCallback) throws RemoteException {

    }

    @Override
    public void registerAnnouncementListener(ArrayList<Byte> arrayList, IMelcoAnnouncementListener iMelcoAnnouncementListener, IMelcoBroadcastRadio.registerAnnouncementListenerCallback registerAnnouncementListenerCallback) throws RemoteException {

        byteArrayList = arrayList;
        iMelcoAnnouncementListener = iMelcoAnnouncementListener;

        //Hal用AnnouncementListを生成
        t_MeVendorKeyValue t_meVendorKeyValue = new t_MeVendorKeyValue();
        t_meVendorKeyValue.key = "Test";
        t_meVendorKeyValue.value = "Integrate";

        t_MeProgramIdentifier identifier = new t_MeProgramIdentifier();
        identifier.type = e_MeAnnouncementType.E_ME_DAB_EMERGENCY;
        identifier.value = 98100;

        t_MeAnnouncement t_meAnnouncement = new t_MeAnnouncement();
        t_meAnnouncement.type = e_MeAnnouncementType.E_ME_DAB_EMERGENCY;
        t_meAnnouncement.selector.band = e_MeBand.E_ME_FM;
        t_meAnnouncement.selector.primaryId.value = 98100;
        t_meAnnouncement.selector.primaryId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        t_meAnnouncement.selector.secondaryIds.add(identifier);
        t_meAnnouncement.vendorInfo.add(t_meVendorKeyValue);

        ArrayList<t_MeAnnouncement> announcementList = new ArrayList<>();
        announcementList.add(t_meAnnouncement);

        if(arrayList.indexOf(e_MeAnnouncementType.E_ME_RDS_EMERGENCY) != -1){
            iMelcoAnnouncementListener.onListUpdated(announcementList);
        }
        registerAnnouncementListenerCallback.onValues(e_MeResult.E_ME_OK, new IMelcoCloseHandleStub());
    }

    @Override
    public int factorySetting(byte b) throws RemoteException {
        return 0;
    }

    @Override
    public ArrayList<Byte> getAnnouncementType() throws RemoteException {
        return byteArrayList;
    }
}
