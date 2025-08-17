package com.linkwall.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class OgMetadataService {

    @Value("${IFRAME_TIMEOUT_MS:1500}")
    private int timeoutMs = 1500;

    private final HttpClient httpClient;

    public OgMetadataService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(timeoutMs))
                .build();
    }

    @Cacheable(value = "ogMetadata", key = "#url")
    public Map<String, String> getOgMetadata(String url) throws IOException, InterruptedException {
        // 验证 URL 格式
        URI.create(url); // 如果 URL 无效会抛出异常

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofMillis(timeoutMs))
                .header("User-Agent", "Mozilla/5.0 (compatible; LinkWall/1.0; +http://linkwall.local)")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode());
        }

        Document doc = Jsoup.parse(response.body(), url);
        
        Map<String, String> metadata = new HashMap<>();
        
        // 获取 OG 标签
        metadata.put("title", getMetaTag(doc, "og:title"));
        metadata.put("description", getMetaTag(doc, "og:description"));
        metadata.put("image", getMetaTag(doc, "og:image"));
        metadata.put("url", getMetaTag(doc, "og:url"));
        
        // 如果没有 OG 标题，使用页面标题
        if (metadata.get("title") == null || metadata.get("title").isEmpty()) {
            Element titleElement = doc.select("title").first();
            if (titleElement != null) {
                metadata.put("title", titleElement.text());
            }
        }
        
        // 如果没有 OG 描述，使用页面描述
        if (metadata.get("description") == null || metadata.get("description").isEmpty()) {
            Element descElement = doc.select("meta[name=description]").first();
            if (descElement != null) {
                metadata.put("description", descElement.attr("content"));
            }
        }
        
        return metadata;
    }

    private String getMetaTag(Document doc, String property) {
        Element meta = doc.select("meta[property=" + property + "]").first();
        if (meta != null) {
            return meta.attr("content");
        }
        return null;
    }
}