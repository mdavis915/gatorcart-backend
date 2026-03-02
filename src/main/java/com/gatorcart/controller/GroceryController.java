package com.gatorcart.controller;

import com.gatorcart.service.OptimizerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grocery")
@CrossOrigin(origins = "*")
public class GroceryController {

    private final OptimizerService optimizerService;

    public GroceryController(OptimizerService optimizerService) {
        this.optimizerService = optimizerService;
    }

    @PostMapping("/optimize")
    public Map<String, Object> optimize(@RequestBody List<Map<String, Object>> items) {
        return optimizerService.optimize(items);
    }
}