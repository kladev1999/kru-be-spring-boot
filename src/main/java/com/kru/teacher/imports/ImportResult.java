package com.kru.teacher.imports;


import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class ImportResult {
    private int totalRows;
    private int success;
    private int failed;
    private List<ImportErrorItem> errors = new ArrayList<>();
}
