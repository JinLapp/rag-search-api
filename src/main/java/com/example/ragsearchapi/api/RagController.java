package com.example.ragsearchapi.api;

import com.example.ragsearchapi.service.RagService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/answer")
    public RagResponse answer(@Valid @RequestBody RagRequest request) {
        return ragService.answer(request.getQuestion(), request.getTopK());
    }

    @PostMapping("/search")
    public java.util.List<RagSource> search(@Valid @RequestBody RagRequest request) {
        return ragService.searchOnly(request.getQuestion(), request.getTopK());
    }


}