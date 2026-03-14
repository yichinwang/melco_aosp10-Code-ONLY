package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;


import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;

import android.hardware.broadcastradio.melco.V1_0.*;
import android.os.RemoteException;

import com.test.TestUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

//このクラスではhal\BroadcastRadioServiceのインスタンス取得を行うクラス。
public class BroadcastRadioService_Prepare {

    public BroadcastRadioService getMelcoHal() throws Exception {
        Map<Integer, RadioTunerModule> moduleMap = new HashMap<Integer, RadioTunerModule>();
        // hal\BroadcastRadioServiceのインスタンス取得
        BroadcastRadioService melcoHal = new BroadcastRadioService();

        // RadioTunerModuleのインスタンス取得
        RadioTunerModule radioTunerModule = getRadioTunerModule();
        moduleMap.put(0, radioTunerModule);

        // hal\BroadcastRadioServiceのメンバ変数を、上記で作成したRadioTunerModuleのインスタンスに書き換え
        Field field = melcoHal.getClass().getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(melcoHal, moduleMap);

        return melcoHal;
    }

    private RadioTunerModule getRadioTunerModule() throws Exception {
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStub();
        return (RadioTunerModule)cnst.newInstance(im, mp);
    }

}
