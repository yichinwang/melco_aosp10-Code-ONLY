package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.design.widget.TabLayout;
import android.support.v4.app.ActivityCompat;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main.FragmentListAdapter;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.actions.AudioMicActions;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.actions.AudioModeActions;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.actions.SignalProcessingActions;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command.CommandHandler;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command.CommandReceiver;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command.ICommandSetup;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.main.FragmentListAdapter;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.audiomode.AudioModeFragment;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.carplay.CarPlayFragment;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.ecall.ECallFragment;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.micmanager.MicManagerFragment;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.ui.signalprocessing.SignalProcessingFragment;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils.ServiceConnector;

import java.io.Closeable;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 200;
    private boolean permissionToRecordAccepted = false;
    private String[] permissions = {Manifest.permission.RECORD_AUDIO};
    private BroadcastReceiver mReceiver;

    private ICommandSetup[] mAllActions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ServiceConnector serviceConnector = new ServiceConnector(this);
        AudioModeActions audioModeActions = new AudioModeActions(serviceConnector);
        AudioMicActions audioMicActions = new AudioMicActions(serviceConnector);
        SignalProcessingActions signalProcessingActions =
                new SignalProcessingActions(serviceConnector);
        serviceConnector.bindAllService(); //After all actions registered their connect handlers

        PagerAdapter sectionsPagerAdapter = new FragmentListAdapter(getSupportFragmentManager(),
                new AudioModeFragment().withActions(audioModeActions),
                new MicManagerFragment().withActions(audioMicActions),
                new SignalProcessingFragment().withActions(signalProcessingActions),
                new CarPlayFragment().withServices(serviceConnector),
                new ECallFragment().withServices(serviceConnector));
        ViewPager viewPager = findViewById(R.id.view_pager);
        viewPager.setAdapter(sectionsPagerAdapter);
        TabLayout tabs = findViewById(R.id.tabs);
        tabs.setupWithViewPager(viewPager);

        ActivityCompat.requestPermissions(this, permissions,
                REQUEST_RECORD_AUDIO_PERMISSION);

        IntentFilter filter = new IntentFilter();
        filter.addAction(
                "com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.intent.action.TEST"
        );

        mAllActions = new ICommandSetup[]{
                audioModeActions,
                audioMicActions,
                signalProcessingActions
        };
        CommandHandler commandHandler = new CommandHandler(mAllActions);
        mReceiver = new CommandReceiver(commandHandler);
        registerReceiver(mReceiver, filter);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length == 0) return;

        switch (requestCode) {
            case REQUEST_RECORD_AUDIO_PERMISSION:
                permissionToRecordAccepted = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                break;
        }
        if (!permissionToRecordAccepted) {
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(mReceiver);
        for (ICommandSetup action : mAllActions) {
            action.close();
        }
        super.onDestroy();
    }
}