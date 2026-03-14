package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.interfaces;

import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.TypeResult;

public interface ResultCallback {
    void listIsEmpty(boolean status, TypeResult typeResult);
}
