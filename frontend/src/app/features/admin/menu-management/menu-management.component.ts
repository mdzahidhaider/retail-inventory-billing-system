import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ApiService } from '../../../core/services/api.service';
import { MenuNode } from '../../../core/models/api.models';

@Component({
  selector: 'app-menu-management',
  standalone: false,
  templateUrl: './menu-management.component.html',
  styleUrls: ['./menu-management.component.scss']
})
export class MenuManagementComponent implements OnInit {
  menuTree: MenuNode[] = [];
  parentOptions: MenuNode[] = [];
  loading = false;
  error = '';

  showModal = false;
  editingId: number | null = null;
  saving = false;
  form: FormGroup;

  constructor(private api: ApiService, private fb: FormBuilder) {
    this.form = this.fb.group({
      title: ['', Validators.required],
      routePath: [''],
      icon: ['circle'],
      displayOrder: [0, Validators.min(0)],
      parentId: [null]
    });
  }

  ngOnInit(): void {
    this.loadMenus();
  }

  

  loadMenus(): void {
    this.loading = true;
    this.api.call<MenuNode[]>('RBAC_MENUS').subscribe({
      next: (res) => {
        this.menuTree = res?.data ?? [];
        this.parentOptions = this.menuTree;
        this.loading = false;
      },
      error: (err) => {
        this.error = err?.error?.message || 'Failed to load menus.';
        this.loading = false;
      }
    });
  }

  openCreateModal(parentId: number | null = null): void {
    this.editingId = null;
    this.form.reset({
      title: '',
      routePath: '',
      icon: parentId ? 'chevron_right' : 'folder',
      displayOrder: 0,
      parentId
    });
    this.showModal = true;
  }

  openEditModal(menu: MenuNode, parentId: number | null = null): void {
    this.editingId = menu.id;
    this.form.patchValue({
      title: menu.title,
      routePath: menu.routePath || '',
      icon: menu.icon || 'circle',
      displayOrder: menu.displayOrder ?? 0,
      parentId
    });
    this.showModal = true;
  }

  saveMenu(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving = true;
    const raw = this.form.value;
    const payload = {
      title: raw.title,
      routePath: raw.routePath?.trim() || null,
      icon: raw.icon?.trim() || 'circle',
      displayOrder: Number(raw.displayOrder) || 0,
      parentId: raw.parentId ? Number(raw.parentId) : null
    };

    const req$ = this.editingId
      ? this.api.call<MenuNode>('RBAC_MENU_UPDATE', { pathParams: { id: this.editingId }, body: payload })
      : this.api.call<MenuNode>('RBAC_MENU_CREATE', { body: payload });

    req$.subscribe({
      next: () => {
        this.showModal = false;
        this.saving = false;
        this.loadMenus();
      },
      error: (err) => {
        this.error = err?.error?.message || 'Failed to save menu.';
        this.saving = false;
      }
    });
  }

  deleteMenu(menu: MenuNode): void {
    if (!confirm(`Deactivate menu "${menu.title}"?`)) return;
    this.api.call<void>('RBAC_MENU_DELETE', { pathParams: { id: menu.id } }).subscribe({
      next: () => this.loadMenus(),
      error: (err) => {
        this.error = err?.error?.message || 'Failed to delete menu.';
      }
    });
  }
}