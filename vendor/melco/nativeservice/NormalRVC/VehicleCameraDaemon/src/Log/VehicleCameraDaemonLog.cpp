/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log/VehicleCameraDaemonLog.h"

#include <functional>
#include <sstream>
#include <string>

namespace {
int GetLogsHash(const com::mitsubishielectric::ahu::common::LogMessageFormats& messages)
{
    std::hash<uint32_t> idHash;
    std::hash<std::string> strHash;
    size_t mapHash = 0;
    for (const auto& message : messages) {
        mapHash ^= idHash(message.getLogId()) ^ strHash(message.getMsgText());
    }
    return static_cast<int>(mapHash);
}
unsigned int gLogHash{0u};
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

void InitializeVehicleCameraLogMessages()
{
    using namespace ::com::mitsubishielectric::ahu::common;

    LogMessageFormats vehicleCameraDaemonLogMessages = {

        {LogId::ReverseGearHandler_process_Data_size_is_wrong,
         "ReverseGearHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::ReverseGearHandler_process,
         "ReverseGearHandler::process: - '%X'",
         {DisplayTypeHexUInt8{"gear status"}}},

        {LogId::ReverseGearHandler_process_Reverse_gear_status_is_unknown,
         "ReverseGearHandler::process: Reverse gear status is unknown '%X'",
         {DisplayTypeHexUInt8{"gear status"}}},

        {LogId::NeutralStatusHandler_process,
         "NeutralStatusHandler::process: - '%X'",
         {DisplayTypeHexUInt8{"neutral status"}}},

        {LogId::NeutralStatusHandler_process_Data_size_is_wrong,
         "NeutralStatusHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::NeutralStatusHandler_process_Invalid_gear_position,
         "NeutralStatusHandler::process: Invalid gear position - '%X'",
         {DisplayTypeHexUInt8{"neutral status"}}},

        {LogId::VehicleSpeedHandler_process_Data_size_is_wrong,
         "VehicleSpeedHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::InteractionStatusHandler_process_Data_size_is_wrong,
         "InteractionStatusHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::InteractionStatusHandler_process,
         "InteractionStatusHandler::process: '%s'",
         {DisplayTypeString{64, "data"}}},

        {LogId::InteractionStatusHandler_process_Wrong_payload,
         "InteractionStatusHandler::process: wrong payload '%X'",
         {DisplayTypeHexUInt8{"data"}}},

        {LogId::InteractionStatusHandler_process_Data_size_is_wrong,
         "InteractionStatusHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::EngineStatusHandlerDecorator_process_Data_size_is_wrong,
         "EngineStatusHandlerDecorator::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::EngineStatusHandlerDecorator_process,
         "EngineStatusHandlerDecorator::process: '%X'",
         {DisplayTypeHexUInt8{"data"}}},

        {LogId::EngineStatusHandlerDecorator_process_Decorated_handle_process_failed,
         "EngineStatusHandlerDecorator::process: Decorated handle process failed"},

        {LogId::IgnitionStatusHandler_process,
         "IgnitionStatusHandler::process: '%s'",
         {DisplayTypeString{64, "data"}}},

        {LogId::IgnitionStatusHandler_process_Wrong_payload,
         "IgnitionStatusHandler::process: wrong payload '%X'",
         {DisplayTypeHexUInt8{"data"}}},

        {LogId::IgnitionStatusHandler_process_Data_size_is_wrong,
         "IgnitionStatusHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::SWDLIgnitionStatusHandler_process,
         "SWDLIgnitionStatusHandler::process: '%s'",
         {DisplayTypeString{64, "data"}}},

        {LogId::CommonIgnitionAdapter_onIgnitionChanged,
         "CommonIgnitionAdapter::onIgnitionChanged: '%u'",
         {DisplayTypeDecUInt8{"status"}}},

        {LogId::NormalIgnitionAdapter_onIgnitionChanged,
         "NormalIgnitionNotifier::onIgnitionChanged: notify isActivate='%d'",
         {DisplayTypeBool{"activate"}}},

        {LogId::SWDLIgintionAdapter_onIgnitionChanged,
         "SWDLIgnitionNotifier::onIgnitionChanged: notify isActivate='%d'",
         {DisplayTypeBool{"activate"}}},

        {LogId::SWDLIgnitionStatusHandler_process_Wrong_payload,
         "SWDLIgnitionStatusHandler::process: wrong payload '%X'",
         {DisplayTypeHexUInt8{"data"}}},

        {LogId::SWDLIgnitionStatusHandler_process_Data_size_is_wrong,
         "SWDLIgnitionStatusHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::CameraHandler_processFrame_Start_failed_camera_isnt_started,
         "CameraHandler::processFrame: Start failed, camera isn't started, target camera "
         "'%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_processFrame_First_frame_done,
         "CameraHandler::processFrame: First frame done, is camera already shown '%d', "
         "target "
         "camera '%d'",
         {DisplayTypeBool{"status"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_processFrame_Camera_image_shown,
         "CameraHandler::processFrame: Camera image shown, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_pauseFrame_isFramePaused,
         "CameraHandler::pauseFrame: is frame paused, status '%d', target camera '%d'",
         {DisplayTypeBool{"frame status"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_processFrame_framePaused,
         "CameraHandler::processFrame: frame paused, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_processBuffer_Surface_is_null,
         "CameraRenderer::processBuffer: Surface is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_processBuffer_queueBuffer_returned_with_error,
         "CameraRenderer::processBuffer: queueBuffer returned with error '%d', target "
         "camera '%d'",
         {DisplayTypeDecInt32{"error"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_processBuffer_dequeueBuffer_returned_with_error,
         "CameraRenderer::processBuffer: dequeueBuffer returned with error '%d', target "
         "camera "
         "'%d'",
         {DisplayTypeDecInt32{"error"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_processFrame_Cant_get_frame_ret,
         "CameraHandler::processFrame: Can't get frame, ret '%d', target camera '%d'",
         {DisplayTypeDecInt32{"ret"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applyScaling_applyScaling,
         "CameraRenderer::applyScaling: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applySettings_applySettings,
         "CameraRenderer::applySettings: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applySettings_applyCropping_failed,
         "CameraRenderer::applySettings: failed to set crop rectangle target "
         "camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applySettings_getCropRect_failed,
         "CameraRenderer::applySettings: failed to get crop rectangle target "
         "camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_clippingLessDisplay_clippingLessDisplay,
         "CameraRenderer::clippingLessDisplay: clipping width '%d' clipping height "
         "'%d'",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt32{"height"}}},

        {LogId::CameraRenderer_clippingMoreDisplay_clippingMoreDisplay,
         "CameraRenderer::clippingMoreDisplay: clipping width '%d' target camera "
         "'%d'",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_clippingSideModeDisplay_clippingSideModeDisplay,
         "CameraRenderer::clippingSideModeDisplay: clipping width '%d' target "
         "camera '%d'",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_getCropRect_getCropRect,
         "CameraRenderer::getCropRect: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setStartPositionX_setStartPositionX,
         "CameraRenderer::setStartPositionX: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setStartPositionY_setStartPositionY,
         "CameraRenderer::setStartPositionY: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setStartPositionY_new_position_x_y_failed,
         "CameraRenderer::setStartPositionY: failed to set position('%d', '%d'), "
         "target camera '%d'",
         {DisplayTypeDecInt32{"x"}, DisplayTypeDecInt32{"y"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setScaling_setScaling,
         "CameraRenderer::setScaling: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateCameraSizeWithAspectRatio,
         "CameraRenderer::updateCameraSizeWithAspectRatio: clippingWidth = %d, "
         "clippingHeight = %d, "
         "target camera '%d'",
         {DisplayTypeDecInt32{"clippingWidth"}, DisplayTypeDecInt32{"clippingHeight"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateSurfaceSize_setSurfaceSizeSuccess,
         "CameraRenderer::updateSurfaceSize: Update surface size success, target "
         "camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_recalculateSurfaceSize,
         "CameraRenderer::recalculateSurfaceSize: Surface width = '%d', "
         "height = '%d', target camera '%d'",
         {DisplayTypeDecInt32{"displayWidth"}, DisplayTypeDecInt32{"displayWidth"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_initialize_Query_inputs_failed,
         "CameraHandler::initialize: Query inputs failed, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_queryInputs_QCarCam_wrapper_is_null,
         "CameraHandler::queryInputs: QCarCam wrapper is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_releaseBuffer_QCarCam_wrapper_is_null,
         "CameraHandler::releaseBuffer: QCarCam wrapper is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_releaseBuffer_camera_already_stopped,
         "CameraHandler::releaseBuffer: camera already stopped, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_queryInputs_Query_inputs_failed_ret_num_inputs,
         "CameraHandler::queryInputs: Query inputs failed, ret '%d', num_inputs '%u', "
         "target "
         "camera '%d'",
         {DisplayTypeDecInt32{"ret"}, DisplayTypeDecUInt32{"num_inputs"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_queryInputs_Number_of_inputs,
         "CameraHandler::queryInputs: Number of inputs '%u', target camera '%d'",
         {DisplayTypeDecUInt32{"number of inputs"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_queryInputs_Query_inputs_failed_ret,
         "CameraHandler::queryInputs: Query inputs failed, ret '%d', target camera '%d'",
         {DisplayTypeDecInt32{"ret"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_queryInputs_Input,
         "CameraHandler::queryInputs: Input '%d', target camera '%d'",
         {DisplayTypeDecInt32{"input"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_queryInputs_Not_available_input,
         "CameraHandler::queryInputs: Not available input '%d', target camera '%d'",
         {DisplayTypeDecInt32{"input"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_openCamera,
         "CameraHandler::openCamera: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},
        {LogId::CameraHandler_openCamera_Initialize_failed,
         "CameraHandler::openCamera: Initialize failed, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_openCamera_Failed_to_open_camera,
         "CameraHandler::openCamera: Failed to open camera, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_start,
         "CameraHandler::start: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_Surface_is_null,
         "CameraRenderer::connectToBufferProvider: Surface is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},
        {LogId::
             CameraRenderer_connectToBufferProvider_Query_NATIVE_WINDOW_MIN_UNDEQUEUED_BUFFERS_failed_error,
         "CameraRenderer::connectToBufferProvider: Query "
         "NATIVE_WINDOW_MIN_UNDEQUEUED_BUFFERS "
         "failed, error '%d, target camera '%d'",
         {DisplayTypeDecInt32{"error"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_Minimum_number_of_buffers_wnd,
         "CameraRenderer::connectToBufferProvider: Minimum number of buffers '%d', wnd "
         "'%X', "
         "target camera '%d'",
         {DisplayTypeDecInt32{"number of buffers"}, DisplayTypeHexUInt64{"wnd"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_native_window_set_buffer_count_return,
         "CameraRenderer::connectToBufferProvider: native_window_set_buffer_count return "
         "'%d', target camera '%d'",
         {DisplayTypeDecInt32{"return"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_processBuffer_WeaveHandler_is_nullptr,
         "CameraRenderer::processBuffer: weaveHandler is nullptr"},

        {LogId::WeaveHandler_processWeave_cameraBuffer_is_nullptr,
         "WeaveHandler::processWeave: cameraBuffer is nullptr"},

        {LogId::WeaveHandler_processWeave_process_first_frame,
         "WeaveHandler::processWeave: process first Frame"},

        {LogId::CameraRenderer_connectToBufferProvider_Buffer_dimension_width_height,
         "CameraRenderer::connectToBufferProvider: Buffer dimension - width '%u', height "
         "'%u', "
         "target camera '%d'",
         {DisplayTypeDecUInt32{"width"}, DisplayTypeDecUInt32{"height"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_native_window_set_buffers_dimensions_return,
         "CameraRenderer::connectToBufferProvider: native_window_set_buffers_dimensions "
         "return "
         "'%d', target camera '%d'",
         {DisplayTypeDecInt32{"return"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_native_window_set_scaling_mode_return,
         "CameraRenderer::connectToBufferProvider: native_window_set_scaling_mode return "
         "'%d', "
         "target camera '%d'",
         {DisplayTypeDecInt32{"return"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_native_window_api_connect_return,
         "CameraRenderer::connectToBufferProvider: native_window_api_connect return '%d', "
         "target "
         "camera '%u'",
         {DisplayTypeDecInt32{"return"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_Dequeue_buffer_failed_for_stream_fence_error,
         "CameraRenderer::connectToBufferProvider: Dequeue buffer failed for stream, fence "
         "'%d', "
         "error '%d', target camera '%d'",
         {DisplayTypeDecInt32{"fence"}, DisplayTypeDecInt32{"error"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_dequeued_buffers_less_than_minimum,
         "CameraRenderer::connectToBufferProvider: Dequeued buffers less than minimum, "
         "number of "
         "buffers '%u', minimum buffers '%d', target camera '%d'",
         {DisplayTypeDecUInt32{"number of buffers"}, DisplayTypeDecInt32{"minimum buffers"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_window_buf_handle_is_null,
         "CameraRenderer::connectToBufferProvider: window_buf->handle is null, target "
         "camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_submitBuffers_added_file_descriptor,
         "CameraHandler::submitBuffers: added file descriptor '%d', target camera '%d'",
         {DisplayTypeDecInt64{"file descriptor"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_Cancel_buffer_failed_error_window_fence,
         "CameraRenderer::connectToBufferProvider: Cancel buffer failed, error '%d', fence "
         "'%d', "
         "buffer '%X', target camera '%d'",
         {DisplayTypeDecInt32{"error"}, DisplayTypeDecInt32{"fence"},
          DisplayTypeHexUInt64{"native buffer"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_open_Cant_open_camera_ret,
         "CameraHandler::open: Can't open camera, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_connectCamera_Cant_connect_camera_to_surface,
         "CameraHandler::connectCamera: Can't connect camera to surface, querry result - '%d'. "
         "target camera -"
         "'%d'",
         {DisplayTypeDecInt8{"querry result"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_start_Cant_start_camera_ret,
         "CameraHandler::start: Can't start camera, ret '%d', target camera '%d'",
         {DisplayTypeDecInt32{"return"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_stop_Cant_stop_camera_ret,
         "CameraHandler::stop: Can't stop camera, ret '%d', target camera '%d'",
         {DisplayTypeDecInt32{"return"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_logQueryVideoInput_logging_cameras_parametrs,
         "CameraHandler::logQueryVideoInput: target camera - '%d', log - '%s'",
         {DisplayTypeDecInt8{"target camera"}, DisplayTypeString{1024, "iLog"}}},

        {LogId::CameraHandler_stop_Camera_image_hidden,
         "CameraHandler::stop: Camera image hidden, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_stop_Send_camera_stopped_event,
         "CameraHandler::stop: Send camera stopped event, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_stop_camera_stopped_successfully,
         "CameraHandler::stop: Camera '%d' stopped successfully",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_checkSupportResolution_Input_is_not_init,
         "CameraHandler::checkSupportResolution: input isn't init, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_ctor_get_display_resolution_failed_ret,
         "CameraRenderer::ctor: get display resolution failed, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_ctor_display_resolution,
         "CameraRenderer::ctor: display resolution '%u'x'%u', target camera '%d'",
         {DisplayTypeDecUInt32{"width"}, DisplayTypeDecUInt32{"height"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_processBuffer_buffer_not_owned_by_camera,
         "CameraRenderer::processBuffer: buffer not owned by camera '%d', target camera "
         "'%d', "
         "number of buffers '%d'",
         {DisplayTypeDecInt32{"camera"}, DisplayTypeDecInt8{"target camera"},
          DisplayTypeDecInt32{"buffers count"}}},

        {LogId::CameraRequestHandler_process_Wrong_ECameraRequests_index,
         "CameraRequestHandler::process: Wrong ECameraRequests, index '%d', target camera "
         "'%d'",
         {DisplayTypeDecInt32{"index"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::main_main, "main: after log messages initialization"},

        {LogId::main_startThreadPool, "main: after starting a thread pool"},

        {LogId::main_CameraService, "main: after joining a thread pool and creating CameraService"},

        {LogId::main_facade_creation_failed, "main: Facade creation failed"},

        {LogId::PowerManagerAdapter_on_successful_subscription,
         "PowerManagerAdapter::init: NativeClient subscription is successful"},

        {LogId::PowerManagerAdapter_init_NativeClient_is_null,
         "PowerManagerAdapter::init: NativeClient is null"},

        {LogId::PowerManagerAdapter_onSystemStateChange,
         "PowerManagerAdapter::onSystemStateChange: new state - '%d'",
         {DisplayTypeDecInt32{"newState"}}},

        {LogId::PowerManagerAdapter_onSystemStateChange_stopProcessingComplete,
         "PowerManagerAdapter::onSystemStateChange: Stop processing complete"},

        {LogId::PowerManagerAdapter_onSystemStateChange_State_changed_undefined_state,
         "PowerManagerAdapter::onSystemStateChange: State changed - undefined state"},

        {LogId::PowerManagerAdapter_onSystemStateChange_app_stopped,
         "PowerManagerAdapter::onSystemStateChange: application stopped"},

        {LogId::PowerManagerAdapter_onSystemStateChange_app_stop_timeout,
         "PowerManagerAdapter::onSystemStateChange: timeout application stop"},

        {LogId::PowerManagerAdapter_onCameraEvent,
         "PowerManagerAdapter::onCameraEvent: camera event: '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DisplayControl_getAppear, "DisplayControl::getAppear"},

        {LogId::DisplayControl_setAppear,
         "DisplayControl::setAppear, appear = '%d'",
         {DisplayTypeDecInt32{"appear"}}},

        {LogId::DisplayControl_getStartPositionX, "DisplayControl::getStartPositionX"},

        {LogId::DisplayControl_setStartPositionX,
         "DisplayControl::setStartPositionX, x = '%d'",
         {DisplayTypeDecInt32{"x"}}},

        {LogId::DisplayControl_getStartPositionY, "DisplayControl::getStartPositionY"},

        {LogId::DisplayControl_setStartPositionY,
         "DisplayControl::setStartPositionY, y = '%d'",
         {DisplayTypeDecInt32{"y"}}},

        {LogId::DisplayControl_getTop, "DisplayControl::getTop"},

        {LogId::DisplayControl_setTop,
         "DisplayControl::setTop, top = '%d'",
         {DisplayTypeDecInt32{"top"}}},

        {LogId::DisplayControl_getDown, "DisplayControl::getDown"},

        {LogId::DisplayControl_setDown,
         "DisplayControl::setDown, down = '%d'",
         {DisplayTypeDecInt32{"down"}}},

        {LogId::DisplayControl_getLeft, "DisplayControl::getLeft"},

        {LogId::DisplayControl_setLeft,
         "DisplayControl::setLeft, left = '%d'",
         {DisplayTypeDecInt32{"left"}}},

        {LogId::DisplayControl_getRight, "DisplayControl::getRight"},

        {LogId::DisplayControl_setRight,
         "DisplayControl::setRight, right = '%d'",
         {DisplayTypeDecInt32{"right"}}},

        {LogId::DisplayControl_getScaling, "DisplayControl::getScaling"},

        {LogId::DisplayControl_setScaling,
         "DisplayControl::setScaling, scaling = '%d'",
         {DisplayTypeDecInt32{"scaling"}}},

        {LogId::DisplayControl_getBrightness, "DisplayControl::getBrightness"},

        {LogId::DisplayControl_setBrightness_Set_brightness,
         "DisplayControl::setBrightness: Set brightness '%d'",
         {DisplayTypeDecInt32{"brightness"}}},

        {LogId::DisplayControl_setBrightness_Failed_to_set_brightness,
         "DisplayControl::setBrightness: Failed to set brightness"},

        {LogId::DisplayControl_getContrast, "DisplayControl::getContrast"},

        {LogId::DisplayControl_setContrast_Set_contrast,
         "DisplayControl::setContrast: Set contrast '%d'",
         {DisplayTypeDecInt32{"contrast"}}},

        {LogId::DisplayControl_setContrast_Failed_to_set_contrast,
         "DisplayControl::setContrast: Failed to set contrast"},

        {LogId::DisplayControl_getHue, "DisplayControl::getHue"},

        {LogId::DisplayControl_setHue,
         "DisplayControl::setHue, hue = '%d'",
         {DisplayTypeDecInt32{"hue"}}},

        {LogId::DisplayControl_getSaturation, "DisplayControl::getSaturation"},

        {LogId::DisplayControl_setSaturation,
         "DisplayControl::setSaturation, saturation = '%f'",
         {DisplayTypeFloat{"saturation"}}},

        {LogId::DisplayControl_setDisplayControl, "DisplayControl::setDisplayControl"},

        {LogId::DisplayControl_DisplayControl_is_null, "DisplayControl::DisplayControl is null"},

        {LogId::DisplayControl_getStartPositionX_Failed_to_get_startPositionX,
         "DisplayControl::getStartPositionX: Failed to get startPositionX"},

        {LogId::DisplayControl_setStartPositionX_Failed_to_set_startPositionX,
         "DisplayControl::setStartPositionX: Failed to set startPositionX"},

        {LogId::DisplayControl_getStartPositionY_Failed_to_get_startPositionY,
         "DisplayControl::getStartPositionY: Failed to get startPositionY"},

        {LogId::DisplayControl_setStartPositionY_Failed_to_set_startPositionY,
         "DisplayControl::setStartPositionY: Failed to set startPositionY"},

        {LogId::DisplayControl_getTop_Failed_to_get_top,
         "DisplayControl::getTop: Failed to get top"},

        {LogId::DisplayControl_setTop_Failed_to_set_top,
         "DisplayControl::setTop: Failed to set top"},

        {LogId::DisplayControl_getDown_Failed_to_get_down,
         "DisplayControl::getDown: Failed to get down"},

        {LogId::DisplayControl_setDown_Failed_to_set_down,
         "DisplayControl::setDown: Failed to set down"},

        {LogId::DisplayControl_getLeft_Failed_to_get_left,
         "DisplayControl::getLeft: Failed to get left"},

        {LogId::DisplayControl_setLeft_Failed_to_set_left,
         "DisplayControl::setLeft: Failed to set left"},

        {LogId::DisplayControl_getRight_Failed_to_get_right,
         "DisplayControl::getRight: Failed to get right"},

        {LogId::DisplayControl_setRight_Failed_to_set_right,
         "DisplayControl::setRight: Failed to set right"},

        {LogId::DisplayControl_getBrightness_Failed_to_get_brightness,
         "DisplayControl::getBrightness: Failed to get brightness"},

        {LogId::DisplayControl_getContrast_Failed_to_get_contrast,
         "DisplayControl::getContrast: Failed to get contrast"},

        {LogId::DisplayControl_getHue_Failed_to_get_hue,
         "DisplayControl::getHue: Failed to get hue"},

        {LogId::DisplayControl_setHue_Failed_to_set_hue,
         "DisplayControl::setHue: Failed to set hue"},

        {LogId::DisplayControl_getSaturation_Failed_to_get_saturation,
         "DisplayControl::getSaturation: Failed to get saturation"},

        {LogId::DisplayControl_setSaturation_Failed_to_set_saturation,
         "DisplayControl::setSaturation: Failed to set saturation"},

        {LogId::DisplayControl_getAppear_Failed_to_get_appear,
         "DisplayControl::getAppear: Failed to get appear"},

        {LogId::DisplayControl_setAppear_Failed_to_set_appear,
         "DisplayControl::setAppear: Failed to set appear"},

        {LogId::DisplayControl_setScaling_Failed_to_get_scaling,
         "DisplayControl::setScaling: Failed to get scaling"},

        {LogId::DisplayControl_setScaling_Failed_to_set_scaling,
         "DisplayControl::setScaling: Failed to set scaling"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_get_startPositionX,
         "DisplayControl::setDisplayControl: Failed to get startPositionX"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_set_startPositionX,
         "DisplayControl::setDisplayControl: Failed to set startPositionX"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_get_startPositionY,
         "DisplayControl::setDisplayControl: Failed to get startPositionY"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_set_startPositionY,
         "DisplayControl::setDisplayControl: Failed to set startPositionY"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_get_top,
         "DisplayControl::setDisplayControl: Failed to get top"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_set_top,
         "DisplayControl::setDisplayControl: Failed to set top"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_get_down,
         "DisplayControl::setDisplayControl: Failed to get down"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_set_down,
         "DisplayControl::setDisplayControl: Failed to set down"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_get_left,
         "DisplayControl::setDisplayControl: Failed to get left"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_set_left,
         "DisplayControl::setDisplayControl: Failed to set left"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_get_right,
         "DisplayControl::setDisplayControl: Failed to get right"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_set_right,
         "DisplayControl::setDisplayControl: Failed to set right"},

        {LogId::DisplayControl_resetCropping_Failed_to_reset_startPositionX,
         "DisplayControl::resetCropping: Failed to reset startPositionX"},

        {LogId::DisplayControl_resetCropping_Failed_to_reset_startPositionY,
         "DisplayControl::resetCropping: Failed to reset startPositionY"},

        {LogId::DisplayControl_resetCropping_Failed_to_reset_top,
         "DisplayControl::resetCropping: Failed to set right"},

        {LogId::DisplayControl_resetCropping_Failed_to_reset_down,
         "DisplayControl::resetCropping: Failed to set right"},

        {LogId::DisplayControl_resetCropping_Failed_to_reset_left,
         "DisplayControl::resetCropping: Failed to set right"},

        {LogId::DisplayControl_resetCropping_Failed_to_reset_right,
         "DisplayControl::resetCropping: Failed to set right"},

        {LogId::DisplayControl_setQualitySettings_Failed_to_get_brightness,
         "DisplayControl::setQualitySettings: Failed to get brightness"},

        {LogId::DisplayControl_setQualitySettings_Failed_to_set_brightness,
         "DisplayControl::setQualitySettings: Failed to set brightness"},

        {LogId::DisplayControl_setQualitySettings_Failed_to_get_contrast,
         "DisplayControl::setQualitySettings: Failed to get contrast"},

        {LogId::DisplayControl_setQualitySettings_Failed_to_get_hue,
         "DisplayControl::setQualitySettings: Failed to get hue"},

        {LogId::DisplayControl_setQualitySettings_Failed_to_get_saturation,
         "DisplayControl::setQualitySettings: Failed to get saturation"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_get_appear,
         "DisplayControl::setDisplayControl: Failed to get appear"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_set_appear,
         "DisplayControl::setDisplayControl: Failed to set appear"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_get_scaling,
         "DisplayControl::setDisplayControl: Failed to get scaling"},

        {LogId::DisplayControl_setDisplayControl_Failed_to_set_scaling,
         "DisplayControl::setDisplayControl: Failed to set scaling"},

        {LogId::DisplayControl_setQualitySettings_Failed_to_set_quality_settings,
         "DisplayControl::setQualitySettings: Failed to set quality settings"},

        {LogId::DisplayControl_setQualitySettings_Failed_to_get_current_quality_settings,
         "DisplayControl::setQualitySettings: Failed to get current quality settings"},

        {LogId::DisplayControl_setStartPositionX_Clipping_is_null,
         "DisplayControl::setStartPositionX: Clipping is null"},

        {LogId::DisplayControl_setStartPositionY_Clipping_is_null,
         "DisplayControl::setStartPositionY: Clipping is null"},

        {LogId::DisplayControl_setTop_Clipping_is_null, "DisplayControl::setTop: Clipping is null"},
        {LogId::DisplayControl_setDown_Clipping_is_null,
         "DisplayControl::setDown: Clipping is null"},

        {LogId::DisplayControl_setLeft_Clipping_is_null,
         "DisplayControl::setLeft: Clipping is null"},

        {LogId::DisplayControl_setRight_Clipping_is_null,
         "DisplayControl::setRight: Clipping is null"},

        {LogId::DisplayControl_setAppear_Scaling_is_null,
         "DisplayControl::setAppear: Scaling is null"},

        {LogId::DisplayControl_setScaling_Scaling_is_null,
         "DisplayControl::setScaling: Scaling is null"},

        {LogId::EMConfigurationManager_restoreSettings_Failed_to_setContrast,
         "EMConfigurationManager::restoreSettings: Failed to setContrast"},

        {LogId::EMConfigurationManager_restoreSettings_Failed_to_setHue,
         "EMConfigurationManager::restoreSettings: Failed to setHue"},

        {LogId::EMConfigurationManager_restoreSettings_Failed_to_setSaturation,
         "EMConfigurationManager::restoreSettings: Failed to setSaturation"},

        {LogId::EMConfigurationManager_collectSettings_Failed_to_getContrast_Hue_Saturation,
         "EMConfigurationManager::collectSettings: Failed to contrast, hue, saturation"},

        {LogId::EMConfigurationManager_onCameraInfoSelected,
         "EMConfigurationManager::onCameraInfoSelected"},

        {LogId::EMConfigurationManager_onCameraInfoSelected_selected_camera,
         "EMConfigurationManager::onCameraInfoSelected: selected camera %dx%d, name=%s",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt32{"height"},
          DisplayTypeString{150, "name"}}},

        {LogId::EMConfigurationManager_onDisplayConfigSelected,
         "EMConfigurationManager::onDisplayConfigSelected"},

        {LogId::EMConfigurationManager_onDisplayConfigSelected_setDisplayControl_failed,
         "EMConfigurationManager::onDisplayConfigSelected: setDisplayControl failed"},

        {LogId::EMConfigurationManager_onDisplayConfigSelected_resolution_not_supported,
         "EMConfigurationManager::onDisplayConfigSelected: resolution not supported, "
         "displey resolution is: %dx%d; config resolution is: %dx%d",
         {DisplayTypeDecInt32{"dispWidth"}, DisplayTypeDecInt32{"dispHeight"},
          DisplayTypeDecInt32{"configWidth"}, DisplayTypeDecInt32{"configHeight"}}},

        {LogId::EMConfigurationManager_onDisplayConfigSelected_failed_to_get_displayInfo,
         "EMConfigurationManager::onDisplayConfigSelected: Failed to get display info"},

        {LogId::EMConfigurationManager_onCameraInfoSelected_resolution_not_supported,
         "EMConfigurationManager::onCameraInfoSelected: resolution %dx%d not supported",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt32{"height"}}},

        {LogId::GearBoxTypeProvider_getGearBoxType,
         "GearBoxTypeProvider::getGearBoxType: gear box type '%X'",
         {DisplayTypeHexUInt8{"value"}}},

        {LogId::GearBoxTypeProvider_convertToEnum_Wrong_gear_box_type,
         "GearBoxTypeProvider::convertToEnum: Wrong gear box type '%u'",
         {DisplayTypeDecUInt8{"wrong gear box type"}}},

        {LogId::TransmissionEquippedProvider_getTransmissionEquipped,
         "TransmissionEquippedProvider::getTransmissionEquipped: transmission equipped "
         "'%X'",
         {DisplayTypeHexUInt8{"value"}}},

        {LogId::TransmissionEquippedProvider_convertToEnum_Wrong_transmission_equipped,
         "TransmissionEquippedProvider::convertToEnum: Wrong transmission equipped '%u'",
         {DisplayTypeDecUInt8{"wrong transmission equipped"}}},

        {LogId::EMConfigProvider_getCarType_fail,
         "EMConfigProvider::getCarType: failed to read the byte"},

        {LogId::EMConfigProvider_getCarType_getByte_error,
         "EMConfigProvider::getCarType: getByte() error"},
        {LogId::EMConfigProvider_getCarLine_fail, "EMConfigProvider::getCarType: getCarLine fail"},

        {LogId::DisplayConfigWrapper_ctor_null_argument,
         "DisplayConfigWrapper::ctor: null argument"},

        {LogId::DisplayConfigWrapper_getDisplayResolutionWidth_aidl_return_is_null,
         "DisplayConfigWrapper::getDisplayResolutionWidth: aidl_return is null"},

        {LogId::DisplayConfigWrapper_getDisplayResolutionWidth_mpIDisplayConfig_is_null,
         "DisplayConfigWrapper::getDisplayResolutionWidth: mpIDisplayConfig is null"},

        {LogId::DisplayConfigWrapper_getDisplayResolutionHeight_aidl_return_is_null,
         "DisplayConfigWrapper::getDisplayResolutionHeight: aidl_return is null"},

        {LogId::DisplayConfigWrapper_getDisplayResolutionHeight_mpIDisplayConfig_is_null,
         "DisplayConfigWrapper::getDisplayResolutionHeight: mpIDisplayConfig is null"},

        {LogId::DisplayConfigWrapper_select_aidl_return_is_null,
         "DisplayConfigWrapper::select: aidl_return is null"},

        {LogId::DisplayConfigWrapper_select_mpIDisplayConfig_is_null,
         "DisplayConfigWrapper::select: mpIDisplayConfig is null"},

        {LogId::DisplayConfigWrapper_failed_to_select_display,
         "DisplayConfigWrapper::select: failed to select display"},

        {LogId::DisplayConfigWrapper_reset, "DisplayConfigWrapper::reset"},

        {LogId::DisplayInfoListWrapper_ctor_null_argument,
         "DisplayInfoListWrapper::ctor: null argument"},

        {LogId::DisplayInfoListWrapper_ctor_empty_model_config,
         "DisplayInfoListWrapper::ctor: empty model config"},

        {LogId::DisplayInfoListWrapper_ctor_configList_size,
         "DisplayInfoListWrapper::ctor: Config list size: '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::DisplayInfoListWrapper_getSize_aidl_return_is_null,
         "DisplayInfoListWrapper::getSize: aidl_return is null"},

        {LogId::DisplayInfoListWrapper_reset, "DisplayInfoListWrapper::reset"},

        {LogId::DisplayInfoListWrapper_getItem_illegal_arguments,
         "DisplayInfoListWrapper::getItem: Illegal argument provided"},

        {LogId::CameraConfigWrapper_ctor_null_argument, "CameraConfigWrapper::ctor: null argument"},

        {LogId::CameraConfigWrapper_ctor_model_empty_config,
         "CameraConfigWrapper::ctor: model empty config"},

        {LogId::CameraConfigWrapper_getCameraResolutionWidth_aidl_return_is_null,
         "CameraConfigWrapper::getCameraResolutionWidth: aidl_return is null"},

        {LogId::CameraConfigWrapper_getCameraResolutionWidth_mpICameraConfig_is_null,
         "CameraConfigWrapper::getCameraResolutionWidth: mpICameraConfig is null"},

        {LogId::CameraConfigWrapper_getCameraResolutionWidth_width,
         "CameraConfigWrapper::getCameraResolutionWidth: Width: '%d'",
         {DisplayTypeDecInt32{"width"}}},

        {LogId::CameraConfigWrapper_getCameraResolutionHeight_aidl_return_is_null,
         "CameraConfigWrapper::getCameraResolutionHeight: aidl_return is null"},

        {LogId::CameraConfigWrapper_getCameraResolutionHeight_mpICameraConfig_is_null,
         "CameraConfigWrapper::getCameraResolutionHeight: mpICameraConfig is null"},

        {LogId::CameraConfigWrapper_getCameraResolutionHeight_height,
         "CameraConfigWrapper::getCameraResolutionHeight: Height: '%d'",
         {DisplayTypeDecInt32{"height"}}},

        {LogId::CameraConfigWrapper_getName_aidl_return_is_null,
         "CameraConfigWrapper::getName: aidl_return is null"},

        {LogId::CameraConfigWrapper_getName_mpICameraConfig_is_null,
         "CameraConfigWrapper::getName: mpICameraConfig is null"},

        {LogId::CameraConfigWrapper_select_aidl_return_is_null,
         "CameraConfigWrapper::select: aidl_return is null"},

        {LogId::CameraConfigWrapper_select_mpICameraConfig_is_null,
         "CameraConfigWrapper::select: mpICameraConfig is null"},

        {LogId::CameraConfigWrapper_select_failed_to_select_camera,
         "CameraConfigWrapper::select: failed to select camera"},

        {LogId::CameraConfigWrapper_reset, "CameraConfigWrapper::reset"},

        {LogId::CameraConfigListWrapper_ctor_null_argument,
         "CameraConfigListWrapper::ctor: null argument"},

        {LogId::CameraConfigListWrapper_ctor_empty_model_config,
         "CameraConfigListWrapper::ctor: empty model configuration"},

        {LogId::CameraConfigListWrapper_ctor_configList_size,
         "CameraConfigListWrapper::ctor: Config list size: '%u'",
         {DisplayTypeDecUInt32{"list size"}}},

        {LogId::CameraConfigListWrapper_getSize_aidl_return_is_null,
         "CameraConfigListWrapper::getSize: aidl_return is null"},

        {LogId::CameraConfigListWrapper_reset, "CameraConfigListWrapper::reset"},

        {LogId::CameraConfigListWrapper_getItem_list_is_empty,
         "CameraConfigListWrapper::getItem: List is empty, no item to return"},

        {LogId::CameraConfigListWrapper_getItem_illegal_arguments,
         "CameraConfigListWrapper::getItem: Illegal argument provided"},

        {LogId::BrightnessHandler_onEngineeringModeStateChange_EngMode,
         "BrightnessHandler::onEngineeringModeStateChange: EngMode = '%d'",
         {DisplayTypeBool{"isEngModeOn"}}},

        {LogId::
             BrightnessHandler_onEngineeringModeStateChange_EngModeOff_FailedToSendBrightnessToCpuCom,
         "BrightnessHandler::onEngineeringModeStateChange: EngMode = off: Failed to send "
         "brightness to CpuCom"},

        {LogId::BrightnessHandler_setBrightness_ValueNotInRange,
         "BrightnessHandler::setBrightness: Input value is not in range: '%u'",
         {DisplayTypeDecUInt32{"value"}}},

        {LogId::BrightnessHandler_setBrightness_EngModeOn_BrightnessValue,
         "BrightnessHandler::setBrightness: Notifying CpuCom that EngMode = on, brightness "
         "= '%u'",
         {DisplayTypeDecUInt8{"brightness"}}},

        {LogId::BrightnessHandler_setBrightness_EngModeOn_FailedToSendBrightness,
         "BrightnessHandler::setBrightness: Failed to send brightness: '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::BrightnessHandler_setBrightness_EngModeOn_CpuComResponseTimeout,
         "BrightnessHandler::setBrightness: Timeout expired without getting response from "
         "CpuCom"},

        {LogId::BrightnessHandler_process_WrongPayloadSize,
         "BrightnessHandler::process: Payload size is wrong"},

        {LogId::BrightnessHandler_process_UnknownEngModeValue,
         "BrightnessHandler::process: Unknown EngMode status received: '%X'",
         {DisplayTypeHexUInt8{"value"}}},

        {LogId::BrightnessHandler_onBrightnessNotification_NewValueFromCpuCom,
         "BrightnessHandler::onBrightnessNotification: New value from CpuCom: '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::BrightnessHandler_onBrightnessNotification_ValuesDontMatch,
         "BrightnessHandler::onBrightnessNotification: New value from CpuCom doesn't match "
         "what was sent"},

        {EMWrapperConfigFactory_createDisplayConfig, "EMWrapperConfigFactory::createDisplayConfig"},

        {EMWrapperConfigFactory_createDisplayConfigList,
         "EMWrapperConfigFactory::createDisplayConfigList"},

        {EMWrapperConfigFactory_createCameraConfigList,
         "EMWrapperConfigFactory::createCameraConfigList"},

        {EMWrapperConfigFactory_createCameraConfig, "EMWrapperConfigFactory_createCameraConfig"},

        {LogId::CameraControl_activate,
         "CameraControl::activate: target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraControl_open,
         "CameraControl::open: target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraControl_close,
         "CameraControl::close: target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraControl_start,
         "CameraControl::start: target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraControl_stop,
         "CameraControl::stop: target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraControl_pauseFrame,
         "CameraControl::pauseFrame: target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraControl_resumeFrame,
         "CameraControl::resumeFrame: target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraControl_forceEvent,
         "CameraControl::forceEvent: target camera - '%d', camera Request - '%d'",
         {DisplayTypeDecInt8{"target camera"}, DisplayTypeDecInt32{"camera Request"}}},

        {LogId::CameraControl_suspend,
         "CameraControl::suspend: target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraMaintenanceCtrl_startStopMaintenance,
         "CameraMaintenanceCtrl::startStopMaintenance: target camera - '%d'",
         {DisplayTypeDecInt32{"target camera"}}},

        {LogId::CameraMaintenanceCtrl_stopStartMaintenance,
         "CameraMaintenanceCtrl::stopStartMaintenance: target camera - '%d'",
         {DisplayTypeDecInt32{"target camera"}}},

        {LogId::CameraMaintenanceCtrl_stopMaintenance,
         "CameraMaintenanceCtrl::stopMaintenance: target camera - '%d'",
         {DisplayTypeDecInt32{"target camera"}}},

        {LogId::CameraMaintenanceCtrl_startMaintenance,
         "CameraMaintenanceCtrl::startMaintenance: target camera - '%d'",
         {DisplayTypeDecInt32{"target camera"}}},

        {LogId::CameraRenderer_getSurface,
         "CameraRenderer::getSurface: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_getCurrentVideoInputStatus,
         "CameraHandler::getCurrentVideoInputStatus: status = %d, target camera %d",
         {DisplayTypeDecInt32{"status"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_getCurrentVideoInputStatus_qCarCamWrapper_is_null,
         "CameraHandler::getCurrentVideoInputStatus: qCarCamWrapper is null, target camera %d",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_getCurrentVideoInputStatus_notOpened,
         "CameraHandler::getCurrentVideoInputStatus: Camea is not opened, target camera %d",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_getCurrentVideoInputStatus_failed_getVideoInputStatus,
         "CameraHandler::getCurrentVideoInputStatus: getVideoInputStatus failed, "
         "retValue = %d, target camera %d",
         {DisplayTypeDecInt32{"retValue"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_toVideoInputStatus_UndefinedInputStatus_Signal,
         "CameraHandler::toVideoInputStatus: undefined video input status signal = target camera "
         "%d",
         {DisplayTypeDecUInt32{"signal"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_initialize,
         "CameraHandler::initialize: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_initialize_Query_inputs_succeeded,
         "CameraHandler::initialize: Query inputs succeeded, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_start_Camera_already_started,
         "CameraHandler::start: Camera already started, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_stop,
         "CameraHandler::stop: Target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_queryInputs_Number_of_inputs_filled,
         "CameraHandler::queryInputs: Number of inputs filled: '%u', target camera '%d'",
         {DisplayTypeDecUInt32{"number of inputs filled"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventHandler_process,
         "CameraEventHandler::process: New event: '%d'",
         {DisplayTypeDecInt32{"event"}}},

        {LogId::CameraUnitEventHandler_process,
         "CameraUnitEventHandler::process: New event: '%d'",
         {DisplayTypeDecInt32{"event"}}},

        {LogId::CameraRequestHandler_process,
         "CameraRequestHandler::process: New event: '%d', target camera '%d'",
         {DisplayTypeDecInt32{"event"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_getQCarCamStride_Unexpected_qcarcam_color_fmt,
         "CameraHandler_getQCarCamStride: Unexpected qcarcam_color_fmt '%d', target camera "
         "'%d'",
         {DisplayTypeDecInt32{"fmt"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_getQCarCamStride_Unexpected_width,
         "CameraHandler_getQCarCamStride: Unexpected width '%d', max width '%d'",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt32{"maxwidth"}}},

        {LogId::CameraUnit_getCameraActor_wrong_camera_mode,
         "CameraUnit::getCameraActor: Wrong camera mode, camera mode - '%u'",
         {DisplayTypeDecUInt8{"camera mode"}}},

        {LogId::CameraUnit_getCameraActor_camera_actor_is_nullptr,
         "CameraUnit::getCameraActor: Wrong camera actor is nullptr, camera mode - '%u'",
         {DisplayTypeDecUInt8{"camera mode"}}},

        {LogId::VideoInputTypeProvider_getVideoInputType_wrong_target_camera,
         "VideoInputTypeProvider::getVideoInputType: wrong target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CanArchTypeProvider_convertToEnum_settingDefaulCanAcrhType,
         "CanArchTypeProvider::convertToEnum: return default carArchType - %u",
         {DisplayTypeDecUInt8{"carArchType"}}},

        {LogId::CanArchTypeProvider_convertToEnum_value,
         "CanArchTypeProvider::convertToEnum: value of carArchType - %u",
         {DisplayTypeDecUInt8{"carArchType"}}},

        {LogId::EngineeringMode_getCameraConfigList_aidl_return_is_null,
         "EngineeringMode::getCameraConfigList: aidl_return is null"},

        {LogId::EngineeringMode_enable, "EngineeringMode::enable"},

        {LogId::EngineeringMode_enable_Camera_activated,
         "EngineeringMode::enable: camera activated"},

        {LogId::EngineeringMode_enable_Camera_failed_to_start,
         "EngineeringMode::enable: camera failed to start"},

        {LogId::EngineeringMode_endConfig_engineeringMode_actor_is_null,
         "EngineeringMode::enable: engineeringMode actor is null"},

        {LogId::EngineeringMode_enable_engineeringMode_actor_is_null,
         "EngineeringMode::enable: engineeringMode actor is null"},

        {LogId::EngineeringMode_endConfig_CameraConfigList_reset,
         "EngineeringMode::endConfig: CameraConfigList reset"},

        {LogId::EngineeringMode_onCameraEvent,
         "EngineeringMode::onCameraEvent: '%d'",
         {DisplayTypeDecInt32{"CameraEvent"}}},

        {LogId::QualitySettings_getBrightness_IBrightnessSetting_getBrightness_error,
         "QualitySettings::getBrightness: IBrightnessSetting getBrightness error"},

        {LogId::QualitySettings_setBrightness_IBrightnessSetting_setBrightness_error,
         "QualitySettings::setBrightness: IBrightnessSetting setBrightness error"},

        {LogId::HatchStatusHandler_process,
         "HatchStatusHandler::process: HatchStatus - '%X'",
         {DisplayTypeHexUInt8{"hatch status"}}},

        {LogId::HatchStatusHandler_process_Data_size_is_wrong,
         "HatchStatusHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::HatchStatusHandler_process_HatchStatus_is_unknown,
         "HatchStatusHandler::process: HatchStatus is unknown"},

        {LogId::HatchStatusHandler_process_onHatchOpenedStatusSet,
         "HatchStatusHandler::onHatchOpenedStatusSet: Update HatchStatus to '%u'",
         {DisplayTypeDecUInt8{"hatch opened status"}}},

        {LogId::HatchStatusHandler_getHatchOpenedStatus_HatchStatus_is_not_init_yet,
         "HatchStatusHandler::getHatchOpenedStatus: HatchStatus is not init yet"},

        {LogId::DTCClearNotificationHandler_process_Data_size_is_wrong,
         "DTCClearNotificationHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::DTCClearNotificationHandler_process_unsupported_clear_type,
         "DTCClearNotificationHandler::process: unsupported Clear type value - '%X'",
         {DisplayTypeHexUInt8{"clearType"}}},

        {LogId::DTCClearNotificationHandler_process_notification_recieved,
         "DTCClearNotificationHandler::process: Notification recieved"},

        {LogId::ShiftLeverPositionHandler_process_Data_size_is_wrong,
         "ShiftLeverPositionHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::ShiftLeverPositionHandler_process_Invalid_gear_position,
         "ShiftLeverPositionHandler::process: Invalid gear position - '%X'",
         {DisplayTypeHexUInt8{"gear status"}}},

        {LogId::ShiftLeverPositionHandlerSR22_process,
         "ShiftLeverPositionHandlerSR22::process: '%X' - '%X'",
         {DisplayTypeHexUInt8{"Gear Position"}, DisplayTypeHexUInt8{"Shift Mode"}}},

        {LogId::ShiftLeverPositionHandlerSR22_process_Data_size_is_wrong,
         "ShiftLeverPositionHandlerSR22::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::ShiftLeverPositionHandlerSR22_process_Invalid_gear_position,
         "ShiftLeverPositionHandlerSR22::process: Invalid gear position - '%X'",
         {DisplayTypeHexUInt8{"gear status"}}},

        {LogId::ShiftLeverPositionConverter_onShiftLeverPositionNotified_shift_position_is_unknown,
         "ShiftLeverPositionConverter::onShiftLeverPositionNotified: shift lever position is "
         "unknown - '%X'",
         {DisplayTypeHexUInt8{"gear status"}}},

        {LogId::ShiftLeverPositionConverter_onShiftLeverPositionNotified_converted_to,
         "ShiftLeverPositionConverter::onShiftLeverPositionNotified: shift lever position SR22 "
         "converted to  - '%X'",
         {DisplayTypeHexUInt8{"gear status"}}},

        {LogId::CameraUnitStateHandler_processUnitState_activate_camera_unit,
         "CameraUnitStateHandler::processUnitState: activate camera unit, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraUnitStateHandler_processUnitState_deactivate_camera_unit,
         "CameraUnitStateHandler::processUnitState: deactivate camera unit, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_releaseBuffer_Failed_to_release_buffer,
         "CameraHandler::releaseBuffer: failed to release buffer, status='%d, target camera '%d'",
         {DisplayTypeDecInt32{"status"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_submitBuffers_submitted_buffers,
         "CameraHandler::submitBuffers: submitted '%u' buffers, target camera '%d'",
         {DisplayTypeDecUInt64{"buffers"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_submitBuffers_failed_to_set_buffers,
         "CameraHandler::submitBuffers: failed to set buffers, status='%d', target camera '%d'",
         {DisplayTypeDecInt32{"status"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_submitBuffers_CameraHandler_not_started,
         "CameraHandler::submitBuffers: CameraHandler not started, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_submitBuffers_no_file_descriptors_to_set,
         "CameraHandler::submitBuffers: no file descriptors to set, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_submitBuffers_plane_size_qcarcam_color_fmt,
         "CameraHandler::submitBuffers: plane size '%u', qcarcam color fmt '%d', target camera "
         "'%d'",
         {DisplayTypeDecUInt32{"plane size"}, DisplayTypeDecInt32{"fmt"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_open,
         "CameraHandler::open: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_connectCamera_Camera_already_connected_to_renderer,
         "CameraHandler::connectCamera: Camera already connected to renderer, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_open_not_initialized,
         "CameraHandler::open: not initialized, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_connectCamera_Connected_to_renderer_successfully,
         "CameraHandler::connectCamera: Connected to renderer successfully, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_open_Camera_opened_successfully,
         "CameraHandler::open: Camera opened successfully, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_open_Camera_already_opened,
         "CameraHandler::open: Camera already opened, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_close,
         "CameraHandler::close: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_close_Cant_stop_camera,
         "CameraHandler::close: Can't stop camera, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},
        {LogId::CameraHandler_disconnectCamera_Camera_already_disconnected_from_renderer,
         "CameraHandler::disconnectCamera: Camera already disconnected from renderer, target "
         "camera '%u'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_disconnectCamera_Disconnected_from_renderer_successfully,
         "CameraHandler::disconnectCamera: Disconnected from renderer successfully, target camera "
         "'%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_close_Cant_close_camera_ret,
         "CameraHandler::close: Can't close camera, ret '%d', target camera '%d'",
         {DisplayTypeDecInt32{"return"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_close_Camera_closed_successfully,
         "CameraHandler::close: Camera closed successfully, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_close_Camera_already_closed,
         "CameraHandler::close: Camera already closed, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_start_started_camera_successfully,
         "CameraHandler::start: Started camera successfully, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_processFrame_invalid_frame_info_index,
         "CameraHandler::processFrame: invalid frame info index, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_stop_Camera_unavailable,
         "CameraHandler::stop: Camera unavailable, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_stop_Camera_already_stopped,
         "CameraHandler::stop: Camera already stopped, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_onSurfacesRecovered,
         "CameraHandler::onSurfacesRecovered: target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_onSurfacesRecovered_reconnect_to_renderer,
         "CameraHandler::onSurfacesRecovered: reconnect to renderer, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraHandler_onSurfacesRecovered_process_stop_start,
         "CameraHandler::onSurfaceseRecovered: process stop start, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_IBufferProvider_is_nullptr,
         "CameraRenderer::connectToBufferProvider: IBufferProvider is nullptr, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_failed_to_apply_settings,
         "CameraRenderer::connectToBufferProvider: failed to apply settings, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_createWeaveHandler,
         "CameraRenderer::connectToBufferProvider: create WeaveHandler, height '%d', stride '%d', "
         "dispWidth '%d', dispHeight '%d', targetCam '%d'",
         {DisplayTypeDecInt32{"height"}, DisplayTypeDecInt32{"stride"},
          DisplayTypeDecInt32{"dispWidth"}, DisplayTypeDecInt32{"dispHeight"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_already_connected_to_this_IBufferProvider,
         "CameraRenderer::connectToBufferProvider: already connected to this IBufferProvider='%X', "
         "target camera '%d'",
         {DisplayTypeHexUInt64{"IBufferProvider"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_connected_to_another_IBufferProvider,
         "CameraRenderer::connectToBufferProvider: connected to another IBufferProvider='%X', "
         "target camera '%d'",
         {DisplayTypeHexUInt64{"IBufferProvider"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_invalid_buffer_dimension,
         "CameraRenderer::connectToBufferProvider: invalid buffer dimension '%u' x '%u', target "
         "camera '%d",
         {DisplayTypeDecUInt32{"width"}, DisplayTypeDecUInt32{"height"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_dequeue_buffer_and_fence,
         "CameraRenderer::connectToBufferProvider: dequeue buffer='%X', fence='%d', target camera "
         "'%d'",
         {DisplayTypeHexUInt64{"buffer"}, DisplayTypeDecInt32{"fence"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_failed_to_submit_buffers,
         "CameraRenderer::connectToBufferProvider: failed to submit buffers, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_Renderer_connected_successfully,
         "CameraRenderer::connectToBufferProvider: Renderer connected successfully, target camera "
         "'%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_ProcessBuffer_not_connected_failed_to_process,
         "CameraRenderer::ProcessBuffer: not connected, failed to process, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_disconnectFromBufferProvider_failed_to_disconnect_from_camera_API,
         "CameraRenderer::disconnectFromBufferProvider: failed to disconnect from camera API, "
         "target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_disconnectFromBufferProvider_disconnected_from_camera_API,
         "CameraRenderer::disconnectFromBufferProvider: disconnected from camera API, target "
         "camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setStartPositionX_SurfaceControl_is_empty,
         "CameraRenderer::setStartPositionX: SurfaceControl is empty, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setStartPositionX_new_position_x_y,
         "CameraRenderer::setStartPositionX: new position('%d', '%d'), target camera '%d'",
         {DisplayTypeDecInt32{"x"}, DisplayTypeDecInt32{"y"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setStartPositionY_new_position_x_y,
         "CameraRenderer::setStartPositionY: new position('%d', '%d'), target camera '%d'",
         {DisplayTypeDecInt32{"x"}, DisplayTypeDecInt32{"y"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setTop,
         "CameraRenderer::setTop, top = '%d', target camera '%d'",
         {DisplayTypeDecInt32{"top"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setDown,
         "CameraRenderer::setDown, down = '%d', target camera '%d'",
         {DisplayTypeDecInt32{"down"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setLeft,
         "CameraRenderer::setLeft, left = '%d', target camera '%d'",
         {DisplayTypeDecInt32{"left"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_setRight,
         "CameraRenderer::setRight, right = '%d', target camera '%d'",
         {DisplayTypeDecInt32{"right"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applyCropping_set_crop,
         "CameraRenderer::applyCropping: set crop=('%d', '%d', '%d', '%d'), target camera '%d'",
         {DisplayTypeDecInt32{"left"}, DisplayTypeDecInt32{"top"}, DisplayTypeDecInt32{"right"},
          DisplayTypeDecInt32{"bottom"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applyCropping_failed_to_set_crop_status,
         "CameraRenderer::applyCropping: failed to set crop=('%d', '%d', '%d', '%d'), status='%d', "
         "target camera '%d'",
         {DisplayTypeDecInt32{"left"}, DisplayTypeDecInt32{"top"}, DisplayTypeDecInt32{"right"},
          DisplayTypeDecInt32{"bottom"}, DisplayTypeDecInt32{"status"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_getCropRect_user_crop_target_crop,
         "CameraRenderer::getCropRect: user crop=('%d', '%d', '%d', '%d') "
         "-> target crop=('%d', '%d', '%d', '%d'), target camera '%d'",
         {DisplayTypeDecInt32{"user left"}, DisplayTypeDecInt32{"user top"},
          DisplayTypeDecInt32{"user right"}, DisplayTypeDecInt32{"user bottom"},
          DisplayTypeDecInt32{"target left"}, DisplayTypeDecInt32{"target top"},
          DisplayTypeDecInt32{"target right"}, DisplayTypeDecInt32{"target bottom"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_getCropRect_renderer_not_connected,
         "CameraRenderer::getCropRect: renderer not connected, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applyCropping_native_window_is_null,
         "CameraRenderer::applyCropping: native window isnull, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applyCropping_failed_to_set_crop_oversize,
         "CameraRenderer::applyCropping: failed to set crop=('%d', '%d', '%d', '%d'), oversize, "
         "target camera '%d'",
         {DisplayTypeDecInt32{"left"}, DisplayTypeDecInt32{"top"}, DisplayTypeDecInt32{"right"},
          DisplayTypeDecInt32{"bottom"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::EngineeringMode_getCameraConfigList_EM_isnt_enabled,
         "EngineeringMode::getCameraConfigList: EM isn't enabled"},

        {LogId::EngineeringMode_endConfig_EM_isnt_enabled,
         "EngineeringMode::endConfig: EM isn't enabled"},

        {LogId::EngineeringMode_endConfig_Camera_stopped,
         "EngineeringMode::endConfig: Camera stopped"},

        {LogId::EngineeringMode_endConfig_Failed_to_stop_camera,
         "EngineeringMode::endConfig: failed to stop camera"},

        {LogId::EngineeringMode_endConfig_failed_to_save_internal_Config,
         "EngineeringMode::endConfig: failed to save internal Config"},

        {LogId::EngineeringMode_endConfig_failed_to_save_currentConfig,
         "EngineeringMode::endConfig: failed to save currentConfig"},

        {LogId::EngineeringMode_enable_already_enabled, "EngineeringMode::enable: already enabled"},

        {LogId::ISMInternalStatusListener_setIRVCStatusListener,
         "ISMInternalStatusListener::setIRVCStatusListener"},

        {LogId::ISMInternalStatusListener_onCameraEvent,
         "ISMInternalStatusListener::onCameraEvent: '%d'",
         {DisplayTypeDecInt32{"CameraEvent"}}},

        {LogId::ISMInternalStatusListener_onCameraImageShown,
         "ISMInternalStatusListener::onCameraImageShown: '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::ISMInternalStatusListener_onCameraImageShown_camera_isnot_activated,
         "ISMInternalStatusListener::onCameraImageShown: camera is not activated '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::ISMInternalStatusListener_setIRVCStatusListener_listener_is_null,
         "ISMInternalStatusListener::setIRVCStatusListener: supplied listener is null"},

        {LogId::ISMInternalStatusListener_notifyRvcStatus_call_onRVCStatus_with_param,
         "ISMInternalStatusListener::notifyRvcStatus: call onRVCStatus with param "
         "'%d'",
         {DisplayTypeBool{"status"}}},

        {LogId::ISMInternalStatusListener_notifyRvcStatus_end_call_onRVCStatus,
         "ISMInternalStatusListener::notifyRvcStatus: end call onRVCStatus"},

        {LogId::CameraRenderer_applySettings_renderer_not_connected,
         "CameraRenderer::applySettings: renderer not connected, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applySettings_surface_is_empty,
         "CameraRenderer::applySettings surface is empty, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applySettings_native_window_is_empty,
         "CameraRenderer::applySettings: native window is empty, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applyScaling_incorrectClippingSize,
         "CameraRenderer::applyScaling: Clipping size %dx%d is incorrect, target camera '%d'",
         {DisplayTypeDecInt32{"clippingWidth"}, DisplayTypeDecInt32{"clippingHeight"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateCameraSizeWithAspectRatio_incorrectDisplayWidth,
         "CameraRenderer::updateCameraSizeWithAspectRatio: Display width %f is incorrect, target "
         "camera '%d'",
         {DisplayTypeFloat{"displayWidth"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateCameraSizeWithAspectRatio_incorrectDisplayHeight,
         "CameraRenderer::updateCameraSizeWithAspectRatio: Display height %f is incorrect, target "
         "camera '%d'",
         {DisplayTypeFloat{"displayHeight"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateSurfaceSize_SurfaceControlNull,
         "CameraRenderer::updateSurfaceSize: SurfaceControl is NULL, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateSurfaceSize_setSurfaceSizeFailed,
         "CameraRenderer::updateSurfaceSize: Update surface size failed with code %d, target "
         "camera '%d'",
         {DisplayTypeDecInt32{"status_t"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_fillBufferMetaData_handler_is_nullptr,
         "CameraRenderer::fillBufferMetaData: handle is nullptr, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_fillBufferMetaData_inputDesc_is_not_supported,
         "CameraRenderer::fillBufferMetaData: input descriptor is not supported '%u', target "
         "camera '%d'",
         {DisplayTypeDecUInt32{"input desc"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_fillBufferMetaData_set_buffer_meta_data,
         "CameraRenderer::fillBufferMetaData: set buffer meta data, ColorPrimaries '%u', "
         "MatrixCoEff '%u', target camera '%d'",
         {DisplayTypeDecUInt32{"ColorPrimaries"}, DisplayTypeDecUInt32{"MatrixCoEff"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_calculateVerticalPosition_int_wrap,
         "CameraRenderer::calculateVerticalPosition: int wrapped mDisplayHeight '%u', "
         "surfaceHeight '%d', y '%d', target camera '%d'",
         {DisplayTypeDecUInt32{"mDisplayHeight"}, DisplayTypeDecInt32{"surfaceHeight"},
          DisplayTypeDecInt32{"y"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::ConfigBuilder_loadConfig_wrong_config_type,
         "ConfigBuilder::loadConfig: wrong config type='%d'",
         {DisplayTypeDecInt32{"config type"}}},

        {LogId::ConfigBuilder_saveConfig_failed_to_export_external_config,
         "ConfigBuilder::saveConfig: failed to export external config"},

        {LogId::ConfigBuilder_saveConfig_failed_to_export_current_config,
         "ConfigBuilder::saveConfig: failed to export current config"},

        {LogId::ConfigBuilder_getCurrentConfig_failed_to_load_current_config,
         "ConfigBuilder::getCurrentConfig: failed to load current config"},

        {LogId::ConfigBuilder_getCurrentConfig_loading_default_config,
         "ConfigBuilder::getCurrentConfig: loading default config..."},

        {LogId::ConfigBuilder_getExternalConfig_failed_to_load_external_config,
         "ConfigBuilder::getExternalConfig: failed to load external config"},

        {LogId::ConfigBuilder_saveConfig_current_config_is_empty,
         "ConfigBuilder::saveConfig: current config is empty"},

        {LogId::Diag_sendDiagCommand_entering,
         "Diag::sendDiagCommand: command %s",
         {DisplayTypeString{150, "command"}}},

        {LogId::Diag_sendDiagCommand_unknown_command,
         "Diag::sendDiagCommand: unknown command %s",
         {DisplayTypeString{150, "command"}}},

        {LogId::Diag_sendDiagCommand_command_is_empty, "Diag::sendDiagCommand: command_is_empty"},

        {LogId::Diag_sendDiagCommand_aidl_return_is_null,
         "Diag::sendDiagCommand: aidl_return_is_null"},

        {LogId::ShowRVCScreenHandler_process_entering, "ShowRVCScreenHandler::process: entering"},

        {LogId::ShowRVCScreenHandler_process_payload_is_empty,
         "ShowRVCScreenHandler::process: payload is empty"},

        {LogId::ShowRVCScreenHandler_process_camera_started,
         "ShowRVCScreenHandler::process: camera started"},

        {LogId::ShowRVCScreenHandler_process_diag_actor_is_null,
         "ShowRVCScreenHandler::process: diag actor is null"},

        {LogId::ShowRVCScreenHandler_process_failed_to_start_camera,
         "ShowRVCScreenHandler::process: failed to start camera"},

        {LogId::HideRVCScreenHandler_process_entering, "HideRVCScreenHandler::process: entering"},

        {LogId::HideRVCScreenHandler_process_diag_actor_is_null,
         "HideRVCScreenHandler::process: diag actor is null"},

        {LogId::HideRVCScreenHandler_process_failed_to_stop_camera,
         "HideRVCScreenHandler::process: failed to stop camera"},

        {LogId::HideRVCScreenHandler_process_camera_stopped,
         "HideRVCScreenHandler::process: camera stopped"},

        {LogId::SignalStartCheckingHandler_process_entering,
         "SignalStartCheckingHandler::process: entering"},

        {LogId::SignalStartCheckingHandler_process_payload_is_empty,
         "SignalStartCheckingHandler::process: payload is empty"},

        {LogId::SignalStartCheckingHandler_process_camera_started,
         "SignalStartCheckingHandler::process: camera started"},

        {LogId::SignalStartCheckingHandler_process_diag_actor_is_null,
         "SignalStartCheckingHandler::process: diag actor is null"},

        {LogId::SignalStartCheckingHandler_process_failed_to_start_camera,
         "SignalStartCheckingHandler::process: failed to start camera"},

        {LogId::SignalStartCheckingHandler_process_wrong_type_of_camera,
         "SignalStartCheckingHandler::process: wrong type of camera"},

        {LogId::SignalStopCheckingHandler_process_entering,
         "SignalStopCheckingHandler::process: entering"},

        {LogId::SignalStopCheckingHandler_process_diag_actor_is_null,
         "SignalStopCheckingHandler::process: diag actor is null"},

        {LogId::SignalStopCheckingHandler_process_failed_to_stop_camera,
         "SignalStopCheckingHandler::process: failed to stop camera"},

        {LogId::SignalStopCheckingHandler_process_camera_stopped,
         "SignalStopCheckingHandler::process: payload is empty"},

        {LogId::SignalGetCheckingResultHandler_onCameraEvent_entering,
         "SignalGetCheckingResultHandler::onCameraEvent: event '%d' at camera '%d'",
         {DisplayTypeDecInt32{"CameraEvent"}, DisplayTypeDecInt32{"Camera"}}},

        {LogId::SignalGetCheckingResultHandler_process_entering,
         "SignalGetCheckingResultHandler::process: entering"},

        {LogId::SignalGetCheckingResultHandler_process_camera_started,
         "SignalGetCheckingResultHandler::process: camera started"},

        {LogId::SignalGetCheckingResultHandler_process_timeout_camera_started,
         "SignalGetCheckingResultHandler::process: camera start timeout"},

        {LogId::SignalGetCheckingResultHandler_process_video_signal_not_available,
         "SignalGetCheckingResultHandler::process: video signal is not available"},

        {LogId::CameraRenderer_ctor,
         "CameraRenderer::ctor:, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_Get_buffers_onwership,
         "CameraRenderer::connectToBufferProvider: Get buffers onwership, window_buf '%X', fenceFd "
         "'%d', res '%d', target camera '%d'",
         {DisplayTypeHexUInt64{"window_buf"}, DisplayTypeDecInt32{"fenceFd"},
          DisplayTypeDecInt32{"res"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_disconnectFromBufferProvider_cancelBuffer,
         "CameraRenderer::disconnectFromBufferProvider: cancelBuffer, res '%d', target camera '%d'",
         {DisplayTypeDecInt32{"res"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_disconnectFromBufferProvider_Surface_is_null,
         "CameraRenderer::disconnectFromBufferProvider: SurfaceControl is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_processBuffer_window_buf_not_found,
         "CameraRenderer::processBuffer: window_buf not found, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_connectToBufferProvider_Get_buffers_onwership_error,
         "CameraRenderer::connectToBufferProvider: Get buffers onwership, error '%d', target "
         "camera '%d'",
         {DisplayTypeDecInt32{"error"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::FrameRateController_onVideoInputStatusChange_invalidTargetCamera,
         "FrameRateController::onVideoInputStatusChange: invalid target camera %d",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::FrameRateController_onVideoInputStatusChange_targetCameraProvideIsNull,
         "FrameRateController::onVideoInputStatusChange:: target camera provider is null"},

        {LogId::FrameRateController_onVideoInputStatusChange_targetCameraIsNotActive,
         "FrameRateController::onVideoInputStatusChange: target camera is not active %d",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::FrameRateController_onVideoInputStatusChange_pauseFrameDueToUnavailableStatus,
         "FrameRateController::onVideoInputStatusChange:: pause frame due to unavailable input "
         "status, camera %d",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::FrameRateController_onVideoInputStatusChange_resumeFrameDueToAvailableStatus,
         "FrameRateController::onVideoInputStatusChange:: resume frame due to available input "
         "status, camera %d",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraRenderer_applySettings_incorrectClippingSize,
         "CameraRenderer::applySettings: Incorrect clipping size: %d x %d, target camera '%d'",
         {DisplayTypeDecInt32{"clippingWidth"}, DisplayTypeDecInt32{"clippingHeight"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::UsbMountDetector_start_notifyPollFailed,
         "UsbMountDetector::start: Notify poll failed: 0x%08x, %s",
         {DisplayTypeHexUInt32{"errno"}, DisplayTypeString{150, "err_message"}}},

        {LogId::UsbMountDetector_start_initNotifyFailed,
         "UsbMountDetector::start: Init notify failed: 0x%08x, %s",
         {DisplayTypeHexUInt32{"errno"}, DisplayTypeString{150, "err_message"}}},

        {LogId::UsbMountDetector_start_addWatchFailed,
         "UsbMountDetector::start: Add notify watch failed: 0x%08x, %s",
         {DisplayTypeHexUInt32{"errno"}, DisplayTypeString{150, "err_message"}}},

        {LogId::UsbMountDetector_start_readEventFailed,
         "UsbMountDetector::start: Read event data failed: 0x%08x, %s",
         {DisplayTypeHexUInt32{"errno"}, DisplayTypeString{150, "err_message"}}},

        {LogId::UsbMountDetector_start_usbMountCreated,
         "UsbMountDetector::start: New USB mount detected: %s",
         {DisplayTypeString{150, "usb_mount"}}},

        {LogId::UsbMountDetector_start_usbMountRemoved,
         "UsbMountDetector::start: USB mount removed: %s",
         {DisplayTypeString{150, "usb_mount"}}},

        {LogId::VcpuManualEventHandler_doOnSpeed_Speed_is_greater_than_limit,
         "VcpuManualEventHandler::doOnSpeed: speed is greater than limit: '%u'",
         {DisplayTypeDecUInt32{"speed"}}},

        {LogId::VcpuManualEventHandler_onReverseGearStatusNotified_status,
         "VcpuManualEventHandler::onReverseGearStatusNotified: status: '%u'",
         {DisplayTypeDecUInt8{"status"}}},

        {LogId::VcpuManualEventHandler_doOnReverseGearStatusNotified_cameraNotDetected,
         "VcpuManualEventHandler::doOnReverseGearStatusNotified: Camera not detected"},

        {LogId::VcpuManualEventHandler_onReverseGearStatusNotified_Setup_enable_timer,
         "VcpuManualEventHandler::onReverseGearStatusNotified: Set up enable timer"},

        {LogId::VcpuManualEventHandler_processNonReversePosition,
         "VcpuManualEventHandler::processNonReversePosition"},

        {LogId::VcpuManualEventHandler_processChattering_Speed_is_greater_than_limit,
         "VcpuManualEventHandler::processChattering: speed is greater"
         "than limit: '%u'",
         {DisplayTypeDecUInt32{"speed"}}},

        {LogId::VcpuManualEventHandler_processChattering_Wait_for_stop_timeout,
         "VcpuManualEventHandler::processChattering: Wait for stop timeout"},

        {LogId::VcpuManualEventHandler_processChattering_chattering_actor_is_null,
         "VcpuManualEventHandler::processChattering: chattering actor is null"},

        {LogId::VcpuManualEventHandler_disableReverseActor_reverse_actor_is_null,
         "VcpuManualEventHandler::disableReverseActor: reverse actor is null"},

        {LogId::VcpuManualEventHandler_enableReverseActorDelay_reverse_actor_is_null,
         "VcpuManualEventHandler::enableReverseActorDelay: reverse actor is null"},

        {LogId::VcpuManualEventHandler_disableChatteringActorDelay_chattering_actor_is_null,
         "VcpuManualEventHandler::disableChatteringActorDelay: chattering actor is null"},

        {LogId::VcpuManualEventHandler_processChattering_failed_to_start_chattering,
         "VcpuManualEventHandler::processChattering: failed to start"
         "chattering"},

        {LogId::VcpuManualEventHandler_disableReverseActor_failed_to_stop_camera,
         "VcpuManualEventHandler::disableReverseActor: failed to stop camera"},

        {LogId::VcpuManualEventHandler_enableReverseActorDelay_Starting_camera_by_timeout,
         "VcpuManualEventHandler::enableReverseActorDelay: Starting camera by timeout"},

        {LogId::VcpuManualEventHandler_enableReverseActorDelay_failed_to_start_camera,
         "VcpuManualEventHandler::enableReverseActorDelay: failed to start camera"},

        {LogId::VcpuManualEventHandler_disableChatteringActorDelay_Stopping_camera_by_timeout,
         "VcpuManualEventHandler::disableChatteringActorDelay: Stopping camera by timeout"},

        {LogId::VcpuManualEventHandler_disableChatteringActorDelay_failed_to_stop_camera,
         "VcpuManualEventHandler::disableChatteringActorDelay: failed to stop camera"},

        {LogId::VehicleSpeedLogger_onSpeed_current_speed,
         "VehicleSpeedLogger::onSpeed: current speed is '%u'",
         {DisplayTypeDecUInt32{"mSpeed"}}},

        {LogId::ShiftLeverPositionHandler_process,
         "ShiftLeverPositionHandler::process: '%X' - '%X'",
         {DisplayTypeHexUInt8{"Gear Position"}, DisplayTypeHexUInt8{"Shift Mode"}}},

        {LogId::DisplayAPIProxy_failed_to_init_display_api,
         "DisplayAPIProxy::initialize: Failed to init the display API"},

        {LogId::DisplayAPIProxy_received_handle,
         "DisplayAPIProxy::initialize: Received handle: '%u'",
         {DisplayTypeDecUInt64{"mHandle"}}},

        {LogId::DisplayAPIProxy_number_of_displays,
         "DisplayAPIProxy::initialize: Total number of displays detected: '%u'",
         {DisplayTypeDecUInt64{"countDisplays"}}},

        {LogId::DisplayAPIProxy_found_display,
         "DisplayAPIProxy::initialize: Found display #'%u'. id: '%u', status: '%u', name: '%s', "
         "interface: %u",
         {DisplayTypeDecUInt32{"physDispIndex"}, DisplayTypeDecUInt32{"disp_id"},
          DisplayTypeDecUInt32{"active_status"}, DisplayTypeString{256, "panel_name"},
          DisplayTypeDecUInt32{"display_interface"}}},

        {LogId::DisplayAPIProxy_failed_to_get_info_about_display,
         "DisplayAPIProxy::initialize: QualitySettings_failed_to_get_info_about_display"},

        {LogId::DisplayAPIProxy_hue_range,
         "DisplayAPIProxy::initialize: Hue range: ['%d', '%d'] Step: '%u'",
         {DisplayTypeDecInt32{"minVal"}, DisplayTypeDecInt32{"maxVal"},
          DisplayTypeDecUInt32{"stepVal"}}},

        {LogId::DisplayAPIProxy_saturation_range,
         "DisplayAPIProxy::initialize: Saturation range: ['%f', '%f'] Step: '%f'",
         {DisplayTypeFloat{"minVal"}, DisplayTypeFloat{"maxVal"}, DisplayTypeFloat{"stepVal"}}},

        {LogId::DisplayAPIProxy_contrast_range,
         "DisplayAPIProxy::initialize: Contrast range: ['%f', '%f'] Step: '%f'",
         {DisplayTypeFloat{"minVal"}, DisplayTypeFloat{"maxVal"}, DisplayTypeFloat{"stepVal"}}},

        {LogId::DisplayAPIProxy_deinit,
         "DisplayAPIProxy::deinitialize: Display API deinit status: '%d'",
         {DisplayTypeDecInt32{"ret"}}},

        {LogId::QualitySettings_getHue,
         "QualitySettings::getHue: '%d'",
         {DisplayTypeDecInt32{"hue"}}},

        {LogId::QualitySettings_failed_to_get_hue, "QualitySettings::getHue: Fail"},

        {LogId::QualitySettings_getContrast,
         "QualitySettings::getContrast: '%d'",
         {DisplayTypeDecInt32{"contrast"}}},

        {LogId::QualitySettings_failed_to_get_contrast, "QualitySettings::getContrast: Fail"},

        {LogId::QualitySettings_getSaturation,
         "QualitySettings::getSaturation: '%f'",
         {DisplayTypeFloat{"saturation"}}},

        {LogId::QualitySettings_failed_to_get_saturation, "QualitySettings::getSaturation: Fail"},

        {LogId::QualitySettings_getBrightness,
         "QualitySettings::getBrightness: '%u'",
         {DisplayTypeDecUInt32{"brightness"}}},

        {LogId::QualitySettings_setBrightness,
         "QualitySettings::setBrightness: '%d'",
         {DisplayTypeDecInt32{"brightness"}}},

        {LogId::QualitySettings_validateHueRange_hue_isnt_in_range,
         "QualitySettings::validateHueRange: input value '%d' isn't in range",
         {DisplayTypeDecInt32{"hue"}}},

        {LogId::QualitySettings_validateContrastRange_contrast_isnt_in_range,
         "QualitySettings::validateContrastRange: input value '%d' isn't in range",
         {DisplayTypeDecInt32{"contrast"}}},

        {LogId::QualitySettings_validateSaturationRange_saturation_isnt_in_range,
         "QualitySettings::validateSaturationRange: input value '%f' isn't in range",
         {DisplayTypeFloat{"saturation"}}},

        {LogId::QualitySettings_convertHueToRange_input_value_converted_to,
         "QualitySettings::convertHueToRange: input value '%d' converted to '%d'",
         {DisplayTypeDecInt32{"nrvcValue"}, DisplayTypeDecInt32{"apiValue"}}},

        {LogId::QualitySettings_setHue_success, "QualitySettings::setHue: Success"},

        {LogId::QualitySettings_failed_to_set_hue, "QualitySettings::setHue: Fail"},

        {LogId::QualitySettings_convertContrastToRange_input_value_converted_to,
         "QualitySettings::convertContrastToRange: input value '%d' converted to '%f'",
         {DisplayTypeDecInt32{"nrvcValue"}, DisplayTypeFloat{"apiValue"}}},

        {LogId::QualitySettings_setContrast_success, "QualitySettings::setContrast: Success"},

        {LogId::QualitySettings_failed_to_set_contrast, "QualitySettings::setContrast: Fail"},

        {LogId::QualitySettings_convertSaturationToRange_input_value_converted_to,
         "QualitySettings::convertSaturationToRange: input value '%f' converted to '%f'",
         {DisplayTypeFloat{"nrvcValue"}, DisplayTypeFloat{"apiValue"}}},

        {LogId::QualitySettings_setSaturation_success, "QualitySettings::setSaturation: Success"},

        {LogId::QualitySettings_setDisplayQualitySettings_failed_to_set_contrast_hue_saturation,
         "QualitySettings::setDisplayQualitySettings: Falied to set: contrast, hue, saturation"},

        {LogId::QualitySettings_getDisplayQualitySettings_failed_to_get_contrast_hue_saturation,
         "QualitySettings::getDisplayQualitySettings: Falied to get: contrast, hue, saturation"},

        {LogId::QualitySettings_failed_to_set_saturation, "QualitySettings::setSaturation: Fail"},

        {LogId::DisplayAPIProxy_getCurrDisplaySettings_cannot_get_PAconfig_api_error,
         "DisplayAPIProxy::getCurrentPAconfig: display API could not return PA config"},

        {LogId::DisplayAPIProxy_setDisplaySetting_cannot_get_PAconfig_api_error,
         "DisplayAPIProxy::setDisplaySetting: display API could not return PA config"},

        {LogId::DisplayAPIProxy_setAllDisplaySetting_failed_to_set_PAconfig_error,
         "DisplayAPIProxy::setAllDisplaySetting: failed to set PA config error - %d",
         {DisplayTypeDecInt32{"errorCode"}}},

        {LogId::DisplayAPIProxy_setDisplaySetting_unhandled_display_setting,
         "DisplayAPIProxy::setDisplaySetting: unhandled display setting %X",
         {DisplayTypeHexUInt8{"setting"}}},

        {LogId::DisplayAPIProxy_setAllDisplaySetting_values_contrast_hue_saturation,
         "DisplayAPIProxy::setAllDisplaySetting:values contrast = %f, hue = %d, "
         "saturation = %f",
         {DisplayTypeFloat{"contrast"}, DisplayTypeDecInt32{"hue"},
          DisplayTypeFloat{"saturation"}}},

        {LogId::QualitySettings_cannot_convert,
         "QualitySettings::convertSettingValue: cannot convert: input: '%f' | "
         "input range: ['%f', '%f'], output range: ['%f', '%f']",
         {DisplayTypeFloat{"inputValue"}, DisplayTypeFloat{"inputRangeStart"},
          DisplayTypeFloat{"inputRangeEnd"}, DisplayTypeFloat{"outputRangeStart"},
          DisplayTypeFloat{"outputRangeEnd"}}},

        {LogId::DTCGeneralEnableHandler_processNotification,
         "DTCGeneralEnableHandler::processPayload: DTC General Enable condition is %u",
         {DisplayTypeDecUInt8{"condition"}}},

        {LogId::VideoInputStatusHandler_onCameraEvent,
         "VideoInputStatusHandler::onCameraEvent: cameraTarget: %d, event: %d",
         {DisplayTypeDecInt32{"cameraTarget"}, DisplayTypeDecInt32{"event"}}},

        {LogId::VideoInputStatusHandler_onCameraEvent_notValidInputStatusForCamera,
         "VideoInputStatusHandler::onCameraEvent: status index %d, size: %d",
         {DisplayTypeDecInt32{"index"}, DisplayTypeDecInt32{"size"}}},

        {LogId::VideoInputStatusHandler_onVideoInputStatusChange,
         "VideoInputStatusHandler::onVideoInputStatusChange. old status: %d, new "
         "status: %d, camera: %d",
         {DisplayTypeDecInt32{"oldStatus"}, DisplayTypeDecInt32{"newStatus"},
          DisplayTypeDecInt32{"newCamera"}}},

        {LogId::VideoInputStatusHandler_onVideoInputStatusChange_notValidInputStatusForCamera,
         "VideoInputStatusHandler::onVideoInputStatusChange: status index %d, size: %d",
         {DisplayTypeDecInt32{"index"}, DisplayTypeDecInt32{"size"}}},

        {LogId::VideoInputStatusHandler_onVideoInputStatusChange_IsMaintenanceRequired,
         "VideoInputStatusHandler::onVideoInputStatusChange. stopStartMaintenance is required for "
         "camera: %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::VideoInputStatusHandler_notifySubscribers_unhandled_status,
         "VideoInputStatusHandler::notifySubscribers: unhandled status= %d, camera: %d",
         {DisplayTypeDecInt32{"status"}, {DisplayTypeDecInt32{"camera"}}}},

        {LogId::VideoInputStatusHandler_notifySubscribers_notValidInputStatusForCamera,
         "VideoInputStatusHandler::notifySubscribers: status index %d, size: %d",
         {DisplayTypeDecInt32{"index"}, DisplayTypeDecInt32{"size"}}},

        {LogId::VideoInputStatusHandler_sendDtcNotification_notValidInputStatusForCamera,
         "VideoInputStatusHandler::sendDtcNotification: status index %d, size: %d",
         {DisplayTypeDecInt32{"index"}, DisplayTypeDecInt32{"size"}}},

        {LogId::VideoInputStatusHandler_processInputStatusChange_MaintenanceCtrl_is_not_available,
         "VideoInputStatusHandler::processInputStatusChange: camera: %d, maintenanceCtrl is not "
         "available",
         {{DisplayTypeDecInt32{"camera"}}}},

        {LogId::VideoInputStatusHandler_processVideoInputStatus_notValidInputStatusForCamera,
         "VideoInputStatusHandler::processVideoInputStatus: status index %d, size: %d",
         {DisplayTypeDecInt32{"index"}, DisplayTypeDecInt32{"size"}}},

        {LogId::DTCNotificationSender_sendDTCNotification_DTC,
         "DTCNotificationSender::sendDTCNotification: DTC: code:'%02X%02X%02X', status:'%X'",
         {DisplayTypeHexUInt8{"DtcCodeHigh"}, DisplayTypeHexUInt8{"DtcCodeMiddle"},
          DisplayTypeHexUInt8{"DtcCodeLow"}, DisplayTypeHexUInt8{"status"}}},

        {LogId::DTCNotificationSender_sendDTCNotification_FailedToSendDTC,
         "DTCNotificationSender::sendDTCNotification: Failed to send DTC to CpuCom"},

        {LogId::EngineeringMode_exportConfig_startExportConfig,
         "EngineeringMode::exportConfig: start export config"},

        {LogId::EngineeringMode_exportConfig_notEnabledYet,
         "EngineeringMode::exportConfig: the engineering mode is not enabled yet"},

        {LogId::EngineeringMode_exportConfig_saveFailed,
         "EngineeringMode::exportConfig: save config failed"},

        {LogId::EngineeringMode_exportConfig_saveCompleted,
         "EngineeringMode::exportConfig: save config completed"},

        {LogId::EngineeringMode_exportConfig_outParameterNull,
         "EngineeringMode::exportConfig: out parameter is null"},

        {LogId::CameraRenderer_updateVerticalCameraPosition_SurfaceControl_is_null,
         "CameraRenderer::updateVerticalCameraPosition: SurfaceControl is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateVerticalCameraPosition_setPositionXY_failed_status,
         "CameraRenderer::updateVerticalCameraPosition:"
         " set position('%d', '%d') failed, status='%d', target camera '%d'",
         {DisplayTypeDecInt32{"x"}, DisplayTypeDecInt32{"y"}, DisplayTypeDecInt32{"status"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::EMModelDefaultConfigFactory_createDefaultDisplayControl_UnableToGetDpRes,
         "EMModelDefaultConfigFactory::createDefaultDisplayControl: Unable to get display "
         "resolution"},

        {LogId::EMModelDefaultConfigFactory_createDefaultDisplayConfig_InvalidDisplayControl,
         "EMModelDefaultConfigFactory::createDefaultDisplayConfig: Invalid display control"},

        {LogId::EMModelDefaultConfigFactory_createDefaultDisplayConfigList_DConfIsNull,
         "EMModelDefaultConfigFactory::createDefaultDisplayConfigList: Display config is null"},

        {LogId::EMModelDefaultConfigFactory_createDefaultCameraConfig_DisplayConfigListIsNull,
         "EMModelDefaultConfigFactory::createDefaultCameraConfig: Display config list is null"},

        {LogId::EMModelDefaultConfigFactory_createDefaultCameraConfigList_CameraConfigIsNull,
         "EMModelDefaultConfigFactory::createDefaultCameraConfigList: Camera config is null"},

        {LogId::EMModelCurrentConfigFactory_createCurrentDisplayConfig_InvalidDisplayControl,
         "EMModelCurrentConfigFactory::createCurrentDisplayConfig: Invalid display control"},

        {LogId::EMModelCurrentConfigFactory_createCurrentDisplayConfigList_DisplayConfigIsNull,
         "EMModelCurrentConfigFactory::createCurrentDisplayConfigList: Display config is null"},

        {LogId::EMModelCurrentConfigFactory_createCurrentCameraConfig_DisplayConfigListIsNull,
         "EMModelCurrentConfigFactory::createCurrentCameraConfig: Display config list is null"},

        {LogId::EMModelCurrentConfigFactory_createCurrentCameraConfigList_CameraConfigIsNull,
         "EMModelCurrentConfigFactory::createCurrentCameraConfigList: Camera config is null"},

        {LogId::EMModelExternalConfigFactory_createDisplayConfig_failedToGetDisplayResolution,
         "EMModelExternalConfigFactory::createDisplayConfig: Failed to get display resolution"},

        {LogId::EMModelExternalConfigFactory_createExternalDisplayConfigList_DisplayConfigIsNull,
         "EMModelExternalConfigFactory::createExternalDisplayConfigList: Display config is "
         "null"},

        {LogId::EMModelExternalConfigFactory_createExternalCameraConfig_DisplayConfigListIsNull,
         "EMModelExternalConfigFactory::createExternalCameraConfig: Display config list is "
         "null"},

        {LogId::EMModelExternalConfigFactory_createExternalCameraConfigList_CameraConfigIsNull,
         "EMModelExternalConfigFactory::createExternalCameraConfigList: Camera config is null"},

        {LogId::DisplayInfoProvider_getDisplayResolution_FailedToGetDisplayInfo,
         "DisplayInfoProvider::getDisplayResolution: Failed to get display info"},

        {LogId::EMNormalModeSetting_applyNormalModeSettings_DisplayConfigIsNull,
         "EMNormalModeSetting::applyNormalModeSettings: Display config is null"},

        {LogId::CameraModeController_setStatesManager_manager_not_set,
         "CameraModeController::setStatesManager: manager not set, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraModeController_enable_state_not_set,
         "CameraModeController::enable: state not set, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraModeController_disable_state_not_set,
         "CameraModeController::disable: state not set, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraModeController_setState_cant_transfer_to_state,
         "CameraModeController::setState: cant transfer to state, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraModeController_setState_states_manager_not_set,
         "CameraModeController::setState: states manager not set, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraState_transfer_no_transfer_mode_current_state,
         "CameraState::transfer: no transfer, mode=%u, current state=%u, target camera '%d'",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecUInt8{"state"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraState_transfer_mode_current_state_target_state,
         "CameraState::transfer: caused by mode %u, current state=%u, target state=%u, target "
         "camera '%d'",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecUInt8{"currentState"},
          DisplayTypeDecUInt8{"targetState"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraState_transfer_failed_mode_state,
         "CameraState::transfer: failed, mode=%u, current state=%u, target camera '%d'",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecUInt8{"state"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraState_enable_in_mode_current_state,
         "CameraState::enable: in mode=%u, current state=%u, target camera '%d'",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecUInt8{"state"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraState_enable_failed_to_transfer_current_state,
         "CameraState::enable: failed to transfer, current state=%u, target camera '%d'",
         {DisplayTypeDecUInt8{"state"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraState_disable_in_mode_current_state,
         "CameraState::disable: in mode=%u, current state=%u, target camera '%d'",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecUInt8{"state"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraState_disable_failed_to_transfer_current_state,
         "CameraState::disable: failed to transfer, current state=%u, target camera '%d'",
         {DisplayTypeDecUInt8{"state"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraState_addTransfers_state_mode_has_enable_transition,
         "CameraState::addTransfers: state=%u, mode=%u has enable transition, target camera '%d'",
         {DisplayTypeDecUInt8{"state"}, DisplayTypeDecUInt8{"mode"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraState_addTransfers_state_mode_has_disable_transition,
         "CameraState::addTransfers: state=%u, mode=%u has disable transition, target camera '%d'",
         {DisplayTypeDecUInt8{"state"}, DisplayTypeDecUInt8{"mode"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventWaiter_execute_event_signalled_Context,
         "CameraEventWaiter::execute: event %u signalled. Context %s",
         {DisplayTypeDecUInt8{"event"}, DisplayTypeString{64, "context"}}},

        {LogId::CameraEventWaiter_execute_timeout_Context,
         "CameraEventWaiter::execute: timeout. Context %s",
         {DisplayTypeString{64, "context"}}},

        {LogId::CameraEventWaiter_execute_failed_to_trigger_event_Context,
         "CameraEventWaiter::execute: failed to trigger event. Context %s",
         {DisplayTypeString{64, "context"}}},

        {LogId::CameraEventWaiter_signal_event_Context,
         "CameraEventWaiter::signal: event %u. Context %s",
         {DisplayTypeDecUInt8{"event"}, DisplayTypeString{64, "context"}}},

        {LogId::EMNormalModeSetting_applyNormalModeSettings_DisplayConfListIsNull,
         "EMNormalModeSetting::applyNormalModeSettings: Display conf list is null"},

        {LogId::EMNormalModeSetting_applyNormalModeSettings_failedToSelectDisplayConfig,
         "EMNormalModeSetting::applyNormalModeSettings: failed to select display config"},

        {LogId::EMNormalModeSetting_applyNormalModeSettings_CameraConfigIsNull,
         "EMNormalModeSetting::applyNormalModeSettings: Camera config is null"},

        {LogId::EMNormalModeSetting_applyNormalModeSettings_failedToSelectCameraInfo,
         "EMNormalModeSetting::applyNormalModeSettings: failed to select camera info"},

        {LogId::EMNormalModeSetting_applyNormalModeSettings_start_applyNormalModeSettings,
         "EMNormalModeSetting::applyNormalModeSettings: start applyNormalModeSettings"},

        {LogId::EMNormalModeSetting_applyNormalModeSettings_CameraConfigListIsNull,
         "EMNormalModeSetting::applyNormalModeSettings: Camera config list is null"},

        {LogId::CameraEventController_open_CameraHandlerIsNull,
         "CameraEventController::open: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_close_CameraHandlerIsNull,
         "CameraEventController::close: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_start_CameraHandlerIsNull,
         "CameraEventController::start: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_suspend_CameraHandlerIsNull,
         "CameraEventController::suspend: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_putEvent_send_camera_event,
         "CameraEventController::putEvent: Send camera event '%u', target camera '%d'",
         {DisplayTypeDecInt32{"event"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_putEvent_EventPusherIsNull,
         "CameraEventController::putEvent: event pusher is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_stop_CameraHandlerIsNull,
         "CameraEventController::stop: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_stop_filteroutCameraEvents,
         "CameraEventController::stop: Filter out target camera '%d' deactivated stopped events",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_forceEvent_CameraHandlerIsNull,
         "CameraEventController::forceEvent: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_processFrame_CameraHandlerIsNull,
         "CameraEventController::processFrame; Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_pauseFrame_CameraHandlerIsNull,
         "CameraEventController::pauseFrame; Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_startStopMaintenance_CameraOpenFailed,
         "CameraEventController::startStopMaintenance: Camera open failed, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_startStopMaintenance_CameraStartFailed,
         "CameraEventController::startStopMaintenance: Camera start failed, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_startStopMaintenance_CameraHandlerIsNull,
         "CameraEventController::startStopMaintenance: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_stopMaintenance_CameraHandlerIsNull,
         "CameraEventController::stopMaintenance: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_startMaintenance_CameraHandlerIsNull,
         "CameraEventController::startMaintenance: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_startStopMaintenance,
         "CameraEventController::startStopMaintenance: is camera opened - '%d', is camera started "
         "- '%d', target camera '%d'",
         {DisplayTypeBool{"isOpened"}, DisplayTypeBool{"isStarted"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_stopStartMaintenance,
         "CameraEventController::stopStartMaintenance: is camera opened - '%d', is camera started "
         "- '%d', target camera '%d'",
         {DisplayTypeBool{"isOpened"}, DisplayTypeBool{"isStarted"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_stopStartMaintenance_CameraHandlerIsNull,
         "CameraEventController::stopStartMaintenance: Camera handler is null, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_stopStartMaintenance_CameraIsNotOpened,
         "CameraEventController::stopStartMaintenance: Camera is not opened, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_stopStartMaintenance_CameraIsNotStarted,
         "CameraEventController::stopStartMaintenance: Camera is not started, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraEventController_stopStartMaintenance_CameraIsNotStopped,
         "CameraEventController::stopStartMaintenance: Camera is not stopped, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraStateDecorator_provideState_start,
         "CameraStateDecorator::provideState: state=%u",
         {DisplayTypeDecUInt8{"state"}}},

        {LogId::CameraStateDecorator_provideState_no_state_provider,
         "CameraStateDecorator::provideState: no state provider"},

        {LogId::FFC4LOCameraStateDecorator_updateTransfers_add_transfers_for_state,
         "FFC4LOCameraStateDecorator::addTransfers: add transfers for state = %u",
         {DisplayTypeDecUInt8{"state"}}},

        {LogId::FFC4LOCameraStateDecorator_updateTransfers_no_update_required,
         "FFC4LOCameraStateDecorator::updateTransfers: invalid state = %u",
         {DisplayTypeDecUInt8{"state"}}},

        {LogId::FFC4LOCameraStateDecorator_createState_state,
         "FFC4LOCameraStateDecorator::createState: state = %u",
         {DisplayTypeDecUInt8{"state"}}},

        {LogId::FFC4LOCameraStateDecorator_createState_cant_create,
         "FFC4LOCameraStateDecorator::createState: can't create state = %u",
         {DisplayTypeDecUInt8{"state"}}},

        {LogId::PreviewNotificationNotifier_onCameraEvent_failedToSendData,
         "PreviewNotificationNotifier::onCameraEvent: Failed to send data to CpuCom"},

        {LogId::DefaultConfigExporter_exportConfig_configFileNull,
         "DefaultConfigExporter::exportConfig: Configuration file is NULL"},

        {LogId::DefaultConfigExporter_exportConfig_configRootNull,
         "DefaultConfigExporter::exportConfig: Configuration root node is NULL"},

        {LogId::DefaultConfigExporter_exportConfig_updateConfigFailed,
         "DefaultConfigExporter::exportConfig: Update camera configuration failed"},

        {LogId::ExternalConfigExporter_exportConfig_exportCameraConfig,
         "ExternalConfigExporter::exportConfig: Export camera configuration"},

        {LogId::ExternalConfigExporter_exportConfig_configFileNull,
         "ExternalConfigExporter::exportConfig: Configuration file is NULL"},

        {LogId::ExternalConfigExporter_exportConfig_usbNotDetected,
         "ExternalConfigExporter::exportConfig: USB mass storage is not detected"},

        {LogId::ExternalConfigExporter_exportConfig_configRootNull,
         "ExternalConfigExporter::exportConfig: Configuration root node is NULL"},

        {LogId::ExternalConfigExporter_exportConfig_updateConfigFailed,
         "ExternalConfigExporter::exportConfig: Update configuration failed"},

        {LogId::InternalConfigExporter_exportConfig_exportCameraConfig,
         "InternalConfigExporter::exportConfig: Export camera configuration"},

        {LogId::InternalConfigExporter_exportConfig_failedCreateDefaultConfig,
         "InternalConfigExporter::exportConfig: Failed to create default camera configuration"},

        {LogId::InternalConfigExporter_exportConfig_configRootNull,
         "InternalConfigExporter::exportConfig: Configuration root node is NULL"},

        {LogId::InternalConfigExporter_exportConfig_updateConfigFailed,
         "InternalConfigExporter::exportConfig: Update camera configuration failed"},

        {LogId::DefaultConfigImporter_importConfig_importDefaultConfig,
         "DefaultConfigImporter::importConfig: Importing a default configuration"},

        {LogId::DefaultConfigImporter_importCurrentConfig_configRootNull,
         "DefaultConfigImporter::importCurrentConfig: Configuration root node is NULL"},

        {LogId::DefaultConfigImporter_createDefaultCurrentConfig_openDefaultXmlFileFailed,
         "DefaultConfigImporter::createDefaultCurrentConfig: Create a default camera "
         "configuration in the file '%s' failed. Error: %#.2x",
         {DisplayTypeString{512, "path"}, DisplayTypeHexUInt32{"errno"}}},

        {LogId::DefaultConfigImporter_createDefaultCurrentConfig_writeDefaultXmlFailed,
         "DefaultConfigImporter::createDefaultCurrentConfig: Write a default XML content "
         "to the file '%s' failed. Error: %#.2x",
         {DisplayTypeString{512, "path"}, DisplayTypeHexUInt32{"errno"}}},

        {LogId::DefaultConfigImporter_createDefaultCurrentConfig_createDefaultConfig,
         "DefaultConfigImporter::createDefaultCurrentConfig: Creating a default camera "
         "configuration"},

        {LogId::ExternalConfigImporter_importConfig_importCameraConfig,
         "ExternalConfigImporter::importConfig: Import a camera configuration"},

        {LogId::ExternalConfigImporter_importConfig_usbNotFound,
         "ExternalConfigImporter::importConfig: USB mass storage not found. Import from "
         "internal storage"},

        {LogId::ExternalConfigImporter_importConfig_importConfigFromFile,
         "ExternalConfigImporter::importConfig: Import configuration from the file '%s'",
         {DisplayTypeString{512, "path"}}},

        {LogId::ExternalConfigImporter_importConfig_parseConfigFailed,
         "ExternalConfigImporter::importConfig: Parsing a camera configuration failed"},

        {LogId::ExternalConfigImporter_importConfig_configRootNull,
         "ExternalConfigImporter::importConfig: Configuration root node is NULL"},

        {LogId::FileWrapperFactory_createFileWrapper_file_path_is_empty,
         "FileWrapper::createFileWrapper: file path is empty"},

        {LogId::FileWrapperFactory_createFileWrapper_error,
         "FileWrapper::createFileWrapper: error: '%s'",
         {DisplayTypeString{256, "error"}}},

        {LogId::FileWrapperFactory_createFileWrapper_error_path,
         "FileWrapper::createFileWrapper: error : path to file '%s'",
         {DisplayTypeString{256, "path"}}},

        {LogId::FileWrapper_fclose_unsuccessful,
         "FileWrapper::closeFile: fclose() unsuccessful for path '%s'",
         {DisplayTypeString{256, "path"}}},

        {LogId::FileWrapper_readFile_error,
         "FileWrapper::readFile: file '%s', eof: %d, error '%s'",
         {DisplayTypeString{256, "path"}, DisplayTypeDecInt32{"feof"},
          DisplayTypeString{256, "error"}}},

        {LogId::FileWrapper_seekFile_seek_value_wrong,
         "FileWrapper::seekFile: seek value is wrong"},

        {LogId::FileWrapper_writeFile_writeDocumentFail,
         "FileWrapper::writeFile: write document fail, path '%s'. Error: : %#.2x",
         {DisplayTypeString{256, "path"}, DisplayTypeHexUInt32{"errno"}}},

        {LogId::FileWrapper_writeFile_bufferIsEmpty,
         "FileWrapper::writeFile: buffer is empty, path '%s'. Error: : %#.2x",
         {DisplayTypeString{256, "path"}, DisplayTypeHexUInt32{"errno"}}},

        {LogId::FileWrapper_writeFile_flushDocumentFail,
         "FileWrapper::writeFile: flush document fail, path '%s'. Error: : %#.2x",
         {DisplayTypeString{256, "path"}, DisplayTypeHexUInt32{"errno"}}},

        {LogId::FileWrapper_getFileSize_failed_to_obtain_file_position,
         "FileWrapper::writeFile: failed to obtain file position. Error: : %#.2x",
         {DisplayTypeHexUInt32{"errno"}}},

        {LogId::FileWrapper_getFileSize_failed_to_set_file_position,
         "FileWrapper::writeFile: ffailed to set file position. Error: : %#.2x",
         {DisplayTypeHexUInt32{"errno"}}},

        {LogId::XmlFileWrapper_readXmlFile_read_file_fail,
         "XmlFileWrapper::readXmlFile: read document fail = %s, buffer size = %u,  file "
         "size = %u",
         {DisplayTypeString{256, "path"}, DisplayTypeDecUInt32{"buffer size"},
          DisplayTypeDecUInt32{"handle"}}},

        {LogId::XmlFileWrapper_readXmlFile_open_file_fail,
         "XmlFileWrapper::readXmlFile: open file fail %s",
         {DisplayTypeString{256, "path"}}},

        {LogId::XmlFileWrapper_writeXmlFile_open_file_fail,
         "XmlFileWrapper::writeXmlFile: open file fail %s",
         {DisplayTypeString{256, "path"}}},

        {LogId::XmlFileWrapper_writeXmlFile_xml_doc_is_nullptr,
         "XmlFileWrapper::writeXmlFile: xml doc is nullptr, path '%s'",
         {DisplayTypeString{256, "path"}}},

        {LogId::XmlFileWrapper_writeXmlFile_write_xml_fail,
         "XmlFileWrapper::writeXmlFile: write xml fail, buffer size '%d', path '%s'",
         {DisplayTypeDecInt32{"bufferSize"}, DisplayTypeString{256, "path"}}},

        {LogId::InternalConfigImporter_importConfig_importCameraConfig,
         "InternalConfigImporter::importConfig: Import camera configuration"},

        {LogId::InternalConfigImporter_importConfig_carDataEmpty,
         "InternalConfigImporter::importConfig: Car data is empty"},

        {LogId::InternalConfigImporter_tryParseConfigFile_failedCreateDefaultConfig,
         "InternalConfigImporter::tryParseConfigFile: Failed to create a default "
         "configuration"},

        {LogId::InternalConfigImporter_importConfig_parseConfigFailed,
         "InternalConfigImporter::importConfig: Parsing a camera configuration is failed"},

        {LogId::InternalConfigImporter_importConfig_configRootNull,
         "InternalConfigImporter::importConfig: Configuration root node is NULL"},

        {LogId::InternalConfigImporter_createDefaultEmConfigFile_writeContentFailed,
         "InternalConfigImporter::createDefaultEmConfigFile: Write XML content to a file "
         "failed"},

        {LogId::XmlFileCreator_createXmlFile_openXmlFileForWriteFailed,
         "XmlFileCreator::createXmlFile: Open XML file '%s' for write failed. Error: : %#.2x",
         {DisplayTypeString{256, "path"}, DisplayTypeHexUInt32{"errno"}}},

        {LogId::XmlFileCreator_createXmlFile_writeToXmlFileFailed,
         "XmlFileCreator::createXmlFile: Write XML file '%s' failed. Error: : %#.2x",
         {DisplayTypeString{256, "path"}, DisplayTypeHexUInt32{"errno"}}},

        {LogId::XmlFileCreator_createXmlFile_generateCameraEMConfigFailed,
         "XmlFileCreator::createXmlFile: Generate camera EM config failed, path '%s'",
         {DisplayTypeString{256, "path"}}},

        {LogId::XmlFileCreator_createXmlFile_configGeneratorIsNull,
         "XmlFileWriter::createXmlFile: EM Config generator is NULL, path '%s'",
         {DisplayTypeString{256, "path"}}},

        {LogId::BaseDefaultConfigGenerator_obtainCarInfo_getCarLineFailed,
         "BaseDefaultConfigGenerator::obtainCarInfo: Get car line failed"},

        {LogId::BaseDefaultConfigGenerator_obtainCarInfo_getCarBodyTypeFailed,
         "BaseDefaultConfigGenerator::obtainCarInfo: Get car body type failed."},

        {LogId::BaseDefaultConfigGenerator_obtainCarInfo_unableFindCarBodyTypeID,
         "BaseDefaultConfigGenerator::obtainCarInfo: Unable to find ID for car body type '%s'",
         {DisplayTypeString{128, "carBodyType"}}},

        {LogId::BaseDefaultConfigGenerator_setPlaceHolder_indexOverflow,
         "BaseDefaultConfigGenerator::setPlaceHolder: index overflow."},

        {LogId::BaseDefaultConfigGenerator_setPlaceHolderCameraEM_indexOverflow,
         "BaseDefaultConfigGenerator::setPlaceHolderCameraEM: index overflow."},

        {LogId::BaseDefaultConfigGenerator_obtainCarInfo_carLineEmpty,
         "BaseDefaultConfigGenerator::obtainCarInfo: Car line is empty."},

        {LogId::BaseDefaultConfigGenerator_obtainCarInfo_carBodyTypeEmpty,
         "BaseDefaultConfigGenerator::obtainCarInfo: Car body type is empty."},

        {LogId::InternalConfigExporter_createDefaultEmConfigFile_writeContentFailed,
         "InternalConfigExporter::createDefaultEmConfigFile: Write XML content failed."},

        {LogId::EngineeringMode_getCameraConfigList_importConfigFailed,
         "EngineeringMode::getCameraConfigList: Failed to import configuration type %u.",
         {DisplayTypeDecUInt8{"configType"}}},

        {LogId::EngineeringMode_loadAndApplyConfig_loadFileFailed,
         "EngineeringMode::loadAndApplyConfig: Load configuration failed."},

        {LogId::EngineeringMode_loadAndApplyConfig_configListInvalid,
         "EngineeringMode::loadAndApplyConfig: Configuration list is invalid."},

        {LogId::CarConfigBuilder_getCarData_getCarLineFailed,
         "CarConfigBuilder::getCarData: Fail to get a car line."},

        {LogId::CarConfigBuilder_getCarData_getCarBodyTypeFailed,
         "CarConfigBuilder::getCarData: Fail to get a car body type."},

        {LogId::ConfigRoot_parse_readXmlFile_fail, "ConfigRoot::parse: readXmlFile fail"},

        {LogId::ConfigRoot_parse_xPathObject_is_null,
         "ConfigRoot::parse: xPathObject is null, xpathExptr = '%s'",
         {DisplayTypeString{256, "xpathExptr"}}},

        {LogId::ConfigRoot_serialize_cameraConfiguration_start,
         "ConfigRoot::serialize: start serialize cameraConfiguration "},

        {LogId::ConfigRoot_cleanUp_path_to_context_is_null,
         "ConfigRoot::cleanUp: path to context is null"},

        {LogId::ConfigRoot_cleanUp_config_xml_doc_is_null,
         "ConfigRoot::cleanUp: config xml doc is null"},

        {LogId::ConfigRoot_createXPathContext_path_to_context_is_null,
         "ConfigRoot::readXmlFile: path to context is null"},

        {LogId::ConfigRoot_serialize_camera_node_is_null,
         "ConfigRoot::serialize: camera node is null, %ux%u, name = %s",
         {DisplayTypeDecUInt32{"width"}, DisplayTypeDecUInt32{"height"},
          DisplayTypeString{256, "name"}}},

        {LogId::ConfigObject_getAttributeText_xPathExpr_is,
         "ConfigObject::getAttributeText: xPathExpr is %s",
         {DisplayTypeString{512, "xPathExpr"}}},

        {LogId::ConfigObject_enumerateByXPath_path_to_xml_object_is_null_is,
         "ConfigObject::enumerateByXPath: path(%s) to xml object is null",
         {DisplayTypeString{512, "path"}}},

        {LogId::ConfigObject_getAttributeText_attr_node_set_is_null_path_is,
         "ConfigObject::getAttributeText: attr node set is null path, attrXPath is %s",
         {DisplayTypeString{512, "attrXPath"}}},

        {LogId::ConfigObject_getAttributeText_attrXPath_is,
         "ConfigObject::getAttributeText: attrXPath is %s",
         {DisplayTypeString{512, "attrXPath"}}},

        {LogId::ConfigObject_getAttributeText_value_is,
         "ConfigObject::getAttributeText: value is %s",
         {DisplayTypeString{256, "value"}}},

        {LogId::ConfigFile_write_file_name_is,
         "ConfigFile::write: file name is %s",
         {DisplayTypeString{256, "name"}}},

        {LogId::ConfigFile_write_config_root_node_is_null,
         "ConfigFile::write: config root node is null"},

        {LogId::ConfigFile_write_config_root_is_null, "ConfigFile::write: config root is null"},

        {LogId::ConfigFile_parse_file_name_is,
         "ConfigFile::parse: file name is %s",
         {DisplayTypeString{256, "name"}}},

        {LogId::ConfigFile_parse_file_failed_name_is,
         "ConfigFile::parse: failed, file name is %s",
         {DisplayTypeString{256, "name"}}},

        {LogId::ConfigFile_write_write_success,
         "ConfigFile::write: write success, name = %s",
         {DisplayTypeString{256, "name()"}}},

        {LogId::ConfigFile_write_write_fail,
         "ConfigFile::write: write fail, name = %s",
         {DisplayTypeString{256, "name()"}}},

        {LogId::ConfigDisplay_parseAppear_value_of_appear_is_default,
         "ConfigDisplay::parseAppear: value of appear is default"},

        {LogId::ConfigDisplay_parseAppear_value_of_appear_is_fullscreen,
         "ConfigDisplay::parseAppear: value of appear is fullscreen"},

        {LogId::ConfigDisplay_parseAppear_fail_parse_appear,
         "ConfigDisplay::parseAppear: fail parse appear"},

        {LogId::ConfigDisplay_parseScaling_value_of_scalling_is_default,
         "ConfigDisplay::parseScaling: value of scalling is default"},

        {LogId::ConfigDisplay_parseScaling_value_of_scalling_is_downscaling,
         "ConfigDisplay::parseScaling: value of scalling is downscaling"},

        {LogId::ConfigDisplay_parseScaling_value_of_scalling_is_upscaling,
         "ConfigDisplay::parseScaling: value of scalling is upscaling"},

        {LogId::ConfigDisplay_parseScaling_fail_parse_scaling,
         "ConfigDisplay::parseScaling: fail parse scaling"},

        {LogId::ConfigDisplay_parseResolution_success_resolution,
         "ConfigDisplay::parseResolution: success parse resolution, width = '%u', height = "
         "'%u'",
         {DisplayTypeDecUInt16{"mWidth"}, DisplayTypeDecUInt16{"mHeight"}}},

        {LogId::ConfigDisplay_appearToString_value_of_appear_is_default,
         "ConfigDisplay::appearToString: value of appear is default"},

        {LogId::ConfigDisplay_appearToString_value_of_appear_is_fullscreen,
         "ConfigDisplay::appearToString: value of appear is fullscreen"},

        {LogId::ConfigDisplay_appearToString_value_of_appear_undefine,
         "ConfigDisplay::appearToString: value of appear is undefine"},

        {LogId::ConfigDisplay_scalingToString_value_of_scaling_is_default,
         "ConfigDisplay::scalingToString: value of scaling is default"},

        {LogId::ConfigDisplay_scalingToString_value_of_scaling_is_downscaling,
         "ConfigDisplay::scalingToString: value of scaling is downscaling"},

        {LogId::ConfigDisplay_scalingToString_value_of_scaling_is_upscaling,
         "ConfigDisplay::scalingToString: value of scaling is upscaling"},

        {LogId::ConfigDisplay_scalingToString_value_of_scaling_is_undefine,
         "ConfigDisplay::scalingToString: value of scaling is undefine"},

        {LogId::ConfigDisplay_resolutionToString_resolution_is,
         "ConfigDisplay::resolutionToString: resolution is %s",
         {DisplayTypeString{256, "resolution"}}},

        {LogId::ConfigDisplay_parseColorValues_success_parse_color_values,
         "ConfigDisplay::parseColorValues: success parse color values: "
         "brightness = '%u', hue = '%d', contrast = '%u', saturation = '%f'",
         {DisplayTypeDecUInt8{"mBrightness"}, DisplayTypeDecInt16{"mHue"},
          DisplayTypeDecUInt8{"mContrast"}, DisplayTypeFloat{"mSaturation"}}},

        {LogId::ConfigDisplay_parseGeometryValues_success_parse_geometry_values,
         "ConfigDisplay::parseGeometryValues: success parse geometry values: "
         "top = '%u', down = '%u', right = '%u', left = '%u', startPosX = '%u', startPosY = "
         "'%u'",
         {DisplayTypeDecUInt16{"mTop"}, DisplayTypeDecUInt16{"mDown"},
          DisplayTypeDecUInt16{"mRight"}, DisplayTypeDecUInt16{"mLeft"},
          DisplayTypeDecUInt16{"mStartPosX"}, DisplayTypeDecUInt16{"mStartPosY"}}},

        {LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_startpos_y,
         "ConfigDisplay::parseGeometryValues: false getNodeContent_for startpos y"},

        {LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_startpos_x,
         "ConfigDisplay::parseGeometryValues: false getNodeContent for startpos x"},

        {LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_left,
         "ConfigDisplay::parseGeometryValues: false getNodeContent for left"},

        {LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_right,
         "ConfigDisplay::parseGeometryValues: false getNodeContent for right"},

        {LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_down,
         "ConfigDisplay::parseGeometryValues: false getNodeContent for down"},

        {LogId::ConfigDisplay_parseGeometryValues_false_getNodeContent_for_top,
         "ConfigDisplay::parseGeometryValues: false getNodeContent for top"},

        {LogId::ConfigDisplay_serialize_serialize_failed,
         "ConfigDisplay::serialize: serialize failed"},

        {LogId::ConfigDisplay_parseResolution_fail_getAttributeText,
         "ConfigDisplay::parseResolution: fail getAttributeText"},

        {LogId::ConfigDisplay_parseResolution_splittret_not_find,
         "ConfigDisplay::parseResolution: splittret not find"},

        {LogId::ConfigDisplay_parseResolution_fail_convert_string_to_value,
         "ConfigDisplay::serialize: ail convert string to value"},

        {LogId::ConfigDisplay_parseColorValues_false_getNodeContent_for_brightness,
         "ConfigDisplay::parseColorValues: false getNodeContent for brightness"},

        {LogId::ConfigDisplay_parseColorValues_false_getNodeContent_for_hue,
         "ConfigDisplay::parseColorValues: false getNodeContent for hue"},

        {LogId::ConfigDisplay_parseColorValues_false_getNodeContent_for_contrast,
         "ConfigDisplay::parseColorValues: false getNodeContent for contrast"},

        {LogId::ConfigDisplay_parseColorValues_false_getNodeContent_for_saturation,
         "ConfigDisplay::parseColorValues: false getNodeContent for saturation"},

        {LogId::ConfigDefaultCarLine_parse_config_display,
         "ConfigDefaultCarLine::parse: parse config display"},

        {LogId::ConfigDefaultCarLine_parse_success_parse_config_display,
         "ConfigDefaultCarLine::parse: success parse config display"},

        {LogId::ConfigDefaultCarLine_serialize_config_carline,
         "ConfigDefaultCarLine::serialize: serialize config carline"},

        {LogId::ConfigDefaultCarLine_serialize_displayNode_is_null,
         "ConfigDefaultCarLine::serialize: serialize failed"},

        {LogId::ConfigDefaultCarLine_parse_fail_parse_display,
         "ConfigDefaultCarLine::serialize: fail parse display"},

        {LogId::ConfigDefaultCarLine_parse_xpathObject_is_null,
         "ConfigDefaultCarLine::serialize: xpathObject is null"},

        {LogId::ConfigCarLine_parse_fail_parse_carLine_model_value_is,
         "ConfigCarLine::parse: fail parse carLine model value is '%s'",
         {DisplayTypeString{256, "carLine"}}},

        {LogId::ConfigCarLine_parse_fail_parse_carLine_model,
         "ConfigCarLine::parse: fail parse carLine model, values is %d, name is %s",
         {DisplayTypeDecInt32{"value"}, DisplayTypeString{256, "name"}}},

        {LogId::ConfigCarLine_parse_success_parse_carLine_mode,
         "ConfigCarLine::parse: success parse carLine model, carline name is %s",
         {DisplayTypeString{256, "name"}}},

        {LogId::ConfigCarLine_parse_fail_xpathObject_is_null,
         "ConfigCarLine::parse: fail xpathObject is null"},

        {LogId::ConfigCarLine_serialize_config_carline,
         "ConfigCarLine::serialize: serialize config carline"},

        {LogId::ConfigCarLine_parseCarLineModelValue_carLineModelXPath_is,
         "ConfigCarLine::parseCarLineModelValue: carLineModelXPath is '%s'",
         {DisplayTypeString{256, "carLineModelXPath"}}},

        {LogId::ConfigCarLine_parseCarLineModelValue_value_is_,
         "ConfigCarLine::parseCarLineModelValue: value is '%d'",
         {DisplayTypeBool{"value"}}},

        {LogId::ConfigCarLine_parseCarLineModelValue_value_is_nan,
         "ConfigCarLine::parseCarLineModelValue: value is nan"},

        {LogId::ConfigCarLine_serialize_fail_add_xml_child_carLineModelNode_is_null,
         "ConfigCarLine::serialize: fail add xml child carLineModelNode is null, "
         "values is %d, name is %s",
         {DisplayTypeDecInt32{"value"}, DisplayTypeString{256, "name"}}},

        {LogId::ConfigCarLine_parseCarLineModelValue_attrNodeSet_is_null,
         "ConfigCarLine::parseCarLineModelValue: attrNodeSet is null"},

        {LogId::ConfigCarBodyType_parse_parse_success, "ConfigCarBodyType::parse: parse success"},

        {LogId::ConfigCarBodyType_parse_fail_xpathObject_is_null,
         "ConfigCarBodyType::parse: fail xpathObject is null, xpathExpression is '%s'",
         {DisplayTypeString{256, "xpathExpression"}}},

        {LogId::ConfigCarBodyType_parse_xpathExpression_is,
         "ConfigCarBodyType::parse: xpathExpression is '%s'",
         {DisplayTypeString{256, "xpathExpression"}}},

        {LogId::ConfigCarBodyType_serialize_config_carline_model,
         "ConfigCarBodyType::serialize: serialize config carline model"},

        {LogId::ConfigCarBodyType_serialize_fail_add_xml_child_displayNode_is_null,
         "ConfigCarBodyType::serialize: fail add xml child displayNode is null, "
         "ConfigObject name is %s ",
         {DisplayTypeString{256, "name"}}},

        {LogId::ConfigCamera_parse_start_function, "ConfigCamera::parse: start function"},

        {LogId::ConfigCamera_parse_fail_parse_default_car_line,
         "ConfigCamera::parse: fail parse default car line"},

        {LogId::ConfigCamera_parse_cant_find_default,
         "ConfigCamera::parse: can't find default in node"},

        {LogId::ConfigCamera_parse_cant_parse_carLine, "ConfigCamera::parse: can't parse carLine"},

        {LogId::ConfigCamera_parse_fail_parse_xpathObject_is_null,
         "ConfigCamera::parse: fail parse, xpathObject is null"},

        {LogId::ConfigCamera_parse_parse_success, "ConfigCamera::parse: parse success"},

        {LogId::ConfigCamera_serialize_fail_default_carline_is_null,
         "ConfigCamera::serialize: fail, default carline is null"},

        {LogId::CarConfigUpdater_updateConfig_configRoot_is_null,
         "CarConfigUpdater::updateConfig: configRoot is null"},

        {LogId::ConfigCamera_serialize_config_default_carline,
         "ConfigCamera::serialize: serialize config default carline"},

        {LogId::CarConfigUpdater_updateCurrentConfig_cameras_not_found,
         "CarConfigUpdater::updateCurrentConfig: cameras not found"},

        {LogId::CarConfigUpdater_updateCamera_if_ConfigCamera_is_null,
         "CarConfigUpdater::updateCamera: if ConfigCamera is null"},

        {LogId::CarConfigUpdater_updateCarLine_if_carLine_is_null,
         "CarConfigUpdater::updateCarLine: if carLine is null"},

        {LogId::CarConfigUpdater_updateCarLine_bodyType_is_not_found,
         "CarConfigUpdater::updateCarLine: body type isn't found"},

        {LogId::CarConfigUpdater_updateBodyType_if_display_or_displayControl_is_null,
         "CarConfigUpdater::updateBodyType: if display == '%d' or displayControl == '%d' is "
         "null index = %u",
         {DisplayTypeBool{"display"}, DisplayTypeBool{"displayControl"},
          DisplayTypeDecUInt32{"index"}}},

        {LogId::CarConfigUpdater_updateCamera_if_one_or_few_params_is_null,
         "CarConfigUpdater::updateCamera: if defaultCarLine == '%d' or mDefaultDisplayControl "
         "== '%d' is null, or defaultCarLine->display() return null",
         {DisplayTypeBool{"defaultCarLine"}, DisplayTypeBool{"mDefaultDisplayControl"}}},

        {LogId::CarConfigUpdater_updateBodyType_IConfigCarBodyTypePtr_is_null,
         "CarConfigUpdater::updateBodyType: IConfigCarBodyTypePtr is null"},

        {LogId::CarConfigUpdater_updateBodyType_return_false,
         "CarConfigUpdater::updateBodyType: return false"},

        {LogId::
             CarConfigUpdater_updateDisplay_fail_update_display_display_or_displayControl_is_null,
         "CarConfigUpdater::updateDisplay: fail update display, display == '%d' or "
         "displayControl == '%d' is null",
         {DisplayTypeBool{"display"}, DisplayTypeBool{"displayControl"}}},

        {LogId::CarConfigBuilder_buildCurrentConfigData_camera_params,
         "CarConfigBuilder::buildCurrentConfigData: camera height is '%u' camera width is '%u' "
         "camera name is '%s'",
         {DisplayTypeDecUInt16{"height"}, DisplayTypeDecUInt16{"width"},
          DisplayTypeString{256, "name()"}}},

        {LogId::CarConfigBuilder_buildCurrentConfigData_configRoot_is_null,
         "CarConfigBuilder::buildCurrentConfigData: configRoot is null"},

        {LogId::CarConfigBuilder_buildDisplayControl_display_is_null,
         "CarConfigBuilder::buildDisplayControl: display is null"},

        {LogId::CarConfigBuilder_buildCarLineData_configCarLine_is_null,
         "CarConfigBuilder::buildCarLineData: configCarLine is null"},

        {LogId::CarConfigBuilder_buildCarBodyTypeData_configCarBodyType_is_null,
         "CarConfigBuilder::buildCarBodyTypeData: configCarBodyType is null"},

        {LogId::CarConfigBuilder_buildConfigData_carLine_is_not_found,
         "CarConfigBuilder::buildConfigData: carLine isn't found"},

        {LogId::CarConfigBuilder_buildConfigData_cameraData_is,
         "CarConfigBuilder::buildConfigData: cameraData is: "
         "height = %u, width = %u, name = %s",
         {DisplayTypeDecUInt16{"camera->height()"}, DisplayTypeDecUInt16{"camera->width()"},
          DisplayTypeString{256, "camera->name()"}}},

        {LogId::CarConfigBuilder_buildCurrentConfigData_default_carline_is_null,
         "CarConfigBuilder::buildCurrentConfigData: default carline is null"},

        {LogId::CarConfigBuilder_buildCurrentConfigData_config_display_is_null,
         "CarConfigBuilder::buildCurrentConfigData: default config display is null"},

        {LogId::CarConfigBuilder_buildCurrentConfigData_camera_is_null,
         "CarConfigBuilder::buildCurrentConfigData: camera is null"},

        {LogId::CarConfigBuilder_buildCameraData_false_buildCarLineData,
         "CarConfigBuilder::buildCameraData: false buildCarLineData, carLine name = %s",
         {DisplayTypeString{256, "name"}}},

        {LogId::CarConfigBuilder_buildCameraData_carBodyType_is_not_found,
         "CarConfigBuilder::buildCameraData: carBodyType isn't found"},

        {LogId::InternalConfigImporter_tryParseConfigFile_tryCreateDefaultConfig,
         "InternalConfigImporter::tryParseConfigFile: Try to create default configuration"},

        {LogId::AndroidInit_propertySet_Setting_property,
         "AndroidInit::propertySet: setting property '%s'",
         {DisplayTypeString{100, "property"}}},

        {LogId::AndroidInit_propertyGet_Setting_property,
         "AndroidInit::propertyGet: setting property '%s'",
         {DisplayTypeString{100, "property"}}},

        {LogId::AndroidInit_propertySet_property_set_failure_code,
         "AndroidInit::propertySet: property_set failure code '%d'",
         {DisplayTypeDecInt32{"failure_code"}}},

        {LogId::AndroidInit_propertyGet_property_get_returned_strange_length,
         "AndroidHolder::propertyGet: getting failure. Length = '%d'",
         {DisplayTypeDecInt32{"length"}}},

        {LogId::AndroidInit_propertyGet_Start_getting_property,
         "AndroidHolder::propertyGet: Start getting property '%s'",
         {DisplayTypeString{100, "property"}}},

        {LogId::AndroidInit_propertyGet_Finish_getting_property,
         "AndroidHolder::propertyGet: Finish getting property '%s'",
         {DisplayTypeString{100, "property"}}},

        {LogId::AndroidHolder_isActivated_propertyGet_failure,
         "AndroidHolder::isActivated: propertyGet failure"},

        {LogId::AndroidHolder_setActivate_propertySet_failure,
         "AndroidHolder::setActivate: propertySet failure"},

        {LogId::AnalogueCameraChecker_ftor_wrong_target_camera,
         "AnalogueCameraChecker::functor: wrong target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::AutomaticModeChecker_wrong_carline,
         "AutomaticModeChecker::wrong carline - '%d'",
         {DisplayTypeDecUInt8{"carline"}}},

        {LogId::AutomaticModeConfig_getMaxSpeed_carline_not_supported_default_speed,
         "AutomaticModeConfig::getMaxSpeed: carline='%u' not supported, default speed='%u'",
         {DisplayTypeDecUInt8{"carline"}, DisplayTypeDecUInt32{"speed"}}},

        {LogId::AutomaticModeConfig_getSpeedChecker_not_supported_configuration,
         "AutomaticModeConfig::getSpeedChecker:  not supported configuration, "
         "carline='%u'",
         {DisplayTypeDecUInt8{"carline"}}},

        {LogId::AutomaticModeConfig_getDelayAccordanceChecker_not_supported_configuration,
         "AutomaticModeConfig::getDelayAccordanceChecker: not supported configuration, "
         "carline='%u',  transmission type='%d'",
         {DisplayTypeDecUInt8{"carline"}, DisplayTypeBool{"transmission type"}}},

        {LogId::AutomaticModeConfig_getStartDelay_carline_not_supported_default_start_delay_us,
         "AutomaticModeConfig::getStartDelay: carline='%u' not supported, default start "
         "delay='%u' us",
         {DisplayTypeDecUInt8{"carline"}, DisplayTypeDecUInt32{"default delay"}}},

        {LogId::AutomaticModeConfig_getDelayAccordanceChecker_get_checker_for_carline_and_gearbox,
         "AutomaticModeConfig::getDelayAccordanceChecker: Get checker for carline='%u' and "
         "gearbox='%d'",
         {DisplayTypeDecUInt8{"carline"}, DisplayTypeBool{"manual"}}},

        {LogId::CameraRenderer_applySettings_applyScalingFailed,
         "CameraRenderer::applySettings: apply scaling for height %u failed, target camera '%d'",
         {DisplayTypeDecUInt32{"surfaceHeight"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_applySettings_updateVerticalOffsetFailed,
         "CameraRenderer::applySettings: apply vertical offset failed, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_showSurface_operationFailed,
         "CameraRenderer::showSurface: the surface is not available, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_hideSurface_operationFailed,
         "CameraRenderer::hideSurface: the surface is not available, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_showSurface,
         "CameraRenderer::showSurface, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_hideSurface,
         "CameraRenderer::hideSurface, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::DefaultConfigImporter_tryParseConfigFile_tryCreateDefaultConfig,
         "DefaultConfigImporter::tryParseConfigFile: Try to create a default configuration"},

        {LogId::DefaultConfigImporter_tryParseConfigFile_failedCreateDefaultConfig,
         "DefaultConfigImporter::tryParseConfigFile: Create default configuration failed"},

        {LogId::DefaultConfigImporter_importCurrentConfig_parseConfigFailed,
         "DefaultConfigImporter::importCurrentConfig: parse configuration failed"},

        {LogId::DefaultConfigImporter_createDefaultCurrentConfig_generateDefaultConfigFailed,
         "DefaultConfigImporter::createDefaultCurrentConfig: generate default config failed"},

        {LogId::Synchronizer_runTask_Unsuccessful_task_result_Context,
         "Synchronizer::runTask: Unsuccessful task result. Context %s",
         {DisplayTypeString{64, "context"}}},

        {LogId::Synchronizer_runTask_Callback_is_empty_Context,
         "Synchronizer::runTask: Callback is empty. Context %s",
         {DisplayTypeString{64, "context"}}},

        {LogId::Synchronizer_notifyResult_Result_does_not_passed_checking,
         "Synchronizer::notifyResult: Result does not passed checking %s",
         {DisplayTypeString{64, "context"}}},

        {LogId::Synchronizer_notifyResult_No_predicate_checking_preformed,
         "Synchronizer::notifyResult: No predicate checking performed %s",
         {DisplayTypeString{64, "context"}}},

        {LogId::InternalConfigExporter_createDefaultEmConfigFile_failedParseDefaultConfig,
         "InternalConfigExporter::createDefaultEmConfigFile: "
         "Failed to parse default configuration"},

        {LogId::DefaultConfigImporter_tryParseConfigFile_failedParseDefaultConfig,
         "DefaultConfigImporter::tryParseConfigFile: Failed to parse default configuration"},

        {LogId::InternalConfigImporter_tryParseConfigFile_failedParseDefaultConfig,
         "InternalConfigImporter::tryParseConfigFile: Failed to parse default configuration"},

        {LogId::CameraErrorHandler_start_startMonitoring,
         "CameraErrorHandler::start: start monitoring, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraErrorHandler_stop_stopMonitoring,
         "CameraErrorHandler::stop: stop monitoring, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraErrorHandler_onErrorReceived_startCameraRecovering,
         "CameraErrorHandler::onErrorReceived: start camera recovering, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraErrorHandler_onQCarCamEvent_errorDispatcher_isnot_started,
         "CameraErrorHandler::onQCarCamEvent: error dispatcher is not started, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraErrorHandler_onErrorReceived_errorDispatcher_already_has_task,
         "CameraErrorHandler::onErrorReceived: error dispatcher already has task, target camera "
         "'%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraErrorHandler_onErrorReceived_maintenanceCtrlNull,
         "CameraErrorHandler::onErrorReceived: maintenance ctrl is null, target camera "
         "'%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraErrorHandler_recoverCamera_maintenanceCtrlNull,
         "CameraErrorHandler::recoverCamera: maintenance ctrl is null, target camera "
         "'%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::SurfaceErrorHandler_onErrorReceived_process_surfaceRecovering,
         "SurfaceErrorHandler::onErrorReceived: process surface recovering"},

        {LogId::SurfaceErrorHandler_onErrorReceived_process_surfaceRecovered,
         "SurfaceErrorHandler::onErrorReceived: process surface recovered"},

        {LogId::SurfaceErrorHandler_onErrorReceived_failed_to_recover_surfaces,
         "SurfaceErrorHandler::onErrorReceived: failed to recover surfaces"},

        {LogId::SurfaceManager_init_surfaces_already_initialized,
         "SurfaceManager::init: surfaces are already initialized"},

        {LogId::SurfaceManager_init_camera_type_is_CT_NOCAM,
         "SurfaceManager::init: camera type is CT_NOCAM"},

        {LogId::SurfaceManager_init_wrong_count_of_ordered_option_cameras,
         "SurfaceManager::init: wrong count of ordered option cameras, count - '%u'",
         {DisplayTypeDecUInt32("options cameras count")}},

        {LogId::SurfaceManager_recoverSurfaces_SurfaceFlinger_not_active,
         "SurfaceManager::recoverSurfaces: SurfaceFlinger is not active"},

        {LogId::SurfaceManager_recoverSurfaces_SurfaceComposerClient_not_connected,
         "SurfaceManager::recoverSurfaces: SurfaceComposerClient error - '%d'",
         {DisplayTypeDecInt32("error")}},

        {LogId::SurfaceManager_createSurface_wrong_surface_type,
         "SurfaceManager::createSurface: wrong surface type, surface type = '%u'",
         {DisplayTypeDecUInt8("surface type")}},

        {LogId::SurfaceManager_createSurface_surface_holder_is_nullptr,
         "SurfaceManager::createSurface: surface holder is nullptr, surface type = '%u'",
         {DisplayTypeDecUInt8("surface type")}},

        {LogId::SurfaceManager_createSurface_failed_to_create_surface,
         "SurfaceManager::createSurface: failed to create surface, surface type = '%u'",
         {DisplayTypeDecUInt8("surface type")}},

        {LogId::SurfaceManager_createSurface_surface_successfully_created,
         "SurfaceManager::createSurface: surface succesfully created, surface type = '%u'",
         {DisplayTypeDecUInt8("surface type")}},

        {LogId::SurfaceManager_getSurfaceHolder_surface_is_not_supported,
         "SurfaceManager::getSurfaceHolder: surface is not supported, surface type = '%u'",
         {DisplayTypeDecUInt8("surface type")}},

        {LogId::SurfaceManager_getCameraSurfaceHolder_wrong_target_camera,
         "SurfaceManager::getCameraSurfaceHolder: wrong target camera - '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::SurfaceHMIController_showHMISurface,
         "SurfaceHMIController::showHMISurface: ret = '%d'",
         {DisplayTypeBool{"status"}}},

        {LogId::SurfaceHMIController_hideHMISurface,
         "SurfaceHMIController::hideHMISurface: ret = '%d'",
         {DisplayTypeBool{"status"}}},

        {LogId::SurfaceHolder_hideSurface_surface_not_available,
         "SurfaceHolder::hideSurface: the surface '%s' is not available",
         {DisplayTypeString{32, "name"}}},

        {LogId::SurfaceHolder_showSurface_surface_not_available,
         "SurfaceHolder::showSurface: the surface '%s' is not available",
         {DisplayTypeString{32, "name"}}},

        {LogId::SurfaceHolder_hideSurface_operationFailed,
         "SurfaceHolder::hideSurface: hide operation failed for surface '%s'",
         {DisplayTypeString{32, "name"}}},

        {LogId::SurfaceHolder_showSurface_operationFailed,
         "SurfaceHolder::showSurface: show operation failed for surface '%s'",
         {DisplayTypeString{32, "name"}}},

        {LogId::SurfaceHolder_hideSurface,
         "SurfaceHolder::hideSurface: surface='%s'",
         {DisplayTypeString{32, "name"}}},

        {LogId::SurfaceHolder_showSurface,
         "SurfaceHolder::showSurface: surface='%s'",
         {DisplayTypeString{32, "name"}}},

        {LogId::SurfaceHolder_createSurface_surfaceAlreadyCreated,
         "SurfaceHolder::createSurface: Surface '%s' already created",
         {DisplayTypeString{32, "name"}}},

        {LogId::SurfaceHolder_createSurface_invalidDisplayResolution,
         "SurfaceHolder::createSurface: Invalid display resolution, Width = '%d', "
         "Height = '%d', Surface name = '%s'",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt32{"Height"},
          DisplayTypeString{32, "name"}}},

        {LogId::SurfaceHolder_createSurface_Surface_is_empty,
         "SurfaceHolder::createSurface: Surface '%s' is empty",
         {DisplayTypeString{32, "name"}}},

        {LogId::SurfaceHolder_createSurface_mSession_is_null,
         "SurfaceHolder::createSurface: mSession is null"},

        {LogId::SurfaceHolder_createSurface_failed_to_create_surface_control,
         "SurfaceHolder::init: failed to create surface '%s'",
         {DisplayTypeString{32, "name"}}},

        {LogId::StatesManager_obtainState_entering,
         "StatesManager::obtainState: state=%d",
         {DisplayTypeDecInt8{"state"}}},

        {LogId::StatesManager_obtainState_failed_to_obtain_state,
         "StatesManager::obtainState: failed to obtain state, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::StatesManager_obtainState_no_provider,
         "StatesManager::obtainState: no provider, target camera '%d'",
         {DisplayTypeDecInt8{"target camera"}}},

        {LogId::GeneralCameraStateProvider_createState_invalid_state,
         "GeneralCameraStateProvider::createState: invalid state '%u', target camera '%d'",
         {DisplayTypeDecUInt8{"state"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::StateMachine_enable_state_not_set,
         "StateMachine<%s>::enable: state not set",
         {DisplayTypeString{32, "context"}}},

        {LogId::StateMachine_disable_state_not_set,
         "StateMachine<%s>::disable: state not set",
         {DisplayTypeString{32, "context"}}},

        {LogId::StateMachine_setState_cant_obtain_state,
         "StateMachine<%s>::setState: can't obtain state %u",
         {DisplayTypeString{32, "context"}, DisplayTypeDecUInt8{"state"}}},

        {LogId::StateBase_transfer_no_transfer_mode_current_state,
         "StateBase::transfer: no transfer, mode=%u, current state=%u",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecUInt8{"state"}}},

        {LogId::StateBase_transfer_mode_current_state_target_state,
         "StateBase::transfer: caused by mode %u, current state=%u, target state=%u",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecUInt8{"currentState"},
          DisplayTypeDecUInt8{"targetState"}}},

        {LogId::StateBase_transfer_function_fails_mode_state,
         "StateBase::transfer: function fails, mode=%u, state=%u",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecUInt8{"state"}}},

        {LogId::StateBase_transfer_success, "StateBase::transfer: success"},

        {LogId::Common_wrapDispatchedDelegate_expired_delegate,
         "Common::wrapDispatchedDelegate: expired delegate"},

        {LogId::SubscriptionBase_ctor_dispatcher_is_nullptr,
         "%s::ctor: dispatcher is nullptr",
         {DisplayTypeString{32, "Subscription"}}},

        {LogId::SubscriptionBase_addSubscriber_Pointer_is_null,
         "%s::addSubscriber: Pointer to subscriber is null",
         {DisplayTypeString{32, "Subscription"}}},

        {LogId::SubscriptionBase_addSubscriber_RemoteBinder_is_null,
         "%s::addSubscriber: Remote binder is null",
         {DisplayTypeString{32, "Subscription"}}},

        {LogId::SubscriptionBase_addSubscriber_Subscriber_exists,
         "%s::addSubscriber: Ignoring subscriber '%d', as it is already registered",
         {DisplayTypeString{32, "Subscription"}, DisplayTypeDecInt32{"handle"}}},

        {LogId::SubscriptionBase_addSubscriber_no_dispatcher,
         "%s::addSubscriber: Pointer to dispatcher is null",
         {DisplayTypeString{32, "Subscription"}}},

        {LogId::SubscriptionBase_removeSubscriber_Pointer_is_null,
         "%s::removeSubscriber: Pointer to subscriber is null",
         {DisplayTypeString{32, "Subscription"}}},

        {LogId::SubscriptionBase_removeSubscriber_RemoteBinder_is_null,
         "%s::removeSubscriber: Remote binder is null",
         {DisplayTypeString{32, "Subscription"}}},

        {LogId::SubscriptionBase_removeSubscriber_Map_is_empty,
         "%s::removeSubscriber: The map is empty",
         {DisplayTypeString{32, "Subscription"}}},

        {LogId::SubscriptionBase_removeSubscriber_No_such_subscriber,
         "%s::removeSubscriber: Ignoring listener '%d', as it was not registered",
         {DisplayTypeString{32, "Subscription"}, DisplayTypeDecInt32{"handle"}}},

        {LogId::SubscriptionBase_notifySubscribers_no_dispatcher,
         "%s::notifySubscribers: Pointer to dispatcher is null",
         {DisplayTypeString{32, "Subscription"}}},

        {LogId::Dispatcher_CallbackIdOverflow,
         "Dispatcher::RunAsync: callback id counter overflow"},

        {LogId::CameraStatusSubscription_cameraEventToCameraStatus_DidntConvert,
         "CameraStatusSubscription::cameraEventToCameraStatus: didn't convert camera event "
         "'%d' to camera status",
         {DisplayTypeDecInt32{"value"}}},

        {LogId::CameraStatusSubscription_cameraEventToCameraStatus,
         "CameraStatusSubscription::cameraEventToCameraStatus: converted camera event '%d' "
         "to camera status '%d'",
         {DisplayTypeDecInt32{"cameraEvent"}, DisplayTypeDecInt32{"cameraStatus"}}},

        {LogId::CameraStatusSubscription_notificationWork,
         "CameraStatusSubscription::notificationLambda: notifying listener '%d' that "
         "cameraStatus = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"cameraStatus"}}},

        {LogId::CameraStatusSubscription_notificationWork_UnavailableCamera,
         "CameraStatusSubscription::notificationWork: Unavailable camera"},

        {LogId::TrgLockOutPopUpSubscription_onCameraDispalyNotification_view_changed,
         "TrgLockOutPopUpSubscription::onCameraDisplayNotification: DisplayView now is '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::TrgLockOutPopUpSubscription_checkTrgPopUpLockOutChanged_showTrg_changed,
         "TrgLockOutPopUpSubscription::checkTrgPopUpLockOutChange: New showTrgPopUpLockOut = '%d'",
         {DisplayTypeBool{"showTrg"}}},

        {LogId::TrgLockOutPopUpSubscription_onSpeed_isSpeedGreater_changed,
         "TrgLockOutPopUpSubscription::onSpeed: New isSpeedGreater = '%d'",
         {DisplayTypeBool{"isSpeedGreater"}}},

        {LogId::TrgLockOutPopUpSubscription_onTgwCameraDispStatChange_isTgwStatusSVC_changed,
         "TrgLockOutPopUpSubscription::onTGWDisplayStatus: New isTgwStatusSVC = '%d'",
         {DisplayTypeBool{"isTgwStatusSVC"}}},

        {LogId::DtcCodeProvider_createFailureMap,
         "DtcCodeProvider::createFailureMap: Failure map size mismatch"},

        {LogId::DTCSubscription_notificationWork,
         "DTCSubscription::onVideoInputStatusChanged: notifying listener '%d' that "
         "signalMissing = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeBool{"signalMissing"}}},

        {LogId::DTCSubscription_onVideoInputStatusChanged_UnavailableCamera,
         "DTCSubscription::onVideoInputStatusChanged: Unavailable camera"},

        {LogId::ServiceMoreCamsStsSubscription_notificationWork,
         "ServiceMoreCamsStsSubscription::notificationLambda: notifying listener '%d' that "
         "status = '%d' for camera = '%d' ",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"status"},
          DisplayTypeDecInt32{"camera"}}},

        {LogId::SettingSubscription_notificationWork_error_log,
         "SettingSubscription::onSettingSet: error log status '%d', "
         "Error occured while intializing log. Error setting value = '%d', "
         "Error onoff value = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"errorSettingValue"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_delay,
         "SettingSubscription::onDelaySettingSet: notifying listener '%d' that "
         "delaySetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"delaySetting"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_guideline,
         "SettingSubscription::onGuidelineSettingSet: notifying listener '%d' that "
         "guidelineSetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"guidelineSetting"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_static_guideline,
         "SettingSubscription::onGuidelineSettingSet: notifying listener '%d' that "
         "staticGuidelineSetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"guidelineSetting"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_static_chmslguideline,
         "SettingSubscription::onCHMSLGuidelineSettingSet: notifying listener '%d' that "
         "chmslGuidelineSetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"chmslGuidelin"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_static_centerline,
         "SettingSubscription::onCenterlineSettingSet: notifying listener '%d' that "
         "CenterlineSetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"centerlineSetting"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_virtual_wall,
         "SettingSubscription::onVirtualWallSet: notifying listener '%d' that "
         "virtualWallSetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"virtualWallSetting"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_SVC_Guidelines,
         "SettingSubscription::onSVCGuidelinesSet: notifying listener '%d' that "
         "SVCGuidelinesSetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"SVCGuidelinesSetting"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_SVC_Delay,
         "SettingSubscription::onSVCDelaySet: notifying listener '%d' that "
         "SVCDelaySetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"SVCDelaySetting"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_Fwrd_Cam_Guidelines,
         "SettingSubscription::onFwrdCamGuidelinesSet: notifying listener '%d' that "
         "FwrdCamGuidelinesSetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"FwrdCamGuidelinesSetting"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_notificationWork_swing_doors,
         "SettingSubscription::onSwingDoorsSet: notifying listener '%d' that "
         "SwingDoorsSetting = '%d', onoff = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"SwingDoorsSetting"},
          DisplayTypeBool{"onoff"}}},

        {LogId::SettingSubscription_onSettingChanged,
         "SettingSubscription::onSettingChanged: setting type '%d'",
         {DisplayTypeDecInt32{"settingType"}}},

        {LogId::SettingSubscription_onSettingChanged_new_value,
         "SettingSubscription::onSettingChanged: setting type '%d', setting value '%u'",
         {DisplayTypeDecInt32{"settingType"}, DisplayTypeDecUInt8{"settingValue"}}},

        {LogId::GuidelinesLVDSHandler_onDynamicGridSts_new_value,
         "GuidelinesLVDSHandler::onDynamicGridSts: setting value '%u', old value = '%u'",
         {DisplayTypeDecInt32{"newValue"}, DisplayTypeDecInt32{"oldValue"}}},

        {LogId::GuidelinesLVDSHandler_onStaticGridSts_new_value,
         "GuidelinesLVDSHandler::onStaticGridSts: setting value '%d', old value = '%u'",
         {DisplayTypeDecInt32{"settingValue"}, DisplayTypeDecInt32{"oldValue"}}},

        {LogId::VcpuSettingHandlerWithCommunication_onPowerStateChanged_status,
         "VcpuSettingHandlerWithCommunication::onPowerStateChanged new status = %d settingType "
         "= %d",
         {DisplayTypeBool{"isActive"}, DisplayTypeDecInt32{"settingType"}}},

        {LogId::VcpuSettingHandlerWithCommunication_onData_event,
         "VcpuSettingHandlerWithCommunication::onData triggered settingType "
         "= %d",
         {DisplayTypeDecInt32{"settingType"}}},

        {LogId::VcpuSettingHandlerWithCommunication_onData_with_payload,
         "VcpuSettingHandlerWithCommunication::onData with payload, setting type is "
         "= %d",
         {DisplayTypeDecInt32{"settingType"}}},

        {LogId::VcpuSettingHandlerWithCommunication_onData_status,
         "VcpuSettingHandlerWithCommunication::onData status is "
         "= %d",
         {DisplayTypeDecUInt8{"status"}}},

        {LogId::VcpuSettingHandlerWithCommunication_setValue_value_setted,
         "VcpuSettingHandlerWithCommunication::setValue value setted, setting type is "
         "= %d",
         {DisplayTypeDecInt32{"settingType"}}},

        {LogId::VcpuSettingHandlerWithCommunication_setValue_gridlineSender_triggered,
         "VcpuSettingHandlerWithCommunication::setValue gridlineSender triggered, setting type is "
         "= %d",
         {DisplayTypeDecInt32{"settingType"}}},

        {LogId::VcpuSettingHandlerWithCommunication_setValue_timeout_expired,
         "VcpuSettingHandlerWithCommunication::setValue timeout expired, setting type is "
         "= %d",
         {DisplayTypeDecInt32{"settingType"}}},

        {LogId::HatchStatusSubscription_onHatchStatusChanged_notificationWork,
         "HatchStatusSubscription::onHatchStatusChanged: notifying listener '%d' that "
         "isHatchOpened = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeBool{"isHatchOpened"}}},

        {LogId::ReverseGearStatusSubscription_getRegistrationWork,
         "ReverseGearStatusSubscription::getRegistrationWork: reverse gear status = '%d'",
         {DisplayTypeDecInt32{"status"}}},

        {LogId::ReverseGearStatusSubscription_onReverseGearStatusChanged_notificationWork,
         "ReverseGearStatusSubscription::onReverseGearStatusChanged: notifying listener '%d' that "
         "reverse gear status = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"status"}}},

        {LogId::ShiftLeverPositionSubscription_getRegistrationWork,
         "ShiftLeverPositionSubscription::getRegistrationWork: shift lever position status = '%d'",
         {DisplayTypeDecInt32{"status"}}},

        {LogId::ShiftLeverPositionSubscription_getRegistrationWork_notificationWork_is_completed,
         "ShiftLeverPositionSubscription::getRegistrationWork: listener '%d' was notified "
         "that shift lever position status = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"status"}}},

        {LogId::
             ShiftLeverPositionSubscription_onShiftLeverPositionChanged_notificationWork_is_started,
         "ShiftLeverPositionSubscription::onShiftLeverPositionChanged: start notifying listeners, "
         "shift lever position status = '%d'",
         {DisplayTypeDecInt32{"status"}}},

        {LogId::
             ShiftLeverPositionSubscription_onShiftLeverPositionChanged_notificationWork_is_completed,
         "ShiftLeverPositionSubscription::onShiftLeverPositionChanged: listener '%d' was notified "
         "that shift lever position status = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"status"}}},

        {LogId::TRSCStatusSubscription_getRegistrationWork,
         "TRSCStatusSubscription::getRegistrationWork: TRSC status = '%d'",
         {DisplayTypeDecInt32{"status"}}},

        {LogId::TRSCStatusSubscription_onTrscStatusChanged_notificationWork,
         "TRSCStatusSubscription::onTrscStatusChanged: notifying listener '%d' that "
         "TRSC status = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"status"}}},

        {LogId::THAStatusSubscription_getRegistrationWork,
         "THAStatusSubscription::getRegistrationWork: THAStatus = '%d'",
         {DisplayTypeDecInt32{"THAStatus"}}},

        {LogId::THAStatusSubscription_onTHAStatusChanged_notificationWork,
         "THAStatusSubscription::onTHAStatusChanged: notifying listener '%d' that "
         "THA status = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"status"}}},

        {LogId::GearEngagedStatusSubscription_onGearEngagedStatusChanged,
         "GearEngagedStatusSubscription::onGearEngagedStatusChanged: notifying listener '%d' that "
         "GearEngaged status = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"status"}}},

        {LogId::GearEngagedStatusSubscription_getRegistrationWork,
         "GearEngagedStatusSubscription::getRegistrationWork: gear engaged status = '%d'",
         {DisplayTypeDecInt32{"status"}}},

        {LogId::GridlineSender_onSettingChanged_invalid_setting_type,
         "GridlineSender::onSettingChanged: invalid setting type '%d'",
         {DisplayTypeDecUInt8{"settingType"}}},

        {LogId::GridlineSender_onSettingChanged,
         "GridlineSender_onSettingChanged: setting type '%u', value '%u'",
         {DisplayTypeDecUInt32{"settingType"}, DisplayTypeDecUInt32{"settingValue"}}},

        {LogId::TouchControlSubscription_onRoleChanged, "TouchControlSubscription::onRoleChanged"},

        {LogId::TouchControlSubscription_notificationWork,
         "TouchControlSubscription::onRoleChanged: notifying listener '%d'",
         {DisplayTypeDecInt32{"handle"}}},

        {LogId::CameraRoleSubscription_onRoleChanged, "CameraRoleSubscription::onRoleChanged"},

        {LogId::CameraRoleSubscription_notificationWork,
         "CameraRoleSubscription::notificationWork: notifying listener '%d'",
         {DisplayTypeDecInt32{"handle"}}},

        {LogId::DynamicGridStatusSubscription_notificationWork,
         "DynamicGridStatusSubscription::onDynamicGridSts: DynamicGridStatus = '%u'",
         {DisplayTypeDecUInt8{"GridSts"}}},

        {LogId::StaticGridStatusSubscription_notificationWork,
         "StaticGridStatusSubscription::onStaticGridSts: StaticGridStatus = '%u'",
         {DisplayTypeDecUInt8{"GridSts"}}},

        {LogId::OptionalCameraButtonPressSubscription_notificationWork,
         "OptionalCameraButtonPressSubscription::onCameraDisplayNotification: "
         "OptionalCameraButtonPress = '%u'",
         {DisplayTypeDecUInt8{"cameraButton"}}},

        {LogId::CameraService_activate, "CameraService::activate"},

        {LogId::CameraService_activate_UnavailableCamera,
         "CameraService::activate: Unavailable camera"},

        {LogId::CameraService_start,
         "CameraService::start: %d",
         {DisplayTypeDecInt8{"camera view"}}},

        {LogId::CameraService_start_started, "CameraService::start: Started"},

        {LogId::CameraService_start_manual_mode_is_not_available,
         "CameraService::start: Manual mode is not available"},

        {LogId::CameraService_stop_manual_mode_is_not_available,
         "CameraService::stop: Manual mode is not available"},

        {LogId::CameraService_start_failed_to_start, "CameraService::start: Failed to start"},

        {LogId::CameraService_stop, "CameraService::stop"},

        {LogId::CameraService_stopped, "CameraService::stop: stopped"},

        {LogId::CameraService_stop_failed, "CameraService::stop: Failed"},

        {LogId::CameraService_getCameraType, "CameraService::getCameraType"},

        {LogId::CameraService_getCameraType_Cant_return_camera_type_aidl_return_is_null,
         "CameraService::getCameraType: Cant return camera type aidl return is null"},

        {LogId::CameraService_getCameraType_Returning_camera_type,
         "CameraService::getCameraType: Returning camera type %u",
         {DisplayTypeDecUInt32{"status"}}},

        {LogId::CameraService_getSurface, "CameraService::getSurface"},

        {LogId::CameraService_getSurface_HMI_surface_holder_is_null,
         "CameraService::getSurface: HMI surface holder is null"},

        {LogId::CameraService_getSurface_Cant_return_Surface_aidl_return_is_null,
         "CameraService::getSurface: Cant return Surface aidl return is null"},

        {LogId::CameraService_getSurface_Cant_return_Surface_surface_is_null,
         "CameraService::getSurface Cant return Surface surface is null"},

        {LogId::CameraService_getHatchOpenedStatus_aidl_return_is_null,
         "CameraService::getHatchOpenedStatus: aidl return is null"},

        {LogId::CameraService_getHatchOpenedStatus,
         "CameraService::getHatchOpenedStatus: Status: %d",
         {DisplayTypeBool{"hatch opened status"}}},

        {LogId::CameraService_isAllCamerasClosed, "CameraService::isAllCamerasClosed"},

        {LogId::CameraService_isAllCamerasClosed_aidl_return_is_null,
         "CameraService::isAllCamerasClosed: aidl return is null"},

        {LogId::CameraService_isAllCamerasClosed_Returning_camera_closed_status,
         "CameraService::isAllCamerasClosed: Returning camera closed status %d",
         {DisplayTypeBool{"_aidl_return"}}},

        {LogId::CameraService_getDelaySetting, "CameraService::getDelaySetting"},

        {LogId::CameraService_getDelaySetting_aidl_return_is_null,
         "CameraService::getDelaySetting: aidl return is null"},

        {LogId::CameraService_getDelaySetting_Returning_delay_setting,
         "CameraService::getDelaySetting: Returning delay setting %d",
         {DisplayTypeBool{"_aidl_return"}}},

        {LogId::CameraService_setDelaySetting,
         "CameraService::setDelaySetting: setDelaySetting, onoff is '%d'",
         {DisplayTypeBool{"onoff"}}},

        {LogId::CameraService_setDelaySetting_aidl_return_is_null,
         "CameraService::setDelaySetting: aidl return is null"},

        {LogId::CameraService_getGuidelineSetting, "CameraService::getGuidelineSetting"},

        {LogId::CameraService_getGuidelineSetting_Cant_return_guideline_setting_aidl_return_is_null,
         "CameraService::getGuidelineSetting: Cant return guideline setting aidl return is "
         "null"},

        {LogId::CameraService_getGuidelineSetting_Returning_guideline_setting,
         "CameraService::getGuidelineSetting: Returning guideline setting '%d'",
         {DisplayTypeBool{"_aidl_return"}}},

        {LogId::CameraService_setGuidelineSetting,
         "CameraService::setGuidelineSetting: setGuidelineSetting, onoff is '%d'",
         {DisplayTypeBool{"onoff"}}},

        {LogId::CameraService_setGuidelineSetting_aidl_return_is_null,
         "CameraService::setGuidelineSetting: aidl return is null"},

        {LogId::CameraService_addSettingsListener, "CameraService::addSettingsListener"},

        {LogId::CameraService_removeSettingsListener, "CameraService::removeSettingsListener"},

        {LogId::CameraService_addCameraStatusListener, "CameraService::addCameraStatusListener"},

        {LogId::CameraService_removeCameraStatusListener,
         "CameraService::removeCameraStatusListener"},

        {LogId::CameraService_addDTCListener, "CameraService::addDTCListener"},

        {LogId::CameraService_removeDTCListener, "CameraService::removeDTCListener"},

        {LogId::CameraService_addTrgLockOutPopUpListener,
         "CameraService::addTrgLockOutPopUpListener"},

        {LogId::CameraService_removeTrgLockOutPopUpListener,
         "CameraService::removeTrgLockOutPopUpListener"},

        {LogId::CameraService_addDynamicGridStatusListener,
         "CameraService::addDynamicGridStatusListener"},

        {LogId::CameraService_removeDynamicGridStatusListener,
         "CameraService::removeDynamicGridStatusListener"},

        {LogId::CameraService_addStaticGridStatusListener,
         "CameraService::addStaticGridStatusListener"},

        {LogId::CameraService_removeStaticGridStatusListener,
         "CameraService::removeStaticGridStatusListener"},

        {LogId::CameraService_enableEngineeringMode, "CameraService::enableEngineeringMode"},

        {LogId::CameraService_enableEngineeringMode_Service_did_not_activate,
         "CameraService::enableEngineeringMode Service did not activate"},

        {LogId::CameraService_enableEngineeringMode_aidl_return_is_null,
         "CameraService::enableEngineeringMode aidl return is null"},

        {LogId::CameraService_enableEngineeringMode_EngMode_enabled,
         "CameraService::enableEngineeringMode EngMode enabled"},

        {LogId::CameraService_disableEngineeringMode, "CameraService::disableEngineeringMode"},

        {LogId::CameraService_disableEngineeringMode_aidl_return_is_null,
         "CameraService::disableEngineeringMode: aidl return is null"},

        {LogId::CameraService_getEngineeringMode, "CameraService::getEngineeringMode"},

        {LogId::CameraService_getEngineeringMode_aidl_return_is_null,
         "CameraService::getEngineeringMode: aidl return is null"},

        {LogId::CameraService_getCameraIconManager_aidl_return_is_null,
         "CameraService::getCameraIconManager: aidl return is null"},

        {LogId::CameraService_getCameraIconManager, "CameraService::getCameraIconManager"},

        {LogId::CameraService_getTouchEventManager_aidl_return_is_null,
         "CameraService::getTouchEventManager: aidl return is null"},

        {LogId::CameraService_getTouchEventManager, "CameraService::getTouchEventManager"},

        {LogId::CameraService_getParkingAssistanceManager,
         "CameraService::getParkingAssistanceManager"},

        {LogId::CameraService_getParkingAssistanceManager_aidl_return_is_null,
         "CameraService::getParkingAssistanceManager: aidl return is null"},

        {LogId::CameraService_getZoomManager, "CameraService::getZoomManager"},

        {LogId::CameraService_getZoomManager_aidl_return_is_null,
         "CameraService::getZoomManager: aidl return is null"},

        {LogId::CameraService_addTouchControlListener, "CameraService::addTouchControlListener"},

        {LogId::CameraService_removeTouchControlListener,
         "CameraService::removeTouchControlListener"},

        {LogId::CameraService_addSwitchCameraRoleSubscription,
         "CameraService::addSwitchCameraRoleSubscription"},

        {LogId::CameraService_removeSwitchCameraRoleSubscription,
         "CameraService::removeSwitchCameraRoleSubscription"},

        {LogId::CameraService_getTouchControlStatusProvider_aidl_return_is_null,
         "CameraService::getTouchControlStatusProvider: aidl return is null"},

        {LogId::CameraService_getTouchControlStatusProvider_Returning_touch_control_status,
         "CameraService::getTouchControlStatusProvider: Returning touch control status '%d'",
         {DisplayTypeBool{"status"}}},

        {LogId::CameraService_getCameraRoleStatusProvider_aidl_return_is_null,
         "CameraService::getCameraRoleStatusProvider: aidl return is null"},

        {LogId::CameraService_getCameraRoleStatusProvider_Returning_touch_control_status,
         "CameraService::getCameraRoleStatusProvider: Returning touch control status '%d'",
         {DisplayTypeBool{"status"}}},

        {LogId::CameraService_addDisplayViewListener, "CameraService::addDisplayViewListener"},

        {LogId::CameraService_addDisplayViewListener_Display_view_notifications_are_not_supported,
         "CameraService::addDisplayViewListener: Display view notifications are not supported"},

        {LogId::CameraService_removeDisplayViewListener,
         "CameraService::removeDisplayViewListener"},

        {LogId::
             CameraService_removeDisplayViewListener_Display_view_notifications_are_not_supported,
         "CameraService::removeDisplayViewListener: Display view notifications are not "
         "supported"},

        {LogId::CameraService_moreCamsRequestStatus,
         "CameraService::moreCamsRequestStatus: status = %u received",
         {DisplayTypeDecUInt8{"status"}}},

        {LogId::CameraService_moreCamsRequestStatus_failed_to_send_status,
         "LogId::CameraService::moreCamsRequestStatus: failed to send moreCams status to VCPU"},

        {LogId::CameraService_moreCamsRequestStatus_not_supported,
         "LogId::CameraService::moreCamsRequestStatus: is not supported"},

        {LogId::CameraService_addMoreCamsStsListener, "CameraService::addMoreCamsStsListener"},

        {LogId::CameraService_addMoreCamsStsListener_MoreCamsSts_notifications_are_not_supported,
         "CameraService::addMoreCamsStsListener: MoreCamsSts notifications are not supported"},

        {LogId::CameraService_removeMoreCamsStsListener,
         "CameraService::removeMoreCamsStsListener"},

        {LogId::CameraService_removeMoreCamsStsListener_MoreCamsSts_notifications_are_not_supported,
         "CameraService::removeMoreCamsStsListener: MoreCamsSts notifications are not "
         "supported"},

        {LogId::CameraService_addOptionalCameraButtonPressListener,
         "CameraService::addOptionalCameraButtonPressListener"},

        {LogId::
             CameraService_addOptionalCameraButtonPressListener_OptionalCameraButtonPress_notifications_are_not_supported,
         "CameraService::addOptionalCameraButtonPressListener: OptionalCameraButtonPress "
         "notifications are not supported"},

        {LogId::CameraService_removeOptionalCameraButtonPressListener,
         "CameraService::removeOptionalCameraButtonPressListener"},

        {LogId::
             CameraService_removeOptionalCameraButtonPressListener_OptionalCameraButtonPress_notifications_are_not_supported,
         "CameraService::removeOptionalCameraButtonPressListener: OptionalCameraButtonPress "
         "notifications are not "
         "supported"},

        {LogId::CameraService_isEngineeringMode_aidl_return_is_null,
         "CameraService::isEngineeringMode: aidl return is null"},

        {LogId::CameraService_isEngineeringMode,
         "CameraService::isEngineeringMode: enabled: '%d'",
         {DisplayTypeBool{"mEMEnabled"}}},

        {LogId::CameraService_getVideoInputStatus, "CameraService::getVideoInputStatus"},

        {LogId::CameraService_getVideoInputStatus_aidl_return_is_null,
         "CameraService::getVideoInputStatus: aidl return is null"},

        {LogId::CameraService_getDiagnostic_aidl_return_is_null,
         "CameraService::getDiagnostic: aidl return is null"},

        {LogId::CameraService_addHatchStatusListener_Adding_listener,
         "CameraService::addHatchStatusListener: adding a listener"},

        {LogId::CameraService_removeHatchStatusListener_Removing_listener,
         "CameraService::removeHatchStatusListener: removing a listener"},

        {LogId::CameraService_getSettingManager,
         "CameraService::getSettingManager: getSettingManager"},

        {LogId::CameraService_getSettingManager_aidl_return_is_null,
         "CameraService::getSettingManager: aidl return is null"},

        {LogId::CameraService_isVehicleConfigurationMatch,
         "CameraService::isVehicleConfigurationMatch: isVehicleConfigurationMatch"},

        {LogId::CameraService_isVehicleConfigurationMatch_aidl_return_is_null,
         "CameraService::isVehicleConfigurationMatch: aidl return is null"},

        {LogId::CameraService_isVehicleConfigurationMatch_Returning_vehicle_config_status,
         "CameraService::isVehicleConfigurationMatch: Returning vehicle configuration status "
         "'%d'",
         {DisplayTypeBool{"_aidl_return"}}},

        {LogId::CameraService_getParkingAssistanceManager_PAM_is_not_supported,
         "CameraService::getParkingAssistanceManager: parking assistance is not supported"},

        {LogId::CameraService_getICameraOptionsManager,
         "CameraService::getICameraOptionsManager: requested getICameraOptionsManager"},

        {LogId::CameraService_getICameraOptionsManager_aidl_return_is_null,
         "CameraService::getICameraOptionsManager: aidl return is null"},

        {LogId::CameraService_getICameraOptionsManager_camera_options_are_not_supported,
         "CameraService::getICameraOptionsManager: camera options are not supported"},

        {LogId::CameraService_addShiftLeverPositionListener_Adding_listener,
         "CameraService::addShiftLeverPositionListener: adding listener"},

        {LogId::CameraService_removeShiftLeverPositionListener_Removing_listener,
         "CameraService::removeShiftLeverPositionListener: removing listener"},

        {LogId::CameraService_addTRSCStatusListener_Adding_listener,
         "CameraService::addTRSCStatusListener: adding listener"},

        {LogId::CameraService_removeTRSCStatusListener_Removing_listener,
         "CameraService::removeTRSCStatusListener: removing listener"},

        {LogId::CameraService_addTHAStatusListener_Adding_listener,
         "CameraService::addTHAStatusListener: adding listener"},

        {LogId::CameraService_removeTHAStatusListener_Removing_listener,
         "CameraService::removeTHAStatusListener: removing listener"},

        {LogId::CameraService_addGearEngagedStatusListener_Adding_listener,
         "CameraService::addGearEngagedStatusListener: adding listener"},

        {LogId::CameraService_removeGearEngagedStatusListener_Removing_listener,
         "CameraService::removeGearEngagedStatusListener: removing listener"},

        {LogId::CameraService_addReverseGearStatusListener_Adding_listener,
         "CameraService::addReverseGearStatusListener: adding listener"},

        {LogId::CameraService_removeReverseGearStatusListener_Removing_listener,
         "CameraService::removeReverseGearStatusListener: removing listener"},

        {LogId::CameraService_getDisplayView, "CameraService::getDisplayView"},

        {LogId::CameraService_getDisplayView_Cant_return_display_view_aidl_return_is_null,
         "CameraService::getDisplayView: Cant return display view aidl return is null"},

        {LogId::CameraService_getDisplayView_Returning_display_view,
         "CameraService::getDisplayView: Returning display view %u",
         {DisplayTypeDecUInt32{"view"}}},

        {LogId::CameraService_getDisplayView_displayViewHandler_is_null,
         "CameraService::getDisplayView: displayViewHandler is null"},

        {LogId::CameraOptionsManager_getCameraOptions_call,
         "CameraOptionsManager::getCameraOptions call"},

        {LogId::CameraOptionsManager_getCameraOptions_aidl_return_is_null,
         "CameraOptionsManager::getCameraOptions: aidl return is null"},

        {LogId::CameraOptionsManager_getCameraOptions_returned_camera_options,
         "CameraOptionsManager::getCameraOptions: returned camera options: '%s'",
         {DisplayTypeString{250, "_aidl_return"}}},

        {LogId::INCD_createNCD_current_carline,
         "INCD::createNCD: INCD_createNCD current carline '%d'",
         {DisplayTypeDecInt32{"carline"}}},

        {LogId::NCDFacadeBuilder_wrong_carline,
         "NCDFacadeBuilder::build: NCDFacade not created, wrong carline '%d'",
         {DisplayTypeDecInt32{"carline"}}},

        {LogId::NCDFacade_init_autoactivation, "NCDFacade::init: Autoactivation"},

        {LogId::NCDFacade_registerService, "NCDFacade::registerService"},

        {LogId::NCDFacade_registerService_Service_registration_status,
         "NCDFacade::registerService: Service registration status '%d'",
         {DisplayTypeDecInt32{"status"}}},

        {LogId::NCDFacade_registerService_Service_was_successfully_registered_in_ServiceManager,
         "NCDFacade::registerService: Service was successfully registered in ServiceManager"},

        {LogId::NCDFacade_registerService_Registration_in_ServiceManager_failed,
         "NCDFacade::registerService: Registration in ServiceManager failed"},

        {LogId::BaseFacade_addCameraEventListener_start,
         "BaseFacade addCameraEventListener : '%s' start",
         {DisplayTypeString{150, "Listener Name"}}},

        {LogId::BaseFacade_addCameraEventListener_stop,
         "BaseFacade addCameraEventListener : '%s' stop",
         {DisplayTypeString{150, "Listener Name"}}},

        {LogId::CameraVehicleConfigReader_getByte_Reader_is_unusable,
         "CameraVehicleConfigReader::getByte: Reader is unusable"},

        {LogId::CameraVehicleConfigReader_getInt_Reader_is_unusable,
         "CameraVehicleConfigReader::getInt: Reader is unusable"},

        {LogId::CameraVehicleConfigReader_getString_Reader_is_unusable,
         "CameraVehicleConfigReader::getString: Reader is unusable"},

        {LogId::CameraVehicleConfigReader_getByteArray_Reader_is_unusable,
         "CameraVehicleConfigReader::getByteArray: Reader is unusable"},

        {LogId::CameraVehicleConfigReader_getValueSizeInBytes_Reader_is_unusable,
         "CameraVehicleConfigReader::getValueSizeInBytes: Reader is unusable"},

        {LogId::CameraVehicleConfigReader_getAllKeys_Reader_is_unusable,
         "CameraVehicleConfigReader::getAllKeys: Reader is unusable"},

        {LogId::CarLineDetector_getCarLineType_VehicleLineID_is_,
         "CarLineDetector::getCarLineType: VehicleLineID is '%d'",
         {DisplayTypeDecUInt8{"id"}}},

        {LogId::CarLineDetector_vehicleLineIDToCarLineType_CarlineType_not_found,
         "CarLineDetector::vehicleLineIDToCarLineType: CarlineType not found"},

        {LogId::CarLineDetector_vehicleLineIDTruckToCarLineType_CarlineType_not_found,
         "CarLineDetector::vehicleLineIDTruckToCarLineType: CarlineType not found"},

        {LogId::CarLineDetector_meVehicleLineIDTruckToCarLineType_D2CarLine_set,
         "CarLineDetector::meVehicleLineIDTruckToCarLineType:D2 carline detected"},

        {LogId::CpuComProxy_ICpuCom_interface_is_null,
         "CpuComProxy::ctor: ICpuCom interface is null"},

        {LogId::CameraIconManager_notificationWork,
         "CameraIconManager::notificationWork: handle = '%d', cameraIconStatus = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"cameraIconStatus"}}},

        {LogId::CameraIconManager_addCameraIconStatusListener,
         "CameraIconManager::addCameraIconStatusListener:"},

        {LogId::CameraIconManager_removeCameraIconStatusListener,
         "CameraIconManager::removeCameraIconStatusListener:"},

        {LogId::CameraIconManager_onCameraIconStatusChange,
         "CameraIconManager::onCameraIconStatusChange: cameraIconStatus = '%d'",
         {DisplayTypeDecInt32{"cameraIconStatus"}}},

        {LogId::CameraIconManager_getRegistrationWork,
         "CameraIconManager::getRegistrationWork: cameraIconStatus = '%d'",
         {DisplayTypeDecInt32{"cameraIconStatus"}}},

        {LogId::CameraDisplayViewHandler_process_camera_display_view_notification,
         "CameraDisplayViewHandler::process: process camera display view notification"},

        {LogId::CameraDisplayViewHandler_process_Data_size_is_wrong,
         "CameraDisplayViewHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::CameraDisplayViewHandler_process_camera_display_view_convertation_failed,
         "CameraDisplayViewHandler::process: process camera display view convertation failed"},

        {LogId::CameraDisplayViewHandler_process_camera_display_view_validation_failed,
         "CameraDisplayViewHandler::process: process camera display view validation failed"},

        {LogId::TrailerDisplayViewHandler_process_trailer_display_view_notification,
         "TrailerDisplayViewHandler::process: process trailer display view notification"},

        {LogId::TrailerDisplayViewHandler_process_Data_size_is_wrong,
         "TrailerDisplayViewHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::TrailerDisplayViewHandler_process_trailer_display_view_convertation_failed,
         "TrailerDisplayViewHandler::process: process trailer display view convertation "
         "failed"},

        {LogId::TrailerDisplayViewHandler_process_trailer_display_view_validation_failed,
         "TrailerDisplayViewHandler::process: process trailer display view validation failed"},

        {LogId::TrailerDisplayViewDataValidator_validateTrailerInfo_invalid_trailer_info,
         "TrailerDisplayViewDataValidator::validateTrailerInfo: invalid trailer info %u",
         {DisplayTypeDecUInt8{"trailer info"}}},

        {LogId::
             TrailerDisplayViewDataValidator_validateTrailerDisplayView_invalid_trailer_display_view,
         "TrailerDisplayViewDataValidator::validateTrailerDisplayView:  invalid trailer "
         "display "
         "view %u",
         {DisplayTypeDecUInt8{"display view"}}},

        {LogId::
             TrailerDisplayViewDataValidator_validateTrailerImageDefeat_invalid_trailer_image_defeat,
         "TrailerDisplayViewDataValidator::validateTrailerImageDefeat:  invalid trailer image "
         "defeat %u",
         {DisplayTypeDecUInt8{"image defeat"}}},

        {LogId::TrailerDisplayViewDataValidator_validateTrailerMoreCams_invalid_trailer_more_cams,
         "TrailerDisplayViewDataValidatorr::validateTrailerMoreCams: invalid trailer more cams "
         "%u",
         {DisplayTypeDecUInt8{"more cams"}}},

        {LogId::
             CameraDisplayViewDataValidator_validateCameraDisplayView_invalid_camera_display_view,
         "CameraDisplayViewDataValidator::validateCameraDisplayView:  invalid camera display "
         "view "
         "%u",
         {DisplayTypeDecUInt8{"display view"}}},

        {LogId::CameraDisplayViewDataValidator_validateImageDefeat_invalid_image_defeat,
         "CameraDisplayViewDataValidator::validateImageDefeat:  invalid  image defeat %u",
         {DisplayTypeDecUInt8{"image defeat"}}},

        {LogId::CameraDisplayViewDataValidator_validateImageMoreCams_invalid_image_more_cams,
         "CameraDisplayViewDataValidator::validateImageMoreCams: invalid image more cams %u",
         {DisplayTypeDecUInt8{"more cams"}}},

        {LogId::CameraDisplayViewDataValidator_validateAuxCam_invalid_aux_cam,
         "CameraDisplayViewDataValidator::validateAuxCam: invalid aux cam %u",
         {DisplayTypeDecUInt8{"aux cam"}}},

        {LogId::CpuComClient_onReceiveCommand_UnknownCommand,
         "CpuComClient::onReceiveCommand: unknown command '%04X'",
         {DisplayTypeHexUInt16{"cmd"}}},

        {LogId::CpuComClient_onReceiveCommand_DispatcherIsNullptr,
         "CpuComClient::onReceiveCommand: dispatcher is nullptr"},

        {LogId::CpuComClient_onError_FailedToSendCommand,
         "CpuComClient::onError: Failed to send command '%04X'",
         {DisplayTypeHexUInt16{"cmd"}}},

        {LogId::CpuComClient_sendRequests_ClientIsntActivated,
         "CpuComClient::sendRequests: failed - CpuComClient is not activated"},

        {LogId::CpuComClient_CannotActivate,
         "CpuComClient::activate: Can't activate: already activated or there are no handlers"},

        {LogId::CpuComClient_activate_SubscribingForNotification,
         "CpuComClient::activate: subscribing for notification '%04X'",
         {DisplayTypeHexUInt16{"cmd"}}},

        {LogId::CpuComClient_CpuComClient_DispatcherCreationFailed,
         "CpuComClient::activate: dispatcher creation failed"},

        {LogId::CpuComClient_sendRequests_SendingRequest,
         "CpuComClient::sendRequests: Sending request '%04X'",
         {DisplayTypeHexUInt16{"cmd"}}},

        {LogId::CpuComHandlerBase_process_payload_size_is_wrong,
         "CpuComHandlerBase::process: payload size for '%04X' notification is wrong. "
         "Expected size >= %u, real size = %u",
         {DisplayTypeHexUInt16{"notification"}, DisplayTypeDecUInt32{"expectedPayloadMinSize"},
          DisplayTypeDecUInt32{"realPayloadSize"}}},

        {LogId::VcpuAutomaticEventHandler_onSpeed_Update,
         "VcpuAutomaticEventHandler::onSpeed: New speed '%u'",
         {DisplayTypeDecUInt16{"speed"}}},

        {LogId::VcpuAutomaticEventHandler_onShiftLeverPosition_Update,
         "VcpuAutomaticEventHandler::onShiftLeverPosition: New status '%X'",
         {DisplayTypeHexUInt8{"status"}}},

        {LogId::VcpuAutomaticEventHandler_onShiftLeverPosition_cameraNotDetected,
         "VcpuAutomaticEventHandler::onShiftLeverPosition: Camera not detected"},

        {LogId::VcpuAutomaticEventHandler_processChattering_Wait_for_stop_timeout,
         "VcpuAutomaticEventHandler::processChattering: Wait for stop timeout"},

        {LogId::VcpuAutomaticEventHandler_processChattering_chattering_actor_is_null,
         "VcpuAutomaticEventHandler::processChattering: chattering actor is null"},

        {LogId::VcpuAutomaticEventHandler_disableReverseActor_reverse_actor_is_null,
         "VcpuAutomaticEventHandler::disableReverseActor reverse actor is null"},

        {LogId::VcpuAutomaticEventHandler_enableReverseActorDelay_reverse_actor_is_null,
         "VcpuAutomaticEventHandler::enableReverseActorDelay: reverse actor is null"},

        {LogId::VcpuAutomaticEventHandler_disableChatteringActorDelay_chattering_actor_is_null,
         "VcpuAutomaticEventHandler::disableChatteringActorDelay: chattering actor is null"},

        {LogId::VcpuAutomaticEventHandler_processChattering_failed_to_start_chattering,
         "VcpuAutomaticEventHandler::processChattering: failed to start chattering"},

        {LogId::VcpuAutomaticEventHandler_disableReverseActor_failed_to_stop_camera,
         "VcpuAutomaticEventHandler::disableReverseActor: failed to stop camera"},

        {LogId::VcpuAutomaticEventHandler_enableReverseActorDelay_Starting_camera_by_timeout,
         "VcpuAutomaticEventHandler::enableReverseActorDelay: Starting camera by timeout"},

        {LogId::VcpuAutomaticEventHandler_enableReverseActorDelay_failed_to_start_camera,
         "VcpuAutomaticEventHandler::enableReverseActorDelay: failed to start camera"},

        {LogId::VcpuAutomaticEventHandler_disableChatteringActorDelay_Stopping_camera_by_timeout,
         "VcpuAutomaticEventHandler::disableChatteringActorDelay: Stopping camera by timeout"},

        {LogId::VcpuAutomaticEventHandler_disableChatteringActorDelay_failed_to_stop_camera,
         "VcpuAutomaticEventHandler::disableChatteringActorDelay: failed to stop camera"},

        {LogId::VcpuAutomaticEventHandler_processSpeedLimitCheck_disableReverseActor_by_speed_limit,
         "VcpuAutomaticEventHandler::processSpeedLimitCheck: disableReverseActor by speed "
         "limit "
         "'%u'",
         {DisplayTypeDecUInt32{"speed"}}},

        {LogId::VcpuEventHandlerUnit_ctor_VcpuEventHandler_creation_failed,
         "VcpuEventHandlerUnit::ctor: VcpuEventHandler creation failed"},

        {LogId::CameraModeContext_onChatteringActivated_notified,
         "CameraModeContext::onChatteringActivated: notified, started camera '%d'",
         {DisplayTypeDecInt32{"targetCamera"}}},

        {LogId::CameraModeContext_onChatteringActivated_notified_pending_camera_started,
         "CameraModeContext::onChatteringActivated: pending camera started"},

        {LogId::CameraModeContext_onChatteringCompleted_main_camera_stop_is_expected,
         "CameraModeContext::onChatteringCompleted: main camera stop is expected"},

        {LogId::CameraModeContext_onChatteringCompleted_chattering_was_rejected,
         "CameraModeContext::onChatteringCompleted: chattering was rejected"},

        {LogId::CameraModeContext_onChatteringRejected,
         "CameraModeContext::onChatteringRejected: notified"},

        {LogId::CameraModeContext_onCameraEvent_notified,
         "CameraModeContext::onCameraEvent: notified event '%d', camera '%d'",
         {DisplayTypeDecInt32{"event"}, DisplayTypeDecInt32{"targetCamera "}}},

        {LogId::CameraModeContext_onCameraEvent_pending_chattering_enabled,
         "CameraModeContext::onCameraEvent: pending chattering enabled, started camera '%d'",
         {DisplayTypeDecInt32{"targetCamera"}}},

        {LogId::CameraModeContext_onCameraEvent_chattering_enabled_notified,
         "CameraModeContext::onCameraEvent: notified, started camera '%d'",
         {DisplayTypeDecInt32{"targetCamera"}}},

        {LogId::CameraModeContext_onCameraEvent_auto_mode_is_completed,
         "CameraModeContext::onCameraEvent: AutoMode is completed"},

        {LogId::CameraModeContext_onCameraEvent_high_speed_timer_is_completed,
         "CameraModeContext::onCameraEvent: High Speed Timer is completed"},

        {LogId::CameraModeContext_onAutoModeActivated,
         "CameraModeContext::onAutoModeActivated: notified"},

        {LogId::CameraModeContext_onAutoModeRejected,
         "CameraModeContext::onAutoModeRejected: notified"},

        {LogId::CameraModeContext_onAutoModeCompleted_main_camera_stop_is_expected,
         "CameraModeContext::onAutoModeCompleted: main camera stop is expected"},

        {LogId::CameraModeContext_onAutoModeCompleted_auto_mode_was_rejected,
         "CameraModeContext::onAutoModeCompleted: auto mode was rejected"},

        {LogId::CameraModeContext_onHighSpeedTimerActivated,
         "CameraModeContext::onHighSpeedTimerActivated: notified"},

        {LogId::CameraModeContext_onHighSpeedTimerRejected,
         "CameraModeContext::onHighSpeedTimerRejected: notified"},

        {LogId::CameraModeContext_onHighSpeedTimerCompleted_main_camera_stop_is_expected,
         "CameraModeContext::onHighSpeedTimerCompleted: main camera stop is expected"},

        {LogId::CameraModeContext_onHighSpeedTimerCompleted_high_speed_timer_was_rejected,
         "CameraModeContext::onHighSpeedTimerCompleted: high speed timer was rejected"},

        {LogId::CameraModeContext_onReverseDebDelayActivated,
         "CameraModeContext::onReverseDebDelayActivated: notified"},

        {LogId::CameraModeContext_onReverseDebDelayRejected,
         "CameraModeContext::onReverseDebDelayRejected: notified"},

        {LogId::BaseConfigProvider_readParameter_error,
         "BaseConfigProvider::readParameter: failed to get '%s' byte",
         {DisplayTypeString{150, "name"}}},

        {LogId::SteeringCFactorProvider_convertToEnum_value,
         "SteeringCFactorProvider::convertToEnum: SteeringRatioRackPinionType = "
         "'%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::SteeringCFactorProvider_convertToEnum_error,
         "SteeringCFactorProvider::convertToEnum: Couldn't '%u' convert to "
         "SteeringRatioRackPinionType",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::SteeringRatioRackPinionTypeProvider_convertToEnum_value,
         "SteeringRatioRackPinionTypeProvider::convertToEnum: SteeringRatioRackPinionType = "
         "'%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::SteeringRatioRackPinionTypeProvider_convertToEnum_error,
         "SteeringRatioRackPinionTypeProvider::convertToEnum: Couldn't '%u' convert to "
         "SteeringRatioRackPinionType",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::AirSuspensionValidityProvider_convertToEnum_value,
         "AirSuspensionValidityProvider::convertToEnum: AirSuspensionValidity = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::AirSuspensionValidityProvider_convertToEnum_error,
         "AirSuspensionValidityProvider::convertToEnum: Couldn't '%u' convert to "
         "AirSuspensionValidity",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::CanNode27Provider_convertToEnum_value,
         "CanNode27Provider::convertToEnum: AirSuspensionValidity = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::CanNode27Provider_convertToEnum_error,
         "CanNode27Provider::convertToEnum: Couldn't '%u' convert to "
         "AirSuspensionValidity",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::WheelBaseLengthProvider_convertToEnum_value,
         "WheelBaseLengthProvider::convertToEnum: WhlBaseLength = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::WheelBaseLengthProvider_convertToEnum_error,
         "WheelBaseLengthProvider::convertToEnum: Couldn't '%u' convert to WhlBaseLength",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::WheelbaseProvider_convertToEnum_value,
         "WheelbaseProvider::convertToEnum: Wheelbase = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::WheelbaseProvider_convertToEnum_error,
         "WheelbaseProvider::convertToEnum: Couldn't '%u' convert to Wheelbase",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::RadioDisplayTypeProvider_convertToEnum_value,
         "RadioDisplayTypeProvider::convertToEnum: ERadioDisplayType = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::RadioDisplayTypeProvider_convertToEnum_error,
         "RadioDisplayTypeProvider::convertToEnum: Couldn't '%u' convert to ERadioDisplayType",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::FirmwareUpdateMsgScheduler_startLoop,
         "FirmwareUpdateMsgScheduler::startLoop: start firmware update loop"},

        {LogId::FirmwareUpdateMsgScheduler_stopLoop,
         "FirmwareUpdateMsgScheduler::stopLoop: stop firmware update loop"},

        {LogId::GatewayMsgScheduler_startLoop,
         "GatewayMsgScheduler::startLoop: start gateway loop"},

        {LogId::GatewayMsgScheduler_stopLoop, "GatewayMsgScheduler::stopLoop: stop gateway loop"},

        {LogId::TouchEventManager_OnTouchEvent_before_convert,
         "TouchEventManager::OnTouchEvent: before convert isPressed == '%d', x == '%d',"
         "y = %d",
         {DisplayTypeBool{"isPressed"}, DisplayTypeDecInt32{"x"}, DisplayTypeDecInt32{"y"}}},

        {LogId::TouchEventManager_convertToCameraCoords_before_convert,
         "TouchEventManager::convertToCameraCoords: before convert x = '%d', y = %d",
         {DisplayTypeDecInt32{"x"}, DisplayTypeDecInt32{"y"}}},

        {LogId::TouchEventManager_OnTouchEvent_fail_CpuComClient_sendCommand,
         "TouchEventManager::OnTouchEvent: fail CpuComClient sendCommand"},

        {LogId::TouchEventManager_c_tor_getDisplayResolution_failed,
         "TouchEventManager::c_tor: getDisplayResolution_failed"},

        {LogId::TouchEventManager_convert_failed,
         "TouchEventManager::convert: coordinates convertation failed, screen_x = '%d', "
         "screen_y = '%d'",
         {DisplayTypeDecInt32{"x"}, DisplayTypeDecInt32{"y"}}},

        {LogId::TouchEventManager_onCameraEvent_camera_resolution_changed,
         "TouchEventManager::onCameraEvent: camera resolution changed: {%u, %u}",
         {DisplayTypeDecUInt32{"width"}, DisplayTypeDecUInt32{"height"}}},

        {LogId::TouchEventManager_onCameraEvent,
         "TouchEventManager::onCameraEvent: event = '%d', camera = '%d'",
         {DisplayTypeDecInt32{"event"}, DisplayTypeDecInt8{"camera"}}},

        {LogId::TouchEventManager_isTrailerSVC_check_failed,
         "TouchEventManager::isTrailerSVC: check failed, vector size %u, index %u",
         {DisplayTypeDecUInt32{"size"}, DisplayTypeDecUInt32{"index"}}},

        {LogId::VehicleProviderForIntValue_convertToEnum_value,
         "VehicleProviderForIntValue::convertToEnum: Config name = '%s' hold value = '%d'",
         {DisplayTypeString{50, "configName"}, DisplayTypeDecUInt8{"value"}}},

        {LogId::CameraTypeProvider_detectCameraType_cameraType,
         "CameraTypeProvider::detectCameraType: Camera type = '%u'",
         {DisplayTypeDecUInt8{"cameraType"}}},

        {LogId::OptionCamTypeProvider_detectOptionCamTypes,
         "OptionCamTypeProvider::detectCameraSubtype: carline '%u', main cameraType '%u',"
         "is CHMSL supported '%d' is AUX1 supported '%d' is AUX2 supported '%d' is TRAILER "
         "supported '%d'",
         {DisplayTypeDecUInt8{"carlineType"}, DisplayTypeDecUInt8{"cameraType"},
          DisplayTypeBool{"CHMSL"}, DisplayTypeBool{"AUX1"}, DisplayTypeBool{"AUX2"},
          DisplayTypeBool{"TRAILER"}}},

        {LogId::OptionCamTypeProvider_constructOrderOptionCam,
         "OptionCamTypeProvider::constructOrderOptionCam: first optional camera '%u', second "
         "optional camera '%u'",
         {DisplayTypeDecUInt8{"optionCam1"}, DisplayTypeDecUInt8{"optionCam2"}}},

        {LogId::QCarCamWrapper_open_cameraOpenFailed, "QCarCamWrapper::open: Camera open failed"},

        {LogId::QCarCamWrapper_open_cameraPowerResume,
         "QCarCamWrapper::open: Camera power resume end. Err = %u",
         {DisplayTypeDecUInt8{"qcarCamErr"}}},

        {LogId::QCarCamWrapper_close_startClosing,
         "QCarCamWrapper::close: Camera close startClosing"},
        {LogId::QCarCamWrapper_close_mutexLocked,
         "QCarCamWrapper::close: Camera close mutexLocked"},
        {LogId::QCarCamWrapper_close_power_suspend_end,
         "QCarCamWrapper::close: Camera power suspend end. Err = %u",
         {DisplayTypeDecUInt8{"qcarCamErr"}}},
        {LogId::QCarCamWrapper_close_finished,
         "QCarCamWrapper::close: Camera close finished. Err = %u",
         {DisplayTypeDecUInt8{"qcarCamErr"}}},

        {LogId::QCarCamWrapper_start_cameraStartFailed,
         "QCarCamWrapper::start: Camera start failed. Err = %u",
         {DisplayTypeDecUInt8{"qcarCamErr"}}},

        {LogId::QCarCamWrapper_stop_cameraStopFailed,
         "QCarCamWrapper::stop: Camera stop failed. Err = %u",
         {DisplayTypeDecUInt8{"qcarCamErr"}}},

        {LogId::QCarCamWrapper_stop_camera_stop, "QCarCamWrapper::stop: Camera stop call"},
        {LogId::QCarCamWrapper_close_close, "QCarCamWrapper::close: Camera close call"},
        {LogId::QCarCamWrapper_close_power_suspend,
         "QCarCamWrapper::close: Camera power suspend call"},
        {LogId::QCarCamWrapper_start_camera_start, "QCarCamWrapper::start: Camera start call"},
        {LogId::QCarCamWrapper_open_camera_open, "QCarCamWrapper::open: Camera open call"},
        {LogId::QCarCamWrapper_open_power_resume, "QCarCamWrapper::open: Camera power resume call"},

        {LogId::QCarCamWrapper_stop_camera_stop_end, "QCarCamWrapper::stop: Camera stop end"},
        {LogId::QCarCamWrapper_close_close_end, "QCarCamWrapper::close: Camera close end"},
        {LogId::QCarCamWrapper_start_camera_start_end, "QCarCamWrapper::start: Camera start end"},
        {LogId::QCarCamWrapper_open_camera_open_end, "QCarCamWrapper::open: Camera open end"},

        {LogId::QCarCamWrapper_initialize_qcarcam_Failed,
         "QCarCamInit::initialize: Qcarcam initialize failed. Err = %u",
         {DisplayTypeDecUInt8{"qcarCamErr"}}},

        {LogId::QCarCamWrapper_constructor, "QCarCamWrapper::constructor: Started!"},
        {LogId::QCarCamWrapper_desctructor, "QCarCamWrapper::destructor: Started!"},

        {LogId::ZoomManager_addZoomButtonStatusListener,
         "ZoomManager::addZoomButtonStatusListener: Add listener"},

        {LogId::ZoomManager_removeZoomButtonStatusListener,
         "ZoomManager::addZoomButtonStatusListener: Remove listener"},

        {LogId::ZoomManager_getZoomManagerState_sendValue,
         "ZoomManager::getZoomManagerState: Value = '%u'",
         {DisplayTypeDecUInt32{"value"}}},

        {LogId::ZoomManager_getZoomManagerState_nullPtr,
         "ZoomManager::getZoomManagerState: got invalid ptr"},

        {LogId::ZoomManager_getRegistrationWork_call,
         "ZoomManager::getRegistrationWork: Handle = '%d' State = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"state"}}},

        {LogId::ZoomManager_onZoomButtonStatusUpdate_notifySubscribers,
         "ZoomManager::onZoomButtonStatusUpdate: Handle = '%d' State = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"state"}}},

        {LogId::ParkingAssistanceManager_addParkAssistanceListener,
         "ParkingAssistanceManager::addParkAssistanceListener adding a listener"},

        {LogId::ParkingAssistanceManager_removeParkAssistanceListener,
         "ParkingAssistanceManager::removeParkAssistanceListener removing a listener"},

        {LogId::ParkingAssistanceManager_onParkInfo_receive_data,
         "ParkingAssistanceManager::onParkInfo received data"},

        {LogId::ParkingAssistanceManager_onStatusPam_receive_data,
         "ParkingAssistanceManager::onStatusPam received data"},

        {LogId::ParkingAssistanceManager_onParkInfo_notifySubscribers,
         "ParkingAssistanceManager::onParkInfo: Handle = '%d'",
         {DisplayTypeDecInt32{"handle"}}},

        {LogId::ParkingAssistanceManager_onStatusPam_notifySubscribers,
         "ParkingAssistanceManager::onStatusPam: Handle = '%d'",
         {DisplayTypeDecInt32{"handle"}}},

        {LogId::ZoomManager_setButtonPressState_readValue,
         "ZoomManager::setButtonPressState: Read value = '%d'",
         {DisplayTypeBool{"status"}}},

        {LogId::NetCfgASCMAdapter_readNetCfgASCM_resultValue,
         "NetCfgASCMAdapter::readNetCfgASCM: read value '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::VcTransEquippedAdapter_readTransEquipped_resultValue,
         "VcTransEquippedAdapter::readTransEquipped: read value '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::VcVehLineRVCMAdapter_readVCVehLineRVCM_resultValue,
         "VcVehLineRVCMAdapter::readVCVehLineRVCM: read value '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::VcVehLineRVCMAdapter_readVCVehLineRVCM_unknownValue,
         "VcVehLineRVCMAdapter::readVCVehLineRVCM: unknown value '%u' while converting",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::VcWhlBaseLengthAdapter_readVcWhlBaseLength_resultValue,
         "VcWhlBaseLengthAdapter::readVcWhlBaseLength: read value '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::VcWhlBaseLengthAdapter_readVcWhlBaseLength_unknownValue,
         "VcWhlBaseLengthAdapter::readVcWhlBaseLength: unknown value '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::VcSteeringCfactorAdapter_readVCSteeringCfactor_readValue,
         "VcSteeringCfactorAdapter::readVCSteeringCfactor: read value '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::VcSteeringCfactorAdapter_readVCSteeringCfactor_unknownValue,
         "VcSteeringCfactorAdapter::readVCSteeringCfactor: unknown value '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::CameraDisplayModeNotifier_notifyCameraDisplayMode_errorSentCommand,
         "CameraDisplayModeNotifier::notifyCameraDisplayMode: couldn't send '%X' V-CPU "
         "command",
         {DisplayTypeHexUInt16{"cmd"}}},

        {LogId::TrailerSettingsVcpuNotifier_notifyTrailerSettings_errorSentCommand,
         "TrailerSettingsVcpuNotifier::notifyTrailerSettings: couldn't send '%X' V-CPU "
         "command",
         {DisplayTypeHexUInt16{"cmd"}}},

        {LogId::TrailerSettingsVcpuNotifier_notifyTrailerSettings_filedToConvert,
         "TrailerSettingsVcpuNotifier::notifyTrailerSettings: filed to convert"},

        {LogId::CpuDataHandler_onData_dataConversionError,
         "CpuDataHandler::onData: Data Conversion Error"},

        {LogId::SettingManager_getSetting_value,
         "SettingManager::getSetting, value is '%d' setting name is '%s', setting is '%d'",
         {DisplayTypeBool{"value"}, DisplayTypeString{20, "settingName"},
          DisplayTypeDecInt32{"setting"}}},

        {LogId::SettingManager_setSetting_value,
         "SettingManager::setSetting, value is '%d' setting name is '%s', setting is '%d'",
         {DisplayTypeBool{"value"}, DisplayTypeString{50, "settingName"},
          DisplayTypeDecInt32{"setting"}}},

        {LogId::SettingManager_addSettingsListener, "SettingManager::addSettingsListener"},

        {LogId::SettingManager_removeSettingsListener, "SettingManager::removeSettingsListener"},

        {LogId::SettingManager_getSetting_type_aidl_return_is_null,
         "SettingManager::getSetting: type aidl return is null"},

        {LogId::SettingManager_setSetting_wrong_setting_value,
         "SettingManager::setSetting: wrong setting '%u'. Use values ranging '%u'",
         {DisplayTypeDecUInt32{"settingValue"}, DisplayTypeDecUInt32{"entrySettingNum"},
          DisplayTypeDecUInt32{"endSettingNum"}}},

        {LogId::SettingManager_processMask_maskOverflowError,
         "SettingManager::processMask: setting mask operations overflow."},

        {LogId::StubSettingHandler_setValue,
         "StubSettingHandler::setValue: setting name is '%d' value is '%u' ",
         {DisplayTypeDecInt32{"settingType"}, DisplayTypeDecUInt8{"settingValue"}}},

        {LogId::StubSettingHandler_getValue,
         "StubSettingHandler::getValue: setting name is '%d' value is '%u' ",
         {DisplayTypeDecInt32{"settingType"}, DisplayTypeDecUInt8{"settingValue"}}},

        {LogId::StubSettingHandler_getValue_value_is_nullptr,
         "StubSettingHandler::getValue: setting name is '%d' value is nullptr",
         {DisplayTypeDecInt32{"settingType"}}},

        {LogId::StubSettingHandler_setValue_value_is_nullptr,
         "StubSettingHandler::setValue: setting name is '%d' value is nullptr",
         {DisplayTypeDecInt32{"settingType"}}},

        {LogId::VehicleSettingStatusHandler_onData_settingIndex_settingStatus,
         "VehicleSettingStatusHandler::onData: setting index = '%u', setting status = '%u'",
         {DisplayTypeDecUInt8{"settingIndex"}, DisplayTypeDecUInt8{"settingStatus"}}},

        {LogId::VehicleSettingStatusHandler_onData_payload_too_small,
         "VehicleSettingStatusHandler::onData: payload too small (payload size = %u, requried "
         "index %u)",
         {DisplayTypeDecUInt32{"size"}, DisplayTypeDecUInt8{"index"}}},

        {LogId::AndroidPropertyProvider_readValue_success,
         "AndroidPropertyProvider::readValue: Value '%u' from '%s'",
         {DisplayTypeDecUInt8{"value"}, DisplayTypeString{50, "property"}}},

        {LogId::AndroidPropertyProvider_readValue_error,
         "AndroidPropertyProvider::readValue: error while reading from '%s'",
         {DisplayTypeString{50, "property"}}},

        {LogId::AndroidPropertyProvider_writeValue_success,
         "AndroidPropertyProvider::writeValue: Value '%u' to '%s'",
         {DisplayTypeDecUInt8{"value"}, DisplayTypeString{50, "property"}}},

        {LogId::AndroidPropertyProvider_writeValue_error,
         "AndroidPropertyProvider::writeValue: error while writing to '%s'",
         {DisplayTypeString{50, "property"}}},

        {QCarCamEventMonitor_subscribe, "QCarCamEventMonitor::subscribe"},

        {QCarCamEventMonitor_subscribe_InputSignalMonitoringStarted,
         "QCarCamEventMonitor::subscribe: Input signal monitoring started"},

        {QCarCamEventMonitor_subscribe_SetCallbackMaskFailed,
         "QCarCamEventMonitor::subscribe: Set callback mask failed: %u",
         {DisplayTypeDecUInt32{"error_code"}}},

        {QCarCamEventMonitor_subscribe_SubscribeFailed,
         "QCarCamEventMonitor::subscribe: Subscribe failed: %u",
         {DisplayTypeDecUInt32{"error_code"}}},

        {QCarCamEventMonitor_subscribe_NotInitialized,
         "QCarCamEventMonitor::subscribe: Not initialized"},

        {QCarCamEventMonitor_unsubscribe, "QCarCamEventMonitor::unsubscribe"},

        {QCarCamEventMonitor_unsubscribe_UnsubscribeFailed,
         "QCarCamEventMonitor::unsubscribe: Unsubscribe failed, code: %u",
         {DisplayTypeDecUInt32{"error_code"}}},

        {QCarCamEventMonitor_unsubscribe_ResettingMaskFailed,
         "QCarCamEventMonitor::unsubscribe: Resetting mask failed"},

        {QCarCamEventMonitor_unsubscribe_NotInitialized,
         "QCarCamEventMonitor::unsubscribe: Not initialized"},

        {QCarCamEventMonitor_addEventListener_already_present_qcarcam_listener,
         "QCarCamEventMonitor::addEventListener: already present QCarCam=%X, eventListener=%X",
         {DisplayTypeDecUInt64{"QCarCam"}, DisplayTypeDecUInt64{"EventListener"}}},

        {QCarCamEventMonitor_addEventListener_insert_qcarcam_listener,
         "QCarCamEventMonitor::addEventListener: insert QCarCam=%X, eventListener=%X",
         {DisplayTypeDecUInt64{"QCarCam"}, DisplayTypeDecUInt64{"EventListener"}}},

        {QCarCamEventMonitor_addEventListener_invalid_parameters_qcarcam_eventListener,
         "QCarCamEventMonitor::addEventListener: invalid parameters QCarCam=%X, "
         "eventListener=%X",
         {DisplayTypeDecUInt64{"QCarCam"}, DisplayTypeDecUInt64{"EventListener"}}},

        {QCarCamEventMonitor_removeEventListener_qcarcam_listener,
         "QCarCamEventMonitor::removeEventListener: QCarCam=%X, eventListener=%X",
         {DisplayTypeDecUInt64{"QCarCam"}, DisplayTypeDecUInt64{"EventListener"}}},

        {QCarCamEventMonitor_removeEventListener_invalid_parameters_qcarcam_eventListener,
         "QCarCamEventMonitor::removeEventListener: invalid parameters QCarCam=%X, "
         "eventListener=%X",
         {DisplayTypeDecUInt64{"QCarCam"}, DisplayTypeDecUInt64{"EventListener"}}},

        {VideoInputChecker_getVideoInputStatus,
         "VideoInputChecker::getVideoInputStatus: camera: %d, video input status: %u",
         {DisplayTypeDecInt8{"camera"}, DisplayTypeDecUInt8{"status"}}},

        {VideoInputChecker_getVideoInputStatus_no_target_camera,
         "VideoInputChecker::getVideoInputStatus: no target camera, send undefined"},

        {VideoInputChecker_toVideoInputStatus_UndefinedInputStatus_Signal,
         "VideoInputChecker::toVideoInputStatus: Undefined input status. Signal: %u",
         {DisplayTypeDecUInt32{"signal"}}},

        {VideoInputChecker_processVideoInputStatus,
         "VideoInputChecker::processVideoInputStatus: camera: %d, new video input status: %u, old "
         "video input status: %u",
         {DisplayTypeDecInt8{"camera"}, DisplayTypeDecUInt8{"status"},
          DisplayTypeDecUInt8{"oldstatus"}}},

        {VideoInputChecker_processVideoInputStatus_notifySubscribers,
         "VideoInputChecker::processVideoInputStatus: notify subscribers, camera: %d, video "
         "input "
         "status: %u",
         {DisplayTypeDecInt8{"camera"}, DisplayTypeDecUInt8{"status"}}},

        {VideoInputChecker_processVideoInputStatus_invalid_camera,
         "VideoInputChecker::processVideoInputStatus: invalid camera, camera: %d",
         {DisplayTypeDecInt8{"camera"}}},

        {VideoInputChecker_cameraSwitchController_is_Null,
         "VideoInputChecker::onCameraEvent: cameraSwitchController is nullptr"},

        {VideoInputChecker_onQCarCamEvent,
         "VideoInputChecker::onQCarCamEvent: payload=%u, targetCamera=%u",
         {DisplayTypeDecUInt32{"payload"}, DisplayTypeDecInt8{"target camera"}}},

        {VideoInputChecker_onCameraEvent,
         "VideoInputChecker::onCameraEvent: camera: %d, event: %d ",
         {DisplayTypeDecInt32{"camera"}, DisplayTypeDecInt32{"event"}}},

        {LogId::MarketAreaProvider_convertToEnum_value,
         "MarketAreaProvider::convertToEnum: MarketArea = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::MarketAreaProvider_convertToEnum_error,
         "MarketAreaProvider::convertToEnum: Couldn't '%u' convert to EMarketArea",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::VirtualWallStateAdapter_readVirtualWallPrsnt_resultValue,
         "VirtualWallStateAdapter::readVirtualWallPrsnt: marketArea = %u, VirtualWallPresent = "
         "%u",
         {DisplayTypeDecUInt8{"market area"}, DisplayTypeDecUInt8{"value"}}},

        {LogId::GearStatInfoHandler_onShiftLeverPositionNotified_gear_position,
         "GearStatInfoHandler::onShiftLeverNotified: gear position value '%X'",
         {DisplayTypeHexUInt8{"value"}}},

        {LogId::GearStatInfoHandlerMTX_onReverseGearStatusNotified_Update,
         "GearStatInfoHandlerMTX::onReverseGearStatusNotified: New status '%X'",
         {DisplayTypeHexUInt8{"status"}}},

        {LogId::GearStatInfoHandlerMTX_onNeutralGearPosition_Update,
         "GearStatInfoHandlerMTX::onNeutralGearPosition: New status '%X'",
         {DisplayTypeHexUInt8{"status"}}},

        {LogId::GearStatInfoHandlerMTX_onShiftLeverPositionNotified,
         "GearStatInfoHandlerMTX::onShiftLeverPositionNotified: shift position value '%X'",
         {DisplayTypeHexUInt8{"value"}}},

        {LogId::CameraServiceActivator_activate_failed_to_init_surface_manager,
         "CameraServiceActivator::activate: Failed to init surface manager"},

        {LogId::CameraServiceActivator_activate_tryToActivate,
         "CameraServiceActivator::activate: Try to activate camera service"},

        {LogId::CameraServiceActivator_activate_alreadyActivated,
         "CameraServiceActivator::activate: Camera service already activated"},

        {LogId::CameraServiceActivator_activate_activationCompleted,
         "CameraServiceActivator::activate: Camera service activation completed"},

        {LogId::CameraServiceActivator_deactivate_deactivationCompleted,
         "CameraServiceActivator::deactivate: Camera service deactivation completed"},

        {LogId::CameraServiceActivator_deactivate_notActivated,
         "CameraServiceActivator::deactivate: Camera service already not active"},

        {LogId::AWDStatusHandler_process_AWDStatus_changed,
         "AWDStatusHandler::process: AWDStatus = '%d'",
         {DisplayTypeDecInt8{"AWDStatus"}}},

        {LogId::THAStatusHandler_process_THAStatus_changed,
         "THAStatusHandler::process: THAStatus = '%d'",
         {DisplayTypeDecInt8{"THAStatus"}}},

        {LogId::GearEngagedForDisplayStatusHandler_process_GearEngagedStatus_changed,
         "GearEngagedForDisplayStatusHandler::process: GearEngagedForDisplayStatus = '%d'",
         {DisplayTypeDecInt8{"GearEngagedForDisplayStatus"}}},

        {LogId::IsmDaemonListener_switchCameraRole_switchCameraRoleNotified,
         "IsmDaemonListener::switchCameraRole: Switch camera role notified"},

        {LogId::IsmDaemonListener_switchRoleOfTouchControl_switchRoleOfTouchControlNotified,
         "IsmDaemonListener::switchRoleOfTouchControl: Switch role of touch control notified"},

        {LogId::IsmDaemonNotifier_onCpuComActivationCompleted_notify_camera_ready,
         "IsmDaemonListener::onCpuComActivationCompleted: Notify Camera Daemon Ready"},
        {LogId::IsmDaemonNotifier_onCameraEvent_didntSendEventToIsmDaemon,
         "IsmDaemonNotifier::onCameraEvent: Did not send notification to ISMD, touchEvent "
         "happened "
         "or rvcClien does not exist touchevent - %d",
         {DisplayTypeBool{"eventStatus"}}},

        {LogId::IsmDaemonNotifier_onCameraEvent_rvcDisplayCompleted_event_sent,
         "IsmDaemonNotifier::onCameraEvent: rvcDisplayCompleted sent, camera - %d",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::IsmDaemonNotifier_onCameraEvent_rvcCancelation_event_sent,
         "IsmDaemonNotifier::onCameraEvent: rvcCancelation sent, camera - %d",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::ZoomButtonHandler_onImageShown,
         "ZoomButtonHandler::onCameraEvent: is image shown - '%d'",
         {DisplayTypeBool{"shown"}}},

        {LogId::ZoomButtonHandler_onSpeed_change_is,
         "ZoomButtonHandler::onSpeed: is speed over max = '%d'",
         {DisplayTypeBool{"speedMax"}}},

        {LogId::ZoomButtonHandler_onZoomViewResp_change_is,
         "ZoomButtonHandler::onZoomViewResp: ZoomViewResp is = '%d'",
         {DisplayTypeDecInt32{"ZoomViewResp"}}},

        {LogId::ZoomButtonHandler_update_buttonStatus_speed_is,
         "ZoomButtonHandler::update: buttonStatus is '%d', is speed over max = '%d'",
         {DisplayTypeDecInt32{"mZoomButtonStatus"}, DisplayTypeBool{"speedMax"}}},

        {LogId::ManualModeController_enable_manual_actor_is_null,
         "ManualModeController::enable: manual actor is null"},

        {LogId::ManualModeController_disable_manual_actor_is_null,
         "ManualModeController::disable: manual actor is null"},

        {LogId::ManualModeController_disable_shift_actor_is_null,
         "ManualModeController::disable: shift actor is null"},

        {LogId::ManualModeController_onShiftLeverPositionNotified_updateEShiftLeverPosition,
         "ManualModeController::onShiftLeverPositionNotified: Update shift lever position"},

        {LogId::ManualModeController_onShiftLeverPositionNotified_CameraWasNotStopped,
         "ManualModeController::onShiftLeverPositionNotified: Camera was not stopped"},

        {LogId::ManualModeController_onTimerExpired_DisablingCameraByTimeout,
         "ManualModeController::onTimerExpired::DisablingCameraByTimeout"},

        {LogId::ManualModeController_onTimerExpired_DisablingCameraByTimeout_CameraWasNotStopped,
         "ManualModeController::onTimerExpired::DisablingCameraByTimeout: Camera was not "
         "stopped"},

        {LogId::VehicleLineIDProvider_getVehicleLineID_setDefaultVehicleLineIdSR22,
         "VehicleLineIDProvider::getVehicleLineID setting default VehicleLineIdSR22 '%u'",
         {DisplayTypeDecUInt8{"VehicleLineIdSR22"}}},

        {LogId::VehicleLineIDProvider_getVehicleLineID_settingDefaultVehicleLine,
         "VehicleLineIDProvider::getVehicleLineID setting default VehicleLine '%d'",
         {DisplayTypeDecUInt8{"VehicleLine"}}},

        {LogId::ManualModeControllerSmart_onCameraDisplayNotification_CameraWasNotStopped,
         "ManualModeControllerSmart::onCameraDisplayNotification: Camera was not stopped"},

        {LogId::IgnitionCameraActorAdapter_onIgnStatusChanged_Ign_is_changed,
         "IgnitionCameraActorAdapter::onIgnStatusChanged: Ign is changed - '%d'",
         {DisplayTypeBool{"ign"}}},

        {LogId::IgnitionCameraActorAdapter_onIgnStatusChanged_failed_to_enable_ign,
         "IgnitionCameraActorAdapter::onIgnStatusChanged: Failed to enable ignition"},

        {LogId::IgnitionCameraActorAdapter_onIgnStatusChanged_failed_to_disable_ign,
         "IgnitionCameraActorAdapter::onIgnStatusChanged: Failed to disable ignition"},

        {LogId::IgnitionCameraActorAdapter_onIgnStatusChanged_ignition_actor_is_null,
         "IgnitionCameraActorAdapter::onIgnStatusChanged: ignition actor is null"},

        {LogId::FFCViewAWDStatusJudge_onAWDStatusChanged,
         "FFCViewAWDStatusJudge::onAWDStatusChanged: AWDStatus now is '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::FFCViewAWDStatusJudge_onCameraDisplayNotification,
         "FFCViewAWDStatusJudge::onCameraDisplayNotification: DisplayView now is '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::ManualView_start, "ManualView::start: start"},

        {LogId::ManualView_start_failed_due_to_camera_actor,
         "ManualView::start: main camera start failed due to camera actor"},

        {LogId::ManualView_start_blocked_by_another_camera,
         "ManualView::start: main camera start blocked by another camera process of starting"},

        {LogId::ManualView_start_blocked_by_reverse_deb_delay,
         "ManualView::start: main camera start was blocked by reverse deb delay"},

        {LogId::ManualView_start_blocked_by_auto_mode_completion,
         "ManualView::start: main camera start was blocked due to auto mode completion"},

        {LogId::ManualView_start_blocked_by_chattering_completion,
         "ManualView::start: main camera start was blocked due to chattering completion"},

        {LogId::ManualView_start_blocked_by_high_speed_timer_completion,
         "ManualView::start: main camera start was blocked due to high speed timer completion"},

        {LogId::ManualView_stop, "ManualView::stop: stop"},

        {LogId::ManualViewSmart_start_view_synchronizer_is_nullptr,
         "ManualViewSmart::start: view synchronizer is nullptr"},

        {LogId::ManualViewSmart_start_request_view_failed,
         "ManualViewSmart::start: start request view failed %d",
         {DisplayTypeDecInt32{"view"}}},

        {LogId::ManualViewSmart_start_cameraStartController_nullptr,
         "ManualViewSmart::start: cameraStartController is nullptr"},

        {LogId::ManualViewSmart_start_failed_due_to_camera_actor,
         "ManualViewSmart::start: main camera start failed due to camera actor"},

        {LogId::ManualViewSmart_start_blocked_by_reverse_deb_delay,
         "ManualViewSmart::start: main camera start was blocked by reverse deb delay"},

        {LogId::ManualViewSmart_start_blocked_by_auto_mode_completion,
         "ManualViewSmart::start: main camera start was blocked due to auto mode completion"},

        {LogId::ManualViewSmart_start_blocked_by_chattering_completion,
         "ManualViewSmart::start: main camera start was blocked due to chattering completion"},

        {LogId::ManualViewSmart_start_blocked_by_high_speed_timer_completion,
         "ManualViewSmart::start: main camera start was blocked due to high speed timer "
         "completion"},

        {LogId::CameraDisplayViewSynchronizer_requestView_wrong_camera_view,
         "CameraDisplayViewSynchronizer::requestView: Wrong camera view: %d",
         {DisplayTypeDecInt8{"view"}}},

        {LogId::CameraDisplayViewSynchronizer_requestView_failed_to_change_display_status,
         "CameraDisplayViewSynchronizer::requestView: failed to change camera display status"},

        {LogId::
             CameraDisplayViewSynchronizer_requestView_proceeding_without_receiving_camera_view_from_vcpu,
         "CameraDisplayViewSynchronizer::requestView: proceeding without receiving camera view "
         "from vcpu"},

        {LogId::CameraDisplayViewSynchronizer_requestView_display_status_synchronizer_is_nullptr,
         "CameraDisplayViewSynchronizer::requestView: display status synchronizer is nullptr"},

        {LogId::TrailerDisplayViewSynchronizer_requestView_wrong_camera_view,
         "TrailerDisplayViewSynchronizer::requestView: Wrong camera view: %d",
         {DisplayTypeDecInt8{"view"}}},

        {LogId::TrailerDisplayViewSynchronizer_requestView_failed_to_change_display_status,
         "TrailerDisplayViewSynchronizer::requestView: failed to change camera display status"},

        {LogId::TrailerDisplayViewSynchronizer_requestView_display_view_notification_failed,
         "TrailerDisplayViewSynchronizer::requestView: display view notification failed. "
         "Result "
         "status '%u'",
         {DisplayTypeDecUInt8{"resultStatus"}}},

        {LogId::TrailerDisplayViewSynchronizer_requestView_display_status_synchronizer_is_nullptr,
         "TrailerDisplayViewSynchronizer::requestView: display status synchronizer is nullptr"},

        {LogId::CameraDisplayStatusSynchronizer_onCameraDisplayNotification_ValuesDontMatch,
         "CameraDisplayStatusSynchronizer::onCameraDisplayNotification: Returned data '%u' "
         "don't match expected value",
         {DisplayTypeDecUInt8{"view"}}},

        {CameraDisplayStatusSynchronizer_failed_to_create_dispatcher,
         "CameraDisplayStatusSynchronizer::Constructor: Failed to create dispatcher for "
         "Synchronizer %s",
         {DisplayTypeString{32, "Synchronizer"}}},

        {CameraDisplayStatusSynchronizer_cachedValueNotify_ValuesDontMatch,
         "CameraDisplayStatusSynchronizer::mDispatcher::RunAsync: Cached data '%u' don't match "
         "expected "
         "value",
         {DisplayTypeDecUInt8{"view"}}},

        {LogId::TrailerDisplayStatusSynchronizer_onTrailerDisplayNotification_ValuesDontMatch,
         "TrailerStatusSynchronizer::onTrailerDisplayNotification: Returned data '%u', '%u' "
         "don't "
         "match expected value",
         {DisplayTypeDecUInt8{"info"}, DisplayTypeDecUInt8{"view"}}},

        {TrailerDisplayStatusSynchronizer_failed_to_create_dispatcher,
         "TrailerDisplayStatusSynchronizer::Constructor: Failed to create dispatcher for "
         "Synchronizer %s",
         {DisplayTypeString{32, "Synchronizer"}}},

        {TrailerDisplayStatusSynchronizer_cachedValueNotify_ValuesDontMatch,
         "TrailerDisplayStatusSynchronizer::mDispatcher::RunAsync: Cached data trailerInfo='%u', "
         "trailerView='%u' don't match expected value",
         {DisplayTypeDecUInt8{"info"}, DisplayTypeDecUInt8{"view"}}},

        {LogId::StatusPamHandler_process_receive_data,
         "StatusPAMHandler::process: receive Status_PAM data"},

        {LogId::StatusPamHandler_process_invalid_data_size,
         "StatusPAMHandler::process: received payload has wrong size: '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::ParkInfoHandler_process_receive_data,
         "ParkInfoHandler::process: receive Park_Info data"},

        {LogId::ParkInfoHandler_process_invalid_data_size,
         "ParkInfoHandler::process: received payload has wrong size: '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::VehicleConfigurationMismatch_ctor, "VehicleConfigurationMismatch::Constructor"},

        {LogId::VehicleConfigurationMismatch_ctor_failed_to_get_display_resolution,
         "VehicleConfigurationMismatch::Constructor: Failed to get display "
         "resolution"},

        {LogId::VehicleConfigurationMismatch_ctor_vehicle_config_with_high_resolution,
         "VehicleConfigurationMismatch::Constructor: Vehicle config with high "
         "resolution is %d",
         {DisplayTypeBool{"value"}}},

        {LogId::VehicleConfigurationMismatch_ctor_vehicle_config_with_low_resolution,
         "VehicleConfigurationMismatch::Constructor: Vehicle config with low "
         "resolution is %d",
         {DisplayTypeBool{"value"}}},

        {LogId::VehicleConfigurationMismatch_ctor_Radio_Display_Type_is_not_TYPE_3_or_TYPE_2,
         "VehicleConfigurationMismatch::Constructor: Radio_Display_Type is not "
         "TYPE_3 or TYPE_2"},

        {LogId::
             VehicleConfigMismatchDetector_detectVehicleConfigurationMismatch_ConfigurationMismatchOccur,
         "VehicleConfigMismatchDetector::detectVehicleConfigurationMismatch: Configuration "
         "mismatch occur"},

        {LogId::
             VehicleConfigMismatchDetector_detectVehicleConfigurationMismatch_ConfigurationMismatchRestore,
         "VehicleConfigMismatchDetector::detectVehicleConfigurationMismatch: Configuration "
         "mismatch restore"},

        {LogId::TrailerConnectedStatusHandler_process_data_size_is_wrong,
         "TrailerConnectedStatusHandler::process: Data size is wrong"},

        {LogId::TrailerConnectedStatusHandler_process_Invalid_connection_status,
         "TrailerConnectedStatusHandler::process: Invalid connection status = '%u'",
         {DisplayTypeDecUInt8{"connection"}}},

        {LogId::TrailerConnectedStatusHandler_process_trailer_connection_status_recieved,
         "TrailerConnectedStatusHandler::process: trailer connection status = '%u' recieved",
         {DisplayTypeDecUInt32{"connection"}}},

        {LogId::TrailerSettingsHandler_process_trailer_settings_notification,
         "TrailerSettingsHandler::process: trailer settings notification"},

        {LogId::TrailerSettingsHandler_process_data_size_is_wrong,
         "TrailerSettingsHandler::process: data size is wrong, %u",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::TrailerSettingsHandler_process_trailer_settings_convertation_failed,
         "TrailerSettingsHandler::process: trailer settings convertation failed"},

        {LogId::CameraDisplayModeHandler_onCameraEvent_event_isCameraPreviewStarted,
         "CameraDisplayModeHandler::onCameraEvent: event='%d',camera='%u',isAnyCam='%d',"
         "TGWDisplayStatus='%d'",
         {DisplayTypeDecInt32{"event"}, DisplayTypeDecUInt8{"camera"}, DisplayTypeBool{"isAnyCam"},
          DisplayTypeBool{"TGWDisplayStatus"}}},

        {LogId::CameraDisplayModeHandler_calculateCameraDispStatForEngMode_camType_cameraDisplaySts,
         "CameraDisplayModeHandler::calculateTgwCameraDispStatForEngMode: camType = '%u', "
         "cameraDisplaySts = '%u'",
         {DisplayTypeDecUInt8{"camType"}, DisplayTypeDecUInt8{"cameraDisplaySts"}}},

        {LogId::SR22CameraDisplayModeHandler_onCameraEvent_event_isCameraPreviewStarted,
         "SR22CameraDisplayModeHandler::onCameraEvent: event='%u',camera='%u',isAnyCam='%d',"
         "TGWDisplayStatus='%d'",
         {DisplayTypeDecUInt8{"event"}, DisplayTypeDecUInt8{"camera"}, DisplayTypeBool{"isAnyCam"},
          DisplayTypeBool{"TGWDisplayStatus"}}},

        {LogId::
             SR22CameraDisplayModeHandler_calculateCameraDispStatForEngMode_camType_cameraDisplaySts,
         "SR22CameraDisplayModeHandler::calculateTgwCameraDispStatForEngMode: camType = '%u', "
         "cameraDisplaySts = '%u'",
         {DisplayTypeDecUInt8{"camType"}, DisplayTypeDecUInt8{"cameraDisplaySts"}}},

        {LogId::SR22CameraDisplayModeHandler_skippedToSendDispNonCameraHavingTarget,
         "SR22CameraDisplayModeHandler::sendDispNonCamera: Skipped to send "
         "DISP_NON_CAMERA having targetcamera = '%d'",
         {DisplayTypeDecInt32{"targercamera"}}},

        {TGWDisplayStatusProvider_getTGWDisplayStatus_tgwCameraDispStat,
         "TGWDisplayStatusProvider::getTGWDisplayStatus: tgwDisplayStatus = '%u'",
         {DisplayTypeDecUInt8{"tgwCameraDispStat"}}},

        {LogId::HighSpeedTimer_onCameraImageShown_camera_is_shown,
         "HighSpeedTimer::onCameraImageShown: Camera %d is shown",
         {DisplayTypeDecInt8{"shownCamera"}}},

        {LogId::HighSpeedTimer_onShiftLeverPositionNotified_shift_position,
         "HighSpeedTimer::onShiftLeverPositionNotified: Shift lever position changed to %u",
         {DisplayTypeDecUInt8{"position"}}},

        {LogId::HighSpeedTimer_onReverseGearStatusNotified_reverse_gear_status,
         "HighSpeedTimer::onReverseGearStatusNotified: Reverse gear status changed to %u",
         {DisplayTypeDecUInt8{"reverseGearStatus"}}},

        {LogId::HighSpeedTimer_process_Started_disabling_timeout,
         "HighSpeedTimer::process: Started disabling timeout"},

        {LogId::HighSpeedTimer_process_Dispatcher_is_not_created,
         "HighSpeedTimer::process: Dispatcher is not created"},

        {LogId::HighSpeedTimer_process_Running_task_by_timeout,
         "HighSpeedTimer::process: Running task by timeout"},

        {LogId::HighSpeedTimer_rejectTimer_call_with_timer_active,
         "HighSpeedTimer::rejectTimer: Called with isTimerActive = %d",
         {DisplayTypeBool{"mIsTimerActive"}}},

        {LogId::PAFeatureProvider_convertToEnum_value,
         "PAFeatureProvider::convertToEnum: PAFeature = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::PAFeatureProvider_convertToEnum_error,
         "PAFeatureProvider::convertToEnum: Couldn't convert '%u' to PAFeature",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DTVFeatureProvider_convertToEnum_value,
         "DTVFeatureProvider::convertToEnum: DTVFeature = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DTVFeatureProvider_convertToEnum_error,
         "DTVFeatureProvider::convertToEnum: Couldn't convert '%u' to DTVFeature",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DTVController_onCameraLaunchButton_Display_view_did_not_arrived_on_time,
         "DTVController::onCameraLaunchButton: Display view did not arrived on time"},

        {LogId::DTVController_onCameraDisplayNotification_Notify_failed,
         "DTVController::onCameraDisplayNotification: Notify failed"},

        {LogId::DTVController_start_Unable_to_show_DTV_image,
         "DTVController::startDtv: Unable to show DTV image"},

        {LogId::DTVController_start_Manual_actor_is_null,
         "DTVController::startDtv: Manual actor is null"},

        {LogId::
             CameraDisplayViewSubscription_convertDisplayView_display_view_has_not_been_converted,
         "CameraDisplayViewSubscription::convertDisplayView: Display view has not been "
         "converted: "
         "%u",
         {DisplayTypeDecUInt8{"view"}}},

        {LogId::CameraDisplayViewSubscription_notificationWork,
         "CameraDisplayViewSubscription::notificationWork: %d, %u",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecUInt8{"view"}}},

        {LogId::TrailerViewSubscription_notificationWork,
         "TrailerViewSubscription::notificationWork: %d, %u, %u",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecUInt8{"info"}, DisplayTypeDecUInt8{"view"}}},

        {LogId::TrailerSettingsStatusSubscription_notificationWork,
         "TrailerSettingsStatusSubscription::notificationWork: %d, %u",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecUInt8{"status"}}},

        {LogId::TrailerSettingsSubscription_notificationWork,
         "TrailerSettingsSubscription::notificationWork: %d, %u, %u, %u, %u ",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecUInt16{"height"},
          DisplayTypeDecUInt16{"width"}, DisplayTypeDecUInt16{"length"},
          DisplayTypeDecUInt8{"type"}}},

        {LogId::TTMModuleProvider_isTTMModuleAvailable_present,
         "TTMModuleProvider::isTTMModuleAvailable: present"},

        {LogId::TTMModuleProvider_isTTMModuleAvailable_absent,
         "TTMModuleProvider::isTTMModuleAvailable: absent"},

        {LogId::TTMModuleProvider_isTTMModuleAvailable_getByte_error,
         "TTMModuleProvider::isTTMModuleAvailable: getByte error"},

        {LogId::BedExtenderHandler_process_Data_size_is_wrong,
         "BedExtenderHandler::process: data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::BedExtenderHandler_process_Data_BedExtenderFailSts_Fail_Present,
         "BedExtenderHandler::process: Data BedExtenderFailSts Fail Present"},

        {LogId::BedExtenderHandler_process_Data_data_is,
         "BedExtenderHandler::process: data is BedExtenderSts = '%X', "
         "IncompleteBedExtenderSts = '%X'",
         {DisplayTypeHexUInt8{"data"}, DisplayTypeHexUInt8{"data"}}},

        {LogId::BedExtenderHandler_process_Data_not_active,
         "BedExtenderHandler::process: not active"},

        {LogId::BedExtenderHandler_process_failed_to_enable_bed_extender,
         "BedExtenderHandler::process: Failed to enable bed extender"},

        {LogId::BedExtenderHandler_process_failed_to_disable_bed_extender,
         "BedExtenderHandler::process: Failed to disable bed extender"},

        {LogId::BedExtenderHandler_process_bedExtender_actor_is_null,
         "BedExtenderHandler::process: bedExtender actor is null"},

        {LogId::MeDevinfoReader_ctor_Open_file_error,
         "MeDevinfoReader::ctor: Open file error: %s",
         {DisplayTypeString{128, "path"}}},

        {LogId::MeDevinfoReader_ctor_Path_is_empty, "MeDevinfoReader::ctor: Path is empty"},

        {LogId::MeDevinfoReader_getSubpartitionData_Subpartition_was_not_found,
         "MeDevinfoReader::getSubpartitionData: Subpartition was not found"},

        {LogId::MeDevinfoReader_getSubpartitionData_readed_data,
         "MeDevinfoReader::getSubpartitionData: data were readed"},

        {LogId::MeDevinfoReader_findSubpartitionData_Accepted_signature_size_is_wrong,
         "MeDevinfoReader::findSubpartitionData: Accepted signature size is wrong"},

        {LogId::MeDevinfoReader_findSubpartitionData_no_file_wrapper,
         "MeDevinfoReader::findSubpartitionData: file wrapper pointer is null"},

        {LogId::MeDevinfoReader_findSubpartitionData_Signature_search_failed,
         "MeDevinfoReader::findSubpartitionData: Signature search failed: %s",
         {DisplayTypeString{8, "signature"}}},

        {LogId::MeDevinfoReader_findSubpartitionData_Subpartition_is_truncated,
         "MeDevinfoReader::findSubpartitionData: Subpartition is truncated"},

        {LogId::MeDevinfoReader_readSubpartitionSignature_no_file_wrapper,
         "MeDevinfoReader::readSubpartitionSignature: file wrapper pointer is null"},

        {LogId::MeDevinfoReader_readSubpartitionData_no_file_wrapper,
         "MeDevinfoReader::readSubpartitionData: file wrapper pointer is null"},

        {LogId::MeDevinfoReader_skipSubpartitionData_no_file_wrapper,
         "MeDevinfoReader::skipSubpartitionData: file wrapper pointer is null"},

        {LogId::CameraConfiguration_onCameraEvent_collectSettingsIsFalse,
         "CameraConfiguration::onCameraEvent: Collect settings is false"},

        {LogId::CameraConfiguration_onCameraEvent_restoreSettingsIsFalse,
         "CameraConfiguration::onCameraEvent: Restore settings is false"},

        {LogId::CameraSubpartitionData_ctor_wrongSubpartitionDataSize,
         "CameraSubpartitionData::ctor: wrong subpartition data size: expected - '%d', actual - "
         "'%d'",
         {DisplayTypeDecInt32{"expectedSize"}, DisplayTypeDecInt32{"actualSize"}}},

        {LogId::CameraSubpartitionData_ctor_parsedParameters,
         "CameraSubpartitionData::ctor: parsedParameters: cameraType - '%s', resolutionWidth - "
         "'%d', resolutionHeight - '%d',csiSetting - '%d', clippingBottom - '%d', clippingTop - "
         "'%d', clippingLeft - '%d', clippingRight - '%d'",
         {DisplayTypeString{128, "cameraType"}, DisplayTypeDecInt32{"resolutionWidth"},
          DisplayTypeDecInt32{"resolutionHeight"}, DisplayTypeDecInt32{"csiSetting"},
          DisplayTypeDecInt32{"clippingBottom"}, DisplayTypeDecInt32{"clippingTop"},
          DisplayTypeDecInt32{"clippingLeft"}, DisplayTypeDecInt32{"clippingRight"}}},

        {LogId::CameraSubpartitionData_parseCameraType_failToParseCameraType,
         "CameraSubpartitionData::parseCameraType: fail to parse camera type: read result - '%u'",
         {DisplayTypeDecUInt32{"expectedFieldsNb"}}},

        {LogId::CameraSubpartitionData_parseImageParameters_wrongDataFieldsCount,
         "CameraSubpartitionData::parseImageParameters: wrong data fields count: expected - '%d', "
         "actual - '%d'",
         {DisplayTypeDecInt32{"expectedFieldsNb"}, DisplayTypeDecInt32{"actualFieldsNb"}}},

        {LogId::CameraSubpartitionData_isValid_currentParameters,
         "CameraSubpartitionData::isValid: currentParameters: cameraType - '%s', resolutionWidth - "
         "'%d', resolutionHeight - '%d',csiSetting - '%d', clippingBottom - '%d', clippingTop - "
         "'%d', clippingLeft - '%d', clippingRight - '%d'",
         {DisplayTypeString{128, "cameraType"}, DisplayTypeDecInt32{"resolutionWidth"},
          DisplayTypeDecInt32{"resolutionHeight"}, DisplayTypeDecInt32{"csiSetting"},
          DisplayTypeDecInt32{"clippingBottom"}, DisplayTypeDecInt32{"clippingTop"},
          DisplayTypeDecInt32{"clippingLeft"}, DisplayTypeDecInt32{"clippingRight"}}},

        {LogId::LVDSSchedulerController_processVideoMissing_videoMissingStopGatewayLoop,
         "LVDSSchedulerController::processVideoMissing: Video is missing. Stop gateway loop"},

        {LogId::LVDSSchedulerController_processVideoRestore_videoRestoreStartGatewayLoop,
         "LVDSSchedulerController::processVideoRestore: Video restored. Start gateway loop"},

        {LogId::LVDSSchedulerController_onCameraStateChanged_videoMissing,
         "LVDSSchedulerController::onCameraStateChanged: Video missing"},

        {LogId::LVDSSchedulerController_processVideoRestore_noNeedToRunLoop,
         "LVDSSchedulerController::processVideoRestore: No need to run gateway loop"},

        {LogId::LVDSSchedulerController_processVideoRestore_gatewayLoopRunning,
         "LVDSSchedulerController::processVideoRestore: Gateway loop is already running"},

        {LogId::LVDSSchedulerController_processVideoRestore_updateLoopRunning,
         "LVDSSchedulerController::processVideoRestore: Firmware update loop is already "
         "running"},

        {LogId::LVDSSchedulerController_onCameraStateChanged_startGateway,
         "LVDSSchedulerController::onCameraStateChanged: Start gateway loop"},

        {LogId::LVDSSchedulerController_onCameraStateChanged_stopGateway,
         "LVDSSchedulerController::onCameraStateChanged: Stop gateway loop"},

        {LogId::LVDSSchedulerController_onFirmwareLoopStateChanged_updateLoopAlreadyRunning,
         "LVDSSchedulerController::onFirmwareLoopStateChanged: Update loop already running"},

        {LogId::LVDSSchedulerController_onFirmwareLoopStateChanged_startUpdateLoop,
         "LVDSSchedulerController::onFirmwareLoopStateChanged: Start update loop"},

        {LogId::LVDSSchedulerController_onFirmwareLoopStateChanged_stopUpdateLoop,
         "LVDSSchedulerController::onFirmwareLoopStateChanged: Stop update loop"},

        {LogId::LVDSSchedulerController_onFirmwareLoopStateChanged_lvdsCommunicationNotStarted,
         "LVDSSchedulerController::onFirmwareLoopStateChanged: LVDS communication is not "
         "started"},

        {LogId::LVDSSchedulerController_onQCarCamEvent,
         "LVDSSchedulerController::onQCarCamEvent: payload=%u",
         {DisplayTypeDecUInt32{"payload"}}},

        {LogId::FirmwareResponseMsg_send_couldntReceivedFirmwareMsg,
         "FirmwareResponseMsg::send: Couldn't received firmware message"},

        {LogId::FirmwareResponseMsg_send_receivedInvalidData,
         "FirmwareResponseMsg::send: Received invalid data (size='%u') from camera",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::FirmwareResponseMsg_send_couldntSentResponseMsgToVCPU,
         "FirmwareResponseMsg::send: couldn't sent response msg to VCPU"},

        {LogId::FirmwareUpdateManager_onFirmwareUpdateRequest_nullPtr,
         "FirmwareUpdateManager::onFirmwareUpdateRequest: dispatcher ptr is null"},

        {LogId::FirmwareUpdateManager_onFirmwareUpdateCompleted_nullPtr,
         "FirmwareUpdateManager::onFirmwareUpdateCompleted: dispatcher ptr is null"},

        {LogId::ChatteringStopView_start_Manual_view_is_not_supported,
         "ChatteringStopView::start: Manual view is not supported"},

        {LogId::ChatteringStopView_stop_Manual_actor_is_null,
         "ChatteringStopView::stop: Manual actor is null"},

        {LogId::DefaultCameraClippingProvider_getCameraClipping_Camera_subpartition_is_invalid,
         "DefaultCameraClippingProvider::getCameraClipping: Camera subpartition is invalid"},

        {LogId::DefaultCameraClippingProvider_getCameraClipping_Resetting_to_zero_clipping,
         "DefaultCameraClippingProvider::getCameraClipping: Resetting to zero clipping"},

        {LogId::DefaultCameraClippingProvider_getCameraClipping_resolution_obtained,
         "DefaultCameraClippingProvider::getCameraClipping: Resolution %dx%d has been read "
         "from me-devinfo",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt32{"height"}}},

        {LogId::DefaultCameraClippingProvider_ctor_Undefined_carline,
         "DefaultCameraClippingProvider::ctor: Undefined carline %u",
         {DisplayTypeDecUInt8{"carline"}}},

        {LogId::
             DefaultCameraClippingProvider_checkClippingRange_Checker_misconfigured_undefined_carline,
         "DefaultCameraClippingProvider::checkClippingRange: Checker misconfigured undefined "
         "carline"},

        {LogId::
             DefaultCameraClippingProvider_checkClippingRange_Camera_clipping_top_is_not_between_and,
         "DefaultCameraClippingProvider::checkClippingRange: Camera clipping top (%d)"
         "is not between %d and %d",
         {DisplayTypeDecInt32{"top"}, DisplayTypeDecInt32{"from"}, DisplayTypeDecInt32{"to"}}},

        {LogId::
             DefaultCameraClippingProvider_checkClippingRange_Camera_clipping_bottom_is_not_between_and,
         "DefaultCameraClippingProvider::checkClippingRange: Camera clipping bottom (%d)"
         "is not between %d and %d",
         {DisplayTypeDecInt32{"bottom"}, DisplayTypeDecInt32{"from"}, DisplayTypeDecInt32{"to"}}},

        {LogId::
             DefaultCameraClippingProvider_checkClippingRange_Camera_clipping_left_is_not_between_and,
         "DefaultCameraClippingProvider::checkClippingRange: Camera clipping left (%d)"
         "is not between %d and %d",
         {DisplayTypeDecInt32{"left"}, DisplayTypeDecInt32{"from"}, DisplayTypeDecInt32{"to"}}},

        {LogId::
             DefaultCameraClippingProvider_checkClippingRange_Camera_clipping_right_is_not_between_and,
         "DefaultCameraClippingProvider::checkClippingRange: Camera clipping right (%d)"
         "is not between %d and %d",
         {DisplayTypeDecInt32{"right"}, DisplayTypeDecInt32{"from"}, DisplayTypeDecInt32{"to"}}},

        {LogId::DefaultCameraClippingProvider_checkClippingRange_Clipping_is_not_in_normal_range,
         "DefaultCameraClippingProvider::checkClippingRange: Clipping is not in normal_range:"
         "%u, %u, %u, %u",
         {DisplayTypeDecUInt32{"top"}, DisplayTypeDecUInt32{"bottom"}, DisplayTypeDecUInt32{"left"},
          DisplayTypeDecUInt32{"right"}}},

        {LogId::
             DefaultCameraClippingProvider_checkAccordanceToResolution_Clipping_does_not_fit_to_horizontal_resolution,
         "DefaultCameraClippingProvider::checkAccordanceToResolution: "
         "Clipping resolution %d %d does not fit to horizontal resolution %d",
         {DisplayTypeDecInt32{"clipping left"}, DisplayTypeDecInt32{"clipping right"},
          DisplayTypeDecInt32{"horizontal resolution"}}},

        {LogId::
             DefaultCameraClippingProvider_checkAccordanceToResolution_Clipping_does_not_fit_to_vertical_resolution,
         "DefaultCameraClippingProvider::checkAccordanceToResolution: "
         "Clipping resolution %d %d does not fit to vertical resolution %d",
         {DisplayTypeDecInt32{"clipping top"}, DisplayTypeDecInt32{"clipping bottom"},
          DisplayTypeDecInt32{"vertical resolution"}}},

        {LogId::CameraSystemHandler_enableCameraRole,
         "CameraSystemHandler::enableCameraRole: enable camera role"},

        {LogId::CameraSystemHandler_setPowerOn,
         "CameraSystemHandler::setPowerOn: power = '%d'",
         {DisplayTypeBool{"power"}}},

        {LogId::CameraSystemHandler_setPowerOn_vcpu_state,
         "CameraSystemHandler::setPowerOn: vcpu on = '%d'",
         {DisplayTypeBool{"vcpuOn"}}},

        {LogId::CameraSystemHandler_onIgnStatusChanged,
         "CameraSystemHandler::onIgnStatusChanged: ignition = '%d'",
         {DisplayTypeBool{"ignition"}}},

        {LogId::CameraSystemHandler_onIgnStatusChanged_camera_control_state,
         "CameraSystemHandler::onIgnStatusChanged: camera control open = '%d'",
         {DisplayTypeBool{"open"}}},

        {LogId::CameraSystemHandler_updateSysActor,
         "CameraSystemHandler::updateSysActor: sys. actor state = "
         "'%d'",
         {DisplayTypeBool{"state"}}},

        {LogId::CmdStorage_addListeners_Duplicated_listener,
         "CmdStorage::addListeners: Tried to add a duplicated listener of command '%s'",
         {DisplayTypeString{10, "cmd"}}},

        {LogId::CameraRenderer_recalculateSurfaceSize_incorrectSurfaceWidth,
         "CameraRenderer::recalculateSurfaceSize: Surface width '%d' is incorrect, target "
         "camera "
         "'%u'",
         {DisplayTypeDecInt32{"displayWidth"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::VcpuReverseGearEventUnit_ctor_entering,
         "VcpuReverseGearEventUnit::VcpuReverseGearEventUnit: starting"},

        {LogId::CameraRenderer_recalculateSurfaceSize_incorrectSurfaceHeight,
         "CameraRenderer::recalculateSurfaceSize: Surface height '%d' is incorrect, target "
         "camera "
         "'%u'",
         {DisplayTypeDecInt32{"displayHeight"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateSurfaceSize_incorrectSurfaceSize,
         "CameraRenderer::updateSurfaceSize: Incorrect surface size. Width: '%d'. Height: "
         "'%d', "
         "target camera '%d'",
         {DisplayTypeDecInt32{"surfaceWidth"}, DisplayTypeDecInt32{"surfaceHeight"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateSurfaceSize_updateSurfaceSize,
         "CameraRenderer::updateSurfaceSize: Update surface size to: width='%d', height='%d', "
         "target camera '%d'",
         {DisplayTypeDecInt32{"surfaceWidth"}, DisplayTypeDecInt32{"surfaceHeight"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateCameraPosition_FailedToSetPosition,
         "CameraRenderer::updateCameraPosition: Failed to set camera surface position: Camera "
         "position: X:'%d' Y:'%d', target camera '%d'",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt32{"height"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraRenderer_updateCameraPosition_UpdateCameraPositionTo,
         "CameraRenderer::updateCameraPosition: Update camera position to: X:'%d' Y:'%d', "
         "target "
         "camera '%d'",
         {DisplayTypeDecInt32{"width"}, DisplayTypeDecInt32{"height"},
          DisplayTypeDecInt8{"target camera"}}},

        {LogId::BackgroundSurfaceHolder_processBackground_SurfaceWindowIsNULL,
         "BackgroundSurfaceHolder::processBackground: Surface window is NULL"},

        {LogId::BackgroundSurfaceHolder_processBackground_FailedToSetBufferGeometry,
         "BackgroundSurfaceHolder::processBackground: Failed to set buffer geometry"},

        {LogId::BackgroundSurfaceHolder_processBackground_FailedToLockWindow,
         "BackgroundSurfaceHolder::processBackground: Failed to lock window"},

        {LogId::BackgroundSurfaceHolder_processBackground_FailedToUnlockAndPostToNativeWindow,
         "BackgroundSurfaceHolder::processBackground: Failed to unlock and post to native "
         "window"},

        {LogId::CameraIconManager_addCameraIconStatusListener,
         "CameraIconManager::addCameraIconStatusListener:"},

        {LogId::CameraIconManager_removeCameraIconStatusListener,
         "CameraIconManager::removeCameraIconStatusListener:"},

        {LogId::CameraIconManager_onCameraIconStatusChange,
         "CameraIconManager::onCameraIconStatusChange: cameraIconStatus = '%d'",
         {DisplayTypeDecInt32{"cameraIconStatus"}}},

        {LogId::CameraIconManager_getRegistrationWork,
         "CameraIconManager::getRegistrationWork: cameraIconStatus = '%d'",
         {DisplayTypeDecInt32{"cameraIconStatus"}}},

        {LogId::CameraIconManager_notificationWork,
         "CameraIconManager::notificationWork: handler = '%d', cameraIconStatus = '%d'",
         {DisplayTypeDecInt32{"handler"}, DisplayTypeDecInt32{"cameraIconStatus"}}},

        {LogId::CameraEventSubscription_addCameraEventListener_Insertion_failed,
         "CameraEventSubscription::addCameraEventListener: Insertion failed"},

        {LogId::CameraEventSubscription_removeCameraEventListener_Erase_failed,
         "CameraEventSubscription::removeCameraEventListener: Erase failed"},

        {LogId::BodyStyleProvider_convertToEnum_value,
         "BodyStyleProvider::convertToEnum: read value = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::BodyStyleProvider_convertToEnum_error,
         "BodyStyleProvider::convertToEnum: Couldn't '%u' convert",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::ChassisTypeProvider_convertToEnum_value,
         "ChassisTypeProvider::convertToEnum: read value = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::TCaseTypeProvider_convertToEnum_value,
         "TCaseTypeProvider::convertToEnum: read value = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::TCaseTypeProvider_convertToEnum_error,
         "TCaseTypeProvider::convertToEnum: Couldn't '%u' convert",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::OffRoadProvider_convertToEnum_value,
         "OffRoadProvider::convertToEnum: read value = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::OffRoadProvider_convertToEnum_error,
         "OffRoadProvider::convertToEnum: Couldn't '%u' convert",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DuallyPresentProvider_convertToEnum_value,
         "DuallyPresentProvider::convertToEnum: read value = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DuallyPresentProvider_convertToEnum_error,
         "DuallyPresentProvider::convertToEnum: Couldn't '%u' convert",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DisplayResolutionHolder_findResolution_invalidRadioDisplayType,
         "DisplayResolutionHolder::findResolution: Received invalid RadioDisplayType=%u",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DisplayResolutionHolder_findResolution_invalidRadioDisplayType,
         "DisplayResolutionHolder::findResolution: Received invalid RadioDisplayType=%u",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DefaultConfigDrvcGenerator_provideDisplayResolution_invalidCameraResolution,
         "DefaultConfigDrvcGenerator::provideDisplayResolution: invalid camera resolution"},

        {LogId::DefaultConfigGenerator_provideDisplayResolution_invalidCameraResolution,
         "DefaultConfigGenerator::provideDisplayResolution: invalid camera resolution"},

        {LogId::DefaultConfigFfcSvcGenerator_provideDisplayResolution_invalidCameraResolution,
         "DefaultConfigFfcSvcGenerator::provideDisplayResolution: invalid camera resolution"},

        {LogId::QCarCamAdapter_receive_QCarCamWrapper_is_null,
         "QCarCamAdapter::receive: QCarCamWrapper is null"},

        {LogId::QCarCamAdapter_send_QCarCamWrapper_is_null,
         "QCarCamAdapter::send: QCarCamWrapper is null"},

        {LogId::CameraOptionsManager_addCameraOptionsStatusListener,
         "CameraOptionsManager::addCameraOptionsStatusListener"},

        {LogId::CameraOptionsManager_removeCameraOptionsStatusListener,
         "CameraOptionsManager::removeCameraOptionsStatusListener"},

        {LogId::CameraOptionsManager_start,
         "CameraOptionsManager::start: camera '%d', view '%d'",
         {DisplayTypeDecInt8{"camera"}, DisplayTypeDecInt32{"view"}}},

        {LogId::CameraOptionsManager_start_illegal_argument,
         "CameraOptionsManager::start: Illegal_argument '%d'",
         {DisplayTypeDecInt32{"targetCamera"}}},

        {LogId::CameraOptionsManager_start_success,
         "CameraOptionsManager::start: new target %d",
         {DisplayTypeDecInt32{"target"}}},

        {LogId::CameraOptionsManager_start_failed,
         "CameraOptionsManager::start: failed to set target %d",
         {DisplayTypeDecInt32{"target"}}},

        {LogId::CameraOptionsController_start_blocked_by_ignition,
         "CameraOptionsController::start: start is blocked by ignition,  camera '%d'",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::CameraOptionsController_start_blocked_by_reverse_deb_delay,
         "CameraOptionsController::start: start is blocked by reverse deb delay,  camera '%d'",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::CameraOptionsController_start_blocked_by_auto_mode_completion,
         "CameraOptionsController::start: start is blocked by auto mode completion,  camera '%d'",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::CameraOptionsController_start_blocked_by_chattering_completion,
         "CameraOptionsController::start: start is blocked by chattering completion,  camera '%d'",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::CameraOptionsController_start_blocked_by_high_speed_timer_completion,
         "CameraOptionsController::start: start is blocked by high speed timer completion,  camera "
         "'%d'",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::CameraOptionsController_start_cameraSwitchController_nullptr,
         "CameraOptionsController::start: cameraSwitchController for camera '%d' is nullptr",
         {DisplayTypeDecInt32{"targetCamera"}}},

        {LogId::CameraOptionsController_start_illegal_argument,
         "CameraOptionsController::start: Illegal_argument '%d'",
         {DisplayTypeDecInt32{"targetCamera"}}},

        {LogId::CameraOptionsController_onIgnStatusChanged,
         "CameraOptionsController::onIgnStatusChanged: ignition = '%d'",
         {DisplayTypeBool{"ignition"}}},

        {LogId::CameraOptionsManager_addTrailerViewListener,
         "CameraOptionsManager::addTrailerViewListener"},

        {LogId::
             CameraOptionsManager_addTrailerViewListener_trailer_view_notifications_are_not_supported,
         "CameraOptionsManager::addTrailerViewListener: Trailer view notifications are not "
         "supported"},

        {LogId::CameraOptionsManager_removeTrailerViewListener,
         "CameraOptionsManager::removeTrailerViewListener"},

        {LogId::
             CameraOptionsManager_removeTrailerViewListener_trailer_view_notifications_are_not_supported,
         "CameraOptionsManager::removeTrailerViewListener: Trailer view notifications are not "
         "supported"},

        {LogId::CameraOptionsManager_setTrailerViewSubscription,
         "CameraOptionsManager::setTrailerViewSubscription"},

        {LogId::CameraOptionsController_setViewSynchronizer,
         "CameraOptionsController::setViewSynchronizer"},

        {LogId::CameraOptionsManager_setTrailerSettingManager,
         "CameraOptionsManager::setTrailerSettingManager"},

        {LogId::CameraOptionsController_start_default_view,
         "CameraOptionsController::start: start default view"},

        {LogId::CameraOptionsController_start_is_not_traier_camera_target,
         "CameraOptionsController::start: is not trailer camera target %d",
         {DisplayTypeDecInt32{"target"}}},

        {LogId::CameraOptionsController_start_view_synchronizer_is_nullptr,
         "CameraOptionsController::start: view synchronizer is nullptr"},

        {LogId::CameraOptionsController_start_request_view_failed,
         "CameraOptionsController::start: start request view failed %d",
         {DisplayTypeDecInt32{"view"}}},

        {LogId::CameraOptionsController_isTrailerSVC_wrong_orderedOptions_size,
         "CameraOptionsController::isTrailerSVC: wrong ordered options vector size %u",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::CameraOptionsManager_getTrailerSettingManager,
         "CameraOptionsManager::getTrailerSettingManager"},

        {LogId::CameraOptionsManager_getTrailerSettingManager_aidl_return_is_null,
         "CameraOptionsManager::getTrailerSettingManager: aidl return is null"},

        {LogId::CameraOptionsManager_getTrailerSettingManager_Trailer_settings_is_not_supported,
         "CameraOptionsManager::getTrailerSettingManager: trailer settings is not supported"},

        {LogId::TrailerSettingsManager_addTrailerSettingsListener,
         "TrailerSettingsManager::addTrailerSettingsListener"},

        {LogId::
             TrailerSettingsManager_addTrailerSettingsListener_trailer_settings_listener_is_nullptr,
         "TrailerSettingsManager::addTrailerSettingsListener: Trailer settings listener is "
         "nullptr"},

        {LogId::TrailerSettingsManager_removeTrailerSettingsListener,
         "TrailerSettingsManager::removeTrailerSettingsListener"},

        {LogId::
             TrailerSettingsManager_removeTrailerSettingsListener_trailer_settings_listener_is_nullptr,
         "TrailerSettingsManager::removeTrailerSettingsListener: Trailer settings listener is "
         "nullptr"},

        {LogId::TrailerSettingsManager_addTrailerSettingsStatusListener,
         "TrailerSettingsManager::addTrailerSettingsStatusListener"},

        {LogId::
             TrailerSettingsManager_addTrailerSettingsStatusListener_trailer_status_settings_listener_is_nullptr,
         "TrailerSettingsManager::addTrailerSettingsStatusListener: Trailer status settings "
         "listener is nullptr"},

        {LogId::TrailerSettingsManager_removeTrailerSettingsStatusListener,
         "TrailerSettingsManager::removeTrailerSettingsStatusListener"},

        {LogId::
             TrailerSettingsManager_removeTrailerSettingsStatusListener_trailer_status_settings_listener_is_nullptr,
         "TrailerSettingsManager::removeTrailerSettingsStatusListener: Trailer status settings "
         "listener is nullptr"},

        {LogId::TrailerSettingsManager_setTrailerSettings,
         "TrailerSettingsManager::setTrailerSettings: %u, %u, %u, %u",
         {DisplayTypeDecUInt16{"height"}, DisplayTypeDecUInt16{"width"},
          DisplayTypeDecUInt16{"length"}, DisplayTypeDecUInt8{"type"}}},

        {LogId::TrailerSettingsManager_setTrailerSettings_notification_filed,
         "TrailerSettingsManager::setTrailerSettings: notification filed"},

        {LogId::TrailerSettingsManager_getConnectedStatus,
         "TrailerSettingsManager::getConnectedStatus: get trailer connected status"},

        {LogId::
             TrailerSettingsManager_getConnectedStatus_Cant_return_connected_status_aidl_return_is_null,
         "TrailerSettingsManager::getConnectedStatus: can't return connected status aidl "
         "return is "
         "null"},

        {LogId::TrailerSettingsManager_getConnectedStatus_Returning_connected_status,
         "TrailerSettingsManager::getConnectedStatus: Return trailer connected status - %u",
         {DisplayTypeDecUInt32{"status"}}},

        {LogId::CameraOptionsStatusSubscription_cameraEventToCameraStatus_DidntConvert,
         "CameraOptionsStatusSubscription::cameraEventToCameraStatus: didn't convert "
         "camera event '%d' to camera status",
         {DisplayTypeDecInt32{"value"}}},

        {LogId::CameraOptionsStatusSubscription_cameraEventToCameraStatus,
         "CameraOptionsStatusSubscription::cameraEventToCameraStatus: converted camera "
         "event '%d' to camera status '%d'",
         {DisplayTypeDecInt32{"cameraEvent"}, DisplayTypeDecInt32{"cameraStatus"}}},

        {LogId::CameraOptionsStatusSubscription_notificationWork,
         "CameraOptionsStatusSubscription::notificationLambda: notifying listener '%d' "
         "that status = '%d' for camera = '%d'",
         {DisplayTypeDecInt32{"handle"}, DisplayTypeDecInt32{"status"},
          DisplayTypeDecInt32{"camera"}}},

        {LogId::InternalCameraEventSubscription_addCameraEventListener_Insertion_failed,
         "InternalCameraEventSubscription::addCameraEventListener: Insertion failed"},

        {LogId::InternalCameraEventSubscription_removeCameraEventListener_Erase_failed,
         "InternalCameraEventSubscription::removeCameraEventListener: Erase failed"},

        {LogId::CameraImageShownFilter_addCameraEventListener_Insertion_failed,
         "CameraImageShownFilter::addCameraEventListener: Insertion failed"},

        {LogId::CameraImageShownFilter_removeCameraEventListener_Erase_failed,
         "CameraImageShownFilter::removeCameraEventListener: Erase failed"},

        {LogId::CameraUnitFactory_createCameraUnit_for_main_camera,
         "CameraUnitFactory::createCameraUnit: for main camera %u, target camera %d",
         {DisplayTypeDecUInt8{"main camera"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraUnitFactory_createCameraUnit_for_sub_camera,
         "CameraUnitFactory::createCameraUnit: for sub camera %u, target camera %d",
         {DisplayTypeDecUInt8{"sub camera"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraUnitFactory_createCameraUnit_failed_to_create_CameraUnit,
         "CameraUnitFactory::createCameraUnit: failed to create CameraUnit for camera %d, "
         "wrong video input type",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchControllerFactory_createCameraSwitchController_failed_to_add_CameraUnit,
         "CameraUnitFactory::createCameraSwitchController: failed to add CameraUnit for camera "
         "%d",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchControllerFactory_createCameraSwitchController_wrong_sub_cameras_number,
         "CameraUnitFactory::createCameraSwitchController: wrong sub cameras number %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::CameraSwitchControllerFactory_createCameraSwitchController_creating_sub_camera_unit,
         "CameraUnitFactory::createCameraSwitchController: creating sub camera unit for "
         "optionType = %u, and cameraTarget = %d",
         {DisplayTypeDecUInt8{"optionType"}, DisplayTypeDecInt8{"cameraTarget"}}},

        {LogId::CameraSwitchController_putCamera_add_camera_unit_item,
         "CameraSwitchController::putCamera: Add camera unit item %d",
         {DisplayTypeDecInt32{"item"}}},

        {LogId::CameraSwitchController_setTargetCamera,
         "CameraSwitchController::setTargetCamera: '%d'",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::CameraSwitchController_stopCurrentCamera,
         "CameraSwitchController::stopCurrentCamera: current shown camera = '%d', previous "
         "camera = '%d', targerCamera = '%d', isAutoModeActivated = '%d', isChatteringActivated = "
         "'%d'",
         {DisplayTypeDecInt32{"shownCamera"}, DisplayTypeDecInt32{"prevCamera"},
          DisplayTypeDecInt32{"targerCamera"}, DisplayTypeBool{"isAutoModeActivated"},
          DisplayTypeBool{"isChatteringActivated"}}},

        {LogId::CameraSwitchController_stopCurrentCamera_camera_mode_context_is_null,
         "CameraSwitchController::stopCurrentCamera: CameraModeContext is null"},

        {LogId::CameraSwitchController_stopCurrentCamera_reject_camera_stop,
         "CameraSwitchController::stopCurrentCamera: reject camera to stop as another camera is "
         "pending"},

        {LogId::CameraSwitchController_stopCurrentCamera_reject_closing_chmsl_in_auto_mode,
         "CameraSwitchController::stopCurrentCamera: closing CHMSL in Auto mode was rejected"},

        {LogId::CameraSwitchController_stopCurrentCamera_close_chmsl_within_chattering,
         "CameraSwitchController::stopCurrentCamera: close CHMSL within Chattering or that wasn't "
         "started from Main camera"},

        {LogId::
             CameraSwitchController_stopCurrentCamera_close_optional_camera_when_main_camera_wasnt_activated,
         "CameraSwitchController::stopCurrentCamera: close Optional camera that wasn't started "
         "from Main camera"},

        {LogId::CameraSwitchController_stopCurrentCamera_close_saved_chmsl,
         "CameraSwitchController::stopCurrentCamera: close saved CHMSL"},

        {LogId::CameraSwitchController_stopCurrentCamera_close_trailer_started_from_svc,
         "CameraSwitchController::stopCurrentCamera: close Trailer started from SVC"},

        {LogId::CameraSwitchController_stopCurrentCamera_close_chmsl,
         "CameraSwitchController::stopCurrentCamera: close CHMSL"},

        {LogId::CameraSwitchController_stopCurrentCamera_close_current_drvc,
         "CameraSwitchController::stopCurrentCamera: close current DRVC"},

        {LogId::CameraSwitchController_stopCurrentCamera_close_current_arvc,
         "CameraSwitchController::stopCurrentCamera: close current ARVC"},

        {LogId::CameraSwitchController_open, "CameraSwitchController::open"},

        {LogId::CameraSwitchController_close, "CameraSwitchController::close"},

        {LogId::CameraSwitchController_onTrailerDisplayNotification_trailer_camera_is_not_active,
         "CameraSwitchController::onTrailerDisplayNotification: trailer camera is not active"},

        {LogId::CameraSwitchController_onTrailerDisplayNotification_cant_stop_trailer_camera,
         "CameraSwitchController::onTrailerDisplayNotification: cant stop trailer camera"},

        {LogId::CameraSwitchController_onTrailerConnectedStatus_trailer_camera_is_not_active,
         "CameraSwitchController::onTrailerConnectedStatus: trailer camera is not active"},

        {LogId::CameraSwitchController_onTrailerConnectedStatus_cant_stop_trailer_camera,
         "CameraSwitchController::onTrailerConnectedStatus: cant stop trailer camera"},

        {LogId::CameraSwitchController_onCameraEvent,
         "CameraSwitchController::onCameraEvent: event = '%d', camera = '%d', target camera = "
         "'%d', previous camera = '%d'",
         {DisplayTypeDecInt32{"event"}, DisplayTypeDecInt8{"camera"},
          DisplayTypeDecInt32{"target_camera"}, DisplayTypeDecInt32{"previous_camera"}}},

        {LogId::CameraSwitchController_showCameraSurface_show_camera_surface,
         "CameraSwitchController::showCameraSurface: show camera '%d' surface",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchController_showCameraSurface_cant_find_camera_unit,
         "CameraSwitchController::showCameraSurface: cant find camera unit '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchController_hideCameraSurface_cant_find_camera_unit,
         "CameraSwitchController::hideCameraSurface: cant find camera unit '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchController_hideCameraSurface_hide_camera_surface,
         "CameraSwitchController::hideCameraSurface: hide camera '%d' surface",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchController_getCameraOpenStatus_camera_status,
         "CameraSwitchController::getCameraOpenStatus: camera '%d' status '%u'",
         {DisplayTypeDecInt8{"camera"}, DisplayTypeDecUInt8{"status"}}},

        {LogId::CameraSwitchController_showTargetCamera_cant_show_camera_surface,
         "CameraSwitchController::showTargetCamera: can't show camera '%d' surface",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchController_showTargetCamera_skip_camera_is_already_shown,
         "CameraSwitchController::showTargetCamera: skip '%d' is already shown '%d'",
         {DisplayTypeDecInt8{"camera"}, DisplayTypeDecInt8{"showncamera"}}},

        {LogId::CameraSwitchController_showTargetCamera_skip_camera_is_not_target,
         "CameraSwitchController::showTargetCamera: skip '%d' is not target '%d'",
         {DisplayTypeDecInt8{"camera"}, DisplayTypeDecInt8{"targetcamera"}}},

        {LogId::CameraSwitchController_showTargetCamera_cant_hide_previous_camera_surface,
         "CameraSwitchController::showTargetCamera: can't hide previous camera '%d' surface",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchController_hideTargetCamera_cant_hide_current_camera_surface,
         "CameraSwitchController::hideTargetCamera: can't hide current camera '%d' surface, "
         "target camera '%d'",
         {DisplayTypeDecInt8{"camera"}, DisplayTypeDecInt8{"target camera"}}},

        {LogId::CameraSwitchController_hideTargetCamera_invalid_camera_value,
         "CameraSwitchController::hideTargetCamera: invalid camera value '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchController_hideTargetCamera_waiting_for_target_camera_to_show,
         "CameraSwitchController::hideTargetCamera: waiting for target camera to show previous "
         "camera = '%d', targetCamera = '%d'",
         {DisplayTypeDecInt8{"camera"}, DisplayTypeDecInt8{"targetCamera"}}},

        {LogId::CameraSwitchController_onVideoInputStatusChange,
         "CameraSwitchController::onVideoInputStatusChange: status = '%d', camera = '%d'",
         {DisplayTypeDecUInt8{"status"}, DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchController_onSurfacesRecovered_reset_shown_camera,
         "CameraSwitchController::onSurfacesRecovered: reset shown camera = '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraSwitchController_resetState, "CameraSwitchController::resetState: "},

        {LogId::CameraSwitchController_isAllCamerasClosed_unitTargetCamera,
         "CameraSwitchController::isAllCamerasClosed: unit target camera '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::MeVehicleLineProvider_getMeVehicleLineID_setDefaultD2Carline,
         "MeVehicleLineProvider::getMeVehicleLineID:set default D2 carline"},

        {LogId::MoreCamsButtonHandler_sendNotification_sendPOPUPCameraDisplayStatus,
         "MoreCamsButtonHandler::sendNotification: send POPUP camera display notification"},

        {LogId::MultiCameraControl_enable_mode,
         "MultiCameraControl::enable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {LogId::MultiCameraControl_disable_mode,
         "MultiCameraControl::disable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {LogId::MultiCameraControl_putCamera,
         "MultiCameraControl::putCamera: camera '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::AutoActivateCameraControl_enable_mode,
         "AutoActivateCameraControl::enable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {LogId::AutoActivateCameraControl_disable_mode,
         "AutoActivateCameraControl::disable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {LogId::AutoActivateCameraControl_putCamera,
         "AutoActivateCameraControl::putCamera: camera '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::ChatteringCameraControl_enable_mode,
         "ChatteringCameraControl::enable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {LogId::ChatteringCameraControl_disable_mode,
         "ChatteringCameraControl::disable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {LogId::ChatteringCameraControl_enable_camera_unit_is_nullptr,
         "ChatteringCameraControl::enable: camera unit nullptr %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::ChatteringCameraControl_disable_camera_unit_is_nullptr,
         "ChatteringCameraControl::disable: camera unit nullptr %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::ChatteringCameraControl_enable_cant_find_camera_unit,
         "ChatteringCameraControl::enable: cant find camera unit %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::ChatteringCameraControl_enable_cant_find_camera_actor,
         "ChatteringCameraControl::enable: cant find camera actor %u for camera %d",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecInt32{"camera"}}},

        {LogId::ChatteringCameraControl_disable_cant_find_camera_unit,
         "ChatteringCameraControl::disable: cant find camera unit %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::ChatteringCameraControl_disable_cant_find_camera_actor,
         "ChatteringCameraControl::disable: cant find camera actor %u, for camera %d",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecInt32{"camera"}}},

        {LogId::ChatteringCameraControl_disableSubCameras_cant_find_actor_provider,
         "ChatteringCameraControl::disableSubCameras: cant find camera actor provider %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::ChatteringCameraControl_disableSubCameras_cant_find_camera_actor,
         "ChatteringCameraControl::disableSubCameras: cant find camera actor %u, for camera %d",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecInt32{"camera"}}},

        {LogId::ChatteringCameraControl_putCamera,
         "ChatteringCameraControl::putCamera: camera '%d'",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::FFC4LOCameraControl_enable_mode,
         "FFC4LOCameraControl::enable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {LogId::FFC4LOCameraControl_disable_mode,
         "FFC4LOCameraControl::disable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {LogId::FFC4LOCameraControl_enable_camera_unit_is_nullptr,
         "FFC4LOCameraControl::enable: camera unit nullptr %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::FFC4LOCameraControl_disable_camera_unit_is_nullptr,
         "FFC4LOCameraControl::disable: camera unit nullptr %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::FFC4LOCameraControl_enable_cant_find_camera_unit,
         "FFC4LOCameraControl::enable: cant find camera unit %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::FFC4LOCameraControl_enable_cant_find_camera_actor,
         "FFC4LOCameraControl::enable: cant find camera actor %u for camera %d",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecInt32{"camera"}}},

        {LogId::FFC4LOCameraControl_disable_cant_find_camera_unit,
         "FFC4LOCameraControl::disable: cant find camera unit %d",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::FFC4LOCameraControl_disable_cant_find_camera_actor,
         "FFC4LOCameraControl::disable: cant find camera actor %u, for camera %d",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecInt32{"camera"}}},

        {LogId::FFC4LOCameraControl_putCamera,
         "FFC4LOCameraControl::putCamera: camera '%d'",
         {DisplayTypeDecInt32{"camera"}}},

        {LogId::SuspendCameraControl_enable,
         "SuspendCameraControl::enable: mode=%u, camera=%d",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecInt32{"camera"}}},

        {LogId::SuspendCameraControl_disable,
         "SuspendCameraControl::disable: mode=%u, camera=%d",
         {DisplayTypeDecUInt8{"mode"}, DisplayTypeDecInt32{"camera"}}},

        {LogId::SuspendCameraControl_putCamera,
         "SuspendCameraControl::putCamera: camera '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::ManualActivateCameraControl_enable_mode,
         "ManualActivateCameraControl::enable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {LogId::ManualActivateCameraControl_failed_due_to_enableModeForCamera,
         "ManualActivateCameraControl::enable: failed due to enableModeForCamera"},

        {LogId::ManualActivateCameraControl_disable_mode,
         "ManualActivateCameraControl::disable: mode=%u",
         {DisplayTypeDecUInt8{"cameraMode"}}},

        {ManualActivateCameraControl_putCamera,
         "ManualActivateCameraControl::putCamera: camera '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {SwitchCameraControlBase_putCamera_overwriten_key,
         "SwitchCameraControlBase::putCamera: overwriten key '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {OpenCloseControl_putCamera,
         "OpenCloseControl::putCamera: camera '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {OpenCloseControl_putCamera_overwriten_key,
         "OpenCloseControl::putCamera: overwriten key '%d'",
         {DisplayTypeDecInt8{"camera"}}},

        {LogId::CameraImageShownSubscription_addCameraEventListener_Insertion_failed,
         "CameraImageShownSubscription::addCameraEventListener: Insertion failed"},

        {LogId::CameraImageShownSubscription_removeCameraEventListener_Erase_failed,
         "CameraImageShownSubscription::removeCameraEventListener: Erase failed"},

        {LogId::SurfaceHMICameraEventAdapter_onCameraEvent_put_event,
         "SurfaceHMICameraEventAdapter::onCameraEvent: notify event %d triggered by target "
         "camera "
         "%d",
         {DisplayTypeDecInt32{"event"}, DisplayTypeDecInt8{"camera"}}},

        {LogId::TRSCStatusHandler_process_received_trsc_status,
         "TRSCStatusHandler::process: - '%X'",
         {DisplayTypeHexUInt8{"TRSC status"}}},

        {LogId::TRSCStatusHandler_process_Data_size_is_wrong,
         "TRSCStatusHandler::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::TRSCStatusHandler_process_Invalid_TRSC_status,
         "TRSCStatusHandler::process: Invalid TRSC status - '%X'",
         {DisplayTypeHexUInt8{"status"}}},

        {LogId::VehicleSpeedHandlerGen3_process_Data_size_is_wrong,
         "VehicleSpeedHandlerGen3::process: Data size is wrong - '%u'",
         {DisplayTypeDecUInt32{"size"}}},

        {LogId::LvdsErrorHandler_onExternalErrorStatus,
         "LvdsErrorHandler::onExternalErrorStatus. status: %u",
         {DisplayTypeDecUInt8{"externalErrorStatus"}}},

        {LogId::LvdsErrorHandler_onInternalErrorStatus,
         "LvdsErrorHandler::onInternalErrorStatus. status: %u",
         {DisplayTypeDecUInt8{"internalErrorStatus"}}},

        {LogId::LvdsErrorHandler_onCommunicationsTimeout,
         "LvdsErrorHandler::onCommunicationsTimeout. status: %u",
         {DisplayTypeDecUInt8{"communicationsTimeoutStatus"}}},

        {LogId::Bev500LvdsErrorHandler_onGeneralSignalFailure,
         "Bev500LvdsErrorHandler::onGeneralSignalFailure. status: %u",
         {DisplayTypeDecUInt8{"generalSignalFailureStatus"}}},

        {LogId::RVCMDisplayStatusCondition_onTrailerReverseAssistStatusChanged_processed,
         "RVCMDisplayStatusCondition::onTrailerReverseAssistStatusChanged: TrailerReverseAssist "
         "status "
         "processed: %u, Zoom "
         "view "
         "processed: %u",
         {DisplayTypeDecUInt8{"TrailerReverseAssistStatus"}, DisplayTypeDecUInt8{"zoom"}}},

        {LogId::RVCMDisplayViewSynchronizer_requestView_wrong_camera_view,
         "RVCMDisplayViewSynchronizer::requestView: Wrong camera view: %d",
         {DisplayTypeDecInt8{"view"}}},

        {LogId::RVCMDisplayViewSynchronizer_requestView_display_status_synchronizer_is_nullptr,
         "RVCMDisplayViewSynchronizer::requestView: display status synchronizer is nullptr"},

        {LogId::RVCMDisplayViewSynchronizer_requestView_display_view_notification_failed,
         "RVCMDisplayViewSynchronizer::requestView: display view notification failed. Result "
         "status '%u'",
         {DisplayTypeDecUInt8{"resultStatus"}}},

        {LogId::CVPMDisplayStatusSynchronizer_failed_to_create_dispatcher,
         "CVPMDisplayStatusSynchronizer::Constructor: Failed to create dispatcher for "
         "Synchronizer %s",
         {DisplayTypeString{32, "Synchronizer"}}},

        {LogId::CVPMDisplayStatusSynchronizer_onTrscStatusChanged_received,
         "CVPMDisplayStatusSynchronizer::onTrscStatusChanged: Retrieved data for TRSC Status = "
         "'%u' ",
         {DisplayTypeDecUInt8{"status"}}},

        {LogId::CVPMDisplayStatusSynchronizer_onTrscStatusChanged_ValuesDontMatch,
         "CVPMDisplayStatusSynchronizer::onTrscStatusChanged: Retrieved data for TRSC Status = "
         "'%u' and DisplayViewStatus = '%u' don't match expected values",
         {DisplayTypeDecUInt8{"trscStatus"}, DisplayTypeDecUInt8{"displayViewStatus"}}},

        {LogId::CVPMDisplayStatusSynchronizer_onCameraDisplayNotification_received,
         "CVPMDisplayStatusSynchronizer::onCameraDisplayNotification: Received data of "
         "DisplayViewStatus = '%u' ",
         {DisplayTypeDecUInt8{"status"}}},

        {LogId::CVPMDisplayStatusSynchronizer_onCameraDisplayNotification_processed,
         "CVPMDisplayStatusSynchronizer::onCameraDisplayNotification: Retrieved data for TRSC "
         "Status = '%u' and DisplayViewStatus = '%u' processed",
         {DisplayTypeDecUInt8{"trscStatus"}, DisplayTypeDecUInt8{"displayViewStatus"}}},

        {LogId::CVPMDisplayStatusSynchronizer_cachedValueNotify_ValuesDontMatch,
         "CVPMDisplayStatusSynchronizer::mDispatcher::RunAsync: Cached data view='%u',TrscSts='%u'"
         " don't match expected value",
         {DisplayTypeDecUInt8{"view"}, DisplayTypeDecUInt8{"TrscSts"}}},

        {LogId::CameraSurfaceHolder_createSurface_errorCreateSurface,
         "CameraSurfaceHolder::createSurface: Can not create '%s' camera surface",
         {DisplayTypeString{64, "SurfaceName"}}},

        {LogId::CameraSurfaceHolder_showSurface_errorShowSurface,
         "CameraSurfaceHolder::showSurface: Can not show '%s' camera surface",
         {DisplayTypeString{64, "SurfaceName"}}},

        {LogId::CameraSurfaceHolder_hideSurface_errorHideSurface,
         "CameraSurfaceHolder::hideSurface: Can not hide '%s' camera surface",
         {DisplayTypeString{64, "SurfaceName"}}},

        {LogId::SurfaceHolderFactory_createSurfaceHolder_UndefinedSurfaceType,
         "SurfaceHolderFactory::createSurfaceHolder: Surface type is undefined"},

        {LogId::ServiceMoreCamsButtonHandler_processMoreCamsStatus_sending_trailer_DisplayMode,
         "ServiceMoreCamsButtonHandler::processMoreCamsStatus: sending TrailerSVC "
         "CameraDisplayMode"},

        {LogId::ServiceMoreCamsButtonHandler_processMoreCamsStatus_sending_SVC_DisplayMode,
         "ServiceMoreCamsButtonHandler::processMoreCamsStatus: sending SVC CameraDisplayMode"},

        {LogId::AndroidPropertyHandler_create_propertyGet,
         "AndroidPropertyHandler::create: property get settingsType='%d' "
         "value='%s'",
         {DisplayTypeDecInt32{"settingsType"}, DisplayTypeString{64, "propertyValue"}}},

        {LogId::AndroidPropertyHandler_create_propertySet,
         "AndroidPropertyHandler::create: property set settingsType='%d' "
         "value='%d'",
         {DisplayTypeDecInt32{"settingsType"}, DisplayTypeDecInt32{"propertyValue"}}},

        {LogId::AndroidPropertyHandler_setValue_start,
         "AndroidPropertyHandler::setValue: start inputValue='%d', storeValue='%d'",
         {DisplayTypeDecInt32{"inputValue"}, DisplayTypeDecInt32{"storeValue"}}},

        {LogId::AndroidPropertyHandler_setValue_notify,
         "AndroidPropertyHandler::setValue: notify listeners settingsType='%d' "
         "value='%d'",
         {DisplayTypeDecInt32{"settingsType"}, DisplayTypeDecInt32{"propertyValue"}}},

        {LogId::AndroidPropertyBackupHandler_create_propertyGet,
         "AndroidPropertyBackupHandler::create: property get settingsType='%d' "
         "value='%s'",
         {DisplayTypeDecInt32{"settingsType"}, DisplayTypeString{64, "propertyValue"}}},

        {LogId::AndroidPropertyBackupHandler_create_propertySet,
         "AndroidPropertyBackupHandler::create: property set settingsType='%d' "
         "value='%d'",
         {DisplayTypeDecInt32{"settingsType"}, DisplayTypeDecInt32{"propertyValue"}}},

        {LogId::AndroidPropertyBackupHandler_setValue_start,
         "AndroidPropertyBackupHandler::setValue: start inputValue='%d', storeValue='%d'",
         {DisplayTypeDecInt32{"inputValue"}, DisplayTypeDecInt32{"storeValue"}}},

        {LogId::AndroidPropertyBackupHandler_setValue_notify,
         "AndroidPropertyBackupHandler::setValue: notify listeners settingsType='%d' "
         "value='%d'",
         {DisplayTypeDecInt32{"settingsType"}, DisplayTypeDecInt32{"propertyValue"}}},

        {LogId::AndroidPropertyHandlerWithVcpuRequest_create,
         "AndroidPropertyHandlerWithVcpuRequest::create: start"},

        {LogId::AndroidPropertyHandlerWithVcpuRequest_onPowerStateChanged_start,
         "AndroidPropertyHandlerWithVcpuRequest::onPowerStateChanged: start "
         "isActive='%d', settingsType='%d', value='%d'",
         {DisplayTypeBool{"isActive"}, DisplayTypeDecInt32{"settingsType"},
          DisplayTypeDecInt32{"value"}}},

        {LogId::AndroidPropertyHandlerWithVcpuRequest_onPowerStateChanged_notify,
         "AndroidPropertyHandlerWithVcpuRequest::onPowerStateChanged: notify listeners"},

        {LogId::AndroidPropertyHandlerWithVcpuRequest_onPowerStateChanged_gridlineSender,
         "AndroidPropertyHandlerWithVcpuRequest::onPowerStateChanged: gridlineSender proceed to "
         "vcpu"},

        {LogId::AndroidPropertyHandlerWithVcpuRequest_onPowerStateChanged_gridlineSender_nullptr,
         "AndroidPropertyHandlerWithVcpuRequest::onPowerStateChanged: gridlineSender is nullptr"},

        {LogId::SequentialDispatcher_RunAsync_delayed_tasks_are_not_supported,
         "SequentialDispatcher::RunAsync: delayed tasks are not supported"},

        {LogId::SequentialDispatcher_RemoveAsyncTask_removing_task_is_not_supported,
         "SequentialDispatcher::RemoveAsyncTask: removing task is not supported"},

        {LogId::DualRearWheelsPresentProvider_convertToEnum_value,
         "DualRearWheelsPresentProvider::convertToEnum: read value = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::DualRearWheelsPresentProvider_convertToEnum_error,
         "DualRearWheelsPresentProvider::convertToEnum: Couldn't '%u' convert",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::PamTuningSetProvider_convertToEnum_value,
         "PamTuningSetProvider::convertToEnum: read value = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::PamTuningSetProvider_convertToEnum_error,
         "PamTuningSetProvider::convertToEnum: Couldn't '%u' convert",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::BodyTypesProvider_convertToEnum_value,
         "BodyTypesProvider::convertToEnum: read value = '%u'",
         {DisplayTypeDecUInt8{"value"}}},

        {LogId::BodyTypesProvider_convertToEnum_error,
         "BodyTypesProvider::convertToEnum: Couldn't '%u' convert",
         {DisplayTypeDecUInt8{"value"}}},
    };

    gLogHash = GetLogsHash(vehicleCameraDaemonLogMessages);

    std::ostringstream LogDogMessagesHashStr;
    LogDogMessagesHashStr << "LogDogMessagesHash: ";
    LogDogMessagesHashStr << gLogHash;
    LogDogMessagesHashStr << "-> %u";

    vehicleCameraDaemonLogMessages.insert({LogId::LogDogMessagesHash,
                                           LogDogMessagesHashStr.str().c_str(),
                                           {DisplayTypeDecUInt32{"hash"}}});

    InitializeFunctionID(LogFuncId::NRVC, vehicleCameraDaemonLogMessages);
}  // namespace normalrvc

void LogHash() { MLOGI(LogFuncId::NRVC, LogId::LogDogMessagesHash, gLogHash); }
void TerminateVehicleCameraLogMessages()
{
    using ::com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(LogFuncId::NRVC);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
