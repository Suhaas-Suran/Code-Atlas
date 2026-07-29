package com.suhaas.codeatlas.service;

import com.suhaas.codeatlas.model.ParsedClass;
import com.suhaas.codeatlas.model.ParsedMethod;
import com.suhaas.codeatlas.model.SearchResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SearchService {

    private static final int MAX_RESULTS = 50;

    public List<SearchResult> search(List<ParsedClass> classes, String query) {
        String needle = query.trim().toLowerCase();
        List<SearchResult> results = new ArrayList<>();

        if (needle.isEmpty()) {
            return results;
        }

        for (ParsedClass c : classes) {
            if (results.size() >= MAX_RESULTS) break;

            // Class name match
            if (c.getName().toLowerCase().contains(needle)) {
                results.add(new SearchResult(
                        SearchResult.Type.CLASS, c.getName(), c.getFilePath(), c.getName()
                ));
            }

            // File name match - only add if it's a genuinely different hit than the class match above
            // (avoids "Pet" and "Pet.java" both matching "pet" and looking like duplicate noise)
            String fileName = fileNameOf(c.getFilePath());
            if (!c.getName().toLowerCase().contains(needle) && fileName.toLowerCase().contains(needle)) {
                results.add(new SearchResult(
                        SearchResult.Type.FILE, fileName, c.getFilePath(), c.getName()
                ));
            }

            // Method name matches
            for (ParsedMethod m : c.getMethods()) {
                if (results.size() >= MAX_RESULTS) break;
                if (m.getName().toLowerCase().contains(needle)) {
                    results.add(new SearchResult(
                            SearchResult.Type.METHOD,
                            m.getName() + " (in " + c.getName() + ")",
                            c.getFilePath(),
                            c.getName()
                    ));
                }
            }
        }

        return results;
    }

    private String fileNameOf(String filePath) {
        int lastSlash = filePath.lastIndexOf('/');
        return lastSlash == -1 ? filePath : filePath.substring(lastSlash + 1);
    }
}