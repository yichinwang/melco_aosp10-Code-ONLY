/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMResourcesHolder.h"

#include "DRM/DRMConstants.h"
#include <cstring>
#include <unistd.h>
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

DRMResourcesHolder::DRMResourcesHolder()
    : mDrmFD{10}
    , mIonFD{11}
    , mCameraIonFD{3}
    , mBlobId{1}
    , mFrameBufferId{333}
    , mConnectorIdSet{1}
    , mEncoderIdSet{1}
    , mConnectorPropertyIdSet{DRM_CONN_CRTC_ID_PROP_ID}
    , mCrtcSet{1}
    , mCrtscPropertyIdSet{DRM_CRTC_ACTIVE_PROP_ID, DRM_CRTC_MODE_ID_PROP_ID}
    , mPlaneSet{12}
    , mPropesSet{2}
    , mPropeValuesSet{1}
    , mPlanePropertyIdSet{
          DRM_FB_ID_PROP_ID,  DRM_CRTC_ID_PROP_ID, DRM_zpos_PROP_ID,   DRM_CRTC_X_PROP_ID,
          DRM_CRTC_Y_PROP_ID, DRM_CRTC_W_PROP_ID,  DRM_CRTC_H_PROP_ID, DRM_SRC_X_PROP_ID,
          DRM_SRC_Y_PROP_ID,  DRM_SRC_W_PROP_ID,   DRM_SRC_H_PROP_ID,  DRM_alpha_PROP_ID,
      }

    , mDisplayC2DSurfaceId{6}
    , mCameraC2DSurfaceId{5}
    , mDummyGPUAddress{8}
    , mDummyMapped{nullptr}

    , mDrmColorFormatDefault{DRM_COLOR_FORMAT}

{
    // ---------------------------------------------------------------------------------------------
    mResources.connectors = &mConnectorIdSet[0];
    mResources.count_connectors = mConnectorIdSet.size();
    mResources.count_crtcs = mCrtcSet.size();
    mResources.crtcs = &mCrtcSet[0];

    // ---------------------------------------------------------------------------------------------
    mModeConnector.connection = DRM_MODE_CONNECTED;
    mModeConnector.encoders = &mEncoderIdSet[0];
    mModeConnector.count_encoders = mEncoderIdSet.size();
    mModeConnector.props = &mPropesSet[0];
    mModeConnector.prop_values = &mPropeValuesSet[0];
    mModeConnector.connector_id = mConnectorIdSet[0];
    mModeConnector.encoder_id = 7;
    mModeConnector.count_modes = 1;
    mModeConnector.modes = &mDrmModeModeInfo;

    // ---------------------------------------------------------------------------------------------
    mConnectorProperties.count_props = mConnectorPropertyIdSet.size();
    mConnectorProperties.props = &mConnectorPropertyIdSet[0];

    // ---------------------------------------------------------------------------------------------
    mSrtcIdProperty.prop_id = DRM_CONN_CRTC_ID_PROP_ID;
    strcpy(mSrtcIdProperty.name, "CRTC_ID");

    // ---------------------------------------------------------------------------------------------
    mModeEncoder.crtc_id = mCrtcSet[0];
    mModeEncoder.possible_crtcs = 1;

    // ---------------------------------------------------------------------------------------------
    mCrtc.crtc_id = mCrtcSet[0];

    // ---------------------------------------------------------------------------------------------
    mCrtcPropertySet.resize(2);
    mCrtcPropertySet[CRTC_ACTIVE_PROP_INDEX].prop_id = DRM_CRTC_ACTIVE_PROP_ID;
    strcpy(mCrtcPropertySet[CRTC_ACTIVE_PROP_INDEX].name, "ACTIVE");

    mCrtcPropertySet[CRTC_MODE_ID_PROP_INDEX].prop_id = DRM_CRTC_MODE_ID_PROP_ID;
    strcpy(mCrtcPropertySet[CRTC_MODE_ID_PROP_INDEX].name, "MODE_ID");
    // ---------------------------------------------------------------------------------------------
    mCrtcProperties.count_props = mCrtscPropertyIdSet.size();
    mCrtcProperties.props = &mCrtscPropertyIdSet[0];

    // ---------------------------------------------------------------------------------------------
    mModePlaneRes.count_planes = mPlaneSet.size();
    mModePlaneRes.planes = &mPlaneSet[0];

    // ---------------------------------------------------------------------------------------------
    mModePlane.plane_id = mPlaneSet[0];
    mModePlane.possible_crtcs = mCrtc.crtc_id;

    // ---------------------------------------------------------------------------------------------
    mPlanePropertySet.resize(12);
    strcpy(mPlanePropertySet[FB_ID].name, "FB_ID");
    strcpy(mPlanePropertySet[CRTC_ID].name, "CRTC_ID");
    strcpy(mPlanePropertySet[zpos].name, "zpos");
    strcpy(mPlanePropertySet[CRTC_X].name, "CRTC_X");
    strcpy(mPlanePropertySet[CRTC_Y].name, "CRTC_Y");
    strcpy(mPlanePropertySet[CRTC_W].name, "CRTC_W");
    strcpy(mPlanePropertySet[CRTC_H].name, "CRTC_H");
    strcpy(mPlanePropertySet[SRC_X].name, "SRC_X");
    strcpy(mPlanePropertySet[SRC_Y].name, "SRC_Y");
    strcpy(mPlanePropertySet[SRC_W].name, "SRC_W");
    strcpy(mPlanePropertySet[SRC_H].name, "SRC_H");
    strcpy(mPlanePropertySet[alpha].name, "alpha");
    mPlanePropertySet[FB_ID].prop_id = DRM_FB_ID_PROP_ID;
    mPlanePropertySet[CRTC_ID].prop_id = DRM_CRTC_ID_PROP_ID;
    mPlanePropertySet[zpos].prop_id = DRM_zpos_PROP_ID;
    mPlanePropertySet[CRTC_X].prop_id = DRM_CRTC_X_PROP_ID;
    mPlanePropertySet[CRTC_Y].prop_id = DRM_CRTC_Y_PROP_ID;
    mPlanePropertySet[CRTC_W].prop_id = DRM_CRTC_W_PROP_ID;
    mPlanePropertySet[CRTC_H].prop_id = DRM_CRTC_H_PROP_ID;
    mPlanePropertySet[SRC_X].prop_id = DRM_SRC_X_PROP_ID;
    mPlanePropertySet[SRC_Y].prop_id = DRM_SRC_Y_PROP_ID;
    mPlanePropertySet[SRC_W].prop_id = DRM_SRC_W_PROP_ID;
    mPlanePropertySet[SRC_H].prop_id = DRM_SRC_H_PROP_ID;
    mPlanePropertySet[alpha].prop_id = DRM_alpha_PROP_ID;

    // ---------------------------------------------------------------------------------------------
    mPlaneProperties.count_props = mPlanePropertyIdSet.size();
    mPlaneProperties.props = &mPlanePropertyIdSet[0];
}

