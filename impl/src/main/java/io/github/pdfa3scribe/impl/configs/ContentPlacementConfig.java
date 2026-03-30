package io.github.pdfa3scribe.impl.configs;

import java.util.Map;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ContentPlacementConfig extends PlacementConfig {

    private static final String CONTENT_PLACEMENT_CONFIG_ROOT = "ContentPlacement";
    
    public ContentPlacementConfig(byte[] yamlConfigBytes, Map<String, String> dataMap ) throws Exception
    {
        super(yamlConfigBytes, CONTENT_PLACEMENT_CONFIG_ROOT, dataMap);
    }
}
