import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { LanguageService } from '../../core/services/language.service';
import { ThemeService } from '../../core/services/theme.service';
import { ApiService } from '../../core/services/api.service';
import { MenuNode } from '../../core/models/api.models';

@Component({
  selector: 'app-main-layout',
  standalone: false,
  templateUrl: './main-layout.component.html',
  styleUrls: ['./main-layout.component.scss']
})
export class MainLayoutComponent implements OnInit {
  sidebarOpen = true;
  expandedIds = new Set<number>();
  menuTree: MenuNode[] = [];

  constructor(
    public auth: AuthService,
    public lang: LanguageService,
    public theme: ThemeService,
    private api: ApiService
  ) {}

  ngOnInit(): void {
    this.api.call<MenuNode[]>('RBAC_MY_MENUS').subscribe({
      next: (res) => {
        this.menuTree = res?.data ?? [];
      },
      error: () => {
        this.menuTree = this.auth.session?.menuTree ?? [];
      }
    });
  }

  toggleGroup(id: number): void {
    if (this.expandedIds.has(id)) {
      this.expandedIds.delete(id);
    } else {
      this.expandedIds.add(id);
    }
  }
}