import { Injectable } from '@angular/core';
import {
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
  HttpErrorResponse
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { AuthService } from '../services/auth.service';
import { API_ENDPOINTS } from '../constants/api-endpoints';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  private readonly publicPaths = Object.values(API_ENDPOINTS)
    .filter((ep) => 'isPublic' in ep && ep.isPublic)
    .map((ep) => `/api${ep.path}`);

  constructor(private authService: AuthService) {}

  intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    const token = this.authService.token;
    const isPublic = this.publicPaths.some((path) => req.url.includes(path));

    const cloned =
      token && !isPublic
        ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
        : req;

    return next.handle(cloned).pipe(
      catchError((err: HttpErrorResponse) => {
        if (err.status === 401 && !isPublic) {
          this.authService.logout();
        }
        return throwError(() => err);
      })
    );
  }
}