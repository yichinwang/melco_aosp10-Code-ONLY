/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Listens for {@link CmsMsgType#UEVENT_MSG} messages from cmsd. */
public class UEventListener implements ICmsdSocketListener {

    /** Map key for uEvent message. */
    private static final String UEVENT_MSG_KEY = "MESSAGE";

    /** External listener that handles received uEvent map. */
    private final ICmsdListener mExternalListener;

    public UEventListener(@NonNull ICmsdListener extListener) {
        mExternalListener = extListener;
    }

    /**
     * Compares received message type with expected; if matches, converts payload to map
     * representation and notifies external uEvent listener.
     *
     * <p>{@link ICmsdSocketListener#handleMessage(CmsSocketMessage)}
     */
    @Override
    public void handleMessage(@NonNull CmsSocketMessage receivedMessage) {
        byte[] payload = receivedMessage.getPayload();
        Map<String, String> uEventMap = byteArrayToUEventMap(payload);
        mExternalListener.handleUEvent(uEventMap);
    }

    @NonNull
    public ICmsdListener getExternalListener() {
        return mExternalListener;
    }

    /**
     * Converts raw byte[] data to {@link String} and parses it to {@link Map} representation.
     *
     * @param payload - raw data to parse
     * @return map which represents payload data; empty map if failed to parse data
     */
    @NonNull
    private Map<String, String> byteArrayToUEventMap(@NonNull byte[] payload) {
        Map<String, String> result = new HashMap<>();
        String data = new String(payload);
        List<String> uEventParts = new ArrayList<>(Arrays.asList(data.split("\\s")));
        if (uEventParts.get(0).matches(".*@.*")) {
            result.put(UEVENT_MSG_KEY, uEventParts.get(0));
            uEventParts.remove(0);
        }
        for (String part : uEventParts) {
            String[] keyValuePair = part.split("=");
            if (keyValuePair.length == 2) {
                result.put(keyValuePair[0], keyValuePair[1]);
            }
        }
        return result;
    }
}
