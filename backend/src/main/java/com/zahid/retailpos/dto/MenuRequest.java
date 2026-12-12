package com.zahid.retailpos.dto;

import jakarta.validation.constraints.NotBlank;

public class MenuRequest {

    @NotBlank(message = "Menu title is required")
    private String title;

    private String routePath; // null for expandable parent menu; "/suppliers/list" for clickable leaf/submenu

    private String icon; // I will use bootstrap icons or any other library for this "local_shipping", "fa-solid fa-truck", "lucide-truck"

    private Long parentId; // null = Main Menu; non-null = Submenu under that parent

    private Integer displayOrder = 0;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getRoutePath() { return routePath; }
    public void setRoutePath(String routePath) { this.routePath = routePath; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
}