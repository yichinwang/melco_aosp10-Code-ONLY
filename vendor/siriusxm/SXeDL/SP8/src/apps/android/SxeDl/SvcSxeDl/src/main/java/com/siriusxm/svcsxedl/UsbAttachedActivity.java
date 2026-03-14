package com.siriusxm.svcsxedl;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.sxm.sxedl.SxeDlSvc;

/**
 * This is a "fake" activity - to handle launch after USB Confirmatio Dialog.
 * This activity does nothing - just exits.
 */
public class UsbAttachedActivity extends Activity  {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        finish();
    }
}
