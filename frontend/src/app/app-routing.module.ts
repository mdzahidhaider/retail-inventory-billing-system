import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth.guard';

import { PublicCatalogComponent } from './features/public/public-catalog/public-catalog.component';
import { LoginComponent } from './features/auth/login/login.component';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { DashboardComponent } from './features/dashboard/dashboard/dashboard.component';
import { ProductListComponent } from './features/inventory/product-list/product-list.component';
import { MenuManagementComponent } from './features/admin/menu-management/menu-management.component';
import { PermissionManagementComponent } from './features/admin/permission-management/permission-management.component';
import { RoleManagementComponent } from './features/admin/role-management/role-management.component';
import { UserManagementComponent } from './features/admin/user-management/user-management.component';
import { ProfileComponent } from './features/profile/profile.component';

const routes: Routes = [
  { path: '', redirectTo: 'catalog', pathMatch: 'full' },
  { path: 'catalog', component: PublicCatalogComponent },
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [AuthGuard],
    children: [
      { path: 'dashboard', component: DashboardComponent, data: { permission: 'REPORT_VIEW' } },
      { path: 'inventory/products', component: ProductListComponent, data: { permission: 'PRODUCT_VIEW' } },
      { path: 'admin/permissions', component: PermissionManagementComponent },
      { path: 'admin/menus',       component: MenuManagementComponent },
      { path: 'admin/roles',       component: RoleManagementComponent },
      { path: 'admin/users',       component: UserManagementComponent },
      { path: 'profile', component: ProfileComponent }
    ]
  },
  { path: '**', redirectTo: 'catalog' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}