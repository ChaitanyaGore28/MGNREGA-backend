package org.example.mgnrega.controller;

import org.example.mgnrega.service.DataFetchService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final DataFetchService fetchService;

    public AdminController(DataFetchService fetchService) {
        this.fetchService = fetchService;
    }

    // Protected by ApiKeyFilter -> send header x-api-key
    @PostMapping("/refresh")
    public String refreshNow(@RequestParam String state,
                             @RequestParam String finYear,
                             @RequestParam String month) {

        String normalizedMonth = month.trim().replaceAll("\\s+", "");
        fetchService.fetchAndStoreStateMonth(state.trim(), finYear.trim(), normalizedMonth);
        return "ok";
    }

    @PostMapping("/refresh/district")
    public String refreshDistrict(@RequestParam String districtCode,
                                  @RequestParam String finYear,
                                  @RequestParam String month) {

        String normalizedMonth = month.trim().replaceAll("\\s+", "");
        fetchService.fetchAndStoreDistrict(districtCode.trim(), finYear.trim(), normalizedMonth);
        return "ok";
    }
}
