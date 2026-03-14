/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.DEFAULT_POLICY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.DNS_SERVERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IP_PREFIX;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.MAC_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.MTU;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_NAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_SCORE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TRANSPORT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TYPE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.WHEN_ADD;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.getDecimalCapabilitiesString;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.getDecimalTransportString;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_DEFAULT_POLICY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_IS_AVAILABLE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_NAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_REF;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_SCORE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_TYPE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_WHEN_ADD;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.SPACE_DELIMITER;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_ARP_ENTRY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_ARP_IP_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_ARP_MAC_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_DEVICE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_DNS_SERVERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_GATEWAY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_IP_CONFIG;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_IP_FACTION;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_IP_FCHAIN;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_IP_FILTER;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_IP_FTABLE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_IP_FTARGET;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_IP_FTEMPLATE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_IP_PREFIX;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_IP_ROUTE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_LINK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_MAC_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_MTU;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_NETWORK_AGENT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_NET_CONFIG;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_PATHNODE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_RESTRICTION;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_SCOPE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_SPECIFIC;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_SRC;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_TABLE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.WHEN_ADD_STARTUP;

import android.net.NetworkCapabilities;
import android.net.NetworkPolicyRule;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.util.PoliciesParser;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class ConfigurationParser {

    private final ConditionResolver mConditionResolver;
    private final List<Entity> mEntities = new ArrayList<>();

    ConfigurationParser(IReader pluginConf, ConditionResolver conditionResolver) {
        mConditionResolver = conditionResolver;
        initLinks(pluginConf.getChildElements(TAG_LINK));
        initPathNodes(pluginConf.getChildElements(TAG_PATHNODE));
        initPaths(pluginConf.getChildElements(TAG_PATH));
    }

    List<Entity> getEntities(@Nullable EntityQuery query) {
        List<Entity> filteredEntities = new ArrayList<>(mEntities);
        if (query != null) {
            filteredEntities = query.eval(mEntities);
        }
        return filteredEntities;
    }

    private void initLinks(List<IReader> links) {
        for (IReader link : links) {
            if (isMatchConditions(link)) {
                Entity linkEntity = new Entity(Entity.EntityType.LINK);
                storeDeviceInfoToLink(link.getChildElement(TAG_DEVICE), linkEntity);
                storeNetworkConfigToLink(link.getChildElement(TAG_NET_CONFIG), linkEntity);
                storeCommonEntityData(link, linkEntity);
                storeSpecificDataToLink(link.getChildElement(TAG_SPECIFIC), linkEntity);
                IReader lowerLink = link.getChildElement(TAG_LINK);
                if (!lowerLink.isEmpty()) {
                    String lowerEntityName = lowerLink.getAttributeValue(ATTR_REF);
                    linkEntity.setExtraData(LOWERS, lowerEntityName);
                }
                mEntities.add(linkEntity);
            }
        }
    }

    private void storeDeviceInfoToLink(IReader device, Entity link) {
        EnumMap<DeviceProperty, String> configuredDeviceProperties =
                new EnumMap<>(DeviceProperty.class);
        if (!device.isEmpty()) {
            for (DeviceProperty property : DeviceProperty.values()) {
                String propValue = device.getTagValue(property.getPropName());
                if (!propValue.isEmpty()) {
                    configuredDeviceProperties.put(property, propValue);
                }
            }
        }
        if (!configuredDeviceProperties.isEmpty()) {
            configuredDeviceProperties.forEach(
                    (key, value) -> link.setExtraData(key.getPropName(), value));
        }
    }

    private void storeNetworkConfigToLink(IReader netConfig, Entity linkEntity) {
        if (!netConfig.isEmpty()) {
            IReader ipConfig = netConfig.getChildElement(TAG_IP_CONFIG);
            List<String> ipPrefixes = ipConfig.getTagValues(TAG_IP_PREFIX);
            linkEntity.setExtraData(IP_PREFIX, String.join(SPACE_DELIMITER, ipPrefixes));
            String macAddress = netConfig.getTagValue(TAG_MAC_ADDRESS);
            linkEntity.setExtraData(MAC_ADDRESS, macAddress);
            String mtu = netConfig.getTagValue(TAG_MTU);
            linkEntity.setExtraData(MTU, mtu);
            storeRoutesToLink(netConfig.getChildElements(TAG_IP_ROUTE), linkEntity);
            storeFiltersToLink(netConfig.getChildElements(TAG_IP_FILTER), linkEntity);
            storeArpInfoToLink(netConfig.getChildElements(TAG_ARP_ENTRY), linkEntity);
        }
    }

    private void storeRoutesToLink(List<IReader> routes, Entity linkEntity) {
        for (IReader route : routes) {
            String ipPrefix = route.getTagValue(TAG_IP_PREFIX);
            String table = route.getTagValue(TAG_TABLE);
            String scope = route.getTagValue(TAG_SCOPE);
            String src = route.getTagValue(TAG_SRC);
            String gateway = route.getTagValue(TAG_GATEWAY);
            String ifname = linkEntity.getExtraData(IFNAME);
            LinuxRoute linuxRoute =
                    new LinuxRoute(ipPrefix, gateway, ifname, "", scope, table, src);
            linkEntity.setExtraData(LinuxRoute.class, linuxRoute);
        }
    }

    private void storeFiltersToLink(List<IReader> netFilterRules, Entity linkEntity) {
        for (IReader filterEntry : netFilterRules) {
            NetFilterCommand ipFilter = new NetFilterCommand();
            try {
                String tableName = filterEntry.getTagValue(TAG_IP_FTABLE);
                // empty table field is allowed in ipFilter
                if (!TextUtils.isEmpty(tableName)) {
                    ipFilter.setTable(NetFilterCommand.Table.valueOf(tableName));
                }
                NetFilterCommand.Target valueTarget =
                        NetFilterCommand.Target.valueOf(filterEntry.getTagValue(TAG_IP_FTARGET));
                ipFilter.setTarget(valueTarget);
                NetFilterCommand.Chain valueChain =
                        NetFilterCommand.Chain.valueOf(filterEntry.getTagValue(TAG_IP_FCHAIN));
                ipFilter.setChain(valueChain);
                NetFilterCommand.Action valueAction =
                        NetFilterCommand.Action.valueOf(filterEntry.getTagValue(TAG_IP_FACTION));
                ipFilter.setAction(valueAction);
                String valueTemplate = filterEntry.getTagValue(TAG_IP_FTEMPLATE);
                if (!TextUtils.isEmpty(valueTemplate)) {
                    ipFilter.setTemplate(valueTemplate);
                } else {
                    throw new IllegalArgumentException();
                }
            } catch (IllegalArgumentException e) {
                // some of the fields are not consistent, skipping
                continue;
            }
            linkEntity.setExtraData(NetFilterCommand.class, ipFilter);
        }
    }

    private void storeArpInfoToLink(List<IReader> arpNodes, Entity linkEntity) {
        for (IReader arpNode : arpNodes) {
            ArpEntry arpEntry =
                    new ArpEntry(
                            arpNode.getTagValue(TAG_ARP_IP_ADDRESS),
                            arpNode.getTagValue(TAG_ARP_MAC_ADDRESS),
                            linkEntity.getExtraData(IFNAME));
            linkEntity.setExtraData(ArpEntry.class, arpEntry);
        }
    }

    private void initPathNodes(List<IReader> pathNodes) {
        for (IReader pathNode : pathNodes) {
            if (isMatchConditions(pathNode)) {
                Entity pathNodeEntity = new Entity(Entity.EntityType.PATHNODE);
                storeCommonEntityData(pathNode, pathNodeEntity);
                IReader lowerLink = pathNode.getChildElement(TAG_LINK);
                if (!lowerLink.isEmpty()) {
                    String lowerEntityName = lowerLink.getAttributeValue(ATTR_REF);
                    pathNodeEntity.setExtraData(LOWERS, lowerEntityName);
                }
                mEntities.add(pathNodeEntity);
            }
        }
    }

    private void initPaths(List<IReader> paths) {
        for (IReader path : paths) {
            if (isMatchConditions(path)) {
                Entity pathEntity = new Entity(Entity.EntityType.PATH);
                storeCommonEntityData(path, pathEntity);
                storeNetworkAgentDataToPath(path.getChildElement(TAG_NETWORK_AGENT), pathEntity);
                String dnsServers =
                        path.getChildElement(TAG_NET_CONFIG).getTagValue(TAG_DNS_SERVERS);
                pathEntity.setExtraData(DNS_SERVERS, dnsServers);
                List<IReader> lowerNodes = path.getChildElements(TAG_PATHNODE);
                List<String> lowersNames =
                        lowerNodes.stream()
                                .map(lower -> lower.getAttributeValue(ATTR_REF))
                                .collect(Collectors.toList());
                pathEntity.setExtraData(LOWERS, String.join(SPACE_DELIMITER, lowersNames));
                mEntities.add(pathEntity);
            }
        }
    }

    private void storeNetworkAgentDataToPath(IReader networkAgent, Entity pathEntity) {
        if (!networkAgent.isEmpty()) {
            String networkName = networkAgent.getAttributeValue(ATTR_NAME);
            String networkType = networkAgent.getAttributeValue(ATTR_TYPE);
            String networkScore = networkAgent.getAttributeValue(ATTR_SCORE);
            pathEntity.setExtraData(NETWORK_NAME, networkName);
            pathEntity.setExtraData(
                    NETWORK_TYPE, Integer.toString(Constants.NetworkType.fromString(networkType)));
            pathEntity.setExtraData(NETWORK_CAPABILITY, getDecimalCapabilitiesString(networkAgent));
            String transportString = getDecimalTransportString(networkAgent);
            if (("0".equals(transportString))) {
                transportString = Long.toString(1L << NetworkCapabilities.TRANSPORT_ETHERNET);
            }
            pathEntity.setExtraData(NETWORK_TRANSPORT, transportString);
            pathEntity.setExtraData(NETWORK_SCORE, networkScore);
            PoliciesParser.getPoliciesList(networkAgent)
                    .forEach(rule -> pathEntity.setExtraData(NetworkPolicyRule.class, rule));
            String defaultPolicy =
                    networkAgent
                            .getChildElement(TAG_RESTRICTION)
                            .getAttributeValue(ATTR_DEFAULT_POLICY);
            pathEntity.setExtraData(DEFAULT_POLICY, defaultPolicy);
        }
    }

    private void storeCommonEntityData(IReader topologyItem, Entity entity) {
        String whenAdd = topologyItem.getAttributeValue(ATTR_WHEN_ADD);
        String entityName = topologyItem.getAttributeValue(ATTR_NAME);
        String isAvailableValue = topologyItem.getAttributeValue(ATTR_IS_AVAILABLE);
        boolean available =
                TextUtils.isEmpty(isAvailableValue) || Boolean.parseBoolean(isAvailableValue);
        entity.setExtraData(WHEN_ADD, TextUtils.isEmpty(whenAdd) ? WHEN_ADD_STARTUP : whenAdd);
        entity.setName(entityName);
        entity.setAvailable(available);
    }

    private boolean isMatchConditions(IReader topologyItem) {
        return mConditionResolver.isTopologyItemAllowed(topologyItem);
    }

    private void storeSpecificDataToLink(IReader device, Entity link) {
        Map<String, String> specificDataValues = new ArrayMap<>();
        if (!device.isEmpty()) {
            // getting all param sets under Specific node
            List<IReader> specificNodes = device.getAllChildElements();
            specificNodes.forEach(
                    node -> {
                        // looking for tags and values in current node
                        List<IReader> tagList = node.getAllChildElements();
                        tagList.forEach(
                                tag -> {
                                    String tagName = tag.getName();
                                    if (!tagName.isEmpty()) {
                                        String tagValue = node.getTagValue(tagName);
                                        if (!tagValue.isEmpty()) {
                                            specificDataValues.put(tagName, tagValue);
                                        }
                                    }
                                });
                    });
        }
        if (!specificDataValues.isEmpty()) {
            specificDataValues.forEach(link::setExtraData);
        }
    }
}
