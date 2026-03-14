package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.timezone;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.R;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.esri.core.geometry.Envelope2D;
import net.iakovlev.timeshape.proto.Geojson;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.compressors.zstandard.ZstdCompressorInputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;


/**
 * Class {@link TimeZoneEngine} is used to lookup the instance of
 * {@link java.time.ZoneId} based on latitude and longitude.
 */
public final class TimeZoneEngine implements Serializable {

    private static final long serialVersionUID = 5553073129509935415L;

    private static final double MIN_LAT = -90;
    private static final double MIN_LON = -180;
    private static final double MAX_LAT = 90;
    private static final double MAX_LON = 180;

    private static final Logger LOG = LoggerFactory.getLogger(TimeZoneEngine.class);

    private final Index mIndex;

    private TimeZoneEngine(Index index) {
        this.mIndex = index;
    }

    private static void validateCoordinates(double minLat, double minLon, double maxLat, double maxLon) {
        List<String> errors = new ArrayList<>();
        if (minLat < MIN_LAT || minLat > MAX_LAT) {
            errors.add(String.format(Locale.ROOT,
                    "minimum latitude %f is out of range: must be -90 <= latitude <= 90;", minLat));
        }
        if (maxLat < MIN_LAT || maxLat > MAX_LAT) {
            errors.add(String.format(Locale.ROOT,
                    "maximum latitude %f is out of range: must be -90 <= latitude <= 90;", maxLat));
        }
        if (minLon < MIN_LON || minLon > MAX_LON) {
            errors.add(String.format(Locale.ROOT,
                    "minimum longitude %f is out of range: must be -180 <= longitude <= 180;", minLon));
        }
        if (maxLon < MIN_LON || maxLon > MAX_LON) {
            errors.add(String.format(Locale.ROOT,
                    "maximum longitude %f is out of range: must be -180 <= longitude <= 180;", maxLon));
        }
        if (minLat > maxLat) {
            errors.add(String.format(Locale.ROOT,
                    "maximum latitude %f is less than minimum latitude %f;", maxLat, minLat));
        }
        if (minLon > maxLon) {
            errors.add(String.format(Locale.ROOT,
                    "maximum longitude %f is less than minimum longitude %f;", maxLon, minLon));
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }
    }

    private static Spliterator<TarArchiveEntry> makeSpliterator(TarArchiveInputStream f) {
        return new Spliterators.AbstractSpliterator<TarArchiveEntry>(Long.MAX_VALUE, 0) {
            @Override
            public boolean tryAdvance(Consumer<? super TarArchiveEntry> action) {
                boolean status = false;
                try {
                    TarArchiveEntry entry = f.getNextTarEntry();
                    if (entry != null) {
                        action.accept(entry);
                        status = true;
                    } else {
                        status = false;
                    }
                } catch (IOException e) {
                    TraceLog.exceptionLog(SystemSettingServiceConstant.TAG, e);
                }
                return status;
            }
        };
    }

    /**
     * Queries the {@link TimeZoneEngine} for a {@link java.time.ZoneId}
     * based on geo coordinates.
     *
     * @param latitude  latitude part of query
     * @param longitude longitude part of query
     * @return {@code Optional<ZoneId>#of(ZoneId)} if input corresponds to some zone.
     */
    public Optional<ZoneId> query(double latitude, double longitude) {
        return mIndex.query(latitude, longitude);
    }

    /**
     * Returns all the time zones that can be looked up.
     * @return all the time zones that can be looked up.
     */
    public List<ZoneId> getKnownZoneIds() {
        return mIndex.getKnownZoneIds();
    }

    /**
     * Creates a new instance of {@link TimeZoneEngine} and initializes it.
     * This is a blocking long running operation.
     *
     * @return an initialized instance of {@link TimeZoneEngine}
     */
    public static TimeZoneEngine initialize(Context ctxt) {
        return initialize(ctxt, MIN_LAT, MIN_LON, MAX_LAT, MAX_LON);
    }

