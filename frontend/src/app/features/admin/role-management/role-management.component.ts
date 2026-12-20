import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ApiService } from '../../../core/services/api.service';

export interface PermissionItem {
  id: number;
  code: string;
  httpMethod: string;
  apiPattern: string;
  moduleName: string;
  description?: string;
}

export interface MenuNode {
  id: number;
  title: string;
  routePath?: string;
  icon?: string;
  displayOrder: number;
  submenus: MenuNode[];
}

export interface RoleItem {
  id: number;
  name: string;
  description?: string;
  permissionIds: number[];
  permissionCodes: string[];
  menuIds: number[];
}

@Component({
  selector: 'app-role-management',
  standalone: false,
  templateUrl: './role-management.component.html',
  styleUrls: ['./role-management.component.scss']
})
export class RoleManagementComponent implements OnInit {
  roles: RoleItem[] = [];
  permissions: PermissionItem[] = [];
  menuTree: MenuNode[] = [];

  loading = false;
  error = '';
  showModal = false;
  editingId: number | null = null;
  saving = false;

  selectedPermissionIds = new Set<number>();
  selectedMenuIds = new Set<number>();
  form: FormGroup;

  constructor(private api: ApiService, private fb: FormBuilder) {
    this.form = this.fb.group({
      name: ['', Validators.required],
      description: ['']
    });
  }

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.loading = true;
    this.api.call<RoleItem[]>('RBAC_ROLES').subscribe({
      next: (res) => { this.roles = res?.data ?? []; this.loading = false; },
      error: (err) => { this.error = err?.error?.message || 'Failed to load roles'; this.loading = false; }
    });
    this.api.call<PermissionItem[]>('RBAC_PERMISSIONS').subscribe({
      next: (res) => { this.permissions = res?.data ?? []; }
    });
    this.api.call<MenuNode[]>('RBAC_MENUS').subscribe({
      next: (res) => { this.menuTree = res?.data ?? []; }
    });
  }

  openCreateModal(): void {
    this.editingId = null;
    this.form.reset({ name: '', description: '' });
    this.selectedPermissionIds.clear();
    this.selectedMenuIds.clear();
    this.showModal = true;
  }

  openEditModal(role: RoleItem): void {
    this.editingId = role.id;
    this.form.patchValue({ name: role.name, description: role.description || '' });
    this.selectedPermissionIds = new Set(role.permissionIds ?? []);
    this.selectedMenuIds = new Set(role.menuIds ?? []);
    this.showModal = true;
  }

  togglePermission(id: number): void {
    if (this.selectedPermissionIds.has(id)) {
      this.selectedPermissionIds.delete(id);
    } else {
      this.selectedPermissionIds.add(id);
    }
  }

  toggleMenu(id: number): void {
    if (this.selectedMenuIds.has(id)) {
      this.selectedMenuIds.delete(id);
    } else {
      this.selectedMenuIds.add(id);
    }
  }

  saveRole(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving = true;
    const payload = {
      name: this.form.value.name,
      description: this.form.value.description,
      permissionIds: Array.from(this.selectedPermissionIds),
      menuIds: Array.from(this.selectedMenuIds)
    };

    const req$ = this.editingId
      ? this.api.call<RoleItem>('RBAC_ROLE_UPDATE', { pathParams: { roleId: this.editingId }, body: payload })
      : this.api.call<RoleItem>('RBAC_ROLE_CREATE', { body: payload });

    req$.subscribe({
      next: () => {
        this.showModal = false;
        this.saving = false;
        this.loadAll();
      },
      error: (err) => {
        this.error = err?.error?.message || 'Failed to save role';
        this.saving = false;
      }
    });
  }
}