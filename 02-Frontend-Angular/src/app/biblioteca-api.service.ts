import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

// Las solicitudes van al mismo host de Angular; el proxy local las envía a Spring Boot:8081.
const API = '/api/v1';

export interface Libro {
  id: number; titulo: string; autor: string; editorial: string | null;
  anioEdicion: number | null; isbn: string | null; categoria: string;
  nivelRecomendado: string | null; ubicacion: string;
  descripcion: string | null; portadaUrl: string | null;
}
export interface Pagina<T> { content: T[]; totalElements: number; totalPages: number; number: number; size: number; }
export interface NuevoLibro { titulo: string; autor: string; categoria: string; ubicacion: string; cantidadEjemplares: number; }
export interface Lector {
  id: number; dni: string; codigoEstudiante: string | null; nombres: string; apellidos: string;
  nivel: string; grado: string; seccion: string; turno: string; tutorId: number | null;
}
export interface NuevoLector {
  dni: string; codigoEstudiante: string; nombres: string; apellidos: string;
  nivel: string; grado: string; seccion: string; turno: string;
}
export interface Prestamo {
  id: number; lectorId: number; fechaPrestamo: string; fechaLimite: string;
  fechaDevolucion: string | null; estado: string; renovaciones: number;
  codigosEjemplares: string[];
}
export interface Ejemplar { id: number; codigo: string; estado: string; libroId: number; }
export interface Sancion {
  id: number; lectorId: number; prestamoId: number | null; motivo: string;
  medida: string; estado: string; fechaRegistro: string; fechaFin: string | null;
}

@Injectable({ providedIn: 'root' })
export class BibliotecaApiService {
  private readonly http = inject(HttpClient);
  private username = '';
  private password = '';
  readonly tieneCredenciales = signal(false);

  // Uso temporal para pruebas locales. NO guarda credenciales en localStorage ni cookies.
  configurarCredenciales(usuario: string, clave: string): void {
    this.username = usuario.trim(); this.password = clave;
    this.tieneCredenciales.set(Boolean(this.username && this.password));
  }
  borrarCredenciales(): void { this.username = ''; this.password = ''; this.tieneCredenciales.set(false); }
  // Verifica las credenciales en un GET protegido ANTES de guardarlas en memoria.
  validarCredenciales(usuario: string, clave: string): Observable<Lector[]> {
    const token = btoa(`${usuario.trim()}:${clave}`);
    const headers = new HttpHeaders({Authorization: `Basic ${token}`});
    return this.http.get<Lector[]>(`${API}/lectores`, {headers});
  }

  private autenticado(): { headers: HttpHeaders } {
    const token = btoa(`${this.username}:${this.password}`);
    return {headers: new HttpHeaders({Authorization: `Basic ${token}`})};
  }

  libros(q: string, categoria: string): Observable<Pagina<Libro>> {
    let params = new HttpParams().set('page', '0').set('size', '50');
    if (q.trim()) params = params.set('q', q.trim());
    if (categoria.trim()) params = params.set('categoria', categoria.trim());
    return this.http.get<Pagina<Libro>>(`${API}/libros`, {params});
  }
  crearLibro(datos: NuevoLibro): Observable<Libro> {
    return this.http.post<Libro>(`${API}/libros`, datos, this.autenticado());
  }
  buscarLibroInexistente(): Observable<Libro> { return this.http.get<Libro>(`${API}/libros/999999`); }
  probarValidacion(): Observable<Libro> {
    return this.http.post<Libro>(`${API}/libros`, {titulo:'', autor:'', categoria:'', ubicacion:''}, this.autenticado());
  }
  // Prueba negativa: fuerza credenciales incorrectas para evitar que
  // el navegador reutilice autenticacion HTTP Basic de solicitudes anteriores.
  probarSinCredenciales(): Observable<Lector> {
    const credencialInvalida = btoa('usuario_inexistente:clave_incorrecta');
    const headers = new HttpHeaders({Authorization: `Basic ${credencialInvalida}`});
    const lectorValido = {
      dni: '87654321', codigoEstudiante: 'TEST-401', nombres: 'Prueba',
      apellidos: 'Seguridad', nivel: 'SECUNDARIA', grado: '3',
      seccion: 'A', turno: 'MANANA'
    };
    return this.http.post<Lector>(`${API}/lectores`, lectorValido, {headers});
  }
  lectores(): Observable<Lector[]> { return this.http.get<Lector[]>(`${API}/lectores`, this.autenticado()); }
  crearLector(datos: NuevoLector): Observable<Lector> {
    return this.http.post<Lector>(`${API}/lectores`, datos, this.autenticado());
  }
  prestamos(): Observable<Prestamo[]> { return this.http.get<Prestamo[]>(`${API}/prestamos`, this.autenticado()); }
  crearPrestamo(lectorId: number, codigo: string): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${API}/prestamos`, {lectorId, codigosEjemplares: [codigo.trim()]}, this.autenticado());
  }
  renovarPrestamo(id: number): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${API}/prestamos/${id}/renovacion`, {}, this.autenticado());
  }
  devolverPrestamo(id: number, condicion: string): Observable<Prestamo> {
    return this.http.post<Prestamo>(`${API}/prestamos/${id}/devolucion`, {condicion}, this.autenticado());
  }
  ejemplar(codigo: string): Observable<Ejemplar> {
    return this.http.get<Ejemplar>(`${API}/ejemplares/${encodeURIComponent(codigo.trim())}`, this.autenticado());
  }
  sanciones(): Observable<Sancion[]> { return this.http.get<Sancion[]>(`${API}/sanciones`, this.autenticado()); }
}
