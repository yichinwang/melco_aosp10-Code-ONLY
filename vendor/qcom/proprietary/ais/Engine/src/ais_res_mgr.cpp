/*!
 * Copyright (c) 2016-2020 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */

#include <string.h>
#include <errno.h>
#include "ais_res_mgr.h"
#include "ais_engine.h"
#include "ais_input_configurer.h"
#include "ais_ife_configurer.h"
#include "ais_buffer_manager.h"

#define IFEMAP_MASK 0xF
#define IFEMAP_SHFT 0x4
#define IFEMAP_MAX  0x8

typedef struct
{
    IfeOutputPathType output;

    AisUsrCtxt* pUser;
} ResMgrIfeIntfType;

typedef struct
{
    CsiphyCoreType csiPhy;

    uint32 intrfUseMask;
    ResMgrIfeIntfType interface[IFE_INTF_MAX];
    uint32 numRdi;

} ResMgrIfeResourceType;

typedef struct
{
    uint32 ifeMap;
    uint8 numIfeMap;
} ResMgrCsiResourceType;

class AisResourceManagerPrivate : public AisResourceManager
{
public:
    AisResourceManagerPrivate();

    virtual CameraResult Init(void);
    virtual CameraResult Deinit(void);

    virtual CameraResult Reserve(AisUsrCtxt* pUsrCtxt);
    virtual CameraResult Release(AisUsrCtxt* pUsrCtxt);

private:
    void ResetResourceTable();
    IfeOutputPathType GetIfeOutputFromInterface(IfeInterfaceType ifeInterf);

    CameraResult ReserveStream(AisUsrCtxt* pUsrCtxt, uint32 streamIdx);

    ResMgrIfeResourceType m_ifeResources[IFE_CORE_MAX];
    ResMgrCsiResourceType m_csiResources[CSIPHY_CORE_MAX];
};


///@brief AisResourceManager singleton
AisResourceManager* AisResourceManager::m_pResourceManagerInstance = nullptr;

AisResourceManager* AisResourceManager::GetInstance()
{
    if(m_pResourceManagerInstance == nullptr)
    {
        m_pResourceManagerInstance = new AisResourceManagerPrivate();
    }

    return m_pResourceManagerInstance;
}

void AisResourceManager::DestroyInstance()
{
    if(m_pResourceManagerInstance != nullptr)
    {
        delete m_pResourceManagerInstance;
        m_pResourceManagerInstance = nullptr;
    }
}

AisResourceManagerPrivate::AisResourceManagerPrivate()
{
    ResetResourceTable();
}

void AisResourceManagerPrivate::ResetResourceTable()
{
    uint32 csiphyCore = 0;
    uint32 ifeCore = 0;
    CameraResult rc = CAMERA_SUCCESS;

    memset(m_ifeResources, 0x0, sizeof(m_ifeResources));
    memset(m_csiResources, 0x0, sizeof(m_csiResources));

    for (csiphyCore = 0; csiphyCore < CSIPHY_CORE_MAX; csiphyCore++)
    {
        CameraCsiIfeMapType mapInterf;
        rc = CameraPlatformGetCsiIfeMap(csiphyCore, &mapInterf);
        if (rc != CAMERA_SUCCESS)
        {
            AIS_LOG(ENGINE, ERROR, "Could not get IFE interface for csiphy: 0x%x", csiphyCore);
            continue;
        }

        m_csiResources[csiphyCore].ifeMap = mapInterf.ifeMap;
        m_csiResources[csiphyCore].numIfeMap = mapInterf.numIfeMap;
    }

    for (ifeCore = 0; ifeCore < IFE_CORE_MAX; ifeCore++)
    {
        uint32 j = 0;

        m_ifeResources[ifeCore].csiPhy = CSIPHY_CORE_MAX;

        const IFECapabilitiesType* pIfeCaps =
            AisIFEConfigurer::GetInstance()->GetIfeCapabilitiesInfo(ifeCore);

        if (pIfeCaps)
        {
            m_ifeResources[ifeCore].numRdi = pIfeCaps->numRdi;
        }
        else
        {
            m_ifeResources[ifeCore].numRdi = 0;
        }

        for (j = IFE_INTF_RDI0; j < (IFE_INTF_RDI0 + m_ifeResources[ifeCore].numRdi); j++)
        {
            m_ifeResources[ifeCore].interface[j].output =
                GetIfeOutputFromInterface((IfeInterfaceType)(j));
        }
    }
}

