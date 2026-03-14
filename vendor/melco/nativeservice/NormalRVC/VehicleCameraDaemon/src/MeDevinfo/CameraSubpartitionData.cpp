/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraSubpartitionData.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "MeDevinfoConstants.h"

#include <algorithm>
#include <cstdio>
#include <unordered_map>

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
const size_t IMAGE_PARAMETERS_FIELDS_COUNT{10};  // 1024 768 0 0 2 1 0 0 0 0

namespace cam_type {
const uint8_t CHARS_COUNT{5};  // any of cam_type length plus null-terminate

const char DEFAULT_DATA[]{"none"};
const char ANALOG[]{"arvc"};
const char DIGITAL[]{"drvc"};
const char SURROUND[]{"svc"};
const char FRONT_FACING[]{"ffc"};
}  // namespace cam_type

std::string prepareFormat()
{
    const char FORMAT_RESOLUTION_SETTING[]{"%d"};
    const char FORMAT_ADDITIONAL_RESOLUTION_SETTING[]{"%d"};
    const char FORMAT_SER_TYPE_SETTING[]{"%d"};
    const char FORMAT_BIT_ORDER_SETTING[]{"%d"};
    const char FORMAT_CROP_SETTING[]{"%d"};

    std::string format;
    format.reserve(sizeof(FORMAT_RESOLUTION_SETTING) * 2 +
                   sizeof(FORMAT_ADDITIONAL_RESOLUTION_SETTING) * 2 +
                   sizeof(FORMAT_SER_TYPE_SETTING) + sizeof(FORMAT_BIT_ORDER_SETTING) +
                   sizeof(FORMAT_CROP_SETTING) * 4);
    format.append(FORMAT_RESOLUTION_SETTING)
        .append(FORMAT_RESOLUTION_SETTING)
        .append(FORMAT_ADDITIONAL_RESOLUTION_SETTING)
        .append(FORMAT_ADDITIONAL_RESOLUTION_SETTING)
        .append(FORMAT_SER_TYPE_SETTING)
        .append(FORMAT_BIT_ORDER_SETTING)
        .append(FORMAT_CROP_SETTING)
        .append(FORMAT_CROP_SETTING)
        .append(FORMAT_CROP_SETTING)
        .append(FORMAT_CROP_SETTING);

    return format;
}

void truncateUnusedChars(std::string& str)
{
    size_t count = std::count(str.begin(), str.end(), std::string::value_type{});
    if (str.size() >= count) {
        str.resize(str.size() - count);
    }
}

}  // namespace

CameraSubpartitionData::CameraSubpartitionData() { resetFields(); }

CameraSubpartitionData::CameraSubpartitionData(const std::string& buffer)
{
    std::string subpartitionData{buffer};

    if (subpartitionData.size() <= me_devinfo::SUB_PARTITION_DATA_SIZE &&
        parseCameraType(subpartitionData)) {
        // removing all characters instead numeric image parameters
        subpartitionData.erase(std::remove_if(subpartitionData.begin(), subpartitionData.end(),
                                              [](char c) { return isalpha(c); }),
                               subpartitionData.end());

        if (!parseImageParameters(subpartitionData)) {
            resetFields();
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraSubpartitionData_ctor_wrongSubpartitionDataSize,
              me_devinfo::SUB_PARTITION_DATA_SIZE, buffer.size());
        resetFields();
    }
    MLOGW(LogFuncId::NRVC, LogId::CameraSubpartitionData_ctor_parsedParameters, mCameraType.c_str(),
          mCameraResolution.width, mCameraResolution.height, mCameraClipping.bottom,
          mCameraClipping.top, mCameraClipping.left, mCameraClipping.right);
}

bool CameraSubpartitionData::parseCameraType(std::string& subpartitionData)
{
    const char FORMAT_CAMERA_TYPE[]{'%', '0' + cam_type::CHARS_COUNT, 's', '%', 'c', '\0'};
    char camTypeDelimiter{'\0'};
    // used for reading of the character after camera type. Should be equal to space character ' '
    // in case of longer camera type value or incorrect data will indicate an error in input data

    mCameraType.resize(cam_type::CHARS_COUNT);
    size_t ind = 0;
    bool result{false};
    if (mCameraType.size() > ind) {
        int assignedFieldsCount = std::sscanf(subpartitionData.c_str(), FORMAT_CAMERA_TYPE,
                                              &mCameraType[0], &camTypeDelimiter);
        result = assignedFieldsCount == 2 && assignedFieldsCount != EOF && camTypeDelimiter == ' ';
        if (result) {
            // Maximum chars count is cam_type::CHARS_COUNT, but can be less
            truncateUnusedChars(mCameraType);
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraSubpartitionData_parseCameraType_failToParseCameraType,
                  assignedFieldsCount);
        }
    }
    return result;
}

bool CameraSubpartitionData::parseImageParameters(std::string& subpartitionData)
{
    std::string format{prepareFormat()};

    int assignedFieldsCount =
        std::sscanf(subpartitionData.c_str(), format.c_str(), &mCameraResolution.width,
                    &mCameraResolution.height, &mAdditionalCameraResolution.width,
                    &mAdditionalCameraResolution.height, &mSerTypeSetting, &mBitOrderSetting,
                    &mCameraClipping.top, &mCameraClipping.bottom, &mCameraClipping.left,
                    &mCameraClipping.right);

    bool result =
        assignedFieldsCount == IMAGE_PARAMETERS_FIELDS_COUNT && assignedFieldsCount != EOF;
    if (!result) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraSubpartitionData_parseImageParameters_wrongDataFieldsCount,
              IMAGE_PARAMETERS_FIELDS_COUNT, assignedFieldsCount);
    }

    return result;
}

bool CameraSubpartitionData::isValid() const
{
    MLOGW(LogFuncId::NRVC, LogId::CameraSubpartitionData_isValid_currentParameters,
          mCameraType.c_str(), mCameraResolution.width, mCameraResolution.height, mSerTypeSetting,
          mCameraClipping.bottom, mCameraClipping.top, mCameraClipping.left, mCameraClipping.right);
    return !(mCameraType.empty() && mCameraResolution.isDefault() && mCameraClipping.isDefault());
}

bool CameraSubpartitionData::isDefaultData() const
{
    return mCameraType == cam_type::DEFAULT_DATA && mCameraResolution.isDefault() &&
           mCameraClipping.isDefault();
}

CamType CameraSubpartitionData::getCameraType() const
{
    static std::unordered_map<std::string, CamType> camTypeMapping{
        {{}, CamType::CT_NOCAM},
        {cam_type::DEFAULT_DATA, CamType::CT_NOCAM},
        {cam_type::ANALOG, CamType::CT_ARVC},
        {cam_type::DIGITAL, CamType::CT_DRVC},
        {cam_type::SURROUND, CamType::CT_SVC},
        {cam_type::FRONT_FACING, CamType::CT_FFC}};

    return camTypeMapping[mCameraType];
}

const Resolution& CameraSubpartitionData::getCameraResolution() const { return mCameraResolution; }

const NCDRect& CameraSubpartitionData::getCameraClipping() const { return mCameraClipping; }

const std::string& CameraSubpartitionData::getSignatureName()
{
    return me_devinfo::CAMERA_SIGNATURE;
}

void CameraSubpartitionData::resetFields()
{
    mCameraType.clear();
    mCameraResolution = {};
    mAdditionalCameraResolution = {};
    mSerTypeSetting = 0;
    mBitOrderSetting = 0;
    mCameraClipping = {};
}
