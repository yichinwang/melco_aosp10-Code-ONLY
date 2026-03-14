package com.mitsubishielectric.ahu.android.carplay;

import  java.lang.Object;


public interface  CommandCompletionCallback {
    void onComplete(Object userData, int completionStatus);
}