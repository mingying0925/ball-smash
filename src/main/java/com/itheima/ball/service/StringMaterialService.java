package com.itheima.ball.service;

import com.itheima.ball.entity.StringMaterial;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.StringMaterialRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 线材服务实现.
 */
@Service
public class StringMaterialService {
    private final StringMaterialRepository stringMaterialRepository;

    public StringMaterialService(StringMaterialRepository stringMaterialRepository) {
        this.stringMaterialRepository = stringMaterialRepository;
    }

    /**
     * 获取所有线材（带缓存）.
     * @return 线材列表
     */
    @Cacheable(value = "materials", key = "'all'")
    public List<StringMaterial> getAllMaterials() {
        return stringMaterialRepository.findAll();
    }

    /**
     * 获取激活状态的线材（带缓存）.
     * @return 激活状态的线材列表
     */
    @Cacheable(value = "materials", key = "'active'")
    public List<StringMaterial> getActiveMaterials() {
        return stringMaterialRepository.findByStatus("active");
    }

    /**
     * 根据ID获取线材
     */
    @NonNull
    public StringMaterial getMaterialById(@NonNull Long id) {
        return stringMaterialRepository.findById(id)
                .orElseThrow(() -> new BusinessException("线材不存在"));
    }

    /**
     * 根据名称获取线材
     */
    public StringMaterial getMaterialByName(String name) {
        return stringMaterialRepository.findByName(name);
    }

    /**
     * 新增线材（清除缓存）.
     * @param material 线材信息
     * @return 保存后的线材
     */
    @CacheEvict(value = "materials", allEntries = true)
    @NonNull
    public StringMaterial addMaterial(@NonNull StringMaterial material) {
        return stringMaterialRepository.save(material);
    }

    /**
     * 更新线材（清除缓存）.
     * @param id 线材ID
     * @param updatedMaterial 更新的线材信息
     * @return 更新后的线材
     */
    @CacheEvict(value = "materials", allEntries = true)
    public StringMaterial updateMaterial(Long id, StringMaterial updatedMaterial) {
        StringMaterial material = getMaterialById(id);
        material.setName(updatedMaterial.getName());
        material.setDescription(updatedMaterial.getDescription());
        material.setPrice(updatedMaterial.getPrice());
        material.setStatus(updatedMaterial.getStatus());
        return stringMaterialRepository.save(material);
    }

    /**
     * 更新线材库存（清除缓存）.
     * @param id 线材ID
     * @param quantity 库存数量
     * @return 更新后的线材
     */
    @CacheEvict(value = "materials", allEntries = true)
    public StringMaterial updateStock(Long id, int quantity) {
        StringMaterial material = getMaterialById(id);
        material.setStock(quantity);
        return stringMaterialRepository.save(material);
    }

    /**
     * 扣减库存
     */
    public void deductStock(String stringType, int quantity) {
        StringMaterial material = stringMaterialRepository.findByName(stringType);
        if (material == null) {
            throw new BusinessException("线材不存在: " + stringType);
        }
        if (material.getStock() < quantity) {
            throw new BusinessException("库存不足: " + stringType + " 当前库存 " + material.getStock() + ", 需要 " + quantity);
        }
        material.setStock(material.getStock() - quantity);
        stringMaterialRepository.save(material);
    }
}