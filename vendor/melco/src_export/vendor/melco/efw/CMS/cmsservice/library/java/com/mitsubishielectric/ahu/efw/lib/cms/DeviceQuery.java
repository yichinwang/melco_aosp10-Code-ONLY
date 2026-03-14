/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.cms;

import android.support.annotation.NonNull;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * DeviceQuery is meaning filter rules. If application wants to specify devices, application can add
 * filter to DeviceQuery by using method chain.
 */
public class DeviceQuery extends ParcelableQuery<DeviceQuery, DeviceInformation> {

    public static final Creator<DeviceQuery> CREATOR =
            generateCreator(DeviceQuery.class, DeviceQuery[].class);

    public static final int BQ_1 = 1;
    public static final int BQ_2 = 2;
    public static final int BQ_3 = 3;
    public static final int BQ_4 = 4;
    public static final int BQ_5 = 5;
    public static final int BQ_6 = 6;
    public static final int BQ_7 = 7;
    public static final int BQ_8 = 8;
    public static final int BQ_9 = 9;
    public static final int BQ_10 = 10;
    public static final int BQ_11 = 11;
    public static final int BQ_12 = 12;
    public static final int BQ_13 = 13;
    public static final int BQ_14 = 14;
    public static final int BQ_15 = 15;
    public static final int BQ_16 = 16;
    public static final int BQ_17 = 17;
    public static final int BQ_18 = 18;

    public DeviceQuery() {}

    /**
     * To select only devices that have BT Mac.
     *
     * @return this query.
     */
    @BindQuery(id = BQ_1)
    @NonNull
    public DeviceQuery hasBTMac() {
        return apply(
                BQ_1,
                (all, current) ->
                        current.filter(
                                d -> {
                                    String mac = d.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
                                    return mac != null && !mac.isEmpty();
                                }));
    }

    /**
     * To select only device that equal deviceId.
     *
     * @param deviceId target device's id.
     * @return this query.
     */
    @BindQuery(id = BQ_2)
    @NonNull
    public DeviceQuery fromId(int deviceId) {
        return applyInt(BQ_2, deviceId, (all, current, v) -> current.filter(d -> d.getId() == v));
    }

    /**
     * To select only devices that match to deviceIds.
     *
     * @param deviceIds target devices's ids
     * @return this query
     */
    @BindQuery(id = BQ_3)
    @NonNull
    public DeviceQuery fromIds(@NonNull int[] deviceIds) {
        return applyIntArray(
                BQ_3,
                deviceIds,
                (all, current, v) ->
                        current.filter(
                                d -> {
                                    boolean result = false;
                                    int id = d.getId();
                                    for (int i : v) {
                                        if (i == id) {
                                            result = true;
                                            break;
                                        }
                                    }
                                    return result;
                                }));
    }

    @NonNull
    public DeviceQuery and(@NonNull Consumer<DeviceQuery> q) {
        DeviceQuery qq = new DeviceQuery();
        q.accept(qq);
        return and(qq);
    }

    /**
     * To select only devices that match this and target query
     *
     * @param query target query
     * @return query
     */
    @BindQuery(id = BQ_4)
    @NonNull
    public DeviceQuery and(@NonNull DeviceQuery query) throws IllegalArgumentException {
        return applyQuery(
                BQ_4,
                query,
                (all, current, q) -> {
                    List<DeviceInformation> dlist;
                    try {
                        dlist = q.eval(all);
                    } catch (Exception e) {
                        throw e;
                    }
                    return current.filter(
                            s -> {
                                int id = s.getId();
                                return dlist.stream().anyMatch(d -> d.getId() == id);
                            });
                });
    }

    @NonNull
    public DeviceQuery or(@NonNull Consumer<DeviceQuery> q) {
        DeviceQuery qq = new DeviceQuery();
        q.accept(qq);
        return or(qq);
    }

    /**
     * To select devices that match this or target query
     *
     * @param query target query
     * @return query
     */
    @BindQuery(id = BQ_5)
    @NonNull
    public DeviceQuery or(@NonNull DeviceQuery query) throws IllegalArgumentException {
        return applyQuery(
                BQ_5,
                query,
                (all, current, q) -> {
                    List<DeviceInformation> dlist;
                    try {
                        dlist = q.eval(all);
                    } catch (Exception e) {
                        throw e;
                    }

                    List<DeviceInformation> slist = current.collect(Collectors.toList());
                    return Stream.concat(
                            slist.stream(),
                            dlist.stream()
                                    .filter(
                                            d -> {
                                                int id = d.getId();
                                                return !slist.stream()
                                                        .anyMatch(s -> s.getId() == id);
                                            }));
                });
    }

