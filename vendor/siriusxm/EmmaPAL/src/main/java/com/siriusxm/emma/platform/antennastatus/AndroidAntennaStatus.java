package com.siriusxm.emma.platform.antennastatus;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

public class AndroidAntennaStatus extends BroadcastReceiver implements IAntennaStatus {
    public static final String ACTION_FILTER = "platform.antenna.ANTENNA_CONNECTIVITY_CHANGE";

    private AntennaState m_antennaState = AntennaState.UNKNOWN;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context != null && intent != null) {
            Bundle b = intent.getExtras();
            if (b != null) {
                int antennaState = b.getInt("antenna_state");
                updateStatus(context, antennaState);
            }
        }
    }

    public void updateStatus(Context context, int antennaState) {
        m_antennaState = fromGeneratedState(antennaState);
        AntennaStatus.INSTANCE.statusChanged();
    }

    @Override
    public AntennaState getAntennaState() {
        return m_antennaState;
    }

    AntennaState fromGeneratedState(int antennaState) {
        if(antennaState == com.siriusxm.emma.generated.IAntennaStatus.AntennaState.Connected.swigValue()) {
            return AntennaState.CONNECTED;
        }
        else if(antennaState == com.siriusxm.emma.generated.IAntennaStatus.AntennaState.Disconnected.swigValue()) {
            return AntennaState.DISCONNECTED;
        }
        else if(antennaState == com.siriusxm.emma.generated.IAntennaStatus.AntennaState.Shorted.swigValue()) {
            return AntennaState.SHORTED;
        }

        return AntennaState.UNKNOWN;
    }
}
