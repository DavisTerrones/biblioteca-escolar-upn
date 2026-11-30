import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import {
  BibliotecaApiService, Libro, Lector, Prestamo, Sancion, Ejemplar,
  NuevoLibro, NuevoLector
} from './biblioteca-api.service';

type Seccion = 'catalogo' | 'lectores' | 'prestamos' | 'sanciones' | 'pruebas';
interface Incidencia { hora: string; accion: string; codigo: number; mensaje: string; }

@Component({
  selector: 'app-root', standalone: true, imports: [CommonModule, FormsModule],
  templateUrl: './app.component.html', styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  readonly api = inject(BibliotecaApiService);
  readonly seccion = signal<Seccion>('catalogo');
  readonly libros = signal<Libro[]>([]);
  readonly lectores = signal<Lector[]>([]);
  readonly prestamos = signal<Prestamo[]>([]);
  readonly sanciones = signal<Sancion[]>([]);
  readonly ejemplarActual = signal<Ejemplar | null>(null);
  readonly incidencias = signal<Incidencia[]>([]);
  readonly totalLibros = signal(0);
  readonly catalogoActualizado = signal(false);
  readonly ocupado = signal(false);
  readonly aviso = signal('');
  readonly error = signal('');
  readonly apiDisponible = signal<boolean | null>(null);
  readonly activos = computed(() => this.prestamos().filter(p => p.estado === 'ACTIVO').length);
  readonly credenciales = computed(() => this.api.tieneCredenciales());

  usuario = 'bibliotecario';
  clave = '';
  busqueda = ''; categoria = '';
  libro: NuevoLibro = {titulo:'',autor:'',categoria:'',ubicacion:'',cantidadEjemplares:1};
  lector: NuevoLector = {dni:'',codigoEstudiante:'',nombres:'',apellidos:'',nivel:'SECUNDARIA',grado:'',seccion:'',turno:'MANANA'};
  lectorSeleccionado = 0;
  codigoEjemplar = '';
  condicion = 'BUENO';

  ngOnInit(): void { this.cargarLibros(); }

  irA(s: Seccion): void {
    this.seccion.set(s); this.limpiarMensajes();
    if (s === 'catalogo') this.cargarLibros();
    if (s === 'lectores') this.cargarLectores();
    if (s === 'prestamos') { this.cargarLectores(); this.cargarPrestamos(); }
    if (s === 'sanciones') this.cargarSanciones();
  }

  conectar(): void {
    const usuario = this.usuario.trim();
    const clave = this.clave;
    this.clave = ''; // La contraseña no permanece en el campo del formulario.
    this.limpiarMensajes();
    if (!usuario || !clave) {
      this.api.borrarCredenciales();
      this.error.set('Introduce el usuario y la contraseña temporal del bibliotecario.');
      return;
    }
    this.ocupado.set(true);
    // Primero verifica el acceso en el backend; NO marca sesión válida sin HTTP 200.
    this.api.validarCredenciales(usuario, clave).subscribe({
      next: lectores => {
        this.api.configurarCredenciales(usuario, clave);
        this.lectores.set(lectores);
        this.exito('Credenciales verificadas. Acceso de bibliotecario autorizado.');
        if (this.seccion() === 'prestamos') this.cargarPrestamos();
        else if (this.seccion() === 'sanciones') this.cargarSanciones();
      },
      error: e => {
        this.api.borrarCredenciales();
        this.fallo('Verificar credenciales', e);
      }
    });
  }
  desconectar(): void {
    this.api.borrarCredenciales();
    this.lectores.set([]);
    this.prestamos.set([]);
    this.sanciones.set([]);
    this.aviso.set('Credenciales descartadas de la memoria.');
  }
  limpiarMensajes(): void { this.error.set(''); this.aviso.set(''); }

  private fallo(accion: string, e: unknown): void {
    const h = e instanceof HttpErrorResponse ? e : null;
    const codigo = h?.status ?? 0;
    let mensaje = '';
    if (codigo === 0 || codigo === 502 || codigo === 503 || codigo === 504) {
      this.apiDisponible.set(false);
      mensaje = 'No se pudo comunicar con Spring Boot. Comprueba el servidor en el puerto 8081 y vuelve a pulsar Actualizar.';
    } else if (codigo === 500) {
      // Un 500 puede provenir del backend o del proxy de Angular cuando se desconecta.
      this.apiDisponible.set(null);
      mensaje = 'No se pudo actualizar la información. Comprueba que Spring Boot esté iniciado (puerto 8081) y vuelve a pulsar Actualizar.';
    } else {
      this.apiDisponible.set(true);
      const detalle = h?.error;
      mensaje = typeof detalle === 'object' && detalle !== null
        ? (detalle.mensaje ?? detalle.message ?? detalle.error ?? '') : '';
      if (!mensaje || mensaje === 'Unauthorized') {
        mensaje = codigo === 401 ? 'Acceso denegado: configura el usuario bibliotecario y su contraseña temporal.'
          : codigo === 403 ? 'La cuenta no tiene permisos para esta operación.'
          : codigo === 404 ? 'El registro solicitado no existe.'
          : codigo === 409 ? 'La operación incumple una regla del negocio (conflicto).'
          : codigo === 400 ? 'Los datos enviados no cumplen las validaciones del servidor.'
          : `Solicitud rechazada (HTTP ${codigo}).`;
      }
    }
    const texto = `HTTP ${codigo}: ${mensaje}`;
    this.error.set(texto);
    this.aviso.set('');
    this.incidencias.update(v => [{hora: new Date().toLocaleTimeString(), accion, codigo, mensaje: texto}, ...v]);
    this.ocupado.set(false);
  }
  private exito(mensaje: string): void {
    this.apiDisponible.set(true);
    this.aviso.set(mensaje); this.error.set(''); this.ocupado.set(false);
  }

  cargarLibros(): void {
    this.limpiarMensajes();
    this.ocupado.set(true);
    this.catalogoActualizado.set(false);
    this.api.libros(this.busqueda, this.categoria).subscribe({
      next: r => {
        this.libros.set(r.content ?? []);
        this.totalLibros.set(r.totalElements ?? 0);
        this.catalogoActualizado.set(true);
        this.exito('Catálogo actualizado desde MySQL mediante Spring Boot.');
      },
      error: e => {
        // Una consulta fallida nunca debe presentarse como un resultado actualizado.
        this.libros.set([]);
        this.totalLibros.set(0);
        this.catalogoActualizado.set(false);
        this.fallo('Consultar catálogo', e);
      }
    });
  }
  crearLibro(): void {
    this.ocupado.set(true);
    this.api.crearLibro(this.libro).subscribe({
      next: r => { this.libro = {titulo:'',autor:'',categoria:'',ubicacion:'',cantidadEjemplares:1}; this.exito(`Libro registrado con ID ${r.id}.`); this.cargarLibros(); },
      error: e => this.fallo('Registrar libro', e)
    });
  }
  cargarLectores(): void {
    this.ocupado.set(true);
    this.api.lectores().subscribe({
      next: r => { this.lectores.set(r); this.exito('Lectores consultados desde el backend.'); },
      error: e => this.fallo('Consultar lectores', e)
    });
  }
  crearLector(): void {
    this.ocupado.set(true);
    this.api.crearLector(this.lector).subscribe({
      next: r => { this.lector = {dni:'',codigoEstudiante:'',nombres:'',apellidos:'',nivel:'SECUNDARIA',grado:'',seccion:'',turno:'MANANA'}; this.exito(`Lector registrado con ID ${r.id}.`); this.cargarLectores(); },
      error: e => this.fallo('Registrar lector', e)
    });
  }
  cargarPrestamos(): void {
    this.ocupado.set(true);
    this.api.prestamos().subscribe({
      next: r => { this.prestamos.set(r); this.exito('Préstamos actualizados desde el backend.'); },
      error: e => this.fallo('Consultar préstamos', e)
    });
  }
  comprobarEjemplar(): void {
    if (!this.codigoEjemplar.trim()) { this.error.set('Escribe un código de ejemplar.'); return; }
    this.ocupado.set(true); this.ejemplarActual.set(null);
    this.api.ejemplar(this.codigoEjemplar).subscribe({
      next: r => { this.ejemplarActual.set(r); this.exito(`Ejemplar ${r.codigo}: ${r.estado}`); },
      error: e => this.fallo('Verificar disponibilidad', e)
    });
  }
  crearPrestamo(): void {
    if (!this.lectorSeleccionado || !this.codigoEjemplar.trim()) {
      this.error.set('Selecciona un lector y escribe el código del ejemplar.'); return;
    }
    this.ocupado.set(true);
    this.api.crearPrestamo(Number(this.lectorSeleccionado), this.codigoEjemplar).subscribe({
      next: r => { this.ejemplarActual.set(null); this.codigoEjemplar=''; this.exito(`Préstamo ${r.id} creado hasta ${r.fechaLimite}.`); this.cargarPrestamos(); },
      error: e => this.fallo('Registrar préstamo', e)
    });
  }
  renovar(id: number): void {
    this.ocupado.set(true);
    this.api.renovarPrestamo(id).subscribe({
      next: r => { this.exito(`Préstamo ${id} renovado hasta ${r.fechaLimite}.`); this.cargarPrestamos(); },
      error: e => this.fallo('Renovar préstamo', e)
    });
  }
  devolver(id: number): void {
    this.ocupado.set(true);
    this.api.devolverPrestamo(id, this.condicion).subscribe({
      next: r => { this.exito(`Préstamo ${id} devuelto el ${r.fechaDevolucion}.`); this.cargarPrestamos(); },
      error: e => this.fallo('Devolver préstamo', e)
    });
  }
  cargarSanciones(): void {
    this.ocupado.set(true);
    this.api.sanciones().subscribe({
      next: r => {this.sanciones.set(r); this.exito('Sanciones recuperadas desde la base de datos.');},
      error: e => this.fallo('Consultar sanciones', e)
    });
  }
  prueba(caso: '400'|'401'|'404'): void {
    this.ocupado.set(true); this.limpiarMensajes();
    const solicitud: Observable<Libro | Lector> = caso === '400' ? this.api.probarValidacion() :
      caso === '401' ? this.api.probarSinCredenciales() : this.api.buscarLibroInexistente();
    solicitud.subscribe({
      next: () => this.exito('La solicitud obtuvo una respuesta exitosa; revisa las reglas esperadas.'),
      error: e => this.fallo(`Prueba controlada ${caso}`, e)
    });
  }
}
