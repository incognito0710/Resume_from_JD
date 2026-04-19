package com.example.resumetailor.service;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LayoutConstantsService {

    public LayoutConstants loadConstants() {
        return new LayoutConstants(
                11.0,
                0.50,
                0.50,
                0.50,
                0.50,
                0.0,
                0.0,
                2.0
        );
    }

    public List<String> rationale() {
        return List.of(
                "Font size 10-11pt keeps one-page readability and ATS parsing quality.",
                "Margins around 0.5-0.6in maximize usable area without visual crowding.",
                "Low itemsep/topsep values keep dense technical content on a single page.",
                "Single-column linear structure improves ATS compatibility.",
                "No images, no multi-column blocks, no decorative non-text elements.",
                "Jake's Resume template macro structure retained for stable formatting."
        );
    }
}
