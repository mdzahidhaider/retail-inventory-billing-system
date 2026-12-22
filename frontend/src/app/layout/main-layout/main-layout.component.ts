import { Component, HostListener, OnInit } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { LanguageService } from '../../core/services/language.service';
import { ThemeService } from '../../core/services/theme.service';
import { ApiService } from '../../core/services/api.service';
import { MenuNode } from '../../core/models/api.models';
import { Router } from '@angular/router';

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
  userMenuOpen = false;

  constructor(
    public auth: AuthService,
    public lang: LanguageService,
    public theme: ThemeService,
    private api: ApiService,
    private router: Router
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

  toggleUserMenu(event: Event): void {
    event.stopPropagation();
    this.userMenuOpen = !this.userMenuOpen;
  }

  goToProfile(): void {
    this.userMenuOpen = false;
    this.router.navigate(['/profile']);
  }

  logout(): void {
    this.userMenuOpen = false;
    this.auth.logout();
  }

  @HostListener('document:click')
  closeUserMenu(): void {
    this.userMenuOpen = false;
  }
}