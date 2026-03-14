package com.mitsubishielectric.ahu.keyboard;

import android.app.Application;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public class KeyboardApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        FontsOverride.setDefaultFont(this, "DEFAULT", "fonts/Burlingame_Pro_Regular.ttf");
        /*
        Change default ime

        Settings.Secure.putString(getContentResolver(), "disabled_system_input_methods", oldDefaultKeyboard);
        //enable your keyboard
        Settings.Secure.putString(getContentResolver(), Settings.Secure.ENABLED_INPUT_METHODS, "com.mitsubishielectric.ahu.keyboard/.MeaaIme");

        //set your keyboard as the new default keyboard
        Settings.Secure.putString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD, "com.mitsubishielectric.ahu.keyboard/.MeaaIme");
        try {
            Runtime.getRuntime().exec("su");
            Runtime.getRuntime().exec("ime enable com.mitsubishielectric.ahu.keyboard/.MeaaIme");
            Runtime.getRuntime().exec("ime set com.mitsubishielectric.ahu.keyboard/.MeaaIme");
        } catch (IOException e) {
            e.printStackTrace();
        }
        */
    }
}
