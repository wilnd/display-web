package com.linkwall.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OgMetadataServiceTest {

    @Autowired
    private OgMetadataService ogMetadataService;

    @Test
    void getOgMetadata() {
        // 使用一个真实的网站进行测试
        String testUrl = "https://www.github.com";
        
        try {
            Map<String, String> metadata = ogMetadataService.getOgMetadata(testUrl);
            
            // 验证返回结果不为空
            assertThat(metadata).isNotNull();
            
            // 验证包含一些基本字段
            assertThat(metadata).containsKeys("title");
        } catch (Exception e) {
            // 如果网络请求失败，我们只验证异常类型
            assertThat(e).isInstanceOfAny(java.io.IOException.class, InterruptedException.class);
        }
    }
}