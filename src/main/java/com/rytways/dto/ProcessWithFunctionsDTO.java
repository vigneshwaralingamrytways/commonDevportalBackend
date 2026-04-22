package com.rytways.dto;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class ProcessWithFunctionsDTO {
    private Integer processId;
    private String processName;
    private String processPath;
    private List<FunctionDTO> functions = new ArrayList<>();

    public ProcessWithFunctionsDTO(Integer processId, String processName, String processPath) {
        this.processId = processId;
        this.processName = processName;
        this.processPath = processPath;
    }

    public void addFunction(FunctionDTO function) {
        this.functions.add(function);
    }
}
