import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Dashboard } from './dados-dashboard';

@Injectable({
  providedIn: 'root',
})
export class DashboardService {
  http = inject(HttpClient);

  obterDashboard(): Observable<Dashboard> {
    return this.http.get<Dashboard>('http://localhost:8080/dashboard');
  }
}
