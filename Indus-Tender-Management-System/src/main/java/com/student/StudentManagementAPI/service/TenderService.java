package com.student.StudentManagementAPI.service;

import com.student.StudentManagementAPI.entity.Tender;
import com.student.StudentManagementAPI.repository.TenderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public Tender closeTender(Long tenderId) {

        Tender tender = tenderRepository.findByIdForUpdate(tenderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tender not found"));

        LocalDateTime serverTime = LocalDateTime.now();

        if (tender.getClosingTime() == null
                || serverTime.isBefore(tender.getClosingTime())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tender cannot be closed before closing time");
        }

        tender.setStatus("CLOSED");

        return tenderRepository.save(tender);
    }
}