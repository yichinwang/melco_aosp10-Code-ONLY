package android.hardware.broadcastradio.melco.V1_0;

import android.os.RemoteException;

import java.util.ArrayList;

public class IMelcoTunerDiagStub extends IMelcoTunerDiag.Stub {

    @Override
    public int startDiagEngMode(byte b) throws RemoteException {
        return 0;
    }

    @Override
    public int stopDiagEngMode() throws RemoteException {
        return 0;
    }

    @Override
    public void getSignalQualityFM(getSignalQualityFMCallback getSignalQualityFMCallback) throws RemoteException {

        t_MeFMSignalQuality fmSignalQuality = new t_MeFMSignalQuality();

        fmSignalQuality.type = e_MeTunerType.E_ME_MAIN_TUNER;
        fmSignalQuality.level = 50;
        fmSignalQuality.multipath = 60;
        fmSignalQuality.usn = 70;
        fmSignalQuality.ifValue = 80;
        fmSignalQuality.bw = 85;
        fmSignalQuality.mod = 90;
        fmSignalQuality.inputAGC = 95;
        fmSignalQuality.feadbackAGC = 100;
        fmSignalQuality.levelMain = 150;
        fmSignalQuality.levelSub = 200;
        fmSignalQuality.qLevel = 100;

        ArrayList<t_MeFMSignalQuality> fmSignalQualities = new ArrayList<>();
        fmSignalQualities.add(fmSignalQuality);
        getSignalQualityFMCallback.onValues(0, fmSignalQualities);
    }

    @Override
    public void getSignalQualityAM(getSignalQualityAMCallback getSignalQualityAMCallback) throws RemoteException {

        t_MeAMSignalQuality amSignalQuality = new t_MeAMSignalQuality();

        amSignalQuality.level = 50;
        amSignalQuality.adjacent = 55;
        amSignalQuality.ifValue = 60;
        amSignalQuality.coChannel = 65;
        amSignalQuality.mod = 70;
        amSignalQuality.inputAGC = 75;
        amSignalQuality.feadbackAGC = 80;

        ArrayList<t_MeAMSignalQuality> amSignalQualities = new ArrayList<>();
        amSignalQualities.add(amSignalQuality);
        getSignalQualityAMCallback.onValues(0, amSignalQualities);
    }

    @Override
    public void getSignalQualityDAB(getSignalQualityDABCallback getSignalQualityDABCallback) throws RemoteException {

        t_MeDABSignalQuality dabSignalQuality = new t_MeDABSignalQuality();

        dabSignalQuality.type = e_MeTunerType.E_ME_MAIN_TUNER;
        dabSignalQuality.frequency = 174928;
        dabSignalQuality.level = 60;
        dabSignalQuality.sn = 70;
        dabSignalQuality.berSignificant = 80;
        dabSignalQuality.berExponent = 85;

        ArrayList<t_MeDABSignalQuality> dabSignalQualities = new ArrayList<>();
        dabSignalQualities.add(dabSignalQuality);
        getSignalQualityDABCallback.onValues(0, dabSignalQualities);
    }

    @Override
    public void getAntennaStatus(getAntennaStatusCallback getAntennaStatusCallback) throws RemoteException {

        t_MeAntennaStatus antennaStatus = new t_MeAntennaStatus();

        antennaStatus.type = e_MeTunerType.E_ME_MAIN_TUNER;
        antennaStatus.frequency = 98500;
        antennaStatus.phantomSupplyVoltage = 30;
        antennaStatus.phantomSupplyCurrent = 80;
        antennaStatus.antennaStatus = e_MeAntennaStatus.E_ME_ANTENNA_OPEN;

        ArrayList<t_MeAntennaStatus> antennaStatuses = new ArrayList<>();
        antennaStatuses.add(antennaStatus);
        getAntennaStatusCallback.onValues(0, antennaStatuses);
    }

    @Override
    public void getRadioHistoricalData(getRadioHistoricalDataCallback getRadioHistoricalDataCallback) throws RemoteException {

        t_MeRadioHistoricalData radioHistoricalDataFm = new t_MeRadioHistoricalData();
        t_MeRadioHistoricalData radioHistoricalDataAm = new t_MeRadioHistoricalData();

        radioHistoricalDataFm.band = e_MeBand.E_ME_FM;
        radioHistoricalDataFm.totalUsageTime = 15;

        radioHistoricalDataAm.band = e_MeBand.E_ME_AM;
        radioHistoricalDataAm.totalUsageTime = 30;

        ArrayList<t_MeRadioHistoricalData> radioHistoricalDataArrayList = new ArrayList<>();
        radioHistoricalDataArrayList.add(radioHistoricalDataFm);
        radioHistoricalDataArrayList.add(radioHistoricalDataAm);
        getRadioHistoricalDataCallback.onValues(0, radioHistoricalDataArrayList);
    }

    @Override
    public int tune(t_MeProgramSelector t_meProgramSelector, byte b, byte b1) throws RemoteException {
        return 0;
    }

    @Override
    public int step(boolean b, boolean b1, int i, byte b2) throws RemoteException {
        return 0;
    }

    @Override
    public int seek(boolean b, boolean b1, int i, byte b2) throws RemoteException {
        return 0;
    }

    @Override
    public int setBand(int i) throws RemoteException {
        return 0;
    }

    @Override
    public void cancel(byte b) throws RemoteException {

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
    public int deviceWrite(int i, String s) throws RemoteException {

        return 0;
    }

    @Override
    public void deviceRead(int i, String s, deviceReadCallback deviceReadCallback) throws RemoteException {

        deviceReadCallback.onValues(e_MeResult.E_ME_OK, 4, "0dba");

    }

    @Override
    public void getTunerUseState(getTunerUseStateCallback getTunerUseStateCallback) throws RemoteException {

    }

    @Override
    public void getVendorStatus(int i, getVendorStatusCallback getVendorStatusCallback) throws RemoteException {

    }

    @Override
    public void close() throws RemoteException {

    }
}
