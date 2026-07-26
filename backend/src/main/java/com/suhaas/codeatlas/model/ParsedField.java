package com.suhaas.codeatlas.model;

public class ParsedField {
    private String name;
    private String type;

    public ParsedField() {}
    public ParsedField(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
