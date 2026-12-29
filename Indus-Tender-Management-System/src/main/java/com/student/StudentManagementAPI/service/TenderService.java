package com.student.StudentManagementAPI.service;

import com.student.StudentManagementAPI.entity.Tender;
import com.student.StudentManagementAPI.repository.TenderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TenderService {

    private final TenderRepository tenderRepository;

    public TenderService(TenderRepository tenderRepository) {
        this.tenderRepository = tenderRepository;
    }

    public Tender createTender(Tender tender) {
        return tenderRepository.save(tender);
    }

    public List<Tender> getAllTenders() {
        return tenderRepository.findAll();
    }

    public Tender closeTender(Long tenderId) {

        Tender tender = tenderRepository.findById(tenderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tender not found"));

        if (tender.getClosingTime() == null
                || LocalDateTime.now().isBefore(tender.getClosingTime())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tender cannot be closed before closing time");
        }

        tender.setStatus("CLOSED");

        return tenderRepository.save(tender);
    }
}