    /**
     * Creates a new instance of {@link TimeZoneEngine} and initializes it.
     * This is a blocking long running operation.
     *
     * @return an initialized instance of {@link TimeZoneEngine}
     */
    public static TimeZoneEngine initialize(Context ctxt, double minLat, double minLon, double maxLat, double maxLon) {
        LOG.info("Initializing with bounding box: {}, {}, {}, {}", minLat, minLon, maxLat, maxLon);
        validateCoordinates(minLat, minLon, maxLat, maxLon);

        try (InputStream resourceAsStream = ctxt.getResources().openRawResource(R.raw.data);
             TarArchiveInputStream f = new TarArchiveInputStream(new ZstdCompressorInputStream(resourceAsStream))) {
            Spliterator<TarArchiveEntry> tarArchiveEntrySpliterator = makeSpliterator(f);
            Stream<Geojson.Feature> featureStream = StreamSupport.stream(tarArchiveEntrySpliterator, false).map(n -> {
                try {
                    if (n != null) {
                        LOG.debug("Processing archive entry {}", n.getName());
                        byte[] e = new byte[(int) n.getSize()];
                        int count = 0;
                        while ((count = f.read(e)) > 0) {
                            LOG.debug("Count", count);
                        }
                        return Geojson.Feature.parseFrom(e);
                    } else {
                        throw new RuntimeException("Data entry is not found in file");
                    }
                } catch (NullPointerException | IOException ex) {
                    throw new RuntimeException(ex);
                }
            });
            int numberOfTimezones = 456; // can't get number of entries from tar, need to set manually
            Envelope2D boundaries = new Envelope2D(minLon, minLat, maxLon, maxLat);
            return new TimeZoneEngine(
                    Index.build(
                            featureStream,
                            numberOfTimezones,
                            boundaries));
        } catch (NullPointerException e) {
            LOG.error("Unable to read resource file", e);
            throw new RuntimeException(e);
        } catch (IOException e) {
            LOG.error("Unable to read resource file", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * @brief Method to initialize.
     * @param ctxt : context
     * @param cached : boolean
     * @return : timezoneengine.
     */
    public static TimeZoneEngine initialize(Context ctxt, boolean cached) {


        File f = new File(ctxt.getFilesDir() + "/timezone.obj");
        if (!f.exists()) {
            InputStream is = null;
            try {
                is = ctxt.getAssets().open("timeobj/timezone_sub.obj");
                int size = is.available();
                byte[] buffer = new byte[size];
                int count = 0;
                while ((count = is.read(buffer)) > 0) {
                    LOG.debug("Count", count);
                }
                is.close();
                try (FileOutputStream fos = new FileOutputStream(f)) {
                    fos.write(buffer);
                } catch (RuntimeException ex) {
                    boolean status = f.delete();
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "status" + status);
                }
            } catch (IOException e) {
                boolean status = f.delete();
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "status" + status);
            } finally {
                try {
                    if (is != null) {
                        is.close();
                    }
                } catch (IOException e) {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "IOException: "
                            + e.getMessage());
                }
            }
        }
        TimeZoneEngine timezone = null;
        try (ObjectInputStream oos = new ObjectInputStream(new FileInputStream(f))) {
            timezone = (TimeZoneEngine) oos.readObject();
        } catch (IOException | ClassNotFoundException ex) {
            boolean status = f.delete();
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "status" + status);
        }
        return timezone;
    }

    /**
     * @brief Method to list asset files.
     * @param ctxt : Context
     * @param path : string
     * @return : array
     */
    public static String[] listAssetFiles(Context ctxt, String path) {
        String [] list = null;
        File mFile = null;
        try {
            list = ctxt.getAssets().list(path);
        } catch (IOException e) {
            TraceLog.exceptionLog("TimeZoneEngine listAssetFiles() Exception occured", e);
        }
        return list;
    }
}