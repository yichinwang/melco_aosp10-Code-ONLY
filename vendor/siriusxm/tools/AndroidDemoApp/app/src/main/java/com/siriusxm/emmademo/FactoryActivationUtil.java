package com.siriusxm.emmademo;

import android.util.Log;

import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.Int;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.VectorInt;

public class FactoryActivationUtil {
    private static final String TAG = FactoryActivationUtil.class.getSimpleName();

    public static boolean packageIndexInRange(int packageIndex) {
        return packageIndex >= 0 && packageIndex <= 126;
    }

    public static void queryPackage(ServiceManager serviceManager, MainViewCallback mainCb,
                                    int packageIndex) {
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService();
        Int packageIndexScalar = new Int(packageIndex);
        StatusCode result = satSystemService == null ? new StatusCode(StatusCode.SXM_E_ERROR) : satSystemService.queryPackage(packageIndexScalar);
        if (!result.isSuccessful()) {
            mainCb.displayError(TAG, "Failed to query package");
            return;
        }
    }

    public static void selectPackage(ServiceManager serviceManager, MainViewCallback mainCb,
                                     int packageIndex) {
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService();
        Int packageIndexScalar = new Int(packageIndex);
        StatusCode result = satSystemService == null ? new StatusCode(StatusCode.SXM_E_ERROR) : satSystemService.selectPackage(packageIndexScalar);
        if (!result.isSuccessful()) {
            mainCb.displayError(TAG, "Failed to select package");
            return;
        }
    }

    public static void validatePackage(ServiceManager serviceManager, MainViewCallback mainCb) {
        ISatSystemService satSystemService = ServiceUtil.getSatSystemService();
        StatusCode result = satSystemService == null ? new StatusCode(StatusCode.SXM_E_ERROR) : satSystemService.validatePackage();
        if (!result.isSuccessful()) {
            mainCb.displayError(TAG, "Failed to validate package");
            return;
        }
    }

    public static void displayPellet(ISatSystemService satSystemService, MainViewCallback mainCb) {
        VectorInt pellet = new VectorInt();
        if (!satSystemService.getPellet(pellet).isSuccessful()) {
            mainCb.displayError(TAG, "Failed to retrieve pellet");
            return;
        }

        final String pelletString = formatPellet(pellet);
        mainCb.displaySuccess("Pellet:\n" + pelletString);
    }

    private static String formatPellet(VectorInt pellet) {
        int count = 0;
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < pellet.size(); i++) {
            Int elem = pellet.at(i);
            builder.append(String.format("%02X", elem.get()));
            count++;
            builder.append(count % 10 == 0 ? '\n' : '-');
        }
        return builder.toString();
    }

}

