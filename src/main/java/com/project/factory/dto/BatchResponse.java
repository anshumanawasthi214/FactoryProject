package com.project.factory.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class BatchResponse {

    private int accepted;
    private int deduped;
    private int updated;
    private int rejected;

    private List<Rejection> rejections = new ArrayList<>();

    // getters & setters
}
