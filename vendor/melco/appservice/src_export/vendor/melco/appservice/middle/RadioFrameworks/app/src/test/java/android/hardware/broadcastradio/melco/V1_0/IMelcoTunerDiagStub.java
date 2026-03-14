package android.hardware.broadcastradio.melco.V1_0;

import android.os.RemoteException;

public class IMelcoTunerDiagStub extends  IMelcoTunerDiag.Stub {
    public static final int EXCEPTION_CODE_NON_EXCEPTION = 0;
    public static final int EXCEPTION_CODE_REMOTE_EXCEPTION = 1;
    public static final int EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION = 2;
    public static final int EXCEPTION_CODE_RUNTIME_EXCEPTION = 3;
    private int mException = EXCEPTION_CODE_NON_EXCEPTION;

    public void setException(int mException) {
        this.mException = mException;
    }

    @Override
    public int startDiagEngMode(byte b) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION){
            throw new UnsupportedOperationException("Failed to startDiagEngMode");
        }
        return 0;
    }

    @Override
    public int stopDiagEngMode() throws RemoteException {
        return 0;
    }

    @Override
    public void getSignalQualityFM(getSignalQualityFMCallback getSignalQualityFMCallback) throws RemoteException {

    }

    @Override
    public void getSignalQualityAM(getSignalQualityAMCallback getSignalQualityAMCallback) throws RemoteException {

    }

    @Override
    public void getSignalQualityDAB(getSignalQualityDABCallback getSignalQualityDABCallback) throws RemoteException {

    }

    @Override
    public void getAntennaStatus(getAntennaStatusCallback getAntennaStatusCallback) throws RemoteException {

    }

    @Override
    public void getRadioHistoricalData(getRadioHistoricalDataCallback getRadioHistoricalDataCallback) throws RemoteException {

    }

    @Override
    public int tune(t_MeProgramSelector t_meProgramSelector, byte b, byte b1) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION){
            throw new UnsupportedOperationException("Failed to tune");
        }
        return 0;
    }

    @Override
    public int step(boolean b, boolean b1, int i, byte b2) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION){
            throw new UnsupportedOperationException("Failed to step");
        }
        return 0;
    }

    @Override
    public int seek(boolean b, boolean b1, int i, byte b2) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION){
            throw new UnsupportedOperationException("Failed to seek");
        }
        return 0;
    }

    @Override
    public int setBand(int i) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION){
            throw new UnsupportedOperationException("Failed to setBand");
        }
        return 0;
    }

    @Override
    public void cancel(byte b) throws RemoteException {
        switch (mException){
            case EXCEPTION_CODE_REMOTE_EXCEPTION:
                throw new RemoteException("Failed to cancel");
            case EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION:
                throw new UnsupportedOperationException("Failed to cancel");
            default:
                    // NOP
                break;
        }
    }

    @Override
    public void getProgramInformation(getProgramInformationCallback getProgramInformationCallback) throws RemoteException {
        if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
            throw new RuntimeException("Failed to getProgramInformation");
        }
    }

    @Override
    public int deviceWrite(int i, String s) throws RemoteException {
        if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION){
            throw new UnsupportedOperationException("Failed to getProgramInformation");
        }
        return 0;
    }

    @Override
    public void deviceRead(int i, String s, deviceReadCallback deviceReadCallback) throws RemoteException {

    }

    @Override
    public void getTunerUseState(getTunerUseStateCallback getTunerUseStateCallback) throws RemoteException {

        if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
            throw new RuntimeException("Failed to getProgramInformation");
        }
    }

    @Override
    public void getVendorStatus(int i, getVendorStatusCallback getVendorStatusCallback) throws RemoteException {

    }

    @Override
    public void close() throws RemoteException {
        if(mException == EXCEPTION_CODE_REMOTE_EXCEPTION){
            throw new RemoteException("Failed to close");
        }

    }
}
