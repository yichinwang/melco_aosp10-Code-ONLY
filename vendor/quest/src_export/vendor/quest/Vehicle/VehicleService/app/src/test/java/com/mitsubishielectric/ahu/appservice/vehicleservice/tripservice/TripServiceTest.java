package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice;

import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceInterface;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
public class TripServiceTest {

    TripServiceManager mTripServiceManager;

    TripService tripService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        tripService = new TripService();

    }

//    @Test(expected = Exception.class)
//    public void testOnCreate() throws Exception {
//
//        tripService.onCreate();
//    }
//
//    @Test
//    public void testOnStartCommand() throws Exception {
//        int result = tripService.onStartCommand(null, 0, 0);
//
//    }
//
//    @Test
//    public void testOnBind() throws Exception {
//        IBinder result = tripService.onBind(null);
//
//    }
}