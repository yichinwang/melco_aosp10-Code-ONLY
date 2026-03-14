/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.translationapi.model.entity.ProductVariant;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public interface ProductVariantDao extends PersistentDao<ProductVariant> {

    /**
     * Provides the {@link ProductVariant} by its name
     * @param name {@link ProductVariant}'s name
     * @return an instance of {@link ProductVariant}
     */
    ProductVariant getProductVariantByName(@NonNull String name);
}
