package io.github.pdfa3scribe.impl.utils;

import java.util.Map;
import java.util.HashSet;
import java.util.Set;

public class ArrayUtils {
    public static float sumFloat(float[] array) {
        float sum = 0;
        for (float value : array) {
            sum += value;
        }
        return sum;
    }
    // Champ =============================================================================

    public static int countItemsInArray(String prefixKey, Map<String, String> dataMap) {
        // EX). includedSupplyChainTradeLineItem : "takoyaki"
        if (dataMap.containsKey(prefixKey)) 
        {
            String valueByKey = dataMap.get(prefixKey);
            return valueByKey != null ? valueByKey.length() : 0;
        }

        // EX). includedSupplyChainTradeLineItem[array] : [{},{}]
        Set<Integer> arrayData = new HashSet<>();
        String prefix = prefixKey + "["; 
        for (String dataKey : dataMap.keySet()) 
        {
            if (dataKey.startsWith(prefix)) {
                // includedSupplyChainTradeLineItem[0].lineID

                // ดึง index ตัวเลขตรงกลาง []
                int startIndex = prefix.length(); // จุดเริ่ม index (หลัง prefix)
                int endIndex = dataKey.indexOf(']', startIndex);
                if (endIndex > startIndex) 
                {
                    String indexStr = dataKey.substring(startIndex, endIndex);
                    try 
                    {
                        int idx = Integer.parseInt(indexStr);
                        arrayData.add(idx);  // เก็บ index ไว้ใน set เพื่อกันซ้ำ
                    } 
                    catch (NumberFormatException e) 
                    {
                    }
                }
            }
        }
        return arrayData.size();
    }
    // Champ =============================================================================
}
