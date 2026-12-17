import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html', 
  styleUrl: './app.css'       
})
export class App implements OnInit {
  // Estado general
  isLoggedIn = false;
  activeTab: 'vehiculos' | 'clientes' | 'rentas' = 'vehiculos';
  empleadoNombre = '';
  mensaje = '';
  error = '';

  // Login
  numeroEmpleado = 'EMP001';
  password = '';

  // Datos
  vehiculos: any[] = [];
  categorias: any[] = [];
  clientes: any[] = [];
  rentas: any[] = [];

  // Formularios
  nuevoVehiculo = { marca: '', modelo: '', anio: 2025, placas: '', color: '', categoriaId: 1 };
  nuevoCliente = { nombreCompleto: '', direccion: '', fechaNacimiento: '', telefono: '' };
  nuevaRenta = { clienteId: 1, vehiculoId: 1, empleadoId: 1, fechaInicio: '', fechaFin: '' };

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.isLoggedIn = this.api.isLoggedIn();
    if (this.isLoggedIn) {
      this.empleadoNombre = localStorage.getItem('empleado_nombre') || 'Empleado';
      this.cargarDatos();
    }
  }

  iniciarSesion(): void {
    this.limpiarAlertas();
    this.api.login(this.numeroEmpleado, this.password).subscribe({
      next: (res) => {
        this.isLoggedIn = true;
        this.empleadoNombre = res.nombreCompleto;
        this.password = '';
        this.cargarDatos();
      },
      error: () => {
        this.error = 'Credenciales inválidas. Verifica tu número de empleado y contraseña.';
      }
    });
  }

  cerrarSesion(): void {
    this.api.logout();
    this.isLoggedIn = false;
    this.limpiarAlertas();
  }

  cargarDatos(): void {
    this.api.getVehiculos().subscribe(data => this.vehiculos = data);
    this.api.getCategorias().subscribe(data => this.categorias = data);
    this.api.getClientes().subscribe(data => this.clientes = data);
    this.api.getRentas().subscribe(data => this.rentas = data);
  }

  guardarVehiculo(): void {
    this.limpiarAlertas();
    this.api.crearVehiculo(this.nuevoVehiculo).subscribe({
      next: () => {
        this.mensaje = 'Vehículo registrado correctamente.';
        this.nuevoVehiculo = { marca: '', modelo: '', anio: 2025, placas: '', color: '', categoriaId: 1 };
        this.cargarDatos();
      },
      error: (err) => this.error = err.error?.error || 'No se pudo registrar el vehículo.'
    });
  }

  guardarCliente(): void {
    this.limpiarAlertas();
    this.api.crearCliente(this.nuevoCliente).subscribe({
      next: () => {
        this.mensaje = 'Cliente registrado correctamente.';
        this.nuevoCliente = { nombreCompleto: '', direccion: '', fechaNacimiento: '', telefono: '' };
        this.cargarDatos();
      },
      error: (err) => this.error = err.error?.error || 'No se pudo registrar el cliente.'
    });
  }

  guardarRenta(): void {
    this.limpiarAlertas();
    this.api.registrarRenta(this.nuevaRenta).subscribe({
      next: () => {
        this.mensaje = 'Renta registrada correctamente.';
        this.cargarDatos();
      },
      error: (err) => this.error = err.error?.error || 'No se pudo registrar la renta.'
    });
  }

  devolverVehiculo(rentaId: number, tieneFalla: boolean): void {
    this.limpiarAlertas();
    const hoy = new Date().toISOString().split('T')[0];
    this.api.registrarDevolucion(rentaId, hoy, tieneFalla).subscribe({
      next: () => {
        this.mensaje = tieneFalla
          ? 'Devolución registrada. Vehículo marcado con FALLA MECÁNICA.'
          : 'Devolución registrada. Vehículo nuevamente DISPONIBLE.';
        this.cargarDatos();
      },
      error: (err) => this.error = err.error?.error || 'No se pudo registrar la devolución.'
    });
  }

  private limpiarAlertas(): void {
    this.mensaje = '';
    this.error = '';
  }
}