    @NonNull
    public DeviceQuery xor(@NonNull Consumer<DeviceQuery> q) {
        DeviceQuery qq = new DeviceQuery();
        q.accept(qq);
        return xor(qq);
    }

    /**
     * To select devices that match this query and dont match target query, or vice versa
     *
     * @param query target query
     * @return query
     */
    @BindQuery(id = BQ_6)
    @NonNull
    public DeviceQuery xor(@NonNull DeviceQuery query) throws IllegalArgumentException {
        return applyQuery(
                BQ_6,
                query,
                (all, current, q) -> {
                    List<DeviceInformation> slist;
                    List<DeviceInformation> dlist;
                    try {
                        dlist = q.eval(all);
                        slist = current.collect(Collectors.toList());
                    } catch (Exception e) {
                        throw e;
                    }
                    slist.sort((a, b) -> a.getId() - b.getId());
                    dlist.sort((a, b) -> a.getId() - b.getId());
                    ArrayList<DeviceInformation> ret = new ArrayList<>();
                    while (!slist.isEmpty() && !dlist.isEmpty()) {
                        int sid = slist.get(0).getId();
                        int did = dlist.get(0).getId();
                        if (sid == did) {
                            slist.remove(0);
                            dlist.remove(0);
                        } else if (sid < did) {
                            ret.add(slist.get(0));
                            slist.remove(0);
                        } else {
                            ret.add(dlist.get(0));
                            dlist.remove(0);
                        }
                    }
                    if (slist.isEmpty()) {
                        if (!dlist.isEmpty()) {
                            ret.addAll(dlist);
                        }
                    } else {
                        if (dlist.isEmpty()) {
                            ret.addAll(slist);
                        }
                    }
                    return ret.stream();
                });
    }

    @NonNull
    public DeviceQuery exclude(@NonNull Consumer<DeviceQuery> q) {
        DeviceQuery qq = new DeviceQuery();
        q.accept(qq);
        return exclude(qq);
    }

    /**
     * To select devices that match this query, excluding devices that match target query
     *
     * @param query target query
     * @return query
     */
    @BindQuery(id = BQ_7)
    @NonNull
    public DeviceQuery exclude(@NonNull DeviceQuery query) throws IllegalArgumentException {
        return applyQuery(
                BQ_7,
                query,
                (all, current, q) -> {
                    List<DeviceInformation> dlist;
                    try {
                        dlist = q.eval(all);
                    } catch (Exception e) {
                        throw e;
                    }
                    return current.filter(
                            s -> {
                                int sid = s.getId();
                                return !dlist.stream().anyMatch(d -> d.getId() == sid);
                            });
                });
    }

    /**
     * To select only devices that have particular capability
     *
     * @param value target capability
     * @return this query
     */
    @BindQuery(id = BQ_8)
    @NonNull
    public DeviceQuery hasCapability(@NonNull String value) {
        return applyString(
                BQ_8,
                value,
                (all, current, v) -> {
                    return current.filter(s -> s.getCapabilities().contains(v));
                });
    }

    /**
     * To select only devices that do not have particular capability
     *
     * @param value target capability
     * @return this query
     */
    @BindQuery(id = BQ_9)
    @NonNull
    public DeviceQuery nothaveCapability(@NonNull String value) {
        return applyString(
                BQ_9,
                value,
                (all, current, v) -> {
                    return current.filter(s -> !s.getCapabilities().contains(v));
                });
    }

    /**
     * To select only devices that have particular capability in Active state
     *
     * @param value target capability
     * @return this query
     */
    @BindQuery(id = BQ_10)
    @NonNull
    public DeviceQuery actCapability(@NonNull String value) {
        return applyString(
                BQ_10,
                value,
                (all, current, v) -> {
                    return current.filter(
                            s ->
                                    s.getCapabilityState(v)
                                            == DeviceInformation.DeviceCapabilityState.ACTIVE);
                });
    }

