/* ========================================================================= *
Copyright (c) 2014-2015, 2019 Qualcomm Technologies, Inc.
All Rights Reserved.
Confidential and Proprietary - Qualcomm Technologies, Inc.
* ========================================================================= */

#include "vtest_C2dCCPostProc.h"
#include <dlfcn.h>
#include "gralloc_priv.h"
#include "graphics.h"

#undef LOG_TAG
#define LOG_TAG "VTEST_C2DCC_POSTPROC"

using namespace android;

namespace vtest {

/////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////
C2dCCPostProc::C2dCCPostProc() {
    snprintf(m_pName, MAX_NAME_LENGTH, "%s", "C2dCCPostProc");
    VTEST_MSG_LOW("%s created", Name());
}

/////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////
C2dCCPostProc::~C2dCCPostProc() {
}

/////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////
OMX_ERRORTYPE C2dCCPostProc::Init(PostProcSession *pSession) {

    OMX_ERRORTYPE result = OMX_ErrorNone;

    if (pSession == NULL) {
        FAILED1(OMX_ErrorBadParameter, "PostProcSession structure is null");
    }

    m_nFrameWidth = pSession->nFrameWidth;
    m_nFrameHeight = pSession->nFrameHeight;
    m_bSecureSession = pSession->bSecureSession;
    m_nInputColorFormat = pSession->nInputColorFormat;
    m_nOutputColorFormat = pSession->nOutputColorFormat;

    if (m_bSecureSession) {
        FAILED1(OMX_ErrorUnsupportedSetting, "Secure session not supported");
    }

    result = (OMX_ERRORTYPE)!c2dcc.setResolution(m_nFrameWidth, m_nFrameHeight,
                                                 m_nFrameWidth, m_nFrameHeight,
                                                 GetC2DFormat(m_nInputColorFormat),
                                                 GetC2DFormat(m_nOutputColorFormat), 0, 0);

    return result;
}

/////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////
OMX_ERRORTYPE C2dCCPostProc::Perform(BufferInfo *pBufferIn, BufferInfo *pBufferOut) {

    OMX_ERRORTYPE result = OMX_ErrorNone;

    if (!pBufferIn || !pBufferOut) {
        FAILED1(OMX_ErrorBadParameter, "Bad parameters: %p, %p", pBufferIn, pBufferOut);
    }

    private_handle_t *pHandleIn = (private_handle_t *)pBufferIn->pHandle;
    private_handle_t *pHandleOut = (private_handle_t *)pBufferOut->pHandle;
    OMX_BUFFERHEADERTYPE *pHeaderIn = pBufferIn->pHeaderIn;
    OMX_BUFFERHEADERTYPE *pHeaderOut = pBufferOut->pHeaderOut;

    if (!pHandleIn || !pHandleOut || !pHeaderIn || !pHeaderOut) {
        FAILED1(OMX_ErrorBadParameter, "Bad parameters: %p, %p, %p, %p",
                pHandleIn, pHandleOut, pHeaderIn, pHeaderOut);
    }


    result = (OMX_ERRORTYPE)!(c2dcc.convertC2D(pHandleIn->fd, pHeaderIn->pBuffer,
                                    pHeaderIn->pBuffer, pHandleOut->fd,
                                    pHeaderOut->pBuffer, pHeaderOut->pBuffer));

    return result;
}

/////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////
void C2dCCPostProc::GetBufferRequirements(OMX_U32 ePortIndex, OMX_U32 *nBufferSize) {

    if (!nBufferSize) {
        VTEST_MSG_ERROR("nBufferSize is NULL");
        return;
    }

    *nBufferSize = 0x1000;
    C2DBuffReq pBufReq;
    if (c2dcc.getBuffReq(ePortIndex, &pBufReq)) {
        *nBufferSize = pBufReq.size;
    } else {
        VTEST_MSG_HIGH("failed to get the buf requirement from c2d");
    }
}

/////////////////////////////////////////////////////////////////////////////
/////////////////////////////////////////////////////////////////////////////
ColorConvertFormat C2dCCPostProc::GetC2DFormat(OMX_U32 nFormat)
{
    switch (nFormat) {
        case QOMX_COLOR_FORMATYUV420PackedSemiPlanar32m:
            return NV12_128m;
        case OMX_COLOR_FormatYUV420Planar:
            return YCbCr420P;
        case HAL_PIXEL_FORMAT_YV12:
            return YCrCb420P;
        case QOMX_COLOR_FORMATYUV420PackedSemiPlanar32mCompressed:
            return NV12_UBWC;
        case QOMX_COLOR_Format32bitRGBA8888:
            return RGBA8888;
        case V4L2_PIX_FMT_UYVY:
            return CbYCrY;
        default:
            VTEST_MSG_ERROR("Unsupported color format : %d", nFormat);
            return (ColorConvertFormat)-1;
    }
}

} // namespace vtest
