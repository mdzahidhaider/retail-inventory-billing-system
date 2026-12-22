import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import {
  HTTP_INTERCEPTORS,
  provideHttpClient,
  withInterceptorsFromDi
} from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

// Core Interceptor
import { AuthInterceptor } from './core/interceptors/auth.interceptor';

// Shared Pipe & Directive
import { TranslatePipe } from './shared/pipes/translate.pipe';
import { HasPermissionDirective } from './shared/directives/has-permission.directive';

// Pages & Layout
import { PublicCatalogComponent } from './features/public/public-catalog/public-catalog.component';
import { LoginComponent } from './features/auth/login/login.component';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { DashboardComponent } from './features/dashboard/dashboard/dashboard.component';
import { ProductListComponent } from './features/inventory/product-list/product-list.component';
import { MenuManagementComponent } from './features/admin/menu-management/menu-management.component';
import { PermissionManagementComponent } from './features/admin/permission-management/permission-management.component';
import { RoleManagementComponent } from './features/admin/role-management/role-management.component';
import { UserManagementComponent } from './features/admin/user-management/user-management.component';
import { LoaderComponent } from './shared/components/loader/loader.component';
import { LoaderInterceptor } from './core/interceptors/loader.interceptor';
import { ProfileComponent } from './features/profile/profile.component';

@NgModule({
  declarations: [
    AppComponent,
    TranslatePipe,
    HasPermissionDirective,
    PublicCatalogComponent,
    LoginComponent,
    MainLayoutComponent,
    DashboardComponent,
    ProductListComponent,
    MenuManagementComponent,
    PermissionManagementComponent,
    RoleManagementComponent,
    UserManagementComponent,
    LoaderComponent,
    ProfileComponent,
    
  ],
  imports: [
    BrowserModule,
    FormsModule,
    ReactiveFormsModule,
    AppRoutingModule
  ],
  providers: [
    provideHttpClient(withInterceptorsFromDi()),
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    },
    {
    provide: HTTP_INTERCEPTORS,
    useClass: LoaderInterceptor,
    multi: true
  }
    
  ],
  bootstrap: [AppComponent]
})
export class AppModule {}