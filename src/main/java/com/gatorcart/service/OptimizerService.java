package com.gatorcart.service;

import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
public class OptimizerService {

    private Map<String, Map<String, Object>> prices;

    public OptimizerService() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = getClass().getResourceAsStream("/prices.json");
            prices = mapper.readValue(is, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Could not load prices.json", e);
        }
    }

    public Map<String, Object> optimize(List<Map<String, Object>> items) {
        Map<String, Double> storeTotals = new HashMap<>();
        storeTotals.put("aldi", 0.0);
        storeTotals.put("walmart", 0.0);
        storeTotals.put("publix", 0.0);

        List<String> notFound = new ArrayList<>();

        for (Map<String, Object> item : items) {
            String name = ((String) item.get("name")).toLowerCase().replace(" ", "_");
            double qty = ((Number) item.get("quantity")).doubleValue();

            if (!prices.containsKey(name)) {
                notFound.add(name);
                continue;
            }

            Map<String, Object> itemPrices = prices.get(name);
            for (String store : storeTotals.keySet()) {
                double price = ((Number) itemPrices.get(store)).doubleValue();
                storeTotals.put(store, storeTotals.get(store) + (price * qty));
            }
        }

        // Split trip calculation
        double tripCost = 1.50; // gas + time estimate
        Map<String, Double> splitOptions = new HashMap<>();

        // Best item from each store combo
        double aldiWalmart = calcSplitTrip("aldi", "walmart", items) + tripCost;
        double aldiPublix = calcSplitTrip("aldi", "publix", items) + tripCost;
        double walmartPublix = calcSplitTrip("walmart", "publix", items) + tripCost;

        splitOptions.put("aldi + walmart", aldiWalmart);
        splitOptions.put("aldi + publix", aldiPublix);
        splitOptions.put("walmart + publix", walmartPublix);

        String bestSplit = Collections.min(splitOptions.entrySet(),
                Map.Entry.comparingByValue()).getKey();
        double bestSplitCost = splitOptions.get(bestSplit);

        String bestSingleStore = Collections.min(storeTotals.entrySet(),
                Map.Entry.comparingByValue()).getKey();
        double bestSingleCost = storeTotals.get(bestSingleStore);

        boolean splitWorthIt = bestSplitCost < bestSingleCost;
        double savings = bestSingleCost - bestSplitCost;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("storeTotals", storeTotals);
        result.put("bestSingleStore", bestSingleStore);
        result.put("bestSingleCost", Math.round(bestSingleCost * 100.0) / 100.0);
        result.put("bestSplitTrip", bestSplit);
        result.put("bestSplitCost", Math.round(bestSplitCost * 100.0) / 100.0);
        result.put("splitWorthIt", splitWorthIt);
        result.put("savingsVsSingleStore", Math.round(savings * 100.0) / 100.0);
        result.put("itemsNotFound", notFound);

        return result;
    }

    private double calcSplitTrip(String store1, String store2, List<Map<String, Object>> items) {
        double total = 0.0;
        for (Map<String, Object> item : items) {
            String name = ((String) item.get("name")).toLowerCase().replace(" ", "_");
            double qty = ((Number) item.get("quantity")).doubleValue();
            if (!prices.containsKey(name)) continue;

            Map<String, Object> itemPrices = prices.get(name);
            double p1 = ((Number) itemPrices.get(store1)).doubleValue();
            double p2 = ((Number) itemPrices.get(store2)).doubleValue();
            total += Math.min(p1, p2) * qty;
        }
        return total;
    }
}