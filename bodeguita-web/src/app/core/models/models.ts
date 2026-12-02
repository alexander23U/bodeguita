/** Interfaces que reflejan los DTO de la API REST (Spring Boot). */

export type Rol = 'ADMIN' | 'VENDEDOR' | 'CLIENTE';
export type TipoComprobante = 'BOLETA' | 'FACTURA' | 'TICKET';
export type EstadoVenta = 'REGISTRADA' | 'ANULADA';

// ---------- Autenticación ----------
export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  expiraEnMs: number;
  username: string;
  nombreCompleto: string;
  rol: Rol;
}

/** Datos de la sesión guardados en el navegador. */
export interface Sesion {
  token: string;
  username: string;
  nombreCompleto: string;
  rol: Rol;
  expiraEn: number; // timestamp en ms
}

// ---------- Catálogo ----------
export interface Categoria {
  id: number;
  nombre: string;
  descripcion: string | null;
  activo: boolean;
}

export interface CategoriaRequest {
  nombre: string;
  descripcion: string | null;
  activo: boolean;
}

export interface Producto {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string | null;
  precio: number;
  precioOferta: number | null;
  /** Precio que se cobra (oferta si la hay). */
  precioFinal: number;
  /** Porcentaje de descuento (0 si no hay oferta). */
  descuento: number;
  stock: number;
  stockMinimo: number;
  stockBajo: boolean;
  activo: boolean;
  categoriaId: number;
  categoriaNombre: string;
  imagenUrl: string | null;
}

export interface ProductoRequest {
  codigo: string;
  nombre: string;
  descripcion: string | null;
  precio: number;
  precioOferta: number | null;
  stock: number;
  stockMinimo: number;
  activo: boolean;
  categoriaId: number;
}

// ---------- Clientes ----------
export interface Cliente {
  id: number;
  numeroDocumento: string;
  tipoDocumento: 'DNI' | 'RUC';
  nombres: string;
  apellidos: string | null;
  nombreCompleto: string;
  telefono: string | null;
  email: string | null;
  direccion: string | null;
  tieneCuenta: boolean;
}

export interface ClienteRequest {
  numeroDocumento: string;
  nombres: string;
  apellidos: string | null;
  telefono: string | null;
  email: string | null;
  direccion: string | null;
}

// ---------- Ventas ----------
export interface ItemVentaRequest {
  productoId: number;
  cantidad: number;
}

export interface VentaRequest {
  tipoComprobante: TipoComprobante;
  clienteId: number | null;
  items: ItemVentaRequest[];
}

export interface DetalleVenta {
  productoId: number;
  productoCodigo: string;
  productoNombre: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface Venta {
  id: number;
  comprobante: string;
  tipoComprobante: TipoComprobante;
  fecha: string;
  clienteId: number | null;
  clienteDocumento: string | null;
  clienteNombre: string;
  vendedor: string;
  subtotal: number;
  igv: number;
  total: number;
  estado: EstadoVenta;
  detalles: DetalleVenta[];
}

// ---------- Reportes ----------
export interface Resumen {
  ventasHoy: number;
  totalVendidoHoy: number;
  productosActivos: number;
  productosStockBajo: number;
  clientes: number;
  pedidosPendientes: number;
}

export interface ProductoVendido {
  productoId: number;
  nombre: string;
  cantidadVendida: number;
  totalVendido: number;
}

// ---------- Usuarios ----------
export interface Usuario {
  id: number;
  username: string;
  nombreCompleto: string;
  rol: Rol;
  activo: boolean;
  email: string | null;
}

export interface UsuarioRequest {
  username: string;
  password: string | null;
  nombreCompleto: string;
  rol: Rol;
  activo: boolean;
  email: string | null;
}

// ---------- Perfil y recuperación de contraseña ----------
export interface PerfilRequest {
  nombreCompleto: string;
  email: string | null;
}

export interface CambioPasswordRequest {
  passwordActual: string;
  passwordNueva: string;
  confirmacion: string;
}

export interface RestablecerPasswordRequest {
  email: string;
  codigo: string;
  passwordNueva: string;
}

export interface MensajeResponse {
  mensaje: string;
}

// ---------- Errores ----------
/** Formato de error que devuelve GlobalExceptionHandler. */
export interface ApiError {
  fecha: string;
  estado: number;
  error: string;
  mensaje: string;
  ruta: string;
  errores?: Record<string, string>;
}

// ---------- Tienda en línea ----------
export type TipoEntrega = 'RECOJO' | 'DELIVERY';
export type MetodoPago = 'CONTRA_ENTREGA' | 'YAPE';
export type EstadoPedido = 'PENDIENTE' | 'CONFIRMADO' | 'LISTO' | 'ENTREGADO' | 'CANCELADO';

export interface TiendaConfig {
  costoDelivery: number;
  deliveryGratisDesde: number;
  yapeNumero: string;
  yapeTitular: string;
  whatsapp: string;
  direccionTienda: string;
  horario: string;
}

export interface RegistroClienteRequest {
  numeroDocumento: string;
  nombres: string;
  apellidos: string | null;
  telefono: string;
  email: string;
  direccion: string | null;
  password: string;
}

export interface ClienteCuentaRequest {
  nombres: string;
  apellidos: string | null;
  telefono: string;
  direccion: string | null;
}

export interface PedidoRequest {
  tipoEntrega: TipoEntrega;
  direccionEntrega: string | null;
  referencia: string | null;
  telefonoContacto: string;
  metodoPago: MetodoPago;
  numeroOperacion: string | null;
  notas: string | null;
  items: ItemVentaRequest[];
}

export interface DetallePedido {
  productoId: number;
  productoNombre: string;
  imagenUrl: string | null;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface Pedido {
  id: number;
  codigo: string;
  fecha: string;
  fechaActualizacion: string | null;
  estado: EstadoPedido;
  tipoEntrega: TipoEntrega;
  direccionEntrega: string | null;
  referencia: string | null;
  telefonoContacto: string;
  metodoPago: MetodoPago;
  numeroOperacion: string | null;
  notas: string | null;
  motivoCancelacion: string | null;
  subtotal: number;
  costoEnvio: number;
  total: number;
  clienteId: number;
  clienteNombre: string;
  clienteDocumento: string;
  comprobante: string | null;
  detalles: DetallePedido[];
}

/** Ítem guardado en el carrito del navegador. */
export interface ItemCarrito {
  productoId: number;
  nombre: string;
  categoria: string;
  imagenUrl: string | null;
  precio: number;
  precioFinal: number;
  stock: number;
  cantidad: number;
}
