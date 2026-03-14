package com.ParcelTest;

import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.test.IBinderStub;
import com.test.TestUtils;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import java.util.ArrayList;

@Implements(android.os.Parcel.class)

public class ShadowParcelService {

    int countInt = 0;
    int countLong = 0;
    int countBundle = 0;
    int countString = 0;

    //パラメータを格納するリストを用意
    ArrayList<Integer> parcelArrylnt = new ArrayList<>();
    ArrayList<Long> parcelArrylong = new ArrayList<>();
    ArrayList<Bundle> bundleAarry =new ArrayList<>();
    ArrayList<String> parcelArryString = new ArrayList<>();

    @Implementation
    public int readInt() {

        return parcelArrylnt.get(countInt++);
    }

    @Implementation
    public long readLong() {

        return parcelArrylong.get(countLong++);
    }

    @Implementation
    public Bundle readBundle() {

        return bundleAarry.get(countBundle++);
    }

    @Implementation
    public String readString() {

        return parcelArryString.get(countString++);
    }

    @Implementation
    public void writeInt(int param) {

        parcelArrylnt.add(param);
    }

    @Implementation
    public void writeLong(long param) {

        parcelArrylong.add(param);
    }

    @Implementation
    public void writeBundle(Bundle param) {

        bundleAarry.add(param);
    }

    @Implementation
    public void writeString(String param) {

        parcelArryString.add(param);
    }

}