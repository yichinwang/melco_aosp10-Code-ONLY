package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.timezone;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.esri.core.geometry.Envelope2D;
import com.esri.core.geometry.Geometry;
import com.esri.core.geometry.GeometryEngine;
import com.esri.core.geometry.Point;
import com.esri.core.geometry.Polygon;
import com.esri.core.geometry.QuadTree;
import com.esri.core.geometry.SpatialReference;

import net.iakovlev.timeshape.proto.Geojson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.PrimitiveIterator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

final class Index implements Serializable {

    private static final Logger LOG = LoggerFactory.getLogger(Index.class);

    private static final class Entry implements Serializable {
        final ZoneId mZoneId;
        final Geometry mGeometry;

        Entry(ZoneId zoneId, Geometry geometry) {
            this.mZoneId = zoneId;
            this.mGeometry = geometry;
        }
    }

    private final ArrayList<Entry> mZoneIds;
    private final SpatialReference mSpatialReference;
    private final QuadTree mQuadTree;


    private Index(QuadTree quadTree, ArrayList<Entry> zoneIds) {
        LOG.info("Initialized index with {} time zones", zoneIds.size());
        int wgsWkid = 4326;
        this.mQuadTree = quadTree;
        this.mZoneIds = (ArrayList<Entry>) zoneIds.clone();
        this.mSpatialReference = SpatialReference.create(wgsWkid);
    }

    List<ZoneId> getKnownZoneIds() {
        return mZoneIds.stream().map(e -> e.mZoneId).collect(Collectors.toList());
    }

    Optional<ZoneId> query(double latitude, double longitude) {
        Optional<ZoneId> value = Optional.empty();
        Point point = new Point(longitude, latitude);
        QuadTree.QuadTreeIterator iterator = mQuadTree.getIterator(point, 0);
        for (int i = iterator.next(); i >= 0; i = iterator.next()) {
            int element = mQuadTree.getElement(i);
            Entry entry = mZoneIds.get(element);
            if (GeometryEngine.contains(entry.mGeometry, point, mSpatialReference)) {
                value = Optional.of(entry.mZoneId);
            }
        }
        return value;
    }

    private static void buildPoly(Geojson.Polygon from, Polygon poly) {
        from.getCoordinatesList().stream()
                .map(Geojson.LineString::getCoordinatesList)
                .forEachOrdered(lp -> {
                    poly.startPath(lp.get(0).getLon(), lp.get(0).getLat());
                    lp.subList(1, lp.size()).forEach(p -> poly.lineTo(p.getLon(), p.getLat()));
                });
    }

    static Index build(Stream<Geojson.Feature> features, int size, Envelope2D boundaries) {
        QuadTree quadTree = new QuadTree(boundaries, 8);
        Envelope2D env = new Envelope2D();
        ArrayList<Entry> zoneIds = new ArrayList<>(size);
        PrimitiveIterator.OfInt indices = IntStream.iterate(0, i -> i + 1).iterator();
        List<String> unknownZones = new ArrayList<>();
        features.forEach(f -> {
            String zoneIdName = f.getProperties(0).getValueString();
            ZoneId zoneId = null;
            try {
                zoneId = ZoneId.of(zoneIdName);
            } catch (RuntimeException ex) {
                TraceLog.exceptionLog("build() Exception occured", ex);
                unknownZones.add(zoneIdName);
            }
            if (zoneId != null) {
                Polygon polygon = new Polygon();
                if (f.getGeometry().hasPolygon()) {
                    Geojson.Polygon polygonProto = f.getGeometry().getPolygon();
                    buildPoly(polygonProto, polygon);
                } else if (f.getGeometry().hasMultiPolygon()) {
                    Geojson.MultiPolygon multiPolygonProto = f.getGeometry().getMultiPolygon();
                    multiPolygonProto.getCoordinatesList().forEach(lp -> buildPoly(lp, polygon));
                } else {
                    LOG.debug("zoneId", zoneId);
                }
                polygon.queryEnvelope2D(env);
                if (boundaries.contains(env)) {
                    LOG.debug("Adding zone {} to index", zoneIdName);
                    int index = indices.next();
                    quadTree.insert(index, env);
                    zoneIds.add(index, new Entry(zoneId, polygon));
                } else {
                    LOG.debug("Not adding zone {} to index because it's out of provided "
                            + "boundaries", zoneIdName);
                }
            } else {
                LOG.debug("Zone Id is null", zoneId);
            }
        });
        if (unknownZones.size() != 0) {
            String allUnknownZones = String.join(", ", unknownZones);
            LOG.warn(
                    "Some of the zone ids were not recognized by the Java runtime and will be ignored. "
                            + "The most probable reason for this is outdated Java runtime version. "
                            + "The following zones were not recognized: " + allUnknownZones);
        }
        return new Index(quadTree, zoneIds);
    }

}
