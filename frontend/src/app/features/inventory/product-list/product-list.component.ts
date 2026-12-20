import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ApiService } from '../../../core/services/api.service';

export interface Product {
  id: number;
  sku: string;
  name: string;
  category: string;
  sellingPrice: number;
  gstPercent: number;
  stockQuantity: number;
  lowStockThreshold: number;
  active?: boolean;
}

interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Component({
  selector: 'app-product-list',
  standalone: false,
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.scss']
})
export class ProductListComponent implements OnInit {
  products: Product[] = [];
  loading = false;
  error = '';

  // Filters & pagination
  keyword = '';
  category = '';
  lowStockOnly = false;
  page = 0;
  size = 10;
  totalPages = 0;
  totalElements = 0;

  // Modal state
  showModal = false;
  editingId: number | null = null;
  saving = false;
  form: FormGroup;

  constructor(private api: ApiService, private fb: FormBuilder) {
    this.form = this.fb.group({
      sku: ['', Validators.required],
      name: ['', Validators.required],
      category: ['', Validators.required],
      sellingPrice: [0, [Validators.required, Validators.min(0)]],
      gstPercent: [5, [Validators.required, Validators.min(0), Validators.max(28)]],
      stockQuantity: [0, [Validators.required, Validators.min(0)]],
      lowStockThreshold: [10, [Validators.required, Validators.min(0)]]
    });
  }

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(resetPage = false): void {
    if (resetPage) this.page = 0;
    this.loading = true;
    this.error = '';

    this.api
      .call<PageResponse<Product>>('PRODUCTS_LIST', {
        queryParams: {
          keyword: this.keyword.trim() || undefined,
          category: this.category.trim() || undefined,
          lowStockOnly: this.lowStockOnly || undefined,
          page: this.page,
          size: this.size
        }
      })
      .subscribe({
        next: (res) => {
          const data = res?.data;
          this.products = data?.content ?? [];
          this.totalPages = data?.totalPages ?? 0;
          this.totalElements = data?.totalElements ?? 0;
          this.loading = false;
        },
        error: (err) => {
          this.error = err?.error?.message || 'Failed to load products.';
          this.loading = false;
        }
      });
  }

  openCreateModal(): void {
    this.editingId = null;
    this.form.reset({
      sku: '',
      name: '',
      category: '',
      sellingPrice: 0,
      gstPercent: 5,
      stockQuantity: 0,
      lowStockThreshold: 10
    });
    this.showModal = true;
  }

  openEditModal(p: Product): void {
    this.editingId = p.id;
    this.form.patchValue({
      sku: p.sku,
      name: p.name,
      category: p.category,
      sellingPrice: p.sellingPrice,
      gstPercent: p.gstPercent,
      stockQuantity: p.stockQuantity,
      lowStockThreshold: p.lowStockThreshold ?? 10
    });
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
    this.saving = false;
  }

  saveProduct(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving = true;
    const payload = this.form.value;
    const request$ = this.editingId
      ? this.api.call<Product>('PRODUCT_UPDATE', {
          pathParams: { id: this.editingId },
          body: payload
        })
      : this.api.call<Product>('PRODUCT_CREATE', { body: payload });

    request$.subscribe({
      next: () => {
        this.closeModal();
        this.loadProducts();
      },
      error: (err) => {
        this.error = err?.error?.message || 'Failed to save product.';
        this.saving = false;
      }
    });
  }

  deleteProduct(p: Product): void {
    if (!confirm(`Deactivate "${p.name}"? It will be hidden from the store catalog.`)) {
      return;
    }
    this.api
      .call<void>('PRODUCT_DELETE', { pathParams: { id: p.id } })
      .subscribe({
        next: () => this.loadProducts(),
        error: (err) => {
          this.error = err?.error?.message || 'Failed to delete product.';
        }
      });
  }

  isLowStock(p: Product): boolean {
    const threshold = p.lowStockThreshold ?? 10;
    return p.stockQuantity <= threshold;
  }

  prevPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadProducts();
    }
  }

  nextPage(): void {
    if (this.page + 1 < this.totalPages) {
      this.page++;
      this.loadProducts();
    }
  }
}