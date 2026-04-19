package com.example.resumetailor.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class JobScraperService {

    public String scrape(String url) {
        try {
            Document document = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(3000)
                    .get();
            return document.body().text();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Failed to scrape job URL: " + ex.getMessage(), ex);
        }
    }
}
