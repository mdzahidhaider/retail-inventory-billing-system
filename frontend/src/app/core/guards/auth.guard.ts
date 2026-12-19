import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivate, Router, UrlTree } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({ providedIn: 'root' })
export class AuthGuard implements CanActivate {
  constructor(private authService: AuthService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot): boolean | UrlTree {
    if (!this.authService.isLoggedIn) {
      return this.router.createUrlTree(['/login']);
    }

    const requiredPermission = route.data['permission'] as string | undefined;
    if (requiredPermission && !this.authService.hasPermission(requiredPermission)) {
      return this.router.createUrlTree(['/dashboard']);
    }

    return true;
  }
}