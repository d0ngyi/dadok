package com.dadok.controller;

import com.dadok.dto.ReviewCreateRequestDTO;
import com.dadok.dto.ReviewResponseDTO;
import com.dadok.entity.Review;
import com.dadok.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ReviewResponseDTO registerReview(@RequestBody ReviewCreateRequestDTO requestDTO){
        Review review = reviewService.registerReview(requestDTO);

        return ReviewResponseDTO.from(review);

    }
}
