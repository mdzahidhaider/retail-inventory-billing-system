package com.zahid.retailpos.dto;

import java.util.ArrayList;
import java.util.List;

public class MenuTreeResponse {
    private Long id;
    private String title;
    private String routePath;
    private String icon;
    private Integer displayOrder;
    private List<MenuTreeResponse> submenus = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getRoutePath() { return routePath; }
    public void setRoutePath(String routePath) { this.routePath = routePath; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public List<MenuTreeResponse> getSubmenus() { return submenus; }
    public void setSubmenus(List<MenuTreeResponse> submenus) { this.submenus = submenus; }
}