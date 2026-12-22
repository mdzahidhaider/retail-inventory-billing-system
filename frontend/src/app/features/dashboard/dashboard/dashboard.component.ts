import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../../core/services/api.service';

interface TopProduct {
  productName: string;
  totalQuantitySold: number;
  totalSalesAmount: number;
}

interface DashboardSummary {
  todayRevenue: number;
  todayInvoices: number;
  totalRevenue: number;
  totalProducts: number;
  lowStockCount: number;
  topSellingProducts: TopProduct[];
}

@Component({
  selector: 'app-dashboard',
  standalone: false,
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  summary: DashboardSummary | null = null;
  loading = true;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.api.call<DashboardSummary>('DASHBOARD_SUMMARY').subscribe({
      next: (res) => {
        this.summary = res.data;
        this.loading = false;
      },
      error: (err) => {
        this.error = err?.error?.message || 'Failed to load dashboard metrics.';
        this.loading = false;
      }
    });
  }
}