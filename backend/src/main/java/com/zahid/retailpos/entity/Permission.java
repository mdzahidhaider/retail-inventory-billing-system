package com.zahid.retailpos.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "permissions", uniqueConstraints = {
        @UniqueConstraint(columnNames = "code")
})
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 80)
    private String code; // e.g., "PRODUCT_CREATE", "PRODUCT_VIEW", "RBAC_MANAGE"

    @Column(nullable = false, length = 10)
    private String httpMethod; // GET, POST, PUT, DELETE

    @Column(nullable = false)
    private String apiPattern; // e.g., "/api/products/**"

    @Column(nullable = false, length = 50)
    private String moduleName; // e.g., "Inventory", "Billing", "Administration"

    private String description;

    public Permission() {}

    public Permission(String code, String httpMethod, String apiPattern, String moduleName, String description) {
        this.code = code;
        this.httpMethod = httpMethod;
        this.apiPattern = apiPattern;
        this.moduleName = moduleName;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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