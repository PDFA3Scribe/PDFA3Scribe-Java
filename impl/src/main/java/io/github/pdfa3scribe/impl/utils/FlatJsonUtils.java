package io.github.pdfa3scribe.impl.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class FlatJsonUtils {

    private static ObjectMapper mapper = JsonMapper.builder()
                                            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
                                            .build();

    public static Map<String, String> flatRootNode(String jsonString) throws Exception
    {
        return flat(jsonString, null, null);
    }

    public static Map<String, String> flatRootNodeWithPrefix(String jsonString, String prefix) throws Exception
    {
        return flat(jsonString, null, prefix);
    }

    public static Map<String, String> flatSelectedNode(String jsonString, String fieldName) throws Exception
    {
        return flat(jsonString, fieldName, null);
    }

    public static Map<String, String> flatSelectedNodeWithPrefix(String jsonString, String fieldName, String prefix) throws Exception
    {
        return flat(jsonString, fieldName, prefix);
    }

    public static Map<String, String> flat(String jsonString, String fieldName, String prefix) throws Exception
    {
        JsonNode root = mapper.readTree(jsonString);
        if (root == null)
        {
            throw new Exception("Invalid JSON string");
        }

        Map<String, String> flatMap = new HashMap<>();
        flattenJson(prefix, fieldName != null ? root.get(fieldName) : root, flatMap);

        // flatMap.forEach((k, v) -> System.out.println(k + " = " + v));

        return flatMap;
    }

    private static void flattenJson(String prefix, JsonNode node, Map<String, String> map)
    {
        if (node.isObject())
        {
            Set<Map.Entry<String, JsonNode>> fields = node.properties();
            for (Map.Entry<String, JsonNode> entry : fields)
            {
                String key = prefix == null || prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
                flattenJson(key, entry.getValue(), map);
            }
        }
        else if (node.isArray())
        {
            for (int i = 0; i < node.size(); i++)
            {
                flattenJson(prefix + "[" + i + "]", node.get(i), map);
            }
        }
        else
        {
            map.put(prefix, node.asText());
        }
    }
}