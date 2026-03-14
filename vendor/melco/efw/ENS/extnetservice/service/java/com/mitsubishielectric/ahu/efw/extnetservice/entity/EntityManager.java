/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.entity;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.isNull;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenInstanceOutput;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.ArraySet;
import com.mitsubishielectric.ahu.efw.extnetservice.RemoteListenerList;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeExtraDataEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeFlagEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Store, change and control Entities. Each request to entity change is passed to EntityManager.
 * EntityManager request appropriate controllers is change allowed or not and does or does not
 * change. Also EntityManager is only one component which stores and manages entities' relations.
 *
 * <p>Each Entity is wrapped in Node. Node store entity's controller and relation between other
 * entities.
 */
public final class EntityManager {

    private static final Logger mLogger =
            new Logger(EntityManager.class.getSimpleName(), Constants.PumlTags.TAG_SERVICE);

    private static final boolean WITH_REQUEST = true;
    private static final boolean WITHOUT_REQUEST = false;
    private static final List<String> MODEM_CTRL_FLAGS =
            Arrays.asList(
                    Constants.ExtraDataFlags.SYNC_MODEM_FLAGS,
                    Constants.ExtraDataFlags.MODEM_CTL_DTR,
                    Constants.ExtraDataFlags.MODEM_CTL_RTS,
                    Constants.ExtraDataFlags.MODEM_CTL_CAR,
                    Constants.ExtraDataFlags.MODEM_CTL_DSR);

    /** Storage of Node */
    private final ArrayMap<ParcelUuid, Node> mUuidToEntityMap = new ArrayMap<>();

    /**
     * Listener which is linked to death for all controllers and clear entities in case of death of
     * some controller. There is no reason to handle entities with death controllers.
     */
    private final DeadObjectListener mListener = new DeadObjectListener();

    /** Class list of listeners and generate event */
    private final RemoteListenerList<IEntityEventListener> mListenersList =
            new RemoteListenerList<>();

    /**
     * Registers listener for "Entity state changed" events.
     *
     * @param listener is entity event listener.
     * @param filter   is a filter for events to be listen. If filter is null then listener will be
     *                 notified about all events.
     * @return {@link ResultCode#RC_OK) in case of success.
     */
    public ResultCode registerListener(
            @NonNull IEntityEventListener listener, @Nullable EntityQuery filter) {
        mLogger.d(
                "-> registerListener ("
                        + shortenInstanceOutput(listener)
                        + ", "
                        + isNull(filter)
                        + ")");
        if (filter == null) {
            filter = new EntityQuery();
        }
        return mListenersList.registerListener(listener, filter);
    }

    /** Unregisters listener for "Entity state changed" events. */
    public ResultCode unregisterListener(@NonNull IEntityEventListener listener) {
        mLogger.d("-> unregisterListener (" + shortenInstanceOutput(listener) + ")");
        return mListenersList.unregisterListener(listener);
    }

    /**
     * Update listener for "Entity state changed" events.
     *
     * @param listener is an entity listener.
     * @param filter is a new EntityQuery for filtering.
     */
    public ResultCode updateListener(
            @NonNull IEntityEventListener listener, @Nullable EntityQuery filter) {
        mLogger.d(
                "-> updateListener ("
                        + shortenInstanceOutput(listener)
                        + ", "
                        + isNull(filter)
                        + ")");
        unregisterListener(listener);
        return registerListener(listener, filter);
    }

    /**
     * Find and return entities which satisfying query.
     *
     * @param query is an EntityQuery.
     * @return list with filtered entities.
     */
    @NonNull
    public List<Entity> getEntitiesByQuery(@Nullable EntityQuery query) {
        mLogger.d("-> getEntityByQuery (" + query + ")");
        List<Entity> result = new ArrayList<>();
        try {
            result = (query == null ? new EntityQuery() : query).eval(getAllEntities());
        } catch (Exception e) {
            mLogger.d("getEntitiesByQuery() exception " + e.toString());
        }
        return result;
    }

    /**
     * Find and return lower entities for required entity.
     *
     * @param topId is an id of required top entity.
     * @return list with lower entities.
     */
    @NonNull
    public List<Entity> getLowerEntities(@NonNull ParcelUuid topId) {
        try {
            final Entity topEntity = mUuidToEntityMap.get(topId).getEntity();
            mLogger.d("-> getLowerEntities (" + shortenUuid(topId) + "=" + topEntity + ")");
        } catch (NullPointerException e) {
            mLogger.e("-> getLowerEntities(" + shortenUuid(topId) + ") Uuid is not registered");
        }

        List<Entity> result = new ArrayList<>();
        synchronized (mUuidToEntityMap) {
            if (mUuidToEntityMap.containsKey(topId)) {
                result.addAll(mUuidToEntityMap.get(topId).getLowerEntities());
            }
        }
        return result;
    }

