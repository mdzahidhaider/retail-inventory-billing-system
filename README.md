# Retail Inventory & Automated Billing System (POS)

Full-stack retail inventory management and automated GST billing application built with **Java 17, Spring Boot, Spring Security (JWT), Angular, and MySQL**.

## Overview
Modeled on real-world FMCG retail store operations, this system replaces manual stock registers and paper billing with role-based staff access, dynamic inventory search, low-stock threshold alerts, and atomic (`@Transactional`) invoice generation.

## Tech Stack
- **Backend:** Java 17, Spring Boot, Spring Data JPA, Spring Security (JWT), Hibernate, Maven
- **Frontend:** Angular, TypeScript, RxJS, Reactive Forms
- **Database:** MySQL 8 (Relational Schema, Indexing, UTF-8)

## Project Structure
- `backend/` — Spring Boot REST API (`Controller -> Service/ServiceImpl -> Repository + JPA Specification`)
- `frontend/` — Angular SPA (`Dashboard, Inventory Management, POS Billing Cart`)

## Development Roadmap
- [x] **Milestone 1:** Spring Boot project setup, MySQL integration, base audit entity, and initial Product REST API (`/api/products`)
- [ ] **Milestone 2:** Service/ServiceImpl layer, dynamic `ProductSpecification` filtering, pagination, and `@RestControllerAdvice` global exception handling
- [ ] **Milestone 3:** JWT Authentication & Role-Based Access Control (`ADMIN`, `CASHIER`)
- [ ] **Milestone 4:** Transactional Billing (`@Transactional`) with automatic stock deduction & low-stock alerts
- [ ] **Milestone 5:** Angular Frontend (Dashboard, Inventory Management, POS Billing Cart)

## Local Setup (Backend)
1. Create a MySQL database named `retail_pos_db`.
2. Set your MySQL password via the `DB_PASSWORD` environment variable (or update `backend/src/main/resources/application.properties` locally).
3. Run `RetailposApplication` on `http://localhost:8080`.