    /**
     * To select only devices that have particular capability in any state except Active
     *
     * @param value target capability
     * @return this query
     */
    @BindQuery(id = BQ_11)
    @NonNull
    public DeviceQuery notActCapability(@NonNull String value) {
        return applyString(
                BQ_11,
                value,
                (all, current, v) -> {
                    return current.filter(
                            s ->
                                    s.getCapabilityState(v)
                                            != DeviceInformation.DeviceCapabilityState.ACTIVE);
                });
    }

    /**
     * To select only devices that have particular capability in Disactive state
     *
     * @param value target capability
     * @return this query
     */
    @BindQuery(id = BQ_12)
    @NonNull
    public DeviceQuery disactCapability(@NonNull String value) {
        return applyString(
                BQ_12,
                value,
                (all, current, v) -> {
                    return current.filter(
                            s ->
                                    s.getCapabilityState(v)
                                            == DeviceInformation.DeviceCapabilityState.DISACTIVE);
                });
    }

    /**
     * To select only devices that have particular capability in any state except Disactive
     *
     * @param value target capability
     * @return this query
     */
    @BindQuery(id = BQ_13)
    @NonNull
    public DeviceQuery notDisactCapability(@NonNull String value) {
        return applyString(
                BQ_13,
                value,
                (all, current, v) -> {
                    return current.filter(
                            s ->
                                    s.getCapabilityState(v)
                                            != DeviceInformation.DeviceCapabilityState.DISACTIVE);
                });
    }

    /**
     * To select only devices that have connection mode
     *
     * @param value target connection mode
     * @return this query
     */
    @BindQuery(id = BQ_14)
    @NonNull
    public DeviceQuery isConnected(@NonNull String value) {
        return applyString(
                BQ_14,
                value,
                (all, current, v) -> {
                    return current.filter(s -> s.getConnected().contains(v));
                });
    }

    /**
     * To select only devices that do not have connection mode
     *
     * @param value target connection mode
     * @return this query
     */
    @BindQuery(id = BQ_15)
    @NonNull
    public DeviceQuery isNotConnected(@NonNull String value) {
        return applyString(
                BQ_15,
                value,
                (all, current, v) -> {
                    return current.filter(s -> !s.getConnected().contains(v));
                });
    }

    /**
     * To select only devices that have particular BT mac address
     *
     * @param value target mac
     * @return this query
     */
    @BindQuery(id = BQ_16)
    @NonNull
    public DeviceQuery eqBTMac(@NonNull String value) {
        return applyString(
                BQ_16,
                value,
                (all, current, v) ->
                        current.filter(
                                s -> {
                                    String val = s.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
                                    boolean result;
                                    if (v != null) {
                                        result = (val != null && val.equals(v));
                                    } else {
                                        result = val == null;
                                    }
                                    return result;
                                }));
    }

    /**
     * To select only devices that have particular extra data value for the key
     *
     * @param key extra data key
     * @param value extra data value
     * @return this query
     */
    @BindQuery(id = BQ_17)
    @NonNull
    public DeviceQuery matchExtra(@NonNull String key, @NonNull String value) {
        return applyTwoString(
                BQ_17,
                key,
                value,
                (all, current, v1, v2) ->
                        current.filter(
                                d -> {
                                    String val = d.getExtraData(v1);
                                    boolean result;
                                    if (v2 != null) {
                                        result = (val != null && val.equals(v2));
                                    } else {
                                        result = val == null;
                                    }
                                    return result;
                                }));
    }

    /**
     * To select only devices that either dont have particular extra data key or the value for the
     * key is not equal to supplied
     *
     * @param key extra data key
     * @param value extra data value
     * @return this query
     */
    @BindQuery(id = BQ_18)
    @NonNull
    public DeviceQuery notMatchExtra(@NonNull String key, @NonNull String value) {
        return applyTwoString(
                BQ_18,
                key,
                value,
                (all, current, v1, v2) ->
                        current.filter(
                                d -> {
                                    String val = d.getExtraData(v1);
                                    boolean result;
                                    if (v2 != null) {
                                        result = (val == null || !val.equals(v2));
                                    } else {
                                        result = val != null;
                                    }
                                    return result;
                                }));
    }
}
