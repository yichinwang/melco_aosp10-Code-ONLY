package com.siriusxm.emma.platform.antennastatus;

public class NullAntennaState implements IAntennaStatus {
    //@Override
    //void setListener(long nativePtr){}

    @Override
    public AntennaState getAntennaState() {
        return AntennaState.UNKNOWN;
    }
}
