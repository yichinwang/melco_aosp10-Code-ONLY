package com.mitsubishielectric.ahu.efw.cms.demo.testcases.getmediahubdescriptors;

import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.cms.demo.R;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MediaHubDescriptors extends Fragment {

    private static final String VEHICLE_LINE_KEY = "PROXI_VEHICLE_LINE_CONFIGURATION";
    private static final String VEHICLE_MODEL_KEY = "VEHICLE_MODEL";

    public MediaHubDescriptors() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_media_hub_descriptors, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        List<MediaHubDescriptor> descriptors = ConnectionManagementServiceManager
                .getInstance()
                .getMediaHubDescriptors();

        VehicleLine line = getVehicleLine();
        TextView lineView = view.findViewById(R.id.mediahub_descriptors_carline_text);
        lineView.setText(line.toString() + ", carline code: " + line.getCarlineCode());

        String descriptorsText = descriptors.stream()
                .map(MediaHubDescriptors::toString)
                .collect(Collectors.joining(",\n"));
        TextView descriptorsView = view.findViewById(R.id.mediahub_descriptors_mediahubs_text);
        descriptorsView.setText(descriptorsText);
    }

    private static String toString(MediaHubDescriptor d) {
        return "Descriptor["
                + "group: " + d.getUsb()
                + ", location: " + d.getLocation()
                + ", port: " + d.getPort()
                + ", group mode: " + d.getGroupMode()
                + ", matcher: " + d.getPathEntryMatcher()
                + "]";
    }

    @NonNull
    public VehicleLine getVehicleLine() {
        VCByte vehicleLine = new VCByte();
        int result = VehicleConfigManager.getInstance().getByte(VEHICLE_LINE_KEY, vehicleLine);
        VCString vehicleModel = new VCString();
        VehicleConfigManager.getInstance().getString(VEHICLE_MODEL_KEY, vehicleModel);
        String model = vehicleModel.value;

        return result == ERR_FAILED
                ? VehicleLine.DEFAULT
                : VehicleLine.findValuesByCarlineAndModel(vehicleLine.value, model);
    }

    /**
     * Supported carline descriptor values VehicleConfig stored value
     */
    public enum VehicleLine {
        DEFAULT(-1, "", "2261"),
        FIAT_TORO(0x35, "Toro",  "2261"),
        FIAT_STRADA(0x66, "", "2810"),
        FIAT_500BEV(0x69, "", "332"),
        FIAT_TIPO(0x5A, "", "356"),
        FIAT_MOBI(0x5C, "", "3410"),
        JEEP_RENEGADE(0x58, "", "521"),
        JEEP_GRAND_CHEROKEE(0x65, "", "WL"),
        JEEP_COMPASS_M1(0x56, "", "M1"),
        JEEP_COMPASS_MP(0x5D, "", "MP"),
        JEEP_COMPASS_M4(0x62, "", "M4"),
        JEEP_COMPASS_M6(0x63, "", "M6"),
        JEEP_COMPASS_MV(0x6A, "", "MV"),
        FIAT_TORO_MCA(0x35, "Toro MCA", "226");

        private final int mCarline;
        private final String mModel;
        private final String mCarlineCode;

        VehicleLine(int carline, String model, String carlineCode) {
            mCarline = carline;
            mCarlineCode = carlineCode;
            mModel = model;
        }

        public final String getCarlineCode() {
            return mCarlineCode;
        }

        @NonNull
        public static VehicleLine findValuesByCarlineAndModel(byte carline, @NonNull String model) {
            return Arrays.stream(values())
                    .filter(v -> v.mCarline == Byte.toUnsignedInt(carline))
                    .filter(v -> TextUtils.equals(v.mModel, model) || "".equals(v.mModel))
                    .findFirst()
                    .orElse(DEFAULT);
        }
    }
}
