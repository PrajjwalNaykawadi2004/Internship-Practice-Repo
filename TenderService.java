package com.student.StudentManagementAPI.service;

import com.student.StudentManagementAPI.entity.Tender;
import com.student.StudentManagementAPI.repository.TenderRepository;
import org.springframework.stereotype.Service;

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
}