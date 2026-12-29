package com.student.StudentManagementAPI.controller;

import com.student.StudentManagementAPI.entity.Tender;
import com.student.StudentManagementAPI.service.TenderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenders")
public class TenderController {

    private final TenderService tenderService;

    public TenderController(TenderService tenderService) {
        this.tenderService = tenderService;
    }

    @PostMapping
    public Tender createTender(@RequestBody Tender tender) {
        return tenderService.createTender(tender);
    }

    @GetMapping
    public List<Tender> getAllTenders() {
        return tenderService.getAllTenders();
    }

    @PutMapping("/{tenderId}/close")
    public Tender closeTender(@PathVariable Long tenderId) {
        return tenderService.closeTender(tenderId);
    }
}