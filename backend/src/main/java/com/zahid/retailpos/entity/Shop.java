package com.zahid.retailpos.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "shops", uniqueConstraints = {
        @UniqueConstraint(columnNames = "shopCode")
})
public class Shop extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Shop code is required")
    @Column(nullable = false, unique = true, length = 30)
    private String shopCode; //  "SHOP-DEFAULT-01" Myplan for mobile app(used in /api/public/{shopCode}/get-products)

    @NotBlank(message = "Shop name is required")
    @Column(nullable = false)
    private String shopName;

    private String gstin;
    private String address;
    private String phone;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getShopCode() { return shopCode; }
    public void setShopCode(String shopCode) { this.shopCode = shopCode; }

    public String getShopName() { return shopName; }
    public void setShopName(String shopName) { this.shopName = shopName; }

    public String getGstin() { return gstin; }
    public void setGstin(String gstin) { this.gstin = gstin; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}