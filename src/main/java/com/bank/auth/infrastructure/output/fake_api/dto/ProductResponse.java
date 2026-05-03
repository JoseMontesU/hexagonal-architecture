package com.bank.auth.infrastructure.output.fake_api.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String title;
    private Double price;
    private String description;
    private String category;
    private String image;
    private Rating rating;

    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Rating {
        private Double rate;
        private Integer count;
    }
}
