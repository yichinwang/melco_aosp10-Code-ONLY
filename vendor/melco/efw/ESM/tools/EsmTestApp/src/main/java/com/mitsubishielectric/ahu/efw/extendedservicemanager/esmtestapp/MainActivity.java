/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extendedservicemanager.esmtestapp;

import android.app.Activity;
import android.os.Bundle;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import java.util.function.Consumer;

public class MainActivity extends Activity {
    private CommandReceiver mCommandReceiver;

    private final EsmAdapter mEsmAdapter =
            new EsmAdapter(
                    new Consumer<ExtSrvManager>() {
                        @Override
                        public void accept(ExtSrvManager extSrvManager) {
                            mCommandReceiver.setEsm(extSrvManager);
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mCommandReceiver = new CommandReceiver(this);
        mEsmAdapter.connectToEsm(this);
    }
}