    public List<Entity> getUpperEntities(ParcelUuid lowerId) {
        List<Entity> result = new ArrayList<>();
        synchronized (mUuidToEntityMap) {
            if (mUuidToEntityMap.containsKey(lowerId)) {
                result.addAll(mUuidToEntityMap.get(lowerId).getUpperEntities());
            }
        }
        return result;
    }

    /**
     * Add new entity in entities collection
     *
     * @param entity is an Entity which created and provided by a plug-in.
     * @param controller is an IEntityController callback to control the plug-in's entity state by
     *     ExtNetworkService. this parameter can be null
     * @return result code of operation. Also if operation is done successfully then appropriate
     *     listeners will be notified via IEntityEventListener#onAdded method.
     */
    @NonNull
    public ResultCode addEntity(@NonNull Entity entity, @Nullable IEntityController controller) {
        ResultCode result = ResultCode.RC_ERROR;
        mLogger.d("-> addEntity (" + entity + ", " + isNull(controller) + ")");
        ParcelUuid id = entity.getId();
        if (id == null) {
            mLogger.e(entity + " UUID equals null");
        } else {
            synchronized (mUuidToEntityMap) {
                if (mUuidToEntityMap.containsKey(id)) {
                    result = ResultCode.RC_UUID_COLLISION;
                } else {
                    if (controller == null) {
                        controller = new DefaultController();
                        result = ResultCode.RC_OK;
                    } else {
                        try {
                            controller.asBinder().linkToDeath(mListener, 0);
                            result = ResultCode.RC_OK;
                        } catch (RemoteException e) {
                            result = ResultCode.RC_REMOTE_EXCEPTION;
                        }
                    }
                }

                if (ResultCode.RC_OK == result) {
                    Node node = new Node(new Entity(entity), controller);
                    try {
                        mLogger.d("addEntity(): adding new Node(" + node.toString() + ").");
                        mUuidToEntityMap.put(id, node);
                    } catch (Exception e) {
                        mLogger.d("addEntity() exception " + e.toString());
                    }
                    mListenersList.generateEvent(entity, l -> l.onAdd(id));
                }
            }
        }
        return result;
    }

    /**
     * Remove entity by uuid from entities collection.
     *
     * @param id is an uuid of Entity to remove.
     * @return result code of operation. Also if operation is done successfully then listeners will
     *     be notified via IEntityEventListener#onRemoved(ParcelUuid).
     */
    @NonNull
    public ResultCode removeEntity(@NonNull ParcelUuid id) {
        ResultCode result;
        mLogger.d("-> removeEntity (" + shortenUuid(id) + ")");

        synchronized (mUuidToEntityMap) {
            Node node = mUuidToEntityMap.get(id);
            if (node == null) {
                result = ResultCode.RC_UUID_DOES_NOT_EXIST;
            } else {
                result = removeNode(node, RequestType.DIRECT_REQUEST);
            }
        }
        return result;
    }

    /**
     * Add new entity to the top level of the chain in entities collection
     *
     * @param top is an Entity which created and provided by a plug-in.
     * @param lowers is an existed entities in the chain
     * @param controller is an IEntityController callback to control the plug-in's entity state by
     *     ExtNetworkService. this parameter can be null
     * @return result code of operation. Also if operation is done successfully then appropriate
     *     listeners will be notified via IEntityEventListener#onAdded method.
     */
    @NonNull
    public ResultCode addTopEntity(
            @NonNull Entity top,
            @NonNull List<ParcelUuid> lowers,
            @Nullable IEntityController controller) {
        ParcelUuid id = top.getId();
        ResultCode result;
        mLogger.d(
                "-> addTopEntity ("
                        + top
                        + ", "
                        + Utils.shortenUuidList(lowers)
                        + ", "
                        + isNull(controller)
                        + ")");

        synchronized (mUuidToEntityMap) {
            if (!mUuidToEntityMap.keySet().containsAll(lowers)) {
                result = ResultCode.RC_UUID_DOES_NOT_EXIST;
            } else {
                result = addEntity(top, controller);
                if (result == ResultCode.RC_OK) {

                    Node topNode = mUuidToEntityMap.get(id);
                    topNode.getEntity().setAvailable(false);

                    for (ParcelUuid lowerId : lowers) {
                        Node lowerNode = mUuidToEntityMap.get(lowerId);
                        lowerNode.addTopNode(topNode);
                    }

                    if (top.isAvailable()) {
                        setNodeAvailable(topNode, true, RequestType.DIRECT_REQUEST, WITH_REQUEST);
                    }
                }
            }
        }
        return result;
    }

