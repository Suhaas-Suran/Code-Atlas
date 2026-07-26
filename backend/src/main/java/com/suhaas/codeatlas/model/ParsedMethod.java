package com.suhaas.codeatlas.model;

import java.util.ArrayList;
import java.util.List;

public class ParsedMethod {
    private String name;
    private String returnType;
    private List<String> parameterTypes = new ArrayList<>();

    public ParsedMethod() {}
    public ParsedMethod(String name, String returnType, List<String> parameterTypes) {
        this.name = name;
        this.returnType = returnType;
        this.parameterTypes = parameterTypes;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getReturnType() { return returnType; }
    public void setReturnType(String returnType) { this.returnType = returnType; }
    public List<String> getParameterTypes() { return parameterTypes; }
    public void setParameterTypes(List<String> parameterTypes) { this.parameterTypes = parameterTypes; }
}