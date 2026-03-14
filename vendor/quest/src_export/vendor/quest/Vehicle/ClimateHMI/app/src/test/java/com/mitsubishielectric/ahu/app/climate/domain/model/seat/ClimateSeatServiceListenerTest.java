package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import static org.powermock.api.support.membermodification.MemberModifier.suppress;
import static org.powermock.api.support.membermodification.MemberModifier.constructor;

import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.IComfortSeatServiceListener;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateSeatServiceListener.class,IComfortSeatServiceListener.Stub.class})
public class ClimateSeatServiceListenerTest {

    /**
     * Instance of ClimateSeatServiceListener.
     */
    ClimateSeatServiceListener mClimateSeatServiceListener ;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IComfortSeatServiceListener.Stub.class));
        mClimateSeatServiceListener = new ClimateSeatServiceListener();
    }

    /**
     * @brief test case to run notifyHeatedSeatStatus method.
     */
    @Test
    public void test_notifyHeatedSeatStatus() throws Exception {
        mClimateSeatServiceListener.notifyHeatedSeatStatus(0, 0);
    }
    /**
     * @brief test case to run notifyHeatedSeatErrorStatus method.
     */
    @Test
    public void test_notifyHeatedSeatErrorStatus() throws Exception {
        mClimateSeatServiceListener.notifyHeatedSeatErrorStatus(0, 0);
    }
    /**
     * @brief test case to run notifyHeatedSeatWorkingCondition method.
     */
    @Test
    public void test_notifyHeatedSeatWorkingCondition() throws Exception {
        mClimateSeatServiceListener.notifyHeatedSeatWorkingCondition(true);
    }
    /**
     * @brief test case to run notifyHeatedSeatWorkingCondition method with parameter False.
     */
    @Test
    public void test_notifyHeatedSeatWorkingCondition_parameterFalse() throws Exception {
        mClimateSeatServiceListener.notifyHeatedSeatWorkingCondition(false);
    }
    /**
     * @brief test case to run notifyVentedSeatStatus method.
     */
    @Test
    public void test_notifyVentedSeatStatus() throws Exception {
        mClimateSeatServiceListener.notifyVentedSeatStatus(0, 0);
    }
    /**
     * @brief test case to run notifyVentedSeatErrorStatus method.
     */
    @Test
    public void test_notifyVentedSeatErrorStatus() throws Exception {
        mClimateSeatServiceListener.notifyVentedSeatErrorStatus(0, 0);
    }
    /**
     * @brief test case to run notifyVentedSeatWorkingCondition method.
     */
    @Test
    public void test_notifyVentedSeatWorkingCondition() throws Exception {
        mClimateSeatServiceListener.notifyVentedSeatWorkingCondition(true);
    }
    /**
     * @brief test case to run notifyVentedSeatWorkingCondition method with parameter False.
     */
    @Test
    public void test_notifyVentedSeatWorkingCondition_parameterFalse() throws Exception {
        mClimateSeatServiceListener.notifyVentedSeatWorkingCondition(false);
    }
    /**
     * @brief test case to run notifyHeatedSteeringStatus method.
     */
    @Test
    public void test_notifyHeatedSteeringStatus() throws Exception {
        mClimateSeatServiceListener.notifyHeatedSteeringStatus(0);
    }
    /**
     * @brief test case to run notifyHeatedSteeringErrorStatus method.
     */
    @Test
    public void test_notifyHeatedSteeringErrorStatus() throws Exception {
        mClimateSeatServiceListener.notifyHeatedSteeringErrorStatus(0);
    }
    /**
     * @brief test case to run notifyHeatedSteeringWorkingCondition method.
     */
    @Test
    public void test_notifyHeatedSteeringWorkingCondition() throws Exception {
        mClimateSeatServiceListener.notifyHeatedSteeringWorkingCondition(true);
    }
    
    /**
     * @brief test case to run notifyHeatedSteeringWorkingCondition method with parameter False.
     */
    @Test
    public void test_notifyHeatedSteeringWorkingCondition_parameterFalse() throws Exception {
        mClimateSeatServiceListener.notifyHeatedSteeringWorkingCondition(false);
    }

    /**
     * @brief test case to run notifyScreenOff method.
     */
    @Test
    public void test_notifyScreenOff() throws Exception {
        mClimateSeatServiceListener.notifyScreenOff(ComfortSeatInterfaceConstants.SCREEN_OFF,0);
    }

    /**
     * @brief test case to run notifyDriverDistractionStatus method.
     */
    @Test
    public void notifyDriverDistractionStatus() throws Exception {
        mClimateSeatServiceListener.notifyDriverDistractionStatus(ComfortSeatInterfaceConstants
                .ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1,0);
        mClimateSeatServiceListener.notifyDriverDistractionStatus(0,0);
    }

}