DRMResourcesHolder::~DRMResourcesHolder()
{
    if (mDummyMapped)
        delete[] mDummyMapped;
}

DRMResourcesHolder& DRMResourcesHolder::getInstance()
{
    static DRMResourcesHolder instance;
    return instance;
}

void DRMResourcesHolder::calculateDisplayBufferSize()
{
    int bpp;

    switch (mDrmColorFormatDefault) {
    case DRM_FORMAT_UYVY:
        bpp = 16;
        break;
    case DRM_FORMAT_NV12:
        bpp = 12;
        break;
    case DRM_FORMAT_RGB888:
        bpp = 24;
        break;
    case DRM_FORMAT_ARGB8888:
    case DRM_FORMAT_XRGB8888:
    case DRM_FORMAT_RGBA8888:
    case DRM_FORMAT_ABGR8888:
    default:
        bpp = 32;
    }
    size_t page_size, frame_size;
    size_t pitch;
    page_size = sysconf(_SC_PAGESIZE);
    if (mDisplayResolution.width && mDisplayResolution.height && page_size) {
        pitch = mDisplayResolution.width * bpp / 8;
        frame_size = pitch * mDisplayResolution.height;
        mDisplayBufferSize = (frame_size + page_size - 1) & (~(page_size - 1));
    }
}

void DRMResourcesHolder::setDisplayResolution(Resolution16_t resolution)
{
    mDisplayResolution = resolution;
    calculateDisplayBufferSize();

    mIonAllocData.len = mDisplayBufferSize;
    mIonAllocData.heap_id_mask = 15;
    mIonAllocData.flags = 0;
    mIonAllocData.fd = mIonFD;
    mDummyMapped = new char[mDisplayBufferSize]();

    mDrmModeModeInfo.hdisplay = resolution.width;   // h = horisontal
    mDrmModeModeInfo.vdisplay = resolution.height;  // v = vertical
    mModeConnector.modes = &mDrmModeModeInfo;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
