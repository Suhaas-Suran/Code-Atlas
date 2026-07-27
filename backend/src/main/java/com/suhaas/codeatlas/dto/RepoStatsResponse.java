package com.suhaas.codeatlas.dto;

public class RepoStatsResponse {

    private String repoId;
    private int totalFiles;
    private int javaFileCount;
    private int classCount;
    private int interfaceCount;
    private int enumCount;
    private int controllerCount;
    private int serviceCount;
    private int repositoryCount;

    public RepoStatsResponse() {}

    public RepoStatsResponse(String repoId, int totalFiles, int javaFileCount,
                             int classCount, int interfaceCount, int enumCount,
                             int controllerCount, int serviceCount, int repositoryCount) {
        this.repoId = repoId;
        this.totalFiles = totalFiles;
        this.javaFileCount = javaFileCount;
        this.classCount = classCount;
        this.interfaceCount = interfaceCount;
        this.enumCount = enumCount;
        this.controllerCount = controllerCount;
        this.serviceCount = serviceCount;
        this.repositoryCount = repositoryCount;
    }

    public String getRepoId() { return repoId; }
    public void setRepoId(String repoId) { this.repoId = repoId; }
    public int getTotalFiles() { return totalFiles; }
    public void setTotalFiles(int totalFiles) { this.totalFiles = totalFiles; }
    public int getJavaFileCount() { return javaFileCount; }
    public void setJavaFileCount(int javaFileCount) { this.javaFileCount = javaFileCount; }
    public int getClassCount() { return classCount; }
    public void setClassCount(int classCount) { this.classCount = classCount; }
    public int getInterfaceCount() { return interfaceCount; }
    public void setInterfaceCount(int interfaceCount) { this.interfaceCount = interfaceCount; }
    public int getEnumCount() { return enumCount; }
    public void setEnumCount(int enumCount) { this.enumCount = enumCount; }
    public int getControllerCount() { return controllerCount; }
    public void setControllerCount(int controllerCount) { this.controllerCount = controllerCount; }
    public int getServiceCount() { return serviceCount; }
    public void setServiceCount(int serviceCount) { this.serviceCount = serviceCount; }
    public int getRepositoryCount() { return repositoryCount; }
    public void setRepositoryCount(int repositoryCount) { this.repositoryCount = repositoryCount; }
}