    /**
     * Add new entity to the top level of the chain in entities collection, also copies ExtraData
     * from lower entity to the top entity
     *
     * @param top is an Entity which created and provided by a plug-in.
     * @param lowerId is an ID of lower entity
     * @param controller is an IEntityController callback to control the plug-in's entity state by
     *     ExtNetworkService. this parameter can be null
     * @return result code of operation. Also if operation is done successfully then appropriate
     *     listeners will be notified via IEntityEventListener#onAdded method.
     */
    @NonNull
    public ResultCode addTopEntityWithCopyingExtraData(
            @NonNull Entity top,
            @NonNull ParcelUuid lowerId,
            @Nullable IEntityController controller) {
        ResultCode result = addTopEntity(top, Collections.singletonList(lowerId), controller);
        if (result == ResultCode.RC_OK) {
            top.copyExtraDataFrom(mUuidToEntityMap.get(lowerId).getEntity());
        }
        return result;
    }

    /**
     * Update available state of Entity.
     *
     * @param id is an id of required Entity.
     * @param available is a new available state of the Entity.
     * @return result code of operation. Also if operation is done successfully then listeners will
     *     be notified via IEntityEventListener#onChangeAvailable(ParcelUuid,
     *     ChangeEntityAvailableEvent).
     */
    @NonNull
    public ResultCode setAvailable(@NonNull ParcelUuid id, boolean available) {
        ResultCode result;
        mLogger.d("-> setAvailable (" + shortenUuid(id) + ", " + available + ")");

        result = setAvailable(id, available, WITH_REQUEST);

        return result;
    }

    /**
     * Set extra data value by key for required Entity.
     *
     * @param id is an Uuid of required Entity.
     * @param key is a key of extra data.
     * @param value is a value of extra data.
     * @return result code of operation. Also is operation is done successfully then listeners will
     *     be notified via IEntityEventListener#onChangeAvailable(Uuid, ChangeEntityExtraDataEvent).
     */
    @NonNull
    public ResultCode setExtraData(
            @NonNull ParcelUuid id, @NonNull String key, @Nullable String value) {
        ResultCode result;
        mLogger.d("-> setExtraData (" + shortenUuid(id) + ", " + key + ", " + value + ")");

        result = setExtraData(id, key, value, WITH_REQUEST);

        return result;
    }

    /**
     * Set flag for Entity by uuid.
     *
     * @param id is an Uuid of required Entity.
     * @param flag is a bit mask for flags which should be set.
     * @param addNotRemove should be <code>true</code> if flag should be added.
     * @return result code of operation. Also if flags are changed then listeners will be notified
     *     via IEntityEventListener#onChangedFlag(ParcelUuid, ChangedFlagEvent).
     */
    @NonNull
    public ResultCode setFlag(@NonNull ParcelUuid id, @NonNull String flag, boolean addNotRemove) {
        ResultCode result;
        mLogger.d("-> setFlag (" + shortenUuid(id) + ", " + flag + ", " + addNotRemove + ")");

        result = setFlag(id, flag, addNotRemove, WITH_REQUEST);

        return result;
    }

    /**
     * Update available state of Entity without request.
     *
     * @param id is an id of required Entity.
     * @param available is a new available state of the Entity.
     * @return result code of operation. Also if operation is done successfully then listeners will
     *     be notified via IEntityEventListener#onChangeAvailable(ParcelUuid,
     *     ChangeEntityAvailableEvent).
     */
    @NonNull
    public ResultCode setAvailableWithoutRequest(@NonNull ParcelUuid id, boolean available) {
        ResultCode result;
        mLogger.d("-> setAvailableWithoutRequest (" + shortenUuid(id) + ", " + available + ")");

        result = setAvailable(id, available, WITHOUT_REQUEST);

        return result;
    }

