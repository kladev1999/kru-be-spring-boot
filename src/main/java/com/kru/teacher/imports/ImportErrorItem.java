package com.kru.teacher.imports;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor
public class ImportErrorItem {
    private int row;       // 1-based (รวม header = row 1)
    private String column; // Thai column name
    private String message;
}
