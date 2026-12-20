import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../../core/services/api.service';
import { LanguageService } from '../../../core/services/language.service';
import { ThemeService } from '../../../core/services/theme.service';
import { environment } from '../../../../environments/environment';

interface PublicShop {
  shopCode: string;
  shopName: string;
  address?: string;
}

// interface PublicProduct {
//   id: number;
//   sku: string;
//   name: string;
//   category: string;
//   unitPrice: number;
//   gstRate: number;
//   inStock: boolean;
//   imageUrl?: string;
// }
interface PublicProduct {
  id: number;
  sku: string;
  name: string;
  category: string;
  sellingPrice: number; 
  gstPercent: number;   
  inStock: boolean;
  imageUrl?: string | null;
}

interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

@Component({
  selector: 'app-public-catalog',
  standalone: false,
  templateUrl: './public-catalog.component.html',
  styleUrls: ['./public-catalog.component.scss']
})
export class PublicCatalogComponent implements OnInit {
  shops: PublicShop[] = [];
  products: PublicProduct[] = [];
  selectedShopCode = '';
  searchTerm = '';
  loading = false;
  uploadsBaseUrl = environment.uploadsBaseUrl;

  constructor(
    private api: ApiService,
    public lang: LanguageService,
    public theme: ThemeService
  ) {}

  ngOnInit(): void {
    this.loadShops();
  }

  loadShops(): void {
    this.api.call<PublicShop[]>('PUBLIC_SHOPS').subscribe({
      next: (res) => {
        this.shops = res.data ?? [];
        // this.products = res?.data?.content ?? [];
        if (this.shops.length > 0) {
          this.selectedShopCode = this.shops[0].shopCode;
          this.loadProducts();
        }
      }
    });
  }

  // loadProducts(): void {
  //   if (!this.selectedShopCode) return;
  //   this.loading = true;
  //   this.api
  //     .call<PublicProduct[]>('PUBLIC_PRODUCTS', {
  //       queryParams: {
  //         shopCode: this.selectedShopCode,
  //         search: this.searchTerm.trim() || undefined
  //       }
  //     })
  //     .subscribe({
  //       next: (res) => {
  //         // this.products = res.data ?? [];
  //         this.products = res?.data?.content ?? [];
  //         this.loading = false;
  //       },
  //       error: () => {
  //         this.products = [];
  //         this.loading = false;
  //       }
  //     });
  // }

  loadProducts(): void {
    if (!this.selectedShopCode) return;
    this.loading = true;
    this.api
      .call<PageResponse<PublicProduct>>('PUBLIC_PRODUCTS', {
        queryParams: {
          shopCode: this.selectedShopCode,
          keyword: this.searchTerm.trim() || undefined 
        }
      })
      .subscribe({
        next: (res) => {
          this.products = res?.data?.content ?? [];
          this.loading = false;
        },
        error: () => {
          this.products = [];
          this.loading = false;
        }
      });
  }

  getImageUrl(url?: string): string {
    if (!url) return '';
    return url.startsWith('http') ? url : `${this.uploadsBaseUrl}${url}`;
  }
}