    /**
     * Set extra data value by key for required Entity without request.
     *
     * @param id is an Uuid of required Entity.
     * @param key is a key of extra data.
     * @param value is a value of extra data.
     * @return result code of operation. Also is operation is done successfully then listeners will
     *     be notified via IEntityEventListener#onChangeAvailable(Uuid, ChangeEntityExtraDataEvent).
     */
    @NonNull
    public ResultCode setExtraDataWithoutRequest(
            @NonNull ParcelUuid id, @NonNull String key, @Nullable String value) {
        ResultCode result;
        mLogger.d(
                "-> setExtraDataWithoutRequest ("
                        + shortenUuid(id)
                        + ", "
                        + key
                        + ", "
                        + value
                        + ")");

        result = setExtraData(id, key, value, WITHOUT_REQUEST);

        mLogger.d(
                "<- setExtraDataWithoutRequest ("
                        + id
                        + ", "
                        + key
                        + ", "
                        + value
                        + ") result: "
                        + result);
        return result;
    }

    /**
     * Set flag for Entity by uuid without request.
     *
     * @param id is an Uuid of required Entity.
     * @param flag is a bit mask for flags which should be set.
     * @param addNotRemove should be <code>true</code> if flag should be added.
     * @return result code of operation. Also if flags are changed then listeners will be notified
     *     via IEntityEventListener#onChangedFlag(ParcelUuid, ChangedFlagEvent).
     */
    @NonNull
    public ResultCode setFlagWithoutRequest(
            @NonNull ParcelUuid id, @NonNull String flag, boolean addNotRemove) {
        ResultCode result;
        mLogger.d(
                "-> setFlagWithoutRequest ("
                        + shortenUuid(id)
                        + ", "
                        + flag
                        + ", "
                        + addNotRemove
                        + ")");

        result = setFlag(id, flag, addNotRemove, WITHOUT_REQUEST);

        return result;
    }

    @NonNull
    private ResultCode setAvailable(
            @NonNull ParcelUuid id, boolean available, boolean withRequest) {
        ResultCode result;

        synchronized (mUuidToEntityMap) {
            if (!mUuidToEntityMap.containsKey(id)) {
                result = ResultCode.RC_UUID_DOES_NOT_EXIST;
            } else {
                Node node = mUuidToEntityMap.get(id);
                result = setNodeAvailable(node, available, RequestType.DIRECT_REQUEST, withRequest);
            }
        }

        return result;
    }

    @NonNull
    private ResultCode setExtraData(
            @NonNull ParcelUuid id,
            @NonNull String key,
            @Nullable String value,
            boolean withRequest) {
        ResultCode result;

        synchronized (mUuidToEntityMap) {
            if (!mUuidToEntityMap.containsKey(id)) {
                result = ResultCode.RC_UUID_DOES_NOT_EXIST;
            } else {
                Node node = mUuidToEntityMap.get(id);

                result = setNodeExtraData(node, key, value, withRequest);
            }
        }

        return result;
    }

    @NonNull
    private ResultCode setFlag(
            @NonNull ParcelUuid id,
            @NonNull String flag,
            boolean addNotRemove,
            boolean withRequest) {
        ResultCode result;

        synchronized (mUuidToEntityMap) {
            if (!mUuidToEntityMap.containsKey(id)) {
                result = ResultCode.RC_UUID_DOES_NOT_EXIST;
            } else {
                Node node = mUuidToEntityMap.get(id);

                result = setNodeFlag(node, flag, addNotRemove, withRequest);
            }
        }

        return result;
    }

    /**
     * Asks entity controller about availability change, update entity, update top level entities
     * and notifies listeners about changes.
     */
    private ResultCode setNodeAvailable(
            @NonNull Node node, boolean available, @NonNull RequestType type, boolean withRequest) {
        Entity entity = node.getEntity();
        mLogger.d("-> setNodeAvailable (" + entity + ", " + available + ")");
        boolean old = entity.isAvailable();
        ResultCode result;
        if (old == available) {
            result = ResultCode.RC_OK;
        } else if (available && !node.isLowerNodeAvailable()) {
            result = ResultCode.RC_LOWER_NODE_ARE_UNAVAILABLE;
        } else {
            ResultCode ctrlStatus;

            if (withRequest) {
                EntityControllerManager.setBinder(node.getController());
                ctrlStatus =
                        EntityControllerManager.getInstance()
                                .setAvailable(entity.getId(), available, type);
            } else {
                ctrlStatus = ResultCode.RC_OK;
            }

            if (ResultCode.RC_OK == ctrlStatus) {
                entity.setAvailable(available);
                mListenersList.generateEvent(
                        entity,
                        l ->
                                l.onAvailableChange(
                                        entity.getId(), new ChangeAvailableEvent(available)));

                for (Node top : node.getTopNodes()) {
                    setNodeAvailable(top, available, RequestType.LOWER_REQUEST, withRequest);
                }
                result = ResultCode.RC_OK;
            } else {
                processControllerResultCode(ctrlStatus, node);
                result = ResultCode.RC_ENTITY_CONTROLLER_ERROR;
            }
        }
        mLogger.d("<- setNodeAvailable (" + entity + ", " + available + ") result: " + result);
        return result;
    }

