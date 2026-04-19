package com.example.resumetailor.service;

import com.example.resumetailor.model.Resume;
import org.springframework.stereotype.Service;

@Service
public class ResumeParserService {

    public Resume parse(Resume baseResume) {
        if (baseResume == null) {
            throw new IllegalArgumentException("Resume cannot be null");
        }
        return baseResume;
    }
}