CameraResult AisResourceManagerPrivate::Init()
{
    ResetResourceTable();

    return CAMERA_SUCCESS;
}

CameraResult AisResourceManagerPrivate::Deinit()
{
    DestroyInstance();

    return CAMERA_SUCCESS;
}

CameraResult AisResourceManagerPrivate::Reserve(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 streamIdx;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams && CAMERA_SUCCESS == rc; streamIdx++)
    {
        rc = ReserveStream(pUsrCtxt, streamIdx);
    }

    return rc;
}

CameraResult AisResourceManagerPrivate::ReserveStream(AisUsrCtxt* pUsrCtxt, uint32 streamIdx)
{
    CameraResult rc = CAMERA_SUCCESS;
    AisInputInterfaceType inputIntf;
    uint32 ifeInterface = 0;
    uint32 csiphyCore = CSIPHY_CORE_MAX;
    uint32 ifeCore = IFE_CORE_MAX;
    uint32 i = 0;
    boolean bFound = FALSE;

    inputIntf.inputId = pUsrCtxt->m_inputId;
    inputIntf.streamIdx = streamIdx;
    rc = AisInputConfigurer::GetInstance()->GetInterface(&inputIntf);
    if (CAMERA_SUCCESS != rc)
    {
        AIS_LOG(ENGINE, ERROR, "input %d not supported", pUsrCtxt->m_inputId);
        return CAMERA_ERESOURCENOTFOUND;
    }

    csiphyCore = inputIntf.stream.csiphy;

    uint32 numMapping = 1;
    uint32 ifeMapping = inputIntf.stream.csid;

    if (m_csiResources[csiphyCore].numIfeMap &&
        m_csiResources[csiphyCore].numIfeMap <= IFEMAP_MAX)
    {
        numMapping =  m_csiResources[csiphyCore].numIfeMap;
        ifeMapping = m_csiResources[csiphyCore].ifeMap;
    }

    //Find available IFE interface
    for (i = 0; i < numMapping && !bFound; i++)
    {
        ifeCore = (ifeMapping >> (IFEMAP_SHFT * i)) & IFEMAP_MASK;
        if (ifeCore >= IFE_CORE_MAX)
        {
            AIS_LOG(ENGINE, ERROR, "Invalid ife core %d in csi %d mapping ", ifeCore, csiphyCore);
            return CAMERA_ERESOURCENOTFOUND;
        }

        if (m_ifeResources[ifeCore].csiPhy != csiphyCore &&
            m_ifeResources[ifeCore].csiPhy != CSIPHY_CORE_MAX)
        {
            continue;
        }

        for (ifeInterface = IFE_INTF_RDI0; ifeInterface < (IFE_INTF_RDI0 + m_ifeResources[ifeCore].numRdi); ifeInterface++)
        {
            if (!(m_ifeResources[ifeCore].intrfUseMask & (1U << ifeInterface)) &&
                m_ifeResources[ifeCore].interface[ifeInterface].output != IFE_OUTPUT_PATH_MAX)
            {
                bFound = TRUE;
                m_ifeResources[ifeCore].intrfUseMask |= (1U << ifeInterface);
                m_ifeResources[ifeCore].interface[ifeInterface].pUser = pUsrCtxt;
                m_ifeResources[ifeCore].csiPhy = csiphyCore;
                break;
            }
        }
    }

    if (bFound)
    {
        AisIfeStreamType* pIfePathInfo = &pUsrCtxt->m_streams[streamIdx].resources.ife_stream;

        pIfePathInfo->ifeCore = (IfeCoreType)ifeCore;
        pIfePathInfo->ifeInterf = (IfeInterfaceType)ifeInterface;
        pIfePathInfo->ifeOutput = m_ifeResources[ifeCore].interface[ifeInterface].output;

        // Assign IFE output buffer list
        switch (pUsrCtxt->m_opMode)
        {
        case QCARCAM_OPMODE_SHDR:
        case QCARCAM_OPMODE_DEINTERLACE:
            pIfePathInfo->buffer_list_idx = AIS_BUFLIST_VFE_RAW_OUT;
            break;

        case QCARCAM_OPMODE_PAIRED_INPUT:
#ifdef AIS_PAIRED_INPUT_GPU_SYNC
            pIfePathInfo->buffer_list_idx = (streamIdx == 0) ? AIS_BUFLIST_OUTPUT_USR : AIS_BUFLIST_VFE_RAW_OUT;
#else
            pIfePathInfo->buffer_list_idx = AIS_BUFLIST_OUTPUT_USR;
#endif // AIS_PAIRED_INPUT_GPU_SYNC
            break;

        default:
            pIfePathInfo->buffer_list_idx = AIS_BUFLIST_OUTPUT_USR;
            break;
        }

        pUsrCtxt->m_streams[streamIdx].resources.csiphy = inputIntf.stream.csiphy;
        pUsrCtxt->m_streams[streamIdx].resources.csid = ifeCore;
        pUsrCtxt->m_streams[streamIdx].resources.cid = inputIntf.stream.cid;

        AIS_LOG(ENGINE, HIGH,  "ife core %d interf %d out %d - dev %d src %d - cid %d csi 0x%x",
            pIfePathInfo->ifeCore, pIfePathInfo->ifeInterf, pIfePathInfo->ifeOutput,
            pUsrCtxt->m_streams[streamIdx].inputCfg.devId, pUsrCtxt->m_streams[streamIdx].inputCfg.srcId,
            pUsrCtxt->m_streams[streamIdx].resources.cid, pUsrCtxt->m_streams[streamIdx].resources.csiphy);
    }
    else
    {
        AIS_LOG(ENGINE, ERROR, "No IFE resource available");
        rc = CAMERA_ERESOURCENOTFOUND;
    }

    return rc;
}

