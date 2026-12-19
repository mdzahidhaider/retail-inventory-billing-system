import { Component } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';
import { LanguageService } from '../../core/services/language.service';
import { ThemeService } from '../../core/services/theme.service';
import { MenuNode } from '../../core/models/api.models';

@Component({
  selector: 'app-main-layout',
  standalone: false,
  templateUrl: './main-layout.component.html',
  styleUrls: ['./main-layout.component.scss']
})
export class MainLayoutComponent {
  sidebarOpen = true;
  expandedIds = new Set<number>();

  constructor(
    public auth: AuthService,
    public lang: LanguageService,
    public theme: ThemeService
  ) {}

  get menuTree(): MenuNode[] {
    return this.auth.session?.menuTree ?? [];
  }

  toggleGroup(id: number): void {
    if (this.expandedIds.has(id)) {
      this.expandedIds.delete(id);
    } else {
      this.expandedIds.add(id);
    }
  }
}