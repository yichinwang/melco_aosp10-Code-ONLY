//----------------------------------------------------------------------------- 
/*
    Copyright © 2014-2015 InvenSense Inc. Portions Copyright © 2014-2015 Movea. All rights reserved.

    This software, related documentation and any modifications thereto (collectively “Software”) is subject
    to InvenSense and its licensors' intellectual property rights under U.S. and international copyright
    and other intellectual property rights laws.

    InvenSense and its licensors retain all intellectual property and proprietary rights in and to the Software
    and any use, reproduction, disclosure or distribution of the Software without an express license agreement
    from InvenSense is strictly prohibited.
*/
//-----------------------------------------------------------------------------
#include "invn_matrix_fxp.h"

void invn_math_matrix_mult_fxp(const int32_t left_matrix_q30[9], const int32_t right_matrix_q30[9], int32_t matrix_product_q30[9])
{
    matrix_product_q30[0] = invn_math_mult_q30_fxp(left_matrix_q30[0], right_matrix_q30[0]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[1], right_matrix_q30[3]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[2], right_matrix_q30[6]);
    matrix_product_q30[1] = invn_math_mult_q30_fxp(left_matrix_q30[0], right_matrix_q30[1]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[1], right_matrix_q30[4]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[2], right_matrix_q30[7]);
    matrix_product_q30[2] = invn_math_mult_q30_fxp(left_matrix_q30[0], right_matrix_q30[2]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[1], right_matrix_q30[5]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[2], right_matrix_q30[8]);
    
    matrix_product_q30[3] = invn_math_mult_q30_fxp(left_matrix_q30[3], right_matrix_q30[0]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[4], right_matrix_q30[3]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[5], right_matrix_q30[6]);
    matrix_product_q30[4] = invn_math_mult_q30_fxp(left_matrix_q30[3], right_matrix_q30[1]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[4], right_matrix_q30[4]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[5], right_matrix_q30[7]);
    matrix_product_q30[5] = invn_math_mult_q30_fxp(left_matrix_q30[3], right_matrix_q30[2]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[4], right_matrix_q30[5]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[5], right_matrix_q30[8]);
    
    matrix_product_q30[6] = invn_math_mult_q30_fxp(left_matrix_q30[6], right_matrix_q30[0]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[7], right_matrix_q30[3]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[8], right_matrix_q30[6]);
    matrix_product_q30[7] = invn_math_mult_q30_fxp(left_matrix_q30[6], right_matrix_q30[1]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[7], right_matrix_q30[4]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[8], right_matrix_q30[7]);
    matrix_product_q30[8] = invn_math_mult_q30_fxp(left_matrix_q30[6], right_matrix_q30[2]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[7], right_matrix_q30[5]) 
							+ invn_math_mult_q30_fxp(left_matrix_q30[8], right_matrix_q30[8]);
}

void invn_math_quat_to_col_major_matrix_fxp(const int32_t *quat_q30, int32_t *rot_q30)
{
	//Use q29 in order to skip a multiplication by 2
    rot_q30[0] =
        invn_math_mult_q29_fxp(quat_q30[1], quat_q30[1]) + invn_math_mult_q29_fxp(quat_q30[0], quat_q30[0]) - 1073741824L;
    rot_q30[1] =
        invn_math_mult_q29_fxp(quat_q30[1], quat_q30[2]) - invn_math_mult_q29_fxp(quat_q30[3], quat_q30[0]);
    rot_q30[2] =
        invn_math_mult_q29_fxp(quat_q30[1], quat_q30[3]) + invn_math_mult_q29_fxp(quat_q30[2], quat_q30[0]);
    rot_q30[3] =
        invn_math_mult_q29_fxp(quat_q30[1], quat_q30[2]) + invn_math_mult_q29_fxp(quat_q30[3], quat_q30[0]);
    rot_q30[4] =
        invn_math_mult_q29_fxp(quat_q30[2], quat_q30[2]) + invn_math_mult_q29_fxp(quat_q30[0], quat_q30[0]) - 1073741824L;
    rot_q30[5] =
        invn_math_mult_q29_fxp(quat_q30[2], quat_q30[3]) - invn_math_mult_q29_fxp(quat_q30[1], quat_q30[0]);
    rot_q30[6] =
        invn_math_mult_q29_fxp(quat_q30[1], quat_q30[3]) - invn_math_mult_q29_fxp(quat_q30[2], quat_q30[0]);
    rot_q30[7] =
        invn_math_mult_q29_fxp(quat_q30[2], quat_q30[3]) + invn_math_mult_q29_fxp(quat_q30[1], quat_q30[0]);
    rot_q30[8] =
        invn_math_mult_q29_fxp(quat_q30[3], quat_q30[3]) + invn_math_mult_q29_fxp(quat_q30[0], quat_q30[0]) - 1073741824L;
}


