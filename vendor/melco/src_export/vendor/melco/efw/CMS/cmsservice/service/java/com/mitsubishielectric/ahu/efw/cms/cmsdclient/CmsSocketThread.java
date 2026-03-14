/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Performs socket messages reading routine and provides registering mechanism for uEvent and
 * command listeners.
 */
public class CmsSocketThread extends Thread implements ICmsSocket {

    /** High-level wrapper for JNI operations performing. */
    private final IJniConnector mJniConnector;

    /** Map of message subscribers. */
    private final Map<CmsMsgType, ConcurrentLinkedDeque<ICmsdSocketListener>> mSubscribers =
            new ConcurrentHashMap<>();

    /** Map of message listeners. */
    private final Map<CmsMsgType, ConcurrentLinkedDeque<ICmsdSocketListener>> mListenersMap =
            new ConcurrentHashMap<>();

    public CmsSocketThread(@NonNull IJniConnector jniConnector) {
        mJniConnector = jniConnector;
    }

    /**
     * Reads messages from socket in loop via JNI method call and notifies listeners according to
     * received message.
     *
     * <p>{@link Thread#run()}
     */
    @Override
    public void run() {
        while (true) {
            List<CmsSocketMessage> messages = mJniConnector.readMessageList();
            for (CmsSocketMessage message : messages) {
                mSubscribers.computeIfPresent(
                        message.getType(),
                        (type, listeners) -> {
                            listeners.forEach(l -> l.handleMessage(message));
                            return listeners;
                        });
                mListenersMap.computeIfPresent(
                        message.getType(),
                        (type, listeners) -> {
                            listeners.forEach(l -> l.handleMessage(message));
                            listeners.clear();
                            return listeners;
                        });
            }
        }
    }

    /** {@link ICmsSocket#launch()} */
    @Override
    public void launch() {
        this.start();
    }

    /**
     * {@link ICmsSocket#subscribe(CmsMsgType, ICmsdSocketListener)}
     *
     * @param msgType
     * @param listener
     */
    @Override
    public void subscribe(@NonNull CmsMsgType msgType, @NonNull ICmsdSocketListener listener) {
        mSubscribers.computeIfAbsent(msgType, type -> new ConcurrentLinkedDeque<>()).add(listener);
    }

    /**
     * {@link ICmsSocket#unsubscribe(ICmsdListener)}
     *
     * @param extListener
     */
    @Override
    public void unsubscribe(@NonNull ICmsdListener extListener) {
        mSubscribers
                .values()
                .forEach(
                        list ->
                                list.removeIf(
                                        listener -> {
                                            if (listener instanceof UEventListener) {
                                                UEventListener uEventListener =
                                                        (UEventListener) listener;
                                                return uEventListener
                                                        .getExternalListener()
                                                        .equals(extListener);
                                            } else {
                                                return false;
                                            }
                                        }));
    }

    /** {@link ICmsSocket#requestPerformCmd(CmsMsgType, ICmsdSocketListener)} */
    public void requestPerformCmd(
            @NonNull CmsMsgType msgType, @NonNull ICmsdSocketListener listener) {
        requestPerformCmd(msgType, new byte[0], listener);
    }
    /** {@link ICmsSocket#requestPerformCmd(CmsMsgType, byte[], ICmsdSocketListener)} */
    @Override
    public void requestPerformCmd(
            @NonNull CmsMsgType msgType,
            @NonNull byte[] data,
            @NonNull ICmsdSocketListener listener) {
        if (CmsMsgType.UEVENT_MSG != msgType) {
            mListenersMap
                    .computeIfAbsent(msgType, type -> new ConcurrentLinkedDeque<>())
                    .add(listener);
            CmsSocketMessage message = new CmsSocketMessage(msgType);
            message.setPayload(data);
            mJniConnector.writeMessage(message);
        }
    }
}
