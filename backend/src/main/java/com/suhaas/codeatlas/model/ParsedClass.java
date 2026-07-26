package com.suhaas.codeatlas.model;

import java.util.ArrayList;
import java.util.List;

public class ParsedClass {

    public enum Kind { CLASS, INTERFACE, ENUM }

    private String name;
    private String packageName;
    private String filePath;
    private Kind kind;
    private String superclass; // null if none
    private List<String> implementedInterfaces = new ArrayList<>();
    private List<ParsedField> fields = new ArrayList<>();
    private List<ParsedMethod> methods = new ArrayList<>();
    private List<String> imports = new ArrayList<>();

    public ParsedClass() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public Kind getKind() { return kind; }
    public void setKind(Kind kind) { this.kind = kind; }
    public String getSuperclass() { return superclass; }
    public void setSuperclass(String superclass) { this.superclass = superclass; }
    public List<String> getImplementedInterfaces() { return implementedInterfaces; }
    public void setImplementedInterfaces(List<String> v) { this.implementedInterfaces = v; }
    public List<ParsedField> getFields() { return fields; }
    public void setFields(List<ParsedField> fields) { this.fields = fields; }
    public List<ParsedMethod> getMethods() { return methods; }
    public void setMethods(List<ParsedMethod> methods) { this.methods = methods; }
    public List<String> getImports() { return imports; }
    public void setImports(List<String> imports) { this.imports = imports; }

    public String getQualifiedName() {
        return (packageName == null || packageName.isBlank()) ? name : packageName + "." + name;
    }
}