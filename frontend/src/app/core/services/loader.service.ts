import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class LoaderService {
  private activeRequests = 0;
  private showTimer: any = null;
  private readonly _loading$ = new BehaviorSubject<boolean>(false);
  readonly loading$ = this._loading$.asObservable();

  show(): void {
    this.activeRequests++;
    if (this.activeRequests === 1) {
      this.showTimer = setTimeout(() => {
        if (this.activeRequests > 0) {
          this._loading$.next(true);
        }
      }, 150);
    }
  }

  hide(): void {
    if (this.activeRequests > 0) {
      this.activeRequests--;
    }
    if (this.activeRequests === 0) {
      clearTimeout(this.showTimer);
      this._loading$.next(false);
    }
  }

  forceHide(): void {
    this.activeRequests = 0;
    clearTimeout(this.showTimer);
    this._loading$.next(false);
  }
}