CameraResult AisResourceManagerPrivate::Release(AisUsrCtxt* pUsrCtxt)
{
    CameraResult rc = CAMERA_SUCCESS;
    uint32 streamIdx;
    uint32 ifeInterface;
    uint32 ifeCore;
    boolean bFound = FALSE;

    for (streamIdx = 0; streamIdx < pUsrCtxt->m_numStreams; streamIdx++)
    {
        bFound = FALSE;

        ifeCore = pUsrCtxt->m_streams[streamIdx].resources.ife_stream.ifeCore;
        ifeInterface = pUsrCtxt->m_streams[streamIdx].resources.ife_stream.ifeInterf;

        if (ifeCore < IFE_CORE_MAX && ifeInterface < IFE_INTF_MAX && ifeInterface < (IFE_INTF_RDI0 + m_ifeResources[ifeCore].numRdi))
        {
            if ((m_ifeResources[ifeCore].intrfUseMask & (1U << ifeInterface)) &&
                (m_ifeResources[ifeCore].interface[ifeInterface].pUser == pUsrCtxt))
            {
                bFound = TRUE;

                m_ifeResources[ifeCore].intrfUseMask &= ~(1U << ifeInterface);
                m_ifeResources[ifeCore].interface[ifeInterface].pUser = NULL;
                if (m_ifeResources[ifeCore].intrfUseMask == 0)
                {
                    m_ifeResources[ifeCore].csiPhy = CSIPHY_CORE_MAX;
                }
            }
        }

        if (!bFound)
        {
            AIS_LOG(ENGINE, ERROR, "Did not find input resource to free");
            rc = CAMERA_ERESOURCENOTFOUND;
        }

        memset(&pUsrCtxt->m_streams[streamIdx].resources, 0x0, sizeof(pUsrCtxt->m_streams[streamIdx].resources));
    }

    return rc;
}

IfeOutputPathType AisResourceManagerPrivate::GetIfeOutputFromInterface(IfeInterfaceType ifeInterf)
{
    IfeOutputPathType eOutput = IFE_OUTPUT_PATH_MAX;

    switch(ifeInterf)
    {
    case IFE_INTF_RDI0:
        eOutput = IFE_OUTPUT_PATH_RDI0;
        break;
    case IFE_INTF_RDI1:
        eOutput = IFE_OUTPUT_PATH_RDI1;
        break;
    case IFE_INTF_RDI2:
        eOutput = IFE_OUTPUT_PATH_RDI2;
        break;
    case IFE_INTF_RDI3:
        eOutput = IFE_OUTPUT_PATH_RDI3;
        break;
    default:
        eOutput = IFE_OUTPUT_PATH_MAX;
        break;
    }

    return eOutput;
}
