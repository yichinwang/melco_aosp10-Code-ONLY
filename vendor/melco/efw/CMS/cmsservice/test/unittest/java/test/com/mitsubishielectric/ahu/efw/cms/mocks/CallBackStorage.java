package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.util.Pair;

import java.util.*;

public class CallBackStorage {

    private Queue<Pair<String, List<Object>>> mCallbackStorage = new ArrayDeque<>();


    public boolean add(String callbackName, List<Object> params ) {
        return mCallbackStorage.offer(new Pair<>(callbackName, params));
    }

    public Pair<String, List<Object>> remove() {
       return mCallbackStorage.remove();
    }

    public Pair<String, List<Object>> peek() {
        return mCallbackStorage.peek();
    }

    public Pair<String, List<Object>> pool() {
        return mCallbackStorage.poll();
    }

    public void clear() {
        mCallbackStorage.clear();
    }


    public boolean isEmpty() {
        return mCallbackStorage.isEmpty();
    }

    public int size() {
        return mCallbackStorage.size();
    }

    public List<Object> getCallBackParameters(String callBackName) {
       Pair<String, List<Object>> found = mCallbackStorage
                .stream()
                .filter(c->c.first.equals(callBackName))
                .findFirst()
                .orElse(null);
        return  found != null ? found.second : null;
    }

    public boolean contains(String callBackName) {
        return getCallBackParameters(callBackName) != null;
    }

}