    /**
     * Asks entity controller about extra data change, provide changes, and notifies listeners about
     * changes.
     */
    private ResultCode setNodeExtraData(Node node, String key, String value, boolean withRequest) {
        ResultCode result;
        Entity entity = node.getEntity();
        String oldValue = entity.getExtraData(key);
        if (TextUtils.equals(oldValue, value)) {
            result = ResultCode.RC_OK;
        } else {
            ResultCode ctrlStatus;

            if (withRequest) {
                EntityControllerManager.setBinder(node.getController());
                ctrlStatus =
                        EntityControllerManager.getInstance()
                                .setExtraData(entity.getId(), key, value);
            } else {
                ctrlStatus = ResultCode.RC_OK;
            }

            if (ResultCode.RC_OK == ctrlStatus) {
                entity.setExtraData(key, value);
                mListenersList.generateEvent(
                        entity,
                        l ->
                                l.onExtraDataChange(
                                        entity.getId(),
                                        new ChangeExtraDataEvent(key, value, oldValue)));
                result = ResultCode.RC_OK;
            } else {
                processControllerResultCode(ctrlStatus, node);
                result = ResultCode.RC_ENTITY_CONTROLLER_ERROR;
            }
        }
        return result;
    }

    /**
     * Asks entity controller about flag change, provide changes, and notifies listeners about
     * changes.
     */
    private ResultCode setNodeFlag(
            @NonNull Node node, @NonNull String flag, boolean addNotRemove, boolean withRequest) {
        ResultCode result;
        Entity entity = node.getEntity();
        boolean oldState = entity.hasFlag(flag);
        boolean modemCtrlFlag = MODEM_CTRL_FLAGS.contains(flag);
        if (!modemCtrlFlag && oldState == addNotRemove) {
            result = ResultCode.RC_OK;
        } else {
            ResultCode ctrlStatus;

            if (withRequest) {
                EntityControllerManager.setBinder(node.getController());
                ctrlStatus =
                        EntityControllerManager.getInstance()
                                .setFlag(entity.getId(), flag, addNotRemove);
            } else {
                ctrlStatus = ResultCode.RC_OK;
            }

            if (ResultCode.RC_OK == ctrlStatus) {
                entity.setFlag(flag, addNotRemove);
                mListenersList.generateEvent(
                        entity,
                        l ->
                                l.onFlagChange(
                                        entity.getId(), new ChangeFlagEvent(flag, addNotRemove)));
                result = ResultCode.RC_OK;
            } else {
                processControllerResultCode(ctrlStatus, node);
                result = ResultCode.RC_ENTITY_CONTROLLER_ERROR;
            }
        }
        return result;
    }

    /** Remove entity, and also remove all top level nodes. */
    private ResultCode removeNode(@NonNull Node node, @NonNull RequestType requestType) {
        ResultCode result;
        EntityControllerManager.setBinder(node.getController());
        ResultCode rc =
                EntityControllerManager.getInstance().remove(node.getEntity().getId(), requestType);
        if (rc == ResultCode.RC_BINDER_IS_DEAD || rc == ResultCode.RC_BINDER_IS_NULL) {
            result = ResultCode.RC_ENTITY_CONTROLLER_ERROR;
        } else {
            result = rc;
        }
        if (result != ResultCode.RC_REJECTED_BY_CONTROLLER) {
            for (Node lower : node.getLowerNodes()) {
                if (node.getEntity().getType() == Entity.EntityType.PATH) {
                    Entity entity = lower.getEntity();
                    if (TextUtils.isEmpty(entity.getExtraData(LOWERS))
                            && lower.getLowerNodes().isEmpty()) {
                        mListenersList.generateEvent(entity, l -> l.onRemove(entity.getId()));
                        mUuidToEntityMap.remove(entity.getId());
                        mLogger.d("removeNode() entity " + entity);
                    }
                }
                lower.removeTopNode(node);
            }

            for (Node top : node.getTopNodes()) {
                removeNode(top, RequestType.LOWER_REQUEST);
            }

            Entity entity = node.getEntity();
            mListenersList.generateEvent(entity, l -> l.onRemove(entity.getId()));
            mUuidToEntityMap.remove(entity.getId());
            mLogger.d("removeNode() entity " + entity);
        }
        return result;
    }

