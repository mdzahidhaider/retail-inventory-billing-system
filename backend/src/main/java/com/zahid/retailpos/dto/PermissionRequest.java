package com.zahid.retailpos.dto;

import jakarta.validation.constraints.NotBlank;

public class PermissionRequest {

    @NotBlank(message = "Permission code is required")
    private String code; // e.g., "SUPPLIER_CREATE"

    @NotBlank(message = "HTTP method is required")
    private String httpMethod; // GET, POST, PUT, DELETE, ALL

    @NotBlank(message = "API pattern is required")
    private String apiPattern; // e.g., "/api/suppliers/**"

    @NotBlank(message = "Module name is required")
    private String moduleName; // e.g., "Suppliers"

    private String description;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getHttpMethod() { return httpMethod; }
    public void setHttpMethod(String httpMethod) { this.httpMethod = httpMethod; }

    public String getApiPattern() { return apiPattern; }
    public void setApiPattern(String apiPattern) { this.apiPattern = apiPattern; }

    public String getModuleName() { return moduleName; }
    public void setModuleName(String moduleName) { this.moduleName = moduleName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}