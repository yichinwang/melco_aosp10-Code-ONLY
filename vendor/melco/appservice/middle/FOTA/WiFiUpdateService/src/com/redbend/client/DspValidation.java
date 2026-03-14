/*
 *******************************************************************************
 *
 * DspValidation.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.redbend.app.Event;
import java.io.IOException;

public class DspValidation {

	private static final String LOG_TAG = "DspValidation";
	private static final String DSP_VALIDATION_FILE_NAME = "dspValidation";
	private static final String VALIDATION_SUCCESS_EVENT = "D2B_DEVICE_SPECIFIC_DATA_ACCEPTED";
	private static final String VALIDATION_FAILED_EVENT = "D2B_DEVICE_SPECIFIC_DATA_ERROR";

	/**
	 * Validate the DSP according to a plan file
	 *
	 * @return validation status
	 */
	public static boolean isDspValid(){
		int updateResult = 0;

		if (isDspValidationPlanExist()){
			try {
				Log.d(LOG_TAG, "Execute plan file");
				updateResult = performDspValidationPlan();
			}
			catch (IOException e) {
				updateResult = 1;
				Log.d(LOG_TAG, e.getMessage());
				e.printStackTrace();
			}
		}
		else{
			Log.d(LOG_TAG, "DSP plan file is missing");
		}
		return updateResult == 0;
	}

	/**
	 * Validate the DSP in a specific phase according to a plan file
	 *
	 * @param phase
	 * @return
	 */
	public static boolean isDspValid(int phase) {
		int updateResult = 0;

		if (isDspValidationPlanExist(phase)) {
			try {
				Log.d(LOG_TAG, "Execute plan file");
				updateResult = performDspValidationPlan(phase);
			} catch (IOException e) {
				updateResult = 1;
				Log.d(LOG_TAG, e.getMessage());
				e.printStackTrace();
			}
		}
		return updateResult == 0;
	}
	/**
	 * Check if a validation plan for the DSP validation during download / extract is exists
	 *
	 * @return TRUE if file exists. FALSE otherwise.
	 */
	private static boolean isDspValidationPlanExist(){
		return PlanFileReader.isPlanFileExist(DSP_VALIDATION_FILE_NAME);
	}

	/**
	 * Check if a validation plan for the DSP validation for a specific phase exists
	 *
	 * @param phase - the phase number
	 * @return TRUE if file exists. FALSE otherwise.
	 */
	private static boolean isDspValidationPlanExist(int phase){
		return PlanFileReader.isPlanFileExist(DSP_VALIDATION_FILE_NAME, phase);
	}

	/**
	 * Perform Dsp validation during download / extract according to plan
	 *
	 * @return validation result
	 * @throws IOException
	 */
	private static int performDspValidationPlan() throws IOException{
		return PlanFileReader.performCommands(DSP_VALIDATION_FILE_NAME);
	}

	/**
	 * Perform Dsp validation before phase according to phase
	 *
	 * @param phase
	 * @return validation result
	 * @throws IOException
	 */
	private static int performDspValidationPlan(int phase) throws IOException{
		return PlanFileReader.performCommands(DSP_VALIDATION_FILE_NAME, phase);
	}

	public static Event getDspValidationFailedEvent(){ return new Event(VALIDATION_FAILED_EVENT);}
	public static Event getDspValidationSuccessEvent(){	return new Event(VALIDATION_SUCCESS_EVENT);}
}
