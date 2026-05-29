package com.itheima.ball.service;

import com.itheima.ball.entity.StringMaterial;
import com.itheima.ball.repository.StringMaterialRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for StringMaterialService
 */
@SpringBootTest
@Transactional
public class StringMaterialServiceTest {

    @Autowired
    private StringMaterialService stringMaterialService;

    @Autowired
    private StringMaterialRepository stringMaterialRepository;

    @Test
    public void testGetAllMaterials() {
        List<StringMaterial> materials = stringMaterialService.getAllMaterials();
        assertNotNull(materials);
    }

    @Test
    public void testGetActiveMaterials() {
        List<StringMaterial> materials = stringMaterialService.getActiveMaterials();
        assertNotNull(materials);
    }

    @Test
    public void testGetMaterialById() {
        assertThrows(RuntimeException.class, () -> stringMaterialService.getMaterialById(-1L));
    }

    @Test
    public void testAddMaterial() {
        StringMaterial material = new StringMaterial();
        material.setName("Test Material");
        material.setStatus("active");
        material.setStock(100);
        StringMaterial saved = stringMaterialService.addMaterial(material);
        assertNotNull(saved.getId());
    }
}