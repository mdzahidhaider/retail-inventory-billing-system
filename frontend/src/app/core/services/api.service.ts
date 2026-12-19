import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { API_ENDPOINTS, ApiEndpointKey, EndpointConfig } from '../constants/api-endpoints';
import { ApiResponse } from '../models/api.models';

export interface ApiCallOptions {
  pathParams?: Record<string, string | number>;
  queryParams?: Record<string, string | number | boolean | null | undefined>;
  body?: unknown;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  constructor(private http: HttpClient) {}

  /**
   * Standard JSON API call returning ApiResponse<T>
   */
  call<T>(key: ApiEndpointKey, options?: ApiCallOptions): Observable<ApiResponse<T>> {
    const config: EndpointConfig = API_ENDPOINTS[key];
    const url = this.buildUrl(config.path, options?.pathParams);
    const params = this.buildParams(options?.queryParams);

    switch (config.method) {
      case 'GET':
        return this.http.get<ApiResponse<T>>(url, { params });
      case 'POST':
        return this.http.post<ApiResponse<T>>(url, options?.body ?? {}, { params });
      case 'PUT':
        return this.http.put<ApiResponse<T>>(url, options?.body ?? {}, { params });
      case 'DELETE':
        return this.http.delete<ApiResponse<T>>(url, { params });
    }
  }

  /**
   * Binary Blob download (e.g., GST Invoice PDF)
   */
  downloadBlob(key: ApiEndpointKey, options?: ApiCallOptions): Observable<Blob> {
    const config: EndpointConfig = API_ENDPOINTS[key];
    const url = this.buildUrl(config.path, options?.pathParams);
    const params = this.buildParams(options?.queryParams);
    return this.http.get(url, { params, responseType: 'blob' });
  }

  private buildUrl(pathTemplate: string, pathParams?: Record<string, string | number>): string {
    let resolved = pathTemplate;
    if (pathParams) {
      for (const [paramKey, paramVal] of Object.entries(pathParams)) {
        resolved = resolved.replace(`{${paramKey}}`, encodeURIComponent(String(paramVal)));
      }
    }
    return `${environment.apiBaseUrl}${resolved}`;
  }

  private buildParams(queryParams?: Record<string, string | number | boolean | null | undefined>): HttpParams {
    let params = new HttpParams();
    if (!queryParams) return params;

    for (const [key, value] of Object.entries(queryParams)) {
      if (value !== null && value !== undefined && value !== '') {
        params = params.set(key, String(value));
      }
    }
    return params;
  }
}