void invn_math_quat_to_matrix_fxp(const int32_t *quat_ItoB_q30, int32_t *R_ItoB)
{
//Use q29 in order to skip a multiplication by 2
    R_ItoB[0] =
        invn_math_mult_q29_fxp(quat_ItoB_q30[1], quat_ItoB_q30[1]) + invn_math_mult_q29_fxp(quat_ItoB_q30[0],quat_ItoB_q30[0]) - 1073741824L;
    R_ItoB[1] =
		invn_math_mult_q29_fxp(quat_ItoB_q30[1], quat_ItoB_q30[2]) + invn_math_mult_q29_fxp(quat_ItoB_q30[3], quat_ItoB_q30[0]);
    R_ItoB[2] =
        invn_math_mult_q29_fxp(quat_ItoB_q30[1], quat_ItoB_q30[3]) - invn_math_mult_q29_fxp(quat_ItoB_q30[2], quat_ItoB_q30[0]);
    R_ItoB[3] =
		invn_math_mult_q29_fxp(quat_ItoB_q30[1], quat_ItoB_q30[2]) - invn_math_mult_q29_fxp(quat_ItoB_q30[3], quat_ItoB_q30[0]);
    R_ItoB[4] =
        invn_math_mult_q29_fxp(quat_ItoB_q30[2], quat_ItoB_q30[2]) + invn_math_mult_q29_fxp(quat_ItoB_q30[0], quat_ItoB_q30[0]) - 1073741824L;
    R_ItoB[5] =
        invn_math_mult_q29_fxp(quat_ItoB_q30[2], quat_ItoB_q30[3]) + invn_math_mult_q29_fxp(quat_ItoB_q30[1], quat_ItoB_q30[0]);
    R_ItoB[6] =
		invn_math_mult_q29_fxp(quat_ItoB_q30[1], quat_ItoB_q30[3]) + invn_math_mult_q29_fxp(quat_ItoB_q30[2], quat_ItoB_q30[0]);
    R_ItoB[7] =
		invn_math_mult_q29_fxp(quat_ItoB_q30[2], quat_ItoB_q30[3]) - invn_math_mult_q29_fxp(quat_ItoB_q30[1], quat_ItoB_q30[0]);
    R_ItoB[8] =
        invn_math_mult_q29_fxp(quat_ItoB_q30[3], quat_ItoB_q30[3]) + invn_math_mult_q29_fxp(quat_ItoB_q30[0], quat_ItoB_q30[0]) - 1073741824L;
}

void invn_math_scalar_to_matrix_with_sensitivity_fxp(int16_t orient, int32_t sensitivity_q30, int32_t *mtx_q30)
{
    int32_t value;

    memset(mtx_q30, 0, 9*sizeof(int32_t));
    if (orient & 4)
        value = -1073741824L;
    else
        value = 1073741824L;

    mtx_q30[(orient & 3)] = (int32_t) (((int64_t)value * sensitivity_q30) >> 30);

    if (orient & 0x20)
        value = -1073741824L;
    else
        value = 1073741824L;

    mtx_q30[((orient>>3) & 3) + 3] = (int32_t) (((int64_t)value * sensitivity_q30) >> 30);

    if (orient & 0x100)
        value = -1073741824L;
    else
        value = 1073741824L;

    mtx_q30[((orient>>6) & 3) + 6] = (int32_t) (((int64_t)value * sensitivity_q30) >> 30);
}

void invn_math_scalar_to_matrix_fxp(uint16_t orientation, int32_t *output)
{
	output[0] =0;
	output[1] =0;
	output[2] =0;
	output[3] =0;
	output[4] =0;
	output[5] =0;
	output[6] =0;
	output[7] =0;
	output[8] =0;


    output[orientation & 0x03]      = SIGNSET(orientation & 0x004);
    output[((orientation>>3) & 0x03)+3] = SIGNSET(orientation & 0x020);
    output[((orientation>>6) & 0x03)+6] = SIGNSET(orientation & 0x100);
}


void invn_math_col_major_matrix_vector_mult_fxp(int32_t matrix_q30[9], const int32_t vecIn_q30[3], int32_t *vecOut_q30)  {
        // matrix format
        //  [ 0  3  6;
        //    1  4  7;
        //    2  5  8]
        // vector format:  [0  1  2]^T;
        int i, j;
        int32_t temp;

        for (i=0; i<3; i++) {
                temp = 0;
                for (j=0; j<3; j++)  {
                        temp += invn_math_mult_q30_fxp(matrix_q30[i+j*3], vecIn_q30[j]);
                }
                vecOut_q30[i] = temp;
        }
}

void invn_math_matrix_vector_mult_fxp(int32_t matrix_q30[9], int32_t vecIn_q30[3], int32_t *vecOut_q30)  {
        // matrix format
        //  [ 0  1  2;
        //    3  4  5;
        //    6  7  8]
        // vector format:  [0  1  2]^T;
    int i, j;
    int32_t temp;

    for (i=0; i<3; i++)	{
        temp = 0;
        for (j=0; j<3; j++)  {
            temp += invn_math_mult_q30_fxp( matrix_q30[i*3+j] , vecIn_q30[j] ); 
        }
        vecOut_q30[i] = temp;
    }
}

void invn_math_matrix_transpose_fxp(int32_t a[9], int32_t *a_t) 
{
    int i, j;
    for( i = 0 ; i < 3 ; i++) {
        for( j = 0 ; j < 3 ; j++) {
            a_t[i*3+j] = a[i+j*3];
        }
    }

}
