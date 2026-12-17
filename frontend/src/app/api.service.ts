import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  login(numeroEmpleado: string, password: string): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/auth/login`, { numeroEmpleado, password }).pipe(
      tap(res => {
        if (res?.token) {
          localStorage.setItem('jwt_token', res.token);
          localStorage.setItem('empleado_nombre', res.nombreCompleto);
        }
      })
    );
  }

  logout(): void {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('empleado_nombre');
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('jwt_token');
  }

  // Vehículos y Categorías
  getVehiculos(): Observable<any[]> { return this.http.get<any[]>(`${this.baseUrl}/vehiculos`); }
  getVehiculosDisponibles(): Observable<any[]> { return this.http.get<any[]>(`${this.baseUrl}/vehiculos/disponibles`); }
  getCategorias(): Observable<any[]> { return this.http.get<any[]>(`${this.baseUrl}/categorias`); }
  crearVehiculo(data: any): Observable<any> { return this.http.post<any>(`${this.baseUrl}/vehiculos`, data); }

  // Clientes
  getClientes(): Observable<any[]> { return this.http.get<any[]>(`${this.baseUrl}/clientes`); }
  crearCliente(data: any): Observable<any> { return this.http.post<any>(`${this.baseUrl}/clientes`, data); }

  // Rentas y Devoluciones
  getRentas(): Observable<any[]> { return this.http.get<any[]>(`${this.baseUrl}/rentas`); }
  registrarRenta(data: any): Observable<any> { return this.http.post<any>(`${this.baseUrl}/rentas`, data); }
  registrarDevolucion(rentaId: number, fechaDevolucion: string, tieneFallaMecanica: boolean): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/rentas/${rentaId}/devolucion`, {
      fechaDevolucion,
      tieneFallaMecanica
    });
  }
}