    /** Process error result code from controller. */
    private void processControllerResultCode(@NonNull ResultCode rc, Node node) {
        if (rc == ResultCode.RC_BINDER_IS_DEAD) {
            removeNode(node, RequestType.LOWER_REQUEST);
        }
    }

    /** Extract all entities from nodes. */
    private List<Entity> getAllEntities() {
        ArrayList<Entity> result = new ArrayList<>(mUuidToEntityMap.size());
        synchronized (mUuidToEntityMap) {
            try {
                mUuidToEntityMap.values().stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList())
                        .forEach(node -> result.add(node.getEntity()));
            } catch (Exception e) {
                mLogger.d("getAllEntities() exception " + e.toString());
            }
        }
        return result;
    }

    /** Callback for controllers. It cleans up all controllers. but really should be only once. */
    private class DeadObjectListener implements IBinder.DeathRecipient {

        @Override
        public void binderDied() {
            cleanDeadControllers();
        }

        /** Callback action which is called in case of death of some controller. */
        private void cleanDeadControllers() {
            ArrayList<Node> nodesToRemove = new ArrayList<>();
            for (Node node : mUuidToEntityMap.values()) {
                if (!node.getController().asBinder().isBinderAlive()) {
                    nodesToRemove.add(node);
                }
            }
            for (Node node : nodesToRemove) {
                removeNode(node, RequestType.LOWER_REQUEST);
            }
        }
    }

    /**
     * Container for Entity, {@link IEntityController} and relation between current and other
     * entities.
     */
    private static final class Node {
        /** All lower nodes. */
        private ArraySet<Node> mLower = new ArraySet<>(1);
        /** All top nodes for current node. */
        private ArraySet<Node> mUpper = new ArraySet<>(1);

        /** Wrapped entity. */
        private final Entity mEntity;

        /** Entity's controller. */
        private final IEntityController mController;

        /**
         * Initialize node with entity and controller. Both parameters should not be <code>null
         * </code>.
         */
        private Node(@NonNull Entity entity, @NonNull IEntityController controller) {
            mEntity = entity;
            mController = controller;
        }

        /** Add top node relation for stored entity. */
        private void addTopNode(@NonNull Node node) {
            this.mUpper.add(node);
            node.mLower.add(this);
        }

        /** Remove top node relation for stored entity. */
        private void removeTopNode(@NonNull Node node) {
            node.mLower.remove(this);
            this.mUpper.remove(node);
        }

        /** Get wrapped entity */
        @NonNull
        public Entity getEntity() {
            return mEntity;
        }

        /** Get wrapped entity's controller */
        @NonNull
        private IEntityController getController() {
            return mController;
        }

        /** Get all top nodes related to current one. */
        private ArraySet<Node> getTopNodes() {
            return new ArraySet<>(mUpper);
        }

        /** Unwrap and return lower Entities. */
        @NonNull
        private ArraySet<Entity> getLowerEntities() {
            return getEntities(mLower);
        }

        /** Get all lower nodes. */
        @NonNull
        private ArraySet<Node> getLowerNodes() {
            return new ArraySet<>(mLower);
        }

        /** Get all upper nodes. */
        private ArraySet<Entity> getUpperEntities() {
            return getEntities(mUpper);
        }

        /** Check is all lower nodes are available. */
        private boolean isLowerNodeAvailable() {
            boolean result = true;
            for (Node n : mLower) {
                if (!n.getEntity().isAvailable()) {
                    result = false;
                    break;
                }
            }
            return result;
        }

        /** Unwrap node list to entities list. */
        @NonNull
        private ArraySet<Entity> getEntities(Collection<Node> nodes) {
            ArraySet<Entity> result = new ArraySet<>(nodes.size());
            for (Node n : nodes) {
                result.add(n.getEntity());
            }
            return result;
        }
    }
}
